package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Returns true if the style belongs to the 20 Live Background Animation + 3D Lock Styles (IDs 141..160).
 */
fun Pin3DStyle.isLiveBgAnimated20Style(): Boolean =
  this.category == PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS ||
    this.category == PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS

/**
 * Composable live 60fps background animation layer for the 20 Live-BG 3D Lock Styles (141..160).
 * Uses `withFrameNanos` on real devices/emulators for silky 60fps procedural shader animation,
 * while staying deterministic on Robolectric JVM tests so `waitForIdle()` never blocks.
 */
@Composable
fun LivePinBackgroundAnimationLayer(
  style: Pin3DStyle,
  enteredPinLength: Int,
  lastPressedDigit: String?,
  reducedMotion: Boolean = false,
  modifier: Modifier = Modifier
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  val themeRepo = remember(context) { com.example.data.ThemeRepository.getInstance(context) }
  val batterySaver = themeRepo.batterySaverEnabled.value
  val isLowRamDevice = remember(context) {
    val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
    am?.isLowRamDevice == true
  }
  val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }
  val effectiveReducedMotion = reducedMotion || batterySaver || isLowRamDevice
  var animTimeSec by remember(style) { mutableFloatStateOf(1.45f) }

  LaunchedEffect(style, effectiveReducedMotion, isRobolectric) {
    if (!effectiveReducedMotion && !isRobolectric) {
      val startNanos = withFrameNanos { it }
      while (true) {
        val nowNanos = withFrameNanos { it }
        animTimeSec = ((nowNanos - startNanos) / 1_000_000_000f) + 1.45f
      }
    } else {
      animTimeSec = 1.45f + enteredPinLength * 0.35f
    }
  }

  val tapPulse = remember { Animatable(0f) }
  LaunchedEffect(enteredPinLength, lastPressedDigit) {
    if (enteredPinLength > 0 && !effectiveReducedMotion && !isRobolectric) {
      tapPulse.snapTo(1f)
      tapPulse.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
      )
    } else {
      tapPulse.snapTo(0f)
    }
  }

  val isDedicatedLive20 = style.isLiveBgAnimated20Style()

  Canvas(modifier = modifier.fillMaxSize()) {
    if (isDedicatedLive20) {
      drawRect(brush = getLiveAnimatedSurfaceBrush(style))
      drawLiveAnimatedBackground(
        style = style,
        timeSec = animTimeSec + enteredPinLength * 0.25f,
        energyPulse = tapPulse.value
      )
    } else {
      // Subtle ambient moving background aura & floating light motes for all other lock styles
      val w = size.width
      val h = size.height
      val primary = Color(style.accentColorHex)
      val secondary = Color(style.secondaryAccentHex)
      val t = animTimeSec + enteredPinLength * 0.18f

      val orb1 = Offset(
        x = w * (0.30f + 0.16f * sin(t * 0.52f)),
        y = h * (0.26f + 0.12f * cos(t * 0.44f))
      )
      val orb2 = Offset(
        x = w * (0.72f + 0.15f * cos(t * 0.48f)),
        y = h * (0.68f + 0.13f * sin(t * 0.56f))
      )

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            primary.copy(alpha = 0.15f + 0.08f * tapPulse.value),
            secondary.copy(alpha = 0.05f),
            Color.Transparent
          ),
          center = orb1,
          radius = w * 0.55f
        ),
        radius = w * 0.55f,
        center = orb1
      )

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            secondary.copy(alpha = 0.14f + 0.07f * tapPulse.value),
            primary.copy(alpha = 0.04f),
            Color.Transparent
          ),
          center = orb2,
          radius = w * 0.58f
        ),
        radius = w * 0.58f,
        center = orb2
      )

      // 16 gently drifting ambient particles
      for (i in 0 until 16) {
        val sx = ((i * 37 + 19) % 100) / 100f
        val sy = ((i * 67 + 31) % 100) / 100f
        val spd = 0.32f + (i % 4) * 0.10f
        val px = (w * sx + sin(t * spd + i) * 28f + w) % w
        val py = (h * sy + cos(t * (spd * 0.9f) + i * 1.4f) * 24f + h) % h
        val alpha = 0.20f + 0.30f * ((sin(t * 1.5f + i) + 1f) * 0.5f)
        val rad = (1.5f + (i % 3) * 1.0f).dp.toPx()

        drawCircle(
          color = (if (i % 2 == 0) primary else secondary).copy(alpha = alpha),
          radius = rad,
          center = Offset(px, py)
        )
      }
    }
  }
}

/**
 * Returns the base surface gradient brush for each of the 20 Live Background Animation Lock Styles (141..160).
 */
fun getLiveAnimatedSurfaceBrush(style: Pin3DStyle): Brush {
  return when (style) {
    // Category 14: Cosmic & Elemental Live BG Locks (141..150)
    Pin3DStyle.GARGANTUA_BLACK_HOLE_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF281305), Color(0xFF0B0604), Color(0xFF040308))
    )
    Pin3DStyle.AURORA_BOREALIS_POLAR_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF041E1E), Color(0xFF061028), Color(0xFF030712))
    )
    Pin3DStyle.NEBULA_SUPERNOVA_STORM_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF280B3A), Color(0xFF120624), Color(0xFF05030E))
    )
    Pin3DStyle.SOLAR_ECLIPSE_CORONA_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF2B1604), Color(0xFF0E0704), Color(0xFF030306))
    )
    Pin3DStyle.LIQUID_MERCURY_FERROFLUID_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF1A222D), Color(0xFF0B0F16), Color(0xFF05070B))
    )
    Pin3DStyle.THUNDERSTORM_CYBER_RAIN_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF091526), Color(0xFF050B14), Color(0xFF0C182B))
    )
    Pin3DStyle.VOLCANIC_MAGMA_RIFT_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF240904), Color(0xFF110503), Color(0xFF2E0D04))
    )
    Pin3DStyle.ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF041C2C), Color(0xFF020E1A), Color(0xFF031824))
    )
    Pin3DStyle.QUANTUM_DNA_HELIX_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF061E24), Color(0xFF070C20), Color(0xFF1E0826))
    )
    Pin3DStyle.MATRIX_CODE_TUNNEL_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF031A0B), Color(0xFF010B05), Color(0xFF04220E))
    )

    // Category 15: Cyber, Kinetic & Portal Live BG Locks (151..160)
    Pin3DStyle.LASER_GRID_CORRIDOR_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF220610), Color(0xFF080A16), Color(0xFF051A28))
    )
    Pin3DStyle.SYNTHWAVE_RETRO_SUNRUNNER_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF28082C), Color(0xFF120624), Color(0xFF061428))
    )
    Pin3DStyle.SWISS_TOURBILLON_PERPETUAL_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF261D0C), Color(0xFF100D08), Color(0xFF090C14))
    )
    Pin3DStyle.STEAMPUNK_STEAM_PISTON_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF241608), Color(0xFF120B05), Color(0xFF1C1209))
    )
    Pin3DStyle.CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF1E140B), Color(0xFF0C0F16), Color(0xFF181210))
    )
    Pin3DStyle.HYDRAULIC_12BOLT_PISTON_LIVE_BG -> Brush.verticalGradient(
      listOf(Color(0xFF182028), Color(0xFF0B0E13), Color(0xFF141B22))
    )
    Pin3DStyle.ELDRITCH_MANDALA_SHIELD_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF2A1404), Color(0xFF120804), Color(0xFF07050A))
    )
    Pin3DStyle.PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF1E1030), Color(0xFF0B0818), Color(0xFF081A2C))
    )
    Pin3DStyle.STARGATE_WORMHOLE_PORTAL_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF06263A), Color(0xFF041020), Color(0xFF090D18))
    )
    Pin3DStyle.NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG -> Brush.radialGradient(
      listOf(Color(0xFF1E092E), Color(0xFF080A1C), Color(0xFF041E28))
    )
    else -> Brush.verticalGradient(listOf(Color(0xFF0A1024), Color(0xFF040712)))
  }
}

