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
import com.example.ui.animation.CinematicRenderUtils.ElectricBlue
import com.example.ui.animation.CinematicRenderUtils.FireOrange
import com.example.ui.animation.CinematicRenderUtils.IncandescentWhite
import com.example.ui.animation.CinematicRenderUtils.IncandescentYellow
import com.example.ui.animation.CinematicRenderUtils.SteelHighlight
import com.example.ui.animation.CinematicRenderUtils.SteelSpecular
import com.example.ui.animation.CinematicRenderUtils.TitaniumDark
import com.example.ui.animation.CinematicRenderUtils.TitaniumMid
import com.example.ui.animation.CinematicRenderUtils.VioletGlow
import com.example.ui.animation.CinematicRenderUtils.activeContext
import com.example.ui.animation.CinematicRenderUtils.drawBeveledCircle
import com.example.ui.animation.CinematicRenderUtils.drawCinematicLightSweep
import com.example.ui.animation.CinematicRenderUtils.drawFractalLightning
import com.example.ui.animation.CinematicRenderUtils.drawStageDayNightAmbience
import com.example.ui.animation.CinematicRenderUtils.drawVolumetricGlow
import com.example.ui.animation.CinematicRenderUtils.easeInOutCubic
import com.example.ui.animation.CinematicRenderUtils.easeOutQuart
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object ElectroMagneticRenderers {

  /**
   * 6. LASER CUT:
   * Coherent focused laser beam with Gaussian bloom halo, localized incandescence pool
   * on steel plate, and tangential molten metal sparks spray.
   */
  fun DrawScope.renderLaserCut(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.4f

    drawCircle(color = TitaniumMid, radius = maxRadius, center = center)
    drawBeveledCircle(center, maxRadius, 4f, SteelHighlight)

    val cutAngleRad = (progress * 360f * PI / 180f).toFloat()
    val laserHeadX = center.x + maxRadius * 0.72f * cos(cutAngleRad)
    val laserHeadY = center.y + maxRadius * 0.72f * sin(cutAngleRad)
    val focalPoint = Offset(laserHeadX, laserHeadY)

    drawArc(
      brush = Brush.radialGradient(listOf(Color(0xFFEF4444), FireOrange, Color.Transparent), center, maxRadius),
      startAngle = 0f,
      sweepAngle = progress * 360f,
      useCenter = false,
      topLeft = Offset(center.x - maxRadius * 0.72f, center.y - maxRadius * 0.72f),
      size = Size(maxRadius * 1.44f, maxRadius * 1.44f),
      style = Stroke(width = 5.5f)
    )

    val beamEmitter = Offset(center.x - maxRadius * 1.1f, 15f)
    drawLine(
      color = CyanGlow.copy(alpha = 0.45f),
      start = beamEmitter,
      end = focalPoint,
      strokeWidth = 9f
    )
    drawLine(
      color = IncandescentWhite,
      start = beamEmitter,
      end = focalPoint,
      strokeWidth = 3f
    )

    drawVolumetricGlow(focalPoint, 32f, CyanGlow, layers = 3, maxAlpha = 0.9f)
    drawCircle(color = IncandescentWhite, radius = 6f, center = focalPoint)

    if (!reducedEffects) {
      val sparkTangent = cutAngleRad + (PI / 2f).toFloat()
      val sparkCount = (14 * activeContext.quality.particleScale).toInt().coerceAtLeast(6)
      for (s in 0 until sparkCount) {
        val sparkDist = (s * 8f + progress * 60f) % 55f
        val spread = ((s % 5 - 2) * 12f * PI / 180f).toFloat()
        val totalAngle = sparkTangent + spread
        val sx = focalPoint.x + cos(totalAngle) * sparkDist
        val sy = focalPoint.y + sin(totalAngle) * sparkDist

        val sparkAlpha = (1f - (sparkDist / 55f)).coerceIn(0f, 1f)
        drawCircle(
          color = if (s % 2 == 0) IncandescentWhite.copy(alpha = sparkAlpha) else IncandescentYellow.copy(alpha = sparkAlpha),
          radius = (2.5f * sparkAlpha).coerceAtLeast(1f),
          center = Offset(sx, sy)
        )
      }
    }
  }

  /**
   * 9. MAGNETIC FORCE:
   * Clustered iron filings and metal rods aligning along dipolar magnetic flux lines.
   */
  fun DrawScope.renderMagneticForce(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val poleDist = size.minDimension / 3.2f

    val northPole = Offset(center.x - poleDist, center.y)
    val southPole = Offset(center.x + poleDist, center.y)

    drawRect(color = Color(0xFFDC2626), topLeft = Offset(northPole.x - 18f, northPole.y - 28f), size = Size(20f, 56f))
    drawRect(color = SteelSpecular, topLeft = Offset(northPole.x - 18f, northPole.y - 28f), size = Size(20f, 56f), style = Stroke(2f))

    drawRect(color = ElectricBlue, topLeft = Offset(southPole.x - 2f, southPole.y - 28f), size = Size(20f, 56f))
    drawRect(color = SteelSpecular, topLeft = Offset(southPole.x - 2f, southPole.y - 28f), size = Size(20f, 56f), style = Stroke(2f))

    val archCount = 5
    for (a in 1..archCount) {
      val archRadiusY = a * 22f
      val fieldAlpha = (0.2f + a * 0.12f)
      drawArc(
        color = CyanGlow.copy(alpha = fieldAlpha),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - poleDist, center.y - archRadiusY),
        size = Size(poleDist * 2f, archRadiusY * 2f),
        style = Stroke(width = 1.6f)
      )
      drawArc(
        color = VioletGlow.copy(alpha = fieldAlpha),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - poleDist, center.y - archRadiusY),
        size = Size(poleDist * 2f, archRadiusY * 2f),
        style = Stroke(width = 1.6f)
      )
    }

    val filingCount = if (reducedEffects) 16 else 32
    val alignPhase = (progress * 1.3f).coerceIn(0f, 1f)

    for (f in 0 until filingCount) {
      val frac = (f.toFloat() / filingCount)
      val fx = northPole.x + (southPole.x - northPole.x) * frac
      val archHeight = sin(frac * PI).toFloat() * 55f
      val fy = if (f % 2 == 0) center.y - archHeight else center.y + archHeight

      val filingLength = 12f
      val tangentAngleRad = (frac * PI).toFloat()
      val alignAngleRad = (tangentAngleRad * alignPhase)

      drawLine(
        color = SteelSpecular,
        start = Offset(fx - cos(alignAngleRad) * filingLength / 2f, fy - sin(alignAngleRad) * filingLength / 2f),
        end = Offset(fx + cos(alignAngleRad) * filingLength / 2f, fy + sin(alignAngleRad) * filingLength / 2f),
        strokeWidth = 2.2f
      )
    }

    if (!reducedEffects && progress > 0.4f) {
      drawVolumetricGlow(center, 40f, CyanGlow, layers = 3, maxAlpha = 0.5f)
    }
  }

  /**
   * 18. ELECTRIC PULSE (Approved Style #6):
   * Concentric high-voltage electromagnetic shock rings discharging across a conductive security grid
   * with arc nodes and harmonic ripple attenuation.
   */
  fun DrawScope.renderEmpShockwave(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.2f

    // Conductive security grid base ring & 8 capacitor nodes
    drawBeveledCircle(center, maxRadius * 0.86f, 5f, TitaniumMid)
    val nodes = 8
    for (n in 0 until nodes) {
      val angleRad = (n * 45f * PI / 180f).toFloat()
      val nodePt = Offset(
        center.x + maxRadius * 0.86f * cos(angleRad),
        center.y + maxRadius * 0.86f * sin(angleRad)
      )
      drawCircle(color = BrassHighlight, radius = 5f, center = nodePt)
      if (!reducedEffects && progress in 0.15f..0.85f && n % 2 == ((progress * 8).toInt() % 2)) {
        drawFractalLightning(
          start = center,
          end = nodePt,
          branchProbability = 0.4f,
          seed = n * 23 + (progress * 12).toInt(),
          strokeColor = IncandescentWhite,
          glowColor = BrassSpecular,
          width = 2.2f
        )
      }
    }

    // Dual expanding electromagnetic pulse waves
    for (w in 0..1) {
      val wavePhase = ((progress + w * 0.32f) % 1f)
      val ringRadius = maxRadius * easeOutQuart(wavePhase)
      val ringAlpha = (1f - wavePhase).coerceIn(0f, 1f)

      drawVolumetricGlow(center, ringRadius, CyanGlow, layers = 3, maxAlpha = ringAlpha * 0.45f)
      drawCircle(
        color = BrassSpecular.copy(alpha = ringAlpha),
        radius = ringRadius,
        center = center,
        style = Stroke(width = 4f * ringAlpha + 1f)
      )
    }

    // Central high-voltage discharge capacitor core
    drawVolumetricGlow(center, maxRadius * 0.28f, BrassHighlight, layers = 3, maxAlpha = 0.8f)
    drawCircle(color = IncandescentWhite, radius = 8f, center = center)
  }

  /**
   * 21. CYBER SCANNER (Approved Style #3):
   * Precision biometric-style laser reticle sweeping across a geometric security mesh
   * with target acquisition brackets and telemetry lock indicators.
   */
  fun DrawScope.renderPhotonicPrism(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.25f
    val eased = easeInOutCubic(progress)

    // 1. Outer Metallic Reticle Bezel
    drawBeveledCircle(center, maxRadius, 8f, TitaniumMid, lightAngleDeg = 45f)
    drawCircle(
      color = BrassHighlight.copy(alpha = 0.35f),
      radius = maxRadius * 0.72f,
      center = center,
      style = Stroke(width = 1.5f)
    )
    drawCircle(
      color = BrassHighlight.copy(alpha = 0.25f),
      radius = maxRadius * 0.44f,
      center = center,
      style = Stroke(width = 1.2f)
    )

    // Crosshair reference axes
    drawLine(
      color = BrassHighlight.copy(alpha = 0.25f),
      start = Offset(center.x - maxRadius * 0.9f, center.y),
      end = Offset(center.x + maxRadius * 0.9f, center.y),
      strokeWidth = 1.2f
    )
    drawLine(
      color = BrassHighlight.copy(alpha = 0.25f),
      start = Offset(center.x, center.y - maxRadius * 0.9f),
      end = Offset(center.x, center.y + maxRadius * 0.9f),
      strokeWidth = 1.2f
    )

    // 2. Rotating Radar Sweep Sector
    val sweepAngle = progress * 360f
    rotate(sweepAngle, pivot = center) {
      drawArc(
        brush = Brush.sweepGradient(
          colors = listOf(
            Color.Transparent,
            BrassHighlight.copy(alpha = 0.05f),
            BrassSpecular.copy(alpha = 0.38f)
          ),
          center = center
        ),
        startAngle = 270f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(center.x - maxRadius * 0.92f, center.y - maxRadius * 0.92f),
        size = Size(maxRadius * 1.84f, maxRadius * 1.84f)
      )
      drawLine(
        color = IncandescentWhite,
        start = center,
        end = Offset(center.x + maxRadius * 0.92f, center.y),
        strokeWidth = 2.5f
      )
    }

    // 3. Vertical Coherent Laser Scan Line Traversing Target Zone
    if (activeContext.hasEffect(VisualEffectType.SCANNING_BEAM)) {
      val scanY = center.y - maxRadius * 0.75f + (sin(progress * 2f * PI).toFloat() * 0.5f + 0.5f) * maxRadius * 1.5f
      val halfChord = (maxRadius * 0.82f)
      drawLine(
        color = BrassHighlight.copy(alpha = 0.45f),
        start = Offset(center.x - halfChord, scanY),
        end = Offset(center.x + halfChord, scanY),
        strokeWidth = 8f
      )
      drawLine(
        color = IncandescentWhite,
        start = Offset(center.x - halfChord, scanY),
        end = Offset(center.x + halfChord, scanY),
        strokeWidth = 2.2f
      )
    }

    // 4. Target Acquisition Corner Brackets & Telemetry Lock Nodes
    val bracketOffset = maxRadius * (0.58f - eased * 0.14f)
    val bracketLen = 16f
    for (sx in listOf(-1f, 1f)) {
      for (sy in listOf(-1f, 1f)) {
        val corner = Offset(center.x + sx * bracketOffset, center.y + sy * bracketOffset)
        drawLine(
          color = BrassSpecular,
          start = corner,
          end = Offset(corner.x - sx * bracketLen, corner.y),
          strokeWidth = 3f
        )
        drawLine(
          color = BrassSpecular,
          start = corner,
          end = Offset(corner.x, corner.y - sy * bracketLen),
          strokeWidth = 3f
        )
      }
    }

    drawCircle(color = IncandescentWhite, radius = 4.5f, center = center)
  }

  /**
   * 25. ENERGY SHIELD (Approved Style #4):
   * Interlocking hexagonal force-field dome projecting kinetic deflection ripples,
   * perimeter barrier arcs, and golden core harmonics.
   */
  fun DrawScope.renderAegisBulwark(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val shieldRadius = size.minDimension / 2.3f
    val deploy = easeOutQuart((progress * 1.2f).coerceIn(0f, 1f))

    // Volumetric dome field
    drawVolumetricGlow(center, shieldRadius * deploy, CyanGlow, layers = 4, maxAlpha = 0.50f)

    // Outer armored shield emitter ring
    drawBeveledCircle(center, shieldRadius, 7f, TitaniumMid)

    // Concentric Hexagonal Force-Field Lattice
    for (layer in 1..3) {
      val hexRadius = shieldRadius * (layer / 3.2f) * deploy
      val hexPath = Path()
      for (v in 0..6) {
        val angleRad = ((v * 60f - 30f) * PI / 180f).toFloat()
        val vx = center.x + hexRadius * cos(angleRad)
        val vy = center.y + hexRadius * sin(angleRad)
        if (v == 0) hexPath.moveTo(vx, vy) else hexPath.lineTo(vx, vy)
      }
      hexPath.close()

      drawPath(
        path = hexPath,
        color = BrassHighlight.copy(alpha = 0.35f + layer * 0.18f),
        style = Stroke(width = if (layer == 3) 3f else 1.8f)
      )
    }

    // Kinetic Deflection Ripple Wave
    if (activeContext.hasEffect(VisualEffectType.RIPPLE_EFFECT)) {
      val rippleRadius = shieldRadius * 0.92f * ((progress * 1.4f) % 1f)
      val rippleAlpha = (1f - ((progress * 1.4f) % 1f)).coerceIn(0f, 1f)
      drawCircle(
        color = IncandescentWhite.copy(alpha = rippleAlpha * 0.7f),
        radius = rippleRadius,
        center = center,
        style = Stroke(width = 2.5f)
      )
    }

    // Central Shield Crest Core
    drawCircle(color = BrassSpecular, radius = 18f * deploy, center = center, style = Stroke(3f))
    drawCircle(color = IncandescentWhite, radius = 6.5f * deploy, center = center)
    drawCinematicLightSweep(progress, shieldRadius)
  }

  /**
   * 26. DIGITAL SCAN (Approved Style #9):
   * High-speed cryptographic matrix verification wave decoding structured security blocks
   * with a coherent horizontal light sweep.
   */
  fun DrawScope.renderTachyonBeam(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val gridSpan = size.minDimension * 0.76f
    val topLeft = Offset(center.x - gridSpan / 2f, center.y - gridSpan / 2f)

    // Outer frame bezel
    drawRect(
      color = TitaniumMid,
      topLeft = topLeft,
      size = Size(gridSpan, gridSpan),
      style = Stroke(width = 4f)
    )

    // Structured 6x6 cryptographic security matrix blocks
    val cols = 6
    val rows = 6
    val cellGap = 6f
    val cellSize = (gridSpan - cellGap * (cols + 1)) / cols
    val scanX = topLeft.x + gridSpan * progress

    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val cx = topLeft.x + cellGap + c * (cellSize + cellGap)
        val cy = topLeft.y + cellGap + r * (cellSize + cellGap)
        val cellCenter = cx + cellSize / 2f
        val distToScan = kotlin.math.abs(cellCenter - scanX)
        val isVerified = cellCenter <= scanX

        val highlightBoost = (1f - (distToScan / (gridSpan * 0.25f))).coerceIn(0f, 1f)
        val cellColor = when {
          highlightBoost > 0.5f -> IncandescentWhite.copy(alpha = 0.85f)
          isVerified -> BrassHighlight.copy(alpha = 0.55f + ((r + c) % 3) * 0.12f)
          else -> TitaniumDark.copy(alpha = 0.75f)
        }

        drawRect(
          color = cellColor,
          topLeft = Offset(cx, cy),
          size = Size(cellSize, cellSize)
        )
        drawRect(
          color = BrassSpecular.copy(alpha = if (isVerified) 0.7f else 0.22f),
          topLeft = Offset(cx, cy),
          size = Size(cellSize, cellSize),
          style = Stroke(width = 1.2f)
        )
      }
    }

    // Coherent Vertical Scanning Beam
    if (activeContext.hasEffect(VisualEffectType.SCANNING_BEAM)) {
      drawLine(
        color = BrassHighlight.copy(alpha = 0.45f),
        start = Offset(scanX, topLeft.y - 6f),
        end = Offset(scanX, topLeft.y + gridSpan + 6f),
        strokeWidth = 10f
      )
      drawLine(
        color = IncandescentWhite,
        start = Offset(scanX, topLeft.y - 6f),
        end = Offset(scanX, topLeft.y + gridSpan + 6f),
        strokeWidth = 2.6f
      )
    }

    drawCinematicLightSweep(progress, gridSpan * 0.6f)
  }
}
