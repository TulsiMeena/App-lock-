package com.example.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.ui.animation.CinematicRenderUtils.BrassHighlight
import com.example.ui.animation.CinematicRenderUtils.BrassSpecular
import com.example.ui.animation.CinematicRenderUtils.CyanGlow
import com.example.ui.animation.CinematicRenderUtils.FireOrange
import com.example.ui.animation.CinematicRenderUtils.IncandescentWhite
import com.example.ui.animation.CinematicRenderUtils.IncandescentYellow
import com.example.ui.animation.CinematicRenderUtils.SteelDeepShadow
import com.example.ui.animation.CinematicRenderUtils.SteelSpecular
import com.example.ui.animation.CinematicRenderUtils.TitaniumDark
import com.example.ui.animation.CinematicRenderUtils.TitaniumMid
import com.example.ui.animation.CinematicRenderUtils.VioletGlow
import com.example.ui.animation.CinematicRenderUtils.activeContext
import com.example.ui.animation.CinematicRenderUtils.drawBeveledCircle
import com.example.ui.animation.CinematicRenderUtils.drawCinematicLightSweep
import com.example.ui.animation.CinematicRenderUtils.drawStageDayNightAmbience
import com.example.ui.animation.CinematicRenderUtils.drawVolumetricGlow
import com.example.ui.animation.CinematicRenderUtils.easeInOutCubic
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object QuantumCosmicRenderers {

  /**
   * 10. PLASMA CORE BURST
   */
  fun DrawScope.renderPlasmaCoreBurst(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.3f

    val ringRotation = if (reducedEffects) 0f else progress * 180f
    for (r in listOf(0.75f, 0.95f)) {
      rotate(if (r > 0.8f) ringRotation else -ringRotation, pivot = center) {
        drawCircle(
          color = CyanGlow.copy(alpha = 0.45f),
          radius = maxRadius * r,
          center = center,
          style = Stroke(width = 2f)
        )
        for (n in 0 until 4) {
          val nodeAngle = (n * 90f * PI / 180f).toFloat()
          val nx = center.x + maxRadius * r * cos(nodeAngle)
          val ny = center.y + maxRadius * r * sin(nodeAngle)
          drawCircle(color = Color.White, radius = 3.5f, center = Offset(nx, ny))
        }
      }
    }

    val shockRadius = maxRadius * (progress * 1.35f).coerceIn(0f, 1.35f)
    val shockAlpha = (1f - progress).coerceIn(0f, 1f)
    drawCircle(
      color = VioletGlow.copy(alpha = shockAlpha * 0.8f),
      radius = shockRadius,
      center = center,
      style = Stroke(width = 4f * shockAlpha)
    )

    val coreRadius = maxRadius * 0.42f * (0.8f + progress * 0.4f)
    drawVolumetricGlow(center, coreRadius * 1.8f, VioletGlow, layers = 4, maxAlpha = 0.65f)
    drawVolumetricGlow(center, coreRadius * 1.1f, CyanGlow, layers = 3, maxAlpha = 0.8f)

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(IncandescentWhite, CyanGlow, VioletGlow, Color.Transparent),
        center = center,
        radius = coreRadius
      ),
      radius = coreRadius,
      center = center
    )

    if (!reducedEffects) {
      val loops = 6
      for (l in 0 until loops) {
        val loopAngle = l * 60f + (progress * 45f)
        rotate(loopAngle, pivot = center) {
          val loopPath = Path().apply {
            moveTo(center.x, center.y - coreRadius * 0.8f)
            cubicTo(
              center.x - 25f, center.y - coreRadius * 1.5f,
              center.x + 25f, center.y - coreRadius * 1.5f,
              center.x, center.y - coreRadius * 0.8f
            )
          }
          drawPath(loopPath, CyanGlow.copy(alpha = 0.7f), style = Stroke(width = 2f))
        }
      }
    }
  }

  /**
   * 11. QUANTUM SINGULARITY
   */
  fun DrawScope.renderQuantumSingularity(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val horizonRadius = size.minDimension / 4.8f

    val jetLength = (size.height * 0.42f * progress).coerceAtLeast(1f)
    drawLine(
      brush = Brush.verticalGradient(listOf(Color.White, CyanGlow, Color.Transparent), center.y - jetLength, center.y),
      start = Offset(center.x, center.y - jetLength),
      end = center,
      strokeWidth = 5f
    )
    drawLine(
      brush = Brush.verticalGradient(listOf(Color.Transparent, CyanGlow, Color.White), center.y, center.y + jetLength),
      start = center,
      end = Offset(center.x, center.y + jetLength),
      strokeWidth = 5f
    )

    val diskRadiusX = size.minDimension / 2.3f
    val diskRadiusY = diskRadiusX * 0.35f
    val rotation = if (reducedEffects) 0f else progress * 120f

    rotate(rotation - 15f, pivot = center) {
      drawArc(
        brush = Brush.horizontalGradient(
          listOf(CyanGlow, IncandescentYellow, FireOrange, VioletGlow, CyanGlow)
        ),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(center.x - diskRadiusX, center.y - diskRadiusY),
        size = Size(diskRadiusX * 2f, diskRadiusY * 2f),
        style = Stroke(width = 14f)
      )
    }

    drawCircle(color = Color.Black, radius = horizonRadius, center = center)
    drawCircle(
      color = Color.White.copy(alpha = 0.95f),
      radius = horizonRadius * 1.08f,
      center = center,
      style = Stroke(width = 2f)
    )
  }

  /**
   * 12. NANO-SWARM CONVERGENCE
   */
  fun DrawScope.renderNanoSwarm(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.4f

    val naniteCount = if (reducedEffects) 24 else 48
    val convergeFactor = 1f - progress

    for (i in 0 until naniteCount) {
      val angle = (i * (360f / naniteCount) * PI / 180f).toFloat()
      val dist = (maxRadius * convergeFactor) + (i * 11 % 30)
      val nx = center.x + cos(angle) * dist
      val ny = center.y + sin(angle) * dist

      drawCircle(
        color = if (i % 2 == 0) CyanGlow else SteelSpecular,
        radius = 2.5f,
        center = Offset(nx, ny)
      )
    }

    if (progress > 0.6f) {
      drawCircle(color = CyanGlow.copy(alpha = (progress - 0.6f) * 2.5f), radius = 28f, center = center)
    }
  }

  /**
   * 14. DARK MATTER HORIZON
   */
  fun DrawScope.renderDarkMatter(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val radius = size.minDimension / 2.8f

    drawVolumetricGlow(center, radius * 1.6f, VioletGlow, layers = 4, maxAlpha = 0.6f)
    drawCircle(color = TitaniumDark, radius = radius, center = center)
    drawCircle(color = VioletGlow, radius = radius, center = center, style = Stroke(width = 3f * progress))
  }

  /**
   * 19. HYPER-DRIVE SPACETIME FOLD
   */
  fun DrawScope.renderHyperDrive(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2f

    val streakCount = if (reducedEffects) 16 else 32
    for (i in 0 until streakCount) {
      val angle = (i * (360f / streakCount) * PI / 180f).toFloat()
      val startDist = maxRadius * 0.15f
      val endDist = maxRadius * (0.3f + progress * 0.7f)

      drawLine(
        color = CyanGlow.copy(alpha = 0.8f),
        start = Offset(center.x + cos(angle) * startDist, center.y + sin(angle) * startDist),
        end = Offset(center.x + cos(angle) * endDist, center.y + sin(angle) * endDist),
        strokeWidth = 2.5f
      )
    }

    drawVolumetricGlow(center, 40f, Color.White, layers = 3, maxAlpha = 0.9f)
  }

  /**
   * 23. HOLOGRAPHIC HUD (Approved Style #7):
   * Layered orbital telemetry rings, azimuth degree ticks, pitch ladders,
   * and shimmering holographic security data arcs.
   */
  fun DrawScope.renderNeuralSynapse(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.25f
    val rot = if (reducedEffects) 0f else progress * 160f

    // 1. Outer Azimuth Degree Tick Ring
    val tickCount = 36
    rotate(rot * 0.4f, pivot = center) {
      for (t in 0 until tickCount) {
        val deg = t * (360f / tickCount)
        val rad = (deg * PI / 180f).toFloat()
        val inner = if (t % 3 == 0) maxRadius * 0.88f else maxRadius * 0.93f
        drawLine(
          color = BrassSpecular.copy(alpha = if (t % 3 == 0) 0.85f else 0.4f),
          start = Offset(center.x + inner * cos(rad), center.y + inner * sin(rad)),
          end = Offset(center.x + maxRadius * cos(rad), center.y + maxRadius * sin(rad)),
          strokeWidth = if (t % 3 == 0) 2.2f else 1.2f
        )
      }
    }

    // 2. Counter-Rotating Segmented Holographic Telemetry Arcs
    val arcLayers = listOf(0.80f to 5f, 0.62f to 3.5f, 0.44f to 2.5f)
    for ((idx, pair) in arcLayers.withIndex()) {
      val (radiusRatio, strokeW) = pair
      val r = maxRadius * radiusRatio
      val dir = if (idx % 2 == 0) 1f else -1.3f
      rotate(rot * dir + idx * 40f, pivot = center) {
        for (seg in 0 until 3) {
          drawArc(
            color = if (idx == 0) BrassHighlight.copy(alpha = 0.78f) else CyanGlow.copy(alpha = 0.65f),
            startAngle = seg * 120f + 12f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = strokeW)
          )
        }
      }
    }

    // 3. Pitch Ladder Bars & Central Target Lock
    for (p in -2..2) {
      if (p == 0) continue
      val py = center.y + p * 18f
      val halfW = if (p % 2 == 0) 22f else 14f
      drawLine(
        color = BrassSpecular.copy(alpha = 0.55f),
        start = Offset(center.x - halfW, py),
        end = Offset(center.x + halfW, py),
        strokeWidth = 1.6f
      )
    }

    // Shimmering holographic core
    drawVolumetricGlow(center, maxRadius * 0.34f, BrassHighlight, layers = 3, maxAlpha = 0.55f)
    drawCircle(color = IncandescentWhite, radius = 5f, center = center)
  }

  /**
   * 27. OBSIDIAN MONOLITH ALIGNMENT
   */
  fun DrawScope.renderObsidianMonolith(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val monolithWidth = 32f
    val monolithHeight = size.minDimension * 0.55f

    for (i in -1..1) {
      val x = center.x + i * 44f
      val y = center.y - monolithHeight / 2f + (if (i != 0) (1f - progress) * 35f else 0f)

      drawRect(color = Color(0xFF0F172A), topLeft = Offset(x - monolithWidth / 2f, y), size = Size(monolithWidth, monolithHeight))
      drawRect(color = Color(0xFFFACC15), topLeft = Offset(x - monolithWidth / 2f, y), size = Size(monolithWidth, monolithHeight), style = Stroke(1.5f))
      drawLine(color = Color(0xFFFEF08A), start = Offset(x, y + 15f), end = Offset(x, y + monolithHeight - 15f), strokeWidth = 2f)
    }
  }

  /**
   * 28. BIO-MOLECULAR HELIX GATE
   */
  fun DrawScope.renderBioHelix(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val helixHeight = size.height * 0.65f

    for (step in 0..20) {
      val frac = step / 20f
      val y = (center.y - helixHeight / 2f) + frac * helixHeight
      val phase = frac * 2f * PI + (progress * 4f)

      val x1 = center.x + sin(phase).toFloat() * 45f
      val x2 = center.x - sin(phase).toFloat() * 45f

      drawLine(color = SteelSpecular.copy(alpha = 0.4f), start = Offset(x1, y), end = Offset(x2, y), strokeWidth = 1.5f)
      drawCircle(color = CyanGlow, radius = 4f, center = Offset(x1, y))
      drawCircle(color = VioletGlow, radius = 4f, center = Offset(x2, y))
    }
  }

  /**
   * 30. DAY/NIGHT TRANSITION (Approved Style #12):
   * Genuine visual transition dial smoothly morphing lighting, background ambience,
   * material highlights, and color temperature between 5800K Solar Day and 4000K Obsidian Night.
   * Respects the active DayNightAmbienceMode (Day, Night, Automatic) while demonstrating
   * the celestial horizon transition across the timeline.
   */
  fun DrawScope.renderSupernova(progress: Float, reducedEffects: Boolean) {
    val ctx = activeContext
    val center = Offset(size.width / 2f, size.height / 2f)
    val dialRadius = size.minDimension / 2.22f

    // Determine effective daylight blend factor:
    // - In DAY mode: emphasizes bright warm solar day (0.65..1.0)
    // - In NIGHT mode: emphasizes deep nocturnal lunar ambience (0.0..0.35)
    // - In AUTO mode: smoothly transitions across the full diurnal cycle while anchored to current profile
    val baseProfile = ctx.dayNightProfile
    val cycleWave = (sin((progress * 2f * PI - PI / 2f)).toFloat() * 0.5f + 0.5f)
    val daylightBlend = when (baseProfile.mode) {
      DayNightAmbienceMode.DAY -> (0.70f + cycleWave * 0.30f).coerceIn(0f, 1f)
      DayNightAmbienceMode.NIGHT -> (cycleWave * 0.30f).coerceIn(0f, 1f)
      DayNightAmbienceMode.AUTO -> if (ctx.reducedMotion) {
        baseProfile.daylightFactor
      } else {
        (baseProfile.daylightFactor * 0.45f + cycleWave * 0.55f).coerceIn(0f, 1f)
      }
    }

    val dynamicProfile = DayNightAmbienceResolver.buildProfileForFactor(baseProfile.mode, daylightBlend)

    // 1. Dynamic Sky & Horizon Color-Temperature Backdrop
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(dynamicProfile.stageBackgroundTop, dynamicProfile.stageBackgroundBottom)
      ),
      size = size
    )

    // 2. Nocturnal Starfield (fades in smoothly as daylightBlend -> 0)
    val nightAlpha = (1f - daylightBlend).coerceIn(0f, 1f)
    if (nightAlpha > 0.08f && !reducedEffects) {
      val starCount = 18
      for (s in 0 until starCount) {
        val sx = ((s * 73 + 19) % 100) / 100f * size.width
        val sy = ((s * 41 + 11) % 60) / 100f * (size.height * 0.65f)
        val twinkle = 0.5f + 0.5f * sin((progress * 4f * PI + s).toDouble()).toFloat()
        drawCircle(
          color = IncandescentWhite.copy(alpha = nightAlpha * twinkle * 0.8f),
          radius = if (s % 3 == 0) 2.2f else 1.4f,
          center = Offset(sx, sy)
        )
      }
    }

    // 3. Outer Astronomical Chronograph Bezel Ring with Dynamic Specular Rim Shift
    val rimLightAngle = -90f + (daylightBlend * 110f - 55f)
    drawCircle(
      color = SteelDeepShadow.copy(alpha = 0.7f),
      radius = dialRadius,
      center = center
    )
    drawBeveledCircle(
      center = center,
      radius = dialRadius,
      strokeWidth = 10f,
      baseColor = lerp(TitaniumMid, BrassHighlight, daylightBlend * 0.45f),
      lightAngleDeg = rimLightAngle
    )

    // 4. Orbital Solar & Lunar Bodies on Opposing Celestial Arc
    val orbitRadius = dialRadius * 0.62f
    val orbitalAngleRad = ((daylightBlend * 180f - 180f) * PI / 180f).toFloat()

    // Solar Orb (rises to zenith as daylightBlend -> 1)
    val sunCenter = Offset(
      center.x + cos(orbitalAngleRad) * orbitRadius * 0.6f,
      center.y + sin(orbitalAngleRad) * orbitRadius * 0.65f
    )
    if (daylightBlend > 0.05f) {
      val sunRadius = 18f + daylightBlend * 8f
      drawVolumetricGlow(
        center = sunCenter,
        radius = sunRadius * 2.8f,
        color = Color(0xFFF6D88B),
        layers = 4,
        maxAlpha = 0.75f * daylightBlend
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(IncandescentWhite, BrassSpecular, FireOrange.copy(alpha = 0.8f)),
          center = sunCenter,
          radius = sunRadius
        ),
        radius = sunRadius,
        center = sunCenter
      )
    }

    // Lunar Crescent Orb (rises as nightAlpha -> 1)
    val moonCenter = Offset(
      center.x - cos(orbitalAngleRad) * orbitRadius * 0.6f,
      center.y - sin(orbitalAngleRad) * orbitRadius * 0.65f
    )
    if (nightAlpha > 0.05f) {
      val moonRadius = 16f + nightAlpha * 5f
      drawVolumetricGlow(
        center = moonCenter,
        radius = moonRadius * 2.4f,
        color = Color(0xFF8AB4F8),
        layers = 3,
        maxAlpha = 0.65f * nightAlpha
      )
      drawCircle(
        color = Color(0xFFE2E8F0).copy(alpha = nightAlpha),
        radius = moonRadius,
        center = moonCenter
      )
      // Crescent shadow cutout
      drawCircle(
        color = dynamicProfile.stageBackgroundTop.copy(alpha = nightAlpha),
        radius = moonRadius * 0.82f,
        center = Offset(moonCenter.x + moonRadius * 0.38f, moonCenter.y - moonRadius * 0.22f)
      )
    }

    // 5. Architectural Horizon Reflection Deck across Lower Half of Dial
    val horizonY = center.y + dialRadius * 0.22f
    drawLine(
      brush = Brush.horizontalGradient(
        colors = listOf(
          Color.Transparent,
          dynamicProfile.coreAccentColor.copy(alpha = 0.9f),
          IncandescentWhite.copy(alpha = 0.85f),
          dynamicProfile.coreAccentColor.copy(alpha = 0.9f),
          Color.Transparent
        )
      ),
      start = Offset(center.x - dialRadius * 0.88f, horizonY),
      end = Offset(center.x + dialRadius * 0.88f, horizonY),
      strokeWidth = 2.8f
    )

    // Shimmering water/metallic horizon reflection bars below horizon
    for (r in 1..4) {
      val ry = horizonY + r * 11f
      val halfSpan = dialRadius * (0.65f - r * 0.12f)
      drawLine(
        color = dynamicProfile.ambientGlowColor.copy(alpha = (0.55f - r * 0.10f).coerceAtLeast(0.1f)),
        start = Offset(center.x - halfSpan, ry),
        end = Offset(center.x + halfSpan, ry),
        strokeWidth = 2f
      )
    }

    drawCinematicLightSweep(progress, dialRadius)
  }
}