/**
 * Draws the procedural shader/Canvas background for each of the 20 Live Background Animation styles (141..160).
 */
fun DrawScope.drawLiveAnimatedBackground(
  style: Pin3DStyle,
  timeSec: Float = 1.45f,
  energyPulse: Float = 0f
) {
  val w = size.width
  val h = size.height
  val cx = w * 0.5f
  val cy = h * 0.5f
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)
  val boost = 1f + energyPulse * 0.45f

  when (style) {
    // 141. Supermassive Black Hole (Gargantua) Lock
    Pin3DStyle.GARGANTUA_BLACK_HOLE_LIVE_BG -> {
      val bhCenter = Offset(cx, h * 0.52f)
      val bhRadius = size.minDimension * 0.22f
      // Relativistic spinning accretion disk halos
      rotate(degrees = timeSec * 22f, pivot = bhCenter) {
        for (ring in 0..5) {
          val r = bhRadius * (1.25f + ring * 0.28f)
          drawOval(
            brush = Brush.sweepGradient(
              colors = listOf(
                Color(0xFFFFEDD5).copy(alpha = 0.28f * boost),
                primary.copy(alpha = 0.42f * boost),
                secondary.copy(alpha = 0.18f),
                Color.Transparent,
                primary.copy(alpha = 0.35f * boost),
                Color(0xFFFFEDD5).copy(alpha = 0.28f * boost)
              ),
              center = bhCenter
            ),
            topLeft = Offset(bhCenter.x - r * 1.35f, bhCenter.y - r * 0.42f),
            size = Size(r * 2.7f, r * 0.84f),
            style = Stroke(width = (8f - ring).dp.toPx())
          )
        }
      }
      // Gravitational lensing photon ring
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color.Black,
            Color.Black,
            Color(0xFFFFF7ED).copy(alpha = 0.65f * boost),
            primary.copy(alpha = 0.38f),
            Color.Transparent
          ),
          center = bhCenter,
          radius = bhRadius * 1.48f
        ),
        radius = bhRadius * 1.48f,
        center = bhCenter
      )
      // Inflowing starlight particles spiraling into event horizon
      for (p in 0 until 24) {
        val phase = ((timeSec * 0.35f + p / 24f) % 1f)
        val dist = bhRadius * (2.6f - phase * 1.7f)
        val ang = (p * 15f + timeSec * 48f + (1f - phase) * 120f) * (PI / 180f).toFloat()
        val px = bhCenter.x + cos(ang) * dist
        val py = bhCenter.y + sin(ang) * dist * 0.72f
        drawCircle(
          color = if (p % 2 == 0) Color(0xFFFFF7ED) else primary,
          radius = (1.5f + (1f - phase) * 2.2f).dp.toPx(),
          center = Offset(px, py),
          alpha = (0.25f + phase * 0.65f).coerceAtMost(1f)
        )
      }
    }

    // 142. Aurora Borealis Polar Glass Lock
    Pin3DStyle.AURORA_BOREALIS_POLAR_LIVE_BG -> {
      // Twinkling arctic stars
      for (s in 0 until 28) {
        val sx = ((s * 97) % 100) / 100f * w
        val sy = ((s * 53) % 65) / 100f * h
        val twinkle = (0.35f + 0.65f * kotlin.math.abs(sin(timeSec * 2.2f + s)))
        drawCircle(
          color = Color.White.copy(alpha = 0.65f * twinkle),
          radius = (1.1f + (s % 2) * 0.8f).dp.toPx(),
          center = Offset(sx, sy)
        )
      }
      // Flowing Northern Lights sine-wave curtains
      for (ribbon in 0..3) {
        val ribbonColor = when (ribbon) {
          0 -> Color(0xFF10B981)
          1 -> Color(0xFF00F5D4)
          2 -> Color(0xFFA855F7)
          else -> Color(0xFF38BDF8)
        }
        val baseY = h * (0.16f + ribbon * 0.14f)
        val path = Path()
        val steps = 28
        for (i in 0..steps) {
          val x = (w / steps) * i
          val wave = sin(i * 0.32f + timeSec * (1.4f + ribbon * 0.3f)) * 28.dp.toPx() +
            cos(i * 0.18f - timeSec * 0.9f) * 16.dp.toPx()
          val y = baseY + wave
          if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
          path = path,
          brush = Brush.verticalGradient(
            listOf(ribbonColor.copy(alpha = 0.48f * boost), ribbonColor.copy(alpha = 0.08f))
          ),
          style = Stroke(width = (22 - ribbon * 3).dp.toPx(), cap = StrokeCap.Round)
        )
      }
    }

    // 143. Nebula Supernova Particle Storm Lock
    Pin3DStyle.NEBULA_SUPERNOVA_STORM_LIVE_BG -> {
      for (cloud in 0..3) {
        val ang = (timeSec * (12f + cloud * 5f) + cloud * 90f) * (PI / 180f).toFloat()
        val ox = cx + cos(ang) * w * 0.16f
        val oy = cy + sin(ang) * h * 0.14f
        val cColor = if (cloud % 2 == 0) primary else secondary
        drawCircle(
          brush = Brush.radialGradient(
            listOf(cColor.copy(alpha = 0.34f * boost), Color.Transparent),
            center = Offset(ox, oy),
            radius = w * 0.55f
          ),
          radius = w * 0.55f,
          center = Offset(ox, oy)
        )
      }
      // Expanding supernova shockwave rings & star particles
      val shockPhase = (timeSec * 0.45f) % 1f
      drawCircle(
        color = Color.White.copy(alpha = (1f - shockPhase) * 0.45f * boost),
        radius = size.minDimension * (0.15f + shockPhase * 0.55f),
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
      )
      for (i in 0 until 32) {
        val a = (i * 11.25f + timeSec * 14f) * (PI / 180f).toFloat()
        val r = ((i * 37f + timeSec * 60f) % (size.minDimension * 0.6f))
        drawCircle(
          color = if (i % 3 == 0) Color(0xFFFDE047) else primary,
          radius = 1.8.dp.toPx(),
          center = Offset(cx + cos(a) * r, cy + sin(a) * r),
          alpha = 0.72f
        )
      }
    }

    // 144. Solar Eclipse Corona Flare Lock
    Pin3DStyle.SOLAR_ECLIPSE_CORONA_LIVE_BG -> {
      val sunCenter = Offset(cx, h * 0.53f)
      val moonR = size.minDimension * 0.25f
      // Animated solar corona plasma rays
      for (ray in 0 until 36) {
        val deg = ray * 10f + timeSec * 8f
        val rad = deg * (PI / 180f).toFloat()
        val flareLen = moonR * (1.28f + 0.32f * kotlin.math.abs(sin(timeSec * 2.5f + ray * 0.7f)) * boost)
        drawLine(
          brush = Brush.linearGradient(
            listOf(Color(0xFFFFF7ED), primary.copy(alpha = 0.65f), Color.Transparent),
            start = Offset(sunCenter.x + cos(rad) * moonR * 0.96f, sunCenter.y + sin(rad) * moonR * 0.96f),
            end = Offset(sunCenter.x + cos(rad) * flareLen, sunCenter.y + sin(rad) * flareLen)
          ),
          start = Offset(sunCenter.x + cos(rad) * moonR * 0.96f, sunCenter.y + sin(rad) * moonR * 0.96f),
          end = Offset(sunCenter.x + cos(rad) * flareLen, sunCenter.y + sin(rad) * flareLen),
          strokeWidth = 3.2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
      // Pitch-black lunar occlusion disc
      drawCircle(color = Color(0xFF040407), radius = moonR, center = sunCenter)
      // Diamond-ring eclipse flash on rim
      val diamondAng = (timeSec * 25f - 45f) * (PI / 180f).toFloat()
      val dx = sunCenter.x + cos(diamondAng) * moonR
      val dy = sunCenter.y + sin(diamondAng) * moonR
      drawCircle(
        brush = Brush.radialGradient(
          listOf(Color.White, primary, Color.Transparent),
          center = Offset(dx, dy),
          radius = 36.dp.toPx()
        ),
        radius = 36.dp.toPx(),
        center = Offset(dx, dy)
      )
    }

    // 145. Liquid Mercury Ferrofluid Magnetic Lock
    Pin3DStyle.LIQUID_MERCURY_FERROFLUID_LIVE_BG -> {
      val center = Offset(cx, h * 0.54f)
      val baseR = size.minDimension * 0.28f
      for (layer in 0..2) {
        val path = Path()
        val points = 72
        for (i in 0..points) {
          val ang = (i.toFloat() / points) * (2f * PI.toFloat())
          val spike = sin(ang * 12f + timeSec * (3.2f + layer)) * 14.dp.toPx() * boost +
            cos(ang * 6f - timeSec * 2.1f) * 8.dp.toPx()
          val r = baseR * (0.75f + layer * 0.22f) + spike
          val px = center.x + cos(ang) * r
          val py = center.y + sin(ang) * r
          if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
          path = path,
          brush = Brush.sweepGradient(
            listOf(
              Color(0xFFF8FAFC).copy(alpha = 0.26f),
              Color(0xFF475569).copy(alpha = 0.35f),
              primary.copy(alpha = 0.28f),
              Color(0xFF0F172A).copy(alpha = 0.55f),
              Color(0xFFF8FAFC).copy(alpha = 0.26f)
            ),
            center = center
          ),
          style = Stroke(width = (3.5f - layer * 0.8f).dp.toPx())
        )
      }
    }

    // 146. Thunderstorm Cyber Rain & Glass Droplet Lock
    Pin3DStyle.THUNDERSTORM_CYBER_RAIN_LIVE_BG -> {
      // Periodic lightning flash in upper sky
      val flashAlpha = kotlin.math.max(0f, sin(timeSec * 3.8f) - 0.72f) * 1.8f + energyPulse * 0.45f
      if (flashAlpha > 0.02f) {
        drawRect(color = primary.copy(alpha = flashAlpha.coerceAtMost(0.35f)))
      }
      // Falling rain streaks & glass droplets
      for (drop in 0 until 34) {
        val rx = ((drop * 73) % 100) / 100f * w
        val speed = 220f + (drop % 5) * 55f
        val ry = ((drop * 137f + timeSec * speed) % (h + 60f)) - 30f
        val len = (18 + (drop % 4) * 7).dp.toPx()
        drawLine(
          brush = Brush.verticalGradient(
            listOf(Color.Transparent, primary.copy(alpha = 0.55f), Color.White.copy(alpha = 0.75f)),
            startY = ry,
            endY = ry + len
          ),
          start = Offset(rx, ry),
          end = Offset(rx - 4.dp.toPx(), ry + len),
          strokeWidth = 1.5.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
      // Water ripple circles expanding across glass
      for (rIdx in 0..2) {
        val rPhase = ((timeSec * 0.55f + rIdx * 0.33f) % 1f)
        val rCenter = Offset(
          w * (0.25f + rIdx * 0.25f),
          h * (0.35f + (rIdx % 2) * 0.28f)
        )
        drawCircle(
          color = primary.copy(alpha = (1f - rPhase) * 0.42f * boost),
          radius = (12f + rPhase * 85f).dp.toPx(),
          center = rCenter,
          style = Stroke(width = 1.4.dp.toPx())
        )
      }
    }

    // 147. Volcanic Magma Tectonic Rift Lock
    Pin3DStyle.VOLCANIC_MAGMA_RIFT_LIVE_BG -> {
      val pulse = 0.65f + 0.35f * sin(timeSec * 2.8f)
      // Glowing tectonic magma fissures
      for (v in 0..6) {
        val path = Path()
        val startX = (w / 6f) * v
        path.moveTo(startX, 0f)
        for (seg in 1..8) {
          val sy = (h / 8f) * seg
          val sx = startX + sin(seg * 1.3f + v + timeSec * 1.2f) * 26.dp.toPx()
          path.lineTo(sx, sy)
        }
        drawPath(
          path = path,
          color = Color(0xFFEA580C).copy(alpha = 0.32f * pulse * boost),
          style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
          path = path,
          color = Color(0xFFFDE047).copy(alpha = 0.68f * pulse * boost),
          style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
      }
      // Rising fire embers
      for (e in 0 until 24) {
        val ex = ((e * 61) % 100) / 100f * w + sin(timeSec * 2f + e) * 10.dp.toPx()
        val ey = h - ((e * 97f + timeSec * 95f) % h)
        drawCircle(
          color = if (e % 2 == 0) Color(0xFFFDE047) else Color(0xFFF97316),
          radius = (1.6f + (e % 3) * 0.9f).dp.toPx(),
          center = Offset(ex, ey),
          alpha = (ey / h).coerceIn(0.15f, 0.85f)
        )
      }
    }

    // 148. Abyssal Bioluminescent Deep Ocean Lock
    Pin3DStyle.ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG -> {
      // Underwater caustic light beams from surface
      for (beam in 0..5) {
        val bx = w * (0.12f + beam * 0.16f) + sin(timeSec * 1.1f + beam) * 18.dp.toPx()
        drawLine(
          brush = Brush.verticalGradient(
            listOf(primary.copy(alpha = 0.24f * boost), Color.Transparent)
          ),
          start = Offset(bx, 0f),
          end = Offset(bx + (beam - 2.5f) * 35.dp.toPx(), h * 0.85f),
          strokeWidth = 28.dp.toPx()
        )
      }
      // Floating bioluminescent plankton & sonar wave
      for (p in 0 until 26) {
        val px = ((p * 83) % 100) / 100f * w + cos(timeSec * 1.4f + p) * 12.dp.toPx()
        val py = ((p * 67) % 100) / 100f * h + sin(timeSec * 1.2f + p) * 12.dp.toPx()
        val glow = 0.4f + 0.6f * kotlin.math.abs(sin(timeSec * 2f + p))
        drawCircle(
          color = if (p % 2 == 0) primary else secondary,
          radius = (2.2f + (p % 3)).dp.toPx(),
          center = Offset(px, py),
          alpha = 0.72f * glow
        )
      }
    }

    // 149. Quantum DNA Double-Helix Lock
    Pin3DStyle.QUANTUM_DNA_HELIX_LIVE_BG -> {
      val rungs = 20
      for (i in 0..rungs) {
        val y = (h / rungs) * i
        val phase = i * 0.42f + timeSec * 2.4f
        val x1 = cx + sin(phase) * (w * 0.28f)
        val x2 = cx - sin(phase) * (w * 0.28f)
        // Base-pair rung connecting the two strands
        drawLine(
          brush = Brush.horizontalGradient(
            listOf(primary.copy(alpha = 0.48f * boost), secondary.copy(alpha = 0.48f * boost))
          ),
          start = Offset(x1, y),
          end = Offset(x2, y),
          strokeWidth = 2.dp.toPx()
        )
        drawCircle(color = primary, radius = 4.5.dp.toPx(), center = Offset(x1, y))
        drawCircle(color = secondary, radius = 4.5.dp.toPx(), center = Offset(x2, y))
      }
    }

    // 150. Matrix Digital Rain & 3D Code Tunnel Lock
    Pin3DStyle.MATRIX_CODE_TUNNEL_LIVE_BG -> {
      val cols = 16
      val colW = w / cols
      for (c in 0 until cols) {
        val x = colW * c + colW * 0.5f
        val headY = ((c * 149f + timeSec * (160f + (c % 4) * 45f)) % (h + 120f)) - 60f
        for (trail in 0..8) {
          val ty = headY - trail * 16.dp.toPx()
          if (ty in 0f..h) {
            val alpha = (1f - trail / 9f) * 0.72f * boost
            drawRoundRect(
              color = if (trail == 0) Color.White else primary.copy(alpha = alpha),
              topLeft = Offset(x - 3.dp.toPx(), ty),
              size = Size(6.dp.toPx(), 10.dp.toPx()),
              cornerRadius = CornerRadius(2.dp.toPx())
            )
          }
        }
      }
      // 3D perspective code tunnel frames
      for (f in 1..4) {
        val depth = ((timeSec * 0.35f + f * 0.25f) % 1f)
        val fw = w * (0.2f + depth * 0.78f)
        val fh = h * (0.2f + depth * 0.78f)
        drawRoundRect(
          color = primary.copy(alpha = (1f - depth) * 0.35f),
          topLeft = Offset(cx - fw / 2f, cy - fh / 2f),
          size = Size(fw, fh),
          cornerRadius = CornerRadius(14.dp.toPx()),
          style = Stroke(width = 1.2.dp.toPx())
        )
      }
    }

    // 151. Laser Grid Security Vault Corridor Lock
    Pin3DStyle.LASER_GRID_CORRIDOR_LIVE_BG -> {
      // 3D Vault Corridor perspective lines
      val vanish = Offset(cx, h * 0.38f)
      for (c in -4..4) {
        drawLine(
          color = secondary.copy(alpha = 0.22f),
          start = vanish,
          end = Offset(cx + c * (w * 0.22f), h),
          strokeWidth = 1.2.dp.toPx()
        )
        drawLine(
          color = secondary.copy(alpha = 0.16f),
          start = vanish,
          end = Offset(cx + c * (w * 0.22f), 0f),
          strokeWidth = 1.dp.toPx()
        )
      }
      // Sweeping red & cyan security laser tripwires
      for (beam in 0..5) {
        val sweepY = h * (0.18f + 0.72f * kotlin.math.abs(sin(timeSec * (1.1f + beam * 0.22f) + beam)))
        val tilt = sin(timeSec * 1.6f + beam) * 45.dp.toPx()
        val laserColor = if (beam % 2 == 0) primary else secondary
        drawLine(
          color = laserColor.copy(alpha = 0.32f * boost),
          start = Offset(0f, sweepY - tilt),
          end = Offset(w, sweepY + tilt),
          strokeWidth = 6.dp.toPx()
        )
        drawLine(
          color = Color.White.copy(alpha = 0.85f),
          start = Offset(0f, sweepY - tilt),
          end = Offset(w, sweepY + tilt),
          strokeWidth = 1.4.dp.toPx()
        )
      }
    }

    // 152. Synthwave Retro-Grid Sunrunner Lock
    Pin3DStyle.SYNTHWAVE_RETRO_SUNRUNNER_LIVE_BG -> {
      val horizonY = h * 0.44f
      val sunR = size.minDimension * 0.24f
      // Segmented retro synthwave sun
      drawCircle(
        brush = Brush.verticalGradient(
          listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFEC4899)),
          startY = horizonY - sunR * 1.4f,
          endY = horizonY + sunR * 0.4f
        ),
        radius = sunR,
        center = Offset(cx, horizonY - sunR * 0.35f)
      )
      for (slice in 0..4) {
        val sy = horizonY - sunR * 0.2f + slice * 9.dp.toPx()
        drawLine(
          color = Color(0xFF120624),
          start = Offset(cx - sunR, sy),
          end = Offset(cx + sunR, sy),
          strokeWidth = (2 + slice).dp.toPx()
        )
      }
      // Scrolling 3D neon magenta perspective floor grid
      drawLine(color = secondary, start = Offset(0f, horizonY), end = Offset(w, horizonY), strokeWidth = 2.dp.toPx())
      for (i in -6..6) {
        drawLine(
          color = primary.copy(alpha = 0.42f * boost),
          start = Offset(cx + i * (w * 0.04f), horizonY),
          end = Offset(cx + i * (w * 0.26f), h),
          strokeWidth = 1.3.dp.toPx()
        )
      }
      val scrollOffset = (timeSec * 0.65f) % 1f
      for (r in 0..7) {
        val norm = ((r + scrollOffset) / 8f)
        val ry = horizonY + (h - horizonY) * (norm * norm)
        drawLine(
          color = secondary.copy(alpha = (0.2f + norm * 0.55f) * boost),
          start = Offset(0f, ry),
          end = Offset(w, ry),
          strokeWidth = 1.4.dp.toPx()
        )
      }
    }

    // 153. Swiss Skeleton Tourbillon Perpetual Lock
    Pin3DStyle.SWISS_TOURBILLON_PERPETUAL_LIVE_BG -> {
      // Geneva stripes (Côtes de Genève)
      for (i in 0..16) {
        val x = (w / 16f) * i
        drawLine(
          color = Color.White.copy(alpha = 0.035f),
          start = Offset(x, 0f),
          end = Offset(x, h),
          strokeWidth = 8.dp.toPx()
        )
      }
      // 3 Rotating skeleton watch escapement gears in background
      val gearSpecs = listOf(
        Triple(Offset(cx, h * 0.32f), size.minDimension * 0.24f, timeSec * 24f),
        Triple(Offset(w * 0.25f, h * 0.62f), size.minDimension * 0.18f, -timeSec * 32f),
        Triple(Offset(w * 0.75f, h * 0.62f), size.minDimension * 0.18f, timeSec * 32f)
      )
      gearSpecs.forEach { (gCenter, gRad, gRot) ->
        rotate(degrees = gRot, pivot = gCenter) {
          drawCircle(
            color = primary.copy(alpha = 0.32f * boost),
            radius = gRad,
            center = gCenter,
            style = Stroke(width = 4.dp.toPx())
          )
          for (t in 0 until 18) {
            val a = (t * 20f) * (PI / 180f).toFloat()
            drawLine(
              color = primary.copy(alpha = 0.42f * boost),
              start = Offset(gCenter.x + cos(a) * (gRad - 3.dp.toPx()), gCenter.y + sin(a) * (gRad - 3.dp.toPx())),
              end = Offset(gCenter.x + cos(a) * (gRad + 6.dp.toPx()), gCenter.y + sin(a) * (gRad + 6.dp.toPx())),
              strokeWidth = 3.5.dp.toPx()
            )
          }
        }
        // Ruby jewel bearing at center of each gear
        drawCircle(color = Color(0xFFE11D48), radius = 5.dp.toPx(), center = gCenter)
      }
    }

    // 154. Steampunk Pressurized Steam Piston Lock
    Pin3DStyle.STEAMPUNK_STEAM_PISTON_LIVE_BG -> {
      val pistonOffset = sin(timeSec * 3.2f) * 24.dp.toPx()
      // Left & right reciprocating copper steam cylinders
      listOf(w * 0.12f, w * 0.88f).forEachIndexed { idx, px ->
        val dir = if (idx == 0) 1f else -1f
        drawLine(
          color = Color(0xFFB45309).copy(alpha = 0.55f),
          start = Offset(px, h * 0.15f),
          end = Offset(px, h * 0.85f),
          strokeWidth = 14.dp.toPx(),
          cap = StrokeCap.Round
        )
        val headY = cy + pistonOffset * dir
        drawRoundRect(
          color = primary.copy(alpha = 0.78f),
          topLeft = Offset(px - 14.dp.toPx(), headY - 22.dp.toPx()),
          size = Size(28.dp.toPx(), 44.dp.toPx()),
          cornerRadius = CornerRadius(6.dp.toPx())
        )
      }
      // Rising translucent steam puffs
      for (puff in 0..10) {
        val py = h - ((puff * 110f + timeSec * 85f) % h)
        val px = cx + sin(timeSec * 1.5f + puff) * (w * 0.32f)
        drawCircle(
          brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.12f * boost), Color.Transparent),
            center = Offset(px, py),
            radius = 42.dp.toPx()
          ),
          radius = 42.dp.toPx(),
          center = Offset(px, py)
        )
      }
    }

    // 155. Cyberpunk Mecha Exoskeleton Armor Lock
    Pin3DStyle.CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG -> {
      val breathe = sin(timeSec * 2.2f) * 8.dp.toPx()
      // Glowing orange/cyan hydraulic cooling vents behind armor seams
      for (v in 0..4) {
        val vy = h * (0.2f + v * 0.15f) + breathe * (if (v % 2 == 0) 1f else -1f)
        drawLine(
          brush = Brush.horizontalGradient(
            listOf(Color.Transparent, primary.copy(alpha = 0.52f * boost), secondary.copy(alpha = 0.45f), Color.Transparent)
          ),
          start = Offset(w * 0.08f, vy),
          end = Offset(w * 0.92f, vy),
          strokeWidth = 4.dp.toPx()
        )
      }
      // Angular mecha chevron armor plates
      for (plate in 0..3) {
        val py = h * (0.18f + plate * 0.2f) + breathe
        val path = Path().apply {
          moveTo(0f, py - 18.dp.toPx())
          lineTo(cx, py + 16.dp.toPx())
          lineTo(w, py - 18.dp.toPx())
        }
        drawPath(
          path = path,
          color = Color(0xFF475569).copy(alpha = 0.45f),
          style = Stroke(width = 3.dp.toPx())
        )
      }
    }

    // 156. Hydraulic Bank Vault 12-Bolt Piston Lock
    Pin3DStyle.HYDRAULIC_12BOLT_PISTON_LIVE_BG -> {
      val retract = (0.5f + 0.5f * sin(timeSec * 2.0f)) * 18.dp.toPx() + energyPulse * 14.dp.toPx()
      for (b in 0 until 6) {
        val by = h * (0.18f + b * 0.13f)
        // Left 6 hydraulic steel bolts
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF475569), Color(0xFF1E293B))),
          topLeft = Offset(-10.dp.toPx() - retract, by - 8.dp.toPx()),
          size = Size(w * 0.24f, 16.dp.toPx()),
          cornerRadius = CornerRadius(4.dp.toPx())
        )
        // Right 6 hydraulic steel bolts
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF475569), Color(0xFF1E293B))),
          topLeft = Offset(w * 0.76f + 10.dp.toPx() + retract, by - 8.dp.toPx()),
          size = Size(w * 0.24f, 16.dp.toPx()),
          cornerRadius = CornerRadius(4.dp.toPx())
        )
      }
    }

    // 157. Eldritch Mandala Mystic Shield Lock
    Pin3DStyle.ELDRITCH_MANDALA_SHIELD_LIVE_BG -> {
      val mCenter = Offset(cx, h * 0.54f)
      val mRadius = size.minDimension * 0.42f
      // Counter-rotating sacred geometric squares & rune rings
      rotate(degrees = timeSec * 18f, pivot = mCenter) {
        drawCircle(
          color = primary.copy(alpha = 0.55f * boost),
          radius = mRadius,
          center = mCenter,
          style = Stroke(width = 2.5.dp.toPx())
        )
        for (sq in 0..2) {
          rotate(degrees = sq * 30f, pivot = mCenter) {
            val side = mRadius * 1.38f
            drawRect(
              color = secondary.copy(alpha = 0.38f * boost),
              topLeft = Offset(mCenter.x - side / 2f, mCenter.y - side / 2f),
              size = Size(side, side),
              style = Stroke(width = 1.8.dp.toPx())
            )
          }
        }
      }
      // Flying eldritch spark embers
      for (sp in 0 until 28) {
        val a = (sp * 12.8f - timeSec * 36f) * (PI / 180f).toFloat()
        val r = mRadius * (0.65f + 0.42f * ((sp * 19 % 10) / 10f))
        drawCircle(
          color = Color(0xFFFEF08A),
          radius = 2.dp.toPx(),
          center = Offset(mCenter.x + cos(a) * r, mCenter.y + sin(a) * r),
          alpha = 0.78f
        )
      }
    }

    // 158. Prismatic Diamond Chandelier Refraction Lock
    Pin3DStyle.PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG -> {
      val prismColors = listOf(
        Color(0xFF00F0FF),
        Color(0xFFA855F7),
        Color(0xFFEC4899),
        Color(0xFFFDE047),
        Color(0xFF10B981)
      )
      // Rotating rainbow caustic light rays
      rotate(degrees = timeSec * 14f, pivot = Offset(cx, cy)) {
        for (ray in 0 until 15) {
          val a = (ray * 24f) * (PI / 180f).toFloat()
          val c = prismColors[ray % prismColors.size]
          drawLine(
            brush = Brush.linearGradient(
              listOf(c.copy(alpha = 0.34f * boost), Color.Transparent),
              start = Offset(cx, cy),
              end = Offset(cx + cos(a) * w, cy + sin(a) * h)
            ),
            start = Offset(cx, cy),
            end = Offset(cx + cos(a) * w, cy + sin(a) * h),
            strokeWidth = 18.dp.toPx()
          )
        }
      }
    }

    // 159. Dimensional Wormhole Stargate Portal Lock
    Pin3DStyle.STARGATE_WORMHOLE_PORTAL_LIVE_BG -> {
      val portalCenter = Offset(cx, h * 0.54f)
      val maxR = size.minDimension * 0.44f
      // Swirling wormhole water-vortex ripples
      for (wRing in 0..6) {
        val phase = ((timeSec * 0.48f + wRing / 7f) % 1f)
        val r = maxR * (1f - phase * 0.85f)
        drawCircle(
          color = if (wRing % 2 == 0) primary.copy(alpha = phase * 0.52f * boost)
          else Color.White.copy(alpha = phase * 0.38f),
          radius = r,
          center = portalCenter,
          style = Stroke(width = (3f + (1f - phase) * 4f).dp.toPx())
        )
      }
    }

    // 160. Neon Soundwave Equalizer & Pulse Sphere Lock
    Pin3DStyle.NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG -> {
      val eqCenter = Offset(cx, h * 0.54f)
      val baseR = size.minDimension * 0.25f
      val bars = 48
      for (b in 0 until bars) {
        val a = (b.toFloat() / bars) * (2f * PI.toFloat())
        val amp = (0.3f + 0.7f * kotlin.math.abs(sin(timeSec * 4.2f + b * 0.45f))) * 46.dp.toPx() * boost
        val barColor = if (b % 2 == 0) primary else secondary
        drawLine(
          color = barColor.copy(alpha = 0.72f),
          start = Offset(eqCenter.x + cos(a) * baseR, eqCenter.y + sin(a) * baseR),
          end = Offset(eqCenter.x + cos(a) * (baseR + amp), eqCenter.y + sin(a) * (baseR + amp)),
          strokeWidth = 3.2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
    }

    else -> {}
  }
}

