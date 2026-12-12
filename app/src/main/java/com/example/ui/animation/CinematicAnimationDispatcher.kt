package com.example.ui.animation

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.animation.ElectroMagneticRenderers.renderAegisBulwark
import com.example.ui.animation.ElectroMagneticRenderers.renderEmpShockwave
import com.example.ui.animation.ElectroMagneticRenderers.renderLaserCut
import com.example.ui.animation.ElectroMagneticRenderers.renderMagneticForce
import com.example.ui.animation.ElectroMagneticRenderers.renderPhotonicPrism
import com.example.ui.animation.ElectroMagneticRenderers.renderTachyonBeam
import com.example.ui.animation.ElementalPhysicsRenderers.renderFireBlast
import com.example.ui.animation.ElementalPhysicsRenderers.renderGlassShatter
import com.example.ui.animation.ElementalPhysicsRenderers.renderIceFreeze
import com.example.ui.animation.ElementalPhysicsRenderers.renderMoltenMetal
import com.example.ui.animation.ElementalPhysicsRenderers.renderSeismicFracture
import com.example.ui.animation.ElementalPhysicsRenderers.renderSonicResonance
import com.example.ui.animation.ElementalPhysicsRenderers.renderSubZeroCryo
import com.example.ui.animation.ElementalPhysicsRenderers.renderThunderStrike
import com.example.ui.animation.IndustrialSciFiRenderers.renderCyberneticIris
import com.example.ui.animation.IndustrialSciFiRenderers.renderHydraulicVault
import com.example.ui.animation.IndustrialSciFiRenderers.renderIonThruster
import com.example.ui.animation.IndustrialSciFiRenderers.renderParticleAccelerator
import com.example.ui.animation.IndustrialSciFiRenderers.renderReactorIgnition
import com.example.ui.animation.IndustrialSciFiRenderers.renderTitanGearUnlock
import com.example.ui.animation.IndustrialSciFiRenderers.renderVaultExplosion
import com.example.ui.animation.QuantumCosmicRenderers.renderBioHelix
import com.example.ui.animation.QuantumCosmicRenderers.renderDarkMatter
import com.example.ui.animation.QuantumCosmicRenderers.renderHyperDrive
import com.example.ui.animation.QuantumCosmicRenderers.renderNanoSwarm
import com.example.ui.animation.QuantumCosmicRenderers.renderNeuralSynapse
import com.example.ui.animation.QuantumCosmicRenderers.renderObsidianMonolith
import com.example.ui.animation.QuantumCosmicRenderers.renderPlasmaCoreBurst
import com.example.ui.animation.QuantumCosmicRenderers.renderQuantumSingularity
import com.example.ui.animation.QuantumCosmicRenderers.renderSupernova
import kotlin.math.cos
import kotlin.math.sin

object CinematicAnimationDispatcher {

  fun DrawScope.renderPreset(
    presetId: Int,
    progress: Float,
    reducedEffects: Boolean,
    qualityPreset: AnimationQualityPreset = if (reducedEffects) AnimationQualityPreset.BATTERY_SAVER else AnimationQualityPreset.HIGH_QUALITY,
    dayNightProfile: DayNightLightingProfile = DayNightAmbienceResolver.resolveProfile(DayNightAmbienceMode.AUTO),
    enabledEffects: Set<VisualEffectType> = VisualEffectType.entries.toSet(),
    reducedMotion: Boolean = reducedEffects
  ) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val effectiveReduced = reducedEffects || reducedMotion || qualityPreset == AnimationQualityPreset.BATTERY_SAVER

    val context = CinematicRenderContext(
      quality = qualityPreset,
      dayNightProfile = dayNightProfile,
      enabledEffects = enabledEffects,
      reducedMotion = reducedMotion
    )
    CinematicRenderUtils.activeContext = context

    // Subtle controlled screen-shake micro-impulse only for kinetic presets when enabled & not in reduced motion
    val preset = Catalog30Animations.find { it.id == presetId }
    val supportsShake = preset?.effects?.contains(VisualEffectType.SCREEN_SHAKE) == true
    val applyShake = supportsShake &&
      context.hasEffect(VisualEffectType.SCREEN_SHAKE) &&
      !effectiveReduced &&
      clampedProgress in 0.15f..0.55f

    val shakeEnvelope = if (applyShake) (1f - (clampedProgress - 0.15f) / 0.40f).coerceIn(0f, 1f) else 0f
    val dx = if (applyShake) sin(clampedProgress * 90.0).toFloat() * 3.5f * shakeEnvelope else 0f
    val dy = if (applyShake) cos(clampedProgress * 110.0).toFloat() * 3.5f * shakeEnvelope else 0f

    withTransform({
      if (dx != 0f || dy != 0f) {
        translate(left = dx, top = dy)
      }
    }) {
      when (presetId) {
        1 -> renderReactorIgnition(clampedProgress, effectiveReduced)
        2 -> renderTitanGearUnlock(clampedProgress, effectiveReduced)
        3 -> renderFireBlast(clampedProgress, effectiveReduced)
        4 -> renderThunderStrike(clampedProgress, effectiveReduced)
        5 -> renderGlassShatter(clampedProgress, effectiveReduced)
        6 -> renderLaserCut(clampedProgress, effectiveReduced)
        7 -> renderVaultExplosion(clampedProgress, effectiveReduced)
        8 -> renderIceFreeze(clampedProgress, effectiveReduced)
        9 -> renderMagneticForce(clampedProgress, effectiveReduced)
        10 -> renderPlasmaCoreBurst(clampedProgress, effectiveReduced)
        11 -> renderQuantumSingularity(clampedProgress, effectiveReduced)
        12 -> renderNanoSwarm(clampedProgress, effectiveReduced)
        13 -> renderSubZeroCryo(clampedProgress, effectiveReduced)
        14 -> renderDarkMatter(clampedProgress, effectiveReduced)
        15 -> renderCyberneticIris(clampedProgress, effectiveReduced)
        16 -> renderMoltenMetal(clampedProgress, effectiveReduced)
        17 -> renderParticleAccelerator(clampedProgress, effectiveReduced)
        18 -> renderEmpShockwave(clampedProgress, effectiveReduced)
        19 -> renderHyperDrive(clampedProgress, effectiveReduced)
        20 -> renderHydraulicVault(clampedProgress, effectiveReduced)
        21 -> renderPhotonicPrism(clampedProgress, effectiveReduced)
        22 -> renderSeismicFracture(clampedProgress, effectiveReduced)
        23 -> renderNeuralSynapse(clampedProgress, effectiveReduced)
        24 -> renderIonThruster(clampedProgress, effectiveReduced)
        25 -> renderAegisBulwark(clampedProgress, effectiveReduced)
        26 -> renderTachyonBeam(clampedProgress, effectiveReduced)
        27 -> renderObsidianMonolith(clampedProgress, effectiveReduced)
        28 -> renderBioHelix(clampedProgress, effectiveReduced)
        29 -> renderSonicResonance(clampedProgress, effectiveReduced)
        30 -> renderSupernova(clampedProgress, effectiveReduced)
        else -> renderReactorIgnition(clampedProgress, effectiveReduced)
      }
    }
  }
}
