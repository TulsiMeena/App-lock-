package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.rememberAppSoundPlayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Three distinct selectable visual treatments for the Golden Key Unlock experience.
 * Default is [REALISTIC_3D].
 */
enum class GoldenKeyUnlockStyle(
    val id: String,
    val title: String,
    val subtitle: String
) {
    REALISTIC_3D(
        id = "REALISTIC_3D",
        title = "Realistic 3D",
        subtitle = "Physically machined 24K golden key, brushed black-and-gold padlock, specular reflections & mechanical tumbler rotation"
    ),
    CINEMATIC(
        id = "CINEMATIC",
        title = "Cinematic",
        subtitle = "Dramatic volumetric golden god-rays, anamorphic lens bloom, rich multi-tier golden particle shower & deep shadow contrast"
    ),
    HOLOGRAPHIC(
        id = "HOLOGRAPHIC",
        title = "Holographic",
        subtitle = "Futuristic digital golden key, translucent holographic lock cylinder, cyan-and-gold laser scanning rings & sci-fi matrix particles"
    );

    companion object {
        fun fromId(id: String?): GoldenKeyUnlockStyle {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: REALISTIC_3D
        }
    }
}

/**
 * Selectable playback speeds for the Golden Key Unlock sequence.
 * Default is [FAST] (~900ms) for crisp, responsive unlocking without making the user wait.
 */
enum class GoldenKeyAnimationSpeed(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMs: Long
) {
    FAST(
        id = "FAST",
        title = "Fast",
        subtitle = "0.9s responsive unlock (Default)",
        durationMs = 900L
    ),
    NORMAL(
        id = "NORMAL",
        title = "Normal",
        subtitle = "1.35s balanced mechanical sequence",
        durationMs = 1350L
    ),
    CINEMATIC(
        id = "CINEMATIC",
        title = "Cinematic",
        subtitle = "1.85s full showcase sequence",
        durationMs = 1850L
    );

    companion object {
        fun fromId(id: String?): GoldenKeyAnimationSpeed {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: FAST
        }
    }
}

/**
 * Immutable snapshot of the user's Golden Key Unlock preferences.
 */
data class GoldenKeyUnlockConfig(
    val enabled: Boolean = true,
    val style: GoldenKeyUnlockStyle = GoldenKeyUnlockStyle.REALISTIC_3D,
    val particlesEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val speed: GoldenKeyAnimationSpeed = GoldenKeyAnimationSpeed.FAST
) {
    val effectiveDurationMs: Long
        get() = if (enabled) speed.durationMs else 150L
}

/**
 * Self-contained procedural PCM audio synthesizer for the Golden Key Unlock sequence.
 * Generates:
 * 1. Subtle metallic key movement shimmer
 * 2. Crisp keyhole insertion click
 * 3. Mechanical brass tumbler rotation ratchet
 * 4. Heavy shackle release & warm harmonic golden chime
 *
 * Strictly respects:
 * - [GoldenKeyUnlockConfig.soundEnabled]
 * - App-level `soundEffectsEnabled`
 * - Device ringer state (`AudioManager.RINGER_MODE_NORMAL`)
 */
object GoldenKeySoundSynthesizer {
    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun shouldPlaySound(
        context: Context,
        config: GoldenKeyUnlockConfig,
        appSoundEffectsEnabled: Boolean = true
    ): Boolean {
        if (!config.enabled || !config.soundEnabled || !appSoundEffectsEnabled) return false
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager == null || audioManager.ringerMode == AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) {
            false
        }
    }

    fun playUnlockSequenceSound(
        context: Context,
        config: GoldenKeyUnlockConfig,
        appSoundEffectsEnabled: Boolean = true
    ) {
        if (!shouldPlaySound(context, config, appSoundEffectsEnabled)) return

        audioScope.launch {
            try {
                val sampleRate = 24000
                val totalSeconds = (config.speed.durationMs.coerceIn(750L, 2000L) / 1000f)
                val numSamples = (sampleRate * totalSeconds).toInt()
                val pcm = ShortArray(numSamples)

                val isHolographic = config.style == GoldenKeyUnlockStyle.HOLOGRAPHIC
                val isCinematic = config.style == GoldenKeyUnlockStyle.CINEMATIC

                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    val norm = (t / totalSeconds).coerceIn(0f, 1f)
                    var sample = 0.0

                    // 1. Subtle metallic key movement whoosh/shimmer (norm 0.14..0.42)
                    if (norm in 0.14f..0.42f) {
                        val local = (norm - 0.14f) / 0.28f
                        val env = sin(local * PI).toFloat() * 0.14f
                        val freq = if (isHolographic) 1480.0 + 420.0 * local else 920.0 + 260.0 * local
                        sample += env * (
                            0.6 * sin(2.0 * PI * freq * t) +
                                0.4 * sin(2.0 * PI * (freq * 1.5) * t)
                            )
                    }

                    // 2. Crisp key insertion click into brass cylinder (norm 0.44..0.52)
                    if (norm in 0.44f..0.52f) {
                        val local = (norm - 0.44f) / 0.08f
                        val decay = exp(-local * 9.5)
                        val clickFreq = if (isHolographic) 2350.0 else 1680.0
                        sample += 0.42 * decay * (
                            sin(2.0 * PI * clickFreq * t) +
                                0.55 * sin(2.0 * PI * (clickFreq * 2.15) * t)
                            )
                    }

                    // 3. Mechanical tumbler rotation clicks (norm 0.55..0.74)
                    if (norm in 0.55f..0.74f) {
                        val local = (norm - 0.55f) / 0.19f
                        // 3 distinct tumbler pin ticks during 90-degree turn
                        val pinPhase = (local * 3.0) % 1.0
                        val pinDecay = exp(-pinPhase * 8.0)
                        val tumblerFreq = 640.0 + (local * 320.0)
                        sample += 0.34 * pinDecay * (
                            sin(2.0 * PI * tumblerFreq * t) +
                                0.45 * sin(2.0 * PI * (tumblerFreq * 2.4) * t)
                            )
                    }

                    // 4. Shackle release latch + warm 24K golden harmonic chord (norm 0.74..1.00)
                    if (norm >= 0.74f) {
                        val local = (norm - 0.74f) / 0.26f
                        val latchDecay = exp(-local * 12.0)
                        val chimeDecay = exp(-local * (if (isCinematic) 3.4 else 4.6))

                        // Mechanical shackle spring release thump + metallic ping
                        val springLatch = 0.38 * latchDecay * (
                            sin(2.0 * PI * 310.0 * t) +
                                0.5 * sin(2.0 * PI * 1920.0 * t)
                            )

                        // Golden major-9th resonant chime (D6, F#6, A6, E7)
                        val f1 = if (isHolographic) 1318.5 else 1174.66
                        val f2 = if (isHolographic) 1661.2 else 1479.98
                        val f3 = if (isHolographic) 1975.5 else 1760.00
                        val f4 = if (isHolographic) 2637.0 else 2637.02
                        val chime = 0.28 * chimeDecay * (
                            0.40 * sin(2.0 * PI * f1 * t) +
                                0.28 * sin(2.0 * PI * f2 * t) +
                                0.20 * sin(2.0 * PI * f3 * t) +
                                0.12 * sin(2.0 * PI * f4 * t)
                            )
                        sample += springLatch + chime
                    }

                    val clamped = (sample * 24500.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
                    pcm[i] = clamped
                }

                val bufferSize = maxOf(
                    pcm.size * 2,
                    AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                )

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay(config.speed.durationMs + 150L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Fail silently on environments without audio hardware (e.g. headless JVM tests)
            }
        }
    }
}

