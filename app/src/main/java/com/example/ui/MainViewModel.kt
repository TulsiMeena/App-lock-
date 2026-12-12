package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.AutoLockRepository
import com.example.data.DecoyRepository
import com.example.data.SecurityEventRepository
import com.example.data.SettingsProtectionManager
import com.example.data.ThemeRepository
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val themeRepository = ThemeRepository.getInstance(application)
  private val appLockRepository = AppLockRepository.getInstance(application)
  private val authRepository = AuthRepository.getInstance(application)
  private val securityEventRepository = SecurityEventRepository.getInstance(application)
  private val decoyRepository = DecoyRepository.getInstance(application)
  private val autoLockRepository = AutoLockRepository.getInstance(application)
  private val settingsProtectionManager = SettingsProtectionManager.getInstance()
  private val enforcementEngine = com.example.data.AppLockEnforcementEngine.getInstance(application)

  val selectedTheme: StateFlow<AppTheme> = themeRepository.selectedTheme
    .stateIn(viewModelScope, SharingStarted.Eagerly, AppTheme.CYBER_REACTOR)

  val forceDarkTheme: StateFlow<Boolean> = themeRepository.forceDarkTheme
    .stateIn(viewModelScope, SharingStarted.Eagerly, true)

  val reducedMotion: StateFlow<Boolean> = themeRepository.reducedMotion
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val hapticFeedback: StateFlow<Boolean> = themeRepository.hapticFeedback
    .stateIn(viewModelScope, SharingStarted.Eagerly, true)

  val stealthMode: StateFlow<Boolean> = themeRepository.stealthMode
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val soundEffectsEnabled: StateFlow<Boolean> = themeRepository.soundEffectsEnabled
    .stateIn(viewModelScope, SharingStarted.Eagerly, true)

  val batterySaverEnabled: StateFlow<Boolean> = themeRepository.batterySaverEnabled
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val onboardingCompleted: StateFlow<Boolean> = themeRepository.onboardingCompleted
    .stateIn(viewModelScope, SharingStarted.Eagerly, themeRepository.onboardingCompleted.value)

  val selectedPackages: StateFlow<Set<String>> = appLockRepository.selectedPackages
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  val authMethod: StateFlow<com.example.data.model.AuthMethod> = authRepository.authMethod
    .stateIn(viewModelScope, SharingStarted.Eagerly, com.example.data.model.AuthMethod.NONE)

  val securityEvents: StateFlow<List<com.example.data.model.SecurityEvent>> = securityEventRepository.events
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val intruderThreshold: StateFlow<Int> = securityEventRepository.intruderThreshold
    .stateIn(viewModelScope, SharingStarted.Eagerly, SecurityEventRepository.DEFAULT_INTRUDER_THRESHOLD)

  val consecutiveFailures: StateFlow<Int> = securityEventRepository.consecutiveFailures
    .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

  // PROMPT 6: DECOY MODE FLOWS
  val isDecoyEnabled: StateFlow<Boolean> = decoyRepository.isDecoyEnabled
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  // PROMPT 6: SMART AUTO-LOCK FLOWS
  val lockOnExit: StateFlow<Boolean> = autoLockRepository.lockOnExit
    .stateIn(viewModelScope, SharingStarted.Eagerly, AutoLockRepository.DEFAULT_LOCK_ON_EXIT)

  val inactivityTimeoutSeconds: StateFlow<Int> = autoLockRepository.inactivityTimeoutSeconds
    .stateIn(viewModelScope, SharingStarted.Eagerly, AutoLockRepository.DEFAULT_INACTIVITY_TIMEOUT)

  val requireAuthForSettings: StateFlow<Boolean> = autoLockRepository.requireAuthForSettings
    .stateIn(viewModelScope, SharingStarted.Eagerly, AutoLockRepository.DEFAULT_REQUIRE_AUTH_SETTINGS)

  val lockOnScreenOff: StateFlow<Boolean> = autoLockRepository.lockOnScreenOff
    .stateIn(viewModelScope, SharingStarted.Eagerly, AutoLockRepository.DEFAULT_LOCK_ON_SCREEN_OFF)

  val isAppLocked: StateFlow<Boolean> = autoLockRepository.isAppLocked
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  // PROMPT 6: SETTINGS PROTECTION FLOWS
  val isSettingsSessionUnlocked: StateFlow<Boolean> = settingsProtectionManager.isSessionUnlocked
    .stateIn(viewModelScope, SharingStarted.Eagerly, false)

  val permissionState: StateFlow<com.example.data.EnforcementPermissionState> = enforcementEngine.permissionState
    .stateIn(viewModelScope, SharingStarted.Eagerly, enforcementEngine.permissionState.value)

  val isProtectionConfigured: Boolean
    get() = authRepository.isConfigured && selectedPackages.value.isNotEmpty()

  val isEnforcementActive: Boolean
    get() = enforcementEngine.isEnforcementReady()

  val isProtectionFullyActive: Boolean
    get() = enforcementEngine.isProtectionFullyActive()

  val permissionStatus: String
    get() = if (enforcementEngine.isEnforcementReady()) "Active" else "Permission Required"

  fun refreshPermissionStatus() {
    enforcementEngine.refreshPermissionStatus()
  }

  fun selectTheme(theme: AppTheme) {
    val old = selectedTheme.value
    themeRepository.setTheme(theme)
    if (old != theme) {
      securityEventRepository.logEvent(
        title = "Theme Switched",
        description = "UI palette updated to ${theme.name.replace('_', ' ')}",
        type = com.example.data.model.SecurityEventType.SYSTEM,
        authMethod = "Theme Engine"
      )
    }
  }

  fun setIntruderThreshold(threshold: Int) {
    securityEventRepository.setIntruderThreshold(threshold)
  }

  fun recordBiometricFailure() {
    securityEventRepository.recordBiometricFailure()
  }

  fun recordBiometricCancelled() {
    securityEventRepository.recordBiometricCancelled()
  }

  fun recordBiometricUnavailable(reason: String) {
    securityEventRepository.recordBiometricUnavailable(reason)
  }

  fun clearSecurityEvents() {
    securityEventRepository.clearEvents()
  }

  fun setForceDark(enabled: Boolean) {
    themeRepository.setForceDarkTheme(enabled)
  }

  fun setReducedMotion(enabled: Boolean) {
    themeRepository.setReducedMotion(enabled)
  }

  fun setHapticFeedback(enabled: Boolean) {
    themeRepository.setHapticFeedback(enabled)
  }

  fun setStealthMode(enabled: Boolean) {
    themeRepository.setStealthMode(enabled)
  }

  fun setSoundEffects(enabled: Boolean) {
    themeRepository.setSoundEffectsEnabled(enabled)
  }

  fun setBatterySaver(enabled: Boolean) {
    themeRepository.setBatterySaverEnabled(enabled)
  }

  fun setOnboardingCompleted(completed: Boolean) {
    themeRepository.setOnboardingCompleted(completed)
  }

  // Decoy Mode Controls
  fun setDecoyEnabled(enabled: Boolean): Boolean {
    return decoyRepository.setDecoyEnabled(enabled)
  }

  fun setupDecoyPin(pinChars: CharArray): Boolean {
    return decoyRepository.setupDecoyPin(pinChars)
  }

  fun removeDecoyPin(): Boolean {
    return decoyRepository.removeDecoyPin()
  }

  fun hasDecoyPin(): Boolean {
    return decoyRepository.hasDecoyPin()
  }

  // Auto-Lock Controls
  fun setLockOnExit(enabled: Boolean) {
    autoLockRepository.setLockOnExit(enabled)
  }

  fun setInactivityTimeoutSeconds(seconds: Int) {
    autoLockRepository.setInactivityTimeoutSeconds(seconds)
  }

  fun setRequireAuthForSettings(enabled: Boolean) {
    autoLockRepository.setRequireAuthForSettings(enabled)
  }

  fun setLockOnScreenOff(enabled: Boolean) {
    autoLockRepository.setLockOnScreenOff(enabled)
  }

  fun lockApp(reason: String = "Manual Lock Requested") {
    autoLockRepository.lockApp(reason)
  }

  fun lockOnColdStartIfConfigured() {
    if (authRepository.isConfigured && !autoLockRepository.isAppLocked.value) {
      autoLockRepository.lockApp("Fresh launch security gate engaged")
    }
  }

  fun unlockApp() {
    autoLockRepository.unlockApp()
  }

  fun onAppBackgrounded() {
    autoLockRepository.onAppBackgrounded()
  }

  fun onAppForegrounded(): Boolean {
    return autoLockRepository.onAppForegrounded()
  }

  fun onScreenOff() {
    autoLockRepository.onScreenOff()
  }

  fun recordUserActivity() {
    autoLockRepository.recordUserActivity()
  }

  // Settings Protection Session Controls
  fun isSettingsSessionActive(): Boolean {
    return settingsProtectionManager.isSessionActive()
  }

  fun unlockSettingsSession(durationSeconds: Long = SettingsProtectionManager.DEFAULT_SESSION_DURATION_SECONDS) {
    settingsProtectionManager.unlockSession(durationSeconds)
  }

  fun lockSettingsSession() {
    settingsProtectionManager.lockSession()
  }

  fun getSettingsSessionRemainingSeconds(): Int {
    return settingsProtectionManager.getRemainingSeconds()
  }

  override fun onCleared() {
    super.onCleared()
    autoLockRepository.dispose()
  }
}
