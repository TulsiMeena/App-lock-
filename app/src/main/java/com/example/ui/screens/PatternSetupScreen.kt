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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.model.AuthMethod
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberButton
import com.example.ui.components.Pin3DStyle
import com.example.ui.components.Realistic3DLockHeroStage
import com.example.ui.components.Realistic3DPatternGrid
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.rememberAppSoundPlayer

/**
 * Pattern Lock Setup Screen redesigned to match Reference Image 2 & 3 ("Pattern Lock" —
 * "Draw Your Pattern", glowing cyan 3x3 pattern dots & lines, and bottom "Clear" | "Confirm" buttons)
 * while preserving full 2-step pattern setup and verification logic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternSetupScreen(
  onSetupSuccess: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val authRepository = remember { AuthRepository.getInstance(context) }
  val appLockRepository = remember { AppLockRepository.getInstance(context) }
  val active3DStyle by appLockRepository.globalPin3DStyle.collectAsStateWithLifecycle()
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()

  var currentStep by remember { mutableIntStateOf(0) }
  val enteredPattern = remember { mutableStateListOf<Int>() }
  val confirmedPattern = remember { mutableStateListOf<Int>() }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  val cycleGlobal3DStyle = {
    val all = Pin3DStyle.entries
    val nextIdx = (all.indexOf(active3DStyle) + 1) % all.size
    appLockRepository.setGlobalPin3DStyle(all[nextIdx])
  }

  DisposableEffect(Unit) {
    onDispose {
      enteredPattern.clear()
      confirmedPattern.clear()
    }
  }

  val activePattern = if (currentStep == 0) enteredPattern else confirmedPattern

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.pattern_setup_title),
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
              modifier = Modifier.testTag("btn_back_pattern_setup")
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 20.dp)
          .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = if (currentStep == 0) {
              "Draw Your Pattern"
            } else {
              stringResource(R.string.pattern_setup_step2)
            },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "${activePattern.size} nodes connected (min 4)",
            style = MaterialTheme.typography.labelSmall,
            color = if (activePattern.size >= 4) Color(0xFF00E5FF) else Color(0xFF93C5FD)
          )

          Spacer(modifier = Modifier.height(6.dp))

          val patternProxy = "1".repeat(activePattern.size.coerceAtMost(9))
          Realistic3DLockHeroStage(
            style = active3DStyle,
            enteredPin = patternProxy,
            expectedPinLength = 4,
            lastPressedDigit = activePattern.lastOrNull()?.toString(),
            isError = errorMessage != null,
            isSuccess = activePattern.size >= 4,
            stageHeight = 128.dp,
            onCycleStyle = cycleGlobal3DStyle,
            modifier = Modifier.testTag("pattern_setup_3d_stage")
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = errorMessage!!,
              style = MaterialTheme.typography.bodySmall,
              color = StatusAlert,
              modifier = Modifier.testTag("pattern_setup_error_text")
            )
          }
        }

        // Interactive 3x3 Glowing Pattern Grid matching Reference Image 2 & 3
        Realistic3DPatternGrid(
          style = active3DStyle,
          selectedNodes = activePattern.toList(),
          onPatternChanged = { nodes ->
            errorMessage = null
            if (currentStep == 0) {
              enteredPattern.clear()
              enteredPattern.addAll(nodes)
            } else {
              confirmedPattern.clear()
              confirmedPattern.addAll(nodes)
            }
          },
          onPatternComplete = { completedNodes ->
            if (currentStep == 0) {
              if (completedNodes.isNotEmpty() && completedNodes.size < 4) {
                errorMessage = "Pattern must connect at least 4 nodes"
              }
            } else if (currentStep == 1 && completedNodes.size >= 4) {
              if (completedNodes == enteredPattern.toList()) {
                val patternCanonical = completedNodes.joinToString("-")
                authRepository.setupCredential(AuthMethod.PATTERN, patternCanonical.toCharArray())
                onSetupSuccess()
              } else {
                errorMessage = "Patterns do not match. Please try again."
                confirmedPattern.clear()
              }
            }
          },
          isError = errorMessage != null,
          gridSize = 256.dp,
          modifier = Modifier.padding(vertical = 4.dp)
        )

        // Bottom Control Buttons matching Reference Image 2 & 3 ("Clear" | "Confirm")
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          if (currentStep == 0) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              // Clear Pill Button
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(50))
                  .background(Color(0xFF131D46).copy(alpha = 0.9f))
                  .border(
                    1.4.dp,
                    Color(0xFF38BDF8).copy(alpha = 0.65f),
                    RoundedCornerShape(50)
                  )
                  .clickable {
                    enteredPattern.clear()
                    errorMessage = null
                  }
                  .testTag("btn_pattern_clear"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Clear",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White
                )
              }

              // Confirm / Continue Gradient Pill Button
              val canContinue = enteredPattern.size >= 4
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                    if (canContinue) {
                      Brush.horizontalGradient(
                        listOf(Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899))
                      )
                    } else {
                      Brush.horizontalGradient(
                        listOf(Color(0xFF1E293B), Color(0xFF1E293B))
                      )
                    }
                  )
                  .border(
                    1.4.dp,
                    if (canContinue) Color.White.copy(alpha = 0.7f) else Color(0xFF334155),
                    RoundedCornerShape(50)
                  )
                  .clickable(enabled = canContinue) {
                    if (enteredPattern.size < 4) {
                      errorMessage = "Pattern must connect at least 4 nodes"
                    } else {
                      currentStep = 1
                      errorMessage = null
                    }
                  }
                  .testTag("btn_pattern_continue_step1"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Confirm",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (canContinue) Color.White else Color(0xFF64748B)
                )
              }
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              // Clear Confirmation Button
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(50))
                  .background(Color(0xFF131D46).copy(alpha = 0.9f))
                  .border(
                    1.4.dp,
                    Color(0xFF38BDF8).copy(alpha = 0.65f),
                    RoundedCornerShape(50)
                  )
                  .clickable {
                    confirmedPattern.clear()
                    errorMessage = null
                  }
                  .testTag("btn_pattern_confirm_clear"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Clear",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White
                )
              }

              // Save Pattern Gradient Pill Button
              val canSave = confirmedPattern.size >= 4
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                    if (canSave) {
                      Brush.horizontalGradient(
                        listOf(Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899))
                      )
                    } else {
                      Brush.horizontalGradient(
                        listOf(Color(0xFF1E293B), Color(0xFF1E293B))
                      )
                    }
                  )
                  .border(
                    1.4.dp,
                    if (canSave) Color.White.copy(alpha = 0.7f) else Color(0xFF334155),
                    RoundedCornerShape(50)
                  )
                  .clickable(enabled = canSave) {
                    if (confirmedPattern.size < 4) {
                      errorMessage = "Pattern must connect at least 4 nodes"
                    } else if (confirmedPattern.toList() == enteredPattern.toList()) {
                      val patternCanonical = confirmedPattern.joinToString("-")
                      authRepository.setupCredential(AuthMethod.PATTERN, patternCanonical.toCharArray())
                      onSetupSuccess()
                    } else {
                      errorMessage = "Patterns do not match. Please try again."
                      confirmedPattern.clear()
                    }
                  }
                  .testTag("btn_pattern_save_step2"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Confirm",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (canSave) Color.White else Color(0xFF64748B)
                )
              }
            }

            CyberButton(
              text = "Start Over",
              onClick = {
                currentStep = 0
                enteredPattern.clear()
                confirmedPattern.clear()
                errorMessage = null
              },
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_pattern_restart"
            )
          }
        }
      }
    }
  }
}
