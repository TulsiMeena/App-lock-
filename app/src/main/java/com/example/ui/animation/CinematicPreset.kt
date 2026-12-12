package com.example.ui.animation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material.icons.filled.Deblur
import androidx.compose.material.icons.filled.DeviceHub
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Fireplace
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Looks
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stream
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.Calendar
import java.util.TimeZone

enum class AnimationCategory(val displayName: String) {
  ALL("All Presets"),
  INDUSTRIAL_SCI_FI("Industrial Sci-Fi"),
  ELEMENTAL_PHYSICS("Elemental Forces"),
  ELECTRO_MAGNETIC("Electro-Magnetic"),
  QUANTUM_COSMIC("Quantum & Cosmic")
}

/**
 * User-controlled Day/Night Ambience mode for the cinematic animation engine.
 * Operates strictly on animation lighting, background ambience, material highlights,
 * and color temperature without altering the global Android/app theme and without
 * requesting location permissions.
 */
enum class DayNightAmbienceMode(val displayName: String, val badgeLabel: String) {
  DAY("Day", "DAY 5800K"),
  NIGHT("Night", "NIGHT 4000K"),
  AUTO("Automatic", "AUTO SCHEDULE")
}

/**
 * Performance & visual quality tiers for the procedural animation engine.
 */
enum class AnimationQualityPreset(
  val displayName: String,
  val badgeLabel: String,
  val description: String,
  val volumetricLayers: Int,
  val particleScale: Float,
  val allowSecondaryEffects: Boolean
) {
  BATTERY_SAVER(
    displayName = "Battery Saver",
    badgeLabel = "ECO SAVER",
    description = "Minimal GPU passes, capped glow layers, and suppressed heavy particle trails.",
    volumetricLayers = 2,
    particleScale = 0.35f,
    allowSecondaryEffects = false
  ),
  BALANCED(
    displayName = "Balanced",
    badgeLabel = "BALANCED HD",
    description = "Smooth 60fps procedural rendering with balanced volumetric lighting and particles.",
    volumetricLayers = 3,
    particleScale = 0.70f,
    allowSecondaryEffects = true
  ),
  HIGH_QUALITY(
    displayName = "High Quality",
    badgeLabel = "ULTRA 2.5D",
    description = "Full multi-pass radial bevels, electric arcs, metallic sweeps, and volumetric bloom.",
    volumetricLayers = 5,
    particleScale = 1.0f,
    allowSecondaryEffects = true
  )
}

/**
 * Selective visual effect categories supported by the procedural animation engine.
 */
enum class VisualEffectType(val displayName: String) {
  GLOW_AND_BLOOM("Glow & Bloom"),
  ELECTRIC_SPARKS("Electric Sparks"),
  ENERGY_RINGS("Energy Rings"),
  PARTICLE_TRAILS("Particle Trails"),
  METALLIC_REFLECTIONS("Metallic Reflections"),
  SCANNING_BEAM("Scanning Beam"),
  HOLOGRAPHIC_SHIMMER("Holographic Shimmer"),
  MOTION_BLUR("Motion Blur"),
  SCREEN_SHAKE("Screen Shake"),
  RIPPLE_EFFECT("Ripple Effect"),
  LIGHT_SWEEP("Light Sweep"),
  AMBIENT_LIGHTING("Ambient Lighting")
}

/**
 * Computed lighting and color-temperature state for Day/Night animation rendering.
 * @param daylightFactor 0.0f = deep Night, 1.0f = bright Day, intermediate values = Dawn/Dusk transition.
 */
data class DayNightLightingProfile(
  val mode: DayNightAmbienceMode,
  val daylightFactor: Float,
  val isDaytime: Boolean,
  val colorTempKelvin: Int,
  val stageBackgroundTop: Color,
  val stageBackgroundBottom: Color,
  val ambientGlowColor: Color,
  val metallicSpecularColor: Color,
  val metallicMidColor: Color,
  val coreAccentColor: Color,
  val secondaryAccentColor: Color
)

