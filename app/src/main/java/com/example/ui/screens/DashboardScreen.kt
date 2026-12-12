package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AuthMethod
import com.example.data.model.SecurityEvent
import com.example.data.model.SecurityEventType
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberBottomNavigationBar
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.components.Glowing3DShieldEmblem
import com.example.ui.navigation.Screen
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed
import com.example.ui.theme.rememberAppSoundPlayer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
  onNavigateToAppSelection: () -> Unit,
  onNavigateToAuthSettings: () -> Unit,
  onNavigateToAnimStudio: () -> Unit,
  onNavigateToEventLog: () -> Unit,
  onNavigateToSettings: () -> Unit,
  onNavigateToThemeSelection: () -> Unit,
  onNavigateToBackupRestore: () -> Unit,
  onNavigateToPermissionsSetup: () -> Unit = {},
  onNavigateToPin3DStudio: () -> Unit = {},
  onNavigateToPattern3DStudio: () -> Unit = {},
  onNavigateToPassword3DStudio: () -> Unit = {},
  selectedAppsCount: Int,
  authMethod: AuthMethod = AuthMethod.NONE,
  isEnforcementActive: Boolean = false,
  recentEvents: List<SecurityEvent> = emptyList(),
  reducedMotion: Boolean = false,
  inactivityTimeoutSeconds: Int = 30,
  intruderThreshold: Int = 3,
  consecutiveFailures: Int = 0,
  isDecoyEnabled: Boolean = false
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val isAuthConfigured = authMethod != AuthMethod.NONE
  val hasApps = selectedAppsCount > 0
  val isFullyArmed = isAuthConfigured && hasApps && isEnforcementActive

  val requirementsMet =
    (if (isAuthConfigured) 1 else 0) +
      (if (hasApps) 1 else 0) +
      (if (isEnforcementActive) 1 else 0)

  val securePercentage = when (requirementsMet) {
    3 -> 100
    2 -> 67
    1 -> 33
    else -> 0
  }

  val timeFormatter = remember {
    SimpleDateFormat("hh:mm a", Locale.getDefault())
  }

  CosmicGlassBackground {
    Scaffold(
      bottomBar = {
        CyberBottomNavigationBar(
          currentRoute = Screen.Dashboard.route,
          onNavigateToTab = { route ->
            when (route) {
              Screen.Dashboard.route -> {}
              Screen.AppSelection.route -> onNavigateToAppSelection()
              Screen.AuthSettings.route -> onNavigateToAuthSettings()
              Screen.GeneralSettings.route -> onNavigateToSettings()
            }
          }
        )
      },
      topBar = {
        TopAppBar(
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateToPermissionsSetup()
              },
              modifier = Modifier.testTag("btn_dashboard_menu")
            ) {
              Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "System Readiness & Setup",
                tint = tokens.textPrimary
              )
            }
          },
          title = {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(30.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .border(
                    width = 1.dp,
                    color = Color(0xFFD4AF5A).copy(alpha = 0.75f),
                    shape = RoundedCornerShape(8.dp)
                  )
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_launcher_art),
                  contentDescription = stringResource(R.string.app_name),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = buildAnnotatedString {
                  withStyle(
                    SpanStyle(
                      color = tokens.textPrimary,
                      fontWeight = FontWeight.Bold
                    )
                  ) {
                    append("Lock")
                  }
                  withStyle(
                    SpanStyle(
                      brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF6E3B4), Color(0xFFD4AF5A))
                      ),
                      fontWeight = FontWeight.ExtraBold
                    )
                  ) {
                    append("ora")
                  }
                },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          },
          actions = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateToThemeSelection()
              },
              modifier = Modifier.testTag("btn_theme_selection")
            ) {
              Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = stringResource(R.string.action_theme),
                tint = Color(0xFFFBBF24)
              )
            }
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateToSettings()
              },
              modifier = Modifier.testTag("btn_general_settings")
            ) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.action_settings),
                tint = tokens.textSecondary
              )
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
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // =========================================================================
        // 1. HERO SECURITY STATUS CARD (Reference Image 1 Bottom-Left)
        // =========================================================================
        item {
          val statusTitle = when {
            isFullyArmed -> "Protected"
            isAuthConfigured && hasApps && !isEnforcementActive -> "Permission Needed"
            hasApps && !isAuthConfigured -> "Set Lock Method"
            isAuthConfigured && !hasApps -> "Select Apps"
            else -> "Not Configured"
          }
          val statusColor = when {
            isFullyArmed -> Color(0xFF22C55E)
            requirementsMet > 0 -> Color(0xFFFBBF24)
            else -> Color(0xFF38BDF8)
          }

          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            borderBrush = Brush.linearGradient(
              colors = listOf(
                statusColor.copy(alpha = 0.75f),
                Color(0xFF6366F1).copy(alpha = 0.65f),
                Color(0xFFEC4899).copy(alpha = 0.5f)
              )
            ),
            testTag = "card_security_status"
          ) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Glowing3DShieldEmblem(
                  modifier = Modifier.size(76.dp),
                  shieldPrimary = if (isFullyArmed) Color(0xFF22C55E) else Color(0xFF00E5FF),
                  shieldSecondary = if (isFullyArmed) Color(0xFF059669) else Color(0xFF6366F1),
                  showCheckmark = true,
                  showCrown = false
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Security Status",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = statusTitle,
                      style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold
                      ),
                      color = statusColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = null,
                      tint = statusColor,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = if (isFullyArmed) {
                      "${authMethod.displayName} • $selectedAppsCount Apps Guarded"
                    } else {
                      "$requirementsMet of 3 security steps active"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                  )
                }
              }

              if (!isFullyArmed) {
                Spacer(modifier = Modifier.height(14.dp))
                val nextActionLabel = when {
                  !isAuthConfigured -> "Set Up Lock Method"
                  !hasApps -> "Select Protected Apps"
                  else -> "Enable Enforcement Service"
                }
                val nextActionClick = when {
                  !isAuthConfigured -> onNavigateToAuthSettings
                  !hasApps -> onNavigateToAppSelection
                  else -> onNavigateToPermissionsSetup
                }
                CyberButton(
                  text = nextActionLabel,
                  icon = Icons.Default.Shield,
                  onClick = nextActionClick,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_configure_defense"
                )
              }
            }
          }
        }

        // =========================================================================
        // 2. THREE GLASS STAT CARDS ROW (Locked Apps | Intruders | Secure %)
        // =========================================================================
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            DashboardStatGlassCard(
              value = selectedAppsCount.toString(),
              label = "Locked Apps",
              valueColor = tokens.textPrimary,
              onClick = onNavigateToAppSelection,
              modifier = Modifier.weight(1f),
              testTag = "stat_card_locked_apps"
            )
            DashboardStatGlassCard(
              value = consecutiveFailures.toString(),
              label = "Intruders",
              valueColor = Color(0xFFFBBF24),
              onClick = onNavigateToEventLog,
              modifier = Modifier.weight(1f),
              testTag = "stat_card_intruders"
            )
            DashboardStatGlassCard(
              value = "$securePercentage%",
              label = "Secure",
              valueColor = if (securePercentage == 100) Color(0xFF22C55E) else tokens.textPrimary,
              onClick = onNavigateToPermissionsSetup,
              modifier = Modifier.weight(1f),
              testTag = "stat_card_secure_percent"
            )
          }
        }

        // =========================================================================
        // 3. PRIMARY ACTION CARDS (App Selection & Lock Styles) - Reference Image 1
        // =========================================================================
        item {
          GlassShortcutFeatureCard(
            title = "App Selection",
            subtitle = "Manage Your Apps",
            icon = Icons.Default.GridView,
            iconGradient = listOf(Color(0xFF00E5FF), Color(0xFF2563EB)),
            cardGradient = listOf(
              Color(0xFF1A2566).copy(alpha = 0.66f),
              Color(0xFF341874).copy(alpha = 0.64f)
            ),
            onClick = onNavigateToAppSelection,
            testTag = "nav_card_app_selection"
          )
        }

        item {
          GlassShortcutFeatureCard(
            title = "Lock Styles",
            subtitle = "Customize Your Lock",
            icon = Icons.Default.Palette,
            iconGradient = listOf(Color(0xFFEC4899), Color(0xFFA855F7)),
            cardGradient = listOf(
              Color(0xFF281864).copy(alpha = 0.66f),
              Color(0xFF152058).copy(alpha = 0.64f)
            ),
            onClick = onNavigateToAuthSettings,
            testTag = "nav_card_auth_settings"
          )
        }

        // Direct shortcut to PIN Lock Styles Studio (10 Stunning Styles)
        item {
          GlassShortcutFeatureCard(
            title = "PIN Lock Styles",
            subtitle = "10 Stunning 3D Styles • Preview & Apply",
            icon = Icons.Default.Lock,
            iconGradient = listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6)),
            cardGradient = listOf(
              Color(0xFF122052).copy(alpha = 0.66f),
              Color(0xFF221758).copy(alpha = 0.64f)
            ),
            onClick = onNavigateToPin3DStudio,
            testTag = "nav_card_pin_3d_studio"
          )
        }

        // =========================================================================
        // 4. RECENT ACTIVITY SECTION (Reference Image 1 Bottom)
        // =========================================================================
        item {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.textPrimary
              )
              Row(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onNavigateToEventLog)
                  .padding(horizontal = 6.dp, vertical = 4.dp)
                  .testTag("btn_view_full_audit"),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "View All",
                  style = MaterialTheme.typography.labelLarge,
                  color = tokens.textSecondary
                )
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                  contentDescription = null,
                  tint = tokens.textSecondary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (recentEvents.isEmpty()) {
              CyberCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onNavigateToEventLog
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF22C55E).copy(alpha = 0.2f))
                        .border(1.dp, Color(0xFF22C55E), RoundedCornerShape(12.dp)),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(22.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                      Text(
                        text = if (selectedAppsCount > 0) {
                          "$selectedAppsCount Apps Locked & Guarded"
                        } else {
                          stringResource(R.string.recent_activity_empty_title)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.textPrimary
                      )
                      Text(
                        text = if (selectedAppsCount > 0) {
                          "Real-time protection ready"
                        } else {
                          "No security alerts recorded"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary
                      )
                    }
                  }
                  Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.size(22.dp)
                  )
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentEvents.take(3).forEach { event ->
                  val isAlert = event.type in setOf(
                    SecurityEventType.THRESHOLD_REACHED,
                    SecurityEventType.FAILED_PIN,
                    SecurityEventType.FAILED_PASSWORD,
                    SecurityEventType.FAILED_PATTERN,
                    SecurityEventType.FAILED_BIOMETRIC,
                    SecurityEventType.ALERT
                  )
                  val iconColor = if (isAlert) StatusAlert else Color(0xFF22C55E)

                  CyberCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onNavigateToEventLog
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                      ) {
                        Box(
                          modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(iconColor.copy(alpha = 0.2f))
                            .border(1.dp, iconColor, RoundedCornerShape(12.dp)),
                          contentAlignment = Alignment.Center
                        ) {
                          Icon(
                            imageVector = if (isAlert) Icons.Default.Security else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(20.dp)
                          )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                          )
                          Text(
                            text = "Today, ${timeFormatter.format(Date(event.timestamp))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary
                          )
                        }
                      }
                      Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFA855F7),
                        modifier = Modifier.size(20.dp)
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // =========================================================================
        // 5. QUICK CONTROLS & SYSTEM MODULES (Preserves all existing dashboard actions)
        // =========================================================================
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            QuickActionTile(
              label = "Apps",
              icon = Icons.Default.Apps,
              onClick = onNavigateToAppSelection,
              modifier = Modifier.weight(1f),
              testTag = "quick_action_apps"
            )
            QuickActionTile(
              label = "Locks",
              icon = Icons.Default.Lock,
              onClick = onNavigateToAuthSettings,
              modifier = Modifier.weight(1f),
              testTag = "quick_action_auth"
            )
            QuickActionTile(
              label = "3D Studio",
              icon = Icons.Default.Palette,
              onClick = onNavigateToPin3DStudio,
              modifier = Modifier.weight(1f),
              testTag = "quick_action_anim"
            )
            QuickActionTile(
              label = "Security",
              icon = Icons.Default.History,
              onClick = onNavigateToEventLog,
              modifier = Modifier.weight(1f),
              testTag = "quick_action_events"
            )
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CyberCard(
              modifier = Modifier.weight(1f),
              onClick = onNavigateToEventLog,
              testTag = "nav_card_event_log"
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Security,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Security Center",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "${recentEvents.size} Events",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                  )
                }
              }
            }

            CyberCard(
              modifier = Modifier.weight(1f),
              onClick = onNavigateToBackupRestore,
              testTag = "nav_card_backup_restore"
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.CloudSync,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Backup Vault",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "Export / Restore",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                  )
                }
              }
            }
          }
        }

        // System Initialization & Permissions Card
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToPermissionsSetup,
            testTag = "card_initialization_checklist"
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "SYSTEM READINESS",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = tokens.primary
                )
                CyberBadge(
                  text = "$requirementsMet / 3 ACTIVE",
                  color = if (requirementsMet == 3) StatusArmed else if (requirementsMet > 0) tokens.primary else StatusUnarmed,
                  showDot = true
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              CyberButton(
                text = if (isEnforcementActive) "Permissions & Enforcement Status" else "Configure System Permissions",
                icon = Icons.Default.Security,
                onClick = onNavigateToPermissionsSetup,
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_open_permissions_from_dashboard"
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun DashboardStatGlassCard(
  value: String,
  label: String,
  valueColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String
) {
  val tokens = LocalCyberThemeTokens.current
  CyberCard(
    modifier = modifier,
    onClick = onClick,
    testTag = testTag
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 14.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.ExtraBold,
          fontSize = 22.sp
        ),
        color = valueColor
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = tokens.textSecondary,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun GlassShortcutFeatureCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconGradient: List<Color>,
  cardGradient: List<Color>,
  onClick: () -> Unit,
  testTag: String
) {
  val shape = RoundedCornerShape(20.dp)
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag)
      .clip(shape)
      .background(Brush.horizontalGradient(cardGradient))
      .border(
        width = 1.4.dp,
        brush = Brush.horizontalGradient(
          listOf(
            iconGradient.first().copy(alpha = 0.90f),
            Color(0xFF6366F1).copy(alpha = 0.70f),
            iconGradient.last().copy(alpha = 0.80f)
          )
        ),
        shape = shape
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Brush.linearGradient(iconGradient))
            .border(
              width = 1.2.dp,
              brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.65f), iconGradient.first().copy(alpha = 0.4f))
              ),
              shape = RoundedCornerShape(15.dp)
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD8E4FF)
          )
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(24.dp)
      )
    }
  }
}

@Composable
private fun QuickActionTile(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String
) {
  val tokens = LocalCyberThemeTokens.current
  CyberCard(
    modifier = modifier,
    onClick = onClick,
    testTag = testTag
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tokens.primary,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = tokens.textPrimary,
        maxLines = 1
      )
    }
  }
}
