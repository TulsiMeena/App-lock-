package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.animation.AnimationQualityPreset
import com.example.ui.animation.DayNightAmbienceMode
import com.example.ui.animation.DayNightAmbienceResolver
import com.example.ui.animation.DayNightLightingProfile
import com.example.ui.animation.VisualEffectType
import com.example.ui.components.GoldenKeyAnimationSpeed
import com.example.ui.components.GoldenKeyUnlockConfig
import com.example.ui.components.GoldenKeyUnlockStyle
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.TimeZone

class ThemeRepository(context: Context) {
  internal val appContext: Context = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _selectedTheme = MutableStateFlow(readStoredTheme())
  val selectedTheme: StateFlow<AppTheme> = _selectedTheme.asStateFlow()

  private val _forceDarkTheme = MutableStateFlow(prefs.getBoolean(KEY_FORCE_DARK, true))
  val forceDarkTheme: StateFlow<Boolean> = _forceDarkTheme.asStateFlow()

  private val _reducedMotion = MutableStateFlow(prefs.getBoolean(KEY_REDUCED_MOTION, false))
  val reducedMotion: StateFlow<Boolean> = _reducedMotion.asStateFlow()

  private val _hapticFeedback = MutableStateFlow(prefs.getBoolean(KEY_HAPTIC, true))
  val hapticFeedback: StateFlow<Boolean> = _hapticFeedback.asStateFlow()

  private val _stealthMode = MutableStateFlow(prefs.getBoolean(KEY_STEALTH, false))
  val stealthMode: StateFlow<Boolean> = _stealthMode.asStateFlow()

  private val _soundEffectsEnabled = MutableStateFlow(prefs.getBoolean(KEY_SOUND_EFFECTS, true))
  val soundEffectsEnabled: StateFlow<Boolean> = _soundEffectsEnabled.asStateFlow()

  private val _batterySaverEnabled = MutableStateFlow(prefs.getBoolean(KEY_BATTERY_SAVER, false))
  val batterySaverEnabled: StateFlow<Boolean> = _batterySaverEnabled.asStateFlow()

  private val _entryAnimationId = MutableStateFlow(
    prefs.getInt(KEY_ENTRY_ANIMATION_ID, DEFAULT_ENTRY_ANIMATION_ID).coerceIn(1, 30)
  )
  val entryAnimationId: StateFlow<Int> = _entryAnimationId.asStateFlow()

  private val _animationSpeed = MutableStateFlow(
    prefs.getFloat(KEY_ANIMATION_SPEED, DEFAULT_ANIMATION_SPEED).coerceIn(0.5f, 2.0f)
  )
  val animationSpeed: StateFlow<Float> = _animationSpeed.asStateFlow()

  private val _onboardingCompleted = MutableStateFlow(
    prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
  )
  val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

  private val _dayNightAmbienceMode = MutableStateFlow(readStoredDayNightMode())
  val dayNightAmbienceMode: StateFlow<DayNightAmbienceMode> = _dayNightAmbienceMode.asStateFlow()

  private val _animationQualityPreset = MutableStateFlow(readStoredQualityPreset())
  val animationQualityPreset: StateFlow<AnimationQualityPreset> = _animationQualityPreset.asStateFlow()

  private val _enabledVisualEffects = MutableStateFlow(readStoredVisualEffects())
  val enabledVisualEffects: StateFlow<Set<VisualEffectType>> = _enabledVisualEffects.asStateFlow()

  // Golden Key Unlock preferences (Default: Realistic 3D, Animation ON, Particles ON, Sound ON, Speed FAST)
  private val _goldenKeyUnlockEnabled = MutableStateFlow(
    prefs.getBoolean(KEY_GOLDEN_KEY_ENABLED, DEFAULT_GOLDEN_KEY_ENABLED)
  )
  val goldenKeyUnlockEnabled: StateFlow<Boolean> = _goldenKeyUnlockEnabled.asStateFlow()

