package com.example.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.animation.CinematicRenderUtils.BrassDark
import com.example.ui.animation.CinematicRenderUtils.BrassHighlight
import com.example.ui.animation.CinematicRenderUtils.BrassMid
import com.example.ui.animation.CinematicRenderUtils.BrassSpecular
import com.example.ui.animation.CinematicRenderUtils.CyanGlow
import com.example.ui.animation.CinematicRenderUtils.ElectricBlue
import com.example.ui.animation.CinematicRenderUtils.IncandescentWhite
import com.example.ui.animation.CinematicRenderUtils.IncandescentYellow
import com.example.ui.animation.CinematicRenderUtils.SteelDeepShadow
import com.example.ui.animation.CinematicRenderUtils.SteelHighlight
import com.example.ui.animation.CinematicRenderUtils.SteelSpecular
import com.example.ui.animation.CinematicRenderUtils.TitaniumDark
import com.example.ui.animation.CinematicRenderUtils.TitaniumMid
import com.example.ui.animation.CinematicRenderUtils.VioletGlow
import com.example.ui.animation.CinematicRenderUtils.activeContext
import com.example.ui.animation.CinematicRenderUtils.brassLinearBrush
import com.example.ui.animation.CinematicRenderUtils.drawBeveledCircle
import com.example.ui.animation.CinematicRenderUtils.drawCinematicLightSweep
import com.example.ui.animation.CinematicRenderUtils.drawFractalLightning
import com.example.ui.animation.CinematicRenderUtils.drawGearTeeth
import com.example.ui.animation.CinematicRenderUtils.drawStageDayNightAmbience
import com.example.ui.animation.CinematicRenderUtils.drawVolumetricGlow
import com.example.ui.animation.CinematicRenderUtils.easeInOutCubic
import com.example.ui.animation.CinematicRenderUtils.easeOutBack
import com.example.ui.animation.CinematicRenderUtils.easeOutQuart
import com.example.ui.animation.CinematicRenderUtils.metallicLinearBrush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object IndustrialSciFiRenderers {

  /**
   * 1. REACTOR IGNITION (Approved Style #1):
   * Industrial sci-fi fusion reactor with:
   * - Layered metallic containment rings & radial cooling fins
   * - Progressive stator coil illumination
   * - Counter-rotating inner & outer magnetic turbine impellers with smooth acceleration & deceleration
   * - Electric confinement arcs, expanding energy waves, and plasma particles
   * - Final stable locked-state composition (armed containment ring + precision central lock seal)
   */
  fun DrawScope.renderReactorIgnition(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val ctx = activeContext
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.25f

    // Multi-stage timing curves:
    // Stage A (0..0.28): Mechanical containment lock & coil pre-charge
    // Stage B (0.25..0.75): Turbine acceleration & electric confinement arc buildup
    // Stage C (0.55..0.88): Core plasma ignition & radial energy wave
    // Stage D (0.80..1.00): Deceleration into a stable locked-state composition
    val preChargePhase = (progress / 0.28f).coerceIn(0f, 1f)
    val spinCurve = easeInOutCubic(((progress - 0.10f) / 0.78f).coerceIn(0f, 1f))
    val settlePhase = easeOutQuart(((progress - 0.78f) / 0.22f).coerceIn(0f, 1f))

    // 1. Outer Octagonal/Circular Armored Stator Housing & Radial Cooling Fins
    drawCircle(
      color = SteelDeepShadow,
      radius = maxRadius * 1.02f,
      center = center
    )
    val finCount = 16
    for (f in 0 until finCount) {
      val finAngle = f * (360f / finCount)
      rotate(finAngle, pivot = center) {
        drawRect(
          color = TitaniumMid,
          topLeft = Offset(center.x - 3f, center.y - maxRadius * 1.03f),
          size = Size(6f, maxRadius * 0.14f)
        )
      }
    }

    drawCircle(
      brush = metallicLinearBrush(Offset(0f, 0f), Offset(size.width, size.height)),
      radius = maxRadius * 0.94f,
      center = center,
      style = Stroke(width = 15f)
    )
    drawBeveledCircle(center, maxRadius * 0.94f, 15f, TitaniumMid, lightAngleDeg = 35f + spinCurve * 25f)

    // 2. Secondary Brass-Inlaid Magnetic Containment Ring
    val innerRingRadius = maxRadius * 0.76f
    drawCircle(
      brush = brassLinearBrush(
        Offset(center.x - innerRingRadius, center.y - innerRingRadius),
        Offset(center.x + innerRingRadius, center.y + innerRingRadius)
      ),
      radius = innerRingRadius,
      center = center,
      style = Stroke(width = 7f)
    )
    drawBeveledCircle(center, innerRingRadius, 7f, BrassMid, lightAngleDeg = -45f)

    // 3. 8 Magnetic Stator Coils with Progressive Illumination
    val coilsCount = 8
    val coilAngleStep = 360f / coilsCount
    for (i in 0 until coilsCount) {
      val angleDeg = i * coilAngleStep
      val coilActivation = ((progress - 0.08f) * 2.2f - (i.toFloat() / coilsCount) * 0.45f).coerceIn(0f, 1f)
      val coilColor = if (coilActivation > 0f) {
        BrassHighlight.copy(alpha = 0.35f + coilActivation * 0.65f)
      } else {
        TitaniumDark
      }

      rotate(angleDeg, pivot = center) {
        // Armored coil housing bracket
        drawRect(
          color = TitaniumMid,
          topLeft = Offset(center.x - 9f, center.y - maxRadius * 0.94f),
          size = Size(18f, 24f)
        )
        // Copper/gold stator winding core
        drawRect(
          color = coilColor,
          topLeft = Offset(center.x - 6f, center.y - maxRadius * 0.92f),
          size = Size(12f, 19f)
        )
        if (coilActivation > 0.45f) {
          drawRect(
            color = IncandescentWhite.copy(alpha = ((coilActivation - 0.45f) * 1.8f).coerceIn(0f, 1f)),
            topLeft = Offset(center.x - 2.2f, center.y - maxRadius * 0.90f),
            size = Size(4.4f, 13f)
          )
        }
      }
    }

    // 4. Dual Counter-Rotating Magnetic Impeller Rings (Smooth Acceleration & Deceleration)
    val outerTurbineRot = if (reducedEffects || ctx.reducedMotion) 0f else spinCurve * 240f
    val innerTurbineRot = if (reducedEffects || ctx.reducedMotion) 0f else -spinCurve * 300f
    val outerTurbineRadius = maxRadius * 0.66f
    val innerTurbineRadius = maxRadius * 0.48f

    // Outer 12-blade impeller
    rotate(outerTurbineRot, pivot = center) {
      for (i in 0 until 12) {
        val angleRad = (i * 30f * PI / 180f).toFloat()
        val p1 = Offset(
          center.x + innerTurbineRadius * 0.85f * cos(angleRad),
          center.y + innerTurbineRadius * 0.85f * sin(angleRad)
        )
        val p2 = Offset(
          center.x + outerTurbineRadius * cos(angleRad + 0.14f),
          center.y + outerTurbineRadius * sin(angleRad + 0.14f)
        )
        drawLine(
          color = SteelSpecular.copy(alpha = 0.78f),
          start = p1,
          end = p2,
          strokeWidth = 3.2f
        )
      }
    }

    // Inner 8-vane counter-rotating core rotor
    rotate(innerTurbineRot, pivot = center) {
      drawCircle(
        color = BrassHighlight.copy(alpha = 0.55f),
        radius = innerTurbineRadius,
        center = center,
        style = Stroke(width = 2.5f)
      )
      for (i in 0 until 8) {
        val angleRad = (i * 45f * PI / 180f).toFloat()
        val p1 = Offset(
          center.x + innerTurbineRadius * 0.42f * cos(angleRad),
          center.y + innerTurbineRadius * 0.42f * sin(angleRad)
        )
        val p2 = Offset(
          center.x + innerTurbineRadius * 0.96f * cos(angleRad - 0.18f),
          center.y + innerTurbineRadius * 0.96f * sin(angleRad - 0.18f)
        )
        drawLine(
          color = BrassSpecular.copy(alpha = 0.85f),
          start = p1,
          end = p2,
          strokeWidth = 2.6f
        )
      }
    }

    // 5. Electric Confinement Arcs & Energy Waves (Active during buildup 0.22..0.88)
    if (!reducedEffects && progress in 0.20f..0.92f) {
      val arcEnvelope = sin(((progress - 0.20f) / 0.72f).coerceIn(0f, 1f) * PI).toFloat()
      val arcCount = if (ctx.quality == AnimationQualityPreset.HIGH_QUALITY) 4 else 2
      val seedBase = (progress * 18f).toInt()
      for (a in 0 until arcCount) {
        val coilIdx = (a * 2 + seedBase) % coilsCount
        val coilRad = (coilIdx * coilAngleStep * PI / 180f).toFloat()
        val startPt = Offset(
          center.x + innerRingRadius * 0.94f * cos(coilRad),
          center.y + innerRingRadius * 0.94f * sin(coilRad)
        )
        val endPt = Offset(
          center.x + maxRadius * 0.22f * cos(coilRad + 0.2f),
          center.y + maxRadius * 0.22f * sin(coilRad + 0.2f)
        )
        drawFractalLightning(
          start = startPt,
          end = endPt,
          branchProbability = 0.45f * arcEnvelope,
          seed = seedBase + a * 31,
          strokeColor = IncandescentWhite.copy(alpha = arcEnvelope),
          glowColor = BrassHighlight,
          width = 2.2f
        )
      }
    }

    // Expanding Energy Containment Wave Rings
    if (ctx.hasEffect(VisualEffectType.ENERGY_RINGS) && progress > 0.30f) {
      for (w in 0..1) {
        val wavePhase = ((progress - 0.30f + w * 0.24f) / 0.65f).coerceIn(0f, 1f)
        val waveRadius = maxRadius * (0.24f + wavePhase * 0.68f)
        val waveAlpha = (1f - wavePhase) * 0.65f
        drawCircle(
          color = BrassSpecular.copy(alpha = waveAlpha),
          radius = waveRadius,
          center = center,
          style = Stroke(width = 2.8f * (1f - wavePhase * 0.5f))
        )
      }
    }

    // 6. Orbital Plasma Micro-Particles
    if (!reducedEffects && ctx.hasEffect(VisualEffectType.PARTICLE_TRAILS) && progress > 0.18f) {
      val particleCount = (16 * ctx.quality.particleScale).toInt().coerceAtLeast(4)
      for (p in 0 until particleCount) {
        val orbitFrac = (p.toFloat() / particleCount)
        val angle = (orbitFrac * 2f * PI + spinCurve * 4.5f).toFloat()
        val radialDist = maxRadius * (0.30f + (p % 4) * 0.11f) * (1f - settlePhase * 0.22f)
        val px = center.x + cos(angle) * radialDist
        val py = center.y + sin(angle) * radialDist
        drawCircle(
          color = if (p % 2 == 0) IncandescentWhite.copy(alpha = 0.85f) else BrassSpecular.copy(alpha = 0.75f),
          radius = if (p % 3 == 0) 2.6f else 1.8f,
          center = Offset(px, py)
        )
      }
    }

    // 7. Central Reactor Core & Final Stable Locked-State Composition
    val corePulse = if (ctx.reducedMotion) 1f else (0.94f + 0.06f * sin(progress * 4f * PI).toFloat())
    val coreRadius = maxRadius * (0.18f + easeInOutCubic(progress) * 0.16f) * corePulse

    if (!reducedEffects) {
      drawVolumetricGlow(
        center = center,
        radius = coreRadius * 2.2f,
        color = CyanGlow,
        layers = 5,
        maxAlpha = (0.35f + progress * 0.45f).coerceIn(0f, 0.8f)
      )
      drawVolumetricGlow(
        center = center,
        radius = coreRadius * 1.3f,
        color = VioletGlow,
        layers = 3,
        maxAlpha = (0.45f + progress * 0.45f).coerceIn(0f, 0.9f)
      )
    }

    // Incandescent fusion core sphere
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(IncandescentWhite, BrassSpecular, BrassHighlight, Color.Transparent),
        center = center,
        radius = coreRadius.coerceAtLeast(10f)
      ),
      radius = coreRadius.coerceAtLeast(10f),
      center = center
    )

    // Stabilized Locked-State Containment Bezel & Emblem (locks into place at progress >= 0.70)
    if (settlePhase > 0.05f) {
      val lockRingRadius = maxRadius * 0.34f
      // Four mechanical containment clamps locking inward
      val clampOffset = (1f - settlePhase) * 18f
      for (c in 0 until 4) {
        rotate(c * 90f + 45f, pivot = center) {
          drawArc(
            color = SteelSpecular.copy(alpha = settlePhase),
            startAngle = -24f,
            sweepAngle = 48f,
            useCenter = false,
            topLeft = Offset(
              center.x - (lockRingRadius + clampOffset),
              center.y - (lockRingRadius + clampOffset)
            ),
            size = Size((lockRingRadius + clampOffset) * 2f, (lockRingRadius + clampOffset) * 2f),
            style = Stroke(width = 4.5f)
          )
        }
      }
      // Precision locked core ring
      drawCircle(
        color = BrassHighlight.copy(alpha = settlePhase),
        radius = lockRingRadius * 0.72f,
        center = center,
        style = Stroke(width = 2.2f)
      )
    }

    drawCinematicLightSweep(progress, maxRadius)
  }

  /**
   * 2. TITAN GEAR UNLOCK (Approved Style #2):
   * Precision-engineered triple-gear mechanical unlock sequence:
   * - Primary driving titanium gear (left), main brass-inlaid vault gear (right), and top escapement pinion
   * - Exact phase-aligned involute tooth meshing & spoke cutouts
   * - Mechanical escapement pawl release + dual hydraulic deadbolt retraction with recoil damping
   * - Subtle camera-like perspective scale expansion & final unlock breach illumination
   */
  fun DrawScope.renderTitanGearUnlock(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val ctx = activeContext
    val center = Offset(size.width / 2f, size.height / 2f)

    // Camera-like perspective zoom progression (subtle 0.94x -> 1.06x as mechanism releases)
    val cameraScale = if (ctx.reducedMotion) 1.0f else (0.94f + easeInOutCubic(progress) * 0.10f)
    val gearRadius = (size.minDimension / 3.35f) * cameraScale

    // Mechanical phases:
    // Phase 1 (0..0.28): Escapement latch disengagement
    // Phase 2 (0.20..0.82): Interlocking triple-gear rotation
    // Phase 3 (0.55..1.00): Dual hydraulic locking deadbolts retracting open + unlock light breach
    val latchRelease = easeOutBack((progress / 0.30f).coerceIn(0f, 1f))
    val gearSpin = easeInOutCubic(((progress - 0.14f) / 0.72f).coerceIn(0f, 1f))
    val boltRetract = easeInOutCubic(((progress - 0.50f) / 0.50f).coerceIn(0f, 1f))

    val gear1Center = Offset(center.x - gearRadius * 0.74f, center.y + gearRadius * 0.08f)
    val gear2Center = Offset(center.x + gearRadius * 0.74f, center.y + gearRadius * 0.08f)
    val pinionRadius = gearRadius * 0.52f
    val pinionCenter = Offset(center.x, center.y - gearRadius * 0.92f)

    val rotationAngle = if (reducedEffects || ctx.reducedMotion) gearSpin * 60f else gearSpin * 180f

    // 0. Central Vault Breach Illumination (glows behind gears as deadbolts retract)
    if (boltRetract > 0.05f) {
      val breachRadius = gearRadius * (0.55f + boltRetract * 0.85f)
      drawVolumetricGlow(
        center = center,
        radius = breachRadius,
        color = BrassSpecular,
        layers = 4,
        maxAlpha = 0.65f * boltRetract
      )
    }

    // 1. Large Driving Titanium Gear (Left) - Rotates Clockwise (14 teeth)
    drawGearAssembly(
      center = gear1Center,
      radius = gearRadius,
      teethCount = 14,
      rotationDeg = rotationAngle,
      isBrassRim = false
    )

    // 2. Driven Vault Gear (Right) - Counter-Rotates Anti-Clockwise (14 teeth, half-pitch offset)
    drawGearAssembly(
      center = gear2Center,
      radius = gearRadius,
      teethCount = 14,
      rotationDeg = -rotationAngle + (360f / 28f),
      isBrassRim = true
    )

    // 3. Top Escapement Pinion Gear (10 teeth, meshes at 14/10 angular ratio)
    val pinionRotation = -rotationAngle * (14f / 10f)
    drawGearAssembly(
      center = pinionCenter,
      radius = pinionRadius,
      teethCount = 10,
      rotationDeg = pinionRotation,
      isBrassRim = true
    )

    // 4. Dual Hydraulic Deadbolts (Left & Right Horizontal Bolts + Central Vertical Pin Retraction)
    val pinTravel = boltRetract * gearRadius * 0.82f
    val pinY = center.y - gearRadius * 0.45f - pinTravel
    val pinWidth = 24f * cameraScale
    val pinHeight = 48f * cameraScale

    // Vertical locking pin housing & retracting bolt
    drawRect(
      brush = metallicLinearBrush(
        Offset(center.x - pinWidth / 2f, pinY),
        Offset(center.x + pinWidth / 2f, pinY + pinHeight)
      ),
      topLeft = Offset(center.x - pinWidth / 2f, pinY),
      size = Size(pinWidth, pinHeight)
    )
    drawRect(
      color = SteelSpecular,
      topLeft = Offset(center.x - pinWidth / 2f, pinY),
      size = Size(pinWidth, pinHeight),
      style = Stroke(width = 2f)
    )
    // Status indicator strip on locking bolt (shifts from amber to bright champagne-gold on release)
    drawRect(
      color = if (boltRetract > 0.65f) IncandescentWhite else BrassHighlight.copy(alpha = 0.45f + latchRelease * 0.55f),
      topLeft = Offset(center.x - 3f, pinY + 6f),
      size = Size(6f, (pinHeight - 12f).coerceAtLeast(4f))
    )

    // Lower counter-bolt retracting downward
    val lowerPinY = center.y + gearRadius * 0.15f + pinTravel
    drawRect(
      brush = metallicLinearBrush(
        Offset(center.x - pinWidth * 0.42f, lowerPinY),
        Offset(center.x + pinWidth * 0.42f, lowerPinY + pinHeight * 0.75f)
      ),
      topLeft = Offset(center.x - pinWidth * 0.42f, lowerPinY),
      size = Size(pinWidth * 0.84f, pinHeight * 0.75f)
    )
    drawRect(
      color = BrassHighlight,
      topLeft = Offset(center.x - pinWidth * 0.42f, lowerPinY),
      size = Size(pinWidth * 0.84f, pinHeight * 0.75f),
      style = Stroke(width = 1.6f)
    )

    // 5. Mechanical Contact Micro-Sparks at Gear Mesh Point
    if (!reducedEffects && ctx.hasEffect(VisualEffectType.ELECTRIC_SPARKS) && progress in 0.22f..0.82f) {
      val meshPoint = Offset(center.x, center.y + gearRadius * 0.08f)
      val sparkCount = (8 * ctx.quality.particleScale).toInt().coerceAtLeast(3)
      for (s in 0 until sparkCount) {
        val sparkPhase = ((progress * 5f + s * 0.17f) % 1f)
        val angle = ((s * 47 - 90) * PI / 180f).toFloat()
        val dist = sparkPhase * 28f
        val sx = meshPoint.x + cos(angle) * dist
        val sy = meshPoint.y + sin(angle) * dist
        drawCircle(
          color = IncandescentYellow.copy(alpha = (1f - sparkPhase).coerceIn(0f, 1f)),
          radius = 2.2f * (1f - sparkPhase * 0.5f),
          center = Offset(sx, sy)
        )
      }
    }

    drawCinematicLightSweep(progress, gearRadius * 1.7f)
  }

  private fun DrawScope.drawGearAssembly(
    center: Offset,
    radius: Float,
    teethCount: Int,
    rotationDeg: Float,
    isBrassRim: Boolean
  ) {
    // Involute gear teeth
    drawGearTeeth(
      center = center,
      innerRadius = radius * 0.80f,
      outerRadius = radius,
      teethCount = teethCount,
      rotationDeg = rotationDeg,
      toothColor = if (isBrassRim) BrassMid else TitaniumMid,
      highlightColor = if (isBrassRim) BrassSpecular else SteelSpecular
    )

    // Main gear body disc
    drawCircle(
      brush = if (isBrassRim) {
        brassLinearBrush(
          Offset(center.x - radius, center.y - radius),
          Offset(center.x + radius, center.y + radius)
        )
      } else {
        metallicLinearBrush(
          Offset(center.x - radius, center.y - radius),
          Offset(center.x + radius, center.y + radius)
        )
      },
      radius = radius * 0.84f,
      center = center
    )
    drawBeveledCircle(
      center = center,
      radius = radius * 0.84f,
      strokeWidth = 6f,
      baseColor = if (isBrassRim) BrassMid else TitaniumMid,
      lightAngleDeg = 40f
    )

    // Internal recessed chamber & rotating structural spokes
    drawCircle(
      color = SteelDeepShadow,
      radius = radius * 0.58f,
      center = center
    )

    rotate(rotationDeg, pivot = center) {
      val spokes = 6
      for (s in 0 until spokes) {
        val spokeAngle = (s * (360f / spokes) * PI / 180f).toFloat()
        drawLine(
          color = if (isBrassRim) BrassHighlight else SteelHighlight,
          start = Offset(
            center.x + radius * 0.24f * cos(spokeAngle),
            center.y + radius * 0.24f * sin(spokeAngle)
          ),
          end = Offset(
            center.x + radius * 0.62f * cos(spokeAngle),
            center.y + radius * 0.62f * sin(spokeAngle)
          ),
          strokeWidth = (radius * 0.11f).coerceAtLeast(3.5f)
        )
      }
    }

    // Precision Center Brass Axle Hub & Bearing Bolts
    drawCircle(
      brush = brassLinearBrush(
        Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
        Offset(center.x + radius * 0.28f, center.y + radius * 0.28f)
      ),
      radius = radius * 0.28f,
      center = center
    )
    drawBeveledCircle(center, radius * 0.28f, 3f, BrassHighlight)
    drawCircle(color = SteelDeepShadow, radius = radius * 0.11f, center = center)
  }

  /**
   * 7. VAULT EXPLOSION:
   * Heavy octagonal armored blast door hydraulic release, recoil separation,
   * realistic expanding smoke particulate, and bouncing incandescent metal sparks.
   */
  fun DrawScope.renderVaultExplosion(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val vaultRadius = size.minDimension / 2.3f

    val blastOpening = (easeOutQuart(progress) * 44f).coerceAtMost(52f)
    val recoilLeft = Offset(center.x - blastOpening, center.y)
    val recoilRight = Offset(center.x + blastOpening, center.y)

    val leftPath = Path().apply {
      moveTo(recoilLeft.x, recoilLeft.y - vaultRadius)
      lineTo(recoilLeft.x - vaultRadius * 0.7f, recoilLeft.y - vaultRadius * 0.7f)
      lineTo(recoilLeft.x - vaultRadius, recoilLeft.y)
      lineTo(recoilLeft.x - vaultRadius * 0.7f, recoilLeft.y + vaultRadius * 0.7f)
      lineTo(recoilLeft.x, recoilLeft.y + vaultRadius)
      close()
    }
    drawPath(leftPath, metallicLinearBrush(Offset(0f, 0f), Offset(center.x, center.y)))
    drawPath(leftPath, SteelHighlight, style = Stroke(width = 3f))

    val rightPath = Path().apply {
      moveTo(recoilRight.x, recoilRight.y - vaultRadius)
      lineTo(recoilRight.x + vaultRadius * 0.7f, recoilRight.y - vaultRadius * 0.7f)
      lineTo(recoilRight.x + vaultRadius, recoilRight.y)
      lineTo(recoilRight.x + vaultRadius * 0.7f, recoilRight.y + vaultRadius * 0.7f)
      lineTo(recoilRight.x, recoilRight.y + vaultRadius)
      close()
    }
    drawPath(rightPath, metallicLinearBrush(Offset(center.x, 0f), Offset(size.width, center.y)))
    drawPath(rightPath, SteelHighlight, style = Stroke(width = 3f))

    for (step in -2..2) {
      val boltY = center.y + step * 28f
      drawRect(
        color = SteelSpecular,
        topLeft = Offset(center.x - 14f, boltY - 4f),
        size = Size(28f, 8f)
      )
    }

    if (!reducedEffects && progress > 0.15f) {
      val sparkPhase = (progress - 0.15f) / 0.85f
      val sparkAlpha = (1f - sparkPhase).coerceIn(0f, 1f)
      drawVolumetricGlow(center, vaultRadius * 0.9f * sparkPhase, Color(0xFFF97316), layers = 3, maxAlpha = sparkAlpha * 0.6f)

      val count = (24 * activeContext.quality.particleScale).toInt().coerceAtLeast(8)
      for (i in 0 until count) {
        val angle = (i * (360f / count) * PI / 180f).toFloat()
        val speed = (40f + (i * 13 % 60)) * sparkPhase
        val sparkX = center.x + cos(angle) * speed
        val sparkY = center.y + sin(angle) * speed + (sparkPhase * sparkPhase * 25f)

        drawCircle(
          color = if (i % 2 == 0) Color.White else Color(0xFFFDE047),
          radius = (3.5f * sparkAlpha).coerceAtLeast(1f),
          center = Offset(sparkX, sparkY)
        )
      }
    }
  }

  /**
   * 15. MECHANICAL IRIS (Approved Style #8):
   * 12-blade overlapping titanium shutter diaphragm rotating in unison with optical focus ring calibration.
   */
  fun DrawScope.renderCyberneticIris(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.25f
    val blades = 12
    val bladeAngleStep = 360f / blades
    val openFactor = easeInOutCubic((progress * 1.15f).coerceIn(0f, 1f))

    // Outer optical housing & degree calibration ring
    drawCircle(color = TitaniumDark, radius = maxRadius, center = center)
    drawBeveledCircle(center, maxRadius, 12f, TitaniumMid, lightAngleDeg = 30f + openFactor * 40f)
    drawCircle(
      color = BrassHighlight.copy(alpha = 0.65f),
      radius = maxRadius * 0.90f,
      center = center,
      style = Stroke(width = 2f)
    )

    // Aperture glow inside iris opening
    val apertureRadius = (openFactor * maxRadius * 0.68f).coerceAtLeast(6f)
    drawVolumetricGlow(center, apertureRadius * 1.25f, CyanGlow, layers = 4, maxAlpha = 0.7f)

    // 12 Overlapping Mechanical Shutter Blades
    for (i in 0 until blades) {
      val angleDeg = i * bladeAngleStep + (openFactor * 48f)
      rotate(angleDeg, pivot = center) {
        val innerEdge = openFactor * maxRadius * 0.56f
        val path = Path().apply {
          moveTo(center.x + innerEdge, center.y - 4f)
          lineTo(center.x + maxRadius * 0.88f, center.y - 16f)
          lineTo(center.x + maxRadius * 0.84f, center.y + 22f)
          lineTo(center.x + innerEdge * 0.92f, center.y + 10f)
          close()
        }
        drawPath(path, metallicLinearBrush(center, Offset(center.x + maxRadius, center.y)))
        drawPath(
          path,
          if (i % 2 == 0) BrassHighlight.copy(alpha = 0.65f) else SteelHighlight.copy(alpha = 0.65f),
          style = Stroke(width = 1.5f)
        )
        // Pivot pin on each blade
        drawCircle(
          color = BrassSpecular,
          radius = 2.4f,
          center = Offset(center.x + maxRadius * 0.80f, center.y - 6f)
        )
      }
    }

    // Inner optical lens rim
    drawCircle(
      color = BrassSpecular.copy(alpha = 0.85f),
      radius = apertureRadius,
      center = center,
      style = Stroke(width = 2.2f)
    )

    drawCinematicLightSweep(progress, maxRadius)
  }

  /**
   * 17. PARTICLE BURST (Approved Style #11):
   * High-velocity radial emission of golden kinetic micro-particles with velocity drag trails and shock rings.
   */
  fun DrawScope.renderParticleAccelerator(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val ctx = activeContext
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = size.minDimension / 2.2f
    val burstProgress = easeOutQuart(progress)

    // Expanding kinetic shock rings
    for (ring in 0..1) {
      val ringPhase = ((progress - ring * 0.18f) / 0.82f).coerceIn(0f, 1f)
      val ringRadius = maxRadius * easeOutQuart(ringPhase)
      val ringAlpha = (1f - ringPhase).coerceIn(0f, 1f)
      drawCircle(
        color = BrassHighlight.copy(alpha = ringAlpha * 0.65f),
        radius = ringRadius,
        center = center,
        style = Stroke(width = 3f * (1f - ringPhase * 0.5f))
      )
    }

    // Radial kinetic particles with luminous velocity drag trails
    val particleCount = if (reducedEffects) 14 else (36 * ctx.quality.particleScale).toInt().coerceAtLeast(16)
    for (i in 0 until particleCount) {
      val angleRad = ((i * (360f / particleCount) + (i % 3) * 7f) * PI / 180f).toFloat()
      val speedTier = 0.55f + (i % 5) * 0.11f
      val currentDist = maxRadius * burstProgress * speedTier
      val tailDist = (currentDist - 24f * (1f - progress * 0.4f)).coerceAtLeast(0f)

      val head = Offset(center.x + cos(angleRad) * currentDist, center.y + sin(angleRad) * currentDist)
      val tail = Offset(center.x + cos(angleRad) * tailDist, center.y + sin(angleRad) * tailDist)
      val alpha = (1f - progress * 0.55f).coerceIn(0.2f, 1f)

      if (ctx.hasEffect(VisualEffectType.PARTICLE_TRAILS)) {
        drawLine(
          brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, BrassHighlight.copy(alpha = alpha * 0.8f), IncandescentWhite.copy(alpha = alpha)),
            start = tail,
            end = head
          ),
          start = tail,
          end = head,
          strokeWidth = if (i % 3 == 0) 3.2f else 2.0f
        )
      }

      drawCircle(
        color = if (i % 2 == 0) IncandescentWhite.copy(alpha = alpha) else BrassSpecular.copy(alpha = alpha),
        radius = if (i % 3 == 0) 3.4f else 2.4f,
        center = head
      )
    }

    // Central ignition core
    val coreRadius = maxRadius * 0.22f * (1f - progress * 0.5f).coerceAtLeast(0.3f)
    drawVolumetricGlow(center, coreRadius * 2.2f, CyanGlow, layers = 4, maxAlpha = 0.8f)
    drawCircle(color = IncandescentWhite, radius = coreRadius * 0.55f, center = center)
  }

  /**
   * 20. VAULT DOOR (Approved Style #5):
   * Bank-grade circular fortress vault door with rotating 8-spoke wheel,
   * 8 synchronized radial locking pistons, brushed steel bevels, and hydraulic breach sweep.
   */
  fun DrawScope.renderHydraulicVault(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val vaultRadius = size.minDimension / 2.25f

    // Phase 1 (0..0.45): 8-spoke wheel spins 120 deg
    // Phase 2 (0.35..0.75): 8 radial perimeter locking bolts retract inward
    // Phase 3 (0.65..1.00): Vault door swings/translates slightly revealing golden interior glow
    val wheelPhase = easeInOutCubic((progress / 0.50f).coerceIn(0f, 1f))
    val boltRetract = easeInOutCubic(((progress - 0.35f) / 0.40f).coerceIn(0f, 1f))
    val doorOpen = easeInOutCubic(((progress - 0.65f) / 0.35f).coerceIn(0f, 1f))

    // Interior golden security chamber glow when vault opens
    if (doorOpen > 0.02f) {
      drawVolumetricGlow(
        center = center,
        radius = vaultRadius * 0.95f,
        color = BrassSpecular,
        layers = 4,
        maxAlpha = 0.75f * doorOpen
      )
    }

    // Outer Vault Frame Ring
    drawCircle(color = SteelDeepShadow, radius = vaultRadius * 1.03f, center = center)
    drawBeveledCircle(center, vaultRadius, 14f, TitaniumMid, lightAngleDeg = 45f)

    // Door center shifts slightly on heavy hinge during final open phase
    val doorCenter = Offset(center.x + doorOpen * 16f, center.y)
    val slabRadius = vaultRadius * 0.82f

    // 8 Radial Chrome Locking Bolts around perimeter
    for (b in 0 until 8) {
      val boltAngleDeg = b * 45f
      rotate(boltAngleDeg, pivot = doorCenter) {
        val boltExtension = (1f - boltRetract) * (vaultRadius * 0.16f)
        drawRect(
          color = SteelSpecular,
          topLeft = Offset(doorCenter.x - 6f, doorCenter.y - slabRadius - boltExtension),
          size = Size(12f, 22f)
        )
        drawRect(
          color = BrassHighlight,
          topLeft = Offset(doorCenter.x - 3f, doorCenter.y - slabRadius - boltExtension + 3f),
          size = Size(6f, 14f)
        )
      }
    }

    // Main Armored Circular Vault Slab
    drawCircle(
      brush = metallicLinearBrush(
        Offset(doorCenter.x - slabRadius, doorCenter.y - slabRadius),
        Offset(doorCenter.x + slabRadius, doorCenter.y + slabRadius)
      ),
      radius = slabRadius,
      center = doorCenter
    )
    drawBeveledCircle(doorCenter, slabRadius, 10f, TitaniumMid, lightAngleDeg = 35f)
    drawBeveledCircle(doorCenter, slabRadius * 0.68f, 4f, BrassMid, lightAngleDeg = -45f)

    // Rotating 8-Spoke Captain's Vault Wheel in Center
    val wheelRadius = slabRadius * 0.44f
    val wheelRotation = if (reducedEffects) wheelPhase * 45f else wheelPhase * 135f
    rotate(wheelRotation, pivot = doorCenter) {
      for (s in 0 until 8) {
        val spokeRad = (s * 45f * PI / 180f).toFloat()
        val endPt = Offset(
          doorCenter.x + cos(spokeRad) * wheelRadius * 1.18f,
          doorCenter.y + sin(spokeRad) * wheelRadius * 1.18f
        )
        drawLine(
          color = BrassSpecular,
          start = doorCenter,
          end = endPt,
          strokeWidth = 4.5f
        )
        drawCircle(
          color = SteelSpecular,
          radius = 4f,
          center = endPt
        )
      }
      drawCircle(
        color = BrassHighlight,
        radius = wheelRadius,
        center = doorCenter,
        style = Stroke(width = 6f)
      )
    }

    // Central Spindle Hub
    drawCircle(color = BrassDark, radius = wheelRadius * 0.32f, center = doorCenter)
    drawCircle(color = BrassSpecular, radius = wheelRadius * 0.14f, center = doorCenter)

    drawCinematicLightSweep(progress, vaultRadius)
  }

  /**
   * 24. ION THRUSTER BURN
   */
  fun DrawScope.renderIonThruster(progress: Float, reducedEffects: Boolean) {
    drawStageDayNightAmbience(progress)

    val center = Offset(size.width / 2f, size.height / 2f)
    val nozzleY = center.y - 30f

    drawRect(
      color = TitaniumMid,
      topLeft = Offset(center.x - 45f, nozzleY - 20f),
      size = Size(90f, 20f)
    )
    drawRect(
      color = SteelSpecular,
      topLeft = Offset(center.x - 45f, nozzleY - 20f),
      size = Size(90f, 20f),
      style = Stroke(width = 2f)
    )

    val plumeLength = 120f * easeOutQuart(progress)
    val plumePath = Path().apply {
      moveTo(center.x - 35f, nozzleY)
      lineTo(center.x + 35f, nozzleY)
      lineTo(center.x + 55f, nozzleY + plumeLength)
      lineTo(center.x - 55f, nozzleY + plumeLength)
      close()
    }

    drawPath(
      plumePath,
      Brush.verticalGradient(
        colors = listOf(Color.White, CyanGlow, ElectricBlue, Color.Transparent),
        startY = nozzleY,
        endY = (nozzleY + plumeLength).coerceAtLeast(nozzleY + 1f)
      )
    )

    if (!reducedEffects) {
      drawVolumetricGlow(Offset(center.x, nozzleY + plumeLength * 0.4f), 55f, CyanGlow, layers = 3, maxAlpha = 0.6f)
    }
  }
}
