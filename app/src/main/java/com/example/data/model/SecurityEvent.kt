package com.example.data.model

enum class SecurityEventType {
  FAILED_PIN,
  FAILED_PASSWORD,
  FAILED_PATTERN,
  FAILED_BIOMETRIC,
  THRESHOLD_REACHED,
  SUCCESS,
  CANCELLED,
  UNAVAILABLE,
  SYSTEM,
  ALERT,
  AUTH,
  DECOY_ENGAGED
}

data class SecurityEvent(
  val id: String,
  val title: String,
  val description: String,
  val timestamp: Long,
  val type: SecurityEventType,
  val authMethod: String? = null,
  val details: String? = null
) {
  val categoryLabel: String
    get() = when (type) {
      SecurityEventType.FAILED_PIN,
      SecurityEventType.FAILED_PASSWORD,
      SecurityEventType.FAILED_PATTERN -> "Authentication Failure"
      SecurityEventType.FAILED_BIOMETRIC -> "Biometric Failure"
      SecurityEventType.THRESHOLD_REACHED -> "Intruder Detection"
      SecurityEventType.SUCCESS -> "Authentication Verified"
      SecurityEventType.DECOY_ENGAGED -> "Decoy Mode"
      SecurityEventType.CANCELLED -> "Biometric Prompt"
      SecurityEventType.UNAVAILABLE -> "Sensor Status"
      SecurityEventType.ALERT -> "Security Alert"
      SecurityEventType.AUTH -> "Credential Policy"
      SecurityEventType.SYSTEM -> "Security Settings"
    }

  val outcomeLabel: String
    get() = when (type) {
      SecurityEventType.FAILED_PIN -> "Outcome: Access Denied (PIN)"
      SecurityEventType.FAILED_PASSWORD -> "Outcome: Access Denied (Password)"
      SecurityEventType.FAILED_PATTERN -> "Outcome: Access Denied (Pattern)"
      SecurityEventType.FAILED_BIOMETRIC -> "Outcome: Access Denied (Biometric)"
      SecurityEventType.THRESHOLD_REACHED -> "Outcome: Intruder Threshold Reached"
      SecurityEventType.SUCCESS -> "Outcome: Access Granted • Streak Reset"
      SecurityEventType.DECOY_ENGAGED -> "Outcome: Decoy Diversion Active"
      SecurityEventType.CANCELLED -> "Outcome: Cancelled • No Failure Counted"
      SecurityEventType.UNAVAILABLE -> "Outcome: Hardware Unavailable • No Penalty"
      SecurityEventType.ALERT -> "Outcome: Lockout / Protection Engaged"
      SecurityEventType.AUTH -> "Outcome: Master Credential Updated"
      SecurityEventType.SYSTEM -> "Outcome: Security Policy Updated"
    }
}
