package com.example.data

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import com.example.data.model.SecurityEventType
import com.example.service.AppLockAccessibilityService
import com.example.service.AppLockDeviceAdminReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Decision returned by [AppLockEnforcementEngine.evaluateForegroundEvent] when a window state
 * transition occurs on the device.
 */
sealed class InterceptionDecision {
  data object IgnoredEventType : InterceptionDecision()
  data object IgnoredBlankOrSelf : InterceptionDecision()
  data object IgnoredTransientSystemUi : InterceptionDecision()
  data object EnforcementInactive : InterceptionDecision()
  data object UnprotectedApp : InterceptionDecision()
  data class AlreadyUnlockedSession(val packageName: String) : InterceptionDecision()
  data class SuppressedDuplicate(val packageName: String) : InterceptionDecision()
  data class RequireLock(val packageName: String) : InterceptionDecision()
}

/**
 * Outcome of attempting to authenticate a guarded third-party application.
 * Note: [DecoyDiverted] explicitly refuses to unlock the guarded third-party application
 * and instead diverts to the safe Decoy Hub inside Advanced App Lock.
 */
sealed class AppUnlockOutcome {
  data object Unlocked : AppUnlockOutcome()
  data object DecoyDiverted : AppUnlockOutcome()
  data class Failed(val attemptsLeft: Int) : AppUnlockOutcome()
  data class LockedOut(val remainingSeconds: Int) : AppUnlockOutcome()
  data object NotConfigured : AppUnlockOutcome()
}

/**
 * Snapshot of OS-level permissions and service states required for real app-lock enforcement.
 */
data class EnforcementPermissionState(
  val isAccessibilityEnabledInSettings: Boolean = false,
  val isAccessibilityServiceRunning: Boolean = false,
  val isUsageAccessGranted: Boolean = false,
  val isOverlayGranted: Boolean = false,
  val isBatteryOptimizationIgnored: Boolean = false,
  val isDeviceAdminActive: Boolean = false
) {
  /**
   * Primary enforcement uses the event-driven [AppLockAccessibilityService].
   * Enforcement is considered active when the accessibility service is enabled in system settings
   * (or actively connected in the running process).
   */
  val isPrimaryEnforcementActive: Boolean
    get() = isAccessibilityEnabledInSettings || isAccessibilityServiceRunning
}

/**
 * Real Android App-Lock Enforcement Engine.
 *
 * Architectural rationale (AccessibilityService vs UsageStatsManager for Android 7.0–16 / SDK 24–36):
 * 1. Event-driven `AccessibilityService` (`TYPE_WINDOW_STATE_CHANGED` only, `canRetrieveWindowContent=false`)
 *    receives immediate callbacks from the OS when a foreground window changes without battery-draining
 *    background polling loops, and is permitted by Android 10–16 to launch the lock intercept Activity.
 * 2. `UsageStatsManager` is supported as a secondary diagnostic indicator on the Permissions & Setup screen,
 *    avoiding continuous wake-lock polling.
 * 3. Data minimization: Only the foreground `packageName` is inspected; window hierarchy content, text,
 *    and notifications are never retrieved or stored.
 */