/**
 * Compute explicit progress values for each of the 8 steps of the Golden Key Unlock sequence
 * from a master normalized progress `p` in `0f..1f`.
 */
data class GoldenKeyStepProgress(
    val masterProgress: Float,
    val step1PinVerifiedGlow: Float,
    val step2GoldenAura: Float,
    val step3KeyAppearance: Float,
    val step4KeyApproach: Float,
    val step5KeyInsertion: Float,
    val step6KeyRotation: Float,
    val step7ShackleOpen: Float,
    val step8ParticleCompletion: Float
) {
    val activeStageLabel: String
        get() = when {
            masterProgress < 0.14f -> "PIN VERIFIED • GOLDEN AURA"
            masterProgress < 0.34f -> "24K GOLDEN KEY ENGAGING"
            masterProgress < 0.54f -> "ALIGNING & INSERTING KEY"
            masterProgress < 0.74f -> "ROTATING LOCK CYLINDER"
            masterProgress < 0.90f -> "RELEASING VAULT SHACKLE"
            else -> "UNLOCK COMPLETE"
        }

    companion object {
        private fun segment(p: Float, start: Float, end: Float): Float {
            if (end <= start) return 1f
            return ((p - start) / (end - start)).coerceIn(0f, 1f)
        }

        private fun smoothStep(x: Float): Float {
            val t = x.coerceIn(0f, 1f)
            return t * t * (3f - 2f * t)
        }

        fun fromMasterProgress(progress: Float): GoldenKeyStepProgress {
            val p = progress.coerceIn(0f, 1f)
            return GoldenKeyStepProgress(
                masterProgress = p,
                step1PinVerifiedGlow = smoothStep(segment(p, 0.00f, 0.14f)),
                step2GoldenAura = smoothStep(segment(p, 0.04f, 0.22f)),
                step3KeyAppearance = smoothStep(segment(p, 0.08f, 0.26f)),
                step4KeyApproach = smoothStep(segment(p, 0.16f, 0.44f)),
                step5KeyInsertion = smoothStep(segment(p, 0.40f, 0.58f)),
                step6KeyRotation = smoothStep(segment(p, 0.56f, 0.76f)),
                step7ShackleOpen = smoothStep(segment(p, 0.74f, 0.92f)),
                step8ParticleCompletion = smoothStep(segment(p, 0.76f, 1.00f))
            )
        }
    }
}

/**
 * Full-screen or container overlay that plays the 8-step Golden Key Unlock experience
 * after genuine PIN verification (or inside the Settings Preview modal).
 */
@Composable
fun GoldenKeyUnlockOverlay(
    visible: Boolean,
    config: GoldenKeyUnlockConfig,
    pinLength: Int = 4,
    appTitle: String? = null,
    isPreviewMode: Boolean = false,
    replayTrigger: Int = 0,
    onAnimationFinished: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val progressAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "golden_key_ambient")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    LaunchedEffect(visible, replayTrigger, config.style, config.speed, config.enabled) {
        if (visible && config.enabled) {
            progressAnim.snapTo(0f)
            GoldenKeySoundSynthesizer.playUnlockSequenceSound(
                context = context,
                config = config,
                appSoundEffectsEnabled = true
            )
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = config.speed.durationMs.toInt().coerceIn(650, 2400),
                    easing = FastOutSlowInEasing
                )
            )
            onAnimationFinished?.invoke()
        }
    }

    AnimatedVisibility(
        visible = visible && config.enabled,
        enter = fadeIn(tween(140)),
        exit = fadeOut(tween(180)),
        modifier = modifier
    ) {
        val steps = remember(progressAnim.value) {
            GoldenKeyStepProgress.fromMasterProgress(progressAnim.value)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5050507))
                .testTag(if (isPreviewMode) "golden_key_preview_canvas" else "golden_key_unlock_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawGoldenKeyUnlockFullStage(
                    steps = steps,
                    config = config,
                    ambientPhase = ambientPhase,
                    pinLength = pinLength.coerceIn(4, 8)
                )
            }

            // Top & Bottom Precision Typography HUD
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Status Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = Color(0xFF12100B).copy(alpha = 0.88f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (config.style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                                Color(0xFF38BDF8).copy(alpha = 0.65f)
                            } else {
                                Color(0xFFD4AF37).copy(alpha = 0.65f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (steps.step7ShackleOpen > 0.45f) Icons.Default.LockOpen else Icons.Default.Key,
                                contentDescription = null,
                                tint = if (config.style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                                    Color(0xFF7DD3FC)
                                } else {
                                    Color(0xFFFFDF73)
                                },
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isPreviewMode) {
                                    "GOLDEN KEY PREVIEW • ${config.style.title.uppercase()}"
                                } else {
                                    "GOLDEN KEY UNLOCK • ${config.style.title.uppercase()}"
                                },
                                color = Color(0xFFFDF6E2),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            )
                        }
                    }

                    if (!appTitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = appTitle,
                            color = Color(0xFFE5C158),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                // Bottom Live Mechanical Stage Readout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = steps.activeStageLabel,
                        color = if (config.style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                            Color(0xFF7DD3FC)
                        } else {
                            Color(0xFFFFDF73)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.8.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isPreviewMode) {
                            "Preview Mode Only • Security Lock Remains Active"
                        } else {
                            "PIN Verified • Opening Protected Application"
                        },
                        color = Color(0xFFB8A98A),
                        fontSize = 11.sp,
                        letterSpacing = 0.4.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Draws the complete full-screen 3D Golden Key Unlock scene:
 * - Deep matte-black background with subtle dark-marble charcoal & gold veining
 * - Style-specific atmospheric lighting (Realistic 3D specular, Cinematic volumetric god-rays, or Holographic laser grid)
 * - Verified golden PIN indicator jewel dots at the top of the lock stage
 * - Central 3D padlock + realistic golden key insertion, 90° axial rotation, shackle lift, and golden particle fade
 */
fun DrawScope.drawGoldenKeyUnlockFullStage(
    steps: GoldenKeyStepProgress,
    config: GoldenKeyUnlockConfig,
    ambientPhase: Float,
    pinLength: Int = 4
) {
    val w = size.width
    val h = size.height
    val minDim = min(w, h)
    val center = Offset(w * 0.5f, h * 0.50f)

    // 1. Deep Matte-Black Background with Subtle Dark-Marble Texture & Veining
    drawRect(
        brush = Brush.radialGradient(
            colors = when (config.style) {
                GoldenKeyUnlockStyle.REALISTIC_3D -> listOf(
                    Color(0xFF171410),
                    Color(0xFF0B0A09),
                    Color(0xFF040405)
                )
                GoldenKeyUnlockStyle.CINEMATIC -> listOf(
                    Color(0xFF231A0B),
                    Color(0xFF0E0B07),
                    Color(0xFF030304)
                )
                GoldenKeyUnlockStyle.HOLOGRAPHIC -> listOf(
                    Color(0xFF0A1924),
                    Color(0xFF060D14),
                    Color(0xFF030508)
                )
            },
            center = center,
            radius = minDim * 0.92f
        )
    )

    // Subtle dark-marble veins across the matte-black stone surface
    drawDarkMarbleVeining(
        style = config.style,
        auraIntensity = steps.step2GoldenAura,
        ambientPhase = ambientPhase
    )

    // 2. Style-Specific Atmospheric Depth (Cinematic God-Rays or Holographic Matrix Grid)
    when (config.style) {
        GoldenKeyUnlockStyle.CINEMATIC -> {
            drawCinematicVolumetricBeams(
                center = center,
                minDim = minDim,
                steps = steps,
                ambientPhase = ambientPhase
            )
        }
        GoldenKeyUnlockStyle.HOLOGRAPHIC -> {
            drawHolographicLaserField(
                center = center,
                minDim = minDim,
                steps = steps,
                ambientPhase = ambientPhase
            )
        }
        GoldenKeyUnlockStyle.REALISTIC_3D -> {
            // Restrained studio rim-light vignette
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFD4AF37).copy(alpha = 0.14f * steps.step2GoldenAura),
                        Color(0xFF8A6415).copy(alpha = 0.05f * steps.step2GoldenAura),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * 0.52f
                ),
                radius = minDim * 0.52f,
                center = center
            )
        }
    }

    // 3. Verified Golden PIN Indicator Jewels above the Padlock
    val indicatorY = (center.y - minDim * 0.34f).coerceAtLeast(h * 0.19f)
    drawVerifiedPinJewelIndicators(
        centerX = center.x,
        y = indicatorY,
        pinLength = pinLength,
        glowProgress = steps.step1PinVerifiedGlow,
        shackleOpen = steps.step7ShackleOpen,
        style = config.style
    )

    // 4. Core 3D Padlock + Realistic Golden Key + Shackle Release + Golden Particles
    drawGoldenKeyUnlock3D(
        center = center,
        lockRadius = minDim * 0.25f,
        unlockProgress = steps.masterProgress,
        style = config.style,
        particlesEnabled = config.particlesEnabled,
        ambientPhase = ambientPhase
    )
}

