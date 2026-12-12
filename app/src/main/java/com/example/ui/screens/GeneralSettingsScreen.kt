package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MotionPhotosOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ThemeRepository
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.components.Glowing3DShieldEmblem
import com.example.ui.components.GoldenKeyPreviewDialog
import com.example.ui.components.GoldenKeySettingsCard
import com.example.ui.components.GoldenKeyUnlockConfig
import com.example.ui.theme.AppTheme
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralSettingsScreen(
  currentTheme: AppTheme,
  forceDark: Boolean,
  onToggleForceDark: (Boolean) -> Unit,
  reducedMotion: Boolean,
  onToggleReducedMotion: (Boolean) -> Unit,
  hapticFeedback: Boolean,
  onToggleHaptic: (Boolean) -> Unit,
  stealthMode: Boolean,
  onToggleStealth: (Boolean) -> Unit,
  soundEffectsEnabled: Boolean = true,
  onToggleSoundEffects: (Boolean) -> Unit = {},
  batterySaverEnabled: Boolean = false,
  onToggleBatterySaver: (Boolean) -> Unit = {},
  intruderThreshold: Int = 3,
  onSetIntruderThreshold: (Int) -> Unit = {},
  isDecoyEnabled: Boolean = false,
  inactivityTimeoutSeconds: Int = 30,
  isSettingsSessionUnlocked: Boolean = false,
  onLockSettingsSession: () -> Unit = {},
  onRequestUnlockSettingsSession: () -> Unit = {},
  onNavigateToDecoySettings: () -> Unit = {},
  onNavigateToAutoLockSettings: () -> Unit = {},
  onNavigateToBackupRestore: () -> Unit = {},
  onNavigateToEventLog: () -> Unit = {},
  onNavigateToAnimStudio: () -> Unit = {},
  onNavigateToPermissionsSetup: () -> Unit = {},
  isEnforcementActive: Boolean = false,
  onNavigateToThemeSelection: () -> Unit,
  onNavigateBack: () -> Unit,
  onNavigateToTab: ((String) -> Unit)? = null
) {
  var showAboutAppScreen by remember { mutableStateOf(false) }
  var showGoldenKeyPreview by remember { mutableStateOf(false) }
  var infoDialogTitle by remember { mutableStateOf<String?>(null) }
  var infoDialogBody by remember { mutableStateOf<String?>(null) }

  BackHandler {
    if (showGoldenKeyPreview) {
      showGoldenKeyPreview = false
    } else if (showAboutAppScreen) {
      showAboutAppScreen = false
    } else {
      onNavigateBack()
    }
  }

  val context = LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val themeRepository = remember { ThemeRepository.getInstance(context) }
  val autoLockRepository = remember { com.example.data.AutoLockRepository.getInstance(context) }
  val uninstallProtectionEnabled by autoLockRepository.uninstallProtectionEnabled.collectAsStateWithLifecycle()
  val goldenKeyEnabled by themeRepository.goldenKeyUnlockEnabled.collectAsStateWithLifecycle()
  val goldenKeyStyle by themeRepository.goldenKeyUnlockStyle.collectAsStateWithLifecycle()
  val goldenKeyParticles by themeRepository.goldenKeyParticlesEnabled.collectAsStateWithLifecycle()
  val goldenKeySound by themeRepository.goldenKeySoundEnabled.collectAsStateWithLifecycle()
  val goldenKeySpeed by themeRepository.goldenKeyAnimationSpeed.collectAsStateWithLifecycle()

  val goldenKeyConfig = remember(
    goldenKeyEnabled,
    goldenKeyStyle,
    goldenKeyParticles,
    goldenKeySound,
    goldenKeySpeed
  ) {
    GoldenKeyUnlockConfig(
      enabled = goldenKeyEnabled,
      style = goldenKeyStyle,
      particlesEnabled = goldenKeyParticles,
      soundEnabled = goldenKeySound,
      speed = goldenKeySpeed
    )
  }

  if (showGoldenKeyPreview) {
    GoldenKeyPreviewDialog(
      config = goldenKeyConfig,
      onStyleSelect = { themeRepository.setGoldenKeyUnlockStyle(it) },
      onDismiss = { showGoldenKeyPreview = false }
    )
  }

  if (showAboutAppScreen) {
    AboutAppReferenceScreen(
      onClose = { showAboutAppScreen = false },
      onOpenPrivacyPolicy = {
        infoDialogTitle = "Privacy Policy"
        infoDialogBody = "Lockora processes all credentials, biometric prompts, app lock rules, and security event logs 100% locally on your device. No personal data, PINs, or app usage statistics are ever transmitted to external servers."
      },
      onShareApp = {
        try {
          val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Lockora")
            putExtra(
              Intent.EXTRA_TEXT,
              "Protect your privacy and lock your apps securely with Lockora (Version 1.0.0)."
            )
          }
          context.startActivity(Intent.createChooser(shareIntent, "Share Lockora"))
        } catch (_: Exception) {
        }
      }
    )
    if (infoDialogTitle != null && infoDialogBody != null) {
      AlertDialog(
        onDismissRequest = {
          infoDialogTitle = null
          infoDialogBody = null
        },
        title = {
          Text(
            text = infoDialogTitle!!,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
        },
        text = {
          Text(
            text = infoDialogBody!!,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1)
          )
        },
        confirmButton = {
          TextButton(onClick = {
            infoDialogTitle = null
            infoDialogBody = null
          }) {
            Text("Close", color = Color(0xFF00E5FF))
          }
        },
        containerColor = Color(0xFF101736),
        shape = RoundedCornerShape(20.dp)
      )
    }
    return
  }

  if (infoDialogTitle != null && infoDialogBody != null) {
    AlertDialog(
      onDismissRequest = {
        infoDialogTitle = null
        infoDialogBody = null
      },
      title = {
        Text(
          text = infoDialogTitle!!,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White
        )
      },
      text = {
        Text(
          text = infoDialogBody!!,
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFCBD5E1)
        )
      },
      confirmButton = {
        TextButton(onClick = {
          infoDialogTitle = null
          infoDialogBody = null
        }) {
          Text("OK", color = Color(0xFF00E5FF))
        }
      },
      containerColor = Color(0xFF101736),
      shape = RoundedCornerShape(20.dp)
    )
  }

  CosmicGlassBackground {
    Scaffold(
      bottomBar = {
        if (onNavigateToTab != null) {
          com.example.ui.components.CyberBottomNavigationBar(
            currentRoute = com.example.ui.navigation.Screen.GeneralSettings.route,
            onNavigateToTab = onNavigateToTab
          )
        }
      },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = Color(0xFF60A5FA),
                modifier = Modifier.size(24.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = tokens.textPrimary
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_settings")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // =====================================================
        // REFERENCE IMAGE 1, 2 & 3 MAIN SETTINGS MENU CARDS
        // =====================================================
        item {
          ReferenceSettingsMenuCard(
            title = "General Settings",
            subtitle = "App Behavior & Preferences",
            icon = Icons.Default.Settings,
            iconColor = Color(0xFF00E5FF),
            onClick = onNavigateToAutoLockSettings,
            testTag = "card_ref_general_settings"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "Security & Privacy",
            subtitle = "Advanced Security Options",
            icon = Icons.Default.Lock,
            iconColor = Color(0xFF38BDF8),
            onClick = onNavigateToEventLog,
            testTag = "card_ref_security_privacy"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "Theme",
            subtitle = "Dark / Light Mode",
            icon = Icons.Default.AutoAwesome,
            iconColor = Color(0xFFA855F7),
            onClick = onNavigateToThemeSelection,
            testTag = "btn_open_theme_selection"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "Notifications",
            subtitle = "Alerts & Reminders",
            icon = Icons.Default.Notifications,
            iconColor = Color(0xFFEC4899),
            onClick = { onToggleStealth(!stealthMode) },
            testTag = "card_ref_notifications"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "Help & Support",
            subtitle = "Get Help & FAQs",
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            iconColor = Color(0xFF00E5FF),
            onClick = {
              infoDialogTitle = "Help & Support"
              infoDialogBody = "1. Select apps in 'Select Apps' tab.\n2. Configure PIN, Pattern, Password, or Biometrics in 'Lock Types & Styles'.\n3. Enable App-Lock Accessibility Service in 'Permissions & Enforcement Setup' for real-time protection."
            },
            testTag = "card_ref_help_support"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "Privacy Policy",
            subtitle = "Our Privacy Policy",
            icon = Icons.Default.PrivacyTip,
            iconColor = Color(0xFF10B981),
            onClick = {
              infoDialogTitle = "Privacy Policy"
              infoDialogBody = "Lockora stores all credentials (salted SHA-256) and security logs strictly on-device. No personal data, usage history, or credentials ever leave your phone."
            },
            testTag = "card_ref_privacy_policy"
          )
        }

        item {
          ReferenceSettingsMenuCard(
            title = "About App",
            subtitle = "Version 1.0.0",
            icon = Icons.Default.Info,
            iconColor = Color(0xFF60A5FA),
            onClick = { showAboutAppScreen = true },
            testTag = "card_ref_about_app"
          )
        }

        // =====================================================
        // GOLDEN KEY UNLOCK — PREMIUM 3D UNLOCK EXPERIENCE
        // =====================================================
        item {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "GOLDEN KEY UNLOCK",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFFFFDF73),
            modifier = Modifier.testTag("section_header_golden_key_unlock")
          )
        }

        item {
          GoldenKeySettingsCard(
            config = goldenKeyConfig,
            onEnabledChange = { themeRepository.setGoldenKeyUnlockEnabled(it) },
            onStyleChange = { themeRepository.setGoldenKeyUnlockStyle(it) },
            onParticlesChange = { themeRepository.setGoldenKeyParticlesEnabled(it) },
            onSoundChange = { themeRepository.setGoldenKeySoundEnabled(it) },
            onSpeedChange = { themeRepository.setGoldenKeyAnimationSpeed(it) },
            onPreviewClick = { showGoldenKeyPreview = true }
          )
        }

        // =====================================================
        // EXISTING WORKING SETTINGS & CONTROLS (100% PRESERVED)
        // =====================================================
        item {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "PROTECTION & ENFORCEMENT",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = tokens.primary
          )
        }

        // Permissions & Enforcement Setup
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToPermissionsSetup,
            testTag = "btn_open_permissions_setup"
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tokens.primary.copy(alpha = 0.14f))
                    .border(1.dp, tokens.primary.copy(alpha = 0.45f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "Permissions & Enforcement Setup",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (isEnforcementActive) {
                      "App-Lock Accessibility Service active"
                    } else {
                      "Enable Accessibility Service in Android Settings"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (isEnforcementActive) "ACTIVE" else "REQUIRED",
                color = if (isEnforcementActive) StatusArmed else StatusAlert,
                showDot = true
              )
            }
          }
        }

        // Smart Auto-Lock Rules
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToAutoLockSettings,
            testTag = "btn_open_autolock_settings"
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tokens.primary.copy(alpha = 0.14f))
                    .border(1.dp, tokens.primary.copy(alpha = 0.45f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AvTimer,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "Smart Auto-Lock Rules",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (inactivityTimeoutSeconds == 0) "Immediate lock on background" else "Lock after ${inactivityTimeoutSeconds}s inactivity • Screen-off lock",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (inactivityTimeoutSeconds == 0) "IMMEDIATE" else "${inactivityTimeoutSeconds}S",
                color = tokens.primary,
                showDot = false
              )
            }
          }
        }

        // Uninstall & Force-Stop Protection
        item {
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_settings_uninstall_protection")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                      if (uninstallProtectionEnabled) StatusArmed.copy(alpha = 0.14f)
                      else StatusAlert.copy(alpha = 0.14f)
                    )
                    .border(
                      1.dp,
                      if (uninstallProtectionEnabled) StatusArmed else StatusAlert,
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = if (uninstallProtectionEnabled) StatusArmed else StatusAlert,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "Uninstall & Force-Stop Protection",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (uninstallProtectionEnabled) {
                      "Package Installer & System Settings locked behind PIN/Password"
                    } else {
                      "Disabled • Enable to prevent unauthorized app uninstall"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              Switch(
                checked = uninstallProtectionEnabled,
                onCheckedChange = { enabled ->
                  soundEngine.playToggle(view, enabled)
                  autoLockRepository.setUninstallProtectionEnabled(enabled)
                },
                modifier = Modifier.testTag("switch_settings_uninstall_protection"),
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = Color(0xFF00E5FF)
                )
              )
            }
          }
        }

        // Settings Protection & Security Session
        item {
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(if (isSettingsSessionUnlocked) StatusArmed.copy(alpha = 0.15f) else StatusAlert.copy(alpha = 0.15f))
                      .border(1.dp, if (isSettingsSessionUnlocked) StatusArmed else StatusAlert, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = if (isSettingsSessionUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                      contentDescription = null,
                      tint = if (isSettingsSessionUnlocked) StatusArmed else StatusAlert,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Settings Protection",
                      style = MaterialTheme.typography.titleSmall,
                      color = tokens.textPrimary
                    )
                    Text(
                      text = if (isSettingsSessionUnlocked) "Authenticated Session Active" else "Settings Guard Engaged",
                      style = MaterialTheme.typography.bodySmall,
                      color = tokens.textSecondary
                    )
                  }
                }

                CyberBadge(
                  text = if (isSettingsSessionUnlocked) "UNLOCKED" else "PROTECTED",
                  color = if (isSettingsSessionUnlocked) StatusArmed else StatusAlert,
                  showDot = true
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              if (isSettingsSessionUnlocked) {
                CyberButton(
                  text = "Lock Settings Now",
                  icon = Icons.Default.Lock,
                  onClick = onLockSettingsSession,
                  modifier = Modifier.fillMaxWidth(),
                  outlined = true,
                  testTag = "btn_lock_settings_now"
                )
              } else {
                CyberButton(
                  text = "Authenticate Settings Session",
                  icon = Icons.Default.LockOpen,
                  onClick = onRequestUnlockSettingsSession,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_unlock_settings_session"
                )
              }
            }
          }
        }

        // Decoy / Fake Lock Mode
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToDecoySettings,
            testTag = "btn_open_decoy_settings"
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(tokens.primary.copy(alpha = 0.14f))
                      .border(1.dp, tokens.primary.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Shield,
                      contentDescription = null,
                      tint = tokens.primary,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(14.dp))
                  Column {
                    Text(
                      text = "Decoy / Fake Lock Mode",
                      style = MaterialTheme.typography.titleSmall,
                      color = tokens.textPrimary
                    )
                    Text(
                      text = if (isDecoyEnabled) "Decoy PIN armed • Safe diversion hub active" else "Configure secondary PIN for duress diversion",
                      style = MaterialTheme.typography.bodySmall,
                      color = tokens.textSecondary
                    )
                  }
                }

                CyberBadge(
                  text = if (isDecoyEnabled) "ARMED" else "OFF",
                  color = if (isDecoyEnabled) StatusArmed else StatusUnarmed,
                  showDot = isDecoyEnabled
                )
              }

              Spacer(modifier = Modifier.height(12.dp))
              SettingToggleRow(
                icon = Icons.Default.VisibilityOff,
                title = stringResource(R.string.settings_stealth_desc),
                description = "Hide lock indicators and pattern trace lines during unlock",
                checked = stealthMode,
                onCheckedChange = onToggleStealth,
                testTag = "switch_stealth"
              )
            }
          }
        }

        // Intruder Detection Threshold + Security Event Log
        item {
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Intruder Detection Threshold",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                CyberBadge(
                  text = "$intruderThreshold ATTEMPTS",
                  color = tokens.primary,
                  showDot = false
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                val options = listOf(2, 3, 4, 5, 10)
                options.forEach { count ->
                  val isSelected = count == intruderThreshold
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isSelected) tokens.primary.copy(alpha = 0.22f) else tokens.surfaceVariant)
                      .border(
                        width = 1.dp,
                        color = if (isSelected) tokens.primary else tokens.surfaceBorder,
                        shape = RoundedCornerShape(10.dp)
                      )
                      .clickable { onSetIntruderThreshold(count) }
                      .padding(horizontal = 14.dp, vertical = 8.dp)
                      .testTag("chip_threshold_$count"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "$count",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (isSelected) tokens.primary else tokens.textMuted
                    )
                  }
                }
              }
            }
          }
        }

        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToEventLog,
            testTag = "btn_open_event_log_from_settings"
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Security Event Log",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "Audit chronological authentication attempts & alerts",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = tokens.textMuted,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }

        // Experience & Appearance Toggles
        item {
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
              SettingToggleRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                title = "Custom Sound Effects",
                description = "Play crisp tactile button clicks, keypad taps, and unlock sounds",
                checked = soundEffectsEnabled,
                onCheckedChange = onToggleSoundEffects,
                testTag = "switch_sound_effects"
              )
              Spacer(modifier = Modifier.height(12.dp))
              SettingToggleRow(
                icon = Icons.Default.TouchApp,
                title = stringResource(R.string.settings_haptic_title),
                description = stringResource(R.string.settings_haptic_desc),
                checked = hapticFeedback,
                onCheckedChange = onToggleHaptic,
                testTag = "switch_haptic"
              )
              Spacer(modifier = Modifier.height(12.dp))
              SettingToggleRow(
                icon = Icons.Default.BatterySaver,
                title = "Battery Saver Optimization",
                description = "Optimize rendering to conserve battery power",
                checked = batterySaverEnabled,
                onCheckedChange = onToggleBatterySaver,
                testTag = "switch_battery_saver"
              )
              Spacer(modifier = Modifier.height(12.dp))
              SettingToggleRow(
                icon = Icons.Default.MotionPhotosOff,
                title = stringResource(R.string.settings_reduced_motion_title),
                description = stringResource(R.string.settings_reduced_motion_desc),
                checked = reducedMotion,
                onCheckedChange = onToggleReducedMotion,
                testTag = "switch_reduced_motion"
              )
              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (forceDark) tokens.primary.copy(alpha = 0.18f) else tokens.surfaceVariant)
                    .border(
                      width = 1.dp,
                      color = if (forceDark) tokens.primary else tokens.surfaceBorder,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleForceDark(true) }
                    .padding(vertical = 10.dp, horizontal = 12.dp)
                    .testTag("btn_theme_mode_dark"),
                  contentAlignment = Alignment.Center
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.DarkMode,
                      contentDescription = null,
                      tint = if (forceDark) tokens.primary else tokens.textMuted,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Dark Mode",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (forceDark) tokens.primary else tokens.textSecondary
                    )
                  }
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (!forceDark) tokens.primary.copy(alpha = 0.18f) else tokens.surfaceVariant)
                    .border(
                      width = 1.dp,
                      color = if (!forceDark) tokens.primary else tokens.surfaceBorder,
                      shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggleForceDark(false) }
                    .padding(vertical = 10.dp, horizontal = 12.dp)
                    .testTag("btn_theme_mode_light"),
                  contentAlignment = Alignment.Center
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.LightMode,
                      contentDescription = null,
                      tint = if (!forceDark) tokens.primary else tokens.textMuted,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Light Mode",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (!forceDark) tokens.primary else tokens.textSecondary
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))
              SettingToggleRow(
                icon = Icons.Default.DarkMode,
                title = "Dark Cosmic Glass Theme",
                description = "Switch between Dark and Light mode palettes",
                checked = forceDark,
                onCheckedChange = onToggleForceDark,
                testTag = "switch_force_dark"
              )
            }
          }
        }

        // Backup & Restore
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToBackupRestore,
            testTag = "btn_open_backup_restore"
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.CloudSync,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Backup & Restore",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "Export or restore non-sensitive settings locally",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = "SAFE JSON",
                color = tokens.primary,
                showDot = false
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

