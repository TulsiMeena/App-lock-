package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AuthMethod
import com.example.security.AuthCrypto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Arrays

sealed class VerifyResult {
  data object Success : VerifyResult()
  data object DecoySuccess : VerifyResult()
  data class Incorrect(val attemptsLeft: Int) : VerifyResult()
  data class LockedOut(val remainingSeconds: Int) : VerifyResult()
  data object NotConfigured : VerifyResult()
  data object CorruptedData : VerifyResult()
}

class AuthRepository(context: Context) {
  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _authMethod = MutableStateFlow(readStoredMethod())
  val authMethod: StateFlow<AuthMethod> = _authMethod.asStateFlow()

  private val _configuredPinLength = MutableStateFlow(getConfiguredPinLength())
  val configuredPinLength: StateFlow<Int> = _configuredPinLength.asStateFlow()

  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }
  private val decoyRepo by lazy { DecoyRepository.getInstance(appContext) }

  val isConfigured: Boolean
    get() = _authMethod.value != AuthMethod.NONE && hasStoredCredential()

  private fun readStoredMethod(): AuthMethod {
    val methodName = prefs.getString(KEY_METHOD, AuthMethod.NONE.name)
    val method = try {
      AuthMethod.valueOf(methodName ?: AuthMethod.NONE.name)
    } catch (_: Exception) {
      AuthMethod.NONE
    }
    return if (method != AuthMethod.NONE && hasStoredCredential()) {
      method
    } else {
      AuthMethod.NONE
    }
  }

  private fun hasStoredCredential(): Boolean {
    val salt = prefs.getString(KEY_SALT, null)
    val hash = prefs.getString(KEY_HASH, null)
    return !salt.isNullOrEmpty() && !hash.isNullOrEmpty()
  }

  fun getConfiguredPinLength(): Int {
    return prefs.getInt(KEY_PIN_LENGTH, 4).coerceIn(4, 8)
  }

  fun getLockoutRemainingSeconds(): Int {
    val lockoutUntil = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
    val now = System.currentTimeMillis()
    return if (lockoutUntil > now) {
      val remaining = ((lockoutUntil - now) / 1000L).toInt() + 1
      remaining.coerceAtLeast(1)
    } else {
      0
    }
  }

  fun setupCredential(method: AuthMethod, credentialChars: CharArray): Boolean {
    if (method == AuthMethod.NONE || credentialChars.isEmpty()) return false

    return try {
      val salt = AuthCrypto.generateSalt()
      val hash = AuthCrypto.hashCredential(credentialChars, salt)

      val editor = prefs.edit()
        .putString(KEY_METHOD, method.name)
        .putString(KEY_SALT, AuthCrypto.toBase64(salt))
        .putString(KEY_HASH, AuthCrypto.toBase64(hash))
        .putInt(KEY_FAILED_ATTEMPTS, 0)
        .putLong(KEY_LOCKOUT_UNTIL, 0L)
      if (method == AuthMethod.PIN) {
        editor.putInt(KEY_PIN_LENGTH, credentialChars.size.coerceIn(4, 8))
      } else {
        editor.remove(KEY_PIN_LENGTH)
      }
      editor.commit()

      _authMethod.value = method
      _configuredPinLength.value = getConfiguredPinLength()
      AppLockEnforcementEngine.getInstance(appContext).clearAllSessions()
      securityEventRepo.logEvent(
        title = "Credential Configured",
        description = "Configured master security credential using ${method.displayName}",
        type = com.example.data.model.SecurityEventType.AUTH
      )
      true
    } catch (_: Exception) {
      false
    } finally {
      Arrays.fill(credentialChars, '0')
    }
  }

  fun verifyCredential(credentialChars: CharArray, allowDecoy: Boolean = true): VerifyResult {
    val remainingLockout = getLockoutRemainingSeconds()
    if (remainingLockout > 0) {
      Arrays.fill(credentialChars, '0')
      return VerifyResult.LockedOut(remainingLockout)
    }

    if (!isConfigured) {
      Arrays.fill(credentialChars, '0')
      return VerifyResult.NotConfigured
    }

    val copyForDecoy = if (allowDecoy && decoyRepo.isDecoyEnabled.value && decoyRepo.hasDecoyPin()) {
      credentialChars.copyOf()
    } else {
      null
    }

    val saltBase64 = prefs.getString(KEY_SALT, null)
    val hashBase64 = prefs.getString(KEY_HASH, null)

    if (saltBase64.isNullOrEmpty() || hashBase64.isNullOrEmpty()) {
      copyForDecoy?.let { Arrays.fill(it, '0') }
      Arrays.fill(credentialChars, '0')
      return VerifyResult.CorruptedData
    }

    val isValid = try {
      val salt = AuthCrypto.fromBase64(saltBase64)
      val expectedHash = AuthCrypto.fromBase64(hashBase64)
      AuthCrypto.verifyCredential(credentialChars, salt, expectedHash)
    } catch (_: Exception) {
      false
    } finally {
      Arrays.fill(credentialChars, '0')
    }

    if (isValid) {
      copyForDecoy?.let { Arrays.fill(it, '0') }
      // Reset failed attempts & lockout
      prefs.edit()
        .putInt(KEY_FAILED_ATTEMPTS, 0)
        .putLong(KEY_LOCKOUT_UNTIL, 0L)
        .commit()
      decoyRepo.exitDecoySession()
      securityEventRepo.recordAuthSuccess(_authMethod.value.displayName)
      BiometricRepository.getInstance(appContext).clearBiometricLockoutOnMasterSuccess()
      return VerifyResult.Success
    }

    // Check if decoy PIN matches when allowed
    if (copyForDecoy != null) {
      val isDecoyValid = decoyRepo.verifyDecoyPin(copyForDecoy) // Clears copyForDecoy internally
      if (isDecoyValid) {
        decoyRepo.enterDecoySession()
        securityEventRepo.logEvent(
          title = "Decoy Access Engaged",
          description = "Decoy diversion profile entered; launching restricted environment.",
          type = com.example.data.model.SecurityEventType.DECOY_ENGAGED,
          authMethod = "Decoy PIN",
          details = "Decoy PIN validated. Safe diversion container activated without exposing master vault."
        )
        return VerifyResult.DecoySuccess
      }
    }

    val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
    return if (attempts >= MAX_FAILED_ATTEMPTS) {
      val lockoutUntil = System.currentTimeMillis() + (LOCKOUT_DURATION_SECONDS * 1000L)
      prefs.edit()
        .putInt(KEY_FAILED_ATTEMPTS, attempts)
        .putLong(KEY_LOCKOUT_UNTIL, lockoutUntil)
        .commit()
      securityEventRepo.recordAuthFailure(_authMethod.value, 0)
      securityEventRepo.logEvent(
        title = "Security Lockout Triggered",
        description = "Max failed attempts reached ($attempts/$MAX_FAILED_ATTEMPTS). Cooling down for ${LOCKOUT_DURATION_SECONDS}s",
        type = com.example.data.model.SecurityEventType.ALERT,
        authMethod = _authMethod.value.displayName,
        details = "Brute force defense engaged. Temporary $LOCKOUT_DURATION_SECONDS-second cooldown enforced."
      )
      VerifyResult.LockedOut(LOCKOUT_DURATION_SECONDS)
    } else {
      prefs.edit().putInt(KEY_FAILED_ATTEMPTS, attempts).commit()
      val attemptsLeft = (MAX_FAILED_ATTEMPTS - attempts).coerceAtLeast(1)
      securityEventRepo.recordAuthFailure(_authMethod.value, attemptsLeft)
      VerifyResult.Incorrect(attemptsLeft)
    }
  }

  fun recordExternalFailedAttempt(methodLabel: String = _authMethod.value.displayName): VerifyResult {
    val remainingLockout = getLockoutRemainingSeconds()
    if (remainingLockout > 0) {
      return VerifyResult.LockedOut(remainingLockout)
    }
    val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
    return if (attempts >= MAX_FAILED_ATTEMPTS) {
      val lockoutUntil = System.currentTimeMillis() + (LOCKOUT_DURATION_SECONDS * 1000L)
      prefs.edit()
        .putInt(KEY_FAILED_ATTEMPTS, attempts)
        .putLong(KEY_LOCKOUT_UNTIL, lockoutUntil)
        .commit()
      securityEventRepo.recordAuthFailure(_authMethod.value, 0)
      securityEventRepo.logEvent(
        title = "Security Lockout Triggered",
        description = "Max failed attempts reached ($attempts/$MAX_FAILED_ATTEMPTS) on $methodLabel. Cooling down for ${LOCKOUT_DURATION_SECONDS}s",
        type = com.example.data.model.SecurityEventType.ALERT,
        authMethod = methodLabel,
        details = "Brute force defense engaged. Temporary $LOCKOUT_DURATION_SECONDS-second cooldown enforced."
      )
      VerifyResult.LockedOut(LOCKOUT_DURATION_SECONDS)
    } else {
      prefs.edit().putInt(KEY_FAILED_ATTEMPTS, attempts).commit()
      val attemptsLeft = (MAX_FAILED_ATTEMPTS - attempts).coerceAtLeast(1)
      securityEventRepo.recordAuthFailure(_authMethod.value, attemptsLeft)
      VerifyResult.Incorrect(attemptsLeft)
    }
  }

  fun clearFailedAttemptsOnExternalSuccess() {
    prefs.edit()
      .putInt(KEY_FAILED_ATTEMPTS, 0)
      .remove(KEY_LOCKOUT_UNTIL)
      .commit()
    securityEventRepo.resetConsecutiveFailures()
  }

  fun recordBiometricFailure() {
    securityEventRepo.recordBiometricFailure()
  }

  fun recordBiometricCancelled() {
    securityEventRepo.recordBiometricCancelled()
  }

  fun recordBiometricUnavailable(reason: String = "Biometric sensor unavailable on this device") {
    securityEventRepo.recordBiometricUnavailable(reason)
  }

  fun removeCredential(): Boolean {
    prefs.edit()
      .remove(KEY_METHOD)
      .remove(KEY_SALT)
      .remove(KEY_HASH)
      .remove(KEY_PIN_LENGTH)
      .remove(KEY_FAILED_ATTEMPTS)
      .remove(KEY_LOCKOUT_UNTIL)
      .commit()

    _authMethod.value = AuthMethod.NONE
    _configuredPinLength.value = 4
    AppLockEnforcementEngine.getInstance(appContext).clearAllSessions()
    BiometricRepository.getInstance(appContext).setBiometricEnabled(false)
    securityEventRepo.logEvent(
      title = "Credential Disarmed",
      description = "Master authentication lock removed by user",
      type = com.example.data.model.SecurityEventType.ALERT
    )
    return true
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_auth_secure"
    private const val KEY_METHOD = "auth_method"
    private const val KEY_SALT = "auth_salt"
    private const val KEY_HASH = "auth_hash"
    private const val KEY_PIN_LENGTH = "auth_pin_length"
    private const val KEY_FAILED_ATTEMPTS = "auth_failed_attempts"
    private const val KEY_LOCKOUT_UNTIL = "auth_lockout_until"

    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_SECONDS = 30

    @Volatile
    private var instance: AuthRepository? = null

    fun getInstance(context: Context): AuthRepository {
      return instance ?: synchronized(this) {
        instance ?: AuthRepository(context).also { instance = it }
      }
    }
  }
}