/**
 * Reusable high-precision 3D Golden Key & Padlock renderer that can be drawn both in the
 * full-screen [GoldenKeyUnlockOverlay] and inside compact lock hero headers.
 */
fun DrawScope.drawGoldenKeyUnlock3D(
    center: Offset,
    lockRadius: Float,
    unlockProgress: Float,
    style: GoldenKeyUnlockStyle = GoldenKeyUnlockStyle.REALISTIC_3D,
    particlesEnabled: Boolean = true,
    ambientPhase: Float = 0f
) {
    val steps = GoldenKeyStepProgress.fromMasterProgress(unlockProgress)
    val r = lockRadius

    val goldBright = Color(0xFFFFF3B0)
    val goldRich = Color(0xFFFFD56B)
    val goldClassic = Color(0xFFD4AF37)
    val goldDeep = Color(0xFF8A6415)
    val goldShadow = Color(0xFF3E2B07)
    val holoCyan = Color(0xFF38BDF8)
    val holoBright = Color(0xFFE0F2FE)

    // Step 2: Golden Halo & Backplate Illumination behind the Padlock
    val haloAlpha = (0.20f * steps.step2GoldenAura + 0.28f * steps.step7ShackleOpen).coerceIn(0f, 0.65f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = when (style) {
                GoldenKeyUnlockStyle.HOLOGRAPHIC -> listOf(
                    holoCyan.copy(alpha = haloAlpha),
                    goldClassic.copy(alpha = haloAlpha * 0.7f),
                    Color.Transparent
                )
                GoldenKeyUnlockStyle.CINEMATIC -> listOf(
                    goldBright.copy(alpha = haloAlpha * 1.25f),
                    goldClassic.copy(alpha = haloAlpha * 0.85f),
                    Color.Transparent
                )
                GoldenKeyUnlockStyle.REALISTIC_3D -> listOf(
                    goldRich.copy(alpha = haloAlpha * 0.85f),
                    goldDeep.copy(alpha = haloAlpha * 0.35f),
                    Color.Transparent
                )
            },
            center = center,
            radius = r * 1.75f
        ),
        radius = r * 1.75f,
        center = center
    )

    // Holographic orbital scanning rings when style == HOLOGRAPHIC
    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
        val scanAngle = (ambientPhase * 360f) + steps.step6KeyRotation * 120f
        rotate(degrees = scanAngle, pivot = center) {
            drawCircle(
                color = holoCyan.copy(alpha = 0.48f),
                radius = r * 1.28f,
                center = center,
                style = Stroke(
                    width = r * 0.025f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.18f, r * 0.10f), 0f)
                )
            )
        }
        rotate(degrees = -scanAngle * 0.7f, pivot = center) {
            drawCircle(
                color = goldRich.copy(alpha = 0.42f),
                radius = r * 1.14f,
                center = center,
                style = Stroke(
                    width = r * 0.018f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.09f, r * 0.14f), 0f)
                )
            )
        }
    }

    // Padlock dimensions
    val bodyW = r * 1.18f
    val bodyH = r * 1.04f
    val bodyTop = center.y - bodyH * 0.36f
    val bodyLeft = center.x - bodyW * 0.5f
    val bodyRect = Rect(bodyLeft, bodyTop, bodyLeft + bodyW, bodyTop + bodyH)
    val keyholeCenter = Offset(center.x, bodyTop + bodyH * 0.46f)

    // Drop shadow beneath the padlock for physical 3D grounding
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.76f),
                Color.Black.copy(alpha = 0.28f),
                Color.Transparent
            ),
            center = Offset(center.x, bodyRect.bottom + r * 0.18f),
            radius = bodyW * 0.65f
        ),
        topLeft = Offset(center.x - bodyW * 0.58f, bodyRect.bottom + r * 0.04f),
        size = Size(bodyW * 1.16f, r * 0.28f)
    )

    // Step 7: Heavy U-Shaped Shackle lifting upward and pivoting slightly on open
    val shackleLift = r * 0.34f * steps.step7ShackleOpen
    val shackleW = bodyW * 0.62f
    val shackleH = r * 0.68f
    val shackleStroke = r * 0.145f
    val shackleTopY = bodyTop - shackleH * 0.68f - shackleLift

    // Shackle outer shadow
    val shackleShadowPath = Path().apply {
        val leftX = center.x - shackleW * 0.5f
        val rightX = center.x + shackleW * 0.5f
        moveTo(leftX, bodyTop + r * 0.08f - shackleLift)
        lineTo(leftX, shackleTopY + shackleW * 0.5f)
        arcTo(
            rect = Rect(leftX, shackleTopY, rightX, shackleTopY + shackleW),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        lineTo(rightX, bodyTop - r * 0.02f - shackleLift * 0.35f)
    }
    drawPath(
        path = shackleShadowPath,
        color = Color.Black.copy(alpha = 0.68f),
        style = Stroke(width = shackleStroke * 1.22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Shackle metallic body (dark gunmetal core + 24K brushed gold bevels, or holographic cyan-gold)
    drawPath(
        path = shackleShadowPath,
        brush = when (style) {
            GoldenKeyUnlockStyle.HOLOGRAPHIC -> Brush.linearGradient(
                colors = listOf(
                    holoCyan.copy(alpha = 0.85f),
                    goldBright.copy(alpha = 0.90f),
                    holoCyan.copy(alpha = 0.75f)
                ),
                start = Offset(center.x - shackleW * 0.5f, shackleTopY),
                end = Offset(center.x + shackleW * 0.5f, bodyTop)
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF2A2622),
                    goldClassic,
                    goldBright,
                    Color(0xFF1E1B18),
                    goldDeep
                ),
                start = Offset(center.x - shackleW * 0.55f, shackleTopY),
                end = Offset(center.x + shackleW * 0.55f, bodyTop)
            )
        },
        style = Stroke(width = shackleStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Shackle specular inner highlight
    drawPath(
        path = shackleShadowPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                goldBright.copy(alpha = 0.88f),
                goldClassic.copy(alpha = 0.35f),
                Color.Transparent
            ),
            startY = shackleTopY,
            endY = bodyTop
        ),
        style = Stroke(width = shackleStroke * 0.24f, cap = StrokeCap.Round)
    )

    // Shackle release golden burst at the right shackle port when Step 7 triggers
    if (steps.step7ShackleOpen > 0.04f) {
        val portLightAlpha = (steps.step7ShackleOpen * (1.15f - steps.step8ParticleCompletion * 0.5f)).coerceIn(0f, 1f)
        val rightPort = Offset(center.x + shackleW * 0.5f, bodyTop)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f * portLightAlpha),
                    goldBright.copy(alpha = 0.75f * portLightAlpha),
                    goldClassic.copy(alpha = 0.30f * portLightAlpha),
                    Color.Transparent
                ),
                center = rightPort,
                radius = r * (0.28f + 0.26f * steps.step7ShackleOpen)
            ),
            radius = r * (0.28f + 0.26f * steps.step7ShackleOpen),
            center = rightPort
        )
    }

    // Padlock Body: Matte-Black Forged Chassis with Polished 24K Gold Chamfered Edges
    val cornerRadius = CornerRadius(r * 0.18f, r * 0.18f)

    // Outer 24K Gold Beveled Frame
    drawRoundRect(
        brush = when (style) {
            GoldenKeyUnlockStyle.HOLOGRAPHIC -> Brush.linearGradient(
                colors = listOf(
                    holoCyan.copy(alpha = 0.72f),
                    goldRich.copy(alpha = 0.85f),
                    holoCyan.copy(alpha = 0.65f)
                ),
                start = bodyRect.topLeft,
                end = bodyRect.bottomRight
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    goldBright,
                    goldClassic,
                    goldDeep,
                    goldRich,
                    goldShadow
                ),
                start = bodyRect.topLeft,
                end = bodyRect.bottomRight
            )
        },
        topLeft = bodyRect.topLeft,
        size = bodyRect.size,
        cornerRadius = cornerRadius
    )

    // Inner Matte-Black / Charcoal Brushed Armor Plate (or translucent hologram core)
    val inset = r * 0.055f
    val innerRect = Rect(
        bodyRect.left + inset,
        bodyRect.top + inset,
        bodyRect.right - inset,
        bodyRect.bottom - inset
    )
    val innerCorner = CornerRadius(r * 0.14f, r * 0.14f)

    drawRoundRect(
        brush = when (style) {
            GoldenKeyUnlockStyle.HOLOGRAPHIC -> Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0B2234).copy(alpha = 0.84f),
                    Color(0xFF06131E).copy(alpha = 0.90f),
                    Color(0xFF0B2538).copy(alpha = 0.86f)
                ),
                startY = innerRect.top,
                endY = innerRect.bottom
            )
            else -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFF22201E),
                    Color(0xFF121110),
                    Color(0xFF09090A),
                    Color(0xFF191714)
                ),
                start = innerRect.topLeft,
                end = innerRect.bottomRight
            )
        },
        topLeft = innerRect.topLeft,
        size = innerRect.size,
        cornerRadius = innerCorner
    )

    // Subtle brushed metal / holographic horizontal scanlines inside padlock body
    val innerClip = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = innerRect,
                cornerRadius = innerCorner
            )
        )
    }
    clipPath(innerClip) {
        val stripeCount = 14
        for (i in 0..stripeCount) {
            val y = innerRect.top + (innerRect.height * i / stripeCount.toFloat())
            drawLine(
                color = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                    holoCyan.copy(alpha = if (i % 2 == 0) 0.14f else 0.05f)
                } else {
                    goldClassic.copy(alpha = if (i % 3 == 0) 0.055f else 0.02f)
                },
                start = Offset(innerRect.left, y),
                end = Offset(innerRect.right, y),
                strokeWidth = 1.2f
            )
        }

        // Diagonal specular reflection across the black-and-gold armor face
        val sheenOffset = (steps.step2GoldenAura * 0.35f + steps.step6KeyRotation * 0.45f)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (style == GoldenKeyUnlockStyle.CINEMATIC) 0.22f else 0.13f),
                    goldRich.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                start = Offset(innerRect.left - innerRect.width * 0.2f, innerRect.top),
                end = Offset(innerRect.right, innerRect.bottom)
            ),
            start = Offset(innerRect.left + innerRect.width * sheenOffset * 0.3f, innerRect.top),
            end = Offset(innerRect.left + innerRect.width * (0.55f + sheenOffset * 0.3f), innerRect.bottom),
            strokeWidth = r * 0.26f
        )
    }

    // Precision Golden Corner Rivets on Padlock Face
    val rivetOffset = r * 0.14f
    val rivetPositions = listOf(
        Offset(innerRect.left + rivetOffset, innerRect.top + rivetOffset),
        Offset(innerRect.right - rivetOffset, innerRect.top + rivetOffset),
        Offset(innerRect.left + rivetOffset, innerRect.bottom - rivetOffset),
        Offset(innerRect.right - rivetOffset, innerRect.bottom - rivetOffset)
    )
    rivetPositions.forEach { pos ->
        drawCircle(
            color = Color.Black.copy(alpha = 0.7f),
            radius = r * 0.036f,
            center = pos + Offset(1f, 1.5f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(goldBright, goldClassic, goldDeep),
                center = pos - Offset(r * 0.01f, r * 0.01f),
                radius = r * 0.036f
            ),
            radius = r * 0.032f,
            center = pos
        )
    }

    // Central Revolving Lock Cylinder Escutcheon around Keyhole
    val cylinderRadius = r * 0.27f
    val cylinderRotationDeg = steps.step6KeyRotation * 90f

    // Outer fixed golden bezel ring
    drawCircle(
        brush = Brush.sweepGradient(
            colors = listOf(
                goldBright,
                goldClassic,
                goldDeep,
                goldRich,
                goldBright
            ),
            center = keyholeCenter
        ),
        radius = cylinderRadius * 1.14f,
        center = keyholeCenter
    )
    drawCircle(
        color = Color(0xFF0E0D0C),
        radius = cylinderRadius * 0.98f,
        center = keyholeCenter
    )

    // Rotating inner brass plug + keyhole slot (rotates 90 degrees during Step 6)
    rotate(degrees = cylinderRotationDeg, pivot = keyholeCenter) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                    listOf(Color(0xFF103048), Color(0xFF081A28), holoCyan.copy(alpha = 0.55f))
                } else {
                    listOf(Color(0xFF3A2E14), Color(0xFF1D170B), Color(0xFF0A0805))
                },
                center = keyholeCenter,
                radius = cylinderRadius * 0.92f
            ),
            radius = cylinderRadius * 0.92f,
            center = keyholeCenter
        )

        // Precision degree tick marks on cylinder face
        for (tick in 0 until 12) {
            val angleRad = (tick * 30.0) * PI / 180.0
            val p1 = Offset(
                keyholeCenter.x + cos(angleRad).toFloat() * cylinderRadius * 0.74f,
                keyholeCenter.y + sin(angleRad).toFloat() * cylinderRadius * 0.74f
            )
            val p2 = Offset(
                keyholeCenter.x + cos(angleRad).toFloat() * cylinderRadius * 0.88f,
                keyholeCenter.y + sin(angleRad).toFloat() * cylinderRadius * 0.88f
            )
            drawLine(
                color = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                    holoCyan.copy(alpha = 0.65f)
                } else {
                    goldClassic.copy(alpha = 0.65f)
                },
                start = p1,
                end = p2,
                strokeWidth = r * 0.014f,
                cap = StrokeCap.Round
            )
        }

        // Keyhole upper circular bore & lower warded blade slot
        val slotW = cylinderRadius * 0.24f
        val slotH = cylinderRadius * 0.62f
        drawCircle(
            color = Color(0xFF040405),
            radius = cylinderRadius * 0.24f,
            center = keyholeCenter - Offset(0f, cylinderRadius * 0.10f)
        )
        drawRoundRect(
            color = Color(0xFF040405),
            topLeft = Offset(keyholeCenter.x - slotW * 0.5f, keyholeCenter.y - cylinderRadius * 0.10f),
            size = Size(slotW, slotH),
            cornerRadius = CornerRadius(slotW * 0.3f, slotW * 0.3f)
        )

        // Internal golden/cyan illumination glowing out of the keyhole as PIN is verified & key inserts
        val keyholeGlow = (0.35f * steps.step2GoldenAura + 0.65f * steps.step5KeyInsertion).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoBright else goldBright,
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoCyan.copy(alpha = 0.55f) else goldClassic.copy(alpha = 0.55f),
                    Color.Transparent
                ),
                center = keyholeCenter,
                radius = cylinderRadius * 0.58f
            ),
            radius = cylinderRadius * 0.58f,
            center = keyholeCenter,
            alpha = keyholeGlow * 0.75f
        )
    }

    // Torque arc around the keyhole showing mechanical 90-degree rotation progress (Step 6)
    if (steps.step6KeyRotation > 0.01f) {
        val arcRadius = cylinderRadius * 1.30f
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoCyan else goldClassic,
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoBright else goldBright
                ),
                center = keyholeCenter
            ),
            startAngle = -90f,
            sweepAngle = 90f * steps.step6KeyRotation,
            useCenter = false,
            topLeft = Offset(keyholeCenter.x - arcRadius, keyholeCenter.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = r * 0.042f, cap = StrokeCap.Round)
        )
    }

    // =========================================================================
    // Steps 3, 4, 5 & 6: Realistic 3D Golden Key (Materialize, Approach, Insert, Rotate)
    // =========================================================================
    if (steps.step3KeyAppearance > 0.01f) {
        val keyAlpha = (steps.step3KeyAppearance * (1f - steps.step8ParticleCompletion * 0.25f)).coerceIn(0f, 1f)

        // Key approaches horizontally from the left toward the keyhole, then inserts cleanly into the cylinder
        val startDistance = r * 1.48f
        val approachOffset = startDistance * (1f - steps.step4KeyApproach)
        val insertionDepth = r * 0.52f * steps.step5KeyInsertion

        // Tip of the key reaches the keyhole at the end of Step 4, and slides inside the cylinder during Step 5
        val keyTipX = keyholeCenter.x - approachOffset + insertionDepth * 0.22f
        val keyCenterY = keyholeCenter.y

        // Visible blade length shrinks smoothly as the toothed bit slides deep inside the keyhole cylinder
        val fullBladeLength = r * 0.88f
        val visibleBladeLength = (fullBladeLength * (1f - 0.68f * steps.step5KeyInsertion)).coerceAtLeast(r * 0.24f)
        val collarX = keyTipX - visibleBladeLength
        val bowCenterX = collarX - r * 0.36f
        val bowCenter = Offset(bowCenterX, keyCenterY)

        // Axial 3D rotation simulation during Step 6:
        // As the key turns 90 degrees around its horizontal shaft axis, the ornate vertical bow foreshortens
        // in 3D perspective and its specular highlight shifts convincingly!
        val turnRad = (steps.step6KeyRotation * (PI / 2.0)).toFloat()
        val bowVerticalScale = (abs(cos(turnRad.toDouble())).toFloat() * 0.68f + 0.32f)
        val bitVerticalScale = (1f - 0.72f * steps.step5KeyInsertion) * (1f - 0.45f * steps.step6KeyRotation)

        // Key drop shadow on the padlock face
        drawLine(
            color = Color.Black.copy(alpha = 0.55f * keyAlpha),
            start = Offset(bowCenterX, keyCenterY + r * 0.06f),
            end = Offset(keyTipX.coerceAtMost(keyholeCenter.x), keyCenterY + r * 0.06f),
            strokeWidth = r * 0.11f,
            cap = StrokeCap.Round
        )

        // Clip the tip of the key at the keyhole center so insertion looks physically inside the bore
        val keyClipRect = Rect(
            left = 0f,
            top = 0f,
            right = (keyholeCenter.x + r * 0.03f).coerceAtMost(size.width),
            bottom = size.height
        )
        val keyClipPath = Path().apply { addRect(keyClipRect) }

        clipPath(keyClipPath) {
            // 1. Precision-Milled Key Teeth (Bitting Notches) near the tip of the blade
            if (bitVerticalScale > 0.06f) {
                val bitBaseLeft = keyTipX - visibleBladeLength * 0.58f
                val toothWidths = floatArrayOf(0.09f, 0.08f, 0.10f, 0.08f)
                val toothHeights = floatArrayOf(0.18f, 0.11f, 0.21f, 0.14f)
                var cursorX = bitBaseLeft
                for (tIdx in toothWidths.indices) {
                    val tw = r * toothWidths[tIdx]
                    val th = r * toothHeights[tIdx] * bitVerticalScale
                    if (cursorX + tw < keyholeCenter.x + r * 0.02f) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                                    listOf(holoBright.copy(alpha = keyAlpha), holoCyan.copy(alpha = keyAlpha * 0.8f))
                                } else {
                                    listOf(
                                        goldRich.copy(alpha = keyAlpha),
                                        goldClassic.copy(alpha = keyAlpha),
                                        goldDeep.copy(alpha = keyAlpha)
                                    )
                                },
                                startY = keyCenterY,
                                endY = keyCenterY + th
                            ),
                            topLeft = Offset(cursorX, keyCenterY + r * 0.02f),
                            size = Size(tw * 0.82f, th),
                            cornerRadius = CornerRadius(r * 0.015f, r * 0.015f)
                        )
                    }
                    cursorX += tw
                }
            }

            // 2. Cylindrical Key Shaft / Blade with Milled Keyway Groove
            val shaftHeight = r * 0.105f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                        listOf(
                            holoBright.copy(alpha = keyAlpha),
                            goldBright.copy(alpha = keyAlpha * 0.9f),
                            holoCyan.copy(alpha = keyAlpha * 0.8f)
                        )
                    } else {
                        listOf(
                            goldBright.copy(alpha = keyAlpha),
                            goldRich.copy(alpha = keyAlpha),
                            goldClassic.copy(alpha = keyAlpha),
                            goldDeep.copy(alpha = keyAlpha)
                        )
                    },
                    startY = keyCenterY - shaftHeight * 0.5f,
                    endY = keyCenterY + shaftHeight * 0.5f
                ),
                topLeft = Offset(collarX, keyCenterY - shaftHeight * 0.5f),
                size = Size((keyTipX - collarX).coerceAtLeast(r * 0.1f), shaftHeight),
                cornerRadius = CornerRadius(shaftHeight * 0.45f, shaftHeight * 0.45f)
            )

            // Milled fuller groove along the key blade
            drawLine(
                color = goldShadow.copy(alpha = 0.72f * keyAlpha),
                start = Offset(collarX + r * 0.05f, keyCenterY),
                end = Offset((keyTipX - r * 0.05f).coerceAtLeast(collarX + r * 0.06f), keyCenterY),
                strokeWidth = shaftHeight * 0.22f,
                cap = StrokeCap.Round
            )
        }

        // 3. Machined Golden Key Collar / Shoulder Stop Ring
        val collarW = r * 0.095f
        val collarH = r * 0.24f * (0.75f + 0.25f * bowVerticalScale)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    goldBright.copy(alpha = keyAlpha),
                    goldClassic.copy(alpha = keyAlpha),
                    goldDeep.copy(alpha = keyAlpha),
                    goldRich.copy(alpha = keyAlpha)
                ),
                startY = keyCenterY - collarH * 0.5f,
                endY = keyCenterY + collarH * 0.5f
            ),
            topLeft = Offset(collarX - collarW * 0.5f, keyCenterY - collarH * 0.5f),
            size = Size(collarW, collarH),
            cornerRadius = CornerRadius(collarW * 0.4f, collarW * 0.4f)
        )

        // 4. Ornate 3D Golden Key Bow (Handle) with 3D Perspective Foreshortening during Rotation
        val bowRx = r * 0.30f
        val bowRy = r * 0.32f * bowVerticalScale
        val bowTopLeft = Offset(bowCenter.x - bowRx, bowCenter.y - bowRy)
        val bowSize = Size(bowRx * 2f, bowRy * 2f)

        // Outer bow ring shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.58f * keyAlpha),
            topLeft = bowTopLeft + Offset(r * 0.02f, r * 0.03f),
            size = bowSize,
            style = Stroke(width = r * 0.095f)
        )

        // Outer 24K Gold Bow Ring
        drawOval(
            brush = Brush.linearGradient(
                colors = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                    listOf(
                        holoBright.copy(alpha = keyAlpha),
                        goldBright.copy(alpha = keyAlpha),
                        holoCyan.copy(alpha = keyAlpha * 0.85f),
                        goldClassic.copy(alpha = keyAlpha)
                    )
                } else {
                    listOf(
                        goldBright.copy(alpha = keyAlpha),
                        goldRich.copy(alpha = keyAlpha),
                        goldClassic.copy(alpha = keyAlpha),
                        goldDeep.copy(alpha = keyAlpha),
                        goldBright.copy(alpha = keyAlpha)
                    )
                },
                start = bowTopLeft,
                end = Offset(bowTopLeft.x + bowSize.width, bowTopLeft.y + bowSize.height)
            ),
            topLeft = bowTopLeft,
            size = bowSize,
            style = Stroke(width = r * 0.088f)
        )

        // Inner decorative royal filigree spokes inside the key bow
        val innerRx = bowRx * 0.58f
        val innerRy = bowRy * 0.58f
        drawOval(
            color = goldRich.copy(alpha = 0.85f * keyAlpha),
            topLeft = Offset(bowCenter.x - innerRx, bowCenter.y - innerRy),
            size = Size(innerRx * 2f, innerRy * 2f),
            style = Stroke(width = r * 0.032f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoBright else goldBright,
                    goldClassic,
                    goldDeep
                ),
                center = bowCenter,
                radius = r * 0.09f
            ),
            radius = r * 0.075f,
            center = bowCenter,
            alpha = keyAlpha
        )
    }

    // Insertion & Rotation Specular Spark at the Keyhole (Steps 5 & 6)
    val keyholeSpark = maxOf(
        1f - abs(steps.step5KeyInsertion - 0.75f) * 3f,
        steps.step6KeyRotation * (1f - steps.step7ShackleOpen * 0.5f)
    ).coerceIn(0f, 1f)

    if (keyholeSpark > 0.05f) {
        val sparkRadius = r * (0.20f + 0.22f * keyholeSpark)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f * keyholeSpark),
                    (if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) holoCyan else goldBright).copy(alpha = 0.65f * keyholeSpark),
                    Color.Transparent
                ),
                center = keyholeCenter,
                radius = sparkRadius
            ),
            radius = sparkRadius,
            center = keyholeCenter
        )
    }

    // =========================================================================
    // Step 8: Subtle Golden Particles & Completion Shimmer (when enabled)
    // =========================================================================
    if (particlesEnabled && steps.masterProgress > 0.10f) {
        drawGoldenUnlockParticles(
            center = center,
            lockRadius = r,
            steps = steps,
            style = style,
            ambientPhase = ambientPhase
        )
    }
}

