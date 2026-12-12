package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.os.PowerManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.data.model.SecurityEventType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class BiometricHardwareStatus(
  val badgeLabel: String,
  val title: String,
  val explanation: String,
  val isHardwarePresent: Boolean,
  val isEnrolled: Boolean
) {
  AVAILABLE(
    badgeLabel = "AVAILABLE",
    title = "Biometric Sensor Ready",
    explanation = "Fingerprint and/or Face authentication hardware is active and enrolled on this device.",
    isHardwarePresent = true,
    isEnrolled = true
  ),
  NOT_ENROLLED(
    badgeLabel = "NOT ENROLLED",
    title = "No Biometrics Enrolled",
    explanation = "Biometric hardware is present, but no fingerprint or face is enrolled in Android Settings. Enroll a biometric in system settings to enable.",
    isHardwarePresent = true,
    isEnrolled = false
  ),
  NO_HARDWARE(
    badgeLabel = "UNSUPPORTED",
    title = "No Biometric Hardware",
    explanation = "This device does not have fingerprint or face authentication hardware. Master PIN, Password, or Pattern remains active.",
    isHardwarePresent = false,
    isEnrolled = false
  ),
  HARDWARE_UNAVAILABLE(
    badgeLabel = "UNAVAILABLE",
    title = "Biometric Sensor Busy",
    explanation = "The biometric sensor is temporarily unavailable or busy. Please use your master PIN, Password, or Pattern.",
    isHardwarePresent = true,
    isEnrolled = false
  ),
  SECURITY_UPDATE_REQUIRED(
    badgeLabel = "UPDATE REQUIRED",
    title = "Security Patch Needed",
    explanation = "A system security update is required before the biometric sensor can be used safely.",
    isHardwarePresent = true,
    isEnrolled = false
  ),
  UNSUPPORTED(
    badgeLabel = "UNSUPPORTED",
    title = "Biometric Auth Unsupported",
    explanation = "Biometric authentication is not supported under the current Android system configuration.",
    isHardwarePresent = false,
    isEnrolled = false
  )
}

sealed class BiometricAuthState {
  data object Idle : BiometricAuthState()
  data object Authenticating : BiometricAuthState()
  data class Success(val timestamp: Long = System.currentTimeMillis()) : BiometricAuthState()
  data class Failed(val message: String) : BiometricAuthState()
  data class Cancelled(val message: String) : BiometricAuthState()
  data class TemporarilyLockedOut(val message: String) : BiometricAuthState()
  data class PermanentlyLockedOut(val message: String) : BiometricAuthState()
  data class Unavailable(val message: String) : BiometricAuthState()
}