/**
 * Top Hero Header for the 20 Live Background Animation + 3D Lock Styles (141..160).
 * Features a live animated 3D emblem + metallic/glowing padlock, "Enter PIN", style-matched
 * glowing PIN indicators, and the Special Successful PIN Unlock Key-Moving-Into-Lock animation.
 */
@Composable
fun LiveAnimated3DLockHeroHeader(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  isError: Boolean,
  isSuccess: Boolean,
  unlockKeyProgress: Float,
  onCycleStyle: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val primary = when {
    isError -> StatusAlert
    isSuccess -> StatusArmed
    else -> Color(style.accentColorHex)
  }
  val secondary = Color(style.secondaryAccentHex)
  val dotCount = expectedPinLength.coerceIn(4, 8)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 2.dp, bottom = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    if (onCycleStyle != null) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.5f))
            .border(1.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
          Text(
            text = "★ LIVE 60FPS BG • ${style.codeNumber}",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold
            ),
            color = primary
          )
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            .clickable { onCycleStyle() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("btn_cycle_live_bg_style")
        ) {
          Text(
            text = "STYLE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.8.sp
            ),
            color = primary
          )
        }
      }
    }

    // 3D Live-Emblem Padlock + Special Unlock Key Animation
    Box(
      modifier = Modifier.size(66.dp),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val shackleLift = if (isSuccess) unlockKeyProgress * 7.dp.toPx() else 0f

        // Outer live energy halo
        drawCircle(
          brush = Brush.radialGradient(
            listOf(primary.copy(alpha = 0.35f), secondary.copy(alpha = 0.15f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.minDimension * 0.52f
          ),
          radius = size.minDimension * 0.52f,
          center = Offset(cx, cy)
        )
        drawCircle(
          color = primary.copy(alpha = 0.55f),
          radius = size.minDimension * 0.44f,
          center = Offset(cx, cy),
          style = Stroke(width = 1.4.dp.toPx())
        )

        // Padlock shackle
        val shackleW = 19.dp.toPx()
        val shackleH = 18.dp.toPx()
        drawArc(
          brush = Brush.verticalGradient(listOf(Color.White, primary, secondary)),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(cx - shackleW / 2f, cy - 17.dp.toPx() - shackleLift),
          size = Size(shackleW, shackleH),
          style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Padlock body
        val bodyW = 27.dp.toPx()
        val bodyH = 21.dp.toPx()
        val bodyTop = cy - 4.dp.toPx()
        drawRoundRect(
          brush = Brush.linearGradient(
            listOf(primary, Color(0xFF1E293B), secondary),
            start = Offset(cx - bodyW / 2f, bodyTop),
            end = Offset(cx + bodyW / 2f, bodyTop + bodyH)
          ),
          topLeft = Offset(cx - bodyW / 2f, bodyTop),
          size = Size(bodyW, bodyH),
          cornerRadius = CornerRadius(5.dp.toPx())
        )
        drawRoundRect(
          color = Color.White.copy(alpha = 0.7f),
          topLeft = Offset(cx - bodyW / 2f, bodyTop),
          size = Size(bodyW, bodyH),
          cornerRadius = CornerRadius(5.dp.toPx()),
          style = Stroke(width = 1.2.dp.toPx())
        )

        // Keyhole slot
        val khY = bodyTop + bodyH * 0.42f
        drawCircle(color = Color(0xFF090D16), radius = 2.6.dp.toPx(), center = Offset(cx, khY))
        drawLine(
          color = Color(0xFF090D16),
          start = Offset(cx, khY),
          end = Offset(cx, bodyTop + bodyH * 0.76f),
          strokeWidth = 2.4.dp.toPx(),
          cap = StrokeCap.Round
        )

        // Special Key-Moving-Into-Lock Unlock Animation when verified
        if (unlockKeyProgress > 0.01f) {
          val keySlide = (1f - unlockKeyProgress) * 28.dp.toPx()
          val ky = bodyTop + bodyH * 0.5f + keySlide
          drawLine(
            color = Color(0xFFFFD700),
            start = Offset(cx, ky),
            end = Offset(cx, ky + 12.dp.toPx()),
            strokeWidth = 2.8.dp.toPx(),
            cap = StrokeCap.Round
          )
          drawCircle(
            color = Color(0xFFFFD700),
            radius = 4.5.dp.toPx(),
            center = Offset(cx, ky + 15.dp.toPx()),
            style = Stroke(width = 2.2.dp.toPx())
          )
        }
      }
    }

    Text(
      text = style.title,
      style = MaterialTheme.typography.titleSmall.copy(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        letterSpacing = 0.4.sp
      ),
      color = Color.White
    )

    Spacer(modifier = Modifier.height(6.dp))

    // Glowing 3D PIN Indicator capsules
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      for (i in 0 until dotCount) {
        val isFilled = i < enteredPin.length
        Box(
          modifier = Modifier
            .size(13.dp)
            .shadow(
              elevation = if (isFilled) 8.dp else 2.dp,
              shape = CircleShape,
              ambientColor = primary,
              spotColor = primary
            )
            .clip(CircleShape)
            .background(
              if (isFilled) {
                Brush.radialGradient(listOf(Color.White, primary, secondary))
              } else {
                Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF090D16)))
              }
            )
            .border(
              width = 1.3.dp,
              color = if (isFilled) Color.White else primary.copy(alpha = 0.55f),
              shape = CircleShape
            )
        )
      }
    }
  }
}