private fun DrawScope.drawDarkMarbleVeining(
    style: GoldenKeyUnlockStyle,
    auraIntensity: Float,
    ambientPhase: Float
) {
    val w = size.width
    val h = size.height
    val veinColor = when (style) {
        GoldenKeyUnlockStyle.HOLOGRAPHIC -> Color(0xFF38BDF8).copy(alpha = 0.05f + 0.04f * auraIntensity)
        GoldenKeyUnlockStyle.CINEMATIC -> Color(0xFFD4AF37).copy(alpha = 0.07f + 0.06f * auraIntensity)
        GoldenKeyUnlockStyle.REALISTIC_3D -> Color(0xFFC59B27).copy(alpha = 0.045f + 0.035f * auraIntensity)
    }
    val charcoalVein = Color(0xFF26231F).copy(alpha = 0.32f)

    for (v in 0 until 7) {
        val path = Path()
        val startY = h * (0.10f + v * 0.13f)
        path.moveTo(0f, startY)
        val segments = 6
        for (s in 1..segments) {
            val x = w * (s / segments.toFloat())
            val wave = sin((s * 1.3 + v * 0.9 + ambientPhase * 0.4)).toFloat() * (h * 0.035f)
            val y = startY + (s * h * 0.02f * (if (v % 2 == 0) 1f else -1f)) + wave
            path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = charcoalVein,
            style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = veinColor,
            style = Stroke(width = 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawCinematicVolumetricBeams(
    center: Offset,
    minDim: Float,
    steps: GoldenKeyStepProgress,
    ambientPhase: Float
) {
    val beamAlpha = (0.12f + 0.24f * steps.step2GoldenAura + 0.28f * steps.step7ShackleOpen).coerceIn(0f, 0.58f)
    val rayCount = 10
    for (i in 0 until rayCount) {
        val baseAngle = (i * (360f / rayCount)) + ambientPhase * 18f + steps.step6KeyRotation * 24f
        rotate(degrees = baseAngle, pivot = center) {
            val beamPath = Path().apply {
                moveTo(center.x, center.y)
                lineTo(center.x - minDim * 0.12f, center.y - minDim * 0.95f)
                lineTo(center.x + minDim * 0.12f, center.y - minDim * 0.95f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFE58F).copy(alpha = beamAlpha * 0.55f),
                        Color(0xFFD4AF37).copy(alpha = beamAlpha * 0.20f),
                        Color.Transparent
                    ),
                    startY = center.y,
                    endY = center.y - minDim * 0.95f
                )
            )
        }
    }

    // Horizontal anamorphic golden lens flare on key rotation & shackle release
    val flareIntensity = (steps.step6KeyRotation * 0.5f + steps.step7ShackleOpen * 0.8f).coerceIn(0f, 1f)
    if (flareIntensity > 0.05f) {
        val flareWidth = size.width * (0.45f + 0.45f * flareIntensity)
        val flareHeight = minDim * 0.028f
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFD4AF37).copy(alpha = 0.38f * flareIntensity),
                    Color(0xFFFFF8DC).copy(alpha = 0.78f * flareIntensity),
                    Color(0xFFD4AF37).copy(alpha = 0.38f * flareIntensity),
                    Color.Transparent
                ),
                startX = center.x - flareWidth * 0.5f,
                endX = center.x + flareWidth * 0.5f
            ),
            topLeft = Offset(center.x - flareWidth * 0.5f, center.y - flareHeight * 0.5f),
            size = Size(flareWidth, flareHeight)
        )
    }
}