object DayNightAmbienceResolver {
  private val NightBgTop = Color(0xFF07080C)
  private val NightBgBottom = Color(0xFF12131A)
  private val DayBgTop = Color(0xFF1C1914)
  private val DayBgBottom = Color(0xFF2B251B)

  private val NightAmbientGlow = Color(0xFF8AB4F8)
  private val DayAmbientGlow = Color(0xFFF6D88B)

  private val NightSpecular = Color(0xFFE8EAED)
  private val DaySpecular = Color(0xFFFFF8E7)

  private val NightMetallicMid = Color(0xFF24262E)
  private val DayMetallicMid = Color(0xFF3A3328)

  private val NightCoreAccent = Color(0xFFD4AF5A)
  private val DayCoreAccent = Color(0xFFF0C75E)

  private val NightSecondaryAccent = Color(0xFF60A5FA)
  private val DaySecondaryAccent = Color(0xFFF59E0B)

  /**
   * Computes a smooth [0f..1f] daylight factor from local clock time (hours 0..23, minutes 0..59).
   * - Dawn transition: 05:30 (330m) -> 07:00 (420m) ramps 0f..1f
   * - Full Day: 07:00 (420m) -> 17:30 (1050m) = 1f
   * - Dusk transition: 17:30 (1050m) -> 19:00 (1140m) ramps 1f..0f
   * - Full Night: 19:00 (1140m) -> 05:30 (330m) = 0f
   */
  fun computeAutoDaylightFactor(hourOfDay: Int, minuteOfHour: Int): Float {
    val safeHour = ((hourOfDay % 24) + 24) % 24
    val safeMinute = minuteOfHour.coerceIn(0, 59)
    val totalMinutes = safeHour * 60 + safeMinute

    return when {
      totalMinutes in 330..420 -> ((totalMinutes - 330).toFloat() / 90f).coerceIn(0f, 1f)
      totalMinutes in 421..1049 -> 1.0f
      totalMinutes in 1050..1140 -> (1.0f - (totalMinutes - 1050).toFloat() / 90f).coerceIn(0f, 1f)
      else -> 0.0f
    }
  }

  fun resolveProfile(
    mode: DayNightAmbienceMode,
    currentTimeMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
  ): DayNightLightingProfile {
    val factor = when (mode) {
      DayNightAmbienceMode.DAY -> 1.0f
      DayNightAmbienceMode.NIGHT -> 0.0f
      DayNightAmbienceMode.AUTO -> {
        val cal = Calendar.getInstance(timeZone).apply {
          timeInMillis = currentTimeMillis
        }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        computeAutoDaylightFactor(hour, minute)
      }
    }
    return buildProfileForFactor(mode, factor)
  }

  fun buildProfileForFactor(
    mode: DayNightAmbienceMode,
    rawFactor: Float
  ): DayNightLightingProfile {
    val t = rawFactor.coerceIn(0f, 1f)
    val kelvin = (4000 + (t * 1800f).toInt())
    return DayNightLightingProfile(
      mode = mode,
      daylightFactor = t,
      isDaytime = t >= 0.5f,
      colorTempKelvin = kelvin,
      stageBackgroundTop = lerp(NightBgTop, DayBgTop, t),
      stageBackgroundBottom = lerp(NightBgBottom, DayBgBottom, t),
      ambientGlowColor = lerp(NightAmbientGlow, DayAmbientGlow, t),
      metallicSpecularColor = lerp(NightSpecular, DaySpecular, t),
      metallicMidColor = lerp(NightMetallicMid, DayMetallicMid, t),
      coreAccentColor = lerp(NightCoreAccent, DayCoreAccent, t),
      secondaryAccentColor = lerp(NightSecondaryAccent, DaySecondaryAccent, t)
    )
  }
}

