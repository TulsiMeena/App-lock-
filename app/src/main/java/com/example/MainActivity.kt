package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.AnimationStudioScreen
import com.example.ui.screens.AppSelectionScreen
import com.example.ui.screens.AuthSettingsScreen
import com.example.ui.screens.AutoLockSettingsScreen
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DecoyHubScreen
import com.example.ui.screens.DecoySettingsScreen
import com.example.ui.screens.GeneralSettingsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionsSetupScreen
import com.example.ui.screens.SecurityEventLogScreen
import com.example.ui.screens.ThemeSelectionScreen
import com.example.ui.screens.VerifyPurpose
import com.example.ui.theme.AdvancedAppLockTheme

import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.data.BiometricRepository

class MainActivity : FragmentActivity() {
  private val viewModel: MainViewModel by viewModels()

  private val screenOffReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
      if (intent?.action == Intent.ACTION_SCREEN_OFF) {
        viewModel.onScreenOff()
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.setFlags(
      android.view.WindowManager.LayoutParams.FLAG_SECURE,
      android.view.WindowManager.LayoutParams.FLAG_SECURE
    )
    enableEdgeToEdge()
    val openDecoyOnLaunch = intent?.getBooleanExtra(EXTRA_OPEN_DECOY_HUB, false) == true
    if (savedInstanceState == null && !openDecoyOnLaunch) {
      viewModel.lockOnColdStartIfConfigured()
    }

    setContent {
      val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
      val forceDarkTheme by viewModel.forceDarkTheme.collectAsStateWithLifecycle()
      val reducedMotion by viewModel.reducedMotion.collectAsStateWithLifecycle()
      val hapticFeedback by viewModel.hapticFeedback.collectAsStateWithLifecycle()
      val stealthMode by viewModel.stealthMode.collectAsStateWithLifecycle()

      AdvancedAppLockTheme(
        theme = selectedTheme,
        forceDark = forceDarkTheme
      ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          AppNavigation(
            viewModel = viewModel,
            reducedMotion = reducedMotion,
            forceDark = forceDarkTheme,
            hapticFeedback = hapticFeedback,
            stealthMode = stealthMode,
            openDecoyOnLaunch = openDecoyOnLaunch
          )
        }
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

  override fun onPause() {
    super.onPause()
    BiometricRepository.getInstance(this).resetTransientState()
    viewModel.onAppBackgrounded()
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshPermissionStatus()
    viewModel.onAppForegrounded()
  }

  override fun onStart() {
    super.onStart()
    val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
    try {
      ContextCompat.registerReceiver(
        this,
        screenOffReceiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED
      )
    } catch (_: Exception) {}
  }

  override fun onStop() {
    super.onStop()
    try {
      unregisterReceiver(screenOffReceiver)
    } catch (_: Exception) {}
  }

  companion object {
    const val EXTRA_OPEN_DECOY_HUB = "extra_open_decoy_hub"
  }
}

@Composable
fun AppNavigation(
  viewModel: MainViewModel,
  reducedMotion: Boolean,
  forceDark: Boolean,
  hapticFeedback: Boolean,
  stealthMode: Boolean,
  openDecoyOnLaunch: Boolean = false
) {
  val navController = rememberNavController()
  val selectedTheme by viewModel.selectedTheme.collectAsStateWithLifecycle()
  val selectedPackages by viewModel.selectedPackages.collectAsStateWithLifecycle()
  val authMethod by viewModel.authMethod.collectAsStateWithLifecycle()
  val securityEvents by viewModel.securityEvents.collectAsStateWithLifecycle()
  val intruderThreshold by viewModel.intruderThreshold.collectAsStateWithLifecycle()
  val consecutiveFailures by viewModel.consecutiveFailures.collectAsStateWithLifecycle()
  val isDecoyEnabled by viewModel.isDecoyEnabled.collectAsStateWithLifecycle()
  val inactivityTimeoutSeconds by viewModel.inactivityTimeoutSeconds.collectAsStateWithLifecycle()
  val isSettingsSessionUnlocked by viewModel.isSettingsSessionUnlocked.collectAsStateWithLifecycle()
  val requireAuthForSettings by viewModel.requireAuthForSettings.collectAsStateWithLifecycle()
  val soundEffectsEnabled by viewModel.soundEffectsEnabled.collectAsStateWithLifecycle()
  val batterySaverEnabled by viewModel.batterySaverEnabled.collectAsStateWithLifecycle()
  val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
  val permissionState by viewModel.permissionState.collectAsStateWithLifecycle()
  val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
  val isEnforcementActive = permissionState.isPrimaryEnforcementActive || viewModel.isEnforcementActive
  val localContext = androidx.compose.ui.platform.LocalContext.current

  val initialDestination = remember {
    when {
      openDecoyOnLaunch -> Screen.DecoyHub.route
      onboardingCompleted -> Screen.Dashboard.route
      else -> Screen.Onboarding.route
    }
  }

  var pendingTargetAuthMethod by remember { mutableStateOf<com.example.data.model.AuthMethod?>(null) }

  val transitionDuration = 0

  androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
  NavHost(
    navController = navController,
    startDestination = initialDestination,
    enterTransition = { androidx.compose.animation.EnterTransition.None },
    exitTransition = { androidx.compose.animation.ExitTransition.None },
    popEnterTransition = { androidx.compose.animation.EnterTransition.None },
    popExitTransition = { androidx.compose.animation.ExitTransition.None }
  ) {
    composable(Screen.Onboarding.route) {
      OnboardingScreen(
        onSkip = {
          viewModel.setOnboardingCompleted(true)
          navController.navigate(Screen.Dashboard.route) {
            popUpTo(Screen.Onboarding.route) { inclusive = true }
          }
        },
        onGetStarted = {
          viewModel.setOnboardingCompleted(true)
          navController.navigate(Screen.Dashboard.route) {
            popUpTo(Screen.Onboarding.route) { inclusive = true }
          }
          if (authMethod == com.example.data.model.AuthMethod.NONE) {
            navController.navigate(Screen.ChooseAuthMethod.route)
          }
        },
        reducedMotion = reducedMotion
      )
    }

    composable(Screen.Dashboard.route) {
      DashboardScreen(
        onNavigateToAppSelection = { navController.navigate(Screen.AppSelection.route) },
        onNavigateToAuthSettings = { navController.navigate(Screen.AuthSettings.route) },
        onNavigateToAnimStudio = { navController.navigate(Screen.AnimationStudio.route) },
        onNavigateToEventLog = { navController.navigate(Screen.SecurityEventLog.route) },
        onNavigateToSettings = { navController.navigate(Screen.GeneralSettings.route) },
        onNavigateToThemeSelection = { navController.navigate(Screen.ThemeSelection.route) },
        onNavigateToBackupRestore = { navController.navigate(Screen.BackupRestore.route) },
        onNavigateToPermissionsSetup = { navController.navigate(Screen.PermissionsSetup.route) },
        onNavigateToPin3DStudio = { navController.navigate(Screen.Pin3DStudio.route) },
        onNavigateToPattern3DStudio = { navController.navigate(Screen.Pattern3DStudio.route) },
        onNavigateToPassword3DStudio = { navController.navigate(Screen.Password3DStudio.route) },
        selectedAppsCount = selectedPackages.size,
        authMethod = authMethod,
        isEnforcementActive = isEnforcementActive,
        recentEvents = securityEvents,
        reducedMotion = reducedMotion,
        inactivityTimeoutSeconds = inactivityTimeoutSeconds,
        intruderThreshold = intruderThreshold,
        consecutiveFailures = consecutiveFailures,
        isDecoyEnabled = isDecoyEnabled
      )
    }

    composable(Screen.AppSelection.route) {
      AppSelectionScreen(
        onNavigateBack = { navController.popBackStack() },
        reducedMotion = reducedMotion,
        onNavigateToTab = { route ->
          when (route) {
            Screen.Dashboard.route -> navController.popBackStack(Screen.Dashboard.route, inclusive = false)
            Screen.AppSelection.route -> {}
            Screen.AuthSettings.route -> navController.navigate(Screen.AuthSettings.route) {
              popUpTo(Screen.Dashboard.route)
            }
            Screen.GeneralSettings.route -> navController.navigate(Screen.GeneralSettings.route) {
              popUpTo(Screen.Dashboard.route)
            }
          }
        },
        onNavigateToAuthSettings = { navController.navigate(Screen.AuthSettings.route) },
        onNavigateToPermissionsSetup = { navController.navigate(Screen.PermissionsSetup.route) },
        onNavigateToPin3DStudio = { navController.navigate(Screen.Pin3DStudio.route) }
      )
    }

    composable(Screen.Pin3DStudio.route) {
      com.example.ui.screens.Pin3DStyleStudioScreen(
        onNavigateBack = { navController.popBackStack() },
        onNavigateToAppSelection = { navController.navigate(Screen.AppSelection.route) },
        onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) },
        onNavigateToPatternStudio = { navController.navigate(Screen.Pattern3DStudio.route) },
        onNavigateToPasswordStudio = { navController.navigate(Screen.Password3DStudio.route) },
        reducedMotion = reducedMotion
      )
    }

    composable(Screen.Pattern3DStudio.route) {
      com.example.ui.screens.Pattern3DStyleStudioScreen(
        onNavigateBack = { navController.popBackStack() },
        onNavigateToAppSelection = { navController.navigate(Screen.AppSelection.route) },
        onNavigateToPatternSetup = { navController.navigate(Screen.PatternSetup.route) },
        onNavigateToPinStudio = { navController.navigate(Screen.Pin3DStudio.route) },
        onNavigateToPasswordStudio = { navController.navigate(Screen.Password3DStudio.route) },
        reducedMotion = reducedMotion
      )
    }

    composable(Screen.Password3DStudio.route) {
      com.example.ui.screens.Password3DStyleStudioScreen(
        onNavigateBack = { navController.popBackStack() },
        onNavigateToAppSelection = { navController.navigate(Screen.AppSelection.route) },
        onNavigateToPasswordSetup = { navController.navigate(Screen.PasswordSetup.route) },
        onNavigateToPinStudio = { navController.navigate(Screen.Pin3DStudio.route) },
        onNavigateToPatternStudio = { navController.navigate(Screen.Pattern3DStudio.route) },
        reducedMotion = reducedMotion
      )
    }

    composable(Screen.AuthSettings.route) {
      AuthSettingsScreen(
        onNavigateToChooseMethod = {
          pendingTargetAuthMethod = null
          navController.navigate(Screen.ChooseAuthMethod.route)
        },
        onNavigateToVerify = { purpose ->
          if (purpose == VerifyPurpose.CHANGE_METHOD) {
            pendingTargetAuthMethod = null
          }
          navController.navigate("${Screen.AuthVerify.route}/${purpose.name}")
        },
        onNavigateBack = { navController.popBackStack() },
        onNavigateToTab = { route ->
          when (route) {
            Screen.Dashboard.route -> navController.popBackStack(Screen.Dashboard.route, inclusive = false)
            Screen.AppSelection.route -> navController.navigate(Screen.AppSelection.route)
            Screen.AuthSettings.route -> {}
            Screen.GeneralSettings.route -> navController.navigate(Screen.GeneralSettings.route) {
              popUpTo(Screen.Dashboard.route)
            }
          }
        },
        onSelectSpecificMethod = { targetMethod ->
          if (authMethod == com.example.data.model.AuthMethod.NONE) {
            pendingTargetAuthMethod = null
            when (targetMethod) {
              com.example.data.model.AuthMethod.PIN -> navController.navigate(Screen.PinSetup.route)
              com.example.data.model.AuthMethod.PASSWORD -> navController.navigate(Screen.PasswordSetup.route)
              com.example.data.model.AuthMethod.PATTERN -> navController.navigate(Screen.PatternSetup.route)
              else -> navController.navigate(Screen.ChooseAuthMethod.route)
            }
          } else {
            pendingTargetAuthMethod = targetMethod
            navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.CHANGE_METHOD.name}")
          }
        },
        onNavigateToPin3DStudio = { navController.navigate(Screen.Pin3DStudio.route) },
        onNavigateToPattern3DStudio = { navController.navigate(Screen.Pattern3DStudio.route) },
        onNavigateToPassword3DStudio = { navController.navigate(Screen.Password3DStudio.route) }
      )
    }