/**
 * Reference Image 3 "About App" full screen view:
 * Gear icon + "About App" + Close "X" at top,
 * 3D Glowing Shield with Padlock in center,
 * "Advanced App Lock", "Version 1.0.0",
 * "Your privacy is our priority. Lock, protect and stay secure.",
 * "Developer : Advanced Studio",
 * and bottom dual buttons: "Privacy Policy" | "Share App".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutAppReferenceScreen(
  onClose: () -> Unit,
  onOpenPrivacyPolicy: () -> Unit,
  onShareApp: () -> Unit
) {
  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = Color(0xFF60A5FA),
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "About App",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
              )
            }
          },
          actions = {
            val (aboutSoundEngine, aboutView) = rememberAppSoundPlayer()
            IconButton(
              onClick = {
                aboutSoundEngine.playClick(aboutView)
                onClose()
              },
              modifier = Modifier.testTag("btn_close_about_app")
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close About App",
                tint = Color.White
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White
          )
        )
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 24.dp)
          .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Spacer(modifier = Modifier.height(12.dp))

        Column(
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(132.dp)
              .clip(RoundedCornerShape(30.dp))
              .background(Color(0xFF080B12))
              .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                  colors = listOf(Color(0xFFF6E3B4), Color(0xFFD4AF5A), Color(0xFF8B6B2B))
                ),
                shape = RoundedCornerShape(30.dp)
              )
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_launcher_art),
              contentDescription = stringResource(R.string.app_name),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = "Lockora",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold
            ),
            color = Color.White,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "Version 1.0.0",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF93C5FD),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(20.dp))

          Text(
            text = "Your privacy is our priority.\nLock, protect and stay secure.",
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.Medium,
              lineHeight = 24.sp
            ),
            color = Color.White.copy(alpha = 0.92f),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(22.dp))

          Text(
            text = "Developer : Advanced Studio",
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF93C5FD),
            textAlign = TextAlign.Center
          )
        }

        // Bottom Dual Pill Buttons: "Privacy Policy" | "Share App"
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(50))
              .background(Color(0xFF152252))
              .border(
                1.4.dp,
                Color(0xFF00E5FF).copy(alpha = 0.75f),
                RoundedCornerShape(50)
              )
              .clickable(onClick = onOpenPrivacyPolicy)
              .testTag("btn_about_privacy_policy"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Privacy Policy",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(50))
              .background(
                Brush.horizontalGradient(
                  listOf(Color(0xFF3B82F6), Color(0xFFA855F7), Color(0xFFEC4899))
                )
              )
              .border(
                1.4.dp,
                Color.White.copy(alpha = 0.7f),
                RoundedCornerShape(50)
              )
              .clickable(onClick = onShareApp)
              .testTag("btn_about_share_app"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Share App",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = Color.White
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ReferenceSettingsMenuCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconColor: Color,
  onClick: () -> Unit,
  testTag: String
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(
        Brush.horizontalGradient(
          listOf(
            Color(0xFF0E1B42).copy(alpha = 0.66f),
            Color(0xFF172356).copy(alpha = 0.64f)
          )
        )
      )
      .border(
        1.35.dp,
        Brush.horizontalGradient(
          listOf(iconColor.copy(alpha = 0.85f), Color(0xFFD946EF).copy(alpha = 0.55f))
        ),
        RoundedCornerShape(20.dp)
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(iconColor.copy(alpha = 0.18f))
            .border(1.2.dp, iconColor.copy(alpha = 0.8f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White
          )
          Spacer(modifier = Modifier.height(2.dp))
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
        tint = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.size(22.dp)
      )
    }
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tokens.primary,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = tokens.textPrimary
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Switch(
      checked = checked,
      onCheckedChange = { next ->
        soundEngine.playToggle(view, next)
        onCheckedChange(next)
      },
      modifier = Modifier.testTag(testTag),
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = tokens.primary,
        uncheckedThumbColor = tokens.textMuted,
        uncheckedTrackColor = tokens.surfaceVariant
      )
    )
  }
}