private fun DrawScope.drawHolographicLaserField(
    center: Offset,
    minDim: Float,
    steps: GoldenKeyStepProgress,
    ambientPhase: Float
) {
    val gridAlpha = (0.14f + 0.18f * steps.step2GoldenAura).coerceIn(0f, 0.35f)
    val ringRadii = floatArrayOf(0.36f, 0.50f, 0.66f)
    ringRadii.forEachIndexed { idx, factor ->
        drawCircle(
            color = if (idx % 2 == 0) {
                Color(0xFF38BDF8).copy(alpha = gridAlpha)
            } else {
                Color(0xFFFFD56B).copy(alpha = gridAlpha * 0.85f)
            },
            radius = minDim * factor,
            center = center,
            style = Stroke(width = 1.3f)
        )
    }

    // Vertical laser scan bar sweeping across the holographic padlock
    val scanNorm = (ambientPhase * 2f + steps.masterProgress) % 1f
    val scanY = center.y - minDim * 0.42f + (minDim * 0.84f * scanNorm)
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF38BDF8).copy(alpha = 0.45f),
                Color(0xFFFFDF73).copy(alpha = 0.65f),
                Color(0xFF38BDF8).copy(alpha = 0.45f),
                Color.Transparent
            ),
            startX = center.x - minDim * 0.45f,
            endX = center.x + minDim * 0.45f
        ),
        start = Offset(center.x - minDim * 0.45f, scanY),
        end = Offset(center.x + minDim * 0.45f, scanY),
        strokeWidth = 2.4f
    )
}

