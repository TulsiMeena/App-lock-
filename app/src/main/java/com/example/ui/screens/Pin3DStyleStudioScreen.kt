package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLockRepository
import com.example.data.AuthRepository
import com.example.data.model.AppInfo
import com.example.data.model.AuthMethod
import com.example.ui.AppLockInterceptActivity
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.LivePinBackgroundAnimationLayer
import com.example.ui.components.Mini3DPinPhonePreviewCard
import com.example.ui.components.Pin3DStyle
import com.example.ui.components.PinStyleCategory
import com.example.ui.components.Realistic3DLockHeroStage
import com.example.ui.components.Realistic3DPasswordVaultBox
import com.example.ui.components.Realistic3DPatternGrid
import com.example.ui.components.Realistic3DPinKeypad
import com.example.ui.components.drawPinStudioBackgroundArchitecture
import com.example.ui.components.getPinStudioSurfaceBrush
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pin3DStyleStudioScreen(
  onNavigateBack: () -> Unit,
  onNavigateToAppSelection: () -> Unit = {},
  onNavigateToPinSetup: () -> Unit = {},
  onNavigateToPatternStudio: () -> Unit = {},
  onNavigateToPasswordStudio: () -> Unit = {},
  initialLockMode: AuthMethod = AuthMethod.PIN,
  reducedMotion: Boolean = false
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val appLockRepo = remember { AppLockRepository.getInstance(context) }
  val authRepo = remember { AuthRepository.getInstance(context) }

  val globalStyle by appLockRepo.globalPin3DStyle.collectAsStateWithLifecycle()
  val perAppStyles by appLockRepo.perAppPin3DStyles.collectAsStateWithLifecycle()
  val selectedPackages by appLockRepo.selectedPackages.collectAsStateWithLifecycle()
  val authMethod by authRepo.authMethod.collectAsStateWithLifecycle()
  val expectedPinLength = remember(authMethod) { authRepo.getConfiguredPinLength() }

  var selectedLockMode by remember(initialLockMode) {
    mutableStateOf(
      if (initialLockMode == AuthMethod.NONE) AuthMethod.PIN else initialLockMode
    )
  }

  var previewStyle by remember { mutableStateOf(globalStyle) }
  var previewPin by remember { mutableStateOf("1") }
  var lastPressedDigit by remember { mutableStateOf<String?>("1") }
  val previewPatternNodes = remember { mutableStateListOf(0, 1, 4, 7, 8) }
  var previewPassword by remember { mutableStateOf("Vault#3D") }
  var previewPasswordVisible by remember { mutableStateOf(true) }

  var targetPackageForAssignment by remember { mutableStateOf<String?>(null) }
  var selectedCategory by remember { mutableStateOf<PinStyleCategory?>(null) }
  var isFullScreenPreviewOpen by remember { mutableStateOf(false) }
  var feedbackBanner by remember { mutableStateOf<String?>(null) }
  var discoveredApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }

  LaunchedEffect(Unit) {
    discoveredApps = appLockRepo.discoverInstalledApps()
  }

  val protectedAppsList = remember(discoveredApps, selectedPackages) {
    val mapByPkg = discoveredApps.associateBy { it.packageName }
    selectedPackages.map { pkg ->
      mapByPkg[pkg] ?: AppInfo(
        packageName = pkg,
        name = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() },
        icon = null
      )
    }.sortedBy { it.name.lowercase() }
  }

  val cyclePreview3DStyle = {
    val all = Pin3DStyle.imageStudio10Styles
    val currentIdx = all.indexOf(previewStyle).let { if (it < 0) 0 else it }
    previewStyle = all[(currentIdx + 1) % all.size]
  }

  val advLockRepo = remember { com.example.ui.components.AdvancedLockTypeRepository.getInstance(context) }

  val applySelectedStyle = {
    val pkg = targetPackageForAssignment
    // Ensure applying a 3D PIN/Pattern/Password style makes the styled lock screen active immediately
    if (advLockRepo.activeAdvancedLockType.value != null) {
      advLockRepo.setActiveAdvancedLockType(null)
    }
    if (pkg == null) {
      appLockRepo.setGlobalPin3DStyle(previewStyle)
      feedbackBanner = "${previewStyle.studioCardLabel} applied for All Locked Apps"
    } else {
      appLockRepo.setAppPin3DStyle(pkg, previewStyle)
      val appName = protectedAppsList.find { it.packageName == pkg }?.name ?: pkg
      feedbackBanner = "${previewStyle.studioCardLabel} applied for $appName"
    }
  }

  if (isFullScreenPreviewOpen) {
    Dialog(
      onDismissRequest = { isFullScreenPreviewOpen = false },
      properties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
      )
    ) {
      val accentColor = Color(previewStyle.accentColorHex)
      val secondaryAccent = Color(previewStyle.secondaryAccentHex)
      val surfaceTextColor = if (previewStyle.isLightSurface) Color(0xFF121824) else Color.White
      val targetLabel = if (targetPackageForAssignment == null) {
        "Global Lock"
      } else {
        protectedAppsList.find { it.packageName == targetPackageForAssignment }?.name ?: targetPackageForAssignment!!
      }

      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(getPinStudioSurfaceBrush(previewStyle))
          .drawBehind { drawPinStudioBackgroundArchitecture(previewStyle) }
          .testTag("dialog_fullscreen_3d_preview")
      ) {
        LivePinBackgroundAnimationLayer(
          style = previewStyle,
          enteredPinLength = previewPin.length,
          lastPressedDigit = lastPressedDigit,
          reducedMotion = reducedMotion
        )
        Column(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 18.dp),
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
                text = previewStyle.studioCardLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 0.8.sp
                ),
                color = surfaceTextColor
              )
              Text(
                text = "${selectedLockMode.displayName} • $targetLabel",
                style = MaterialTheme.typography.labelSmall,
                color = surfaceTextColor.copy(alpha = 0.72f)
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF0E1320).copy(alpha = 0.72f))
                .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                .clickable { isFullScreenPreviewOpen = false }
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("btn_close_fullscreen_3d_preview")
            ) {
              Text(
                text = "Close",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }
          }

          Realistic3DLockHeroStage(
            style = previewStyle,
            enteredPin = when (selectedLockMode) {
              AuthMethod.PIN -> previewPin
              AuthMethod.PATTERN -> "*".repeat(previewPatternNodes.size.coerceAtMost(4))
              AuthMethod.PASSWORD -> "*".repeat(previewPassword.length.coerceAtMost(4))
              else -> previewPin
            },
            expectedPinLength = expectedPinLength,
            lastPressedDigit = lastPressedDigit,
            isSuccess = false,
            reducedMotion = reducedMotion,
            appLabel = when (selectedLockMode) {
              AuthMethod.PIN -> "Enter PIN"
              AuthMethod.PATTERN -> "Draw Pattern"
              AuthMethod.PASSWORD -> "Enter Password"
              else -> "Enter PIN"
            },
            stageHeight = 180.dp,
            onCycleStyle = cyclePreview3DStyle
          )

          when (selectedLockMode) {
            AuthMethod.PIN -> {
              Realistic3DPinKeypad(
                style = previewStyle,
                onDigitPress = { digit ->
                  lastPressedDigit = digit
                  previewPin = if (previewPin.length >= expectedPinLength) digit else previewPin + digit
                },
                onBackspace = {
                  if (previewPin.isNotEmpty()) previewPin = previewPin.dropLast(1)
                },
                onClear = { previewPin = "" }
              )
            }
            AuthMethod.PATTERN -> {
              Realistic3DPatternGrid(
                style = previewStyle,
                selectedNodes = previewPatternNodes,
                onPatternChanged = { nodes ->
                  previewPatternNodes.clear()
                  previewPatternNodes.addAll(nodes)
                },
                onPatternComplete = {},
                gridSize = 264.dp
              )
            }
            AuthMethod.PASSWORD -> {
              Realistic3DPasswordVaultBox(
                style = previewStyle,
                enteredPassword = previewPassword,
                onPasswordChange = { if (it.length <= 24) previewPassword = it },
                passwordVisible = previewPasswordVisible,
                onTogglePasswordVisibility = { previewPasswordVisible = !previewPasswordVisible },
                onSubmit = {},
                inputTestTag = "fullscreen_password_3d_input",
                submitButtonTestTag = "fullscreen_password_3d_submit",
                submitButtonLabel = "UNLOCK VAULT"
              )
            }
            else -> {}
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  Brush.horizontalGradient(
                    listOf(Color(0xFF00E5FF), Color(0xFFA855F7), Color(0xFFEC4899))
                  )
                )
                .border(
                  width = 1.6.dp,
                  brush = Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryAccent)),
                  shape = RoundedCornerShape(50)
                )
                .clickable {
                  applySelectedStyle()
                  isFullScreenPreviewOpen = false
                }
                .testTag("btn_apply_fullscreen_3d_style"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "APPLY STYLE",
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 1.5.sp
                ),
                color = Color.White
              )
            }

            Text(
              text = "RESET TO DEFAULT",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
              ),
              color = surfaceTextColor.copy(alpha = 0.8f),
              modifier = Modifier
                .clickable {
                  previewStyle = Pin3DStyle.NEON_GLASS_3D
                  appLockRepo.setGlobalPin3DStyle(Pin3DStyle.NEON_GLASS_3D)
                  feedbackBanner = "Reset to 1. Glass Neon Style"
                  isFullScreenPreviewOpen = false
                }
                .padding(vertical = 4.dp)
                .testTag("btn_reset_fullscreen_3d_style")
            )
          }
        }
      }
    }
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "PIN Lock Styles",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.ExtraBold
                ),
                color = tokens.textPrimary
              )
              Text(
                text = "PIN DESIGN STUDIO • ${Pin3DStyle.imageStudio10Styles.size} Premium 3D Styles",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_pin_3d_studio")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = tokens.textPrimary
              )
            }
          },
          actions = {
            Box(
              modifier = Modifier
                .padding(end = 12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF141E46))
                .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                .clickable { isFullScreenPreviewOpen = true }
                .padding(horizontal = 14.dp, vertical = 6.dp)
                .testTag("btn_open_fullscreen_3d_preview_top")
            ) {
              Text(
                text = "Preview",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF00E5FF)
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = tokens.textPrimary
          )
        )
      },
      bottomBar = {
        // Reference Image 2 & 3 Bottom Dual Bar: "Preview" (glass button) + "Apply" (gradient pill button)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF111A3D).copy(alpha = 0.96f),
                  Color(0xFF0C122B).copy(alpha = 0.96f)
                )
              )
            )
            .border(
              1.2.dp,
              Brush.horizontalGradient(
                listOf(Color(0xFF00E5FF).copy(alpha = 0.65f), Color(0xFFA855F7).copy(alpha = 0.55f))
              ),
              RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Preview Button
            Box(
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF15204B))
                .border(
                  1.4.dp,
                  Color(0xFF38BDF8).copy(alpha = 0.75f),
                  RoundedCornerShape(50)
                )
                .clickable { isFullScreenPreviewOpen = true }
                .testTag("btn_bottom_preview_3d_style"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Preview",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }

            // Apply Gradient Button
            Box(
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  Brush.horizontalGradient(
                    listOf(Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899))
                  )
                )
                .border(
                  1.4.dp,
                  Color.White.copy(alpha = 0.7f),
                  RoundedCornerShape(50)
                )
                .clickable { applySelectedStyle() }
                .testTag("btn_bottom_apply_3d_style"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Apply",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
              )
            }
          }
        }
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      val primaryAccent = Color(previewStyle.accentColorHex)
      val secondaryAccent = Color(previewStyle.secondaryAccentHex)
      val surfaceTextColor = if (previewStyle.isLightSurface) Color(0xFF121824) else Color.White
      val studioRows = remember(selectedCategory) {
        Pin3DStyle.byCategory(selectedCategory).chunked(2)
      }

      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. UNIFIED LOCK TYPE SWITCHER (PIN | Pattern | Password)
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF0E1534).copy(alpha = 0.9f))
              .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            val modes = listOf(
              AuthMethod.PIN to "PIN Lock",
              AuthMethod.PATTERN to "Pattern Lock",
              AuthMethod.PASSWORD to "Password Lock"
            )
            modes.forEach { (mode, label) ->
              val isSelected = selectedLockMode == mode
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    if (isSelected) {
                      Brush.horizontalGradient(
                        listOf(Color(0xFF00E5FF).copy(alpha = 0.28f), Color(0xFFA855F7).copy(alpha = 0.28f))
                      )
                    } else {
                      Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                  )
                  .border(
                    width = if (isSelected) 1.2.dp else 0.dp,
                    color = if (isSelected) Color(0xFF00E5FF) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                  )
                  .clickable { selectedLockMode = mode }
                  .padding(vertical = 10.dp)
                  .testTag(
                    when (mode) {
                      AuthMethod.PIN -> "tab_studio_mode_pin"
                      AuthMethod.PATTERN -> "btn_goto_pattern_3d_page"
                      AuthMethod.PASSWORD -> "btn_goto_password_3d_page"
                      else -> "tab_studio_mode_other"
                    }
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                  ),
                  color = if (isSelected) Color.White else Color(0xFF94A3B8)
                )
              }
            }
          }
        }

        // 2. TARGET APP PILL BAR
        item {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            item {
              val isGlobalSelected = targetPackageForAssignment == null
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .background(if (isGlobalSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF101736))
                  .border(
                    width = 1.dp,
                    color = if (isGlobalSelected) Color(0xFF00E5FF) else Color(0xFF283766),
                    shape = RoundedCornerShape(999.dp)
                  )
                  .clickable {
                    targetPackageForAssignment = null
                    previewStyle = globalStyle
                  }
                  .padding(horizontal = 16.dp, vertical = 8.dp)
                  .testTag("chip_target_global_3d")
              ) {
                Text(
                  text = "All Locked Apps",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isGlobalSelected) FontWeight.Bold else FontWeight.Medium
                  ),
                  color = if (isGlobalSelected) Color.White else Color(0xFF94A3B8)
                )
              }
            }

            items(protectedAppsList, key = { it.packageName }) { app ->
              val isAppSelected = targetPackageForAssignment == app.packageName
              val appAssignedStyle = perAppStyles[app.packageName]
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .background(if (isAppSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF101736))
                  .border(
                    width = 1.dp,
                    color = if (isAppSelected) Color(0xFF00E5FF) else Color(0xFF283766),
                    shape = RoundedCornerShape(999.dp)
                  )
                  .clickable {
                    targetPackageForAssignment = app.packageName
                    previewStyle = appAssignedStyle ?: globalStyle
                  }
                  .padding(horizontal = 14.dp, vertical = 8.dp)
                  .testTag("chip_target_app_${app.packageName}")
              ) {
                Text(
                  text = app.name,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isAppSelected) FontWeight.Bold else FontWeight.Medium
                  ),
                  color = if (isAppSelected) Color.White else Color(0xFFCBD5E1)
                )
              }
            }

            item {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(999.dp))
                  .background(Color(0xFF101736))
                  .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                  .clickable { onNavigateToAppSelection() }
                  .padding(horizontal = 14.dp, vertical = 8.dp)
                  .testTag("chip_select_more_apps_3d")
              ) {
                Text(
                  text = "+ Select Apps (${selectedPackages.size})",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF00E5FF)
                )
              }
            }
          }
        }

        if (feedbackBanner != null) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(StatusArmed.copy(alpha = 0.16f))
                .border(1.dp, StatusArmed.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("banner_3d_style_applied"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = feedbackBanner!!,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Center
              )
            }
          }
        }

        // 3. 6 ADVANCED CATEGORIES (10 STYLES EACH) + 10 SIGNATURE STYLES = 70 DISTINCT PIN LOCK STYLES
        item {
          val filteredCount = Pin3DStyle.byCategory(selectedCategory).size
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = if (selectedCategory == null) {
                    "${Pin3DStyle.imageStudio10Styles.size} PREMIUM 3D PIN LOCK STYLES"
                  } else {
                    "${selectedCategory!!.fullTitle.uppercase()} ($filteredCount STYLES)"
                  },
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                  ),
                  color = Color.White
                )
                Text(
                  text = selectedCategory?.hindiSubtitle
                    ?: "18 Advanced Categories (10-10 Styles Each) + 10 Signature Styles • Tap to Apply",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF93C5FD)
                )
              }
            }

            // Category Filter Pill Row (All 190 | ★ Cartoon & Toon (10) | ★ Pro Dev & IDE | ★ Pro Flagship UI | ★ Live BG | ★ Ref Rotary 10 | Categories)
            val orderedCategories = remember {
              val priority = listOf(
                PinStyleCategory.CARTOON_TOON_AND_COMIC_UI,
                PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI,
                PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI,
                PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS,
                PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS,
                PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
              )
              priority + PinStyleCategory.entries.filter { it !in priority }
            }
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              contentPadding = PaddingValues(horizontal = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              item {
                val isAllSelected = selectedCategory == null
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                      if (isAllSelected) {
                        Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C3AED)))
                      } else {
                        Brush.horizontalGradient(listOf(Color(0xFF101736), Color(0xFF101736)))
                      }
                    )
                    .border(
                      width = 1.2.dp,
                      color = if (isAllSelected) Color.White else Color(0xFF283766),
                      shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { selectedCategory = null }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("chip_pin_category_ALL"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "All Styles (${Pin3DStyle.entries.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (isAllSelected) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = Color.White
                  )
                }
              }

              items(orderedCategories, key = { it.name }) { category ->
                val isCatSelected = selectedCategory == category
                val catAccent = Color(category.accentColorHex)
                val count = Pin3DStyle.byCategory(category).size
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                      if (isCatSelected) {
                        catAccent.copy(alpha = 0.26f)
                      } else {
                        Color(0xFF101736)
                      }
                    )
                    .border(
                      width = if (isCatSelected) 1.4.dp else 1.dp,
                      color = if (isCatSelected) catAccent else Color(0xFF283766),
                      shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { selectedCategory = category }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("chip_pin_category_${category.name}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = category.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (isCatSelected) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = if (isCatSelected) Color.White else Color(0xFFCBD5E1)
                  )
                }
              }
            }
          }
        }

        items(
          count = studioRows.size,
          key = { rowIdx -> studioRows[rowIdx].first().id },
          contentType = { "studio_style_row" }
        ) { rowIdx ->
          val pair = studioRows[rowIdx]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            pair.forEach { styleItem ->
              val isSelected = previewStyle == styleItem
              val isActiveForTarget = if (targetPackageForAssignment == null) {
                globalStyle == styleItem
              } else {
                (perAppStyles[targetPackageForAssignment] ?: globalStyle) == styleItem
              }

              Box(modifier = Modifier.weight(1f)) {
                Mini3DPinPhonePreviewCard(
                  style = styleItem,
                  isSelected = isSelected,
                  isActiveForTarget = isActiveForTarget,
                  lockMode = selectedLockMode,
                  onClick = {
                    previewStyle = styleItem
                    applySelectedStyle()
                  },
                  modifier = Modifier.fillMaxWidth()
                )
                if (isSelected || isActiveForTarget) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .size(22.dp)
                      .clip(CircleShape)
                      .background(
                        Brush.linearGradient(
                          listOf(Color(0xFF00E5FF), Color(0xFF3B82F6))
                        )
                      )
                      .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Selected Style",
                      tint = Color.White,
                      modifier = Modifier.size(13.dp)
                    )
                  }
                }
              }
            }
            if (pair.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }

        // 4. INTERACTIVE 3D SMARTPHONE STAGE (Exact match to Reference Image 3 PIN Design Studio phone)
        item {
          val currentTargetName = if (targetPackageForAssignment == null) {
            "All Locked Apps"
          } else {
            protectedAppsList.find { it.packageName == targetPackageForAssignment }?.name ?: targetPackageForAssignment!!
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(34.dp),
                ambientColor = primaryAccent,
                spotColor = secondaryAccent
              )
              .clip(RoundedCornerShape(34.dp))
              .background(
                Brush.linearGradient(
                  listOf(Color(0xFF3B4A6B), Color(0xFF151E3F), Color(0xFF283558))
                )
              )
              .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                  listOf(Color.White.copy(alpha = 0.65f), primaryAccent.copy(alpha = 0.7f), secondaryAccent.copy(alpha = 0.6f))
                ),
                shape = RoundedCornerShape(34.dp)
              )
              .padding(6.dp)
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(getPinStudioSurfaceBrush(previewStyle))
                .drawBehind { drawPinStudioBackgroundArchitecture(previewStyle) }
            ) {
              LivePinBackgroundAnimationLayer(
                style = previewStyle,
                enteredPinLength = previewPin.length,
                lastPressedDigit = lastPressedDigit,
                reducedMotion = reducedMotion,
                modifier = Modifier.matchParentSize()
              )
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Secure top status",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = surfaceTextColor.copy(alpha = 0.78f)
                  )
                  Text(
                    text = previewStyle.studioCardLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold
                    ),
                    color = if (previewStyle.isLightSurface) surfaceTextColor else primaryAccent
                  )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Realistic3DLockHeroStage(
                  style = previewStyle,
                  enteredPin = when (selectedLockMode) {
                    AuthMethod.PIN -> previewPin
                    AuthMethod.PATTERN -> "*".repeat(previewPatternNodes.size.coerceAtMost(4))
                    AuthMethod.PASSWORD -> "*".repeat(previewPassword.length.coerceAtMost(4))
                    else -> previewPin
                  },
                  expectedPinLength = expectedPinLength,
                  lastPressedDigit = lastPressedDigit,
                  isSuccess = false,
                  reducedMotion = reducedMotion,
                  appLabel = when (selectedLockMode) {
                    AuthMethod.PIN -> "Enter PIN"
                    AuthMethod.PATTERN -> "Draw Pattern"
                    AuthMethod.PASSWORD -> "Enter Password"
                    else -> "Enter PIN"
                  },
                  stageHeight = 168.dp,
                  onCycleStyle = cyclePreview3DStyle
                )

                Spacer(modifier = Modifier.height(8.dp))

                when (selectedLockMode) {
                  AuthMethod.PIN -> {
                    Realistic3DPinKeypad(
                      style = previewStyle,
                      onDigitPress = { digit ->
                        lastPressedDigit = digit
                        previewPin = if (previewPin.length >= expectedPinLength) digit else previewPin + digit
                      },
                      onBackspace = {
                        if (previewPin.isNotEmpty()) previewPin = previewPin.dropLast(1)
                      },
                      onClear = { previewPin = "" }
                    )
                  }
                  AuthMethod.PATTERN -> {
                    Realistic3DPatternGrid(
                      style = previewStyle,
                      selectedNodes = previewPatternNodes,
                      onPatternChanged = { nodes ->
                        previewPatternNodes.clear()
                        previewPatternNodes.addAll(nodes)
                      },
                      onPatternComplete = {},
                      gridSize = 248.dp
                    )
                  }
                  AuthMethod.PASSWORD -> {
                    Realistic3DPasswordVaultBox(
                      style = previewStyle,
                      enteredPassword = previewPassword,
                      onPasswordChange = { if (it.length <= 24) previewPassword = it },
                      passwordVisible = previewPasswordVisible,
                      onTogglePasswordVisibility = { previewPasswordVisible = !previewPasswordVisible },
                      onSubmit = {},
                      inputTestTag = "studio_demo_password_input",
                      submitButtonTestTag = "studio_demo_password_submit",
                      submitButtonLabel = "UNLOCK VAULT"
                    )
                  }
                  else -> {}
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                  modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                      Brush.horizontalGradient(
                        listOf(
                          Color(0xFF0A2239),
                          Color(0xFF103654),
                          Color(0xFF0A2239)
                        )
                      )
                    )
                    .border(
                      width = 1.6.dp,
                      brush = Brush.horizontalGradient(listOf(primaryAccent, Color.White, secondaryAccent)),
                      shape = RoundedCornerShape(50)
                    )
                    .clickable { applySelectedStyle() }
                    .testTag("btn_apply_selected_3d_style"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "APPLY STYLE",
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.ExtraBold,
                      letterSpacing = 1.6.sp
                    ),
                    color = Color.White
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = "RESET TO DEFAULT",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp
                  ),
                  color = surfaceTextColor.copy(alpha = 0.8f),
                  modifier = Modifier
                    .clickable {
                      previewStyle = Pin3DStyle.NEON_GLASS_3D
                      appLockRepo.setGlobalPin3DStyle(Pin3DStyle.NEON_GLASS_3D)
                      feedbackBanner = "Reset to 1. Glass Neon Style"
                    }
                    .padding(vertical = 4.dp)
                    .testTag("btn_reset_default_3d_style")
                )

                if (targetPackageForAssignment != null) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = "Test Live Lock Screen on $currentTargetName",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = primaryAccent,
                    modifier = Modifier
                      .clickable {
                        val pkg = targetPackageForAssignment ?: return@clickable
                        appLockRepo.setAppPin3DStyle(pkg, previewStyle)
                        val intent = Intent(context, AppLockInterceptActivity::class.java).apply {
                          putExtra(AppLockInterceptActivity.EXTRA_LOCKED_PACKAGE, pkg)
                        }
                        context.startActivity(intent)
                      }
                      .padding(vertical = 4.dp)
                      .testTag("btn_launch_live_3d_intercept")
                  )
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
      }
    }
  }
}
