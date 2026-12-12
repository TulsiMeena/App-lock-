package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AuthMethod
import com.example.data.model.SecurityEvent
import com.example.data.model.SecurityEventType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SecurityEventRepository(context: Context) {
  internal val appContext: Context = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _events = MutableStateFlow(loadStoredEvents())
  val events: StateFlow<List<SecurityEvent>> = _events.asStateFlow()

  private val _intruderThreshold = MutableStateFlow(readIntruderThreshold())
  val intruderThreshold: StateFlow<Int> = _intruderThreshold.asStateFlow()

  private val _consecutiveFailures = MutableStateFlow(prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0))
  val consecutiveFailures: StateFlow<Int> = _consecutiveFailures.asStateFlow()

  private var thresholdAlertFired: Boolean
    get() = prefs.getBoolean(KEY_THRESHOLD_ALERT_FIRED, false)
    set(value) {
      prefs.edit().putBoolean(KEY_THRESHOLD_ALERT_FIRED, value).commit()
    }

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    if (key == KEY_EVENTS_JSON) {
      _events.value = loadStoredEvents()
    } else if (key == KEY_CONSECUTIVE_FAILURES) {
      _consecutiveFailures.value = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0)
    } else if (key == KEY_INTRUDER_THRESHOLD) {
      _intruderThreshold.value = readIntruderThreshold()
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
  }

  private fun readIntruderThreshold(): Int {
    val stored = prefs.getInt(KEY_INTRUDER_THRESHOLD, DEFAULT_INTRUDER_THRESHOLD)
    return if (stored in 1..20) stored else DEFAULT_INTRUDER_THRESHOLD
  }

  fun setIntruderThreshold(threshold: Int) {
    val clamped = threshold.coerceIn(1, 20)
    val previous = _intruderThreshold.value
    val alreadyStored = prefs.contains(KEY_INTRUDER_THRESHOLD)
    prefs.edit().putInt(KEY_INTRUDER_THRESHOLD, clamped).commit()
    _intruderThreshold.value = clamped

    if (!alreadyStored || previous != clamped) {
      logEvent(
        title = "Intruder Rule Updated",
        description = "Consecutive failure threshold set to $clamped attempts.",
        type = SecurityEventType.SYSTEM,
        authMethod = "Policy Engine",
        details = "Smart Intruder Detection will trigger an audit alert after $clamped consecutive unauthorized attempts."
      )
    }

    // If current streak already meets or exceeds the newly lowered threshold, evaluate immediately
    val currentStreak = _consecutiveFailures.value
    if (currentStreak >= clamped && !thresholdAlertFired) {
      evaluateIntruderThreshold(currentStreak, "Policy Engine")
    }
  }

  fun getIntruderThreshold(): Int = _intruderThreshold.value

  fun getConsecutiveFailures(): Int = _consecutiveFailures.value

  private fun loadStoredEvents(): List<SecurityEvent> {
    val jsonString = prefs.getString(KEY_EVENTS_JSON, null) ?: return emptyList()
    return try {
      val jsonArray = JSONArray(jsonString)
      val list = ArrayList<SecurityEvent>(jsonArray.length())
      for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        val typeStr = obj.optString("type", SecurityEventType.SYSTEM.name)
        val type = try {
          SecurityEventType.valueOf(typeStr)
        } catch (_: Exception) {
          SecurityEventType.SYSTEM
        }
        list.add(
          SecurityEvent(
            id = obj.optString("id", UUID.randomUUID().toString()),
            title = obj.optString("title", "Event"),
            description = obj.optString("description", ""),
            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
            type = type,
            authMethod = if (obj.has("authMethod")) obj.optString("authMethod") else null,
            details = if (obj.has("details")) obj.optString("details") else null
          )
        )
      }
      list.sortedByDescending { it.timestamp }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun logEvent(
    title: String,
    description: String,
    type: SecurityEventType = SecurityEventType.SYSTEM,
    authMethod: String? = null,
    details: String? = null
  ) {
    try {
      val newEvent = SecurityEvent(
        id = UUID.randomUUID().toString(),
        title = title,
        description = description,
        timestamp = System.currentTimeMillis(),
        type = type,
        authMethod = authMethod,
        details = details
      )

      val currentList = _events.value.toMutableList()
      currentList.add(0, newEvent)
      // Documented retention limit: max 100 events to prevent unbounded storage
      val trimmed = if (currentList.size > MAX_EVENT_RETENTION) {
        currentList.subList(0, MAX_EVENT_RETENTION)
      } else {
        currentList
      }

      saveEvents(trimmed)
    } catch (_: Exception) {
      // Never allow logging failures to crash or block authentication
    }
  }

  /**
   * Records a failed credential verification for PIN, Password, or Pattern.
   * Increments consecutive failure counter and evaluates Smart Intruder Detection threshold.
   */
  fun recordAuthFailure(method: AuthMethod, attemptsLeft: Int) {
    val (eventType, methodName) = when (method) {
      AuthMethod.PIN -> Pair(SecurityEventType.FAILED_PIN, "PIN")
      AuthMethod.PASSWORD -> Pair(SecurityEventType.FAILED_PASSWORD, "Password")
      AuthMethod.PATTERN -> Pair(SecurityEventType.FAILED_PATTERN, "Pattern")
      else -> Pair(SecurityEventType.ALERT, "Unknown")
    }

    val currentStreak = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0) + 1
    prefs.edit().putInt(KEY_CONSECUTIVE_FAILURES, currentStreak).commit()
    _consecutiveFailures.value = currentStreak

    // 1. Record the failed attempt event
    logEvent(
      title = "Failed $methodName Attempt",
      description = "Incorrect $methodName entered. $attemptsLeft attempt(s) remaining before system lockout.",
      type = eventType,
      authMethod = methodName,
      details = "Consecutive unauthorized streak: $currentStreak. Input credential rejected by cryptographic verifier."
    )

    // 2. Evaluate intruder detection threshold without duplicate flood
    evaluateIntruderThreshold(currentStreak, methodName)
  }

  /**
   * Records biometric authentication failure (unrecognized biometric credential).
   */
  fun recordBiometricFailure() {
    val currentStreak = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0) + 1
    prefs.edit().putInt(KEY_CONSECUTIVE_FAILURES, currentStreak).commit()
    _consecutiveFailures.value = currentStreak

    logEvent(
      title = "Biometric Authentication Failed",
      description = "Biometric sensor did not match enrolled biometric credentials.",
      type = SecurityEventType.FAILED_BIOMETRIC,
      authMethod = "Biometric",
      details = "Consecutive failure count: $currentStreak. The sensor rejected the biometric input."
    )

    evaluateIntruderThreshold(currentStreak, "Biometric")
  }

  /**
   * Records biometric prompt cancelled explicitly by user.
   * Does NOT treat user cancellation as an intruder attempt.
   */
  fun recordBiometricCancelled() {
    logEvent(
      title = "Biometric Prompt Dismissed",
      description = "Biometric unlock prompt was dismissed by user without verification.",
      type = SecurityEventType.CANCELLED,
      authMethod = "Biometric",
      details = "User explicitly cancelled the system biometric dialog. No failure counted."
    )
  }

  /**
   * Records biometric hardware or enrollment unavailability.
   * Does NOT increment consecutive failure count.
   */
  fun recordBiometricUnavailable(reason: String) {
    logEvent(
      title = "Biometric Sensor Unavailable",
      description = reason,
      type = SecurityEventType.UNAVAILABLE,
      authMethod = "Biometric",
      details = "Device biometric hardware is unavailable, locked by OS, or has no enrolled templates."
    )
  }

  /**
   * Resets the consecutive failure counter and clears any triggered threshold alert flag.
   */
  fun resetConsecutiveFailures() {
    prefs.edit()
      .putInt(KEY_CONSECUTIVE_FAILURES, 0)
      .putBoolean(KEY_THRESHOLD_ALERT_FIRED, false)
      .commit()
    _consecutiveFailures.value = 0
  }

  /**
   * Records a successful real authentication, resetting the consecutive failure streak.
   */
  fun recordAuthSuccess(authMethod: String) {
    resetConsecutiveFailures()

    logEvent(
      title = "Authentication Verified",
      description = "$authMethod credential verified successfully. Consecutive failure counter reset.",
      type = SecurityEventType.SUCCESS,
      authMethod = authMethod,
      details = "Identity confirmed. Access granted and security failure streak cleared."
    )
  }

  private fun evaluateIntruderThreshold(currentStreak: Int, method: String) {
    val threshold = _intruderThreshold.value
    if (currentStreak >= threshold && !thresholdAlertFired) {
      thresholdAlertFired = true
      logEvent(
        title = "Intruder Alert: Threshold Exceeded",
        description = "$currentStreak consecutive failed authentication attempts detected without valid unlock.",
        type = SecurityEventType.THRESHOLD_REACHED,
        authMethod = method,
        details = "Configured threshold of $threshold consecutive failures reached. Automatic security barrier alerted."
      )
    }
  }

  /**
   * Permanently clears recorded security events after user confirmation.
   * Does NOT delete credentials, intruder threshold preferences, consecutive failure counters, or app selections.
   */
  fun clearEvents(): Boolean {
    return try {
      val committed = prefs.edit().remove(KEY_EVENTS_JSON).commit()
      _events.value = emptyList()
      committed
    } catch (_: Exception) {
      false
    }
  }

  private fun saveEvents(list: List<SecurityEvent>) {
    try {
      val jsonArray = JSONArray()
      for (event in list) {
        val obj = JSONObject()
        obj.put("id", event.id)
        obj.put("title", event.title)
        obj.put("description", event.description)
        obj.put("timestamp", event.timestamp)
        obj.put("type", event.type.name)
        event.authMethod?.let { obj.put("authMethod", it) }
        event.details?.let { obj.put("details", it) }
        jsonArray.put(obj)
      }
      prefs.edit().putString(KEY_EVENTS_JSON, jsonArray.toString()).commit()
      _events.value = list
    } catch (_: Exception) {
      // Graceful error handling for persistence failures
    }
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_security_audit"
    private const val KEY_EVENTS_JSON = "security_events_json"
    private const val KEY_INTRUDER_THRESHOLD = "intruder_detection_threshold"
    private const val KEY_CONSECUTIVE_FAILURES = "consecutive_failed_attempts"
    private const val KEY_THRESHOLD_ALERT_FIRED = "threshold_alert_fired_for_streak"

    const val DEFAULT_INTRUDER_THRESHOLD = 3
    const val MAX_EVENT_RETENTION = 100

    @Volatile
    private var instance: SecurityEventRepository? = null

    fun getInstance(context: Context): SecurityEventRepository {
      return instance ?: synchronized(this) {
        instance ?: SecurityEventRepository(context).also { instance = it }
      }
    }
  }
}