/**
 * Multi-Architecture Interactive 3D Keypad & Rotary Dial Dispatcher for the 20 Live-BG Lock Styles (141..160).
 * Provides 5 distinct 3D layout geometries:
 * 1) 360° Touch-Drag Rotary & Orbital Portal Ring (141, 144, 153, 157, 159, 160)
 * 2) Dual-Helix & Twin-Pillar Kinetic Ladder (149, 154, 155, 156)
 * 3) Hexagonal Crystal & Ferrofluid Droplet Hive Cluster (142, 145, 148, 158)
 * 4) Constellation Star-Map & Volcanic Tectonic Arch (143, 147)
 * 5) 3D Perspective Cyber-Grid & Synthwave Deck (146, 150, 151, 152)
 */
@Composable
fun LiveAnimated3DPinKeypad(
  style: Pin3DStyle,
  orderedDigits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val d = if (orderedDigits.size >= 10) orderedDigits else listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

  when (style) {
    // GEOMETRY A: 360° Touch-Drag Rotary & Orbital Portal Ring
    Pin3DStyle.GARGANTUA_BLACK_HOLE_LIVE_BG,
    Pin3DStyle.SOLAR_ECLIPSE_CORONA_LIVE_BG,
    Pin3DStyle.SWISS_TOURBILLON_PERPETUAL_LIVE_BG,
    Pin3DStyle.ELDRITCH_MANDALA_SHIELD_LIVE_BG,
    Pin3DStyle.STARGATE_WORMHOLE_PORTAL_LIVE_BG,
    Pin3DStyle.NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG -> {
      LiveOrbitalRotaryPortalDial(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // GEOMETRY B: Dual-Helix & Twin-Pillar Kinetic Bridge Ladder
    Pin3DStyle.QUANTUM_DNA_HELIX_LIVE_BG,
    Pin3DStyle.STEAMPUNK_STEAM_PISTON_LIVE_BG,
    Pin3DStyle.CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG,
    Pin3DStyle.HYDRAULIC_12BOLT_PISTON_LIVE_BG -> {
      LiveKineticTwinLadderKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // GEOMETRY C: Hexagonal Crystal, Ferrofluid Droplet & Prismatic Gem Hive
    Pin3DStyle.AURORA_BOREALIS_POLAR_LIVE_BG,
    Pin3DStyle.LIQUID_MERCURY_FERROFLUID_LIVE_BG,
    Pin3DStyle.ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG,
    Pin3DStyle.PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG -> {
      LiveCrystalDropletHiveKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // GEOMETRY D: Constellation Star-Map & Volcanic Tectonic Arch
    Pin3DStyle.NEBULA_SUPERNOVA_STORM_LIVE_BG,
    Pin3DStyle.VOLCANIC_MAGMA_RIFT_LIVE_BG -> {
      LiveConstellationTectonicArchKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }

    // GEOMETRY E: 3D Perspective Cyber-Grid, Rain Glass, Laser Corridor & Synthwave Deck
    else -> {
      LivePerspectiveCyberDeckKeypad(
        style = style,
        digits = d,
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        enabled = enabled,
        onDigitPress = onDigitPress,
        onBackspace = onBackspace,
        onConfirm = onConfirm,
        confirmAction = confirmAction,
        modifier = modifier
      )
    }
  }
}

@Composable
private fun LiveOrbitalRotaryPortalDial(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  var rotaryAngleDeg by remember(style) { mutableFloatStateOf(0f) }
  var activeDragDigit by remember(style) { mutableStateOf<String?>(null) }
  var lastSelectedDigit by remember(style) { mutableStateOf("0") }
  var accumulatedDrag by remember(style) { mutableFloatStateOf(0f) }
  var prevAngle by remember(style) { mutableFloatStateOf(0f) }
  val (soundEngine, view) = rememberAppSoundPlayer()

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Box(
      modifier = Modifier
        .size(292.dp)
        .pointerInput(style, enabled) {
          if (!enabled) return@pointerInput
          detectDragGestures(
            onDragStart = { offset ->
              val cx = size.width / 2f
              val cy = size.height / 2f
              prevAngle = (atan2(offset.y - cy, offset.x - cx) * (180f / PI.toFloat()) + 450f) % 360f
              accumulatedDrag = 0f
              val idx = (((prevAngle + 18f) % 360f) / 36f).toInt().coerceIn(0, 9)
              activeDragDigit = digits[idx]
              soundEngine.playDialTick(view)
            },
            onDrag = { change, _ ->
              change.consume()
              val cx = size.width / 2f
              val cy = size.height / 2f
              val cur = (atan2(change.position.y - cy, change.position.x - cx) * (180f / PI.toFloat()) + 450f) % 360f
              var delta = cur - prevAngle
              if (delta > 180f) delta -= 360f
              if (delta < -180f) delta += 360f
              rotaryAngleDeg = (rotaryAngleDeg + delta) % 360f
              accumulatedDrag += kotlin.math.abs(delta)
              prevAngle = cur
              val idx = (((cur + 18f) % 360f) / 36f).toInt().coerceIn(0, 9)
              val nextDigit = digits[idx]
              if (nextDigit != activeDragDigit) {
                soundEngine.playDialTick(view)
              }
              activeDragDigit = nextDigit
            },
            onDragEnd = {
              val chosen = activeDragDigit
              activeDragDigit = null
              if (chosen != null && accumulatedDrag >= 6f) {
                lastSelectedDigit = chosen
                soundEngine.playKeypad(view, chosen.toIntOrNull() ?: 0)
                onDigitPress(chosen)
              }
              accumulatedDrag = 0f
            },
            onDragCancel = {
              activeDragDigit = null
              accumulatedDrag = 0f
            }
          )
        }
        .testTag("live_orbital_rotary_dial_${style.id}"),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val maxR = size.minDimension * 0.46f

        // Outer glowing portal / accretion / mandala ring
        drawCircle(
          brush = Brush.radialGradient(
            listOf(accentColor.copy(alpha = 0.25f), secondaryColor.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(cx, cy),
            radius = maxR * 1.06f
          ),
          radius = maxR * 1.06f,
          center = Offset(cx, cy)
        )
        rotate(degrees = rotaryAngleDeg, pivot = Offset(cx, cy)) {
          drawCircle(
            brush = Brush.sweepGradient(
              listOf(accentColor, secondaryColor, Color.White, accentColor),
              center = Offset(cx, cy)
            ),
            radius = maxR,
            center = Offset(cx, cy),
            style = Stroke(width = 4.dp.toPx())
          )
          // 36 precision orbital chevrons / rune ticks
          for (t in 0 until 36) {
            val a = (t * 10f) * (PI / 180f).toFloat()
            val rIn = maxR * (if (t % 4 == 0) 0.88f else 0.93f)
            drawLine(
              color = if (t % 4 == 0) Color.White else accentColor.copy(alpha = 0.7f),
              start = Offset(cx + cos(a) * rIn, cy + sin(a) * rIn),
              end = Offset(cx + cos(a) * (maxR - 2.dp.toPx()), cy + sin(a) * (maxR - 2.dp.toPx())),
              strokeWidth = if (t % 4 == 0) 2.2.dp.toPx() else 1.dp.toPx()
            )
          }
        }

        // Inner core mechanism
        val coreR = maxR * 0.42f
        drawCircle(
          brush = Brush.radialGradient(
            listOf(accentColor.copy(alpha = 0.55f), Color(0xFF090D16), secondaryColor.copy(alpha = 0.4f)),
            center = Offset(cx, cy),
            radius = coreR
          ),
          radius = coreR,
          center = Offset(cx, cy)
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.75f),
          radius = coreR,
          center = Offset(cx, cy),
          style = Stroke(width = 2.dp.toPx())
        )
      }

      // Central core status readout
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = activeDragDigit ?: lastSelectedDigit,
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            fontSize = 26.sp
          ),
          color = Color.White
        )
        Text(
          text = if (activeDragDigit != null) "RELEASE" else "DRAG / TAP",
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
          ),
          color = accentColor
        )
      }

      // 10 Orbital Digit Nodes (1..9 + 0) around the portal ring
      digits.forEachIndexed { idx, digit ->
        val angleDeg = idx * 36f - 90f
        val rad = angleDeg * (PI / 180f).toFloat()
        val ringR = 104.dp
        val xOff = (cos(rad) * ringR.value).dp
        val yOff = (sin(rad) * ringR.value).dp
        val isHighlighted = activeDragDigit == digit

        Box(
          modifier = Modifier
            .offset(x = xOff, y = yOff)
            .size(48.dp)
            .shadow(if (isHighlighted) 10.dp else 4.dp, CircleShape, ambientColor = accentColor)
            .clip(CircleShape)
            .background(
              if (isHighlighted) {
                Brush.radialGradient(listOf(Color.White, accentColor, secondaryColor))
              } else {
                Brush.radialGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.92f), Color(0xFF090D16).copy(alpha = 0.95f)))
              }
            )
            .border(
              width = if (isHighlighted) 2.dp else 1.4.dp,
              brush = Brush.linearGradient(listOf(Color.White, accentColor, secondaryColor)),
              shape = CircleShape
            )
            .clickable(enabled = enabled) {
              lastSelectedDigit = digit
              rotaryAngleDeg = (rotaryAngleDeg + 36f) % 360f
              onDigitPress(digit)
            }
            .semantics {
              role = Role.Button
              contentDescription = "Digit $digit"
            }
            .testTag("keypad_digit_$digit"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = digit,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 19.sp
            ),
            color = if (isHighlighted) Color(0xFF090D16) else Color.White
          )
        }
      }
    }

    LiveBottomControlRow(
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      enabled = enabled,
      onBackspace = onBackspace,
      onConfirm = onConfirm,
      confirmAction = confirmAction
    )
  }
}

