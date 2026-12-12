package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EnforcementPermissionState
import com.example.data.model.AuthMethod
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed
import com.example.ui.theme.rememberAppSoundPlayer

private val GoldWarningAmber = Color(0xFFD99B26)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsSetupScreen(
  permissionState: EnforcementPermissionState,
  authMethod: AuthMethod,
  selectedAppsCount: Int,
  onRefreshPermissions: () -> Unit,
  onNavigateToAuthSettings: () -> Unit,
  onNavigateToAppSelection: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val autoLockRepo = remember { com.example.data.AutoLockRepository.getInstance(context) }
  val uninstallProtection by autoLockRepo.uninstallProtectionEnabled.collectAsStateWithLifecycle()

  // Re-evaluate system permissions automatically whenever the user returns from Android Settings
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        onRefreshPermissions()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val isAuthReady = authMethod != AuthMethod.NONE
  val isAppsReady = selectedAppsCount > 0
  val isEnforcementReady = permissionState.isPrimaryEnforcementActive
  val isFullyActive = isAuthReady && isAppsReady && isEnforcementReady

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Permissions & Enforcement Setup",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
          )
        },
        navigationIcon = {
          IconButton(
            onClick = {
              soundEngine.playClick(view)
              onNavigateBack()
            },
            modifier = Modifier.testTag("btn_back_permissions_setup")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = tokens.primary
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              soundEngine.playClick(view)
              onRefreshPermissions()
            },
            modifier = Modifier.testTag("btn_refresh_permissions")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh Permission Status",
              tint = tokens.primary
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = tokens.background,
          titleContentColor = tokens.textPrimary
        )
      )
    },
    containerColor = tokens.background
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item { Spacer(modifier = Modifier.height(4.dp)) }

      // 1. OVERALL ENFORCEMENT STATUS HERO
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_permissions_overall_status"),
          borderBrush = if (isFullyActive) tokens.glowBorderBrush else null
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                      if (isFullyActive) StatusArmed.copy(alpha = 0.16f)
                      else GoldWarningAmber.copy(alpha = 0.16f)
                    )
                    .border(
                      1.dp,
                      if (isFullyActive) StatusArmed else GoldWarningAmber,
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (isFullyActive) Icons.Default.VerifiedUser else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isFullyActive) StatusArmed else GoldWarningAmber,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = if (isFullyActive) "Protection Active" else "Enforcement Setup Required",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (isFullyActive) {
                      "OS foreground interception & authentication ready"
                    } else if (!isEnforcementReady) {
                      "Enable App-Lock Accessibility Service to guard apps"
                    } else {
                      "Complete credential and protected app selection"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (isFullyActive) "ARMED" else "STANDBY",
                color = if (isFullyActive) StatusArmed else GoldWarningAmber,
                showDot = true
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "You are always in control: Lockora never grants sensitive permissions silently. Use the controls below to review and enable system permissions in Android Settings.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
          }
        }
      }

      // 2. PRIMARY ENFORCEMENT SERVICE (ACCESSIBILITY)
      item {
        Text(
          text = "REQUIRED OS ENFORCEMENT SERVICE",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.primary
        )
      }

      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_accessibility_permission")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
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
                    imageVector = Icons.Default.AccessibilityNew,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "App-Lock Accessibility Service",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (isEnforcementReady) {
                      "Service enabled • Real-time launch detection active"
                    } else {
                      "Not enabled • Required to intercept protected apps"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isEnforcementReady) StatusArmed else GoldWarningAmber
                  )
                }
              }

              CyberBadge(
                text = if (isEnforcementReady) "ENABLED" else "REQUIRED",
                color = if (isEnforcementReady) StatusArmed else StatusAlert,
                showDot = true
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Why this is needed: Android requires an event-driven Accessibility Service to detect when a protected third-party app opens so the lock screen can be displayed immediately without battery-draining polling.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(tokens.surfaceVariant)
                .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(10.dp))
                .padding(12.dp)
            ) {
              Text(
                text = "Strict Privacy Guarantee: Window content retrieval is disabled (canRetrieveWindowContent = false). The service checks ONLY the foreground package name on window change and never reads screen text, passwords, or personal messages.",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textMuted
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = if (isEnforcementReady) "Manage in Accessibility Settings" else "Open Accessibility Settings",
              icon = Icons.AutoMirrored.Filled.OpenInNew,
              onClick = { openAccessibilitySettings(context) },
              outlined = isEnforcementReady,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_open_accessibility_settings"
            )
          }
        }
      }

      // 2B. UNINSTALL & FORCE-STOP PROTECTION (PACKAGE INSTALLER LOCK + DEVICE ADMIN)
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_uninstall_protection")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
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
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Uninstall & Force-Stop Protection",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (uninstallProtection) {
                      "Package Installer & Settings Locked • Anti-Uninstall Active"
                    } else {
                      "Disabled • Enable to block unauthorized uninstallation"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uninstallProtection) StatusArmed else GoldWarningAmber
                  )
                }
              }

              androidx.compose.material3.Switch(
                checked = uninstallProtection,
                onCheckedChange = { enabled ->
                  soundEngine.playToggle(view, enabled)
                  autoLockRepo.setUninstallProtectionEnabled(enabled)
                },
                modifier = Modifier.testTag("switch_permissions_uninstall_protection")
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Dual-Layer Shield: Layer 1 intercepts Package Installer & Android Settings with your Master PIN/Password so intruders cannot uninstall or force-stop Lockora. Layer 2 activates Android Device Administrator to block home-screen & Play Store uninstallation.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))
            CyberButton(
              text = if (permissionState.isDeviceAdminActive) {
                "Device Admin Active (Manage)"
              } else {
                "Enable Device Admin Anti-Uninstall Shield"
              },
              icon = Icons.Default.Security,
              onClick = { openDeviceAdminSettings(context) },
              outlined = permissionState.isDeviceAdminActive,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_toggle_device_admin"
            )
          }
        }
      }

      // 3. OPTIONAL / DIAGNOSTIC PERMISSIONS (USAGE ACCESS & BATTERY)
      item {
        Text(
          text = "OPTIONAL SYSTEM DIAGNOSTICS & RELIABILITY",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.primary
        )
      }

      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_usage_access_permission")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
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
                    imageVector = Icons.Default.QueryStats,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Usage Access (Secondary Verification)",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (permissionState.isUsageAccessGranted) "Granted in system settings" else "Optional • Not required when Accessibility is active",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (permissionState.isUsageAccessGranted) "GRANTED" else "OPTIONAL",
                color = if (permissionState.isUsageAccessGranted) StatusArmed else StatusUnarmed,
                showDot = permissionState.isUsageAccessGranted
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "Allows verifying foreground app usage statistics if required on custom OEM firmware. Continuous UsageStats polling is disabled by default to preserve battery.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = "Open Usage Access Settings",
              icon = Icons.AutoMirrored.Filled.OpenInNew,
              onClick = { openUsageAccessSettings(context) },
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_open_usage_access_settings"
            )
          }
        }
      }

      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_battery_optimization")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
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
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Background Service Reliability",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (permissionState.isBatteryOptimizationIgnored) {
                      "Unrestricted background execution enabled"
                    } else {
                      "Standard battery optimization active"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (permissionState.isBatteryOptimizationIgnored) "UNRESTRICTED" else "STANDARD",
                color = if (permissionState.isBatteryOptimizationIgnored) StatusArmed else tokens.primary,
                showDot = false
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "On devices with aggressive battery management, setting Lockora to Unrestricted prevents the OS from stopping the lock service in the background.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = "Open App Battery Settings",
              icon = Icons.AutoMirrored.Filled.OpenInNew,
              onClick = { openBatteryOptimizationSettings(context) },
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_open_battery_settings"
            )
          }
        }
      }

      // 4. PROTECTION PREREQUISITES CHECKLIST
      item {
        Text(
          text = "PROTECTION PREREQUISITES",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.primary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            PrerequisiteRow(
              title = "1. Master Authentication Credential",
              subtitle = if (isAuthReady) "Configured (${authMethod.displayName})" else "Not configured",
              completed = isAuthReady,
              actionLabel = if (isAuthReady) "Change" else "Set Up",
              onAction = onNavigateToAuthSettings,
              testTag = "btn_prereq_auth"
            )
            HorizontalDivider(color = tokens.surfaceBorder)
            PrerequisiteRow(
              title = "2. Protected Applications",
              subtitle = if (isAppsReady) "$selectedAppsCount app(s) selected for guard" else "0 apps selected",
              completed = isAppsReady,
              actionLabel = "Select Apps",
              onAction = onNavigateToAppSelection,
              testTag = "btn_prereq_apps"
            )
            HorizontalDivider(color = tokens.surfaceBorder)
            PrerequisiteRow(
              title = "3. App-Lock Accessibility Service",
              subtitle = if (isEnforcementReady) "Active in Android Settings" else "Enable in Accessibility Settings",
              completed = isEnforcementReady,
              actionLabel = "Settings",
              onAction = { openAccessibilitySettings(context) },
              testTag = "btn_prereq_accessibility"
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@Composable
private fun PrerequisiteRow(
  title: String,
  subtitle: String,
  completed: Boolean,
  actionLabel: String,
  onAction: () -> Unit,
  testTag: String
) {
  val tokens = LocalCyberThemeTokens.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.Security,
        contentDescription = null,
        tint = if (completed) StatusArmed else tokens.textMuted,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = tokens.textPrimary
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = if (completed) StatusArmed else tokens.textSecondary
        )
      }
    }
    Spacer(modifier = Modifier.width(8.dp))
    CyberButton(
      text = actionLabel,
      onClick = onAction,
      outlined = true,
      testTag = testTag
    )
  }
}