private fun DrawScope.drawVerifiedPinJewelIndicators(
    centerX: Float,
    y: Float,
    pinLength: Int,
    glowProgress: Float,
    shackleOpen: Float,
    style: GoldenKeyUnlockStyle
) {
    val count = pinLength.coerceIn(4, 8)
    val spacing = 28.dp.toPx()
    val totalWidth = (count - 1) * spacing
    val startX = centerX - totalWidth * 0.5f
    val dotRadius = 6.5.dp.toPx()

    for (i in 0 until count) {
        val cx = startX + i * spacing
        val dotCenter = Offset(cx, y)
        val pulse = (glowProgress * (1f + 0.18f * shackleOpen)).coerceIn(0f, 1.2f)

        // Outer golden/cyan aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                        Color(0xFF38BDF8).copy(alpha = 0.55f * glowProgress)
                    } else {
                        Color(0xFFFFD56B).copy(alpha = 0.60f * glowProgress)
                    },
                    Color.Transparent
                ),
                center = dotCenter,
                radius = dotRadius * 2.5f * pulse
            ),
            radius = dotRadius * 2.5f * pulse,
            center = dotCenter
        )

        // Beveled 24K gold indicator jewel
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC) {
                    listOf(Color.White, Color(0xFF7DD3FC), Color(0xFFD4AF37))
                } else {
                    listOf(Color(0xFFFFF8DC), Color(0xFFFFD56B), Color(0xFFB38728))
                },
                center = dotCenter - Offset(dotRadius * 0.25f, dotRadius * 0.25f),
                radius = dotRadius * 1.2f
            ),
            radius = dotRadius,
            center = dotCenter
        )
    }
}

