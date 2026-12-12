package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.ThemeRepository
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class AppSoundEffect(val fileName: String, val baseVolume: Float) {
  CLICK("sfx_click.wav", 0.58f),
  KEYPAD("sfx_key.wav", 0.62f),
  TOGGLE_ON("sfx_toggle_on.wav", 0.58f),
  TOGGLE_OFF("sfx_toggle_off.wav", 0.54f),
  NAV_TAB("sfx_nav_tab.wav", 0.56f),
  PATTERN_NODE("sfx_pattern_node.wav", 0.55f),
  DIAL_TICK("sfx_dial_tick.wav", 0.52f),
  SUCCESS("sfx_success.wav", 0.65f),
  ERROR("sfx_error.wav", 0.64f)
}

/**
 * Low-latency polyphonic tactile & UI sound synthesizer for Lockora.
 * Pre-renders studio-tuned mechanical, glass, dial, and chime WAV waveforms
 * once in background and plays via hardware-mixed SoundPool with zero UI lag.
 */
class AppSoundEngine private constructor(context: Context) {

  private val appContext = context.applicationContext
  private val themeRepo = ThemeRepository.getInstance(appContext)
  private val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

  private val initialized = AtomicBoolean(false)
  private var soundPool: SoundPool? = null
  private val sampleIds = ConcurrentHashMap<AppSoundEffect, Int>()
  private val loadedSamples = ConcurrentHashMap.newKeySet<Int>()

  @Volatile
  private var lastGeneralClickAtMs: Long = -1000L

  @Volatile
  private var lastKeypadAtMs: Long = -1000L

  @Volatile
  private var lastDialAtMs: Long = -1000L

  // Observable fields for automated verification
  @Volatile
  var lastPlayedEffect: AppSoundEffect? = null
    private set

  private val _playCount = AtomicInteger(0)
  val playCount: Int
    get() = _playCount.get()

  init {
    warmUp()
  }

  fun warmUp() {
    if (!initialized.compareAndSet(false, true)) return
    if (isRobolectric) return

    try {
      val audioAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

      val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(audioAttrs)
        .build()

      pool.setOnLoadCompleteListener { _, sampleId, status ->
        if (status == 0) {
          loadedSamples.add(sampleId)
        }
      }
      soundPool = pool

      initExecutor.execute {
        try {
          val dir = File(appContext.cacheDir, SFX_CACHE_DIR).apply { mkdirs() }
          for (effect in AppSoundEffect.entries) {
            val wavFile = File(dir, effect.fileName)
            if (!wavFile.exists() || wavFile.length() < 64L) {
              val pcm = synthesizeEffectPcm(effect)
              writeWavFile(wavFile, pcm)
            }
            val sampleId = pool.load(wavFile.absolutePath, 1)
            sampleIds[effect] = sampleId
          }
        } catch (_: Throwable) {
          // Silently degrade on constrained environments
        }
      }
    } catch (_: Throwable) {
      soundPool = null
    }
  }