@Composable
private fun LiveKineticTwinLadderKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    val pairs = listOf(
      Pair(digits[0], digits[5]),
      Pair(digits[1], digits[6]),
      Pair(digits[2], digits[7]),
      Pair(digits[3], digits[8]),
      Pair(digits[4], digits[9])
    )
    pairs.forEachIndexed { rowIdx, (leftDigit, rightDigit) ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Live3DDigitButton(
          digit = leftDigit,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
          width = 96.dp,
          height = 48.dp,
          enabled = enabled,
          onClick = { onDigitPress(leftDigit) }
        )

        // Kinetic bridge / DNA rung / Steam piston / Vault bolt between left & right columns
        Canvas(
          modifier = Modifier
            .weight(1f)
            .height(26.dp)
            .padding(horizontal = 6.dp)
        ) {
          val cy = size.height / 2f
          drawLine(
            brush = Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor)),
            start = Offset(0f, cy),
            end = Offset(size.width, cy),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
          )
          val nodeX = size.width * (if (rowIdx % 2 == 0) 0.35f else 0.65f)
          drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(nodeX, cy))
          drawCircle(
            color = if (rowIdx % 2 == 0) accentColor else secondaryColor,
            radius = 8.dp.toPx(),
            center = Offset(nodeX, cy),
            style = Stroke(width = 1.6.dp.toPx())
          )
        }

        Live3DDigitButton(
          digit = rightDigit,
          accentColor = secondaryColor,
          secondaryColor = accentColor,
          shape = CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp),
          width = 96.dp,
          height = 48.dp,
          enabled = enabled,
          onClick = { onDigitPress(rightDigit) }
        )
      }
    }

    LiveBottomControlRow(
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      enabled = enabled,
      onBackspace = onBackspace,
      onConfirm = onConfirm,
      confirmAction = confirmAction
    )
  }
}