class BiometricRepository(context: Context) {
  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val authRepository by lazy { AuthRepository.getInstance(appContext) }
  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }

  private var simulatedHardwareStatusForTest: BiometricHardwareStatus? = null
  private var simulatedBatterySaverForTest: Boolean? = null

  private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false))
  val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

  private val _selectedUnlockAnimationId = MutableStateFlow(
    prefs.getInt(KEY_UNLOCK_ANIMATION_ID, DEFAULT_UNLOCK_ANIMATION_ID)
  )
  val selectedUnlockAnimationId: StateFlow<Int> = _selectedUnlockAnimationId.asStateFlow()

  private val _authState = MutableStateFlow<BiometricAuthState>(BiometricAuthState.Idle)
  val authState: StateFlow<BiometricAuthState> = _authState.asStateFlow()

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    when (key) {
      KEY_BIOMETRIC_ENABLED -> _isBiometricEnabled.value = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
      KEY_UNLOCK_ANIMATION_ID -> _selectedUnlockAnimationId.value =
        prefs.getInt(KEY_UNLOCK_ANIMATION_ID, DEFAULT_UNLOCK_ANIMATION_ID)
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
  }

  /**
   * Queries official AndroidX BiometricManager for fingerprint/face availability and enrollment.
   */
  fun getHardwareStatus(): BiometricHardwareStatus {
    simulatedHardwareStatusForTest?.let { return it }

    return try {
      val biometricManager = BiometricManager.from(appContext)
      val authenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
      when (biometricManager.canAuthenticate(authenticators)) {
        BiometricManager.BIOMETRIC_SUCCESS -> BiometricHardwareStatus.AVAILABLE
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricHardwareStatus.NOT_ENROLLED
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricHardwareStatus.NO_HARDWARE
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricHardwareStatus.HARDWARE_UNAVAILABLE
        BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricHardwareStatus.SECURITY_UPDATE_REQUIRED
        else -> BiometricHardwareStatus.UNSUPPORTED
      }
    } catch (_: Exception) {
      BiometricHardwareStatus.UNSUPPORTED
    }
  }

  /**
   * Returns true only when:
   * 1. A master PIN/Password/Pattern is configured as fallback,
   * 2. User has enabled Biometric Unlock,
   * 3. Hardware is AVAILABLE and has enrolled biometrics,
   * 4. System is not currently in biometric lockout.
   */
  fun canUseBiometricUnlock(): Boolean {
    val state = _authState.value
    val isLockedOut = state is BiometricAuthState.TemporarilyLockedOut ||
      state is BiometricAuthState.PermanentlyLockedOut
    return _isBiometricEnabled.value &&
      authRepository.isConfigured &&
      getHardwareStatus() == BiometricHardwareStatus.AVAILABLE &&
      !isLockedOut
  }

  /**
   * Enables or disables Biometric Unlock preference locally.
   * Requires a configured master credential and available/enrolled biometric hardware to enable.
   */
  fun setBiometricEnabled(enabled: Boolean): Boolean {
    if (enabled) {
      if (!authRepository.isConfigured) {
        return false
      }
      val status = getHardwareStatus()
      if (status != BiometricHardwareStatus.AVAILABLE) {
        securityEventRepo.recordBiometricUnavailable(status.explanation)
        return false
      }
    }

    prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).commit()
    _isBiometricEnabled.value = enabled
    if (!enabled) {
      _authState.value = BiometricAuthState.Idle
    }

    securityEventRepo.logEvent(
      title = if (enabled) "Biometric Unlock Enabled" else "Biometric Unlock Disabled",
      description = if (enabled) {
        "System biometric authentication (Fingerprint/Face) enabled alongside master credential."
      } else {
        "Biometric authentication disabled by user; master credential required."
      },
      type = SecurityEventType.SYSTEM,
      authMethod = "Biometric"
    )
    return true
  }

  /**
   * Persists the selected unlock animation preset ID (1..30) from Animation Studio.
   */
  fun setSelectedUnlockAnimationId(presetId: Int) {
    val validId = presetId.coerceIn(1, 30)
    prefs.edit().putInt(KEY_UNLOCK_ANIMATION_ID, validId).commit()
    _selectedUnlockAnimationId.value = validId
  }

  /**
   * Checks whether Android Battery Saver Mode or the app's Battery Saver preference is active.
   */
  fun isBatterySaverActive(): Boolean {
    simulatedBatterySaverForTest?.let { return it }
    if (ThemeRepository.getInstance(appContext).batterySaverEnabled.value) {
      return true
    }
    return try {
      val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
      powerManager?.isPowerSaveMode == true
    } catch (_: Exception) {
      false
    }
  }

  /**
   * Resets transient biometric prompt state (e.g. when navigating away or returning from background).
   * Preserves lockout state if the OS reported lockout until cleared by successful master credential auth.
   */
  fun resetTransientState() {
    val current = _authState.value
    if (current !is BiometricAuthState.TemporarilyLockedOut &&
      current !is BiometricAuthState.PermanentlyLockedOut
    ) {
      _authState.value = BiometricAuthState.Idle
    }
  }

  /**
   * Clears lockout state after the user successfully verifies their real master PIN/Password/Pattern.
   */
  fun clearBiometricLockoutOnMasterSuccess() {
    _authState.value = BiometricAuthState.Idle
  }

  /**
   * Handles genuine system BiometricPrompt.AuthenticationCallback success.
   */
  fun handleAuthenticationSucceeded() {
    _authState.value = BiometricAuthState.Success()
    securityEventRepo.recordAuthSuccess("Biometric")
  }

  /**
   * Handles genuine system BiometricPrompt.AuthenticationCallback failure (unrecognized print/face).
   */
  fun handleAuthenticationFailed() {
    val message = "Biometric not recognized. Try again or use your master credential."
    _authState.value = BiometricAuthState.Failed(message)
    securityEventRepo.recordBiometricFailure()
  }

  /**
   * Handles genuine system BiometricPrompt.AuthenticationCallback error codes.
   */
  fun handleAuthenticationError(errorCode: Int, errString: CharSequence) {
    val errorText = errString.toString().ifBlank { "Biometric authentication error ($errorCode)" }
    when (errorCode) {
      BiometricPrompt.ERROR_USER_CANCELED,
      BiometricPrompt.ERROR_NEGATIVE_BUTTON,
      BiometricPrompt.ERROR_CANCELED -> {
        val msg = "Biometric authentication cancelled. Enter your master credential to continue."
        _authState.value = BiometricAuthState.Cancelled(msg)
        securityEventRepo.recordBiometricCancelled()
      }

      BiometricPrompt.ERROR_LOCKOUT -> {
        val msg = "Too many failed biometric attempts. Biometric sensor locked for 30 seconds. Use your master PIN, Password, or Pattern."
        _authState.value = BiometricAuthState.TemporarilyLockedOut(msg)
        securityEventRepo.logEvent(
          title = "Biometric Temporary Lockout",
          description = msg,
          type = SecurityEventType.ALERT,
          authMethod = "Biometric",
          details = "Android OS enforced a 30-second biometric sensor cooldown (ERROR_LOCKOUT)."
        )
      }

      BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
        val msg = "Biometric authentication is disabled due to excessive failed attempts. Unlock with your master PIN, Password, or Pattern."
        _authState.value = BiometricAuthState.PermanentlyLockedOut(msg)
        securityEventRepo.logEvent(
          title = "Biometric Permanent Lockout",
          description = msg,
          type = SecurityEventType.ALERT,
          authMethod = "Biometric",
          details = "Android OS enforced strong-auth fallback (ERROR_LOCKOUT_PERMANENT)."
        )
      }

      BiometricPrompt.ERROR_NO_BIOMETRICS -> {
        val msg = "No fingerprints or face credentials are enrolled on this device."
        _authState.value = BiometricAuthState.Unavailable(msg)
        securityEventRepo.recordBiometricUnavailable(msg)
      }

      BiometricPrompt.ERROR_HW_NOT_PRESENT,
      BiometricPrompt.ERROR_HW_UNAVAILABLE,
      BiometricPrompt.ERROR_SECURITY_UPDATE_REQUIRED -> {
        _authState.value = BiometricAuthState.Unavailable(errorText)
        securityEventRepo.recordBiometricUnavailable(errorText)
      }

      else -> {
        _authState.value = BiometricAuthState.Unavailable(errorText)
        securityEventRepo.recordBiometricUnavailable(errorText)
      }
    }
  }

  /**
   * Launches the official AndroidX BiometricPrompt dialog on a FragmentActivity.
   */
  fun launchSystemBiometricPrompt(
    activity: FragmentActivity,
    title: String = "Cyber Reactor Biometric Unlock",
    subtitle: String = "Verify identity using Fingerprint or Face",
    description: String = "Touch the fingerprint sensor or look at the camera to authenticate.",
    negativeButtonText: String = "Use Master Credential",
    onSuccess: () -> Unit,
    onErrorOrCancel: (String) -> Unit = {}
  ) {
    val status = getHardwareStatus()
    if (status != BiometricHardwareStatus.AVAILABLE) {
      handleAuthenticationError(BiometricPrompt.ERROR_HW_UNAVAILABLE, status.explanation)
      onErrorOrCancel(status.explanation)
      return
    }

    if (!authRepository.isConfigured) {
      val msg = "Set up a master PIN, Password, or Pattern before using Biometric Unlock."
      _authState.value = BiometricAuthState.Unavailable(msg)
      onErrorOrCancel(msg)
      return
    }

    _authState.value = BiometricAuthState.Authenticating
    val executor = ContextCompat.getMainExecutor(activity)

    val callback = object : BiometricPrompt.AuthenticationCallback() {
      override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
        super.onAuthenticationSucceeded(result)
        handleAuthenticationSucceeded()
        onSuccess()
      }

      override fun onAuthenticationFailed() {
        super.onAuthenticationFailed()
        handleAuthenticationFailed()
      }

      override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
        super.onAuthenticationError(errorCode, errString)
        handleAuthenticationError(errorCode, errString)
        onErrorOrCancel(errString.toString())
      }
    }

    val biometricPrompt = BiometricPrompt(activity, executor, callback)
    val promptInfo = BiometricPrompt.PromptInfo.Builder()
      .setTitle(title)
      .setSubtitle(subtitle)
      .setDescription(description)
      .setAllowedAuthenticators(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
          BiometricManager.Authenticators.BIOMETRIC_WEAK
      )
      .setNegativeButtonText(negativeButtonText)
      .setConfirmationRequired(false)
      .build()

    biometricPrompt.authenticate(promptInfo)
  }

  fun setSimulatedHardwareStatusForTest(status: BiometricHardwareStatus?) {
    simulatedHardwareStatusForTest = status
  }

  fun setSimulatedBatterySaverForTest(active: Boolean?) {
    simulatedBatterySaverForTest = active
  }

  fun clearForTest() {
    simulatedHardwareStatusForTest = null
    simulatedBatterySaverForTest = null
    prefs.edit().clear().commit()
    _isBiometricEnabled.value = false
    _selectedUnlockAnimationId.value = DEFAULT_UNLOCK_ANIMATION_ID
    _authState.value = BiometricAuthState.Idle
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_biometric"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_unlock_enabled"
    private const val KEY_UNLOCK_ANIMATION_ID = "selected_unlock_animation_id"
    const val DEFAULT_UNLOCK_ANIMATION_ID = 2 // Titan Gear Unlock

    @Volatile
    private var instance: BiometricRepository? = null

    fun getInstance(context: Context): BiometricRepository {
      return instance ?: synchronized(this) {
        instance ?: BiometricRepository(context).also { instance = it }
      }
    }
  }
}
