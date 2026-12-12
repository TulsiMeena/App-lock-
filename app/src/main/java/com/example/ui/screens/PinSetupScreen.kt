package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.Pin3DStyle
import com.example.ui.components.Realistic3DLockHeroStage
import com.example.ui.components.Realistic3DPinKeypad
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinSetupScreen(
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
  var enteredPin by remember { mutableStateOf("") }
  var confirmedPin by remember { mutableStateOf("") }
  var lastPressedDigit by remember { mutableStateOf<String?>(null) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var isSuccess by remember { mutableStateOf(false) }

  val cycleGlobal3DStyle = {
    val all = Pin3DStyle.imageStudio10Styles
    val currentIdx = all.indexOf(active3DStyle).let { if (it < 0) 0 else it }
    appLockRepository.setGlobalPin3DStyle(all[(currentIdx + 1) % all.size])
  }

  DisposableEffect(Unit) {
    onDispose {
      enteredPin = ""
      confirmedPin = ""
    }
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.pin_setup_title),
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
              modifier = Modifier.testTag("btn_back_pin_setup")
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
          Spacer(modifier = Modifier.height(4.dp))

          CyberBadge(
            text = if (currentStep == 0) "STEP 1: CREATE PIN" else "STEP 2: CONFIRM PIN",
            color = if (currentStep == 0) tokens.primary else tokens.secondary,
            showDot = true
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = if (currentStep == 0) {
              stringResource(R.string.pin_setup_step1)
            } else {
              stringResource(R.string.pin_setup_step2)
            },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )

          Spacer(modifier = Modifier.height(6.dp))

          val activePinString = if (currentStep == 0) enteredPin else confirmedPin
          val targetDots = if (currentStep == 0) (enteredPin.length.coerceAtLeast(4)) else enteredPin.length.coerceAtLeast(4)
          Realistic3DLockHeroStage(
            style = active3DStyle,
            enteredPin = activePinString,
            expectedPinLength = targetDots,
            lastPressedDigit = lastPressedDigit,
            isError = errorMessage != null,
            isSuccess = false,
            stageHeight = 165.dp,
            onCycleStyle = cycleGlobal3DStyle,
            modifier = Modifier.testTag("pin_indicator_setup")
          )

          if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = errorMessage!!,
              style = MaterialTheme.typography.bodySmall,
              color = StatusAlert,
              modifier = Modifier.testTag("pin_setup_error_text")
            )
          }
        }

        Realistic3DPinKeypad(
          style = active3DStyle,
          onDigitPress = { digit ->
            lastPressedDigit = digit
            errorMessage = null
            if (currentStep == 0) {
              if (enteredPin.length < 8) {
                enteredPin += digit
              }
            } else {
              if (confirmedPin.length < enteredPin.length) {
                val nextConfirmed = confirmedPin + digit
                confirmedPin = nextConfirmed
                if (nextConfirmed.length == enteredPin.length) {
                  if (nextConfirmed == enteredPin) {
                    isSuccess = true
                    val chars = enteredPin.toCharArray()
                    authRepository.setupCredential(AuthMethod.PIN, chars)
                    onSetupSuccess()
                  } else {
                    errorMessage = "PINs do not match. Please try again."
                    confirmedPin = ""
                  }
                }
              }
            }
          },
          onBackspace = {
            errorMessage = null
            if (currentStep == 0) {
              if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
            } else {
              if (confirmedPin.isNotEmpty()) confirmedPin = confirmedPin.dropLast(1)
            }
          },
          onClear = {
            errorMessage = null
            if (currentStep == 0) {
              enteredPin = ""
            } else {
              confirmedPin = ""
            }
          },
          onConfirm = {
            if (currentStep == 0) {
              if (enteredPin.length < 4) {
                errorMessage = "PIN must be at least 4 digits"
              } else {
                currentStep = 1
                errorMessage = null
              }
            } else if (confirmedPin == enteredPin && enteredPin.length >= 4) {
              isSuccess = true
              authRepository.setupCredential(AuthMethod.PIN, enteredPin.toCharArray())
              onSetupSuccess()
            } else if (confirmedPin.isNotEmpty()) {
              errorMessage = "PINs do not match. Please try again."
              confirmedPin = ""
            }
          },
          modifier = Modifier.padding(bottom = 8.dp)
        )

        if (currentStep == 0) {
          CyberButton(
            text = "Continue",
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            onClick = {
              if (enteredPin.length < 4) {
                errorMessage = "PIN must be at least 4 digits"
              } else {
                currentStep = 1
                errorMessage = null
              }
            },
            enabled = enteredPin.length >= 4,
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 10.dp),
            testTag = "btn_pin_continue_step1"
          )
        } else {
          CyberButton(
            text = "Start Over",
            onClick = {
              currentStep = 0
              enteredPin = ""
              confirmedPin = ""
              errorMessage = null
            },
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 10.dp),
            testTag = "btn_pin_restart"
          )
        }
      }
    }
  }
}