@Composable
private fun LiveCrystalDropletHiveKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isDroplet = style == Pin3DStyle.LIQUID_MERCURY_FERROFLUID_LIVE_BG ||
    style == Pin3DStyle.ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG
  val keyShape = if (isDroplet) CircleShape else CutCornerShape(percent = 30)

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    val rows = listOf(
      listOf(digits[0], digits[1], digits[2]),
      listOf(digits[3], digits[4], digits[5]),
      listOf(digits[6], digits[7], digits[8])
    )
    rows.forEach { rowDigits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        rowDigits.forEachIndexed { colIdx, digit ->
          val yOffset = if (colIdx == 1) (-6).dp else 4.dp
          Box(modifier = Modifier.offset(y = yOffset)) {
            Live3DDigitButton(
              digit = digit,
              accentColor = if (colIdx % 2 == 0) accentColor else secondaryColor,
              secondaryColor = if (colIdx % 2 == 0) secondaryColor else accentColor,
              shape = keyShape,
              width = 76.dp,
              height = 54.dp,
              enabled = enabled,
              onClick = { onDigitPress(digit) }
            )
          }
        }
      }
    }

    // Bottom row with Delete, 0, and Clear/Unlock
    Row(
      horizontalArrangement = Arrangement.spacedBy(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      LiveActionKey(
        label = "Delete",
        isBackspace = true,
        accentColor = accentColor,
        enabled = enabled,
        onClick = onBackspace,
        testTag = "keypad_backspace"
      )
      Live3DDigitButton(
        digit = digits[9],
        accentColor = accentColor,
        secondaryColor = secondaryColor,
        shape = keyShape,
        width = 76.dp,
        height = 54.dp,
        enabled = enabled,
        onClick = { onDigitPress(digits[9]) }
      )
      LiveActionKey(
        label = if (onConfirm != null) "Unlock" else "Clear",
        isBackspace = false,
        accentColor = secondaryColor,
        enabled = enabled,
        onClick = confirmAction,
        testTag = "keypad_clear"
      )
    }
  }
}