class AppLockEnforcementEngine(context: Context) {
  private val appContext = context.applicationContext
  private val appLockRepo by lazy { AppLockRepository.getInstance(appContext) }
  private val authRepo by lazy { AuthRepository.getInstance(appContext) }
  private val autoLockRepo by lazy { AutoLockRepository.getInstance(appContext) }
  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }

  private val _isServiceConnected = MutableStateFlow(false)
  val isServiceConnected: StateFlow<Boolean> = _isServiceConnected.asStateFlow()

  private val _permissionState = MutableStateFlow(queryPermissionState())
  val permissionState: StateFlow<EnforcementPermissionState> = _permissionState.asStateFlow()

  private val _activeChallengePackage = MutableStateFlow<String?>(null)
  val activeChallengePackage: StateFlow<String?> = _activeChallengePackage.asStateFlow()

  // Tracks packages with an active unlocked session -> timestamp (elapsedRealtime) when unlocked/last active
  private val unlockedSessions = mutableMapOf<String, Long>()
  // Tracks when an unlocked package left the foreground -> timestamp (elapsedRealtime)
  private val backgroundedTimestamps = mutableMapOf<String, Long>()

  private var currentForegroundPackage: String? = null
  private var lastForegroundPackageBeforeScreenOff: String? = null
  private var lastChallengedPackage: String? = null
  private var lastChallengeTimeMs: Long = 0L
  private var isChallengeUiVisible: Boolean = false
  private var systemSettingsBypassUntilElapsedMs: Long = 0L

  // Optional test override for deterministic JVM/Robolectric testing
  private var simulatedEnforcementActiveForTest: Boolean? = null

  /**
   * Grants a short 30-second onboarding window when the user explicitly clicks a permission setup
   * button inside Lockora so they can toggle Accessibility/Usage/Device Admin without
   * being blocked by their own Settings lock.
   */
  @Synchronized
  fun grantTemporarySystemSettingsBypass(
    durationMs: Long = 30_000L,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ) {
    systemSettingsBypassUntilElapsedMs = nowElapsedMs + durationMs
  }

  /**
   * Refreshes OS permission state and handles permission revocation safely.
   * If enforcement permission was previously active and is now revoked, clears all unlocked sessions.
   */
  @Synchronized
  fun refreshPermissionStatus(): EnforcementPermissionState {
    val wasActive = isEnforcementReady()
    val updated = queryPermissionState()
    _permissionState.value = updated
    val isNowActive = isEnforcementReady()

    if (wasActive && !isNowActive) {
      onPermissionOrServiceLost("Accessibility enforcement permission was revoked in Android Settings")
    }
    return updated
  }

  /**
   * Returns true if the OS enforcement mechanism is enabled/connected (or simulated in unit tests).
   */
  fun isEnforcementReady(): Boolean {
    simulatedEnforcementActiveForTest?.let { return it }
    val state = _permissionState.value
    return state.isPrimaryEnforcementActive || _isServiceConnected.value
  }

  /**
   * Returns true ONLY when all three pillars of real protection are active:
   * 1. Master credential is configured
   * 2. At least one app is selected for protection
   * 3. App-Lock enforcement service/permission is enabled
   */
  fun isProtectionFullyActive(): Boolean {
    return authRepo.isConfigured &&
      appLockRepo.selectedPackages.value.isNotEmpty() &&
      isEnforcementReady()
  }

  @Synchronized
  fun onServiceConnected() {
    _isServiceConnected.value = true
    _permissionState.value = queryPermissionState().copy(isAccessibilityServiceRunning = true)
    securityEventRepo.logEvent(
      title = "App-Lock Service Connected",
      description = "Foreground app-launch interception service is active.",
      type = SecurityEventType.SYSTEM,
      authMethod = "Enforcement Engine"
    )
  }

  @Synchronized
  fun onServiceDisconnected() {
    val wasConnected = _isServiceConnected.value
    _isServiceConnected.value = false
    _permissionState.value = queryPermissionState().copy(isAccessibilityServiceRunning = false)
    unlockedSessions.clear()
    backgroundedTimestamps.clear()
    _activeChallengePackage.value = null
    isChallengeUiVisible = false
    currentForegroundPackage = null
    lastForegroundPackageBeforeScreenOff = null
    if (wasConnected) {
      securityEventRepo.logEvent(
        title = "App-Lock Service Disconnected",
        description = "Enforcement service stopped or permission was revoked. Active app sessions cleared.",
        type = SecurityEventType.ALERT,
        authMethod = "Enforcement Engine"
      )
    }
  }

  @Synchronized
  fun onPermissionOrServiceLost(reason: String) {
    _isServiceConnected.value = false
    unlockedSessions.clear()
    backgroundedTimestamps.clear()
    _activeChallengePackage.value = null
    isChallengeUiVisible = false
    currentForegroundPackage = null
    lastForegroundPackageBeforeScreenOff = null
    securityEventRepo.logEvent(
      title = "Enforcement Permission Lost",
      description = reason,
      type = SecurityEventType.ALERT,
      authMethod = "Enforcement Engine"
    )
  }

  /**
   * Evaluates a foreground window state event and determines whether to intercept and lock.
   */
  @Synchronized
  fun evaluateForegroundEvent(
    packageName: String?,
    eventType: Int = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): InterceptionDecision {
    // 1. Only process top-level window state changes; ignore text, clicks, content changes, or scrolls.
    if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      return InterceptionDecision.IgnoredEventType
    }

    // 2. Ignore blank or own package (MainActivity / AppLockInterceptActivity).
    // CRITICAL HIGH-SECURITY RULE: If the user was previously in an unlocked protected third-party app
    // and switched directly to our own app (MainActivity), treat that as leaving the protected app
    // so its session is immediately revoked under lockOnExit!
    val normalizedPkg = packageName?.trim().orEmpty()
    if (normalizedPkg.isEmpty()) {
      return InterceptionDecision.IgnoredBlankOrSelf
    }
    if (normalizedPkg == appContext.packageName) {
      val previousPkg = currentForegroundPackage
      if (
        previousPkg != null &&
        previousPkg != normalizedPkg &&
        _activeChallengePackage.value != previousPkg
      ) {
        handleAppLeftForeground(previousPkg, nowElapsedMs)
        currentForegroundPackage = normalizedPkg
      }
      return InterceptionDecision.IgnoredBlankOrSelf
    }

    // 3. Ignore transient system UI (notification shade, keyboards, volume/permission dialogs, biometric prompt)
    // so interacting with system overlays never causes false app-exit locks or recursive lock loops.
    // Note: Package Installer is only treated as transient if Uninstall Protection is disabled!
    val uninstallShieldActive = autoLockRepo.uninstallProtectionEnabled.value
    if (isTransientSystemPackage(normalizedPkg, uninstallShieldActive)) {
      return InterceptionDecision.IgnoredTransientSystemUi
    }

    // 4. Handle app switching transitions away from the previous foreground package
    val previousPkg = currentForegroundPackage
    if (previousPkg != null && previousPkg != normalizedPkg) {
      handleAppLeftForeground(previousPkg, nowElapsedMs)
      // Clear any stale active challenge from the app the user just left so returning
      // to that protected app always triggers a fresh lock challenge instead of deadlocking.
      if (_activeChallengePackage.value == previousPkg) {
        _activeChallengePackage.value = null
        isChallengeUiVisible = false
      }
      if (lastChallengedPackage == previousPkg) {
        lastChallengedPackage = null
        lastChallengeTimeMs = 0L
      }
    }
    currentForegroundPackage = normalizedPkg
    lastForegroundPackageBeforeScreenOff = null

    // 5. Verify enforcement and master credential readiness
    if (!isEnforcementReady() || !authRepo.isConfigured) {
      return InterceptionDecision.EnforcementInactive
    }

    // 6. Check if the foreground package is in the user's protected package list
    // OR is guarded by Uninstall & Force-Stop Protection (Package Installer / System Settings).
    val protectedPackages = appLockRepo.selectedPackages.value
    val isGuardedByUninstallShield = uninstallShieldActive && isUninstallProtectionPackage(normalizedPkg)
    if (!protectedPackages.contains(normalizedPkg) && !isGuardedByUninstallShield) {
      return InterceptionDecision.UnprotectedApp
    }

    // Allow temporary onboarding bypass if user just launched Android Settings from our Permissions screen
    if (
      normalizedPkg == "com.android.settings" &&
      !protectedPackages.contains(normalizedPkg) &&
      nowElapsedMs < systemSettingsBypassUntilElapsedMs
    ) {
      return InterceptionDecision.AlreadyUnlockedSession(normalizedPkg)
    }

    // 7. Check if this protected package already has a valid unlocked session
    if (isSessionCurrentlyValid(normalizedPkg, nowElapsedMs)) {
      // Touch session timestamp and clear background marker since user is back in the app
      unlockedSessions[normalizedPkg] = nowElapsedMs
      backgroundedTimestamps.remove(normalizedPkg)
      return InterceptionDecision.AlreadyUnlockedSession(normalizedPkg)
    }

    // 8. Suppress duplicate lock triggers if a challenge is already active for this package
    // or fired within the debounce window.
    if (_activeChallengePackage.value == normalizedPkg) {
      return InterceptionDecision.SuppressedDuplicate(normalizedPkg)
    }
    if (
      lastChallengedPackage == normalizedPkg &&
      (nowElapsedMs - lastChallengeTimeMs) in 0 until DUPLICATE_SUPPRESSION_WINDOW_MS
    ) {
      return InterceptionDecision.SuppressedDuplicate(normalizedPkg)
    }

    // 9. Engage lock challenge for this protected third-party or Uninstall-Protection package
    _activeChallengePackage.value = normalizedPkg
    lastChallengedPackage = normalizedPkg
    lastChallengeTimeMs = nowElapsedMs

    if (isGuardedByUninstallShield) {
      securityEventRepo.logEvent(
        title = "Uninstall / System Settings Guard Triggered",
        description = "Intercepted $normalizedPkg to prevent unauthorized app uninstall or force-stop.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Uninstall Protection"
      )
    }

    return InterceptionDecision.RequireLock(normalizedPkg)
  }

  private fun handleAppLeftForeground(previousPkg: String, nowElapsedMs: Long) {
    if (!unlockedSessions.containsKey(previousPkg)) return

    val lockOnExit = autoLockRepo.lockOnExit.value
    val timeoutSeconds = autoLockRepo.inactivityTimeoutSeconds.value
    val isCriticalUninstallTarget = isUninstallProtectionPackage(previousPkg)

    if (lockOnExit || timeoutSeconds <= 0 || isCriticalUninstallTarget) {
      // Immediate relock when switching out of the protected app (or Package Installer / Settings)
      unlockedSessions.remove(previousPkg)
      backgroundedTimestamps.remove(previousPkg)
      if (lastChallengedPackage == previousPkg) {
        lastChallengedPackage = null
        lastChallengeTimeMs = 0L
      }
    } else {
      // Record when the protected app moved to background for timeout calculation
      backgroundedTimestamps[previousPkg] = nowElapsedMs
    }
  }

  private fun isSessionCurrentlyValid(
    packageName: String,
    nowElapsedMs: Long
  ): Boolean {
    val unlockedAt = unlockedSessions[packageName] ?: return false
    val backgroundedAt = backgroundedTimestamps[packageName]

    if (backgroundedAt != null) {
      if (autoLockRepo.lockOnExit.value) {
        unlockedSessions.remove(packageName)
        backgroundedTimestamps.remove(packageName)
        return false
      }
      val timeoutSeconds = autoLockRepo.inactivityTimeoutSeconds.value
      val elapsedInBackground = nowElapsedMs - backgroundedAt
      if (timeoutSeconds <= 0 || elapsedInBackground >= timeoutSeconds * 1000L) {
        unlockedSessions.remove(packageName)
        backgroundedTimestamps.remove(packageName)
        return false
      }
    }

    // Also guard against stale sessions if clock jumped or session is invalid
    if (nowElapsedMs < unlockedAt) {
      unlockedSessions.remove(packageName)
      return false
    }
    return true
  }

  /**
   * Verifies a PIN/Password/Pattern credential entered on the lock intercept screen for [packageName].
   *
   * CRITICAL SECURITY INVARIANT:
   * Decoy Mode ([VerifyResult.DecoySuccess]) is NEVER accepted as valid authentication to unlock a
   * protected third-party application. Entering the Decoy PIN keeps the third-party app locked and
   * returns [AppUnlockOutcome.DecoyDiverted] so the user is routed to the Decoy Hub instead.
   */
  @Synchronized
  fun verifyCredentialForProtectedApp(
    packageName: String,
    credentialChars: CharArray,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): AppUnlockOutcome {
    return when (val result = authRepo.verifyCredential(credentialChars, allowDecoy = true)) {
      is VerifyResult.Success -> {
        unlockedSessions[packageName] = nowElapsedMs
        backgroundedTimestamps.remove(packageName)
        currentForegroundPackage = packageName
        _activeChallengePackage.value = null
        isChallengeUiVisible = false
        securityEventRepo.logEvent(
          title = "Protected App Unlocked",
          description = "Authorized access to protected package ($packageName)",
          type = SecurityEventType.SUCCESS,
          authMethod = authRepo.authMethod.value.displayName
        )
        AppUnlockOutcome.Unlocked
      }
      is VerifyResult.DecoySuccess -> {
        // Never unlock the protected third-party app on Decoy PIN!
        unlockedSessions.remove(packageName)
        backgroundedTimestamps.remove(packageName)
        _activeChallengePackage.value = null
        isChallengeUiVisible = false
        securityEventRepo.logEvent(
          title = "Protected App Decoy Diversion",
          description = "Decoy PIN entered on protected app ($packageName); third-party app remained locked.",
          type = SecurityEventType.DECOY_ENGAGED,
          authMethod = "Decoy PIN"
        )
        AppUnlockOutcome.DecoyDiverted
      }
      is VerifyResult.Incorrect -> {
        unlockedSessions.remove(packageName)
        AppUnlockOutcome.Failed(result.attemptsLeft)
      }
      is VerifyResult.LockedOut -> {
        unlockedSessions.remove(packageName)
        AppUnlockOutcome.LockedOut(result.remainingSeconds)
      }
      is VerifyResult.NotConfigured, is VerifyResult.CorruptedData -> {
        AppUnlockOutcome.NotConfigured
      }
    }
  }

  /**
   * Grants an unlocked session for [packageName] after genuine Android BiometricPrompt verification.
   */
  @Synchronized
  fun onBiometricUnlockSuccess(
    packageName: String,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): AppUnlockOutcome {
    if (!authRepo.isConfigured) return AppUnlockOutcome.NotConfigured
    authRepo.clearFailedAttemptsOnExternalSuccess()
    unlockedSessions[packageName] = nowElapsedMs
    backgroundedTimestamps.remove(packageName)
    currentForegroundPackage = packageName
    _activeChallengePackage.value = null
    isChallengeUiVisible = false
    securityEventRepo.logEvent(
      title = "Protected App Unlocked",
      description = "Biometric verification granted access to protected package ($packageName)",
      type = SecurityEventType.SUCCESS,
      authMethod = "Biometric"
    )
    return AppUnlockOutcome.Unlocked
  }

  /**
   * Grants an unlocked session for [packageName] after verifying any of the 12 Advanced Lock Types.
   */
  @Synchronized
  fun onAdvancedLockUnlockSuccess(
    packageName: String,
    lockTypeTitle: String,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): AppUnlockOutcome {
    if (!authRepo.isConfigured) return AppUnlockOutcome.NotConfigured
    authRepo.clearFailedAttemptsOnExternalSuccess()
    unlockedSessions[packageName] = nowElapsedMs
    backgroundedTimestamps.remove(packageName)
    currentForegroundPackage = packageName
    _activeChallengePackage.value = null
    isChallengeUiVisible = false
    securityEventRepo.logEvent(
      title = "Protected App Unlocked",
      description = "$lockTypeTitle verified access to protected package ($packageName)",
      type = SecurityEventType.SUCCESS,
      authMethod = lockTypeTitle
    )
    return AppUnlockOutcome.Unlocked
  }

  /**
   * Records a failed unlock attempt on any of the 12 Advanced Lock Types for [packageName]
   * and enforces the 5-attempt brute-force lockout policy.
   */
  @Synchronized
  fun recordAdvancedLockFailureForProtectedApp(
    packageName: String,
    lockTypeTitle: String
  ): AppUnlockOutcome {
    unlockedSessions.remove(packageName)
    return when (val res = authRepo.recordExternalFailedAttempt(lockTypeTitle)) {
      is VerifyResult.LockedOut -> AppUnlockOutcome.LockedOut(res.remainingSeconds)
      is VerifyResult.Incorrect -> AppUnlockOutcome.Failed(res.attemptsLeft)
      else -> AppUnlockOutcome.Failed(1)
    }
  }

  @Synchronized
  fun onChallengeUiVisible(packageName: String) {
    if (packageName.isNotBlank()) {
      _activeChallengePackage.value = packageName
      isChallengeUiVisible = true
    }
  }

  @Synchronized
  fun onChallengeUiHidden(packageName: String) {
    if (_activeChallengePackage.value == packageName) {
      isChallengeUiVisible = false
    }
  }

  /**
   * Handles user cancellation or back-navigation on the lock intercept screen.
   * Ensures the third-party app remains locked and clears the active challenge safely.
   */
  @Synchronized
  fun onChallengeCancelled(
    packageName: String,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ) {
    unlockedSessions.remove(packageName)
    backgroundedTimestamps.remove(packageName)
    if (_activeChallengePackage.value == packageName) {
      _activeChallengePackage.value = null
      isChallengeUiVisible = false
    }
    lastChallengedPackage = packageName
    lastChallengeTimeMs = nowElapsedMs
    currentForegroundPackage = null
    securityEventRepo.logEvent(
      title = "Protected App Access Cancelled",
      description = "Authentication dismissed for protected package ($packageName); returned to Home.",
      type = SecurityEventType.CANCELLED,
      authMethod = authRepo.authMethod.value.displayName
    )
  }

  /**
   * Handles device screen-off events. Revokes unlocked sessions when `lockOnScreenOff` is enabled
   * and remembers the previously foregrounded package so [evaluateAfterUserPresent] can immediately
   * re-lock it when the user unlocks the phone screen.
   */
  @Synchronized
  fun onScreenOff() {
    autoLockRepo.onScreenOff()
    if (autoLockRepo.lockOnScreenOff.value) {
      val prev = currentForegroundPackage
      lastForegroundPackageBeforeScreenOff =
        if (!prev.isNullOrBlank() && prev != appContext.packageName) prev else null
      unlockedSessions.clear()
      backgroundedTimestamps.clear()
      _activeChallengePackage.value = null
      isChallengeUiVisible = false
      currentForegroundPackage = null
      lastChallengedPackage = null
      lastChallengeTimeMs = 0L
    }
  }

  /**
   * Invoked on [android.content.Intent.ACTION_USER_PRESENT] when the device screen is unlocked.
   * Immediately checks whether a protected app is already sitting in the foreground (from before
   * screen-off) and returns [InterceptionDecision.RequireLock] if it must be re-locked.
   */
  @Synchronized
  fun evaluateAfterUserPresent(
    detectedForegroundPackage: String? = null,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): InterceptionDecision {
    val candidatePkg = detectedForegroundPackage?.trim()?.takeIf { it.isNotEmpty() }
      ?: lastForegroundPackageBeforeScreenOff
    lastForegroundPackageBeforeScreenOff = null
    if (candidatePkg.isNullOrBlank()) {
      return InterceptionDecision.IgnoredBlankOrSelf
    }
    return evaluateForegroundEvent(
      packageName = candidatePkg,
      eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
      nowElapsedMs = nowElapsedMs
    )
  }

  /**
   * Returns true if [packageName] currently holds an active unlocked session.
   */
  @Synchronized
  fun isPackageUnlocked(
    packageName: String,
    nowElapsedMs: Long = SystemClock.elapsedRealtime()
  ): Boolean {
    return isSessionCurrentlyValid(packageName, nowElapsedMs)
  }

  /**
   * Explicitly revokes all unlocked app sessions (e.g., on credential change, manual lock, or reboot).
   */
  @Synchronized
  fun clearAllSessions() {
    unlockedSessions.clear()
    backgroundedTimestamps.clear()
    _activeChallengePackage.value = null
    isChallengeUiVisible = false
    currentForegroundPackage = null
    lastForegroundPackageBeforeScreenOff = null
    lastChallengedPackage = null
    lastChallengeTimeMs = 0L
  }

  @Synchronized
  fun setSimulatedEnforcementActiveForTest(active: Boolean?) {
    val previous = isEnforcementReady()
    simulatedEnforcementActiveForTest = active
    if (previous && active == false) {
      onPermissionOrServiceLost("Simulated permission loss in test")
    }
  }

  private fun queryPermissionState(): EnforcementPermissionState {
    val a11ySettings = isAccessibilityServiceEnabledInSettings(appContext)
    val a11yRunning = _isServiceConnected.value || isAccessibilityServiceEnabledInManager(appContext)
    val usageAccess = checkUsageStatsPermission(appContext)
    val overlay = Settings.canDrawOverlays(appContext)
    val batteryIgnored = checkBatteryOptimizationIgnored(appContext)
    val deviceAdmin = checkDeviceAdminActive(appContext)
    return EnforcementPermissionState(
      isAccessibilityEnabledInSettings = a11ySettings,
      isAccessibilityServiceRunning = a11yRunning,
      isUsageAccessGranted = usageAccess,
      isOverlayGranted = overlay,
      isBatteryOptimizationIgnored = batteryIgnored,
      isDeviceAdminActive = deviceAdmin
    )
  }

  companion object {
    const val DUPLICATE_SUPPRESSION_WINDOW_MS = 800L

    private val TRANSIENT_SYSTEM_PACKAGES = setOf(
      "com.android.systemui",
      "com.oplus.systemui",
      "com.miui.systemui",
      "android",
      "com.android.permissioncontroller",
      "com.google.android.permissioncontroller",
      "com.google.android.inputmethod.latin",
      "com.samsung.android.honeyboard",
      "com.touchtype.swiftkey",
      "com.android.biometric",
      "com.samsung.android.biometrics.app.setting",
      "com.vivo.fingerprintui"
    )

    val UNINSTALL_PROTECTION_PACKAGES = setOf(
      "com.google.android.packageinstaller",
      "com.android.packageinstaller",
      "com.miui.packageinstaller",
      "com.samsung.android.packageinstaller",
      "com.oplus.appdetail",
      "com.coloros.appmanager",
      "com.vivo.appfilter",
      "com.android.settings"
    )

    fun isUninstallProtectionPackage(packageName: String): Boolean {
      if (packageName in UNINSTALL_PROTECTION_PACKAGES) return true
      if (packageName.contains(".packageinstaller")) return true
      return false
    }

    fun isTransientSystemPackage(
      packageName: String,
      uninstallProtectionActive: Boolean = false
    ): Boolean {
      if (packageName in TRANSIENT_SYSTEM_PACKAGES) return true
      if (!uninstallProtectionActive && packageName.contains(".packageinstaller")) return true
      if (packageName.contains(".inputmethod") || packageName.contains(".keyboard")) return true
      return false
    }

    fun checkDeviceAdminActive(context: Context): Boolean {
      return try {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
          ?: return false
        val adminComponent = ComponentName(context, AppLockDeviceAdminReceiver::class.java)
        dpm.isAdminActive(adminComponent)
      } catch (_: Exception) {
        false
      }
    }

    fun isAccessibilityServiceEnabledInSettings(context: Context): Boolean {
      return try {
        val enabled = Settings.Secure.getInt(
          context.contentResolver,
          Settings.Secure.ACCESSIBILITY_ENABLED,
          0
        ) == 1
        if (!enabled) return false

        val enabledServices = Settings.Secure.getString(
          context.contentResolver,
          Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        val expectedComponent = ComponentName(context, AppLockAccessibilityService::class.java)
        val flattenedFull = expectedComponent.flattenToString()
        val flattenedShort = expectedComponent.flattenToShortString()
        enabledServices.split(':').any { entry ->
          entry.equals(flattenedFull, ignoreCase = true) ||
            entry.equals(flattenedShort, ignoreCase = true)
        }
      } catch (_: Exception) {
        false
      }
    }

    fun isAccessibilityServiceEnabledInManager(context: Context): Boolean {
      return try {
        val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
          ?: return false
        val enabledList = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        val expectedClass = AppLockAccessibilityService::class.java.name
        enabledList.any { info ->
          val serviceInfo = info.resolveInfo?.serviceInfo
          serviceInfo?.packageName == context.packageName && serviceInfo.name == expectedClass
        }
      } catch (_: Exception) {
        false
      }
    }

    @Suppress("DEPRECATION")
    fun checkUsageStatsPermission(context: Context): Boolean {
      return try {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
          ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
          )
        } else {
          @Suppress("DEPRECATION")
          appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
          )
        }
        mode == AppOpsManager.MODE_ALLOWED
      } catch (_: Exception) {
        false
      }
    }

    fun checkBatteryOptimizationIgnored(context: Context): Boolean {
      return try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        pm.isIgnoringBatteryOptimizations(context.packageName)
      } catch (_: Exception) {
        false
      }
    }

    @Volatile
    private var instance: AppLockEnforcementEngine? = null

    fun getInstance(context: Context): AppLockEnforcementEngine {
      return instance ?: synchronized(this) {
        instance ?: AppLockEnforcementEngine(context).also { instance = it }
      }
    }
  }
}