private fun DrawScope.drawGoldenUnlockParticles(
    center: Offset,
    lockRadius: Float,
    steps: GoldenKeyStepProgress,
    style: GoldenKeyUnlockStyle,
    ambientPhase: Float
) {
    val particleCount = when (style) {
        GoldenKeyUnlockStyle.CINEMATIC -> 34
        GoldenKeyUnlockStyle.HOLOGRAPHIC -> 28
        GoldenKeyUnlockStyle.REALISTIC_3D -> 20
    }

    // Fade gently at the very end of Step 8 so transition to the unlocked app is clean
    val completionFade = if (steps.masterProgress > 0.88f) {
        ((1f - steps.masterProgress) / 0.12f).coerceIn(0.15f, 1f)
    } else {
        1f
    }

    for (i in 0 until particleCount) {
        val seed = (i * 37 + 13) % 100 / 100f
        val baseAngle = (i * (360f / particleCount) + seed * 24f) * (PI / 180.0)
        val burstBoost = steps.step6KeyRotation * 0.35f + steps.step7ShackleOpen * 0.85f
        val orbitRadius = lockRadius * (0.68f + seed * 0.65f + burstBoost * (0.45f + seed * 0.45f))
        val swirlAngle = baseAngle + (steps.masterProgress * 0.8f + ambientPhase * 0.3f) * (if (i % 2 == 0) 1.0 else -1.0)

        val px = center.x + cos(swirlAngle).toFloat() * orbitRadius
        val py = center.y + sin(swirlAngle).toFloat() * orbitRadius - (steps.step7ShackleOpen * lockRadius * 0.18f * seed)
        val pos = Offset(px, py)

        val pAlpha = ((0.35f + 0.65f * steps.step2GoldenAura) * completionFade * (0.5f + 0.5f * seed)).coerceIn(0f, 1f)
        val pRadius = lockRadius * (if (style == GoldenKeyUnlockStyle.CINEMATIC) 0.032f else 0.024f) * (0.55f + seed * 0.75f)

        val pColor = when (style) {
            GoldenKeyUnlockStyle.HOLOGRAPHIC -> if (i % 2 == 0) Color(0xFF7DD3FC) else Color(0xFFFFDF73)
            GoldenKeyUnlockStyle.CINEMATIC -> if (i % 3 == 0) Color(0xFFFFF8DC) else Color(0xFFFFD56B)
            GoldenKeyUnlockStyle.REALISTIC_3D -> Color(0xFFE5C158)
        }

        // Soft particle glow
        drawCircle(
            color = pColor.copy(alpha = pAlpha * 0.35f),
            radius = pRadius * 2.2f,
            center = pos
        )

        if (style == GoldenKeyUnlockStyle.HOLOGRAPHIC && i % 3 == 0) {
            // Digital diamond/sparkle node for Holographic mode
            drawRect(
                color = pColor.copy(alpha = pAlpha),
                topLeft = Offset(pos.x - pRadius * 0.8f, pos.y - pRadius * 0.8f),
                size = Size(pRadius * 1.6f, pRadius * 1.6f)
            )
        } else {
            drawCircle(
                color = pColor.copy(alpha = pAlpha),
                radius = pRadius,
                center = pos
            )
        }
    }
}