@Composable
private fun LiveConstellationTectonicArchKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val keyShape = if (style == Pin3DStyle.VOLCANIC_MAGMA_RIFT_LIVE_BG) {
    CutCornerShape(topStart = 16.dp, topEnd = 6.dp, bottomEnd = 16.dp, bottomStart = 6.dp)
  } else {
    CircleShape
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    // Tiered constellation / tectonic pyramid (1-2, 3-4-5, 6-7-8, 9-0)
    val tiers = listOf(
      listOf(digits[0], digits[1]),
      listOf(digits[2], digits[3], digits[4]),
      listOf(digits[5], digits[6], digits[7]),
      listOf(digits[8], digits[9])
    )
    tiers.forEachIndexed { tierIdx, tierDigits ->
      Row(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        tierDigits.forEachIndexed { i, digit ->
          Live3DDigitButton(
            digit = digit,
            accentColor = if ((tierIdx + i) % 2 == 0) accentColor else secondaryColor,
            secondaryColor = if ((tierIdx + i) % 2 == 0) secondaryColor else accentColor,
            shape = keyShape,
            width = 74.dp,
            height = 48.dp,
            enabled = enabled,
            onClick = { onDigitPress(digit) }
          )
        }
      }
    }

    LiveBottomControlRow(
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      enabled = enabled,
      onBackspace = onBackspace,
      onConfirm = onConfirm,
      confirmAction = confirmAction
    )
  }
}

