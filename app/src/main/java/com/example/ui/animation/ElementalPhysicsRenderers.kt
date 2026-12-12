package com.example.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.animation.CinematicRenderUtils.BrassHighlight
import com.example.ui.animation.CinematicRenderUtils.BrassSpecular
import com.example.ui.animation.CinematicRenderUtils.CyanGlow
import com.example.ui.animation.CinematicRenderUtils.FireCrimson
import com.example.ui.animation.CinematicRenderUtils.FireOrange
import com.example.ui.animation.CinematicRenderUtils.IncandescentWhite
import com.example.ui.animation.CinematicRenderUtils.IncandescentYellow
import com.example.ui.animation.CinematicRenderUtils.SteelDeepShadow
import com.example.ui.animation.CinematicRenderUtils.SteelSpecular
import com.example.ui.animation.CinematicRenderUtils.TitaniumMid
import com.example.ui.animation.CinematicRenderUtils.activeContext
import com.example.ui.animation.CinematicRenderUtils.brassLinearBrush
import com.example.ui.animation.CinematicRenderUtils.drawBeveledCircle
import com.example.ui.animation.CinematicRenderUtils.drawCinematicLightSweep
import com.example.ui.animation.CinematicRenderUtils.drawFractalLightning
import com.example.ui.animation.CinematicRenderUtils.drawStageDayNightAmbience
import com.example.ui.animation.CinematicRenderUtils.drawVolumetricGlow
import com.example.ui.animation.CinematicRenderUtils.easeInOutCubic
import com.example.ui.animation.CinematicRenderUtils.metallicLinearBrush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object ElementalPhysicsRenderers {

  /**
   * 3. FIRE BLAST
   */
  fun DrawScope.renderFireBlast(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val flameRadius = size.minDimension / 2.3f

    drawVolumetricGlow(
      center = center,
      radius = flameRadius * (0.5f + progress * 0.7f),
      color = FireOrange,
      layers = 4,
      maxAlpha = (0.7f * (1f - progress * 0.4f)).coerceIn(0f, 1f)
    )

    val lobes = if (reducedEffects) 4 else 8
    for (i in 0 until lobes) {
      val angle = (i * (360f / lobes) * PI / 180f).toFloat()
      val turbulentDistance = flameRadius * 0.55f * (0.6f + sin((progress * 12f + i * 3).toDouble()).toFloat() * 0.25f)
      val lobeX = center.x + cos(angle) * turbulentDistance
      val lobeY = center.y + sin(angle) * turbulentDistance - (progress * 25f)

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(IncandescentYellow, FireOrange, FireCrimson, Color.Transparent),
          center = Offset(lobeX, lobeY),
          radius = flameRadius * 0.45f
        ),
        radius = flameRadius * 0.45f,
        center = Offset(lobeX, lobeY)
      )
    }

    val coreRadius = flameRadius * 0.35f * (1f - progress * 0.3f).coerceAtLeast(0.2f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(IncandescentWhite, IncandescentYellow, Color.Transparent),
        center = center,
        radius = coreRadius
      ),
      radius = coreRadius,
      center = center
    )

    if (!reducedEffects) {
      val emberCount = (20 * activeContext.quality.particleScale).toInt().coerceAtLeast(6)
      for (k in 0 until emberCount) {
        val seed = k * 37
        val phase = (progress * 1.6f + k.toFloat() / emberCount) % 1f
        val emberAngle = ((seed % 360) * PI / 180f).toFloat()
        val dist = (seed % (flameRadius.toInt().coerceAtLeast(1))).toFloat() * phase
        val ex = center.x + cos(emberAngle) * dist + sin((phase * 10f).toDouble()).toFloat() * 12f
        val ey = center.y + sin(emberAngle) * dist - (phase * flameRadius * 0.8f)

        val emberAlpha = (1f - phase).coerceIn(0f, 1f)
        drawCircle(
          color = if (k % 3 == 0) IncandescentWhite.copy(alpha = emberAlpha) else IncandescentYellow.copy(alpha = emberAlpha),
          radius = (2.8f * (1f - phase * 0.5f)).coerceAtLeast(1f),
          center = Offset(ex, ey)
        )
      }
    }
  }

  /**
   * 4. THUNDER STRIKE
   */
  fun DrawScope.renderThunderStrike(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val flashAlpha = if (progress < 0.25f) {
      (progress / 0.25f)
    } else {
      (1f - (progress - 0.25f) / 0.75f).coerceIn(0f, 1f)
    }

    drawRect(
      color = Color(0xFFE0E7FF).copy(alpha = flashAlpha * 0.28f),
      size = size
    )

    val topPoint = Offset(center.x, 15f)
    val impactPoint = Offset(center.x, size.height - 25f)
    val boltSeed = (progress * 10f).toInt()

    drawFractalLightning(
      start = topPoint,
      end = impactPoint,
      branchProbability = if (reducedEffects) 0.2f else 0.65f,
      seed = boltSeed,
      strokeColor = IncandescentWhite,
      glowColor = CyanGlow,
      width = 4.5f
    )

    if (!reducedEffects && progress > 0.1f && progress < 0.85f) {
      drawFractalLightning(
        start = Offset(center.x - 45f, 35f),
        end = Offset(center.x + 35f, size.height * 0.65f),
        branchProbability = 0.4f,
        seed = boltSeed + 101,
        strokeColor = IncandescentWhite,
        glowColor = Color(0xFF818CF8),
        width = 2.5f
      )
    }

    drawVolumetricGlow(impactPoint, 60f * flashAlpha, CyanGlow, layers = 3, maxAlpha = flashAlpha * 0.8f)
  }

  /**
   * 5. GLASS SHATTER
   */
  fun DrawScope.renderGlassShatter(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.3f

    val shardCount = if (reducedEffects) 12 else 24
    val explosionPhase = (progress * 1.25f).coerceIn(0f, 1f)
    val shardAlpha = (1f - progress * 0.75f).coerceIn(0.15f, 1f)

    for (i in 0 until shardCount) {
      val angleRad = (i * (360f / shardCount) * PI / 180f).toFloat()
      val baseDist = maxRadius * 0.4f + (i * 17 % (maxRadius * 0.5f).toInt().coerceAtLeast(1))
      val dynamicDist = baseDist + (explosionPhase * maxRadius * 0.75f)

      val sx = center.x + cos(angleRad) * dynamicDist
      val sy = center.y + sin(angleRad) * dynamicDist + (explosionPhase * explosionPhase * 35f)

      val shardSize = 18f + (i * 7 % 16)
      val shardRotation = (i * 45f + explosionPhase * 180f)

      rotate(shardRotation, pivot = Offset(sx, sy)) {
        val shardPath = Path().apply {
          moveTo(sx, sy - shardSize / 2f)
          lineTo(sx + shardSize * 0.7f, sy + shardSize * 0.3f)
          lineTo(sx - shardSize * 0.6f, sy + shardSize * 0.5f)
          close()
        }

        drawPath(
          path = shardPath,
          color = Color(0xFFBAE6FD).copy(alpha = 0.25f * shardAlpha)
        )
        drawPath(
          path = shardPath,
          color = SteelSpecular.copy(alpha = 0.9f * shardAlpha),
          style = Stroke(width = 1.6f)
        )
      }
    }

    for (r in listOf(0.2f, 0.4f, 0.65f)) {
      drawCircle(
        color = Color.White.copy(alpha = (0.4f * (1f - progress)).coerceAtLeast(0f)),
        radius = maxRadius * r,
        center = center,
        style = Stroke(width = 1.2f)
      )
    }
  }

  /**
   * 8. ICE FREEZE
   */
  fun DrawScope.renderIceFreeze(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.3f

    drawVolumetricGlow(
      center = center,
      radius = maxRadius * progress,
      color = Color(0xFF38BDF8),
      layers = 3,
      maxAlpha = 0.45f
    )

    val branches = 6
    val currentReach = maxRadius * (progress * 1.1f).coerceIn(0f, 1f)

    for (b in 0 until branches) {
      val mainAngleDeg = b * 60f
      val mainAngleRad = (mainAngleDeg * PI / 180f).toFloat()

      val endX = center.x + cos(mainAngleRad) * currentReach
      val endY = center.y + sin(mainAngleRad) * currentReach

      drawLine(
        color = Color.White,
        start = center,
        end = Offset(endX, endY),
        strokeWidth = 3f
      )

      if (!reducedEffects) {
        val featherCount = 5
        for (f in 1..featherCount) {
          val frac = f.toFloat() / (featherCount + 1)
          if (frac <= progress) {
            val fx = center.x + cos(mainAngleRad) * currentReach * frac
            val fy = center.y + sin(mainAngleRad) * currentReach * frac

            val lateralAngle1 = mainAngleRad + 30f * PI.toFloat() / 180f
            val lateralAngle2 = mainAngleRad - 30f * PI.toFloat() / 180f
            val lateralLen = 22f * (1f - frac)

            drawLine(
              color = Color(0xFFE0F2FE),
              start = Offset(fx, fy),
              end = Offset(fx + cos(lateralAngle1) * lateralLen, fy + sin(lateralAngle1) * lateralLen),
              strokeWidth = 1.5f
            )
            drawLine(
              color = Color(0xFFE0F2FE),
              start = Offset(fx, fy),
              end = Offset(fx + cos(lateralAngle2) * lateralLen, fy + sin(lateralAngle2) * lateralLen),
              strokeWidth = 1.5f
            )
          }
        }
      }
    }

    drawCircle(color = Color.White, radius = 6f, center = center)
  }

  /**
   * 13. SUB-ZERO CRYO LOCK
   */
  fun DrawScope.renderSubZeroCryo(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.4f

    drawVolumetricGlow(center, maxRadius * progress, CyanGlow, layers = 4, maxAlpha = 0.5f)
    drawCircle(
      color = Color(0xFF0284C7).copy(alpha = 0.3f),
      radius = maxRadius * progress,
      center = center
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.85f),
      radius = maxRadius * progress,
      center = center,
      style = Stroke(width = 2.5f)
    )
  }

  /**
   * 16. LIQUID METAL (Approved Style #10):
   * Cohesive ferrofluid-like mercury & champagne-gold droplets coalescing under surface tension
   * into a mirror-polished metallic security seal with concentric surface ripples.
   */
  fun DrawScope.renderMoltenMetal(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.3f
    val coalesce = easeInOutCubic(progress)

    // 1. Coalescing Liquid Metal Droplets converging toward center
    val dropletCount = 8
    for (d in 0 until dropletCount) {
      val angleRad = ((d * 45f + (1f - coalesce) * 55f) * PI / 180f).toFloat()
      val radialDist = maxRadius * 0.78f * (1f - coalesce)
      val dropCenter = Offset(
        center.x + cos(angleRad) * radialDist,
        center.y + sin(angleRad) * radialDist
      )
      val dropRadius = (16f + (d % 3) * 5f) * (1f - coalesce * 0.35f)

      // Liquid chrome-gold droplet body
      drawCircle(
        brush = if (d % 2 == 0) {
          metallicLinearBrush(
            Offset(dropCenter.x - dropRadius, dropCenter.y - dropRadius),
            Offset(dropCenter.x + dropRadius, dropCenter.y + dropRadius)
          )
        } else {
          brassLinearBrush(
            Offset(dropCenter.x - dropRadius, dropCenter.y - dropRadius),
            Offset(dropCenter.x + dropRadius, dropCenter.y + dropRadius)
          )
        },
        radius = dropRadius,
        center = dropCenter
      )
      // Specular mercury bead reflection dot
      drawCircle(
        color = IncandescentWhite.copy(alpha = 0.85f),
        radius = dropRadius * 0.26f,
        center = Offset(dropCenter.x - dropRadius * 0.3f, dropCenter.y - dropRadius * 0.3f)
      )
    }

    // 2. Central Mirror-Polished Liquid Metal Core Seal
    val coreRadius = maxRadius * (0.24f + coalesce * 0.34f)
    drawCircle(
      brush = metallicLinearBrush(
        Offset(center.x - coreRadius, center.y - coreRadius),
        Offset(center.x + coreRadius, center.y + coreRadius)
      ),
      radius = coreRadius,
      center = center
    )
    drawBeveledCircle(center, coreRadius, 8f, TitaniumMid, lightAngleDeg = 35f + progress * 60f)
    drawBeveledCircle(center, coreRadius * 0.68f, 4f, BrassHighlight, lightAngleDeg = -40f)

    // 3. Surface-Tension Damping Ripples across the liquid seal
    if (activeContext.hasEffect(VisualEffectType.RIPPLE_EFFECT) && coalesce > 0.35f) {
      val ripplePhase = ((coalesce - 0.35f) / 0.65f)
      for (r in 1..2) {
        val rr = coreRadius * (0.35f + ((ripplePhase + r * 0.4f) % 1f) * 0.60f)
        drawCircle(
          color = BrassSpecular.copy(alpha = (1f - ripplePhase) * 0.65f),
          radius = rr,
          center = center,
          style = Stroke(width = 2f)
        )
      }
    }

    // Specular meniscus highlight
    drawCircle(
      color = IncandescentWhite.copy(alpha = 0.78f),
      radius = coreRadius * 0.16f,
      center = Offset(center.x - coreRadius * 0.25f, center.y - coreRadius * 0.25f)
    )
    drawCircle(color = SteelDeepShadow, radius = coreRadius * 0.12f, center = center)

    drawCinematicLightSweep(progress, maxRadius)
  }

  /**
   * 22. SEISMIC FRACTURE BARRIER
   */
  fun DrawScope.renderSeismicFracture(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val length = size.minDimension * 0.75f

    drawLine(
      color = Color(0xFFEF4444),
      start = Offset(center.x - length / 2f, center.y),
      end = Offset(center.x + length / 2f, center.y),
      strokeWidth = 12f * progress
    )
    drawLine(
      color = IncandescentYellow,
      start = Offset(center.x - length / 2f, center.y),
      end = Offset(center.x + length / 2f, center.y),
      strokeWidth = 4f * progress
    )
  }

  /**
   * 29. SONIC RESONANCE RUPTURE
   */
  fun DrawScope.renderSonicResonance(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.3f

    for (i in 1..4) {
      val wavePhase = (progress * 1.5f + i * 0.25f) % 1f
      val waveRadius = maxRadius * wavePhase
      val waveAlpha = (1f - wavePhase).coerceIn(0f, 1f)

      drawCircle(
        color = CyanGlow.copy(alpha = waveAlpha * 0.75f),
        radius = waveRadius,
        center = center,
        style = Stroke(width = 3.5f * waveAlpha)
      )
    }
  }
}
