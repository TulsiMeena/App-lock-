package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BiometricRepository
import com.example.data.ThemeRepository
import com.example.ui.animation.AnimationCategory
import com.example.ui.animation.AnimationQualityPreset
import com.example.ui.animation.Approved12AnimationStyles
import com.example.ui.animation.Catalog30Animations
import com.example.ui.animation.CinematicAnimationDispatcher.renderPreset
import com.example.ui.animation.CinematicRenderUtils.SteelSpecular
import com.example.ui.animation.CinematicRenderUtils.TitaniumDark
import com.example.ui.animation.DayNightAmbienceMode
import com.example.ui.animation.VisualEffectType
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationStudioScreen(
  onNavigateBack: () -> Unit,
  onTestUnlock: (() -> Unit)? = null,
  reducedMotion: Boolean = false
) {
  BackHandler { onNavigateBack() }
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val biometricRepo = remember { BiometricRepository.getInstance(context) }
  val themeRepo = remember { ThemeRepository.getInstance(context) }

  val savedEntryAnimId by themeRepo.entryAnimationId.collectAsStateWithLifecycle()
  val savedUnlockAnimId by biometricRepo.selectedUnlockAnimationId.collectAsStateWithLifecycle()
  val savedSpeed by themeRepo.animationSpeed.collectAsStateWithLifecycle()
  val dayNightMode by themeRepo.dayNightAmbienceMode.collectAsStateWithLifecycle()
  val qualityPreset by themeRepo.animationQualityPreset.collectAsStateWithLifecycle()
  val enabledEffects by themeRepo.enabledVisualEffects.collectAsStateWithLifecycle()
  val batterySaverPref by themeRepo.batterySaverEnabled.collectAsStateWithLifecycle()

  val isOsBatterySaver = remember(batterySaverPref) { biometricRepo.isBatterySaverActive() }
  val effectiveQuality = remember(qualityPreset, isOsBatterySaver, batterySaverPref) {
    themeRepo.getEffectiveQualityPreset(isOsBatterySaver)
  }
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()

  var selectedCategory by remember { mutableStateOf(AnimationCategory.ALL) }
  var showOnlyApproved12 by remember { mutableStateOf(false) }
  var searchQuery by remember { mutableStateOf("") }
  var selectedPresetId by remember { mutableIntStateOf(savedUnlockAnimId) }
  var isPlaying by remember { mutableStateOf(!reducedMotion) }
  var isLifecycleResumed by remember { mutableStateOf(true) }
  var playbackSpeed by remember(savedSpeed) { mutableFloatStateOf(savedSpeed) }
  var manualProgress by remember { mutableFloatStateOf(if (reducedMotion) 0.72f else 0f) }
  var isScrubbing by remember { mutableStateOf(false) }
  var isFullscreenPreview by remember { mutableStateOf(false) }
  var isSuperSampledQuality by remember(effectiveQuality) {
    mutableStateOf(effectiveQuality == AnimationQualityPreset.HIGH_QUALITY)
  }
  var localReducedEffects by remember(reducedMotion, effectiveQuality) {
    mutableStateOf(reducedMotion || effectiveQuality == AnimationQualityPreset.BATTERY_SAVER)
  }
  var clockTickEpoch by remember { mutableLongStateOf(System.currentTimeMillis()) }

  // Observe Activity/Fragment lifecycle to pause frame loop when backgrounded or stopped
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
        else -> {}
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // Observe OS time, timezone, and DST changes so Automatic Day/Night mode updates immediately
  DisposableEffect(context) {
    val timeReceiver = object : BroadcastReceiver() {
      override fun onReceive(ctx: Context?, intent: Intent?) {
        clockTickEpoch = System.currentTimeMillis()
      }
    }
    val filter = IntentFilter().apply {
      addAction(Intent.ACTION_TIME_TICK)
      addAction(Intent.ACTION_TIME_CHANGED)
      addAction(Intent.ACTION_TIMEZONE_CHANGED)
      addAction(Intent.ACTION_DATE_CHANGED)
    }
    try {
      context.registerReceiver(timeReceiver, filter)
    } catch (_: Exception) {
    }
    onDispose {
      try {
        context.unregisterReceiver(timeReceiver)
      } catch (_: Exception) {
      }
    }
  }

  val activeDayNightProfile = remember(dayNightMode, clockTickEpoch) {
    themeRepo.resolveCurrentDayNightProfile(currentTimeMillis = clockTickEpoch)
  }

  val selectedPreset = remember(selectedPresetId) {
    Catalog30Animations.find { it.id == selectedPresetId } ?: Catalog30Animations.first()
  }
  val entryPreset = remember(savedEntryAnimId) {
    Catalog30Animations.find { it.id == savedEntryAnimId } ?: Catalog30Animations.first()
  }
  val unlockPreset = remember(savedUnlockAnimId) {
    Catalog30Animations.find { it.id == savedUnlockAnimId } ?: Catalog30Animations[1]
  }

  // Filtered preset list based on Approved-12 toggle, category, and search query
  val displayedPresets = remember(selectedCategory, showOnlyApproved12, searchQuery) {
    val baseList = if (showOnlyApproved12) Approved12AnimationStyles else Catalog30Animations
    baseList.filter { preset ->
      val matchesCategory = (selectedCategory == AnimationCategory.ALL || preset.category == selectedCategory)
      val matchesQuery = searchQuery.isBlank() ||
        preset.name.contains(searchQuery, ignoreCase = true) ||
        preset.description.contains(searchQuery, ignoreCase = true) ||
        preset.technicalSpecs.contains(searchQuery, ignoreCase = true)
      matchesCategory && matchesQuery
    }
  }

  // Smooth continuous animation playback loop (automatically pauses when lifecycle is not resumed)
  LaunchedEffect(isPlaying, isScrubbing, isLifecycleResumed, selectedPresetId, playbackSpeed) {
    if (isPlaying && !isScrubbing && isLifecycleResumed) {
      val durationMs = selectedPreset.durationMs.toFloat().coerceAtLeast(500f)
      var lastFrameTimeNanos = 0L

      while (isPlaying && !isScrubbing && isLifecycleResumed) {
        withFrameNanos { frameTimeNanos ->
          if (lastFrameTimeNanos != 0L) {
            val elapsedMs = ((frameTimeNanos - lastFrameTimeNanos) / 1_000_000f).coerceIn(0f, 64f)
            val deltaProgress = (elapsedMs / durationMs) * playbackSpeed.coerceIn(0.5f, 2.0f)
            manualProgress = (manualProgress + deltaProgress) % 1.0f
          }
          lastFrameTimeNanos = frameTimeNanos
        }
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Animation Studio",
              style = MaterialTheme.typography.titleMedium,
              color = tokens.textPrimary
            )
            Text(
              text = "Procedural 2.5D Engine • Day/Night Ambience",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.primary
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = {
              soundEngine.playClick(view)
              onNavigateBack()
            },
            modifier = Modifier.testTag("btn_back_anim_studio")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_back),
              tint = tokens.primary
            )
          }
        },
        actions = {
          IconButton(
            onClick = {
              soundEngine.playClick(view)
              isFullscreenPreview = true
            },
            modifier = Modifier.testTag("btn_fullscreen_preview")
          ) {
            Icon(
              imageVector = Icons.Default.Fullscreen,
              contentDescription = "Fullscreen Cinematic Preview",
              tint = tokens.primary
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
      item { Spacer(modifier = Modifier.height(2.dp)) }

      // 1. PROPORTIONATE LIVE CINEMATIC STAGE
      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Stage Header Bar
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                CyberBadge(
                  text = "PREVIEW STAGE",
                  color = tokens.primary,
                  showDot = true
                )
                Spacer(modifier = Modifier.width(6.dp))
                CyberBadge(
                  text = effectiveQuality.badgeLabel,
                  color = if (effectiveQuality == AnimationQualityPreset.HIGH_QUALITY) StatusArmed else tokens.primary,
                  showDot = false
                )
              }

              CyberBadge(
                text = "${activeDayNightProfile.colorTempKelvin}K // ${(manualProgress * 100).toInt()}%",
                color = tokens.textMuted,
                showDot = false
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Proportionate GPU Canvas Viewport
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(activeDayNightProfile.stageBackgroundTop)
                .border(
                  width = 1.dp,
                  color = tokens.primary.copy(alpha = 0.55f),
                  shape = RoundedCornerShape(14.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Canvas(modifier = Modifier.fillMaxSize().testTag("cinematic_stage_canvas")) {
                renderPreset(
                  presetId = selectedPreset.id,
                  progress = manualProgress,
                  reducedEffects = localReducedEffects,
                  qualityPreset = effectiveQuality,
                  dayNightProfile = activeDayNightProfile,
                  enabledEffects = enabledEffects,
                  reducedMotion = reducedMotion
                )
              }

              // Top-Left Renderer Label Badge (Honest Procedural 2.5D Labeling)
              Box(
                modifier = Modifier
                  .align(Alignment.TopStart)
                  .padding(8.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(TitaniumDark.copy(alpha = 0.82f))
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "${selectedPreset.renderTypeLabel} • ${if (activeDayNightProfile.isDaytime) "DAY" else "NIGHT"}",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.primary
                )
              }

              // Bottom-Right Watermark Specs
              Box(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(8.dp)
                  .clip(RoundedCornerShape(6.dp))
                  .background(TitaniumDark.copy(alpha = 0.85f))
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "${selectedPreset.complexityLevel} // ${selectedPreset.durationMs}ms",
                  style = MaterialTheme.typography.labelSmall,
                  color = SteelSpecular
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrubbing Timeline Slider
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "FRAME: ${(manualProgress * selectedPreset.durationMs).toInt()} ms",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.primary
                )
                Text(
                  text = "${selectedPreset.durationMs} ms",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textMuted
                )
              }

              Slider(
                value = manualProgress,
                onValueChange = {
                  isScrubbing = true
                  manualProgress = it
                },
                onValueChangeFinished = {
                  isScrubbing = false
                },
                modifier = Modifier.fillMaxWidth().testTag("slider_timeline_scrub"),
                colors = SliderDefaults.colors(
                  thumbColor = tokens.primary,
                  activeTrackColor = tokens.primary,
                  inactiveTrackColor = tokens.surfaceBorder
                )
              )
            }

            // Playback Controls Deck
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically
            ) {
              CyberButton(
                text = if (isPlaying) "Pause" else "Play",
                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                onClick = { isPlaying = !isPlaying },
                testTag = "btn_play_pause"
              )

              CyberButton(
                text = "Replay",
                icon = Icons.Default.Refresh,
                onClick = {
                  manualProgress = 0f
                  isPlaying = true
                },
                outlined = true,
                testTag = "btn_replay"
              )

              CyberButton(
                text = "${playbackSpeed}x",
                icon = Icons.Default.Speed,
                onClick = {
                  val nextSpeed = when (playbackSpeed) {
                    0.5f -> 1.0f
                    1.0f -> 1.5f
                    1.5f -> 2.0f
                    else -> 0.5f
                  }
                  playbackSpeed = nextSpeed
                  themeRepo.setAnimationSpeed(nextSpeed)
                },
                outlined = true,
                testTag = "btn_speed_toggle"
              )
            }
          }
        }
      }

      // 2. SEPARATED ENTRY ANIMATION vs SUCCESSFUL-UNLOCK ANIMATION BINDINGS
      item {
        CyberCard(
          modifier = Modifier.fillMaxWidth(),
          testTag = "card_animation_bindings"
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "ACTIVE ANIMATION ASSIGNMENTS",
              style = MaterialTheme.typography.labelMedium,
              color = tokens.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Entry animation renders on the lock challenge screen. Unlock animation plays only after genuine authentication succeeds.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              // Entry Animation Slot
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(tokens.surfaceVariant)
                  .border(
                    width = 1.dp,
                    color = if (selectedPreset.id == savedEntryAnimId) tokens.primary else tokens.surfaceBorder,
                    shape = RoundedCornerShape(10.dp)
                  )
                  .clickable { selectedPresetId = savedEntryAnimId }
                  .padding(12.dp)
              ) {
                Text(
                  text = "ENTRY ANIMATION",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = entryPreset.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary,
                  maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))
                CyberButton(
                  text = if (selectedPreset.id == savedEntryAnimId) "Assigned" else "Set Entry",
                  onClick = { themeRepo.setEntryAnimationId(selectedPreset.id) },
                  outlined = selectedPreset.id == savedEntryAnimId,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_assign_entry_anim"
                )
              }

              // Successful-Unlock Animation Slot
              Column(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(tokens.surfaceVariant)
                  .border(
                    width = 1.dp,
                    color = if (selectedPreset.id == savedUnlockAnimId) StatusArmed else tokens.surfaceBorder,
                    shape = RoundedCornerShape(10.dp)
                  )
                  .clickable { selectedPresetId = savedUnlockAnimId }
                  .padding(12.dp)
              ) {
                Text(
                  text = "UNLOCK ANIMATION",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = unlockPreset.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary,
                  maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))
                CyberButton(
                  text = if (selectedPreset.id == savedUnlockAnimId) "Assigned" else "Set Unlock",
                  onClick = { biometricRepo.setSelectedUnlockAnimationId(selectedPreset.id) },
                  outlined = selectedPreset.id == savedUnlockAnimId,
                  modifier = Modifier.fillMaxWidth(),
                  testTag = "btn_assign_unlock_anim"
                )
              }
            }
          }
        }
      }

      // 3. REALISTIC DAY/NIGHT AMBIENCE SYSTEM CARD
      item {
        CyberCard(
          modifier = Modifier.fillMaxWidth(),
          testTag = "card_day_night_ambience"
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.BrightnessHigh,
                  contentDescription = null,
                  tint = tokens.primary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "DAY / NIGHT AMBIENCE ENGINE",
                  style = MaterialTheme.typography.labelMedium,
                  color = tokens.primary
                )
              }
              CyberBadge(
                text = "${activeDayNightProfile.colorTempKelvin}K ${if (activeDayNightProfile.isDaytime) "DAY" else "NIGHT"}",
                color = if (activeDayNightProfile.isDaytime) tokens.primary else StatusArmed,
                showDot = true
              )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Smoothly transitions animation stage lighting, horizon reflections, and metallic color temperature without altering your global app theme or requesting location permissions.",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              DayNightAmbienceMode.entries.forEach { mode ->
                val isSelected = dayNightMode == mode
                FilterChip(
                  selected = isSelected,
                  onClick = { themeRepo.setDayNightAmbienceMode(mode) },
                  label = {
                    Text(
                      text = mode.displayName,
                      color = if (isSelected) tokens.primary else tokens.textSecondary
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tokens.primary.copy(alpha = 0.18f),
                    containerColor = tokens.surfaceVariant
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) tokens.primary else tokens.surfaceBorder
                  ),
                  modifier = Modifier.weight(1f).testTag("chip_day_night_${mode.name}")
                )
              }
            }
          }
        }
      }

      // 4. ACTIVE PRESET TECHNICAL BREAKDOWN & EFFECTS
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tokens.primary.copy(alpha = 0.16f))
                    .border(1.dp, tokens.primary, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = selectedPreset.icon,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "${selectedPreset.id.toString().padStart(2, '0')}. ${selectedPreset.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary
                  )
                  Text(
                    text = "${selectedPreset.category.displayName} • ${selectedPreset.renderTypeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.primary
                  )
                }
              }

              CyberBadge(
                text = selectedPreset.complexityLevel,
                color = StatusArmed,
                showDot = false
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = selectedPreset.description,
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(tokens.surfaceVariant)
                .border(1.dp, tokens.surfaceBorder, RoundedCornerShape(8.dp))
                .padding(10.dp)
            ) {
              Column {
                Text(
                  text = "PHYSICAL SHADER & KINEMATICS SPEC",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = selectedPreset.technicalSpecs,
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textPrimary
                )
              }
            }

            if (onTestUnlock != null) {
              Spacer(modifier = Modifier.height(14.dp))
              CyberButton(
                text = "Test Authentic Unlock Transition",
                icon = Icons.Default.LockOpen,
                onClick = onTestUnlock,
                modifier = Modifier.fillMaxWidth(),
                testTag = "btn_test_unlock_transition"
              )
            }
          }
        }
      }

      // 5. PERFORMANCE, QUALITY PRESETS & SELECTIVE VISUAL EFFECTS ENGINE
      item {
        CyberCard(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "QUALITY PRESETS & VISUAL EFFECTS ENGINE",
              style = MaterialTheme.typography.labelMedium,
              color = tokens.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 3 Quality Presets: Battery Saver, Balanced, High Quality
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              AnimationQualityPreset.entries.forEach { presetTier ->
                val isSelected = effectiveQuality == presetTier
                FilterChip(
                  selected = isSelected,
                  onClick = {
                    themeRepo.setAnimationQualityPreset(presetTier)
                    isSuperSampledQuality = (presetTier == AnimationQualityPreset.HIGH_QUALITY)
                    localReducedEffects = (presetTier == AnimationQualityPreset.BATTERY_SAVER || reducedMotion)
                  },
                  label = {
                    Text(
                      text = presetTier.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) tokens.primary else tokens.textSecondary
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tokens.primary.copy(alpha = 0.18f),
                    containerColor = tokens.surfaceVariant
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) tokens.primary else tokens.surfaceBorder
                  ),
                  modifier = Modifier.testTag("chip_quality_${presetTier.name}")
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = effectiveQuality.description,
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Selective Visual Effect Toggles (Horizontal scrollable row of 12 effect categories)
            Text(
              text = "SELECTIVE VISUAL EFFECT LAYERS",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.textMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              VisualEffectType.entries.forEach { effect ->
                val isEnabled = effect in enabledEffects
                FilterChip(
                  selected = isEnabled,
                  onClick = { themeRepo.setVisualEffectEnabled(effect, !isEnabled) },
                  label = {
                    Text(
                      text = effect.displayName,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isEnabled) tokens.primary else tokens.textMuted
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = tokens.primary.copy(alpha = 0.16f),
                    containerColor = tokens.surfaceVariant
                  ),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isEnabled,
                    borderColor = if (isEnabled) tokens.primary else tokens.surfaceBorder
                  ),
                  modifier = Modifier.testTag("chip_effect_${effect.name}")
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Super-Sampling toggle
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "High-Precision Coordinate Grid",
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.textPrimary
                )
                Text(
                  text = "Crisp sub-pixel vector rendering without blur",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
              Switch(
                checked = isSuperSampledQuality,
                onCheckedChange = {
                  soundEngine.playToggle(view, it)
                  isSuperSampledQuality = it
                  themeRepo.setAnimationQualityPreset(
                    if (it) AnimationQualityPreset.HIGH_QUALITY else AnimationQualityPreset.BALANCED
                  )
                },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = tokens.onPrimary,
                  checkedTrackColor = tokens.primary
                ),
                modifier = Modifier.testTag("switch_supersample")
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reduced effects mode
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Reduced Effects (Low-Power / Budget)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.textPrimary
                )
                Text(
                  text = "Caps volumetric layers and particle clouds to save battery",
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
              Switch(
                checked = localReducedEffects,
                onCheckedChange = {
                  soundEngine.playToggle(view, it)
                  localReducedEffects = it
                  themeRepo.setAnimationQualityPreset(
                    if (it) AnimationQualityPreset.BATTERY_SAVER else AnimationQualityPreset.HIGH_QUALITY
                  )
                },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = tokens.onPrimary,
                  checkedTrackColor = tokens.primary
                ),
                modifier = Modifier.testTag("switch_reduced_effects")
              )
            }
          }
        }
      }

      // 6. CATEGORY SELECTOR PILLS
      item {
        Text(
          text = "ANIMATION CATALOG (${displayedPresets.size} SHOWN)",
          style = MaterialTheme.typography.labelMedium,
          color = tokens.primary
        )
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = showOnlyApproved12,
            onClick = { showOnlyApproved12 = !showOnlyApproved12 },
            label = {
              Text(
                text = "12 Core Styles",
                color = if (showOnlyApproved12) tokens.primary else tokens.textSecondary
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = tokens.primary.copy(alpha = 0.18f),
              containerColor = tokens.surfaceVariant
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = showOnlyApproved12,
              borderColor = if (showOnlyApproved12) tokens.primary else tokens.surfaceBorder
            ),
            modifier = Modifier.testTag("filter_chip_APPROVED_12")
          )

          AnimationCategory.entries.forEach { category ->
            val isSelected = selectedCategory == category
            FilterChip(
              selected = isSelected,
              onClick = { selectedCategory = category },
              label = {
                Text(
                  text = category.displayName,
                  color = if (isSelected) tokens.primary else tokens.textSecondary
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = tokens.primary.copy(alpha = 0.16f),
                containerColor = tokens.surfaceVariant
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = isSelected,
                borderColor = if (isSelected) tokens.primary else tokens.surfaceBorder
              ),
              modifier = Modifier.testTag("filter_chip_${category.name}")
            )
          }
        }
      }

      // Search Field
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search by name, physics, or particle...", color = tokens.textMuted) },
          leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = tokens.primary)
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = {
                soundEngine.playClick(view)
                searchQuery = ""
              }) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = tokens.textMuted)
              }
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("input_search_animations"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = tokens.primary,
            unfocusedBorderColor = tokens.surfaceBorder,
            focusedTextColor = tokens.textPrimary,
            unfocusedTextColor = tokens.textPrimary
          ),
          singleLine = true
        )
      }

      // 7. LIST OF ANIMATIONS
      items(displayedPresets, key = { it.id }) { preset ->
        val isSelected = preset.id == selectedPresetId
        val isEntry = preset.id == savedEntryAnimId
        val isUnlock = preset.id == savedUnlockAnimId
        CyberCard(
          modifier = Modifier
            .fillMaxWidth()
            .then(
              if (isSelected) {
                Modifier.border(1.5.dp, tokens.primary, RoundedCornerShape(16.dp))
              } else {
                Modifier
              }
            ),
          onClick = {
            selectedPresetId = preset.id
            biometricRepo.setSelectedUnlockAnimationId(preset.id)
            manualProgress = if (reducedMotion) 0.72f else 0f
            isPlaying = !reducedMotion
          },
          testTag = "preset_card_${preset.id}"
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (isSelected) tokens.primary.copy(alpha = 0.2f) else tokens.surfaceVariant)
                .border(1.dp, if (isSelected) tokens.primary else tokens.surfaceBorder, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = preset.icon,
                contentDescription = null,
                tint = if (isSelected) tokens.primary else tokens.textSecondary,
                modifier = Modifier.size(22.dp)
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
                  text = "${preset.id.toString().padStart(2, '0')}. ${preset.name}",
                  style = MaterialTheme.typography.titleSmall,
                  color = tokens.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  if (isEntry) {
                    CyberBadge(text = "ENTRY", color = tokens.primary, showDot = false)
                  }
                  if (isUnlock) {
                    CyberBadge(text = "UNLOCK", color = StatusArmed, showDot = false)
                  }
                  CyberBadge(
                    text = "${preset.durationMs}ms",
                    color = if (isSelected) tokens.primary else tokens.textMuted,
                    showDot = false
                  )
                }
              }

              Spacer(modifier = Modifier.height(2.dp))

              Text(
                text = preset.description,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
                maxLines = 2
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }

  // 8. FULLSCREEN CINEMATIC PREVIEW MODAL
  if (isFullscreenPreview) {
    Dialog(
      onDismissRequest = { isFullscreenPreview = false },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = activeDayNightProfile.stageBackgroundTop
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            renderPreset(
              presetId = selectedPreset.id,
              progress = manualProgress,
              reducedEffects = localReducedEffects,
              qualityPreset = effectiveQuality,
              dayNightProfile = activeDayNightProfile,
              enabledEffects = enabledEffects,
              reducedMotion = reducedMotion
            )
          }

          // Top Fullscreen Controls Bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp)
              .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = selectedPreset.name.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFF5F2EA)
              )
              Text(
                text = "${selectedPreset.renderTypeLabel.uppercase()} • ${activeDayNightProfile.colorTempKelvin}K",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD4AF5A)
              )
            }

            IconButton(
              onClick = {
                soundEngine.playClick(view)
                isFullscreenPreview = false
              },
              modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF171719).copy(alpha = 0.85f))
                .border(1.dp, Color(0xFFD4AF5A).copy(alpha = 0.4f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Fullscreen",
                tint = Color(0xFFF5F2EA)
              )
            }
          }
        }
      }
    }
  }
}
