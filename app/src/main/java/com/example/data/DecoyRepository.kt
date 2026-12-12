package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.SecurityEventType
import com.example.security.AuthCrypto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Arrays

class DecoyRepository(context: Context) {
  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _isDecoyEnabled = MutableStateFlow(readDecoyEnabled())
  val isDecoyEnabled: StateFlow<Boolean> = _isDecoyEnabled.asStateFlow()

  private val _isDecoySessionActive = MutableStateFlow(false)
  val isDecoySessionActive: StateFlow<Boolean> = _isDecoySessionActive.asStateFlow()

  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }

  fun enterDecoySession() {
    _isDecoySessionActive.value = true
    SettingsProtectionManager.getInstance().lockSession()
  }

  fun exitDecoySession() {
    _isDecoySessionActive.value = false
  }

  private fun readDecoyEnabled(): Boolean {
    return prefs.getBoolean(KEY_DECOY_ENABLED, false) && hasDecoyPin()
  }

  fun hasDecoyPin(): Boolean {
    val salt = prefs.getString(KEY_DECOY_SALT, null)
    val hash = prefs.getString(KEY_DECOY_HASH, null)
    return !salt.isNullOrEmpty() && !hash.isNullOrEmpty()
  }

  fun getStoredSalt(): String? = prefs.getString(KEY_DECOY_SALT, null)
  fun getStoredHash(): String? = prefs.getString(KEY_DECOY_HASH, null)

  fun setupDecoyPin(pinChars: CharArray): Boolean {
    if (pinChars.size < 4) {
      Arrays.fill(pinChars, '0')
      return false
    }

    return try {
      val salt = AuthCrypto.generateSalt()
      val hash = AuthCrypto.hashCredential(pinChars, salt)

      val saltBase64 = AuthCrypto.toBase64(salt)
      val hashBase64 = AuthCrypto.toBase64(hash)

      prefs.edit()
        .putString(KEY_DECOY_SALT, saltBase64)
        .putString(KEY_DECOY_HASH, hashBase64)
        .putBoolean(KEY_DECOY_ENABLED, true)
        .commit()

      _isDecoyEnabled.value = true

      securityEventRepo.logEvent(
        title = "Decoy PIN Configured",
        description = "Decoy diversion profile configured and activated",
        type = SecurityEventType.SYSTEM,
        authMethod = "Decoy System",
        details = "A separate cryptographic decoy PIN was successfully stored with salted hash."
      )
      true
    } catch (_: Exception) {
      false
    } finally {
      Arrays.fill(pinChars, '0')
    }
  }

  fun verifyDecoyPin(pinChars: CharArray): Boolean {
    if (!_isDecoyEnabled.value || !hasDecoyPin()) {
      Arrays.fill(pinChars, '0')
      return false
    }

    val saltBase64 = prefs.getString(KEY_DECOY_SALT, null)
    val hashBase64 = prefs.getString(KEY_DECOY_HASH, null)

    if (saltBase64.isNullOrEmpty() || hashBase64.isNullOrEmpty()) {
      Arrays.fill(pinChars, '0')
      return false
    }

    return try {
      val salt = AuthCrypto.fromBase64(saltBase64)
      val expectedHash = AuthCrypto.fromBase64(hashBase64)
      AuthCrypto.verifyCredential(pinChars, salt, expectedHash)
    } catch (_: Exception) {
      false
    } finally {
      Arrays.fill(pinChars, '0')
    }
  }

  fun setDecoyEnabled(enabled: Boolean): Boolean {
    if (enabled && !hasDecoyPin()) {
      return false
    }
    prefs.edit().putBoolean(KEY_DECOY_ENABLED, enabled).commit()
    _isDecoyEnabled.value = enabled
    if (!enabled) {
      _isDecoySessionActive.value = false
    }

    securityEventRepo.logEvent(
      title = if (enabled) "Decoy Mode Armed" else "Decoy Mode Disarmed",
      description = "Decoy PIN diversion feature toggled to $enabled",
      type = SecurityEventType.SYSTEM,
      authMethod = "Decoy System"
    )
    return true
  }

  fun removeDecoyPin(): Boolean {
    prefs.edit()
      .remove(KEY_DECOY_SALT)
      .remove(KEY_DECOY_HASH)
      .putBoolean(KEY_DECOY_ENABLED, false)
      .commit()

    _isDecoyEnabled.value = false
    _isDecoySessionActive.value = false

    securityEventRepo.logEvent(
      title = "Decoy Profile Cleared",
      description = "Decoy PIN configuration removed",
      type = SecurityEventType.SYSTEM,
      authMethod = "Decoy System"
    )
    return true
  }

  fun clearDecoyData() {
    prefs.edit().clear().commit()
    _isDecoyEnabled.value = false
    _isDecoySessionActive.value = false
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_decoy"
    private const val KEY_DECOY_ENABLED = "decoy_enabled"
    private const val KEY_DECOY_SALT = "decoy_salt"
    private const val KEY_DECOY_HASH = "decoy_hash"

    @Volatile
    private var instance: DecoyRepository? = null

    fun getInstance(context: Context): DecoyRepository {
      return instance ?: synchronized(this) {
        instance ?: DecoyRepository(context).also { instance = it }
      }
    }
  }
}
