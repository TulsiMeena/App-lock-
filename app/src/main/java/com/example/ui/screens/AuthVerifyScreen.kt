package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AuthRepository
import com.example.data.BiometricAuthState
import com.example.data.BiometricRepository
import com.example.data.VerifyResult
import com.example.data.model.AuthMethod
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberButton
import com.example.ui.components.drawPinStudioBackgroundArchitecture
import com.example.ui.components.getPinStudioSurfaceBrush
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlinx.coroutines.delay

enum class VerifyPurpose {
  TEST_UNLOCK,
  CHANGE_METHOD,
  REMOVE_CREDENTIAL,
  SETTINGS_PROTECTION,
  DECOY_SETTINGS,
  AUTOLOCK_SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthVerifyScreen(
  purpose: VerifyPurpose = VerifyPurpose.TEST_UNLOCK,
  onVerificationSuccess: (VerifyPurpose) -> Unit,
  onDecoySuccess: (() -> Unit)? = null,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val appLockRepository = remember { com.example.data.AppLockRepository.getInstance(context) }
  val authRepository = remember { AuthRepository.getInstance(context) }
  val biometricRepository = remember { BiometricRepository.getInstance(context) }
  val themeRepository = remember { com.example.data.ThemeRepository.getInstance(context) }
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val focusManager = LocalFocusManager.current

  val currentMethod by authRepository.authMethod.collectAsStateWithLifecycle()
  val expectedPinLength by authRepository.configuredPinLength.collectAsStateWithLifecycle()
  val activePin3DStyle by appLockRepository.globalPin3DStyle.collectAsStateWithLifecycle()
  var lastPressedDigit by remember { mutableStateOf<String?>(null) }
  val decoyRepository = remember { com.example.data.DecoyRepository.getInstance(context) }
  val advancedLockRepo = remember { com.example.ui.components.AdvancedLockTypeRepository.getInstance(context) }
  val activeAdvancedLockType by advancedLockRepo.activeAdvancedLockType.collectAsStateWithLifecycle()
  var useMasterBackupCredential by remember { mutableStateOf(false) }

  val isBiometricEnabled by biometricRepository.isBiometricEnabled.collectAsStateWithLifecycle()
  val biometricState by biometricRepository.authState.collectAsStateWithLifecycle()
  val reducedMotion by themeRepository.reducedMotion.collectAsStateWithLifecycle()
  val appSoundEnabled by themeRepository.soundEffectsEnabled.collectAsStateWithLifecycle()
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
    goldenKeySpeed,
    appSoundEnabled,
    reducedMotion
  ) {
    com.example.ui.components.GoldenKeyUnlockConfig(
      enabled = goldenKeyEnabled && !reducedMotion,
      style = goldenKeyStyle,
      particlesEnabled = goldenKeyParticles,
      soundEnabled = goldenKeySound && appSoundEnabled,
      speed = goldenKeySpeed
    )
  }

  val allowBiometricForPurpose = purpose == VerifyPurpose.TEST_UNLOCK ||
    purpose == VerifyPurpose.SETTINGS_PROTECTION ||
    purpose == VerifyPurpose.AUTOLOCK_SETTINGS

  val canShowBiometricButton = allowBiometricForPurpose &&
    isBiometricEnabled &&
    biometricRepository.canUseBiometricUnlock()

  var enteredPin by remember { mutableStateOf("") }
  var enteredPassword by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  val enteredPattern = remember { mutableStateListOf<Int>() }

