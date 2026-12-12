package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DecoyRepository
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecoySettingsScreen(
  onNavigateToDecoyHub: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val decoyRepo = remember { DecoyRepository.getInstance(context) }
  val isDecoyEnabled by decoyRepo.isDecoyEnabled.collectAsStateWithLifecycle()
  val hasDecoyPin = decoyRepo.hasDecoyPin()
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()

  var showSetupDialog by remember { mutableStateOf(false) }
  var showRemoveDialog by remember { mutableStateOf(false) }
  var statusMessage by remember { mutableStateOf<String?>(null) }

  // Decoy PIN Setup dialog state
  var newPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var pinError by remember { mutableStateOf<String?>(null) }
  var pinVisible by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Decoy Mode (Fake Lock)",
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
            modifier = Modifier.testTag("btn_back_decoy_settings")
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
        .padding(horizontal = 16.dp)
        .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item { Spacer(modifier = Modifier.height(4.dp)) }

      // 1. OVERVIEW & STATUS CARD
      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                      if (isDecoyEnabled) StatusArmed.copy(alpha = 0.2f)
                      else StatusUnarmed.copy(alpha = 0.2f)
                    )
                    .border(
                      1.dp,
                      if (isDecoyEnabled) StatusArmed else tokens.surfaceBorder,
                      CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (isDecoyEnabled) Icons.Default.Shield else Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = if (isDecoyEnabled) StatusArmed else StatusUnarmed,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "Decoy System Status",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (isDecoyEnabled) "Diversion Defense Armed" else "Decoy Mode Disarmed",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = if (isDecoyEnabled) "ARMED" else "OFF",
                color = if (isDecoyEnabled) StatusArmed else StatusUnarmed,
                showDot = true
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "When Decoy Mode is armed, entering your secondary Decoy PIN unlocks a restricted safe interface. Protected app locks, event audit logs, and master settings remain entirely concealed.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
          }
        }
      }

      // 2. CONTROLS SECTION
      item {
        Text(
          text = "CONFIGURATION",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Enable Decoy Mode",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                Text(
                  text = if (hasDecoyPin) "Activate decoy PIN unlock diversion" else "Requires configuring a Decoy PIN first",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }

              Switch(
                checked = isDecoyEnabled,
                onCheckedChange = { enable ->
                  soundEngine.playToggle(view, enable)
                  if (enable && !hasDecoyPin) {
                    showSetupDialog = true
                  } else {
                    decoyRepo.setDecoyEnabled(enable)
                  }
                },
                modifier = Modifier.testTag("switch_decoy_mode"),
                colors = SwitchDefaults.colors(
                  checkedThumbColor = tokens.secondary,
                  checkedTrackColor = tokens.primary.copy(alpha = 0.5f),
                  uncheckedThumbColor = tokens.textMuted,
                  uncheckedTrackColor = tokens.surfaceVariant
                )
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Configure / Change Decoy PIN button
            CyberButton(
              text = if (hasDecoyPin) "Change Decoy PIN" else "Set Up Decoy PIN",
              onClick = {
                newPin = ""
                confirmPin = ""
                pinError = null
                showSetupDialog = true
              },
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_configure_decoy_pin"
            )

            if (hasDecoyPin) {
              Spacer(modifier = Modifier.height(10.dp))
              CyberButton(
                text = "Preview Decoy Interface",
                onClick = onNavigateToDecoyHub,
                modifier = Modifier.fillMaxWidth(),
                outlined = true,
                testTag = "btn_test_decoy_ui"
              )

              Spacer(modifier = Modifier.height(10.dp))
              TextButton(
                onClick = { showRemoveDialog = true },
                modifier = Modifier
                  .align(Alignment.CenterHorizontally)
                  .testTag("btn_remove_decoy")
              ) {
                Text(
                  text = "Remove Decoy PIN",
                  color = StatusAlert,
                  style = MaterialTheme.typography.labelMedium
                )
              }
            }
          }
        }
      }

      // 3. PRIVACY & SECURITY DISCLAIMER
      item {
        Text(
          text = "PRIVACY & SECURITY SCOPE",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = tokens.primary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Plausible Deniability Privacy Scope",
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Decoy Mode provides an isolated diversion environment when compelled under duress or inspection. It does not replace Android OS device encryption, hide the application package from the OS, or prevent application removal.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  // DIALOG: Configure Decoy PIN
  if (showSetupDialog) {
    AlertDialog(
      onDismissRequest = { showSetupDialog = false },
      title = {
        Text(
          text = if (hasDecoyPin) "Change Decoy PIN" else "Set Decoy PIN",
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Enter a 4 to 8 digit secondary PIN. This PIN should differ from your master app credential.",
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary
          )

          OutlinedTextField(
            value = newPin,
            onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) newPin = it },
            label = { Text("Decoy PIN (4-8 digits)") },
            visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            trailingIcon = {
              IconButton(onClick = {
                soundEngine.playClick(view)
                pinVisible = !pinVisible
              }) {
                Icon(
                  imageVector = if (pinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = null,
                  tint = tokens.secondary
                )
              }
            },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = tokens.secondary,
              unfocusedBorderColor = tokens.surfaceBorder,
              focusedTextColor = tokens.textPrimary,
              unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("input_decoy_pin")
          )

          OutlinedTextField(
            value = confirmPin,
            onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) confirmPin = it },
            label = { Text("Confirm Decoy PIN") },
            visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = tokens.secondary,
              unfocusedBorderColor = tokens.surfaceBorder,
              focusedTextColor = tokens.textPrimary,
              unfocusedTextColor = tokens.textPrimary
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("input_confirm_decoy_pin")
          )

          pinError?.let { err ->
            Text(
              text = err,
              style = MaterialTheme.typography.bodySmall,
              color = StatusAlert
            )
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (newPin.length < 4) {
              pinError = "PIN must be at least 4 digits"
            } else if (newPin != confirmPin) {
              pinError = "PINs do not match"
            } else {
              val success = decoyRepo.setupDecoyPin(newPin.toCharArray())
              if (success) {
                showSetupDialog = false
              } else {
                pinError = "Failed to save decoy PIN securely"
              }
            }
          },
          modifier = Modifier.testTag("btn_save_decoy_pin")
        ) {
          Text("Save Decoy PIN", color = tokens.secondary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSetupDialog = false }) {
          Text("Cancel", color = tokens.textSecondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(16.dp)
    )
  }

  // DIALOG: Remove Decoy PIN confirmation
  if (showRemoveDialog) {
    AlertDialog(
      onDismissRequest = { showRemoveDialog = false },
      title = {
        Text(
          text = "Remove Decoy Profile?",
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Text(
          text = "This will remove the decoy PIN. Entering the decoy PIN will no longer divert into the decoy interface.",
          style = MaterialTheme.typography.bodyMedium,
          color = tokens.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            decoyRepo.removeDecoyPin()
            showRemoveDialog = false
          },
          modifier = Modifier.testTag("btn_confirm_remove_decoy")
        ) {
          Text("Remove", color = StatusAlert)
        }
      },
      dismissButton = {
        TextButton(onClick = { showRemoveDialog = false }) {
          Text("Cancel", color = tokens.textSecondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(16.dp)
    )
  }
}
