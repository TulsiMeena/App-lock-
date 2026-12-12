package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BackupRestoreRepository
import com.example.data.SettingsProtectionManager
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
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
fun BackupRestoreScreen(
  onNavigateBack: () -> Unit,
  onRequestAuthentication: (() -> Unit)? = null
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val repository = remember { BackupRestoreRepository.getInstance(context) }
  val settingsProtection = remember { SettingsProtectionManager.getInstance() }

  val lastBackupStatus by repository.lastBackupStatus.collectAsStateWithLifecycle()
  val lastRestoreStatus by repository.lastRestoreStatus.collectAsStateWithLifecycle()
  val lastBackupFileInfo by repository.lastBackupFileInfo.collectAsStateWithLifecycle()
  val pendingPreview by repository.pendingRestorePreview.collectAsStateWithLifecycle()
  val uiBannerMessage by repository.uiBannerMessage.collectAsStateWithLifecycle()
  val isSessionUnlocked by settingsProtection.isSessionUnlocked.collectAsStateWithLifecycle()

  val createDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    repository.exportBackupToUri(uri)
  }

  val openDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    repository.inspectAndStageBackupUri(uri)
  }

  val isDecoyActive = repository.isDecoyModeActive()
  val requiresAuthForRestore = repository.isAuthenticationRequiredForRestore() && !isSessionUnlocked

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Settings Backup & Restore",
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
            modifier = Modifier.testTag("btn_back_backup_restore")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_back),
              tint = tokens.secondary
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

      // 1. MANDATORY SECURITY NOTICE CARD
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_security_notice")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tokens.secondary.copy(alpha = 0.16f))
                .border(1.dp, tokens.secondary.copy(alpha = 0.7f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = tokens.secondary,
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
                  text = "NON-SECRET ARCHIVE GUARANTEE",
                  style = MaterialTheme.typography.labelMedium,
                  color = tokens.secondary
                )
                CyberBadge(
                  text = "SCHEMA V${BackupRestoreRepository.CURRENT_SCHEMA_VERSION}",
                  color = tokens.secondary,
                  showDot = false
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = BackupRestoreRepository.MANDATORY_SECURITY_NOTICE,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textPrimary,
                modifier = Modifier.testTag("txt_mandatory_security_notice")
              )
            }
          }
        }
      }

      // 2. DECOY MODE WARNING BANNER (if active)
      if (isDecoyActive) {
        item {
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_decoy_restore_blocked")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(StatusAlert.copy(alpha = 0.12f))
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = StatusAlert,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Decoy Mode Session Active",
                  style = MaterialTheme.typography.titleSmall,
                  color = StatusAlert
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Settings restore is blocked while in Decoy Mode to protect real security preferences.",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
            }
          }
        }
      }

      // 3. FEEDBACK STATUS BANNER (Success / Error / Cancellation)
      uiBannerMessage?.let { (message, isError) ->
        item {
          val bannerColor = if (isError) StatusAlert else StatusArmed
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_backup_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(bannerColor.copy(alpha = 0.12f))
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = bannerColor,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textPrimary,
                modifier = Modifier
                  .weight(1f)
                  .testTag("txt_backup_banner_message")
              )
              IconButton(
                onClick = {
                  soundEngine.playClick(view)
                  repository.clearBannerMessage()
                },
                modifier = Modifier
                  .size(32.dp)
                  .testTag("btn_dismiss_backup_banner")
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Dismiss message",
                  tint = tokens.textMuted,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }

      // 4. PRE-RESTORE CONFIRMATION CARD (when a valid backup file is staged)
      pendingPreview?.let { preview ->
        item {
          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_restore_confirmation")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(tokens.primary.copy(alpha = 0.12f))
                .padding(18.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Restore,
                    contentDescription = null,
                    tint = tokens.secondary,
                    modifier = Modifier.size(22.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = "Confirm Backup Restore",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                }
                CyberBadge(
                  text = "READY TO RESTORE",
                  color = StatusArmed,
                  showDot = true
                )
              }

              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "File: ${preview.fileName} • Schema v${preview.schemaVersion} • App v${preview.appVersionName}",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary
              )

              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "SETTINGS TO BE RESTORED (${preview.restorableSettings.size}):",
                style = MaterialTheme.typography.labelSmall,
                color = StatusArmed
              )
              Spacer(modifier = Modifier.height(6.dp))
              preview.restorableSettings.forEach { itemText ->
                Text(
                  text = "• $itemText",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textPrimary,
                  modifier = Modifier.padding(vertical = 1.dp)
                )
              }

              if (preview.skippedSettings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = "SKIPPED / UNSUPPORTED FIELDS (${preview.skippedSettings.size}):",
                  style = MaterialTheme.typography.labelSmall,
                  color = StatusUnarmed
                )
                Spacer(modifier = Modifier.height(4.dp))
                preview.skippedSettings.forEach { skippedText ->
                  Text(
                    text = "• $skippedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                    modifier = Modifier.padding(vertical = 1.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (requiresAuthForRestore && onRequestAuthentication != null) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(StatusUnarmed.copy(alpha = 0.14f))
                    .border(1.dp, StatusUnarmed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.Lock,
                      contentDescription = null,
                      tint = StatusUnarmed,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Settings Protection is active. Authenticate with your master credential before applying this backup.",
                      style = MaterialTheme.typography.labelSmall,
                      color = tokens.textPrimary
                    )
                  }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  CyberButton(
                    text = "Cancel",
                    onClick = { repository.cancelPendingRestore() },
                    modifier = Modifier.weight(1f),
                    outlined = true,
                    testTag = "btn_cancel_restore"
                  )
                  CyberButton(
                    text = "Authenticate",
                    icon = Icons.Default.LockOpen,
                    onClick = onRequestAuthentication,
                    modifier = Modifier.weight(1.4f),
                    testTag = "btn_authenticate_for_restore"
                  )
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  CyberButton(
                    text = "Cancel",
                    onClick = { repository.cancelPendingRestore() },
                    modifier = Modifier.weight(1f),
                    outlined = true,
                    testTag = "btn_cancel_restore"
                  )
                  CyberButton(
                    text = "Apply Restore",
                    icon = Icons.Default.CheckCircle,
                    onClick = { repository.applyValidatedRestore(preview) },
                    modifier = Modifier.weight(1.4f),
                    enabled = !isDecoyActive,
                    testTag = "btn_confirm_restore"
                  )
                }
              }
            }
          }
        }
      }

      // 5. PRIMARY BACKUP & RESTORE ACTIONS SECTION
      item {
        Text(
          text = "LOCAL ARCHIVE OPERATIONS",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(tokens.primary.copy(alpha = 0.22f))
                  .border(1.dp, tokens.secondary.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.FileUpload,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Create Settings Backup",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Export a versioned JSON backup file using Android Storage Access Framework",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = "Create Backup",
              icon = Icons.Default.FileUpload,
              onClick = {
                val suggestedName =
                  "cyber_reactor_backup_v${BackupRestoreRepository.CURRENT_SCHEMA_VERSION}.json"
                createDocumentLauncher.launch(suggestedName)
              },
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_create_backup"
            )

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = tokens.surfaceBorder)
            Spacer(modifier = Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(tokens.secondary.copy(alpha = 0.16f))
                  .border(1.dp, tokens.secondary.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.FileDownload,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(22.dp)
                )
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Restore Settings Backup",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "Select and validate a backup JSON file before confirming restoration",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = "Restore Backup",
              icon = Icons.Default.FileDownload,
              onClick = {
                openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
              },
              modifier = Modifier.fillMaxWidth(),
              outlined = true,
              enabled = !isDecoyActive,
              testTag = "btn_restore_backup"
            )
          }
        }
      }

      // 6. LAST BACKUP STATUS & BACKUP FILE INFORMATION
      item {
        Text(
          text = "BACKUP & RESTORE TELEMETRY",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      // Last Backup Status Card
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_last_backup_status")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Last Backup Status",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
              }
              val statusBadgeText = when {
                lastBackupStatus == null -> "NONE"
                lastBackupStatus?.isSuccess == true -> "SUCCESS"
                else -> "FAILED"
              }
              val statusBadgeColor = when {
                lastBackupStatus == null -> tokens.textMuted
                lastBackupStatus?.isSuccess == true -> StatusArmed
                else -> StatusAlert
              }
              CyberBadge(
                text = statusBadgeText,
                color = statusBadgeColor,
                showDot = lastBackupStatus != null
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            val backupStatus = lastBackupStatus
            if (backupStatus == null) {
              Text(
                text = "No local backup has been created yet on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
              )
            } else {
              Text(
                text = backupStatus.summary,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Timestamp: ${formatTimestamp(backupStatus.timestampEpochMs)} • File: ${backupStatus.fileName}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = tokens.textMuted
              )
            }
          }
        }
      }

      // Backup File Information Card
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_backup_file_info")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Description,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Backup File Information",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
              }
              CyberBadge(
                text = "JSON V${BackupRestoreRepository.CURRENT_SCHEMA_VERSION}",
                color = tokens.secondary,
                showDot = false
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            val fileInfo = lastBackupFileInfo
            if (fileInfo == null) {
              Text(
                text = "Format: ${BackupRestoreRepository.BACKUP_FORMAT_IDENTIFIER} (Schema v${BackupRestoreRepository.CURRENT_SCHEMA_VERSION}, Max 256 KB). Inspect or export a backup file to view detailed file metadata.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
              )
            } else {
              InfoMetricRow("File Name", fileInfo.fileName)
              InfoMetricRow("File Size", "${fileInfo.fileSizeBytes} bytes")
              InfoMetricRow("Schema Version", "v${fileInfo.schemaVersion} (App v${fileInfo.appVersionName})")
              InfoMetricRow("Validated Preferences", "${fileInfo.settingsCount} keys (${fileInfo.protectedAppsCount} protected apps)")
              InfoMetricRow("Archive Timestamp", formatTimestamp(fileInfo.exportedAtEpochMs))
            }
          }
        }
      }

      // Last Restore Status Card
      item {
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("card_last_restore_status")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Restore,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Last Restore Status",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
              }
              val restoreBadgeText = when {
                lastRestoreStatus == null -> "NONE"
                lastRestoreStatus?.isSuccess == true -> "RESTORED"
                else -> "REJECTED"
              }
              val restoreBadgeColor = when {
                lastRestoreStatus == null -> tokens.textMuted
                lastRestoreStatus?.isSuccess == true -> StatusArmed
                else -> StatusAlert
              }
              CyberBadge(
                text = restoreBadgeText,
                color = restoreBadgeColor,
                showDot = lastRestoreStatus != null
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            val restoreStatus = lastRestoreStatus
            if (restoreStatus == null) {
              Text(
                text = "No backup restore operation has been performed yet.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
              )
            } else {
              Text(
                text = restoreStatus.summary,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Timestamp: ${formatTimestamp(restoreStatus.timestampEpochMs)} • Source: ${restoreStatus.fileName}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = tokens.textMuted
              )

              if (restoreStatus.restoredSettings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Restored (${restoreStatus.restoredSettings.size}): ${restoreStatus.restoredSettings.joinToString(", ")}",
                  style = MaterialTheme.typography.labelSmall,
                  color = StatusArmed
                )
              }

              if (restoreStatus.skippedSettings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Skipped (${restoreStatus.skippedSettings.size}): ${restoreStatus.skippedSettings.joinToString(", ")}",
                  style = MaterialTheme.typography.labelSmall,
                  color = StatusUnarmed
                )
              }
            }
          }
        }
      }

      // 7. INCLUDED VS EXCLUDED DATA SPECIFICATION
      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = tokens.primary,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = "Supported Non-Sensitive Settings Scope",
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "• Included: Protected app package names, Entry & Unlock animation presets (1–30), Day/Night Ambience mode, Animation Quality preset, Visual Effect layers, Animation speed & Reduced Motion, Sound & Haptic preferences, Battery Saver preference, Smart Auto-Lock timers, Intruder threshold, and UI theme preferences.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "• Never Included: Master PINs, Passwords, Patterns, PBKDF2 salts/hashes, Decoy PINs, Biometric templates, or encryption keys.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@Composable
private fun InfoMetricRow(label: String, value: String) {
  val tokens = LocalCyberThemeTokens.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = tokens.textSecondary
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      fontFamily = FontFamily.Monospace,
      color = tokens.textPrimary
    )
  }
}

private fun formatTimestamp(epochMs: Long): String {
  if (epochMs <= 0L) return "Unknown"
  return try {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    sdf.format(Date(epochMs))
  } catch (_: Exception) {
    epochMs.toString()
  }
}
