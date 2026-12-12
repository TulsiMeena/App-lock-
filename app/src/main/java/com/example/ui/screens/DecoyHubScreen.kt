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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecoyHubScreen(
  onExitDecoy: () -> Unit
) {
  // Back button safely prompts to exit decoy mode
  BackHandler { onExitDecoy() }
  val tokens = LocalCyberThemeTokens.current

  var cacheCleaned by remember { mutableStateOf(false) }
  var pingStatus by remember { mutableStateOf<String?>("28 ms // Optimal") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "SAFE HUB // RESTRICTED",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
          )
        },
        actions = {
          CyberBadge(
            text = "SAFE SPACE",
            color = tokens.secondary,
            showDot = false
          )
          Spacer(modifier = Modifier.width(12.dp))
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

      // 1. INNOCENT STATUS BANNER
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
                    .background(tokens.primary.copy(alpha = 0.2f))
                    .border(1.dp, tokens.secondary.copy(alpha = 0.5f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = tokens.secondary,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                  Text(
                    text = "System Monitor Hub",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "Environment Status: Clean & Normal",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = "NORMAL",
                color = StatusArmed,
                showDot = true
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = "Standard utility workspace. System metrics and basic utilities operate under normal operating parameters.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
          }
        }
      }

      // 2. INNOCENT APP LOCK STATUS (0 LOCKED APPS)
      item {
        Text(
          text = "APP PROTECTION STATUS",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(StatusUnarmed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.LockOpen,
                  contentDescription = null,
                  tint = StatusUnarmed,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column {
                Text(
                  text = "Protected Packages",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                Text(
                  text = "No applications selected for locking",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
            }

            CyberBadge(
              text = "0 APPS",
              color = StatusUnarmed,
              showDot = false
            )
          }
        }
      }

      // 3. INNOCENT UTILITIES
      item {
        Text(
          text = "SAFE UTILITIES",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.secondary
        )
      }

      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            // Memory & Cache cleaner
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.CleaningServices,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Temporary Cache Cleaner",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (cacheCleaned) "Cache cleared: 0 B remaining" else "34.2 MB cached files detected",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberButton(
                text = if (cacheCleaned) "Optimized" else "Clean",
                onClick = { cacheCleaned = true },
                enabled = !cacheCleaned,
                testTag = "btn_clean_cache_decoy"
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Storage Diagnostic
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Memory,
                  contentDescription = null,
                  tint = tokens.secondary,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Internal Storage Diagnostics",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "58.4 GB used / 128 GB total",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = "HEALTHY",
                color = tokens.secondary,
                showDot = false
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Network Diagnostic
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.NetworkCheck,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Network Latency Ping",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = pingStatus ?: "Testing...",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberButton(
                text = "Ping",
                onClick = { pingStatus = "${(18..35).random()} ms // Optimal" },
                outlined = true,
                testTag = "btn_ping_decoy"
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Safe Notes container
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.NoteAlt,
                  contentDescription = null,
                  tint = tokens.textMuted,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Innocent Scratchpad",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "0 private notes in local storage",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              CyberBadge(
                text = "EMPTY",
                color = tokens.textMuted,
                showDot = false
              )
            }
          }
        }
      }

      // 4. EXIT DECOY MODE ACTION
      item {
        CyberCard(
          modifier = Modifier.fillMaxWidth(),
          borderBrush = androidx.compose.ui.graphics.SolidColor(tokens.secondary.copy(alpha = 0.6f))
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "Owner Access Point",
              style = MaterialTheme.typography.titleSmall,
              color = tokens.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "To exit the diversion environment and access the real application, authenticate using your master security credential.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            CyberButton(
              text = "Exit Decoy Mode",
              icon = Icons.AutoMirrored.Filled.ExitToApp,
              onClick = onExitDecoy,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_exit_decoy"
            )
          }
        }
      }

      // 5. PRIVACY DISCLAIMER
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(tokens.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(8.dp))
            .padding(12.dp)
        ) {
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = tokens.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Privacy Feature Notice: Decoy Mode presents a believable, isolated interface to deter unauthorized access. It is a privacy barrier, not a substitute for real Android device encryption or hardware security.",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.textMuted
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}
