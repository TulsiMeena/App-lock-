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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AutoLockRepository
import com.example.data.ThemeRepository
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLockSettingsScreen(
  onTestLock: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val autoLockRepo = remember { AutoLockRepository.getInstance(context) }
  val themeRepo = remember { ThemeRepository.getInstance(context) }
  val lockOnExit by autoLockRepo.lockOnExit.collectAsStateWithLifecycle()
  val inactivityTimeout by autoLockRepo.inactivityTimeoutSeconds.collectAsStateWithLifecycle()
  val requireAuthForSettings by autoLockRepo.requireAuthForSettings.collectAsStateWithLifecycle()
  val lockOnScreenOff by autoLockRepo.lockOnScreenOff.collectAsStateWithLifecycle()
  val uninstallProtection by autoLockRepo.uninstallProtectionEnabled.collectAsStateWithLifecycle()
  val stealthMode by themeRepo.stealthMode.collectAsStateWithLifecycle()
  val enforcementEngine = remember { com.example.data.AppLockEnforcementEngine.getInstance(context) }
  val permissionState by enforcementEngine.permissionState.collectAsStateWithLifecycle()

  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "App Lock Settings",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_autolock_settings")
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
          .padding(horizontal = 16.dp)
          .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item {
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_high_level_app_switch_policy")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = "HIGH-LEVEL APP-SWITCH PRIVACY POLICY",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFF00E676)
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "• Instant Re-Lock on App Switch (Zero Session Leak)\n• Anti-Uninstall & Package Installer Lock Active\n• Opens ONLY on Verified Correct PIN / Password / Lock\n• Anti-Screenshot & Recent Apps Blur (FLAG_SECURE)\n• 5-Attempt Brute-Force Cooldown Lockout",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1)
              )
            }
          }
        }

        // UNINSTALL & FORCE-STOP PROTECTION CARD
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.Security,
            title = "Uninstall & Force-Stop Protection",
            subtitle = "Locks Package Installer & System Settings so nobody can uninstall or force-stop this app without your PIN/Password",
            checked = uninstallProtection,
            onCheckedChange = { autoLockRepo.setUninstallProtectionEnabled(it) },
            testTag = "switch_uninstall_protection"
          )
        }

        item {
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_device_admin_shield")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "OS Device Admin Anti-Uninstall Shield",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = if (permissionState.isDeviceAdminActive) {
                      "Device Administrator active • OS blocks app uninstallation"
                    } else {
                      "Optional OS-level lock that blocks launcher & Play Store uninstallation"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF93C5FD)
                  )
                }
                CyberBadge(
                  text = if (permissionState.isDeviceAdminActive) "ACTIVE" else "READY",
                  color = if (permissionState.isDeviceAdminActive) Color(0xFF00E676) else Color(0xFF00E5FF),
                  showDot = true
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              CyberButton(
                text = if (permissionState.isDeviceAdminActive) {
                  "Manage Device Admin Shield"
                } else {
                  "Activate Device Admin Anti-Uninstall"
                },
                icon = Icons.Default.Lock,
                onClick = {
                  enforcementEngine.grantTemporarySystemSettingsBypass()
                  try {
                    val adminComponent = android.content.ComponentName(
                      context,
                      com.example.service.AppLockDeviceAdminReceiver::class.java
                    )
                    val intent = android.content.Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                      putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                      putExtra(
                        android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        context.getString(R.string.device_admin_description)
                      )
                      addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                  } catch (_: Exception) {
                  }
                },
                outlined = permissionState.isDeviceAdminActive,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_activate_device_admin_autolock"
              )
            }
          }
        }

        // 1. REFERENCE IMAGE 3 CARD 1: "Auto Lock - Lock after 1 minute" + Timeout Chips
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.AvTimer,
            title = "Auto Lock",
            subtitle = when (inactivityTimeout) {
              0 -> "Immediate lock upon leaving"
              15 -> "Lock after 15 seconds"
              30 -> "Lock after 30 seconds"
              60 -> "Lock after 1 minute"
              300 -> "Lock after 5 minutes"
              else -> "Lock after $inactivityTimeout seconds"
            },
            checked = inactivityTimeout <= 60,
            onCheckedChange = { enabled ->
              autoLockRepo.setInactivityTimeoutSeconds(if (enabled) 60 else 300)
            },
            testTag = "switch_auto_lock_card"
          )
        }

        // Timeout selector chips row (Preserves chip_timeout_$seconds testTags)
        item {
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Inactivity Timeout Interval",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White
                )
                CyberBadge(
                  text = if (inactivityTimeout == 0) "IMMEDIATE" else "${inactivityTimeout}S",
                  color = Color(0xFF00E5FF),
                  showDot = false
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                val timeoutOptions = listOf(
                  Pair(0, "0s"),
                  Pair(15, "15s"),
                  Pair(30, "30s"),
                  Pair(60, "1m"),
                  Pair(300, "5m")
                )

                timeoutOptions.forEach { (seconds, label) ->
                  val isSelected = seconds == inactivityTimeout
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.25f) else tokens.surfaceVariant)
                      .border(
                        width = 1.dp,
                        color = if (isSelected) Color(0xFF00E5FF) else tokens.surfaceBorder,
                        shape = RoundedCornerShape(10.dp)
                      )
                      .clickable { autoLockRepo.setInactivityTimeoutSeconds(seconds) }
                      .padding(vertical = 9.dp)
                      .testTag("chip_timeout_$seconds"),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                      ),
                      color = if (isSelected) Color.White else tokens.textMuted
                    )
                  }
                }
              }
            }
          }
        }

        // 2. REFERENCE IMAGE 3 CARD 2: "Lock Immediately on Exit"
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.LockReset,
            title = "Lock Immediately on Exit",
            subtitle = "Require authentication when returning from background",
            checked = lockOnExit,
            onCheckedChange = { autoLockRepo.setLockOnExit(it) },
            testTag = "switch_lock_on_exit"
          )
        }

        // 3. REFERENCE IMAGE 3 CARD 3: "Lock on Screen Off"
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.ScreenLockPortrait,
            title = "Lock on Screen Off",
            subtitle = "Automatically lock app session when display turns off",
            checked = lockOnScreenOff,
            onCheckedChange = { autoLockRepo.setLockOnScreenOff(it) },
            testTag = "switch_lock_on_screen_off"
          )
        }

        // 4. REFERENCE IMAGE 3 CARD 4: "Settings Protection Policy"
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.Security,
            title = "Settings Protection Policy",
            subtitle = "Require authentication for sensitive security settings",
            checked = requireAuthForSettings,
            onCheckedChange = { autoLockRepo.setRequireAuthForSettings(it) },
            testTag = "switch_require_auth_settings"
          )
        }

        // 5. REFERENCE IMAGE 3 CARD 5: "Hide Notifications / Stealth Mode"
        item {
          GlassAppLockSettingCard(
            icon = Icons.Default.NotificationsOff,
            title = "Hide Notifications & Traces",
            subtitle = "Hide lock indicators and pattern trace lines during unlock",
            checked = stealthMode,
            onCheckedChange = { themeRepo.setStealthMode(it) },
            testTag = "switch_autolock_stealth"
          )
        }

        // 6. TEST AUTO-LOCK BUTTON
        item {
          Spacer(modifier = Modifier.height(4.dp))
          CyberButton(
            text = "Test Auto-Lock Protocol Now",
            icon = Icons.Default.Lock,
            onClick = onTestLock,
            modifier = Modifier.fillMaxWidth(),
            testTag = "btn_test_auto_lock"
          )
        }

        // 7. SCOPE NOTICE
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color(0xFF10193B).copy(alpha = 0.75f))
              .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
              .padding(12.dp)
          ) {
            Row(verticalAlignment = Alignment.Top) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color(0xFF00E5FF),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Automated rules ensure the application immediately returns to a secure locked state whenever unattended, leaving the foreground, or upon timeout.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF93C5FD)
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
private fun GlassAppLockSettingCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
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
            Color(0xFF182558).copy(alpha = 0.64f)
          )
        )
      )
      .border(
        1.35.dp,
        Brush.horizontalGradient(
          listOf(
            Color(0xFF00E5FF).copy(alpha = 0.85f),
            Color(0xFFD946EF).copy(alpha = 0.65f)
          )
        ),
        RoundedCornerShape(20.dp)
      )
      .padding(horizontal = 16.dp, vertical = 14.dp)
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
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.linearGradient(
                listOf(Color(0xFF1D4ED8), Color(0xFF0284C7))
              )
            )
            .border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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

      Spacer(modifier = Modifier.width(8.dp))

      val (switchSoundEngine, switchView) = rememberAppSoundPlayer()
      Switch(
        checked = checked,
        onCheckedChange = { next ->
          switchSoundEngine.playToggle(switchView, next)
          onCheckedChange(next)
        },
        modifier = Modifier.testTag(testTag),
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = Color(0xFF00E5FF),
          uncheckedThumbColor = Color(0xFF94A3B8),
          uncheckedTrackColor = Color(0xFF1E293B)
        )
      )
    }
  }
}
