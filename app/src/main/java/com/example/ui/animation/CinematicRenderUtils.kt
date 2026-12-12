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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

data class CinematicRenderContext(
  val quality: AnimationQualityPreset = AnimationQualityPreset.HIGH_QUALITY,
  val dayNightProfile: DayNightLightingProfile = DayNightAmbienceResolver.buildProfileForFactor(
    DayNightAmbienceMode.NIGHT,
    0f
  ),
  val enabledEffects: Set<VisualEffectType> = VisualEffectType.entries.toSet(),
  val reducedMotion: Boolean = false
) {
  fun hasEffect(effect: VisualEffectType): Boolean {
    if (quality == AnimationQualityPreset.BATTERY_SAVER) {
      return when (effect) {
        VisualEffectType.METALLIC_REFLECTIONS,
        VisualEffectType.AMBIENT_LIGHTING,
        VisualEffectType.SCANNING_BEAM,
        VisualEffectType.ENERGY_RINGS -> effect in enabledEffects
        else -> false
      }
    }
    return effect in enabledEffects
  }
}

object CinematicRenderUtils {

  @Volatile
  var activeContext: CinematicRenderContext = CinematicRenderContext()

  // Metallic Material Shaders (Black & Gold Cinematic Security)
  val TitaniumDark = Color(0xFF171719)
  val TitaniumMid = Color(0xFF28282C)
  val SteelHighlight = Color(0xFFC4B69C)
  val SteelSpecular = Color(0xFFF5F2EA)
  val SteelDeepShadow = Color(0xFF0B0B0D)

  val BrassDark = Color(0xFF6B501B)
  val BrassMid = Color(0xFF9A762A)
  val BrassHighlight = Color(0xFFD4AF5A)
  val BrassSpecular = Color(0xFFF0D99B)

  val CyanGlow = Color(0xFFF0D99B)
  val VioletGlow = Color(0xFFD4AF5A)
  val ElectricBlue = Color(0xFFC89B3C)
  val IncandescentWhite = Color(0xFFF5F2EA)
  val IncandescentYellow = Color(0xFFF0D99B)
  val FireOrange = Color(0xFFD49B38)
  val FireCrimson = Color(0xFFC94A4A)