private fun openAccessibilitySettings(context: Context) {
  com.example.data.AppLockEnforcementEngine.getInstance(context).grantTemporarySystemSettingsBypass()
  try {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    openFallbackAppSettings(context)
  }
}

private fun openUsageAccessSettings(context: Context) {
  com.example.data.AppLockEnforcementEngine.getInstance(context).grantTemporarySystemSettingsBypass()
  try {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    openFallbackAppSettings(context)
  }
}

private fun openBatteryOptimizationSettings(context: Context) {
  com.example.data.AppLockEnforcementEngine.getInstance(context).grantTemporarySystemSettingsBypass()
  try {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    openFallbackAppSettings(context)
  }
}

private fun openDeviceAdminSettings(context: Context) {
  com.example.data.AppLockEnforcementEngine.getInstance(context).grantTemporarySystemSettingsBypass()
  try {
    val adminComponent = android.content.ComponentName(
      context,
      com.example.service.AppLockDeviceAdminReceiver::class.java
    )
    val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
      putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
      putExtra(
        android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
        context.getString(com.example.R.string.device_admin_description)
      )
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
    openFallbackAppSettings(context)
  }
}

private fun openFallbackAppSettings(context: Context) {
  com.example.data.AppLockEnforcementEngine.getInstance(context).grantTemporarySystemSettingsBypass()
  try {
    val intent = Intent(
      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
      Uri.fromParts("package", context.packageName, null)
    ).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
  } catch (_: Exception) {
  }
}
