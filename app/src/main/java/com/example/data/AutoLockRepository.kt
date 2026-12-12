package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import com.example.data.model.SecurityEventType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AutoLockRepository(context: Context) {
  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private var inactivityJob: Job? = null

  private val _lockOnExit = MutableStateFlow(prefs.getBoolean(KEY_LOCK_ON_EXIT, DEFAULT_LOCK_ON_EXIT))
  val lockOnExit: StateFlow<Boolean> = _lockOnExit.asStateFlow()

  private val _inactivityTimeoutSeconds =
    MutableStateFlow(prefs.getInt(KEY_INACTIVITY_TIMEOUT, DEFAULT_INACTIVITY_TIMEOUT))
  val inactivityTimeoutSeconds: StateFlow<Int> = _inactivityTimeoutSeconds.asStateFlow()

  private val _requireAuthForSettings =
    MutableStateFlow(prefs.getBoolean(KEY_REQUIRE_AUTH_SETTINGS, DEFAULT_REQUIRE_AUTH_SETTINGS))
  val requireAuthForSettings: StateFlow<Boolean> = _requireAuthForSettings.asStateFlow()

  private val _lockOnScreenOff =
    MutableStateFlow(prefs.getBoolean(KEY_LOCK_ON_SCREEN_OFF, DEFAULT_LOCK_ON_SCREEN_OFF))
  val lockOnScreenOff: StateFlow<Boolean> = _lockOnScreenOff.asStateFlow()

  private val _uninstallProtectionEnabled =
    MutableStateFlow(prefs.getBoolean(KEY_UNINSTALL_PROTECTION, DEFAULT_UNINSTALL_PROTECTION))
  val uninstallProtectionEnabled: StateFlow<Boolean> = _uninstallProtectionEnabled.asStateFlow()

  private val _isAppLocked = MutableStateFlow(false)
  val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

  private var lastActivityTimeMillis = SystemClock.elapsedRealtime()
  private var backgroundTimestamp = 0L

  private val securityEventRepo by lazy { SecurityEventRepository.getInstance(appContext) }

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    when (key) {
      KEY_LOCK_ON_EXIT -> _lockOnExit.value = prefs.getBoolean(KEY_LOCK_ON_EXIT, DEFAULT_LOCK_ON_EXIT)
      KEY_INACTIVITY_TIMEOUT -> _inactivityTimeoutSeconds.value =
        prefs.getInt(KEY_INACTIVITY_TIMEOUT, DEFAULT_INACTIVITY_TIMEOUT)
      KEY_REQUIRE_AUTH_SETTINGS -> _requireAuthForSettings.value =
        prefs.getBoolean(KEY_REQUIRE_AUTH_SETTINGS, DEFAULT_REQUIRE_AUTH_SETTINGS)
      KEY_LOCK_ON_SCREEN_OFF -> _lockOnScreenOff.value =
        prefs.getBoolean(KEY_LOCK_ON_SCREEN_OFF, DEFAULT_LOCK_ON_SCREEN_OFF)
      KEY_UNINSTALL_PROTECTION -> _uninstallProtectionEnabled.value =
        prefs.getBoolean(KEY_UNINSTALL_PROTECTION, DEFAULT_UNINSTALL_PROTECTION)
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
    restartInactivityMonitor()
  }

  fun recordUserActivity() {
    lastActivityTimeMillis = SystemClock.elapsedRealtime()
  }

  fun getLastActivityTime(): Long = lastActivityTimeMillis

  fun setLockOnExit(enabled: Boolean) {
    val changed = _lockOnExit.value != enabled
    prefs.edit().putBoolean(KEY_LOCK_ON_EXIT, enabled).commit()
    _lockOnExit.value = enabled
    if (changed) {
      securityEventRepo.logEvent(
        title = "Auto-Lock Policy Updated",
        description = "Lock on App Exit set to ${if (enabled) "Enabled" else "Disabled"}.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Auto-Lock Engine"
      )
    }
  }

  fun setInactivityTimeoutSeconds(seconds: Int) {
    val valid = if (seconds in VALID_TIMEOUTS) seconds else DEFAULT_INACTIVITY_TIMEOUT
    val changed = _inactivityTimeoutSeconds.value != valid
    prefs.edit().putInt(KEY_INACTIVITY_TIMEOUT, valid).commit()
    _inactivityTimeoutSeconds.value = valid
    restartInactivityMonitor()
    if (changed) {
      val label = if (valid == 0) "Immediate" else "${valid}s"
      securityEventRepo.logEvent(
        title = "Inactivity Timeout Updated",
        description = "Auto-lock inactivity timer configured to $label.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Auto-Lock Engine"
      )
    }
  }

  fun setRequireAuthForSettings(enabled: Boolean) {
    val changed = _requireAuthForSettings.value != enabled
    prefs.edit().putBoolean(KEY_REQUIRE_AUTH_SETTINGS, enabled).commit()
    _requireAuthForSettings.value = enabled
    if (changed) {
      securityEventRepo.logEvent(
        title = "Settings Protection Updated",
        description = "Require authentication for sensitive settings set to ${if (enabled) "Enabled" else "Disabled"}.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Policy Engine"
      )
    }
  }

  fun setLockOnScreenOff(enabled: Boolean) {
    val changed = _lockOnScreenOff.value != enabled
    prefs.edit().putBoolean(KEY_LOCK_ON_SCREEN_OFF, enabled).commit()
    _lockOnScreenOff.value = enabled
    if (changed) {
      securityEventRepo.logEvent(
        title = "Screen-Off Lock Updated",
        description = "Lock when device screen turns off set to ${if (enabled) "Enabled" else "Disabled"}.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Auto-Lock Engine"
      )
    }
  }

  fun setUninstallProtectionEnabled(enabled: Boolean) {
    val changed = _uninstallProtectionEnabled.value != enabled
    prefs.edit().putBoolean(KEY_UNINSTALL_PROTECTION, enabled).commit()
    _uninstallProtectionEnabled.value = enabled
    if (changed) {
      securityEventRepo.logEvent(
        title = "Uninstall Protection Updated",
        description = "Anti-Uninstall & Package Installer Lock set to ${if (enabled) "Enabled" else "Disabled"}.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Uninstall Protection"
      )
    }
  }

  fun lockApp(reason: String = "Auto-Lock Policy Engaged") {
    _isAppLocked.value = true
    securityEventRepo.logEvent(
      title = "Auto-Lock Triggered",
      description = reason,
      type = SecurityEventType.SYSTEM,
      authMethod = "Auto-Lock Engine"
    )
  }

  fun unlockApp() {
    _isAppLocked.value = false
    recordUserActivity()
    restartInactivityMonitor()
  }

  fun onAppBackgrounded() {
    backgroundTimestamp = SystemClock.elapsedRealtime()
    inactivityJob?.cancel()
    inactivityJob = null
    SettingsProtectionManager.getInstance().lockSession()
    if (_lockOnExit.value) {
      _isAppLocked.value = true
    }
  }

  fun onAppForegrounded(): Boolean {
    val now = SystemClock.elapsedRealtime()
    var shouldLock = false

    if (_lockOnExit.value && backgroundTimestamp > 0L) {
      shouldLock = true
    } else {
      val timeoutSeconds = _inactivityTimeoutSeconds.value
      if (timeoutSeconds == 0 && backgroundTimestamp > 0L) {
        shouldLock = true
      } else if (timeoutSeconds > 0 && backgroundTimestamp > 0L) {
        val elapsedSinceBackground = now - backgroundTimestamp
        if (elapsedSinceBackground >= timeoutSeconds * 1000L) {
          shouldLock = true
        }
      }
    }

    if (shouldLock) {
      lockApp("App restored from background state under auto-lock policy")
    } else {
      recordUserActivity()
      restartInactivityMonitor()
    }
    return shouldLock
  }

  fun onScreenOff() {
    if (_lockOnScreenOff.value) {
      lockApp("Device display was turned off")
    }
  }

  fun checkInactivityShouldLock(): Boolean {
    val timeoutSeconds = _inactivityTimeoutSeconds.value
    if (timeoutSeconds <= 0) return false
    val elapsed = SystemClock.elapsedRealtime() - lastActivityTimeMillis
    return elapsed >= (timeoutSeconds * 1000L)
  }

  private fun restartInactivityMonitor() {
    inactivityJob?.cancel()
    val timeoutSeconds = _inactivityTimeoutSeconds.value
    if (timeoutSeconds <= 0) return

    inactivityJob = scope.launch {
      while (true) {
        delay(5000L) // Poll every 5s to avoid tight loop
        if (checkInactivityShouldLock() && !_isAppLocked.value) {
          lockApp("Inactivity timeout of ${timeoutSeconds}s exceeded")
          break
        }
      }
    }
  }

  fun dispose() {
    inactivityJob?.cancel()
    inactivityJob = null
  }

  fun resetToDefaults() {
    prefs.edit()
      .putBoolean(KEY_LOCK_ON_EXIT, DEFAULT_LOCK_ON_EXIT)
      .putInt(KEY_INACTIVITY_TIMEOUT, DEFAULT_INACTIVITY_TIMEOUT)
      .putBoolean(KEY_REQUIRE_AUTH_SETTINGS, DEFAULT_REQUIRE_AUTH_SETTINGS)
      .putBoolean(KEY_LOCK_ON_SCREEN_OFF, DEFAULT_LOCK_ON_SCREEN_OFF)
      .putBoolean(KEY_UNINSTALL_PROTECTION, DEFAULT_UNINSTALL_PROTECTION)
      .commit()

    _lockOnExit.value = DEFAULT_LOCK_ON_EXIT
    _inactivityTimeoutSeconds.value = DEFAULT_INACTIVITY_TIMEOUT
    _requireAuthForSettings.value = DEFAULT_REQUIRE_AUTH_SETTINGS
    _lockOnScreenOff.value = DEFAULT_LOCK_ON_SCREEN_OFF
    _uninstallProtectionEnabled.value = DEFAULT_UNINSTALL_PROTECTION
    _isAppLocked.value = false
    restartInactivityMonitor()
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_autolock"
    private const val KEY_LOCK_ON_EXIT = "lock_on_exit"
    private const val KEY_INACTIVITY_TIMEOUT = "inactivity_timeout_seconds"
    private const val KEY_REQUIRE_AUTH_SETTINGS = "require_auth_for_settings"
    private const val KEY_LOCK_ON_SCREEN_OFF = "lock_on_screen_off"
    private const val KEY_UNINSTALL_PROTECTION = "uninstall_protection_enabled"

    const val DEFAULT_LOCK_ON_EXIT = true
    const val DEFAULT_INACTIVITY_TIMEOUT = 30 // 30 seconds
    const val DEFAULT_REQUIRE_AUTH_SETTINGS = true
    const val DEFAULT_LOCK_ON_SCREEN_OFF = true
    const val DEFAULT_UNINSTALL_PROTECTION = true

    val VALID_TIMEOUTS = listOf(0, 15, 30, 60, 300) // 0s=Immediate, 15s, 30s, 1m, 5m

    @Volatile
    private var instance: AutoLockRepository? = null

    fun getInstance(context: Context): AutoLockRepository {
      return instance ?: synchronized(this) {
        instance ?: AutoLockRepository(context).also { instance = it }
      }
    }
  }
}