// ============================================================================
// SETTINGS CARD & INTERACTIVE PREVIEW DIALOG FOR GENERAL SETTINGS SCREEN
// ============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoldenKeySettingsCard(
    config: GoldenKeyUnlockConfig,
    onEnabledChange: (Boolean) -> Unit,
    onStyleChange: (GoldenKeyUnlockStyle) -> Unit,
    onParticlesChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onSpeedChange: (GoldenKeyAnimationSpeed) -> Unit,
    onPreviewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldAccent = Color(0xFFD4AF37)
    val goldBright = Color(0xFFFFDF73)
    val (soundEngine, view) = rememberAppSoundPlayer()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_golden_key_unlock_settings"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF100F0D)
        ),
        border = BorderStroke(1.2.dp, goldAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Title Banner + Mini Live Emblem
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF2B210C), Color(0xFF14110B))
                                )
                            )
                            .border(1.dp, goldAccent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = "Golden Key Unlock",
                            tint = goldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Golden Key Unlock",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFDF6E2)
                            )
                            Surface(
                                color = goldAccent.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, goldAccent.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "3D VAULT",
                                    color = goldBright,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Realistic 3D golden key & padlock animation after PIN verification",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFBDB29B)
                        )
                    }
                }
            }

            HorizontalDivider(color = goldAccent.copy(alpha = 0.18f))

            // Control 1: Enable Unlock Animation (ON/OFF toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEnabledChange(!config.enabled) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Enable Unlock Animation",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF9F4E8)
                    )
                    Text(
                        text = if (config.enabled) {
                            "Plays 3D Golden Key sequence after valid PIN"
                        } else {
                            "Instant app transition without key animation"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA89F8D)
                    )
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { enabled ->
                        soundEngine.playToggle(view, enabled)
                        onEnabledChange(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF14110A),
                        checkedTrackColor = goldAccent,
                        uncheckedThumbColor = Color(0xFF9E9E9E),
                        uncheckedTrackColor = Color(0xFF262421)
                    ),
                    modifier = Modifier.testTag("switch_golden_key_enabled")
                )
            }

            // Control 2: Unlock Style (Realistic 3D, Cinematic, Holographic)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Unlock Style",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = goldBright
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldenKeyUnlockStyle.entries.forEach { styleOption ->
                        val selected = config.style == styleOption
                        FilterChip(
                            selected = selected,
                            onClick = { onStyleChange(styleOption) },
                            label = {
                                Text(
                                    text = styleOption.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = goldAccent.copy(alpha = 0.25f),
                                selectedLabelColor = goldBright,
                                selectedLeadingIconColor = goldBright,
                                containerColor = Color(0xFF1A1815),
                                labelColor = Color(0xFFD5CCB8)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Color(0xFF3A342B),
                                selectedBorderColor = goldAccent
                            ),
                            modifier = Modifier.testTag("chip_golden_key_style_${styleOption.id}")
                        )
                    }
                }

                Text(
                    text = config.style.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB3A890)
                )
            }

            // Control 3: Golden Particles (ON/OFF toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onParticlesChange(!config.particlesEnabled) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Golden Particles",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF9F4E8)
                    )
                    Text(
                        text = "Subtle 24K golden particle shimmer around the lock",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA89F8D)
                    )
                }
                Switch(
                    checked = config.particlesEnabled,
                    onCheckedChange = { enabled ->
                        soundEngine.playToggle(view, enabled)
                        onParticlesChange(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF14110A),
                        checkedTrackColor = goldAccent
                    ),
                    modifier = Modifier.testTag("switch_golden_key_particles")
                )
            }

            // Control 4: Unlock Sound (ON/OFF toggle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSoundChange(!config.soundEnabled) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Unlock Sound",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF9F4E8)
                        )
                        Text(
                            text = "Metallic key insertion, tumbler rotation & lock release chime",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA89F8D)
                        )
                    }
                }
                Switch(
                    checked = config.soundEnabled,
                    onCheckedChange = { enabled ->
                        soundEngine.playToggle(view, enabled)
                        onSoundChange(enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF14110A),
                        checkedTrackColor = goldAccent
                    ),
                    modifier = Modifier.testTag("switch_golden_key_sound")
                )
            }

            // Control 5: Animation Speed (Fast, Normal, Cinematic)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = goldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Animation Speed",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = goldBright
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoldenKeyAnimationSpeed.entries.forEach { speedOption ->
                        val selected = config.speed == speedOption
                        FilterChip(
                            selected = selected,
                            onClick = { onSpeedChange(speedOption) },
                            label = {
                                Text(
                                    text = speedOption.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = goldAccent.copy(alpha = 0.25f),
                                selectedLabelColor = goldBright,
                                selectedLeadingIconColor = goldBright,
                                containerColor = Color(0xFF1A1815),
                                labelColor = Color(0xFFD5CCB8)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Color(0xFF3A342B),
                                selectedBorderColor = goldAccent
                            ),
                            modifier = Modifier.testTag("chip_golden_key_speed_${speedOption.id}")
                        )
                    }
                }

                Text(
                    text = config.speed.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB3A890)
                )
            }

            // Control 6: Preview Animation Button
            Button(
                onClick = onPreviewClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = goldAccent,
                    contentColor = Color(0xFF120E06)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_preview_golden_key_unlock")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Preview Animation (${config.style.title})",
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

/**
 * Interactive Preview Modal that plays the selected Golden Key Unlock animation
 * without unlocking any protected app or altering security state.
 */
@Composable
fun GoldenKeyPreviewDialog(
    config: GoldenKeyUnlockConfig,
    onStyleSelect: (GoldenKeyUnlockStyle) -> Unit,
    onDismiss: () -> Unit
) {
    var replayCounter by remember { mutableIntStateOf(0) }
    val (soundEngine, view) = rememberAppSoundPlayer()
    val previewConfig = remember(config, replayCounter) {
        // Always show the visual preview when user clicks Preview Animation
        config.copy(enabled = true)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF2040406))
                .testTag("dialog_golden_key_preview")
        ) {
            GoldenKeyUnlockOverlay(
                visible = true,
                config = previewConfig,
                pinLength = 4,
                appTitle = "Protected Vault Preview",
                isPreviewMode = true,
                replayTrigger = replayCounter,
                onAnimationFinished = null,
                modifier = Modifier.fillMaxSize()
            )

            // Top-right close button
            IconButton(
                onClick = {
                    soundEngine.playClick(view)
                    onDismiss()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA1A1814))
                    .testTag("btn_close_golden_key_preview")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Preview",
                    tint = Color(0xFFFFDF73)
                )
            }

            // Bottom style switcher & replay controls
            Surface(
                color = Color(0xE612100C),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        GoldenKeyUnlockStyle.entries.forEach { styleOption ->
                            val selected = config.style == styleOption
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onStyleSelect(styleOption)
                                    replayCounter++
                                },
                                label = {
                                    Text(
                                        text = styleOption.title,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFD4AF37).copy(alpha = 0.28f),
                                    selectedLabelColor = Color(0xFFFFDF73),
                                    containerColor = Color(0xFF1C1914),
                                    labelColor = Color(0xFFD5CCB8)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { replayCounter++ },
                            border = BorderStroke(1.dp, Color(0xFFD4AF37)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFDF73)),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_replay_golden_key_preview")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Replay", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD4AF37),
                                contentColor = Color(0xFF141008)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Done", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