    composable(Screen.ChooseAuthMethod.route) {
      com.example.ui.screens.ChooseAuthMethodScreen(
        onSelectPin = { navController.navigate(Screen.PinSetup.route) },
        onSelectPassword = { navController.navigate(Screen.PasswordSetup.route) },
        onSelectPattern = { navController.navigate(Screen.PatternSetup.route) },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.PinSetup.route) {
      com.example.ui.screens.PinSetupScreen(
        onSetupSuccess = {
          if (!navController.popBackStack(Screen.AuthSettings.route, inclusive = false)) {
            navController.popBackStack(Screen.Dashboard.route, inclusive = false)
          }
        },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.PasswordSetup.route) {
      com.example.ui.screens.PasswordSetupScreen(
        onSetupSuccess = {
          if (!navController.popBackStack(Screen.AuthSettings.route, inclusive = false)) {
            navController.popBackStack(Screen.Dashboard.route, inclusive = false)
          }
        },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.PatternSetup.route) {
      com.example.ui.screens.PatternSetupScreen(
        onSetupSuccess = {
          if (!navController.popBackStack(Screen.AuthSettings.route, inclusive = false)) {
            navController.popBackStack(Screen.Dashboard.route, inclusive = false)
          }
        },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(
      route = "${Screen.AuthVerify.route}/{purpose}",
      arguments = listOf(
        androidx.navigation.navArgument("purpose") {
          type = androidx.navigation.NavType.StringType
          defaultValue = "TEST_UNLOCK"
        }
      )
    ) { backStackEntry ->
      val purposeStr = backStackEntry.arguments?.getString("purpose") ?: "TEST_UNLOCK"
      val purpose = try {
        VerifyPurpose.valueOf(purposeStr)
      } catch (_: Exception) {
        VerifyPurpose.TEST_UNLOCK
      }

      com.example.ui.screens.AuthVerifyScreen(
        purpose = purpose,
        onVerificationSuccess = { verifiedPurpose ->
          when (verifiedPurpose) {
            VerifyPurpose.CHANGE_METHOD -> {
              val targetRoute = when (pendingTargetAuthMethod) {
                com.example.data.model.AuthMethod.PIN -> Screen.PinSetup.route
                com.example.data.model.AuthMethod.PASSWORD -> Screen.PasswordSetup.route
                com.example.data.model.AuthMethod.PATTERN -> Screen.PatternSetup.route
                else -> Screen.ChooseAuthMethod.route
              }
              pendingTargetAuthMethod = null
              navController.navigate(targetRoute) {
                popUpTo(Screen.AuthSettings.route)
              }
            }
            VerifyPurpose.SETTINGS_PROTECTION -> {
              viewModel.unlockSettingsSession()
              navController.popBackStack()
            }
            VerifyPurpose.DECOY_SETTINGS -> {
              viewModel.unlockSettingsSession()
              navController.navigate(Screen.DecoySettings.route) {
                popUpTo(Screen.GeneralSettings.route)
              }
            }
            VerifyPurpose.AUTOLOCK_SETTINGS -> {
              viewModel.unlockSettingsSession()
              navController.navigate(Screen.AutoLockSettings.route) {
                popUpTo(Screen.GeneralSettings.route)
              }
            }
            VerifyPurpose.TEST_UNLOCK,
            VerifyPurpose.REMOVE_CREDENTIAL -> {
              navController.popBackStack()
            }
          }
        },
        onDecoySuccess = {
          navController.navigate(Screen.DecoyHub.route) {
            popUpTo(Screen.Dashboard.route)
          }
        },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.DecoySettings.route) {
      DecoySettingsScreen(
        onNavigateToDecoyHub = { navController.navigate(Screen.DecoyHub.route) },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.DecoyHub.route) {
      DecoyHubScreen(
        onExitDecoy = {
          navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.TEST_UNLOCK.name}") {
            popUpTo(Screen.Dashboard.route) { inclusive = false }
          }
        }
      )
    }

    composable(Screen.AutoLockSettings.route) {
      AutoLockSettingsScreen(
        onTestLock = {
          viewModel.lockApp("Manual Test Lock")
          navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.TEST_UNLOCK.name}") {
            popUpTo(Screen.Dashboard.route) { inclusive = false }
          }
        },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.AnimationStudio.route) {
      AnimationStudioScreen(
        onNavigateBack = { navController.popBackStack() },
        onTestUnlock = {
          navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.TEST_UNLOCK.name}")
        },
        reducedMotion = reducedMotion
      )
    }

    composable(Screen.SecurityEventLog.route) {
      SecurityEventLogScreen(
        events = securityEvents,
        consecutiveFailures = consecutiveFailures,
        intruderThreshold = intruderThreshold,
        onSetIntruderThreshold = { viewModel.setIntruderThreshold(it) },
        onClearEvents = { viewModel.clearSecurityEvents() },
        onNavigateBack = { navController.popBackStack() }
      )
    }

    composable(Screen.GeneralSettings.route) {
      GeneralSettingsScreen(
        currentTheme = selectedTheme,
        forceDark = forceDark,
        onToggleForceDark = { viewModel.setForceDark(it) },
        reducedMotion = reducedMotion,
        onToggleReducedMotion = { viewModel.setReducedMotion(it) },
        hapticFeedback = hapticFeedback,
        onToggleHaptic = { viewModel.setHapticFeedback(it) },
        stealthMode = stealthMode,
        onToggleStealth = { viewModel.setStealthMode(it) },
        soundEffectsEnabled = soundEffectsEnabled,
        onToggleSoundEffects = { viewModel.setSoundEffects(it) },
        batterySaverEnabled = batterySaverEnabled,
        onToggleBatterySaver = { viewModel.setBatterySaver(it) },
        intruderThreshold = intruderThreshold,
        onSetIntruderThreshold = { viewModel.setIntruderThreshold(it) },
        isDecoyEnabled = isDecoyEnabled,
        inactivityTimeoutSeconds = inactivityTimeoutSeconds,
        isSettingsSessionUnlocked = isSettingsSessionUnlocked,
        onLockSettingsSession = { viewModel.lockSettingsSession() },
        onRequestUnlockSettingsSession = {
          navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.SETTINGS_PROTECTION.name}")
        },
        onNavigateToDecoySettings = {
          if (requireAuthForSettings && !viewModel.isSettingsSessionActive()) {
            navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.DECOY_SETTINGS.name}")
          } else {
            navController.navigate(Screen.DecoySettings.route)
          }
        },
        onNavigateToAutoLockSettings = {
          if (requireAuthForSettings && !viewModel.isSettingsSessionActive()) {
            navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.AUTOLOCK_SETTINGS.name}")
          } else {
            navController.navigate(Screen.AutoLockSettings.route)
          }
        },
        onNavigateToBackupRestore = {
          navController.navigate(Screen.BackupRestore.route)
        },
        onNavigateToEventLog = {
          navController.navigate(Screen.SecurityEventLog.route)
        },
        onNavigateToAnimStudio = {
          navController.navigate(Screen.AnimationStudio.route)
        },
        onNavigateToPermissionsSetup = {
          navController.navigate(Screen.PermissionsSetup.route)
        },
        isEnforcementActive = isEnforcementActive,
        onNavigateToThemeSelection = { navController.navigate(Screen.ThemeSelection.route) },
        onNavigateBack = { navController.popBackStack() },
        onNavigateToTab = { route ->
          when (route) {
            Screen.Dashboard.route -> navController.popBackStack(Screen.Dashboard.route, inclusive = false)
            Screen.AppSelection.route -> navController.navigate(Screen.AppSelection.route)
            Screen.AuthSettings.route -> navController.navigate(Screen.AuthSettings.route) {
              popUpTo(Screen.Dashboard.route)
            }
            Screen.GeneralSettings.route -> {}
          }
        }
      )
    }