  private val _goldenKeyUnlockStyle = MutableStateFlow(readStoredGoldenKeyStyle())
  val goldenKeyUnlockStyle: StateFlow<GoldenKeyUnlockStyle> = _goldenKeyUnlockStyle.asStateFlow()

  private val _goldenKeyParticlesEnabled = MutableStateFlow(
    prefs.getBoolean(KEY_GOLDEN_KEY_PARTICLES, DEFAULT_GOLDEN_KEY_PARTICLES)
  )
  val goldenKeyParticlesEnabled: StateFlow<Boolean> = _goldenKeyParticlesEnabled.asStateFlow()

  private val _goldenKeySoundEnabled = MutableStateFlow(
    prefs.getBoolean(KEY_GOLDEN_KEY_SOUND, DEFAULT_GOLDEN_KEY_SOUND)
  )
  val goldenKeySoundEnabled: StateFlow<Boolean> = _goldenKeySoundEnabled.asStateFlow()

  private val _goldenKeyAnimationSpeed = MutableStateFlow(readStoredGoldenKeySpeed())
  val goldenKeyAnimationSpeed: StateFlow<GoldenKeyAnimationSpeed> = _goldenKeyAnimationSpeed.asStateFlow()

  private val _clockEpochOverrideForTest = MutableStateFlow<Long?>(null)
  private val _timeZoneOverrideForTest = MutableStateFlow<TimeZone?>(null)

