package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AuthRepository
import com.example.data.AutoLockRepository
import com.example.data.BiometricAuthState
import com.example.data.BiometricHardwareStatus
import com.example.data.BiometricRepository
import com.example.data.SettingsProtectionManager
import com.example.data.model.AuthMethod
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberBottomNavigationBar
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.components.Pin3DStyle
import com.example.ui.navigation.Screen
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed
import com.example.ui.theme.rememberAppSoundPlayer

internal fun Context.findFragmentActivity(): FragmentActivity? {
  var ctx: Context? = this
  while (ctx is ContextWrapper) {
    if (ctx is FragmentActivity) return ctx
    ctx = ctx.baseContext
  }
  return null
}

private enum class BiometricDetailSubScreen {
  NONE,
  FINGERPRINT,
  FACE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthSettingsScreen(
  onNavigateToChooseMethod: () -> Unit,
  onNavigateToVerify: (VerifyPurpose) -> Unit,
  onNavigateBack: () -> Unit,
  onNavigateToTab: ((String) -> Unit)? = null,
  onSelectSpecificMethod: (AuthMethod) -> Unit = {},
  onNavigateToPin3DStudio: () -> Unit = {},
  onNavigateToPattern3DStudio: () -> Unit = {},
  onNavigateToPassword3DStudio: () -> Unit = {}
) {
  var activeSubScreen by rememberSaveable { mutableStateOf(BiometricDetailSubScreen.NONE) }

  BackHandler {
    if (activeSubScreen != BiometricDetailSubScreen.NONE) {
      activeSubScreen = BiometricDetailSubScreen.NONE
    } else {
      onNavigateBack()
    }
  }

  val context = LocalContext.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val appLockRepository = remember { com.example.data.AppLockRepository.getInstance(context) }
  val authRepository = remember { AuthRepository.getInstance(context) }
  val biometricRepository = remember { BiometricRepository.getInstance(context) }
  val autoLockRepository = remember { AutoLockRepository.getInstance(context) }
  val settingsProtection = remember { SettingsProtectionManager.getInstance() }
  val advancedLockRepo = remember { com.example.ui.components.AdvancedLockTypeRepository.getInstance(context) }

  val globalPinStyle by appLockRepository.globalPin3DStyle.collectAsStateWithLifecycle()
  val authMethod by authRepository.authMethod.collectAsStateWithLifecycle()
  val activeAdvancedLockType by advancedLockRepo.activeAdvancedLockType.collectAsStateWithLifecycle()
  val isBiometricEnabled by biometricRepository.isBiometricEnabled.collectAsStateWithLifecycle()
  val biometricAuthState by biometricRepository.authState.collectAsStateWithLifecycle()
  val requireAuthForSettings by autoLockRepository.requireAuthForSettings.collectAsStateWithLifecycle()
  val isSessionUnlocked by settingsProtection.isSessionUnlocked.collectAsStateWithLifecycle()

  val tokens = LocalCyberThemeTokens.current
  val hardwareStatus = remember(biometricAuthState, isBiometricEnabled) {
    biometricRepository.getHardwareStatus()
  }

  var showRemoveDialog by remember { mutableStateOf(false) }
  var biometricFeedbackBanner by remember { mutableStateOf<String?>(null) }
  var selectedPinStyle by remember(globalPinStyle) { mutableStateOf(globalPinStyle) }
  var showPinFullScreenPreview by remember { mutableStateOf(false) }
  var previewDemoPin by remember { mutableStateOf("12") }
  var pinStyleFeedback by remember { mutableStateOf<String?>(null) }
  var selectedAdvancedLockForModal by remember { mutableStateOf<com.example.ui.components.AdvancedLockType?>(null) }

  if (selectedAdvancedLockForModal != null) {
    com.example.ui.components.AdvancedLockSetupAndPreviewDialog(
      lockType = selectedAdvancedLockForModal!!,
      onDismiss = { selectedAdvancedLockForModal = null },
      onActivated = { activatedType ->
        pinStyleFeedback = "Activated ${activatedType.title}"
      }
    )
  }

  DisposableEffect(Unit) {
    onDispose {
      biometricRepository.resetTransientState()
    }
  }

  val triggerRealBiometricPrompt: (String, String) -> Unit = { title, subtitle ->
    val isMasterConfigured = authMethod != AuthMethod.NONE
    val isHardwareReady = hardwareStatus == BiometricHardwareStatus.AVAILABLE
    if (!isMasterConfigured) {
      biometricFeedbackBanner = "Configure a master PIN, Password, or Pattern first."
    } else if (!isHardwareReady) {
      biometricRepository.handleAuthenticationError(
        androidx.biometric.BiometricPrompt.ERROR_HW_UNAVAILABLE,
        hardwareStatus.explanation
      )
    } else {
      if (!isBiometricEnabled) {
        biometricRepository.setBiometricEnabled(true)
      }
      val activity = context.findFragmentActivity()
      if (activity != null) {
        biometricRepository.launchSystemBiometricPrompt(
          activity = activity,
          title = title,
          subtitle = subtitle,
          description = "Confirm official Android BiometricPrompt integration",
          negativeButtonText = "Cancel",
          onSuccess = {}
        )
      } else {
        onNavigateToVerify(VerifyPurpose.TEST_UNLOCK)
      }
    }
  }

  // Dedicated Fingerprint Lock Screen (Reference Image 2 Row 2, 5th Phone)
  if (activeSubScreen == BiometricDetailSubScreen.FINGERPRINT) {
    FingerprintLockDetailScreen(
      authMethod = authMethod,
      isBiometricEnabled = isBiometricEnabled,
      hardwareStatus = hardwareStatus,
      biometricAuthState = biometricAuthState,
      feedbackBanner = biometricFeedbackBanner,
      onToggleBiometric = { wantEnabled ->
        if (authMethod == AuthMethod.NONE) {
          biometricFeedbackBanner = "Configure a master PIN, Password, or Pattern first."
        } else {
          biometricRepository.setBiometricEnabled(wantEnabled)
        }
      },
      onTouchToScan = {
        triggerRealBiometricPrompt("Fingerprint Lock", "Touch fingerprint sensor to verify")
      },
      onNavigateBack = { activeSubScreen = BiometricDetailSubScreen.NONE }
    )
    return
  }

  // Dedicated Face Unlock Screen (Reference Image 2 Row 2, 6th Phone)
  if (activeSubScreen == BiometricDetailSubScreen.FACE) {
    FaceUnlockDetailScreen(
      authMethod = authMethod,
      isBiometricEnabled = isBiometricEnabled,
      hardwareStatus = hardwareStatus,
      biometricAuthState = biometricAuthState,
      feedbackBanner = biometricFeedbackBanner,
      onToggleBiometric = { wantEnabled ->
        if (authMethod == AuthMethod.NONE) {
          biometricFeedbackBanner = "Configure a master PIN, Password, or Pattern first."
        } else {
          biometricRepository.setBiometricEnabled(wantEnabled)
        }
      },
      onScanFace = {
        triggerRealBiometricPrompt("Face Unlock", "Verify with Android Biometric Face / Sensor")
      },
      onNavigateBack = { activeSubScreen = BiometricDetailSubScreen.NONE }
    )
    return
  }

  if (showRemoveDialog) {
    AlertDialog(
      onDismissRequest = { showRemoveDialog = false },
      title = {
        Text(
          text = stringResource(R.string.dialog_remove_auth_title),
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Text(
          text = stringResource(R.string.dialog_remove_auth_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = tokens.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showRemoveDialog = false
            authRepository.removeCredential()
          },
          modifier = Modifier.testTag("btn_confirm_remove_auth")
        ) {
          Text(
            text = stringResource(R.string.dialog_remove_auth_confirm),
            color = StatusAlert
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showRemoveDialog = false }) {
          Text(
            text = stringResource(R.string.dialog_remove_auth_cancel),
            color = tokens.textSecondary
          )
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(16.dp)
    )
  }

  if (showPinFullScreenPreview) {
    androidx.compose.ui.window.Dialog(
      onDismissRequest = { showPinFullScreenPreview = false },
      properties = androidx.compose.ui.window.DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
      )
    ) {
      val accent = Color(selectedPinStyle.accentColorHex)
      val secondary = Color(selectedPinStyle.secondaryAccentHex)
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(com.example.ui.components.getPinStudioSurfaceBrush(selectedPinStyle))
          .padding(horizontal = 20.dp, vertical = 28.dp)
          .testTag("dialog_lock_types_pin_fullscreen_preview")
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = selectedPinStyle.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
              )
              Text(
                text = selectedPinStyle.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF93C5FD),
                modifier = Modifier.fillMaxWidth(0.76f)
              )
            }
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF0E1738))
                .border(1.dp, accent, RoundedCornerShape(50))
                .clickable { showPinFullScreenPreview = false }
                .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
              Text(
                text = "Close",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }
          }

          com.example.ui.components.Realistic3DLockHeroStage(
            style = selectedPinStyle,
            enteredPin = previewDemoPin,
            expectedPinLength = 4,
            lastPressedDigit = previewDemoPin.lastOrNull()?.toString(),
            isSuccess = false,
            appLabel = "Enter PIN",
            stageHeight = 180.dp,
            onCycleStyle = {
              val all = com.example.ui.components.Pin3DStyle.imageStudio10Styles
              val idx = all.indexOf(selectedPinStyle).let { if (it < 0) 0 else it }
              selectedPinStyle = all[(idx + 1) % all.size]
            }
          )

          com.example.ui.components.Realistic3DPinKeypad(
            style = selectedPinStyle,
            onDigitPress = { d ->
              previewDemoPin = if (previewDemoPin.length >= 4) d else previewDemoPin + d
            },
            onBackspace = {
              if (previewDemoPin.isNotEmpty()) previewDemoPin = previewDemoPin.dropLast(1)
            },
            onClear = { previewDemoPin = "" }
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF131E48))
                .border(1.2.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(50))
                .clickable {
                  selectedPinStyle = com.example.ui.components.Pin3DStyle.NEON_GLASS_3D
                  appLockRepository.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
                  pinStyleFeedback = "Reset to 1. Glass Neon Style"
                  showPinFullScreenPreview = false
                },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Reset to Default",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(accent, Color(0xFF7C3AED), secondary)))
                .border(1.2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(50))
                .clickable {
                  appLockRepository.setGlobalPin3DStyle(selectedPinStyle)
                  pinStyleFeedback = "Applied ${selectedPinStyle.title}"
                  showPinFullScreenPreview = false
                },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Apply Style",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
              )
            }
          }
        }
      }
    }
  }

  CosmicGlassBackground {
    Scaffold(
      bottomBar = {
        if (onNavigateToTab != null) {
          CyberBottomNavigationBar(
            currentRoute = Screen.AuthSettings.route,
            onNavigateToTab = onNavigateToTab
          )
        }
      },
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Lock Types & Styles",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_auth_settings")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = tokens.textPrimary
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
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        item { Spacer(modifier = Modifier.height(2.dp)) }

        // =========================================================================
        // 1. THE 5 LOCK TYPES & STYLES CARDS (Reference Image 1 & 2)
        //    1. PIN Lock - 10 Stunning Styles
        //    2. Pattern Lock - Beautiful Patterns
        //    3. Password Lock - Secure & Stylish
        //    4. Fingerprint Lock - Biometric Security
        //    5. Face Unlock - Smart & Modern
        // =========================================================================
        item {
          LockTypeGlassCard(
            title = "PIN Lock",
            subtitle = "${Pin3DStyle.imageStudio10Styles.size} Stunning Styles",
            icon = Icons.Default.Dialpad,
            iconGradient = listOf(Color(0xFF00E5FF), Color(0xFF2563EB)),
            cardGradient = listOf(
              Color(0xFF1B266B).copy(alpha = 0.66f),
              Color(0xFF3E1C7D).copy(alpha = 0.64f)
            ),
            isCurrent = authMethod == AuthMethod.PIN && activeAdvancedLockType == null,
            secondaryActionLabel = "${Pin3DStyle.imageStudio10Styles.size} Styles",
            onSecondaryActionClick = onNavigateToPin3DStudio,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectSpecificMethod(AuthMethod.PIN)
            },
            testTag = "tile_protocol_pin"
          )
        }

        item {
          LockTypeGlassCard(
            title = "Pattern Lock",
            subtitle = "Beautiful Patterns",
            icon = Icons.Default.GridOn,
            iconGradient = listOf(Color(0xFF38BDF8), Color(0xFFA855F7)),
            cardGradient = listOf(
              Color(0xFF16225A).copy(alpha = 0.66f),
              Color(0xFF2B1964).copy(alpha = 0.64f)
            ),
            isCurrent = authMethod == AuthMethod.PATTERN && activeAdvancedLockType == null,
            secondaryActionLabel = "Styles",
            onSecondaryActionClick = onNavigateToPin3DStudio,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectSpecificMethod(AuthMethod.PATTERN)
            },
            testTag = "tile_protocol_pattern"
          )
        }

        item {
          LockTypeGlassCard(
            title = "Password Lock",
            subtitle = "Secure & Stylish",
            icon = Icons.Default.Build,
            iconGradient = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
            cardGradient = listOf(
              Color(0xFF132052).copy(alpha = 0.66f),
              Color(0xFF24185C).copy(alpha = 0.64f)
            ),
            isCurrent = authMethod == AuthMethod.PASSWORD && activeAdvancedLockType == null,
            secondaryActionLabel = "Styles",
            onSecondaryActionClick = onNavigateToPin3DStudio,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectSpecificMethod(AuthMethod.PASSWORD)
            },
            testTag = "tile_protocol_password"
          )
        }

        item {
          LockTypeGlassCard(
            title = "Fingerprint Lock",
            subtitle = "Biometric Security",
            icon = Icons.Default.Fingerprint,
            iconGradient = listOf(Color(0xFF2563EB), Color(0xFF00E5FF)),
            cardGradient = listOf(
              Color(0xFF162460).copy(alpha = 0.66f),
              Color(0xFF2A1B6A).copy(alpha = 0.64f)
            ),
            isCurrent = isBiometricEnabled && hardwareStatus == BiometricHardwareStatus.AVAILABLE,
            onClick = { activeSubScreen = BiometricDetailSubScreen.FINGERPRINT },
            testTag = "tile_protocol_fingerprint"
          )
        }

        item {
          LockTypeGlassCard(
            title = "Face Unlock",
            subtitle = "Smart & Modern",
            icon = Icons.Default.Face,
            iconGradient = listOf(Color(0xFF00E5FF), Color(0xFF6366F1)),
            cardGradient = listOf(
              Color(0xFF122156).copy(alpha = 0.66f),
              Color(0xFF1B2E70).copy(alpha = 0.64f)
            ),
            isCurrent = isBiometricEnabled && hardwareStatus == BiometricHardwareStatus.AVAILABLE,
            onClick = { activeSubScreen = BiometricDetailSubScreen.FACE },
            testTag = "tile_protocol_face"
          )
        }

        // =========================================================================
        // 1B. ALL 12 ADVANCED & NEXT-GEN LOCK TYPES
        // =========================================================================
        item {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(
                text = "12 ADVANCED LOCK TYPES (NEW)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFFFFDF73),
                modifier = Modifier.testTag("header_12_advanced_lock_types")
              )
              Text(
                text = if (activeAdvancedLockType != null) {
                  "Active Lock Type: ${activeAdvancedLockType!!.title}"
                } else {
                  "Time Lock, Gesture, Knock Code, Safe Dial, Volume, Color, Tilt, Touch-Point, Math, 2FA, Slider & Disguise"
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF93C5FD)
              )
            }
            if (activeAdvancedLockType != null) {
              CyberBadge(
                text = "STANDARD MODE",
                color = Color(0xFF38BDF8),
                showDot = false,
                modifier = Modifier
                  .clickable { advancedLockRepo.clearActiveAdvancedLockType() }
                  .testTag("btn_clear_advanced_lock_type")
              )
            }
          }
        }

        val all12AdvancedTypes = com.example.ui.components.AdvancedLockType.entries
        items(all12AdvancedTypes.size) { index ->
          val advType = all12AdvancedTypes[index]
          val isAdvActive = activeAdvancedLockType == advType
          val hint = remember(advType, activeAdvancedLockType) {
            advancedLockRepo.getSecretHintDisplay(advType)
          }
          com.example.ui.components.AdvancedLockTypeCard(
            lockType = advType,
            isActive = isAdvActive,
            secretHint = hint,
            onConfigureAndActivate = { selectedAdvancedLockForModal = advType },
            onQuickActivateDefault = {
              advancedLockRepo.setActiveAdvancedLockType(advType, ensureMasterArmed = true)
              pinStyleFeedback = "Activated ${advType.title}"
            }
          )
        }

        // =========================================================================
        // 2. PIN LOCK STYLE CUSTOMIZATION SECTION (10 Reference Styles + Preview/Apply/Reset)
        // =========================================================================
        item {
          CyberCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onNavigateToPin3DStudio,
            testTag = "btn_open_pin_3d_studio"
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(
                        Brush.linearGradient(
                          listOf(Color(0xFF00E5FF), Color(0xFFEC4899))
                        )
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Palette,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(14.dp))
                  Column {
                    Text(
                      text = "PIN Lock Styles (${Pin3DStyle.imageStudio10Styles.size} Premium Styles)",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                      color = tokens.textPrimary
                    )
                    Text(
                      text = "Active: ${globalPinStyle.title}",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFF00E5FF)
                    )
                  }
                }
                CyberBadge(
                  text = "OPEN STUDIO",
                  color = tokens.primary,
                  showDot = false
                )
              }

              if (pinStyleFeedback != null) {
                Text(
                  text = pinStyleFeedback!!,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = StatusArmed
                )
              }

              // Preview / Apply / Reset action bar inside Lock Types & Styles
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF14204B))
                    .border(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.75f), RoundedCornerShape(50))
                    .clickable { showPinFullScreenPreview = true },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                  )
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                      Brush.horizontalGradient(
                        listOf(Color(0xFF00E5FF), Color(0xFF6366F1), Color(0xFFEC4899))
                      )
                    )
                    .border(1.2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(50))
                    .clickable {
                      appLockRepository.setGlobalPin3DStyle(selectedPinStyle)
                      pinStyleFeedback = "Applied ${selectedPinStyle.title}"
                    },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Apply",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                  )
                }

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF10183A))
                    .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.65f), RoundedCornerShape(50))
                    .clickable {
                      selectedPinStyle = com.example.ui.components.Pin3DStyle.NEON_GLASS_3D
                      appLockRepository.setGlobalPin3DStyle(com.example.ui.components.Pin3DStyle.NEON_GLASS_3D)
                      pinStyleFeedback = "Reset to 1. Glass Neon Style"
                    },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFCBD5E1)
                  )
                }
              }
            }
          }
        }

        // 10 PIN Lock Style Preview Cards Grid inside Lock Types & Styles
        val pinStylePairs = com.example.ui.components.Pin3DStyle.imageStudio10Styles.chunked(2)
        items(pinStylePairs.size) { rowIdx ->
          val pair = pinStylePairs[rowIdx]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            pair.forEach { styleOption ->
              val isSelected = selectedPinStyle == styleOption
              val isApplied = globalPinStyle == styleOption
              Box(modifier = Modifier.weight(1f)) {
                com.example.ui.components.Mini3DPinPhonePreviewCard(
                  style = styleOption,
                  isSelected = isSelected,
                  isActiveForTarget = isApplied,
                  onClick = {
                    selectedPinStyle = styleOption
                    appLockRepository.setGlobalPin3DStyle(styleOption)
                    pinStyleFeedback = "Applied ${styleOption.title}"
                  },
                  modifier = Modifier.fillMaxWidth()
                )
              }
            }
          }
        }

        // =========================================================================
        // 3. CURRENT MASTER CREDENTIAL STATUS & ACTIONS (Preserves all test tags)
        // =========================================================================
        item {
          val isConfigured = authMethod != AuthMethod.NONE
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                CyberBadge(
                  text = if (isConfigured) stringResource(R.string.auth_configured_status) else stringResource(R.string.auth_not_configured_status),
                  color = if (isConfigured) StatusArmed else StatusUnarmed,
                  showDot = true
                )
                Text(
                  text = "MASTER CREDENTIAL",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textMuted
                )
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isConfigured) StatusArmed.copy(alpha = 0.16f) else StatusUnarmed.copy(alpha = 0.16f))
                    .border(1.dp, if (isConfigured) StatusArmed else StatusUnarmed, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (isConfigured) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = if (isConfigured) StatusArmed else StatusUnarmed,
                    modifier = Modifier.size(24.dp)
                  )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                  Text(
                    text = when {
                      activeAdvancedLockType != null -> activeAdvancedLockType!!.title
                      isConfigured -> authMethod.displayName
                      else -> "No Lock Configured"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.textPrimary
                  )
                  Text(
                    text = when {
                      activeAdvancedLockType != null ->
                        "Secret: ${advancedLockRepo.getSecretHintDisplay(activeAdvancedLockType!!)} (Backup: ${authMethod.displayName})"
                      isConfigured ->
                        "Cryptographically salted PBKDF2 hash stored locally"
                      else ->
                        "Select PIN, Pattern, Password, or any of the 12 Advanced Lock Types"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              if (!isConfigured) {
                CyberButton(
                  text = stringResource(R.string.btn_setup_auth),
                  icon = Icons.Default.Security,
                  onClick = onNavigateToChooseMethod,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_setup_auth_method"
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  CyberButton(
                    text = stringResource(R.string.btn_test_auth),
                    icon = Icons.Default.CheckCircle,
                    onClick = { onNavigateToVerify(VerifyPurpose.TEST_UNLOCK) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_test_auth_verification"
                  )
                  CyberButton(
                    text = stringResource(R.string.btn_change_auth),
                    icon = Icons.Default.Edit,
                    onClick = { onNavigateToVerify(VerifyPurpose.CHANGE_METHOD) },
                    outlined = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_change_auth_method"
                  )
                  CyberButton(
                    text = stringResource(R.string.btn_remove_auth),
                    icon = Icons.Default.Delete,
                    onClick = {
                      if (requireAuthForSettings && !settingsProtection.isSessionActive()) {
                        onNavigateToVerify(VerifyPurpose.SETTINGS_PROTECTION)
                      } else {
                        showRemoveDialog = true
                      }
                    },
                    outlined = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "btn_remove_auth_method"
                  )
                }
              }
            }
          }
        }

        // =========================================================================
        // 4. SYSTEM BIOMETRIC DIAGNOSTICS & SWITCH CARD (Preserves all test tags)
        // =========================================================================
        item {
          val isMasterConfigured = authMethod != AuthMethod.NONE
          val isHardwareReady = hardwareStatus == BiometricHardwareStatus.AVAILABLE

          val visualBadgeText = when {
            biometricAuthState is BiometricAuthState.TemporarilyLockedOut -> "TEMP LOCKOUT"
            biometricAuthState is BiometricAuthState.PermanentlyLockedOut -> "LOCKED OUT"
            biometricAuthState is BiometricAuthState.Success -> "AUTH SUCCESS"
            biometricAuthState is BiometricAuthState.Failed -> "AUTH FAILED"
            !isHardwareReady -> hardwareStatus.badgeLabel
            !isBiometricEnabled -> "DISABLED BY USER"
            else -> "AVAILABLE & ARMED"
          }

          val visualBadgeColor = when {
            biometricAuthState is BiometricAuthState.TemporarilyLockedOut ||
              biometricAuthState is BiometricAuthState.PermanentlyLockedOut ||
              biometricAuthState is BiometricAuthState.Failed -> StatusAlert
            biometricAuthState is BiometricAuthState.Success -> StatusArmed
            !isHardwareReady -> StatusUnarmed
            isBiometricEnabled -> StatusArmed
            else -> tokens.primary
          }

          CyberCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_biometric_settings")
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
                      .size(42.dp)
                      .clip(CircleShape)
                      .background(visualBadgeColor.copy(alpha = 0.15f))
                      .border(1.dp, visualBadgeColor, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Fingerprint,
                      contentDescription = "Biometric Sensor Status",
                      tint = visualBadgeColor,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "System Biometric Unlock",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = tokens.textPrimary
                    )
                    Text(
                      text = hardwareStatus.title,
                      style = MaterialTheme.typography.bodySmall,
                      color = tokens.textSecondary
                    )
                  }
                }

                CyberBadge(
                  text = visualBadgeText,
                  color = visualBadgeColor,
                  showDot = isBiometricEnabled && isHardwareReady
                )
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(tokens.surfaceVariant.copy(alpha = 0.7f))
                  .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(12.dp))
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "HARDWARE SENSOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                  )
                  Text(
                    text = if (hardwareStatus.isHardwarePresent) "Supported" else "Not Present",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hardwareStatus.isHardwarePresent) StatusArmed else StatusUnarmed,
                    modifier = Modifier.testTag("biometric_hardware_status_text")
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "OS ENROLLMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                  )
                  Text(
                    text = if (hardwareStatus.isEnrolled) "Enrolled" else "Not Enrolled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (hardwareStatus.isEnrolled) StatusArmed else StatusUnarmed,
                    modifier = Modifier.testTag("biometric_enrollment_status_text")
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Enable Biometric Unlock",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = if (!isMasterConfigured) {
                      "Configure a master PIN, Password, or Pattern first"
                    } else if (!isHardwareReady) {
                      hardwareStatus.explanation
                    } else {
                      "Allow official Android Fingerprint & Face prompt for app unlock"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Switch(
                  checked = isBiometricEnabled,
                  onCheckedChange = { wantEnabled ->
                    if (!isMasterConfigured) {
                      soundEngine.playClick(view)
                      biometricFeedbackBanner = "Configure a master PIN, Password, or Pattern before enabling Biometric Unlock."
                      return@Switch
                    }
                    if (requireAuthForSettings && !isSessionUnlocked && !settingsProtection.isSessionActive()) {
                      soundEngine.playClick(view)
                      onNavigateToVerify(VerifyPurpose.SETTINGS_PROTECTION)
                      return@Switch
                    }
                    soundEngine.playToggle(view, wantEnabled)
                    val updated = biometricRepository.setBiometricEnabled(wantEnabled)
                    if (!updated && wantEnabled) {
                      biometricFeedbackBanner = hardwareStatus.explanation
                    } else {
                      biometricFeedbackBanner = if (wantEnabled) {
                        "Biometric Unlock enabled. Official Android BiometricPrompt is now active."
                      } else {
                        "Biometric Unlock disabled. Master credential required."
                      }
                    }
                  },
                  enabled = isMasterConfigured && (isHardwareReady || isBiometricEnabled),
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = tokens.primary,
                    checkedTrackColor = tokens.primary.copy(alpha = 0.45f)
                  ),
                  modifier = Modifier
                    .semantics { contentDescription = "Toggle Biometric Unlock" }
                    .testTag("switch_biometric_unlock")
                )
              }

              if (!isHardwareReady) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StatusUnarmed.copy(alpha = 0.12f))
                    .border(1.dp, StatusUnarmed.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = StatusUnarmed,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = hardwareStatus.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textPrimary,
                    modifier = Modifier.testTag("biometric_unavailable_explanation")
                  )
                }
              }

              val stateBannerMessage = when (val st = biometricAuthState) {
                is BiometricAuthState.Success -> "Biometric verified by Android OS. Instant unlock authorized."
                is BiometricAuthState.Failed -> st.message
                is BiometricAuthState.Cancelled -> st.message
                is BiometricAuthState.TemporarilyLockedOut -> st.message
                is BiometricAuthState.PermanentlyLockedOut -> st.message
                is BiometricAuthState.Unavailable -> st.message
                else -> biometricFeedbackBanner
              }

              if (stateBannerMessage != null) {
                val isAlertState = biometricAuthState is BiometricAuthState.Failed ||
                  biometricAuthState is BiometricAuthState.TemporarilyLockedOut ||
                  biometricAuthState is BiometricAuthState.PermanentlyLockedOut
                val bannerColor = when {
                  biometricAuthState is BiometricAuthState.Success -> StatusArmed
                  isAlertState -> StatusAlert
                  else -> tokens.primary
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(bannerColor.copy(alpha = 0.12f))
                    .border(1.dp, bannerColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = if (isAlertState) Icons.Default.ErrorOutline else Icons.Default.Info,
                    contentDescription = null,
                    tint = bannerColor,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = stateBannerMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textPrimary,
                    modifier = Modifier.testTag("biometric_callback_status_text")
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              CyberButton(
                text = "Test Biometric Authentication",
                icon = Icons.Default.Fingerprint,
                onClick = {
                  triggerRealBiometricPrompt(
                    "Test Biometric Unlock",
                    "Verify Fingerprint or Face Sensor"
                  )
                },
                enabled = isMasterConfigured && isHardwareReady && isBiometricEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_test_biometric_prompt"
              )
            }
          }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

@Composable
private fun LockTypeGlassCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconGradient: List<Color>,
  cardGradient: List<Color>,
  isCurrent: Boolean,
  secondaryActionLabel: String? = null,
  onSecondaryActionClick: (() -> Unit)? = null,
  onClick: () -> Unit,
  testTag: String
) {
  val shape = RoundedCornerShape(20.dp)
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag)
      .clip(shape)
      .background(Brush.horizontalGradient(cardGradient))
      .border(
        width = if (isCurrent) 1.8.dp else 1.2.dp,
        brush = Brush.horizontalGradient(
          if (isCurrent) {
            listOf(Color(0xFF22C55E), Color(0xFF00E5FF), Color(0xFFA855F7))
          } else {
            listOf(
              iconGradient.first().copy(alpha = 0.75f),
              iconGradient.last().copy(alpha = 0.55f)
            )
          }
        ),
        shape = shape
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 15.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(iconGradient))
            .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
            if (isCurrent) {
              Spacer(modifier = Modifier.width(8.dp))
              CyberBadge(
                text = "ACTIVE",
                color = Color(0xFF22C55E),
                showDot = true
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFD8E4FF)
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (secondaryActionLabel != null && onSecondaryActionClick != null) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(Color.White.copy(alpha = 0.14f))
              .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.65f), RoundedCornerShape(50))
              .clickable(onClick = onSecondaryActionClick)
              .padding(horizontal = 10.dp, vertical = 5.dp)
          ) {
            Text(
              text = secondaryActionLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color(0xFF00E5FF)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}

// ============================================================================
// H. FINGERPRINT LOCK SCREEN (Reference Image 2 Row 2, 5th Phone)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FingerprintLockDetailScreen(
  authMethod: AuthMethod,
  isBiometricEnabled: Boolean,
  hardwareStatus: BiometricHardwareStatus,
  biometricAuthState: BiometricAuthState,
  feedbackBanner: String?,
  onToggleBiometric: (Boolean) -> Unit,
  onTouchToScan: () -> Unit,
  onNavigateBack: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val isMasterConfigured = authMethod != AuthMethod.NONE
  val isHardwareReady = hardwareStatus == BiometricHardwareStatus.AVAILABLE

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Fingerprint Lock",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(onClick = {
              soundEngine.playClick(view)
              onNavigateBack()
            }) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = tokens.textPrimary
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
          .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Photorealistic 3D Neon Cyan & Magenta Concentric Fingerprint Scanner (Reference Image 2)
        Box(
          modifier = Modifier
            .size(265.dp)
            .clip(CircleShape)
            .clickable(onClick = onTouchToScan),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  Color(0xFF00E5FF).copy(alpha = 0.32f),
                  Color(0xFFEC4899).copy(alpha = 0.18f),
                  Color.Transparent
                )
              ),
              radius = size.minDimension * 0.52f,
              center = Offset(size.width / 2f, size.height / 2f)
            )
          }
          Image(
            painter = painterResource(id = R.drawable.hero_fingerprint_3d),
            contentDescription = "Fingerprint Scanner",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(250.dp)
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "Touch to Scan",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = tokens.textPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Use your fingerprint\nto unlock",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary,
            textAlign = TextAlign.Center
          )
        }

        // Real Device Biometric Controls Card
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Fingerprint Unlock",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = tokens.textPrimary
                )
                Text(
                  text = if (!isMasterConfigured) {
                    "Set PIN, Pattern, or Password first"
                  } else {
                    hardwareStatus.title
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
              Switch(
                checked = isBiometricEnabled,
                onCheckedChange = { want ->
                  soundEngine.playToggle(view, want)
                  onToggleBiometric(want)
                },
                enabled = isMasterConfigured && (isHardwareReady || isBiometricEnabled),
                colors = SwitchDefaults.colors(
                  checkedThumbColor = tokens.primary,
                  checkedTrackColor = tokens.primary.copy(alpha = 0.45f)
                )
              )
            }

            if (feedbackBanner != null || biometricAuthState !is BiometricAuthState.Idle) {
              Spacer(modifier = Modifier.height(8.dp))
              val msg = when (val st = biometricAuthState) {
                is BiometricAuthState.Success -> "Fingerprint verified by Android OS."
                is BiometricAuthState.Failed -> st.message
                is BiometricAuthState.Cancelled -> st.message
                is BiometricAuthState.TemporarilyLockedOut -> st.message
                is BiometricAuthState.PermanentlyLockedOut -> st.message
                is BiometricAuthState.Unavailable -> st.message
                else -> feedbackBanner ?: ""
              }
              if (msg.isNotEmpty()) {
                Text(
                  text = msg,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (biometricAuthState is BiometricAuthState.Success) StatusArmed else tokens.primary
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            CyberButton(
              text = "Scan Fingerprint Now",
              icon = Icons.Default.Fingerprint,
              onClick = onTouchToScan,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

// ============================================================================
// I. FACE UNLOCK SCREEN (Reference Image 2 Row 2, 6th Phone)
// ============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FaceUnlockDetailScreen(
  authMethod: AuthMethod,
  isBiometricEnabled: Boolean,
  hardwareStatus: BiometricHardwareStatus,
  biometricAuthState: BiometricAuthState,
  feedbackBanner: String?,
  onToggleBiometric: (Boolean) -> Unit,
  onScanFace: () -> Unit,
  onNavigateBack: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val isMasterConfigured = authMethod != AuthMethod.NONE
  val isHardwareReady = hardwareStatus == BiometricHardwareStatus.AVAILABLE

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Face Unlock",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(onClick = {
              soundEngine.playClick(view)
              onNavigateBack()
            }) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = tokens.textPrimary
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
          .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Glowing Cyan Corner Frame + Wireframe Mesh Face Illustration (Reference Image 2)
        Box(
          modifier = Modifier
            .size(250.dp)
            .clickable(onClick = onScanFace),
          contentAlignment = Alignment.Center
        ) {
          FaceWireframeScannerCanvas(modifier = Modifier.fillMaxSize())
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "Look at the Camera",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = tokens.textPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Align your face\nfor unlock",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.textSecondary,
            textAlign = TextAlign.Center
          )
        }

        // Real Device Biometric Integration Card (Never fakes Face Auth)
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Android Biometric Face / Sensor",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = tokens.textPrimary
                )
                Text(
                  text = if (!isMasterConfigured) {
                    "Configure master PIN, Pattern, or Password first"
                  } else {
                    hardwareStatus.title
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
              Switch(
                checked = isBiometricEnabled,
                onCheckedChange = { want ->
                  soundEngine.playToggle(view, want)
                  onToggleBiometric(want)
                },
                enabled = isMasterConfigured && (isHardwareReady || isBiometricEnabled),
                colors = SwitchDefaults.colors(
                  checkedThumbColor = tokens.primary,
                  checkedTrackColor = tokens.primary.copy(alpha = 0.45f)
                )
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            CyberButton(
              text = "Verify with System Biometric",
              icon = Icons.Default.Face,
              onClick = onScanFace,
              modifier = Modifier.fillMaxWidth()
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun FaceWireframeScannerCanvas(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color(0xFF00E5FF).copy(alpha = 0.30f),
            Color(0xFF3B82F6).copy(alpha = 0.16f),
            Color.Transparent
          )
        ),
        radius = size.minDimension * 0.52f,
        center = Offset(size.width / 2f, size.height / 2f)
      )
    }
    Image(
      painter = painterResource(id = R.drawable.hero_face_unlock_3d),
      contentDescription = "Face Unlock Scanner",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize()
    )
  }
}