    composable(Screen.ThemeSelection.route) {
      ThemeSelectionScreen(
        currentTheme = selectedTheme,
        onThemeSelected = { viewModel.selectTheme(it) },
        onNavigateBack = { navController.popBackStack() },
        forceDark = forceDark,
        onToggleForceDark = { viewModel.setForceDark(it) }
      )
    }

    composable(Screen.BackupRestore.route) {
      BackupRestoreScreen(
        onNavigateBack = { navController.popBackStack() },
        onRequestAuthentication = {
          navController.navigate("${Screen.AuthVerify.route}/${VerifyPurpose.SETTINGS_PROTECTION.name}")
        }
      )
    }

    composable(Screen.PermissionsSetup.route) {
      PermissionsSetupScreen(
        permissionState = permissionState,
        authMethod = authMethod,
        selectedAppsCount = selectedPackages.size,
        onRefreshPermissions = { viewModel.refreshPermissionStatus() },
        onNavigateToAuthSettings = { navController.navigate(Screen.AuthSettings.route) },
        onNavigateToAppSelection = { navController.navigate(Screen.AppSelection.route) },
        onNavigateBack = { navController.popBackStack() }
      )
    }
  }

  // HIGH-SECURITY MANDATORY APP-SWITCH LOCK GATE:
  // Whenever the user switches to another app or turns off the screen and returns to Advanced App Lock,
  // this full-screen lock gate blocks all access until the exact correct PIN / Password / Pattern / Lock is verified.
  if (isAppLocked && authMethod != com.example.data.model.AuthMethod.NONE) {
    com.example.ui.screens.AuthVerifyScreen(
      purpose = VerifyPurpose.TEST_UNLOCK,
      onVerificationSuccess = {
        viewModel.unlockApp()
      },
      onDecoySuccess = {
        viewModel.unlockApp()
        navController.navigate(Screen.DecoyHub.route) {
          popUpTo(Screen.Dashboard.route)
        }
      },
      onNavigateBack = {
        // Zero-bypass rule: pressing Back or Cancel on the mandatory app lock gate exits to System Home
        try {
          val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
          }
          localContext.startActivity(homeIntent)
        } catch (_: Exception) {
        }
      }
    )
  }
  }
}
