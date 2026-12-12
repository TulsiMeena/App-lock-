package com.example.ui

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MainActivity
import com.example.data.AppLockEnforcementEngine
import com.example.data.AppLockRepository
import com.example.data.AppUnlockOutcome
import com.example.data.AuthRepository
import com.example.data.BiometricAuthState
import com.example.data.BiometricRepository
import com.example.data.ThemeRepository
import com.example.data.model.AuthMethod
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberButton
import com.example.ui.components.Pin3DStyle
import com.example.ui.components.Realistic3DLockHeroStage
import com.example.ui.components.Realistic3DPinKeypad
import com.example.ui.components.drawPinStudioBackgroundArchitecture
import com.example.ui.components.getPinStudioSurfaceBrush
import com.example.ui.theme.AdvancedAppLockTheme
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlinx.coroutines.delay

class AppLockInterceptActivity : FragmentActivity() {

  private var lockedPackageState by mutableStateOf("")
  private var challengeSessionIdState by mutableLongStateOf(0L)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.setFlags(
      android.view.WindowManager.LayoutParams.FLAG_SECURE,
      android.view.WindowManager.LayoutParams.FLAG_SECURE
    )
    enableEdgeToEdge()

    lockedPackageState = intent?.getStringExtra(EXTRA_LOCKED_PACKAGE).orEmpty()
    challengeSessionIdState = SystemClock.elapsedRealtimeNanos()
    if (lockedPackageState.isBlank()) {
      finishAndRemoveTask()
      return
    }

    val themeRepo = ThemeRepository.getInstance(applicationContext)