  // Physical Easing Curves for Mechanical & Energy Transitions
  fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
  }

  fun easeOutQuart(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return 1f - (1f - x).pow(4)
  }

  fun easeOutBack(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return (1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)).coerceIn(0f, 1.12f)
  }

  fun metallicLinearBrush(start: Offset, end: Offset): Brush {
    val profile = activeContext.dayNightProfile
    val midTone = lerp(TitaniumMid, profile.metallicMidColor, 0.45f)
    val specTone = lerp(SteelSpecular, profile.metallicSpecularColor, 0.5f)
    return Brush.linearGradient(
      colors = listOf(
        TitaniumDark,
        midTone,
        specTone,
        midTone,
        SteelDeepShadow,
        midTone,
        SteelHighlight,
        TitaniumDark
      ),
      start = start,
      end = end
    )
  }

  fun brassLinearBrush(start: Offset, end: Offset): Brush {
    val profile = activeContext.dayNightProfile
    val highlight = lerp(BrassHighlight, profile.coreAccentColor, 0.4f)
    return Brush.linearGradient(
      colors = listOf(
        BrassDark,
        BrassMid,
        BrassSpecular,
        BrassMid,
        BrassDark,
        highlight,
        BrassDark
      ),
      start = start,
      end = end
    )
  }

  /**
   * Renders the Day/Night stage background ambience and subtle horizon lighting.
   */
  fun DrawScope.drawStageDayNightAmbience(progress: Float) {
    val ctx = activeContext
    val profile = ctx.dayNightProfile

    // Base vertical color-temperature gradient
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(profile.stageBackgroundTop, profile.stageBackgroundBottom)
      ),
      size = size
    )

    if (ctx.hasEffect(VisualEffectType.AMBIENT_LIGHTING)) {
      val center = Offset(size.width / 2f, size.height / 2f)
      val ambientRadius = size.minDimension * 0.72f
      val pulse = if (ctx.reducedMotion) 1f else (0.92f + 0.08f * sin(progress * 2f * PI).toFloat())
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            profile.ambientGlowColor.copy(alpha = 0.14f * pulse),
            profile.coreAccentColor.copy(alpha = 0.06f * pulse),
            Color.Transparent
          ),
          center = Offset(center.x, center.y * (1f - 0.18f * profile.daylightFactor)),
          radius = ambientRadius
        ),
        radius = ambientRadius,
        center = center
      )
    }
  }

  /**
   * Renders an angled specular light sweep across mechanical/optical surfaces.
   */
  fun DrawScope.drawCinematicLightSweep(progress: Float, radius: Float) {
    val ctx = activeContext
    if (!ctx.hasEffect(VisualEffectType.LIGHT_SWEEP) || ctx.reducedMotion) return
    val center = Offset(size.width / 2f, size.height / 2f)
    val sweepOffset = (progress * 2.2f - 0.6f) * radius * 2f
    val start = Offset(center.x - radius + sweepOffset - 24f, center.y - radius)
    val end = Offset(center.x - radius + sweepOffset + 24f, center.y + radius)

    drawLine(
      brush = Brush.linearGradient(
        colors = listOf(
          Color.Transparent,
          ctx.dayNightProfile.metallicSpecularColor.copy(alpha = 0.22f),
          Color.Transparent
        ),
        start = start,
        end = end
      ),
      start = Offset(center.x - radius * 0.85f + sweepOffset * 0.5f, center.y - radius * 0.85f),
      end = Offset(center.x - radius * 0.35f + sweepOffset * 0.5f, center.y + radius * 0.85f),
      strokeWidth = 26f
    )
  }

  fun DrawScope.drawVolumetricGlow(
    center: Offset,
    radius: Float,
    color: Color,
    layers: Int = 4,
    maxAlpha: Float = 0.55f
  ) {
    if (radius <= 0f) return
    val ctx = activeContext
    if (!ctx.hasEffect(VisualEffectType.GLOW_AND_BLOOM)) {
      drawCircle(
        color = color.copy(alpha = (maxAlpha * 0.35f).coerceIn(0f, 1f)),
        radius = radius * 0.45f,
        center = center
      )
      return
    }
    val effectiveLayers = layers.coerceAtMost(ctx.quality.volumetricLayers).coerceAtLeast(1)
    val modulatedColor = lerp(color, ctx.dayNightProfile.ambientGlowColor, 0.18f)
    for (i in effectiveLayers downTo 1) {
      val layerRadius = radius * (i.toFloat() / effectiveLayers.toFloat())
      val layerAlpha = (maxAlpha * (1f - (i - 1).toFloat() / effectiveLayers.toFloat())).coerceIn(0f, 1f)
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(modulatedColor.copy(alpha = layerAlpha), Color.Transparent),
          center = center,
          radius = layerRadius
        ),
        radius = layerRadius,
        center = center
      )
    }
  }

  fun DrawScope.drawBeveledCircle(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    baseColor: Color,
    lightAngleDeg: Float = 45f
  ) {
    val ctx = activeContext
    val dayLightShift = ctx.dayNightProfile.daylightFactor * -25f
    val effectiveLightAngle = lightAngleDeg + dayLightShift

    // Base metallic rim
    drawCircle(
      color = baseColor,
      radius = radius,
      center = center,
      style = Stroke(width = strokeWidth)
    )

    if (!ctx.hasEffect(VisualEffectType.METALLIC_REFLECTIONS)) return

    // Specular highlight arc on light-facing quadrant
    val highlightSweep = 88f
    val shadowSweep = 88f
    val specColor = lerp(SteelSpecular, ctx.dayNightProfile.metallicSpecularColor, 0.5f)

    drawArc(
      color = specColor.copy(alpha = 0.75f),
      startAngle = effectiveLightAngle - highlightSweep / 2f,
      sweepAngle = highlightSweep,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2f, radius * 2f),
      style = Stroke(width = (strokeWidth * 0.38f).coerceAtLeast(1.2f))
    )

    // Secondary brass rim reflection
    drawArc(
      color = BrassHighlight.copy(alpha = 0.4f),
      startAngle = effectiveLightAngle + 65f,
      sweepAngle = 45f,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2f, radius * 2f),
      style = Stroke(width = (strokeWidth * 0.25f).coerceAtLeast(1f))
    )

    // Shadow crevice on opposite quadrant
    drawArc(
      color = SteelDeepShadow.copy(alpha = 0.88f),
      startAngle = (effectiveLightAngle + 180f) - shadowSweep / 2f,
      sweepAngle = shadowSweep,
      useCenter = false,
      topLeft = Offset(center.x - radius, center.y - radius),
      size = Size(radius * 2f, radius * 2f),
      style = Stroke(width = (strokeWidth * 0.42f).coerceAtLeast(1.2f))
    )
  }

  fun DrawScope.drawGearTeeth(
    center: Offset,
    innerRadius: Float,
    outerRadius: Float,
    teethCount: Int,
    rotationDeg: Float,
    toothColor: Color,
    highlightColor: Color
  ) {
    val toothAngleStep = 360f / teethCount
    val toothWidthRatio = 0.44f
    val hasReflections = activeContext.hasEffect(VisualEffectType.METALLIC_REFLECTIONS)

    rotate(rotationDeg, pivot = center) {
      for (i in 0 until teethCount) {
        val baseAngleDeg = i * toothAngleStep
        val angleRad = (baseAngleDeg * PI / 180f).toFloat()
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)

        val p1 = Offset(center.x + innerRadius * cosA, center.y + innerRadius * sinA)
        val p2 = Offset(center.x + outerRadius * cosA, center.y + outerRadius * sinA)

        drawLine(
          color = toothColor,
          start = p1,
          end = p2,
          strokeWidth = (outerRadius * toothWidthRatio * 0.46f).coerceAtLeast(3.5f)
        )

        if (hasReflections) {
          // Specular involute tooth flank highlight
          drawLine(
            color = highlightColor,
            start = Offset(p1.x + 1.2f, p1.y + 1.2f),
            end = Offset(p2.x + 1.2f, p2.y + 1.2f),
            strokeWidth = 1.6f
          )
        }
      }
    }
  }

  fun DrawScope.drawFractalLightning(
    start: Offset,
    end: Offset,
    branchProbability: Float,
    seed: Int,
    strokeColor: Color,
    glowColor: Color,
    width: Float = 2.5f
  ) {
    if (!activeContext.hasEffect(VisualEffectType.ELECTRIC_SPARKS)) return
    val segments = if (activeContext.quality == AnimationQualityPreset.BATTERY_SAVER) 4 else 7
    val path = Path()
    path.moveTo(start.x, start.y)

    val dx = (end.x - start.x) / segments
    val dy = (end.y - start.y) / segments

    for (i in 1..segments) {
      val jitterX = if (i < segments) sin((seed + i * 17).toDouble()).toFloat() * 12f else 0f
      val jitterY = if (i < segments) cos((seed + i * 29).toDouble()).toFloat() * 12f else 0f
      val next = if (i == segments) end else Offset(start.x + dx * i + jitterX, start.y + dy * i + jitterY)
      path.lineTo(next.x, next.y)

      if (i % 2 == 0 && branchProbability > 0.3f && activeContext.quality.allowSecondaryEffects) {
        val branchEnd = Offset(
          next.x + jitterX * 1.4f,
          next.y + jitterY * 1.4f + 10f
        )
        drawLine(
          color = glowColor.copy(alpha = 0.5f),
          start = next,
          end = branchEnd,
          strokeWidth = width * 0.6f
        )
      }
    }

    if (activeContext.hasEffect(VisualEffectType.GLOW_AND_BLOOM)) {
      drawPath(
        path = path,
        color = glowColor.copy(alpha = 0.45f),
        style = Stroke(width = width * 3.2f)
      )
    }

    drawPath(
      path = path,
      color = strokeColor,
      style = Stroke(width = width)
    )
  }
}