  private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
    when (key) {
      KEY_THEME -> _selectedTheme.value = readStoredTheme()
      KEY_FORCE_DARK -> _forceDarkTheme.value = prefs.getBoolean(KEY_FORCE_DARK, true)
      KEY_REDUCED_MOTION -> _reducedMotion.value = prefs.getBoolean(KEY_REDUCED_MOTION, false)
      KEY_HAPTIC -> _hapticFeedback.value = prefs.getBoolean(KEY_HAPTIC, true)
      KEY_STEALTH -> _stealthMode.value = prefs.getBoolean(KEY_STEALTH, false)
      KEY_SOUND_EFFECTS -> _soundEffectsEnabled.value = prefs.getBoolean(KEY_SOUND_EFFECTS, true)
      KEY_BATTERY_SAVER -> _batterySaverEnabled.value = prefs.getBoolean(KEY_BATTERY_SAVER, false)
      KEY_ENTRY_ANIMATION_ID -> _entryAnimationId.value =
        prefs.getInt(KEY_ENTRY_ANIMATION_ID, DEFAULT_ENTRY_ANIMATION_ID).coerceIn(1, 30)
      KEY_ANIMATION_SPEED -> _animationSpeed.value =
        prefs.getFloat(KEY_ANIMATION_SPEED, DEFAULT_ANIMATION_SPEED).coerceIn(0.5f, 2.0f)
      KEY_ONBOARDING_COMPLETED -> _onboardingCompleted.value =
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
      KEY_DAY_NIGHT_AMBIENCE -> _dayNightAmbienceMode.value = readStoredDayNightMode()
      KEY_ANIMATION_QUALITY_PRESET -> _animationQualityPreset.value = readStoredQualityPreset()
      KEY_ENABLED_VISUAL_EFFECTS -> _enabledVisualEffects.value = readStoredVisualEffects()
      KEY_GOLDEN_KEY_ENABLED -> _goldenKeyUnlockEnabled.value =
        prefs.getBoolean(KEY_GOLDEN_KEY_ENABLED, DEFAULT_GOLDEN_KEY_ENABLED)
      KEY_GOLDEN_KEY_STYLE -> _goldenKeyUnlockStyle.value = readStoredGoldenKeyStyle()
      KEY_GOLDEN_KEY_PARTICLES -> _goldenKeyParticlesEnabled.value =
        prefs.getBoolean(KEY_GOLDEN_KEY_PARTICLES, DEFAULT_GOLDEN_KEY_PARTICLES)
      KEY_GOLDEN_KEY_SOUND -> _goldenKeySoundEnabled.value =
        prefs.getBoolean(KEY_GOLDEN_KEY_SOUND, DEFAULT_GOLDEN_KEY_SOUND)
      KEY_GOLDEN_KEY_SPEED -> _goldenKeyAnimationSpeed.value = readStoredGoldenKeySpeed()
    }
  }

  init {
    prefs.registerOnSharedPreferenceChangeListener(prefListener)
  }

  private fun readStoredTheme(): AppTheme {
    val themeName = prefs.getString(KEY_THEME, AppTheme.CYBER_REACTOR.name)
    return try {
      AppTheme.valueOf(themeName ?: AppTheme.CYBER_REACTOR.name)
    } catch (_: Exception) {
      AppTheme.CYBER_REACTOR
    }
  }

  private fun readStoredDayNightMode(): DayNightAmbienceMode {
    val raw = prefs.getString(KEY_DAY_NIGHT_AMBIENCE, DayNightAmbienceMode.AUTO.name)
    return try {
      DayNightAmbienceMode.valueOf(raw ?: DayNightAmbienceMode.AUTO.name)
    } catch (_: Exception) {
      DayNightAmbienceMode.AUTO
    }
  }

  private fun readStoredQualityPreset(): AnimationQualityPreset {
    val raw = prefs.getString(KEY_ANIMATION_QUALITY_PRESET, AnimationQualityPreset.HIGH_QUALITY.name)
    return try {
      AnimationQualityPreset.valueOf(raw ?: AnimationQualityPreset.HIGH_QUALITY.name)
    } catch (_: Exception) {
      AnimationQualityPreset.HIGH_QUALITY
    }
  }

  private fun readStoredVisualEffects(): Set<VisualEffectType> {
    val storedSet = prefs.getStringSet(KEY_ENABLED_VISUAL_EFFECTS, null)
      ?: return VisualEffectType.entries.toSet()
    return storedSet.mapNotNull { name ->
      try {
        VisualEffectType.valueOf(name)
      } catch (_: Exception) {
        null
      }
    }.toSet()
  }

  private fun readStoredGoldenKeyStyle(): GoldenKeyUnlockStyle {
    val raw = prefs.getString(KEY_GOLDEN_KEY_STYLE, GoldenKeyUnlockStyle.REALISTIC_3D.id)
    return GoldenKeyUnlockStyle.fromId(raw)
  }

  private fun readStoredGoldenKeySpeed(): GoldenKeyAnimationSpeed {
    val raw = prefs.getString(KEY_GOLDEN_KEY_SPEED, GoldenKeyAnimationSpeed.FAST.id)
    return GoldenKeyAnimationSpeed.fromId(raw)
  }

  fun setTheme(theme: AppTheme) {
    prefs.edit().putString(KEY_THEME, theme.name).commit()
    _selectedTheme.value = theme
  }

  fun setForceDarkTheme(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_FORCE_DARK, enabled).commit()
    _forceDarkTheme.value = enabled
  }

  fun setReducedMotion(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_REDUCED_MOTION, enabled).commit()
    _reducedMotion.value = enabled
  }

  fun setHapticFeedback(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_HAPTIC, enabled).commit()
    _hapticFeedback.value = enabled
  }

  fun setStealthMode(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_STEALTH, enabled).commit()
    _stealthMode.value = enabled
  }

  fun setSoundEffectsEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SOUND_EFFECTS, enabled).commit()
    _soundEffectsEnabled.value = enabled
  }

  fun setBatterySaverEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_BATTERY_SAVER, enabled).commit()
    _batterySaverEnabled.value = enabled
  }

  fun setEntryAnimationId(presetId: Int) {
    val validId = presetId.coerceIn(1, 30)
    prefs.edit().putInt(KEY_ENTRY_ANIMATION_ID, validId).commit()
    _entryAnimationId.value = validId
  }

  fun setAnimationSpeed(speed: Float) {
    val validSpeed = speed.coerceIn(0.5f, 2.0f)
    prefs.edit().putFloat(KEY_ANIMATION_SPEED, validSpeed).commit()
    _animationSpeed.value = validSpeed
  }

  fun setOnboardingCompleted(completed: Boolean) {
    prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).commit()
    _onboardingCompleted.value = completed
  }

  fun setDayNightAmbienceMode(mode: DayNightAmbienceMode) {
    prefs.edit().putString(KEY_DAY_NIGHT_AMBIENCE, mode.name).commit()
    _dayNightAmbienceMode.value = mode
  }

  fun setAnimationQualityPreset(preset: AnimationQualityPreset) {
    prefs.edit().putString(KEY_ANIMATION_QUALITY_PRESET, preset.name).commit()
    _animationQualityPreset.value = preset
  }

  fun setEnabledVisualEffects(effects: Set<VisualEffectType>) {
    val copy = effects.toSet()
    prefs.edit().putStringSet(KEY_ENABLED_VISUAL_EFFECTS, copy.map { it.name }.toSet()).commit()
    _enabledVisualEffects.value = copy
  }

  fun setVisualEffectEnabled(effect: VisualEffectType, enabled: Boolean) {
    val updated = _enabledVisualEffects.value.toMutableSet().apply {
      if (enabled) add(effect) else remove(effect)
    }.toSet()
    prefs.edit().putStringSet(KEY_ENABLED_VISUAL_EFFECTS, updated.map { it.name }.toSet()).commit()
    _enabledVisualEffects.value = updated
  }

  fun resetVisualEffectsToDefault() {
    val all = VisualEffectType.entries.toSet()
    prefs.edit().putStringSet(KEY_ENABLED_VISUAL_EFFECTS, all.map { it.name }.toSet()).commit()
    _enabledVisualEffects.value = all
  }

  fun setGoldenKeyUnlockEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_GOLDEN_KEY_ENABLED, enabled).commit()
    _goldenKeyUnlockEnabled.value = enabled
  }

  fun setGoldenKeyUnlockStyle(style: GoldenKeyUnlockStyle) {
    prefs.edit().putString(KEY_GOLDEN_KEY_STYLE, style.id).commit()
    _goldenKeyUnlockStyle.value = style
  }

  fun setGoldenKeyParticlesEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_GOLDEN_KEY_PARTICLES, enabled).commit()
    _goldenKeyParticlesEnabled.value = enabled
  }

  fun setGoldenKeySoundEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_GOLDEN_KEY_SOUND, enabled).commit()
    _goldenKeySoundEnabled.value = enabled
  }

  fun setGoldenKeyAnimationSpeed(speed: GoldenKeyAnimationSpeed) {
    prefs.edit().putString(KEY_GOLDEN_KEY_SPEED, speed.id).commit()
    _goldenKeyAnimationSpeed.value = speed
  }

  fun getGoldenKeyUnlockConfig(): GoldenKeyUnlockConfig {
    return GoldenKeyUnlockConfig(
      enabled = _goldenKeyUnlockEnabled.value,
      style = _goldenKeyUnlockStyle.value,
      particlesEnabled = _goldenKeyParticlesEnabled.value,
      soundEnabled = _goldenKeySoundEnabled.value,
      speed = _goldenKeyAnimationSpeed.value
    )
  }

  fun resetGoldenKeyUnlockToDefaults() {
    prefs.edit()
      .putBoolean(KEY_GOLDEN_KEY_ENABLED, DEFAULT_GOLDEN_KEY_ENABLED)
      .putString(KEY_GOLDEN_KEY_STYLE, GoldenKeyUnlockStyle.REALISTIC_3D.id)
      .putBoolean(KEY_GOLDEN_KEY_PARTICLES, DEFAULT_GOLDEN_KEY_PARTICLES)
      .putBoolean(KEY_GOLDEN_KEY_SOUND, DEFAULT_GOLDEN_KEY_SOUND)
      .putString(KEY_GOLDEN_KEY_SPEED, GoldenKeyAnimationSpeed.FAST.id)
      .commit()
    _goldenKeyUnlockEnabled.value = DEFAULT_GOLDEN_KEY_ENABLED
    _goldenKeyUnlockStyle.value = GoldenKeyUnlockStyle.REALISTIC_3D
    _goldenKeyParticlesEnabled.value = DEFAULT_GOLDEN_KEY_PARTICLES
    _goldenKeySoundEnabled.value = DEFAULT_GOLDEN_KEY_SOUND
    _goldenKeyAnimationSpeed.value = GoldenKeyAnimationSpeed.FAST
  }

  fun getEffectiveQualityPreset(isOsBatterySaver: Boolean = false): AnimationQualityPreset {
    return if (_batterySaverEnabled.value || isOsBatterySaver) {
      AnimationQualityPreset.BATTERY_SAVER
    } else {
      _animationQualityPreset.value
    }
  }

  fun resolveCurrentDayNightProfile(
    currentTimeMillis: Long = _clockEpochOverrideForTest.value ?: System.currentTimeMillis(),
    timeZone: TimeZone = _timeZoneOverrideForTest.value ?: TimeZone.getDefault()
  ): DayNightLightingProfile {
    return DayNightAmbienceResolver.resolveProfile(
      mode = _dayNightAmbienceMode.value,
      currentTimeMillis = currentTimeMillis,
      timeZone = timeZone
    )
  }

  fun setSimulatedClockForTest(epochMillis: Long?, timeZone: TimeZone? = null) {
    _clockEpochOverrideForTest.value = epochMillis
    _timeZoneOverrideForTest.value = timeZone
  }

  companion object {
    private const val PREFS_NAME = "advanced_app_lock_prefs"
    private const val KEY_THEME = "selected_theme"
    private const val KEY_FORCE_DARK = "force_dark_theme"
    private const val KEY_REDUCED_MOTION = "reduced_motion"
    private const val KEY_HAPTIC = "haptic_feedback"
    private const val KEY_STEALTH = "stealth_mode"
    private const val KEY_SOUND_EFFECTS = "sound_effects_enabled"
    private const val KEY_BATTERY_SAVER = "battery_saver_enabled"
    private const val KEY_ENTRY_ANIMATION_ID = "entry_animation_id"
    private const val KEY_ANIMATION_SPEED = "animation_playback_speed"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val KEY_DAY_NIGHT_AMBIENCE = "day_night_ambience_mode"
    private const val KEY_ANIMATION_QUALITY_PRESET = "animation_quality_preset"
    private const val KEY_ENABLED_VISUAL_EFFECTS = "enabled_visual_effects"

    private const val KEY_GOLDEN_KEY_ENABLED = "golden_key_unlock_enabled"
    private const val KEY_GOLDEN_KEY_STYLE = "golden_key_unlock_style"
    private const val KEY_GOLDEN_KEY_PARTICLES = "golden_key_particles_enabled"
    private const val KEY_GOLDEN_KEY_SOUND = "golden_key_sound_enabled"
    private const val KEY_GOLDEN_KEY_SPEED = "golden_key_animation_speed"

    const val DEFAULT_ENTRY_ANIMATION_ID = 1 // Reactor Ignition
    const val DEFAULT_ANIMATION_SPEED = 1.0f

    const val DEFAULT_GOLDEN_KEY_ENABLED = true
    const val DEFAULT_GOLDEN_KEY_PARTICLES = true
    const val DEFAULT_GOLDEN_KEY_SOUND = true

    @Volatile
    private var instance: ThemeRepository? = null

    fun getInstance(context: Context): ThemeRepository {
      return instance ?: synchronized(this) {
        instance ?: ThemeRepository(context).also { instance = it }
      }
    }
  }
}
