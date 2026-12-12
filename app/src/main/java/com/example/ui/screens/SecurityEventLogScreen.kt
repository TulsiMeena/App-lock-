package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SecurityEventRepository
import com.example.data.model.SecurityEvent
import com.example.data.model.SecurityEventType
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.components.Glowing3DShieldEmblem
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityEventLogScreen(
  events: List<SecurityEvent> = emptyList(),
  consecutiveFailures: Int = 0,
  intruderThreshold: Int = SecurityEventRepository.DEFAULT_INTRUDER_THRESHOLD,
  onSetIntruderThreshold: ((Int) -> Unit)? = null,
  onClearEvents: () -> Unit = {},
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  var selectedFilterIndex by remember { mutableIntStateOf(0) }
  var showClearConfirmDialog by remember { mutableStateOf(false) }
  var selectedEventForDetails by remember { mutableStateOf<SecurityEvent?>(null) }
  var auditFeedbackMessage by remember { mutableStateOf<String?>(null) }
  var isAuditFeedbackError by remember { mutableStateOf(false) }

  val filterOptions = listOf(
    "All",
    "Intruder & Alerts",
    "Auth Failures",
    "Success & System"
  )

  val filteredEvents = remember(events, selectedFilterIndex) {
    when (selectedFilterIndex) {
      1 -> events.filter {
        it.type == SecurityEventType.THRESHOLD_REACHED ||
          it.type == SecurityEventType.ALERT ||
          it.type == SecurityEventType.DECOY_ENGAGED
      }
      2 -> events.filter {
        it.type in setOf(
          SecurityEventType.FAILED_PIN,
          SecurityEventType.FAILED_PASSWORD,
          SecurityEventType.FAILED_PATTERN,
          SecurityEventType.FAILED_BIOMETRIC
        )
      }
      3 -> events.filter {
        it.type in setOf(
          SecurityEventType.SUCCESS,
          SecurityEventType.CANCELLED,
          SecurityEventType.UNAVAILABLE,
          SecurityEventType.SYSTEM,
          SecurityEventType.AUTH,
          SecurityEventType.DECOY_ENGAGED
        )
      }
      else -> events
    }
  }

  val timeFormatter = remember {
    SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
  }
  val fullDateTimeFormatter = remember {
    SimpleDateFormat("MMMM dd, yyyy 'at' HH:mm:ss z", Locale.getDefault())
  }

  if (showClearConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showClearConfirmDialog = false },
      title = {
        Text(
          text = "Clear Security Audit Trail",
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Text(
          text = "Are you sure you want to permanently purge all recorded security events? Your master credentials, protection rules, and selected apps will NOT be deleted.",
          style = MaterialTheme.typography.bodyMedium,
          color = tokens.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearConfirmDialog = false
            try {
              onClearEvents()
              isAuditFeedbackError = false
              auditFeedbackMessage = "Security event history cleared successfully."
            } catch (_: Exception) {
              isAuditFeedbackError = true
              auditFeedbackMessage = "Unable to clear security event history. Please try again."
            }
          },
          modifier = Modifier.testTag("btn_confirm_clear_audit")
        ) {
          Text("Clear All", color = StatusAlert)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showClearConfirmDialog = false },
          modifier = Modifier.testTag("btn_cancel_clear_audit")
        ) {
          Text("Cancel", color = tokens.textSecondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.testTag("dialog_confirm_clear_audit")
    )
  }

  if (selectedEventForDetails != null) {
    val event = selectedEventForDetails!!
    val (badgeColor, _) = getEventAppearance(event.type, tokens)

    AlertDialog(
      onDismissRequest = { selectedEventForDetails = null },
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = event.title,
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f)
          )
          CyberBadge(
            text = event.type.name.replace('_', ' '),
            color = badgeColor,
            showDot = true
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          EventDetailField(label = "EVENT CATEGORY", value = event.categoryLabel, tokens = tokens)
          EventDetailField(label = "OUTCOME", value = event.outcomeLabel.removePrefix("Outcome: "), tokens = tokens)
          EventDetailField(label = "TIMESTAMP", value = fullDateTimeFormatter.format(Date(event.timestamp)), tokens = tokens)
          if (!event.authMethod.isNullOrEmpty()) {
            EventDetailField(label = "AUTHENTICATION METHOD", value = event.authMethod, tokens = tokens)
          }
          EventDetailField(label = "EXPLANATION", value = event.description, tokens = tokens)
          if (!event.details.isNullOrEmpty()) {
            EventDetailField(label = "AUDIT TRACE", value = event.details, tokens = tokens)
          }
          val classification = when (event.type) {
            SecurityEventType.THRESHOLD_REACHED -> "High Severity • Consecutive unauthorized attempts reached alarm threshold."
            SecurityEventType.FAILED_PIN,
            SecurityEventType.FAILED_PASSWORD,
            SecurityEventType.FAILED_PATTERN,
            SecurityEventType.FAILED_BIOMETRIC -> "Medium Severity • Verification failure logged. Credential rejected."
            SecurityEventType.DECOY_ENGAGED -> "Diversion • Decoy Mode activated via secondary PIN; real vault remained locked."
            SecurityEventType.CANCELLED -> "Informational • System authentication prompt dismissed by user."
            SecurityEventType.UNAVAILABLE -> "Warning • Biometric sensor hardware is currently unavailable or unprovisioned."
            SecurityEventType.SUCCESS -> "Normal • Master credential verified and access granted."
            else -> "System • Routine security and settings audit event."
          }
          EventDetailField(label = "SECURITY CLASSIFICATION", value = classification, tokens = tokens)
        }
      },
      confirmButton = {
        TextButton(
          onClick = { selectedEventForDetails = null },
          modifier = Modifier.testTag("btn_close_event_details")
        ) {
          Text("Close", color = tokens.secondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.testTag("dialog_event_details")
    )
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "Security Center",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = tokens.textPrimary
              )
              Text(
                text = "${events.size} / ${SecurityEventRepository.MAX_EVENT_RETENTION} Events Logged",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_event_log")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White
              )
            }
          },
          actions = {
            if (events.isNotEmpty()) {
              IconButton(
                onClick = {
                  soundEngine.playClick(view)
                  showClearConfirmDialog = true
                },
                modifier = Modifier.testTag("btn_clear_event_log")
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteSweep,
                  contentDescription = "Clear audit history",
                  tint = Color(0xFF93C5FD)
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = tokens.textPrimary
          )
        )
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. REFERENCE IMAGE 3 HERO CARD ("All Secure - No Threats Found!" with 3D Green Shield)
        item {
          val isThresholdReached = consecutiveFailures >= intruderThreshold
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .background(
                Brush.linearGradient(
                  colors = listOf(
                    Color(0xFF102A42).copy(alpha = 0.92f),
                    Color(0xFF151F4B).copy(alpha = 0.92f),
                    Color(0xFF281752).copy(alpha = 0.88f)
                  )
                )
              )
              .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                  listOf(Color(0xFF10B981), Color(0xFF00E5FF), Color(0xFFA855F7))
                ),
                shape = RoundedCornerShape(24.dp)
              )
              .padding(vertical = 18.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Glowing3DShieldEmblem(
                modifier = Modifier.size(68.dp),
                showCheckmark = true,
                shieldPrimary = if (isThresholdReached) StatusAlert else Color(0xFF10B981),
                shieldSecondary = if (isThresholdReached) Color(0xFFF59E0B) else Color(0xFF059669)
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = if (isThresholdReached) "Intruder Alert!" else "All Secure",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 20.sp
                ),
                color = if (isThresholdReached) StatusAlert else Color(0xFF34D399)
              )
              Text(
                text = if (isThresholdReached) {
                  "$consecutiveFailures unauthorized attempts detected"
                } else if (consecutiveFailures > 0) {
                  "$consecutiveFailures recent failed attempt(s)"
                } else {
                  "No Threats Found!"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
          }
        }

        // 2. REFERENCE IMAGE 3 STATUS ROWS: Security Status | Recent Activity | App Protection
        item {
          val isThresholdReached = consecutiveFailures >= intruderThreshold
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SecurityCenterStatusRow(
              title = "Security Status",
              subtitle = if (isThresholdReached) "Alert Triggered" else "Excellent",
              accentColor = if (isThresholdReached) StatusAlert else Color(0xFF10B981),
              onClick = { selectedFilterIndex = 0 }
            )
            SecurityCenterStatusRow(
              title = "Recent Activity",
              subtitle = if (events.isEmpty()) "Safe • 0 Events" else "Safe • ${events.size} Events",
              accentColor = Color(0xFF00E5FF),
              onClick = {
                if (events.isNotEmpty()) {
                  selectedEventForDetails = events.first()
                }
              }
            )
            SecurityCenterStatusRow(
              title = "App Protection",
              subtitle = "Active",
              accentColor = Color(0xFFA855F7),
              onClick = { selectedFilterIndex = 3 }
            )
          }
        }

        // 3. "View Details ->" Gradient Pill Button (Reference Image 3)
        item {
          CyberButton(
            text = "View Details ->",
            onClick = {
              if (events.isNotEmpty()) {
                selectedEventForDetails = events.first()
              } else {
                selectedFilterIndex = 0
              }
            },
            modifier = Modifier.fillMaxWidth()
          )
        }

        if (auditFeedbackMessage != null) {
          item {
            val feedbackColor = if (isAuditFeedbackError) StatusAlert else StatusArmed
            CyberCard(
              modifier = Modifier.fillMaxWidth(),
              testTag = "banner_audit_feedback"
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(
                    imageVector = if (isAuditFeedbackError) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = feedbackColor,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = auditFeedbackMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textPrimary
                  )
                }
                TextButton(
                  onClick = { auditFeedbackMessage = null },
                  modifier = Modifier.testTag("btn_dismiss_audit_feedback")
                ) {
                  Text("Dismiss", style = MaterialTheme.typography.labelSmall, color = tokens.secondary)
                }
              }
            }
          }
        }

        // 4. Smart Intruder Detection Status & Threshold Card (Preserved with all test tags)
        item {
          val isThresholdReached = consecutiveFailures >= intruderThreshold
          val statusColor = when {
            isThresholdReached -> StatusAlert
            consecutiveFailures > 0 -> tokens.secondary
            else -> StatusArmed
          }
          val statusBadgeText = when {
            isThresholdReached -> "INTRUDER ALERT"
            consecutiveFailures > 0 -> "STREAK: $consecutiveFailures / $intruderThreshold"
            else -> "STANDBY • 0 FAILURES"
          }

          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            testTag = "card_intruder_telemetry"
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Smart Intruder Detection",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary
                  )
                }
                CyberBadge(
                  text = statusBadgeText,
                  color = statusColor,
                  showDot = true
                )
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Consecutive failed attempts: $consecutiveFailures (Alert threshold: $intruderThreshold). Resets automatically after successful real authentication.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
              )

              if (onSetIntruderThreshold != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Threshold:",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                  )
                  listOf(2, 3, 4, 5, 10).forEach { count ->
                    val selected = count == intruderThreshold
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) tokens.primary.copy(alpha = 0.3f) else tokens.surfaceVariant)
                        .border(
                          width = 1.dp,
                          color = if (selected) tokens.secondary else tokens.surfaceBorder,
                          shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                          if (count != intruderThreshold) {
                            onSetIntruderThreshold(count)
                            isAuditFeedbackError = false
                            auditFeedbackMessage = "Intruder alert threshold updated to $count consecutive attempts."
                          }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("log_chip_threshold_$count"),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) tokens.secondary else tokens.textMuted
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Privacy-First Local Audit: Events are bounded to ${SecurityEventRepository.MAX_EVENT_RETENTION} entries on-device. No camera, microphone, or cloud uploads are used, and no raw credentials are ever stored.",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textMuted
              )
            }
          }
        }

        // Filter chips row
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            filterOptions.forEachIndexed { index, title ->
              val isSelected = index == selectedFilterIndex
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(20.dp))
                  .background(if (isSelected) tokens.primary.copy(alpha = 0.25f) else tokens.surfaceVariant)
                  .border(
                    width = 1.dp,
                    color = if (isSelected) tokens.secondary else tokens.surfaceBorder,
                    shape = RoundedCornerShape(20.dp)
                  )
                  .clickable { selectedFilterIndex = index }
                  .padding(horizontal = 14.dp, vertical = 8.dp)
                  .testTag("chip_filter_$index"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = title,
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSelected) tokens.secondary else tokens.textSecondary
                )
              }
            }
          }
        }

        if (filteredEvents.isEmpty()) {
          item {
            CyberCard(
              modifier = Modifier.fillMaxWidth(),
              testTag = "card_empty_security_events"
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceVariant)
                    .border(1.dp, tokens.surfaceBorder, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = tokens.textMuted,
                    modifier = Modifier.size(32.dp)
                  )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = if (events.isEmpty()) {
                    stringResource(R.string.recent_activity_empty_title)
                  } else {
                    "No Matching Events"
                  },
                  style = MaterialTheme.typography.titleMedium,
                  color = tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = if (events.isEmpty()) {
                    stringResource(R.string.recent_activity_empty_desc)
                  } else {
                    "No events match the selected audit filter category."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textMuted
                )
                Spacer(modifier = Modifier.height(18.dp))
                CyberBadge(
                  text = if (events.isEmpty()) "AUDIT TRAIL STANDBY" else "FILTER EMPTY",
                  color = tokens.secondary,
                  showDot = true
                )
              }
            }
          }
        } else {
          items(filteredEvents, key = { it.id }) { event ->
            SecurityEventItemCard(
              event = event,
              timeFormatted = timeFormatter.format(Date(event.timestamp)),
              onClick = { selectedEventForDetails = event }
            )
          }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

@Composable
private fun SecurityCenterStatusRow(
  title: String,
  subtitle: String,
  accentColor: Color,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.horizontalGradient(
          listOf(
            Color(0xFF111C42).copy(alpha = 0.92f),
            Color(0xFF172252).copy(alpha = 0.88f)
          )
        )
      )
      .border(
        1.dp,
        Brush.horizontalGradient(
          listOf(accentColor.copy(alpha = 0.65f), Color(0xFFA855F7).copy(alpha = 0.35f))
        ),
        RoundedCornerShape(18.dp)
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(accentColor.copy(alpha = 0.18f))
            .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF93C5FD)
          )
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.8f),
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