    setContent {
      val selectedTheme by themeRepo.selectedTheme.collectAsStateWithLifecycle()
      val forceDark by themeRepo.forceDarkTheme.collectAsStateWithLifecycle()

      AdvancedAppLockTheme(
        theme = selectedTheme,
        forceDark = forceDark
      ) {
        val targetPkg = lockedPackageState
        val sessionId = challengeSessionIdState
        val resolvedAppName = remember(targetPkg) {
          resolveAppDisplayName(targetPkg)
        }

        AppLockInterceptScreen(
          activity = this,
          lockedPackage = targetPkg,
          challengeSessionId = sessionId,
          lockedAppLabel = resolvedAppName,
          onUnlocked = {
            finishAndRemoveTask()
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
          },
          onDecoyDiverted = {
            val decoyIntent = Intent(this, MainActivity::class.java).apply {
              putExtra(MainActivity.EXTRA_OPEN_DECOY_HUB, true)
              addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(decoyIntent)
            finishAndRemoveTask()
          },
          onCancelAndExitToHome = {
            AppLockEnforcementEngine.getInstance(applicationContext)
              .onChallengeCancelled(targetPkg)
            navigateToSystemHome()
            finishAndRemoveTask()
          }
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    if (lockedPackageState.isNotBlank()) {
      AppLockEnforcementEngine.getInstance(applicationContext)
        .onChallengeUiVisible(lockedPackageState)
    }
  }

  override fun onStop() {
    super.onStop()
    val pkg = lockedPackageState
    if (pkg.isNotBlank()) {
      val engine = AppLockEnforcementEngine.getInstance(applicationContext)
      engine.onChallengeUiHidden(pkg)
      val isBiometricDialogActive =
        BiometricRepository.getInstance(applicationContext).authState.value is BiometricAuthState.Authenticating
      if (!isFinishing && !isBiometricDialogActive && !engine.isPackageUnlocked(pkg)) {
        engine.onChallengeCancelled(pkg)
      }
    }
  }

  override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
    val advRepo = com.example.ui.components.AdvancedLockTypeRepository.getInstance(applicationContext)
    if (advRepo.isVolumeCaptureActive) {
      when (event.keyCode) {
        android.view.KeyEvent.KEYCODE_VOLUME_UP -> {
          if (event.action == android.view.KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            advRepo.emitHardwareVolumeKey("UP")
          }
          return true
        }
        android.view.KeyEvent.KEYCODE_VOLUME_DOWN -> {
          if (event.action == android.view.KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            advRepo.emitHardwareVolumeKey("DOWN")
          }
          return true
        }
      }
    }
    return super.dispatchKeyEvent(event)
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val updatedPkg = intent.getStringExtra(EXTRA_LOCKED_PACKAGE).orEmpty()
    if (updatedPkg.isNotBlank()) {
      lockedPackageState = updatedPkg
      challengeSessionIdState = SystemClock.elapsedRealtimeNanos()
    }
  }

  private fun resolveAppDisplayName(packageName: String): String {
    return try {
      val appInfo = packageManager.getApplicationInfo(packageName, 0)
      packageManager.getApplicationLabel(appInfo).toString().ifBlank { packageName }
    } catch (_: Exception) {
      packageName
    }
  }

  private fun navigateToSystemHome() {
    try {
      val homeIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
      }
      startActivity(homeIntent)
    } catch (_: Exception) {
    }
  }

  companion object {
    const val EXTRA_LOCKED_PACKAGE = "extra_locked_package"
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockInterceptScreen(
  activity: FragmentActivity,
  lockedPackage: String,
  challengeSessionId: Long = 0L,
  lockedAppLabel: String,
  onUnlocked: () -> Unit,
  onDecoyDiverted: () -> Unit,
  onCancelAndExitToHome: () -> Unit
) {
  BackHandler { onCancelAndExitToHome() }

  val context = activity.applicationContext
  val appLockRepository = remember { AppLockRepository.getInstance(context) }
  val authRepository = remember { AuthRepository.getInstance(context) }
  val biometricRepository = remember { BiometricRepository.getInstance(context) }
  val themeRepository = remember { ThemeRepository.getInstance(context) }
  val enforcementEngine = remember { AppLockEnforcementEngine.getInstance(context) }
  val (soundEngine, view) = rememberAppSoundPlayer()
  val focusManager = LocalFocusManager.current

  val currentMethod by authRepository.authMethod.collectAsStateWithLifecycle()
  val expectedPinLength by authRepository.configuredPinLength.collectAsStateWithLifecycle()
  val globalPin3DStyle by appLockRepository.globalPin3DStyle.collectAsStateWithLifecycle()
  val perAppPin3DStyles by appLockRepository.perAppPin3DStyles.collectAsStateWithLifecycle()
  val activePin3DStyle = remember(lockedPackage, globalPin3DStyle, perAppPin3DStyles) {
    perAppPin3DStyles[lockedPackage] ?: globalPin3DStyle
  }
  var lastPressedDigit by remember(lockedPackage, challengeSessionId) { mutableStateOf<String?>(null) }

  val decoyRepository = remember { com.example.data.DecoyRepository.getInstance(context) }
  val advancedLockRepo = remember { com.example.ui.components.AdvancedLockTypeRepository.getInstance(context) }
  val activeAdvancedLockType by advancedLockRepo.activeAdvancedLockType.collectAsStateWithLifecycle()
  var useMasterBackupCredential by remember(lockedPackage, challengeSessionId) { mutableStateOf(false) }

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

  val canShowBiometricButton = isBiometricEnabled && biometricRepository.canUseBiometricUnlock()

  var enteredPin by remember(lockedPackage, challengeSessionId) { mutableStateOf("") }
  var enteredPassword by remember(lockedPackage, challengeSessionId) { mutableStateOf("") }
  var passwordVisible by remember(lockedPackage, challengeSessionId) { mutableStateOf(false) }
  val enteredPattern = remember(lockedPackage, challengeSessionId) { mutableStateListOf<Int>() }

  var statusMessage by remember(lockedPackage, challengeSessionId) { mutableStateOf<String?>(null) }
  var isError by remember(lockedPackage, challengeSessionId) { mutableStateOf(false) }
  var isSuccess by remember(lockedPackage, challengeSessionId) { mutableStateOf(false) }
  var lockoutRemaining by remember(lockedPackage, challengeSessionId) {
    mutableIntStateOf(authRepository.getLockoutRemainingSeconds())
  }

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

  DisposableEffect(lockedPackage, challengeSessionId) {
    onDispose {
      enteredPin = ""
      enteredPassword = ""
      enteredPattern.clear()
      biometricRepository.resetTransientState()
    }
  }

  fun triggerBiometricUnlock() {
    if (isSuccess || lockoutRemaining > 0) return
    biometricRepository.launchSystemBiometricPrompt(
      activity = activity,
      title = "Unlock $lockedAppLabel",
      subtitle = "Protected by Lockora",
      description = "Authenticate with Fingerprint or Face to continue to $lockedAppLabel",
      negativeButtonText = "Use ${currentMethod.displayName}",
      onSuccess = {
        if (!isSuccess) {
          enforcementEngine.onBiometricUnlockSuccess(lockedPackage)
          soundEngine.playSuccess(view)
          isSuccess = true
          isError = false
          statusMessage = "Identity verified. Opening $lockedAppLabel..."
          onUnlocked()
        }
      }
    )
  }

  // Automatically open system Fingerprint/Face prompt once per fresh lock challenge when enabled
  LaunchedEffect(lockedPackage, challengeSessionId, canShowBiometricButton) {
    if (canShowBiometricButton && lockoutRemaining == 0 && !isSuccess) {
      delay(220L)
      if (!isSuccess && lockoutRemaining == 0) {
        triggerBiometricUnlock()
      }
    }
  }

  var pendingPinUnlockTransition by remember(lockedPackage, challengeSessionId) { mutableStateOf(false) }
  LaunchedEffect(pendingPinUnlockTransition, challengeSessionId) {
    if (pendingPinUnlockTransition) {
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
        onUnlocked()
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

    if (activeAdvancedLockType == com.example.ui.components.AdvancedLockType.TIME_PIN &&
      advancedLockRepo.verifyAdvancedLockInput(
        com.example.ui.components.AdvancedLockType.TIME_PIN,
        String(credentialChars)
      )
    ) {
      enforcementEngine.onAdvancedLockUnlockSuccess(lockedPackage, activeAdvancedLockType!!.title)
      isSuccess = true
      isError = false
      soundEngine.playSuccess(view)
      statusMessage = "Live Time PIN verified. Opening $lockedAppLabel..."
      pendingPinUnlockTransition = true
      return
    }

    when (val outcome = enforcementEngine.verifyCredentialForProtectedApp(lockedPackage, credentialChars)) {
      is AppUnlockOutcome.Unlocked -> {
        isSuccess = true
        isError = false
        if (!goldenKeyConfig.enabled || currentMethod != AuthMethod.PIN) {
          soundEngine.playSuccess(view)
        }
        statusMessage = "Identity verified. Opening $lockedAppLabel..."
        if (currentMethod == AuthMethod.PIN) {
          pendingPinUnlockTransition = true
        } else {
          onUnlocked()
        }
      }
      is AppUnlockOutcome.DecoyDiverted -> {
        soundEngine.playSuccess(view)
        enteredPin = ""
        enteredPassword = ""
        enteredPattern.clear()
        onDecoyDiverted()
      }
      is AppUnlockOutcome.Failed -> {
        isError = true
        isSuccess = false
        soundEngine.playError(view)
        statusMessage = "Incorrect credential. ${outcome.attemptsLeft} attempts remaining."
        enteredPin = ""
        enteredPassword = ""
        enteredPattern.clear()
      }
      is AppUnlockOutcome.LockedOut -> {
        isError = true
        isSuccess = false
        soundEngine.playError(view)
        lockoutRemaining = outcome.remainingSeconds
        statusMessage = "Too many failed attempts. Locked out for ${outcome.remainingSeconds}s."
        enteredPin = ""
        enteredPassword = ""
        enteredPattern.clear()
      }
      is AppUnlockOutcome.NotConfigured -> {
        onUnlocked()
      }
    }
  }

  val cyclePin3DStyle = {
    val all = Pin3DStyle.imageStudio10Styles
    val currentIdx = all.indexOf(activePin3DStyle).let { if (it < 0) 0 else it }
    val nextStyle = all[(currentIdx + 1) % all.size]
    if (perAppPin3DStyles.containsKey(lockedPackage)) {
      appLockRepository.setAppPin3DStyle(lockedPackage, nextStyle)
    } else {
      appLockRepository.setGlobalPin3DStyle(nextStyle)
    }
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
            .padding(horizontal = 18.dp)
            .navigationBarsPadding(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Spacer(modifier = Modifier.height(10.dp))

            val isUninstallGuardTarget = remember(lockedPackage) {
              AppLockEnforcementEngine.isUninstallProtectionPackage(lockedPackage)
            }

            if (isUninstallGuardTarget) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(StatusAlert.copy(alpha = 0.20f))
                  .border(1.dp, StatusAlert, RoundedCornerShape(14.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("banner_anti_uninstall_guard"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "ANTI-UNINSTALL GUARD: Enter PIN / Password to authorize Uninstall or System Settings",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color(0xFFFFD54F),
                  textAlign = TextAlign.Center
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
            }

            Text(
              text = if (isUninstallGuardTarget) {
                "Uninstall Protection Active"
              } else if (activeAdvancedLockType != null && !useMasterBackupCredential) {
                "Locked: $lockedAppLabel"
              } else {
                "App Locked"
              },
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = Color.White
            )

            if (lockoutRemaining > 0) {
              Text(
                text = "Security cooldown active: Try again in $lockoutRemaining seconds",
                style = MaterialTheme.typography.bodyMedium,
                color = StatusAlert,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("intercept_lockout_text")
              )
              Spacer(modifier = Modifier.height(6.dp))
            } else if (statusMessage != null) {
              Text(
                text = statusMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) StatusAlert else StatusArmed,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("intercept_status_text")
              )
              Spacer(modifier = Modifier.height(6.dp))
            }

            if (canShowBiometricButton && lockoutRemaining == 0) {
              CyberButton(
                text = "Unlock with Biometrics",
                icon = Icons.Default.Fingerprint,
                onClick = { triggerBiometricUnlock() },
                outlined = true,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("btn_intercept_biometric")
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
                modifier = Modifier.testTag("btn_switch_to_advanced_lock")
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
                  Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = enteredPin,
                    expectedPinLength = expectedPinLength,
                    lastPressedDigit = lastPressedDigit,
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Enter PIN to Unlock",
                    stageHeight = 185.dp,
                    onCycleStyle = cyclePin3DStyle,
                    modifier = Modifier.testTag("intercept_pin_indicator")
                  )
                }
                AuthMethod.PATTERN -> {
                  val patternProgressProxy = "1".repeat(enteredPattern.size.coerceAtMost(9))
                  Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = patternProgressProxy,
                    expectedPinLength = 4,
                    lastPressedDigit = enteredPattern.lastOrNull()?.toString(),
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Draw Your Pattern",
                    stageHeight = 165.dp,
                    onCycleStyle = cyclePin3DStyle,
                    modifier = Modifier.testTag("intercept_pattern_3d_stage")
                  )
                }
                AuthMethod.PASSWORD -> {
                  val pwdProgressProxy = "1".repeat(enteredPassword.length.coerceAtMost(8))
                  Realistic3DLockHeroStage(
                    style = activePin3DStyle,
                    enteredPin = pwdProgressProxy,
                    expectedPinLength = 6,
                    lastPressedDigit = enteredPassword.lastOrNull()?.code?.rem(10)?.toString(),
                    isError = isError,
                    isSuccess = isSuccess,
                    reducedMotion = reducedMotion,
                    appLabel = "Enter Password",
                    stageHeight = 170.dp,
                    onCycleStyle = cyclePin3DStyle,
                    modifier = Modifier.testTag("intercept_password_3d_stage")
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
                  enforcementEngine.onAdvancedLockUnlockSuccess(
                    lockedPackage,
                    activeAdvancedLockType!!.title
                  )
                  isSuccess = true
                  isError = false
                  if (!goldenKeyConfig.enabled) {
                    soundEngine.playSuccess(view)
                  }
                  statusMessage = "Identity verified via ${activeAdvancedLockType!!.title}. Opening $lockedAppLabel..."
                  pendingPinUnlockTransition = true
                }
              },
              onFailedAttempt = { msg ->
                soundEngine.playError(view)
                when (
                  val outcome = enforcementEngine.recordAdvancedLockFailureForProtectedApp(
                    lockedPackage,
                    activeAdvancedLockType!!.title
                  )
                ) {
                  is AppUnlockOutcome.LockedOut -> {
                    isError = true
                    isSuccess = false
                    lockoutRemaining = outcome.remainingSeconds
                    statusMessage = "Too many failed attempts ($msg). Locked out for ${outcome.remainingSeconds}s."
                  }
                  is AppUnlockOutcome.Failed -> {
                    isError = true
                    isSuccess = false
                    statusMessage = "$msg (${outcome.attemptsLeft} attempts remaining)"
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
                Realistic3DPinKeypad(
                  style = activePin3DStyle,
                  onDigitPress = { digit ->
                    if (lockoutRemaining == 0 && enteredPin.length < 8) {
                      lastPressedDigit = digit
                      statusMessage = null
                      isError = false
                      enteredPin += digit
                      if (enteredPin.length == expectedPinLength) {
                        performVerify(enteredPin.toCharArray())
                      } else if (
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
                  modifier = Modifier.padding(bottom = 4.dp)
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
                  inputTestTag = "intercept_input_password",
                  submitButtonTestTag = "btn_intercept_submit_password",
                  submitButtonLabel = "Confirm",
                  modifier = Modifier.padding(bottom = 8.dp)
                )
              }
              AuthMethod.NONE -> {
                CyberButton(
                  text = "Return Home",
                  onClick = onCancelAndExitToHome,
                  modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
              }
            }
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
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
                  testTag = "btn_intercept_submit_pattern"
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
                testTag = "btn_intercept_clear_pattern"
              )
            }
            CyberButton(
              text = "Cancel & Return Home",
              icon = Icons.Default.Close,
              onClick = onCancelAndExitToHome,
              outlined = true,
              modifier = Modifier.fillMaxWidth(),
              testTag = "btn_intercept_return_home"
            )
          }
        }

        com.example.ui.components.GoldenKeyUnlockOverlay(
          visible = isSuccess && (currentMethod == AuthMethod.PIN || activeAdvancedLockType != null) && goldenKeyConfig.enabled,
          config = goldenKeyConfig,
          pinLength = expectedPinLength,
          appTitle = lockedAppLabel,
          isPreviewMode = false,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
