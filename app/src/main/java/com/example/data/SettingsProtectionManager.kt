package com.example.data

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsProtectionManager private constructor() {
  private val _isSessionUnlocked = MutableStateFlow(false)
  val isSessionUnlocked: StateFlow<Boolean> = _isSessionUnlocked.asStateFlow()

  private var sessionExpiryElapsedRealtime: Long = 0L

  fun isSessionActive(): Boolean {
    if (!_isSessionUnlocked.value) return false
    val now = SystemClock.elapsedRealtime()
    return if (now < sessionExpiryElapsedRealtime) {
      true
    } else {
      _isSessionUnlocked.value = false
      false
    }
  }

  fun unlockSession(durationSeconds: Long = DEFAULT_SESSION_DURATION_SECONDS) {
    sessionExpiryElapsedRealtime = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)
    _isSessionUnlocked.value = true
  }

  fun lockSession() {
    sessionExpiryElapsedRealtime = 0L
    _isSessionUnlocked.value = false
  }

  fun getRemainingSeconds(): Int {
    if (!_isSessionUnlocked.value) return 0
    val now = SystemClock.elapsedRealtime()
    val remaining = ((sessionExpiryElapsedRealtime - now) / 1000L).toInt()
    return if (remaining > 0) remaining else {
      _isSessionUnlocked.value = false
      0
    }
  }

  companion object {
    const val DEFAULT_SESSION_DURATION_SECONDS = 120L // 2 minutes

    @Volatile
    private var instance: SettingsProtectionManager? = null

    fun getInstance(): SettingsProtectionManager {
      return instance ?: synchronized(this) {
        instance ?: SettingsProtectionManager().also { instance = it }
      }
    }
  }
}