@Composable
private fun LivePerspectiveCyberDeckKeypad(
  style: Pin3DStyle,
  digits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit,
  modifier: Modifier = Modifier
) {
  val keyShape = RoundedCornerShape(16.dp)
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(9.dp)
  ) {
    // 2x5 Futuristic Panoramic Cyber Deck
    listOf(
      digits.subList(0, 5),
      digits.subList(5, 10)
    ).forEachIndexed { rowIdx, row5 ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
      ) {
        row5.forEachIndexed { colIdx, digit ->
          Live3DDigitButton(
            digit = digit,
            accentColor = if ((rowIdx + colIdx) % 2 == 0) accentColor else secondaryColor,
            secondaryColor = if ((rowIdx + colIdx) % 2 == 0) secondaryColor else accentColor,
            shape = keyShape,
            width = 58.dp,
            height = 56.dp,
            enabled = enabled,
            onClick = { onDigitPress(digit) }
          )
        }
      }
    }

    LiveBottomControlRow(
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      enabled = enabled,
      onBackspace = onBackspace,
      onConfirm = onConfirm,
      confirmAction = confirmAction
    )
  }
}

@Composable
private fun Live3DDigitButton(
  digit: String,
  accentColor: Color,
  secondaryColor: Color,
  shape: androidx.compose.ui.graphics.Shape,
  width: androidx.compose.ui.unit.Dp,
  height: androidx.compose.ui.unit.Dp,
  enabled: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .size(width = width, height = height)
      .shadow(8.dp, shape, ambientColor = accentColor, spotColor = secondaryColor)
      .clip(shape)
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF1E293B).copy(alpha = 0.88f),
            Color(0xFF090D16).copy(alpha = 0.94f)
          )
        )
      )
      .border(
        width = 1.5.dp,
        brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), accentColor, secondaryColor)),
        shape = shape
      )
      .clickable(enabled = enabled) { onClick() }
      .semantics {
        role = Role.Button
        contentDescription = "Digit $digit"
      }
      .testTag("keypad_digit_$digit"),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = digit,
      style = MaterialTheme.typography.titleLarge.copy(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 21.sp
      ),
      color = Color.White
    )
  }
}

@Composable
private fun LiveActionKey(
  label: String,
  isBackspace: Boolean,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier
      .height(48.dp)
      .clip(RoundedCornerShape(999.dp))
      .background(Color(0xFF0F172A).copy(alpha = 0.88f))
      .border(1.3.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(999.dp))
      .clickable(enabled = enabled) { onClick() }
      .padding(horizontal = 16.dp)
      .semantics {
        role = Role.Button
        contentDescription = label
      }
      .testTag(testTag),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = if (isBackspace) Icons.AutoMirrored.Filled.Backspace else Icons.Default.Check,
      contentDescription = label,
      tint = accentColor,
      modifier = Modifier.size(16.dp)
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = Color.White
    )
  }
}

@Composable
private fun LiveBottomControlRow(
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    LiveActionKey(
      label = "Delete",
      isBackspace = true,
      accentColor = accentColor,
      enabled = enabled,
      onClick = onBackspace,
      testTag = "keypad_backspace"
    )
    LiveActionKey(
      label = if (onConfirm != null) "Unlock" else "Clear",
      isBackspace = false,
      accentColor = secondaryColor,
      enabled = enabled,
      onClick = confirmAction,
      testTag = "keypad_clear"
    )
  }
}

/**
 * Miniature preview card renderer for the 20 Live Background Animation + 3D Lock Styles (141..160)
 * inside the 3D PIN Lock Studio grid.
 */
@Composable
fun MiniLiveAnimated3DPreview(
  style: Pin3DStyle,
  primary: Color,
  secondary: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(999.dp))
        .background(Color.Black.copy(alpha = 0.6f))
        .border(0.8.dp, primary, RoundedCornerShape(999.dp))
        .padding(horizontal = 7.dp, vertical = 1.5.dp)
    ) {
      Text(
        text = "★ LIVE 60FPS BG",
        fontSize = 5.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = primary
      )
    }

    Box(
      modifier = Modifier.size(86.dp),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        drawCircle(
          brush = Brush.radialGradient(
            listOf(primary.copy(alpha = 0.45f), secondary.copy(alpha = 0.2f), Color.Transparent),
            center = Offset(cx, cy),
            radius = r * 1.1f
          ),
          radius = r * 1.1f,
          center = Offset(cx, cy)
        )
        drawCircle(
          brush = Brush.sweepGradient(listOf(primary, secondary, Color.White, primary)),
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
          color = Color(0xFF090D16),
          radius = r * 0.42f,
          center = Offset(cx, cy)
        )
        drawCircle(
          color = primary,
          radius = r * 0.42f,
          center = Offset(cx, cy),
          style = Stroke(width = 1.2.dp.toPx())
        )
      }

      val ringDigits = listOf("1", "2", "3", "4", "6", "7", "8", "9")
      ringDigits.forEachIndexed { idx, d ->
        val a = (idx * 45.0 - 90.0) * (PI / 180.0)
        val rad = 29.dp
        Box(
          modifier = Modifier
            .offset(x = (cos(a) * rad.value).dp, y = (sin(a) * rad.value).dp)
            .size(13.dp)
            .clip(CircleShape)
            .background(Color(0xFF0F172A))
            .border(0.8.dp, if (idx % 2 == 0) primary else secondary, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(d, fontSize = 5.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
      }

      Text(
        text = "0",
        fontSize = 8.sp,
        fontWeight = FontWeight.Black,
        color = Color.White
      )
    }
  }
}