data class CinematicPreset(
  val id: Int,
  val name: String,
  val category: AnimationCategory,
  val description: String,
  val durationMs: Int,
  val technicalSpecs: String,
  val complexityLevel: String,
  val icon: ImageVector,
  val effects: List<VisualEffectType> = listOf(
    VisualEffectType.GLOW_AND_BLOOM,
    VisualEffectType.METALLIC_REFLECTIONS,
    VisualEffectType.AMBIENT_LIGHTING
  ),
  val isApprovedStyle: Boolean = false,
  val approvedOrder: Int = 0,
  val renderTypeLabel: String = "Procedural 2.5D Canvas"
)

val Catalog30Animations: List<CinematicPreset> = listOf(
  // 1-10: Primary Cinematic Benchmark Presets
  CinematicPreset(
    id = 1,
    name = "Reactor Ignition",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Industrial sci-fi fusion reactor activating with layered metallic stator rings, counter-rotating magnetic impellers, electric confinement arcs, and a stabilized locked core.",
    durationMs = 2400,
    technicalSpecs = "Multi-pass radial bevels, specular metallic gradients, progressive magnetic confinement arc pulses, and stabilized lock-core equilibrium.",
    complexityLevel = "Procedural 2.5D",
    icon = Icons.Default.AutoAwesome,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.AMBIENT_LIGHTING
    ),
    isApprovedStyle = true,
    approvedOrder = 1
  ),
  CinematicPreset(
    id = 2,
    name = "Titan Gear Unlock",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Precision-engineered triple-gear mechanical lock assembly with involute tooth meshing, escapement pawl release, brushed steel reflections, and dual deadbolt retraction.",
    durationMs = 2200,
    technicalSpecs = "Involute tooth kinematics, triple-gear counter-rotational meshing, directional steel specular lighting, and mechanical deadbolt release.",
    complexityLevel = "Mechanical 2.5D",
    icon = Icons.Default.PrecisionManufacturing,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.MOTION_BLUR,
      VisualEffectType.AMBIENT_LIGHTING
    ),
    isApprovedStyle = true,
    approvedOrder = 2
  ),
  CinematicPreset(
    id = 3,
    name = "Fire Blast",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Physically simulated combustion shock with turbulent flame plume, rising embers, and atmospheric smoke billow.",
    durationMs = 1800,
    technicalSpecs = "Color-temperature blackbody ramp (white core -> 2800K yellow -> orange -> crimson -> smoke), turbulent velocity noise.",
    complexityLevel = "Fluid Dynamics",
    icon = Icons.Default.LocalFireDepartment,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.SCREEN_SHAKE,
      VisualEffectType.AMBIENT_LIGHTING
    )
  ),
  CinematicPreset(
    id = 4,
    name = "Thunder Strike",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Fractal branching lightning bolt with stepped leaders, high-intensity ambient flash, and fading ionized air trail.",
    durationMs = 1500,
    technicalSpecs = "Recursive branching fractal generator, ambient environment flash illumination, multi-layer glow bloom.",
    complexityLevel = "High Voltage",
    icon = Icons.Default.ElectricBolt,
    effects = listOf(
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.SCREEN_SHAKE,
      VisualEffectType.AMBIENT_LIGHTING
    )
  ),
  CinematicPreset(
    id = 5,
    name = "Glass Shatter",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Reinforced tempered glass exploding into Voronoi-style shards with specular refraction edge reflections and 2.5D tumble.",
    durationMs = 1900,
    technicalSpecs = "Polygonal shard kinematics, depth perspective sorting, refractive specular edge highlights.",
    complexityLevel = "Rigid Fracture",
    icon = Icons.Default.Deblur,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.SCREEN_SHAKE
    )
  ),
  CinematicPreset(
    id = 6,
    name = "Laser Cut",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "High-energy industrial laser beam traversing armored steel, producing radiant incandescence pool and molten spark spray.",
    durationMs = 2100,
    technicalSpecs = "Gaussian core concentration, localized metal thermal pool, tangential incandescent spark velocity physics.",
    complexityLevel = "Thermal Beam",
    icon = Icons.Default.FlashOn,
    effects = listOf(
      VisualEffectType.SCANNING_BEAM,
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.PARTICLE_TRAILS
    )
  ),
  CinematicPreset(
    id = 7,
    name = "Vault Explosion",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Heavy octagonal armored blast door hydraulic pin release with sudden recoil, dense smoke ejection, and high-velocity metal sparks.",
    durationMs = 2500,
    technicalSpecs = "Octagonal blast slab geometry, radial locking bolts, multi-particle combustion puff, spark bounce damping.",
    complexityLevel = "Heavy Ordnance",
    icon = Icons.Default.Security,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.SCREEN_SHAKE,
      VisualEffectType.PARTICLE_TRAILS
    )
  ),
  CinematicPreset(
    id = 8,
    name = "Ice Freeze",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Dendritic crystalline frost needles spreading outward across optical glass, forming hexagonal prism clusters and cold refraction.",
    durationMs = 2300,
    technicalSpecs = "Dendritic crystallization simulation, refractive cyan-white specular frost feathers, peripheral frost vignette.",
    complexityLevel = "Cryo Crystal",
    icon = Icons.Default.AcUnit,
    effects = listOf(
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.AMBIENT_LIGHTING
    )
  ),
  CinematicPreset(
    id = 9,
    name = "Magnetic Force",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "Ferromagnetic filings and steel rods aligning dynamically along dipolar magnetic flux curves under intense magnetic tension.",
    durationMs = 2000,
    technicalSpecs = "Dipolar magnetic field vector math, magnetic flux field lines, electromagnetic tension vibration.",
    complexityLevel = "Vector Field",
    icon = Icons.Default.DeviceHub,
    effects = listOf(
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.PARTICLE_TRAILS
    )
  ),
  CinematicPreset(
    id = 10,
    name = "Plasma Core Burst",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Magnetic confinement sphere containing pulsating thermonuclear plasma with coronal loops and radiating shockwave wavefronts.",
    durationMs = 2200,
    technicalSpecs = "Multi-shell rotating plasma corona, twisting magnetic field rings, high-frequency energy shock wavefronts.",
    complexityLevel = "Cosmic Plasma",
    icon = Icons.Default.BubbleChart,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.RIPPLE_EFFECT,
      VisualEffectType.AMBIENT_LIGHTING
    )
  ),

  // 11-30: Advanced Cinematic Simulations + Remaining 10 Approved Styles
  CinematicPreset(
    id = 11,
    name = "Quantum Singularity",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Miniature black hole forming with relativistic accretion disk, gravitational lensing distortion ring, and axial gamma jet beams.",
    durationMs = 2600,
    technicalSpecs = "Schwarzschild radius boundary, Doppler-shifted accretion disk, relativistic polar jet emission.",
    complexityLevel = "Relativistic",
    icon = Icons.Default.DonutLarge,
    effects = listOf(
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.MOTION_BLUR
    )
  ),
  CinematicPreset(
    id = 12,
    name = "Nano-Swarm Convergence",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Microscopic metallic nanites coordinating in fluid flocks before assembling into a precision hexagonal security seal.",
    durationMs = 2000,
    technicalSpecs = "Boids flocking swarm mechanics, localized particle cohesion, dynamic surface lattice crystallization.",
    complexityLevel = "Micro-Robotic",
    icon = Icons.Default.Grain,
    effects = listOf(
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.HOLOGRAPHIC_SHIMMER
    )
  ),
  CinematicPreset(
    id = 13,
    name = "Sub-Zero Cryo Lock",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Pressurized liquid nitrogen jet creating an instantaneous ultra-dense cryo-shell with creeping frost tendrils and vapor vortex.",
    durationMs = 1900,
    technicalSpecs = "Cryogenic vapor expansion, rapid thermal contraction cracks, frosted sapphire specular sheen.",
    complexityLevel = "Thermal Shock",
    icon = Icons.Default.InvertColors,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.AMBIENT_LIGHTING,
      VisualEffectType.LIGHT_SWEEP
    )
  ),
  CinematicPreset(
    id = 14,
    name = "Dark Matter Horizon",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Gravitational void warping space-time coordinates with deep ultraviolet Hawking radiation and stellar light curvature.",
    durationMs = 2400,
    technicalSpecs = "Spatial distortion lensing field, negative-luminance absorption core, UV violet photon glow.",
    complexityLevel = "Astrophysics",
    icon = Icons.Default.ChangeCircle,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.AMBIENT_LIGHTING
    )
  ),
  CinematicPreset(
    id = 15,
    name = "Mechanical Iris",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Overlapping multi-segmented brushed titanium aperture blades rotating in precision unison with optical focus ring calibration.",
    durationMs = 1800,
    technicalSpecs = "12-blade logarithmic spiral iris diaphragm, dual-tone brushed alloy bevels, and precision aperture lock ring.",
    complexityLevel = "Precision Optic",
    icon = Icons.Default.Camera,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.AMBIENT_LIGHTING
    ),
    isApprovedStyle = true,
    approvedOrder = 8
  ),
  CinematicPreset(
    id = 16,
    name = "Liquid Metal",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Cohesive ferrofluid-like mercury-gold droplets coalescing under surface tension into a mirror-polished metallic security seal.",
    durationMs = 2200,
    technicalSpecs = "Metaball-inspired fluid coalescence, high-contrast chrome & gold specular reflections, ripple damping.",
    complexityLevel = "Metallurgical",
    icon = Icons.Default.Fireplace,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.RIPPLE_EFFECT,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.AMBIENT_LIGHTING
    ),
    isApprovedStyle = true,
    approvedOrder = 10
  ),
  CinematicPreset(
    id = 17,
    name = "Particle Burst",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "High-velocity radial emission of golden kinetic micro-particles with velocity drag trails, orbital shock rings, and ember decay.",
    durationMs = 2100,
    technicalSpecs = "Radial ballistic velocity vectors, exponential air-drag deceleration, multi-length luminous particle trails.",
    complexityLevel = "Kinetic Particle",
    icon = Icons.Default.Toll,
    effects = listOf(
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.MOTION_BLUR
    ),
    isApprovedStyle = true,
    approvedOrder = 11
  ),
  CinematicPreset(
    id = 18,
    name = "Electric Pulse",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "Concentric high-voltage electromagnetic shock rings discharging across a conductive security grid with arc nodes and ripple waves.",
    durationMs = 1700,
    technicalSpecs = "Toroidal pulse propagation, synchronized capacitor node arcs, harmonic ripple attenuation.",
    complexityLevel = "Pulse Matrix",
    icon = Icons.Default.CellTower,
    effects = listOf(
      VisualEffectType.ELECTRIC_SPARKS,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.RIPPLE_EFFECT,
      VisualEffectType.GLOW_AND_BLOOM
    ),
    isApprovedStyle = true,
    approvedOrder = 6
  ),
  CinematicPreset(
    id = 19,
    name = "Hyper-Drive Spacetime Fold",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Relativistic spacetime compression tunnel stretching distant stellar points into streaks with chromatic aberration shift.",
    durationMs = 2000,
    technicalSpecs = "Hyperbolic star-streak projection, Doppler blue-shift central convergence, focal light tunneling.",
    complexityLevel = "Superluminal",
    icon = Icons.Default.RocketLaunch,
    effects = listOf(
      VisualEffectType.MOTION_BLUR,
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.GLOW_AND_BLOOM
    )
  ),
  CinematicPreset(
    id = 20,
    name = "Vault Door",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Bank-grade circular fortress vault door with rotating 8-spoke wheel, retracting chrome perimeter bolts, and hydraulic seal release.",
    durationMs = 2300,
    technicalSpecs = "Heavy inertia wheel rotation, 8 synchronized radial locking pistons, brushed steel bevels, and breach light sweep.",
    complexityLevel = "Fortress Grade",
    icon = Icons.Default.Hardware,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.SCREEN_SHAKE,
      VisualEffectType.AMBIENT_LIGHTING
    ),
    isApprovedStyle = true,
    approvedOrder = 5
  ),
  CinematicPreset(
    id = 21,
    name = "Cyber Scanner",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "Precision biometric-style laser reticle sweeping across a geometric security mesh with target acquisition brackets and telemetry locks.",
    durationMs = 2000,
    technicalSpecs = "Dual-axis coherent laser scan beam, radar sweep sector, dynamic corner lock reticles, and node verification.",
    complexityLevel = "Optical Telemetry",
    icon = Icons.Default.Looks,
    effects = listOf(
      VisualEffectType.SCANNING_BEAM,
      VisualEffectType.HOLOGRAPHIC_SHIMMER,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.LIGHT_SWEEP
    ),
    isApprovedStyle = true,
    approvedOrder = 3
  ),
  CinematicPreset(
    id = 22,
    name = "Seismic Fracture Barrier",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "Tectonic kinetic shock splitting the bedrock with glowing subterranean magma fissures and rising pulverized dust clouds.",
    durationMs = 2200,
    technicalSpecs = "Fractal geological fault fissures, radiant subsurface thermal glow, rising pulverized dust particulate.",
    complexityLevel = "Geophysical",
    icon = Icons.Default.Warning,
    effects = listOf(
      VisualEffectType.SCREEN_SHAKE,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.PARTICLE_TRAILS
    )
  ),
  CinematicPreset(
    id = 23,
    name = "Holographic HUD",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Layered orbital telemetry rings, azimuth degree ticks, pitch ladders, and shimmering holographic security data arcs.",
    durationMs = 2200,
    technicalSpecs = "Multi-plane counter-rotating HUD reticles, segmented azimuth telemetry arcs, and holographic scanline shimmer.",
    complexityLevel = "Tactical HUD",
    icon = Icons.Default.Memory,
    effects = listOf(
      VisualEffectType.HOLOGRAPHIC_SHIMMER,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.SCANNING_BEAM,
      VisualEffectType.GLOW_AND_BLOOM
    ),
    isApprovedStyle = true,
    approvedOrder = 7
  ),
  CinematicPreset(
    id = 24,
    name = "Ion Thruster Burn",
    category = AnimationCategory.INDUSTRIAL_SCI_FI,
    description = "Deep-space electrostatic xenon ion engine firing a collimated hyper-velocity exhaust plume with molybdenum grid glow.",
    durationMs = 1900,
    technicalSpecs = "Electrostatic ion acceleration gradient, molybdenum grid thermionic luminescence, collimated plasma exhaust cone.",
    complexityLevel = "Aerospace Drive",
    icon = Icons.Default.Speed,
    effects = listOf(
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.MOTION_BLUR
    )
  ),
  CinematicPreset(
    id = 25,
    name = "Energy Shield",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "Interlocking hexagonal force-field dome projecting kinetic deflection ripples, perimeter barrier arcs, and golden core harmonics.",
    durationMs = 1900,
    technicalSpecs = "Tessellated hexagonal dome lattice, impact wave ripple diffusion, and harmonic shield perimeter rings.",
    complexityLevel = "Force Barrier",
    icon = Icons.Default.Shield,
    effects = listOf(
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.RIPPLE_EFFECT,
      VisualEffectType.HOLOGRAPHIC_SHIMMER,
      VisualEffectType.GLOW_AND_BLOOM
    ),
    isApprovedStyle = true,
    approvedOrder = 4
  ),
  CinematicPreset(
    id = 26,
    name = "Digital Scan",
    category = AnimationCategory.ELECTRO_MAGNETIC,
    description = "High-speed cryptographic matrix verification wave decoding binary security blocks with a coherent horizontal light sweep.",
    durationMs = 2000,
    technicalSpecs = "Structured cryptographic grid cells, progressive wave-front verification, and specular scanline sweep.",
    complexityLevel = "Cryptographic",
    icon = Icons.Default.Stream,
    effects = listOf(
      VisualEffectType.SCANNING_BEAM,
      VisualEffectType.HOLOGRAPHIC_SHIMMER,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.GLOW_AND_BLOOM
    ),
    isApprovedStyle = true,
    approvedOrder = 9
  ),
  CinematicPreset(
    id = 27,
    name = "Obsidian Monolith Alignment",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Ultra-polished obsidian security pillars with champagne-gold conductive glyph conduits sliding into geometric lock alignment.",
    durationMs = 2500,
    technicalSpecs = "Mirror-specular obsidian surface reflections, gold conductive glyph illumination, harmonic resonance vibration.",
    complexityLevel = "Monolith Tech",
    icon = Icons.Default.Science,
    effects = listOf(
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.GLOW_AND_BLOOM
    )
  ),
  CinematicPreset(
    id = 28,
    name = "Bio-Molecular Helix Gate",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Synthetic nanotech double-helix rotating with molecular bond luminescence and quantum state verification gates.",
    durationMs = 2200,
    technicalSpecs = "Projected helical sine geometry, base-pair emitter beacons, rotational perspective depth scaling.",
    complexityLevel = "Bio-Synthetic",
    icon = Icons.Default.AllInclusive,
    effects = listOf(
      VisualEffectType.PARTICLE_TRAILS,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.HOLOGRAPHIC_SHIMMER
    )
  ),
  CinematicPreset(
    id = 29,
    name = "Sonic Resonance Rupture",
    category = AnimationCategory.ELEMENTAL_PHYSICS,
    description = "High-frequency acoustic transducer generating standing-wave interference rings and harmonic pressure ripples.",
    durationMs = 1700,
    technicalSpecs = "Acoustic standing-wave nodes, concentric refraction wave fronts, harmonic ripple damping.",
    complexityLevel = "Acoustic Wave",
    icon = Icons.Default.Waves,
    effects = listOf(
      VisualEffectType.RIPPLE_EFFECT,
      VisualEffectType.ENERGY_RINGS,
      VisualEffectType.GLOW_AND_BLOOM
    )
  ),
  CinematicPreset(
    id = 30,
    name = "Day/Night Transition",
    category = AnimationCategory.QUANTUM_COSMIC,
    description = "Celestial security dial transitioning smoothly between warm 5800K solar daylight and 4000K obsidian nocturnal ambience with horizon reflections.",
    durationMs = 2600,
    technicalSpecs = "Continuous color-temperature sky & horizon shader, solar/lunar orbital arc, specular metallic rim shift, and atmospheric starlight.",
    complexityLevel = "Celestial Cycle",
    icon = Icons.Default.BrightnessHigh,
    effects = listOf(
      VisualEffectType.AMBIENT_LIGHTING,
      VisualEffectType.LIGHT_SWEEP,
      VisualEffectType.GLOW_AND_BLOOM,
      VisualEffectType.METALLIC_REFLECTIONS,
      VisualEffectType.PARTICLE_TRAILS
    ),
    isApprovedStyle = true,
    approvedOrder = 12
  )
)

/**
 * The 12 approved core animation styles ordered 1..12 as specified in Final Prompt 2/5.
 */
val Approved12AnimationStyles: List<CinematicPreset> =
  Catalog30Animations.filter { it.isApprovedStyle }.sortedBy { it.approvedOrder }