@Composable
private fun EventDetailField(
  label: String,
  value: String,
  tokens: com.example.ui.theme.CyberThemeTokens
) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = tokens.textMuted
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      color = tokens.textPrimary
    )
  }
}

private fun getEventAppearance(
  type: SecurityEventType,
  tokens: com.example.ui.theme.CyberThemeTokens
): Pair<Color, ImageVector> {
  return when (type) {
    SecurityEventType.THRESHOLD_REACHED -> Pair(StatusAlert, Icons.Default.Warning)
    SecurityEventType.FAILED_PIN -> Pair(StatusAlert, Icons.Default.Pin)
    SecurityEventType.FAILED_PASSWORD -> Pair(StatusAlert, Icons.Default.Password)
    SecurityEventType.FAILED_PATTERN -> Pair(StatusAlert, Icons.Default.Pattern)
    SecurityEventType.FAILED_BIOMETRIC -> Pair(StatusAlert, Icons.Default.Fingerprint)
    SecurityEventType.ALERT -> Pair(StatusAlert, Icons.Default.NotificationsActive)
    SecurityEventType.SUCCESS -> Pair(StatusArmed, Icons.Default.CheckCircle)
    SecurityEventType.AUTH -> Pair(StatusArmed, Icons.Default.Lock)
    SecurityEventType.CANCELLED -> Pair(tokens.secondary, Icons.Default.Cancel)
    SecurityEventType.UNAVAILABLE -> Pair(tokens.textMuted, Icons.Default.Info)
    SecurityEventType.SYSTEM -> Pair(tokens.secondary, Icons.Default.Shield)
    SecurityEventType.DECOY_ENGAGED -> Pair(tokens.secondary, Icons.Default.Shield)
  }
}

@Composable
private fun SecurityEventItemCard(
  event: SecurityEvent,
  timeFormatted: String,
  onClick: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val (badgeColor, badgeIcon) = getEventAppearance(event.type, tokens)

  CyberCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
    testTag = "event_item_${event.id}"
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(badgeColor.copy(alpha = 0.15f))
          .border(1.dp, badgeColor.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = badgeIcon,
          contentDescription = event.categoryLabel,
          tint = badgeColor,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = event.title,
            style = MaterialTheme.typography.titleSmall,
            color = tokens.textPrimary
          )
          CyberBadge(
            text = if (!event.authMethod.isNullOrEmpty()) event.authMethod else event.type.name,
            color = badgeColor,
            showDot = false
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${event.categoryLabel} • ${event.outcomeLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = badgeColor
        )
        if (event.description.isNotEmpty()) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = event.description,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = timeFormatted,
          style = MaterialTheme.typography.labelSmall,
          color = tokens.textMuted
        )
      }
    }
  }
}