  var statusMessage by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }
  var isSuccess by remember { mutableStateOf(false) }
  var lockoutRemaining by remember { mutableIntStateOf(authRepository.getLockoutRemainingSeconds()) }

  LaunchedEffect(lockoutRemaining) {
    if (lockoutRemaining > 0) {
      delay(1000L)
      lockoutRemaining = authRepository.getLockoutRemainingSeconds()
    }
  }

  LaunchedEffect(biometricState) {
    when (val st = biometricState) {
      is BiometricAuthState.Failed -> {
        isError = true
        statusMessage = st.message
      }
      is BiometricAuthState.Cancelled -> {
        isError = false
        statusMessage = st.message
      }
      is BiometricAuthState.TemporarilyLockedOut -> {
        isError = true
        statusMessage = st.message
      }
      is BiometricAuthState.PermanentlyLockedOut -> {
        isError = true
        statusMessage = st.message
      }
      is BiometricAuthState.Unavailable -> {
        isError = true
        statusMessage = st.message
      }
      else -> {}
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      enteredPin = ""
      enteredPassword = ""
      enteredPattern.clear()
      biometricRepository.resetTransientState()
    }
  }

  fun triggerBiometricUnlock() {
    if (isSuccess || lockoutRemaining > 0) return
    val activity = context.findFragmentActivity()
    if (activity != null) {
      biometricRepository.launchSystemBiometricPrompt(
        activity = activity,
        title = "Lockora",
        subtitle = "Biometric Identity Verification",
        description = "Authenticate with Fingerprint or Face to unlock",
        negativeButtonText = "Use ${currentMethod.displayName}",
        onSuccess = {
          if (!isSuccess) {
            soundEngine.playSuccess(view)
            isSuccess = true
            isError = false
            statusMessage = "Biometric verified. Unlocking..."
            onVerificationSuccess(purpose)
          }
        }
      )
    } else {
      statusMessage = "Biometric dialog requires an active FragmentActivity."
      isError = true
    }
  }

  var pendingPinVerifyTransition by remember { mutableStateOf(false) }
  LaunchedEffect(pendingPinVerifyTransition) {
    if (pendingPinVerifyTransition) {
      try {
        if (!reducedMotion && (currentMethod == AuthMethod.PIN || activeAdvancedLockType != null)) {
          val waitDuration = if (goldenKeyConfig.enabled) {
            goldenKeyConfig.speed.durationMs
          } else {
            150L
          }
          delay(waitDuration)
        }
      } finally {
        onVerificationSuccess(purpose)
      }
    }
  }

  fun performVerify(credentialChars: CharArray) {
    if (isSuccess) return
    if (lockoutRemaining > 0) {
      statusMessage = "Lockout active: Wait $lockoutRemaining seconds"
      isError = true
      return
    }

    val allowDecoy = (purpose == VerifyPurpose.TEST_UNLOCK)

    if (activeAdvancedLockType == com.example.ui.components.AdvancedLockType.TIME_PIN &&
      advancedLockRepo.verifyAdvancedLockInput(
        com.example.ui.components.AdvancedLockType.TIME_PIN,
        String(credentialChars)
      )
    ) {
      isSuccess = true
      isError = false
      soundEngine.playSuccess(view)
      statusMessage = "Access Granted via Live Time PIN."
      pendingPinVerifyTransition = true
      return
    }

    when (val result = authRepository.verifyCredential(credentialChars, allowDecoy = allowDecoy)) {
      is VerifyResult.Success -> {
        isSuccess = true
        isError = false
        if (!goldenKeyConfig.enabled || currentMethod != AuthMethod.PIN) {
          soundEngine.playSuccess(view)
        }
        statusMessage = "Access Granted. Identity verified."
        if (currentMethod == AuthMethod.PIN) {
          pendingPinVerifyTransition = true
        } else {
          onVerificationSuccess(purpose)
        }
      }
      is VerifyResult.DecoySuccess -> {
        isSuccess = true
        isError = false
        soundEngine.playSuccess(view)
        statusMessage = "Access Granted."
        if (onDecoySuccess != null) {
          onDecoySuccess()
        } else {
          onVerificationSuccess(purpose)
        }
      }
      is VerifyResult.Incorrect -> {
        isError = true
        isSuccess = false
        soundEngine.playError(view)
        statusMessage = "Incorrect credential. ${result.attemptsLeft} attempts remaining."
        enteredPin = ""
        enteredPassword = ""
        enteredPattern.clear()
      }
      is VerifyResult.LockedOut -> {
        isError = true
        isSuccess = false
        soundEngine.playError(view)
        lockoutRemaining = result.remainingSeconds
        statusMessage = "Too many failed attempts. Temporary lockout for ${result.remainingSeconds}s."
        enteredPin = ""
        enteredPassword = ""
        enteredPattern.clear()
      }
      is VerifyResult.NotConfigured, is VerifyResult.CorruptedData -> {
        isError = true
        soundEngine.playError(view)
        statusMessage = "Authentication is not configured or corrupted."
      }
    }
  }

  val cycleGlobalPin3DStyle = {
    val all = com.example.ui.components.Pin3DStyle.imageStudio10Styles
    val currentIdx = all.indexOf(activePin3DStyle).let { if (it < 0) 0 else it }
    appLockRepository.setGlobalPin3DStyle(all[(currentIdx + 1) % all.size])
  }

  val activeInputProgressLength = when (currentMethod) {
    AuthMethod.PIN -> enteredPin.length
    AuthMethod.PATTERN -> enteredPattern.size
    AuthMethod.PASSWORD -> enteredPassword.length
    AuthMethod.NONE -> 0
  }

  CosmicGlassBackground(suppressAmbientAnimation = true) {
    Scaffold(
      containerColor = Color.Transparent
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .drawBehind {
            if (currentMethod != AuthMethod.NONE) {
              drawRect(brush = getPinStudioSurfaceBrush(activePin3DStyle))
              drawPinStudioBackgroundArchitecture(activePin3DStyle)
            }
          }
          .padding(innerPadding)
      ) {
        if (currentMethod != AuthMethod.NONE) {
          com.example.ui.components.LivePinBackgroundAnimationLayer(
            style = activePin3DStyle,
            enteredPinLength = activeInputProgressLength,
            lastPressedDigit = lastPressedDigit,
            reducedMotion = reducedMotion
          )
        }
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = "App Locked",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = Color.White
            )

            if (lockoutRemaining > 0) {
              Text(
                text = "Try again in $lockoutRemaining seconds",
                style = MaterialTheme.typography.bodyMedium,
                color = StatusAlert,
                modifier = Modifier.testTag("verify_lockout_text")
              )
              Spacer(modifier = Modifier.height(6.dp))
            } else if (statusMessage != null) {
              Text(
                text = statusMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) StatusAlert else StatusArmed,
                modifier = Modifier.testTag("verify_status_text")
              )
              Spacer(modifier = Modifier.height(6.dp))
            }

            if (canShowBiometricButton && lockoutRemaining == 0) {
              CyberButton(
                text = "Unlock with Biometrics",
                icon = Icons.Default.Fingerprint,
                onClick = { triggerBiometricUnlock() },
                outlined = true,
                modifier = Modifier.fillMaxWidth().testTag("btn_verify_with_biometric")
              )
              Spacer(modifier = Modifier.height(8.dp))
            }

            if (activeAdvancedLockType != null && useMasterBackupCredential) {
              androidx.compose.material3.TextButton(
                onClick = {
                  useMasterBackupCredential = false
                  isError = false
                  statusMessage = null
                },
                modifier = Modifier.testTag("btn_verify_switch_to_advanced_lock")
              ) {
                Text(
                  text = "Use ${activeAdvancedLockType!!.title.substringAfter(". ")}",
                  color = Color(activePin3DStyle.accentColorHex),
                  fontWeight = FontWeight.Bold
                )
              }
            }

            if (activeAdvancedLockType == null || useMasterBackupCredential) {
              when (currentMethod) {
                AuthMethod.PIN -> {
                  com.example.ui.components.Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = enteredPin,
                    expectedPinLength = expectedPinLength,
                    lastPressedDigit = lastPressedDigit,
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Enter PIN to Unlock",
                    stageHeight = 185.dp,
                    onCycleStyle = cycleGlobalPin3DStyle,
                    modifier = Modifier.testTag("pin_indicator_verify")
                  )
                }

                AuthMethod.PATTERN -> {
                  val patternProgressProxy = "1".repeat(enteredPattern.size.coerceAtMost(9))
                  com.example.ui.components.Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = patternProgressProxy,
                    expectedPinLength = 4,
                    lastPressedDigit = enteredPattern.lastOrNull()?.toString(),
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Draw Your Pattern",
                    stageHeight = 165.dp,
                    onCycleStyle = cycleGlobalPin3DStyle,
                    modifier = Modifier.testTag("pattern_3d_stage_verify")
                  )
                }

                AuthMethod.PASSWORD -> {
                  val pwdProgressProxy = "1".repeat(enteredPassword.length.coerceAtMost(8))
                  com.example.ui.components.Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = pwdProgressProxy,
                    expectedPinLength = 6,
                    lastPressedDigit = enteredPassword.lastOrNull()?.code?.rem(10)?.toString(),
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Enter Password",
                    stageHeight = 170.dp,
                    onCycleStyle = cycleGlobalPin3DStyle,
                    modifier = Modifier.testTag("password_3d_stage_verify")
                  )
                }

                AuthMethod.NONE -> {
                  Text(
                    text = "No lock credential configured",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatusAlert
                  )
                }
              }
            }
          }

          if (activeAdvancedLockType != null && !useMasterBackupCredential && lockoutRemaining == 0) {
            com.example.ui.components.AdvancedLockInteractiveStage(
              lockType = activeAdvancedLockType!!,
              isSetupMode = false,
              onAuthenticatedOrConfigured = { _, _ ->
                if (!isSuccess && lockoutRemaining == 0) {
                  authRepository.clearFailedAttemptsOnExternalSuccess()
                  if (!goldenKeyConfig.enabled) {
                    soundEngine.playSuccess(view)
                  }
                  isSuccess = true
                  isError = false
                  statusMessage = "Access Granted via ${activeAdvancedLockType!!.title}."
                  pendingPinVerifyTransition = true
                }
              },
              onFailedAttempt = { msg ->
                soundEngine.playError(view)
                when (val result = authRepository.recordExternalFailedAttempt(activeAdvancedLockType!!.title)) {
                  is VerifyResult.LockedOut -> {
                    isError = true
                    isSuccess = false
                    lockoutRemaining = result.remainingSeconds
                    statusMessage = "Too many failed attempts ($msg). Temporary lockout for ${result.remainingSeconds}s."
                  }
                  is VerifyResult.Incorrect -> {
                    isError = true
                    isSuccess = false
                    statusMessage = "$msg (${result.attemptsLeft} attempts remaining)"
                  }
                  else -> {
                    isError = true
                    statusMessage = msg
                  }
                }
              },
              onSwitchToMasterBackup = { useMasterBackupCredential = true },
              modifier = Modifier.padding(vertical = 4.dp)
            )
          } else if (activeAdvancedLockType != null && !useMasterBackupCredential && lockoutRemaining > 0) {
            CyberButton(
              text = "Use Master ${currentMethod.displayName} Instead",
              icon = Icons.Default.Security,
              onClick = { useMasterBackupCredential = true },
              outlined = true,
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
          } else {
            when (currentMethod) {
              AuthMethod.PIN -> {
                com.example.ui.components.Realistic3DPinKeypad(
                  style = activePin3DStyle,
                  onDigitPress = { digit ->
                    if (lockoutRemaining == 0 && enteredPin.length < 8) {
                      lastPressedDigit = digit
                      statusMessage = null
                      isError = false
                      enteredPin += digit
                      val allowDecoyHere = (purpose == VerifyPurpose.TEST_UNLOCK)
                      if (enteredPin.length == expectedPinLength) {
                        performVerify(enteredPin.toCharArray())
                      } else if (
                        allowDecoyHere &&
                        enteredPin.length >= 4 &&
                        decoyRepository.isDecoyEnabled.value &&
                        decoyRepository.hasDecoyPin() &&
                        decoyRepository.verifyDecoyPin(enteredPin.toCharArray())
                      ) {
                        performVerify(enteredPin.toCharArray())
                      }
                    }
                  },
                  onBackspace = {
                    if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                  },
                  onClear = { enteredPin = "" },
                  onConfirm = {
                    if (enteredPin.isNotEmpty() && lockoutRemaining == 0) {
                      performVerify(enteredPin.toCharArray())
                    }
                  },
                  enabled = lockoutRemaining == 0 && !isSuccess,
                  modifier = Modifier.padding(bottom = 12.dp)
                )
              }

              AuthMethod.PATTERN -> {
                com.example.ui.components.Realistic3DPatternGrid(
                  style = activePin3DStyle,
                  selectedNodes = enteredPattern.toList(),
                  onPatternChanged = { nodes ->
                    statusMessage = null
                    isError = false
                    enteredPattern.clear()
                    enteredPattern.addAll(nodes)
                  },
                  onPatternComplete = { completedNodes ->
                    if (completedNodes.size >= 4) {
                      val canonical = completedNodes.joinToString("-")
                      performVerify(canonical.toCharArray())
                    } else if (completedNodes.isNotEmpty()) {
                      isError = true
                      statusMessage = "Pattern must connect at least 4 nodes"
                      enteredPattern.clear()
                    }
                  },
                  enabled = lockoutRemaining == 0,
                  isError = isError,
                  modifier = Modifier.padding(vertical = 4.dp)
                )
              }

              AuthMethod.PASSWORD -> {
                com.example.ui.components.Realistic3DPasswordVaultBox(
                  style = activePin3DStyle,
                  enteredPassword = enteredPassword,
                  onPasswordChange = {
                    statusMessage = null
                    isError = false
                    enteredPassword = it
                  },
                  passwordVisible = passwordVisible,
                  onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                  onSubmit = {
                    focusManager.clearFocus()
                    performVerify(enteredPassword.toCharArray())
                  },
                  enabled = lockoutRemaining == 0,
                  isError = isError,
                  inputTestTag = "input_verify_password",
                  submitButtonTestTag = "btn_submit_verify_password",
                  submitButtonLabel = "Confirm",
                  modifier = Modifier.padding(bottom = 12.dp)
                )
              }

              AuthMethod.NONE -> {
                CyberButton(
                  text = "Return",
                  onClick = onNavigateBack,
                  modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                )
              }
            }
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (currentMethod == AuthMethod.PATTERN && (activeAdvancedLockType == null || useMasterBackupCredential)) {
              if (enteredPattern.size >= 4) {
                CyberButton(
                  text = "Confirm",
                  icon = Icons.Default.Security,
                  onClick = {
                    val canonical = enteredPattern.joinToString("-")
                    performVerify(canonical.toCharArray())
                  },
                  enabled = lockoutRemaining == 0,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_submit_verify_pattern"
                )
              }
              CyberButton(
                text = "Clear",
                icon = Icons.Default.Refresh,
                onClick = {
                  enteredPattern.clear()
                  statusMessage = null
                  isError = false
                },
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_clear_verify_pattern"
              )
            }
            CyberButton(
              text = "Cancel & Back",
              icon = Icons.AutoMirrored.Filled.ArrowBack,
              onClick = onNavigateBack,
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_back_auth_verify"
            )
          }
        }

        com.example.ui.components.GoldenKeyUnlockOverlay(
          visible = pendingPinVerifyTransition && (currentMethod == AuthMethod.PIN || activeAdvancedLockType != null) && goldenKeyConfig.enabled,
          config = goldenKeyConfig,
          pinLength = expectedPinLength,
          appTitle = "Security Verification",
          isPreviewMode = false,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