  fun playClick(view: View? = null, pitch: Float = 1.0f) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastGeneralClickAtMs < GENERAL_CLICK_DEBOUNCE_MS) return
    lastGeneralClickAtMs = now
    triggerHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
    playInternal(AppSoundEffect.CLICK, rate = pitch.coerceIn(0.75f, 1.35f))
  }

  fun playNavTab(view: View? = null) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastGeneralClickAtMs < GENERAL_CLICK_DEBOUNCE_MS) return
    lastGeneralClickAtMs = now
    triggerHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
    playInternal(AppSoundEffect.NAV_TAB, rate = 1.04f)
  }

  fun playKeypad(view: View? = null, digitIndex: Int = 0) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastKeypadAtMs < KEYPAD_DEBOUNCE_MS) return
    lastKeypadAtMs = now
    lastGeneralClickAtMs = now
    val safeMod = ((digitIndex % 5) + 5) % 5
    val rate = 0.94f + (safeMod * 0.03f)
    triggerHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
    playInternal(AppSoundEffect.KEYPAD, rate = rate)
  }

  fun playToggle(view: View? = null, enabled: Boolean) {
    val now = SystemClock.elapsedRealtime()
    lastGeneralClickAtMs = now
    triggerHaptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
    playInternal(if (enabled) AppSoundEffect.TOGGLE_ON else AppSoundEffect.TOGGLE_OFF, rate = 1.0f)
  }

  fun playPatternNode(view: View? = null, nodeStepIndex: Int) {
    val step = nodeStepIndex.coerceIn(1, 9)
    val rate = 0.88f + ((step - 1) * 0.055f)
    triggerHaptic(view, HapticFeedbackConstants.CLOCK_TICK)
    playInternal(AppSoundEffect.PATTERN_NODE, rate = rate)
  }

  fun playDialTick(view: View? = null) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastDialAtMs < DIAL_DEBOUNCE_MS) return
    lastDialAtMs = now
    triggerHaptic(view, HapticFeedbackConstants.CLOCK_TICK)
    playInternal(AppSoundEffect.DIAL_TICK, rate = 1.0f)
  }

  fun playSuccess(view: View? = null) {
    lastGeneralClickAtMs = SystemClock.elapsedRealtime()
    triggerHaptic(view, HapticFeedbackConstants.LONG_PRESS)
    playInternal(AppSoundEffect.SUCCESS, rate = 1.0f)
  }

  fun playError(view: View? = null) {
    lastGeneralClickAtMs = SystemClock.elapsedRealtime()
    triggerHaptic(view, HapticFeedbackConstants.LONG_PRESS)
    playInternal(AppSoundEffect.ERROR, rate = 1.0f)
  }

  private fun triggerHaptic(view: View?, constant: Int) {
    if (view == null || isRobolectric) return
    if (!themeRepo.hapticFeedback.value) return
    try {
      view.performHapticFeedback(constant)
    } catch (_: Throwable) {
    }
  }

  private fun playInternal(effect: AppSoundEffect, rate: Float) {
    if (!themeRepo.soundEffectsEnabled.value) return
    lastPlayedEffect = effect
    _playCount.incrementAndGet()

    if (isRobolectric) return
    try {
      val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      if (am != null && am.ringerMode == AudioManager.RINGER_MODE_SILENT) {
        return
      }
      val pool = soundPool ?: return
      val sampleId = sampleIds[effect] ?: return
      if (!loadedSamples.contains(sampleId)) return
      val vol = effect.baseVolume
      pool.play(sampleId, vol, vol, 1, 0, rate.coerceIn(0.6f, 1.5f))
    } catch (_: Throwable) {
    }
  }

  private fun synthesizeEffectPcm(effect: AppSoundEffect): ShortArray {
    return when (effect) {
      AppSoundEffect.CLICK -> synthesizeClick(durationMs = 20, bodyStartHz = 210.0, bodyEndHz = 85.0, transientHz = 1720.0)
      AppSoundEffect.KEYPAD -> synthesizeClick(durationMs = 22, bodyStartHz = 265.0, bodyEndHz = 115.0, transientHz = 2180.0)
      AppSoundEffect.NAV_TAB -> synthesizeClick(durationMs = 24, bodyStartHz = 175.0, bodyEndHz = 78.0, transientHz = 1280.0)
      AppSoundEffect.DIAL_TICK -> synthesizeClick(durationMs = 14, bodyStartHz = 360.0, bodyEndHz = 180.0, transientHz = 2650.0)
      AppSoundEffect.TOGGLE_ON -> synthesizeTwoStepSwitch(firstHz = 940.0, secondHz = 1460.0)
      AppSoundEffect.TOGGLE_OFF -> synthesizeTwoStepSwitch(firstHz = 1260.0, secondHz = 780.0)
      AppSoundEffect.PATTERN_NODE -> synthesizePatternChime()
      AppSoundEffect.SUCCESS -> synthesizeSuccessChime()
      AppSoundEffect.ERROR -> synthesizeErrorThud()
    }
  }

  private fun synthesizeClick(
    durationMs: Int,
    bodyStartHz: Double,
    bodyEndHz: Double,
    transientHz: Double
  ): ShortArray {
    val sampleCount = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(sampleCount)
    var bodyPhase = 0.0
    for (i in 0 until sampleCount) {
      val t = i.toDouble() / SAMPLE_RATE
      val norm = i.toDouble() / sampleCount
      val attack = if (i < 16) i / 16.0 else 1.0
      val freq = bodyStartHz + (bodyEndHz - bodyStartHz) * norm
      bodyPhase += 2.0 * PI * freq / SAMPLE_RATE

      val body = 0.62 * exp(-t * 175.0) * sin(bodyPhase)
      val tick = 0.50 * exp(-t * 420.0) * (
        sin(2.0 * PI * transientHz * t) + 0.45 * sin(2.0 * PI * (transientHz * 1.62) * t)
      )
      val sample = attack * (body + tick) * 0.85
      out[i] = (sample * 31000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
    }
    return out
  }

  private fun synthesizeTwoStepSwitch(firstHz: Double, secondHz: Double): ShortArray {
    val durationMs = 36
    val sampleCount = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(sampleCount)
    for (i in 0 until sampleCount) {
      val t = i.toDouble() / SAMPLE_RATE
      val attack = if (i < 14) i / 14.0 else 1.0
      var s = 0.45 * exp(-t * 250.0) * sin(2.0 * PI * firstHz * t)
      if (t >= 0.012) {
        val dt = t - 0.012
        val a2 = if (dt < 0.0005) dt / 0.0005 else 1.0
        s += a2 * 0.58 * exp(-dt * 195.0) * (
          sin(2.0 * PI * secondHz * dt) + 0.35 * sin(2.0 * PI * (secondHz * 1.5) * dt)
        )
      }
      out[i] = (attack * s * 28000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
    }
    return out
  }

  private fun synthesizePatternChime(): ShortArray {
    val durationMs = 28
    val sampleCount = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(sampleCount)
    for (i in 0 until sampleCount) {
      val t = i.toDouble() / SAMPLE_RATE
      val attack = if (i < 18) i / 18.0 else 1.0
      val env = exp(-t * 160.0)
      val tone = 0.65 * sin(2.0 * PI * 987.77 * t) + 0.35 * sin(2.0 * PI * 1479.98 * t)
      out[i] = (attack * env * tone * 27000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
    }
    return out
  }

  private fun synthesizeSuccessChime(): ShortArray {
    val durationMs = 210
    val sampleCount = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(sampleCount)
    for (i in 0 until sampleCount) {
      val t = i.toDouble() / SAMPLE_RATE
      val a1 = if (i < 24) i / 24.0 else 1.0
      var s = a1 * 0.45 * exp(-t * 16.0) * (
        0.7 * sin(2.0 * PI * 1174.66 * t) + 0.3 * sin(2.0 * PI * 2349.32 * t)
      )
      if (t >= 0.068) {
        val dt = t - 0.068
        val a2 = if (dt < 0.001) dt / 0.001 else 1.0
        s += a2 * 0.55 * exp(-dt * 14.0) * (
          0.7 * sin(2.0 * PI * 1760.0 * dt) + 0.3 * sin(2.0 * PI * 2637.02 * dt)
        )
      }
      out[i] = (s * 26000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
    }
    return out
  }

  private fun synthesizeErrorThud(): ShortArray {
    val durationMs = 155
    val sampleCount = (SAMPLE_RATE * durationMs) / 1000
    val out = ShortArray(sampleCount)
    for (i in 0 until sampleCount) {
      val t = i.toDouble() / SAMPLE_RATE
      val a1 = if (i < 20) i / 20.0 else 1.0
      var s = a1 * 0.58 * exp(-t * 36.0) * (
        0.75 * sin(2.0 * PI * 168.0 * t) + 0.25 * sin(2.0 * PI * 336.0 * t)
      )
      if (t >= 0.062) {
        val dt = t - 0.062
        val a2 = if (dt < 0.001) dt / 0.001 else 1.0
        s += a2 * 0.62 * exp(-dt * 32.0) * (
          0.75 * sin(2.0 * PI * 124.0 * dt) + 0.25 * sin(2.0 * PI * 248.0 * dt)
        )
      }
      out[i] = (s * 27000.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
    }
    return out
  }

  private fun writeWavFile(target: File, pcm: ShortArray) {
    val dataSize = pcm.size * 2
    val header = ByteArrayOutputStream(44 + dataSize)
    fun writeStr(s: String) {
      for (ch in s) header.write(ch.code)
    }
    fun writeIntLE(v: Int) {
      header.write(v and 0xFF)
      header.write((v shr 8) and 0xFF)
      header.write((v shr 16) and 0xFF)
      header.write((v shr 24) and 0xFF)
    }
    fun writeShortLE(v: Int) {
      header.write(v and 0xFF)
      header.write((v shr 8) and 0xFF)
    }

    writeStr("RIFF")
    writeIntLE(36 + dataSize)
    writeStr("WAVE")
    writeStr("fmt ")
    writeIntLE(16) // PCM chunk size
    writeShortLE(1) // PCM format
    writeShortLE(1) // Mono
    writeIntLE(SAMPLE_RATE)
    writeIntLE(SAMPLE_RATE * 2)
    writeShortLE(2) // Block align
    writeShortLE(16) // Bits per sample
    writeStr("data")
    writeIntLE(dataSize)

    for (s in pcm) {
      val v = s.toInt()
      header.write(v and 0xFF)
      header.write((v shr 8) and 0xFF)
    }

    FileOutputStream(target).use { fos ->
      fos.write(header.toByteArray())
    }
  }

  companion object {
    private const val SAMPLE_RATE = 44100
    private const val SFX_CACHE_DIR = "lockora_sfx_v1"
    private const val GENERAL_CLICK_DEBOUNCE_MS = 28L
    private const val KEYPAD_DEBOUNCE_MS = 12L
    private const val DIAL_DEBOUNCE_MS = 18L

    private val initExecutor = Executors.newSingleThreadExecutor()

    @Volatile
    private var instance: AppSoundEngine? = null

    fun getInstance(context: Context): AppSoundEngine {
      return instance ?: synchronized(this) {
        instance ?: AppSoundEngine(context.applicationContext).also { instance = it }
      }
    }
  }
}
