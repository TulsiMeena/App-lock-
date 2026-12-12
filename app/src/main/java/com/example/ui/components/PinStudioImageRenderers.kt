package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Returns the full-card / full-screen backdrop brush matching each of the 10 styles
 * shown in the user's "10 PIN Lock Styles" reference image.
 * All 10 styles use the approved dark navy, cyan, electric blue, violet, and pink Glassmorphism identity.
 */
fun getPinStudioSurfaceBrush(style: Pin3DStyle): Brush {
  return when (style) {
    // 1. Glass Neon Style
    Pin3DStyle.NEON_GLASS_3D -> Brush.verticalGradient(
      listOf(Color(0xFF061030), Color(0xFF03071A), Color(0xFF09133A))
    )
    // 2. Modern Square Style
    Pin3DStyle.TITANIUM_METALLIC_3D -> Brush.verticalGradient(
      listOf(Color(0xFF071338), Color(0xFF04091E), Color(0xFF0A1642))
    )
    // 3. Premium Circle Style
    Pin3DStyle.LIQUID_GLASS_3D -> Brush.verticalGradient(
      listOf(Color(0xFF080E2C), Color(0xFF040718), Color(0xFF120C34))
    )
    // 4. Metallic Style
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> Brush.linearGradient(
      colors = listOf(
        Color(0xFF0B1328),
        Color(0xFF060A16),
        Color(0xFF121B32),
        Color(0xFF080D1E)
      ),
      start = Offset(0f, 0f),
      end = Offset(900f, 1400f)
    )
    // 5. Holographic Style
    Pin3DStyle.OBSIDIAN_LUXURY -> Brush.linearGradient(
      colors = listOf(
        Color(0xFF09183E),
        Color(0xFF070C24),
        Color(0xFF1D1042),
        Color(0xFF081432)
      ),
      start = Offset(0f, 0f),
      end = Offset(850f, 1350f)
    )
    // 6. Floating Style
    Pin3DStyle.CRYSTAL_DIAMOND_3D -> Brush.verticalGradient(
      listOf(Color(0xFF050F2E), Color(0xFF03081C), Color(0xFF08153C))
    )
    // 7. Gradient Style
    Pin3DStyle.CYBER_CORE_3D -> Brush.linearGradient(
      colors = listOf(
        Color(0xFF061A40),
        Color(0xFF050B24),
        Color(0xFF1F0E46),
        Color(0xFF060C28)
      ),
      start = Offset(0f, 0f),
      end = Offset(800f, 1300f)
    )
    // 8. Minimal Style
    Pin3DStyle.FLOATING_ORB_3D -> Brush.verticalGradient(
      listOf(Color(0xFF030614), Color(0xFF02040E), Color(0xFF05091E))
    )
    // 9. 3D Button Style
    Pin3DStyle.AURORA_GRADIENT_3D -> Brush.verticalGradient(
      listOf(Color(0xFF060E2A), Color(0xFF030718), Color(0xFF0B1234))
    )
    // 10. Neon Border Style
    Pin3DStyle.SPATIAL_DEPTH_3D -> Brush.verticalGradient(
      listOf(Color(0xFF050C26), Color(0xFF020514), Color(0xFF0A0E2E))
    )
    // 11. Cyber Matrix HUD
    Pin3DStyle.CYBER_MATRIX_HUD -> Brush.verticalGradient(
      listOf(Color(0xFF041812), Color(0xFF020D0A), Color(0xFF06221A))
    )
    // 12. Quantum Hexagon
    Pin3DStyle.QUANTUM_HEXAGON -> Brush.linearGradient(
      listOf(Color(0xFF080C2C), Color(0xFF040618), Color(0xFF0E123C))
    )
    // 13. Biometric Vault Dial
    Pin3DStyle.BIOMETRIC_VAULT_DIAL -> Brush.verticalGradient(
      listOf(Color(0xFF0C1220), Color(0xFF060912), Color(0xFF141A28))
    )
    // 14. Holo-Wireframe Prism
    Pin3DStyle.HOLO_WIREFRAME_PRISM -> Brush.linearGradient(
      listOf(Color(0xFF100A2C), Color(0xFF070416), Color(0xFF180E3C))
    )
    // 15. Stealth Military Matte
    Pin3DStyle.STEALTH_MILITARY_MATTE -> Brush.verticalGradient(
      listOf(Color(0xFF121417), Color(0xFF0A0C0E), Color(0xFF181B20))
    )
    // 16. Obsidian Luxury Glass
    Pin3DStyle.OBSIDIAN_LUXURY_GLASS -> Brush.verticalGradient(
      listOf(Color(0xFF05070B), Color(0xFF020306), Color(0xFF080A10))
    )
    // 17. Frosted Aurora Glass
    Pin3DStyle.FROSTED_AURORA_GLASS -> Brush.linearGradient(
      listOf(Color(0xFF061524), Color(0xFF040B14), Color(0xFF160A28))
    )
    // 18. Brushed Damascus Steel
    Pin3DStyle.BRUSHED_DAMASCUS_STEEL -> Brush.verticalGradient(
      listOf(Color(0xFF0E141D), Color(0xFF080C12), Color(0xFF141C28))
    )
    // 19. Rose Gold & Carbon
    Pin3DStyle.ROSE_GOLD_CARBON -> Brush.linearGradient(
      listOf(Color(0xFF140A10), Color(0xFF0B0509), Color(0xFF1E0E18))
    )
    // 20. Liquid Chrome Droplet
    Pin3DStyle.LIQUID_CHROME_DROPLET -> Brush.radialGradient(
      listOf(Color(0xFF0B1422), Color(0xFF060C16), Color(0xFF101C2E))
    )
    // 21. Nebula Deep Space
    Pin3DStyle.NEBULA_DEEP_SPACE -> Brush.radialGradient(
      listOf(Color(0xFF140828), Color(0xFF090314), Color(0xFF1D0C38))
    )
    // 22. Supernova Solar Flare
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE -> Brush.radialGradient(
      listOf(Color(0xFF1A0E06), Color(0xFF0D0602), Color(0xFF241408))
    )
    // 23. Eclipse Dark Ring
    Pin3DStyle.ECLIPSE_DARK_RING -> Brush.radialGradient(
      listOf(Color(0xFF040408), Color(0xFF020204), Color(0xFF06060C))
    )
    // 24. Crystal Quartz Prism
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM -> Brush.linearGradient(
      listOf(Color(0xFF061426), Color(0xFF030A14), Color(0xFF180A20))
    )
    // 25. Plasma Core Reactor
    Pin3DStyle.PLASMA_CORE_REACTOR -> Brush.radialGradient(
      listOf(Color(0xFF04122C), Color(0xFF020818), Color(0xFF08183C))
    )
    // 26. Ghost Minimal Line
    Pin3DStyle.GHOST_MINIMAL_LINE -> Brush.verticalGradient(
      listOf(Color(0xFF050812), Color(0xFF02040A), Color(0xFF070B18))
    )
    // 27. Neomorphic Soft 3D
    Pin3DStyle.NEOMORPHIC_SOFT_3D -> Brush.verticalGradient(
      listOf(Color(0xFF0D1222), Color(0xFF070A14), Color(0xFF12182C))
    )
    // 28. Pill Capsule Floating
    Pin3DStyle.PILL_CAPSULE_FLOATING -> Brush.horizontalGradient(
      listOf(Color(0xFF120C2E), Color(0xFF080618), Color(0xFF1B0E3E))
    )
    // 29. Segmented Digital LED
    Pin3DStyle.SEGMENTED_DIGITAL_LED -> Brush.verticalGradient(
      listOf(Color(0xFF021614), Color(0xFF010C0B), Color(0xFF04201D))
    )
    // 30. Titanium Arcade Pad
    Pin3DStyle.TITANIUM_ARCADE_PAD -> Brush.verticalGradient(
      listOf(Color(0xFF0C1628), Color(0xFF060B16), Color(0xFF121E36))
    )
    // Category 1: Geometry & Layouts
    Pin3DStyle.HONEYCOMB_ARMOR -> Brush.verticalGradient(
      listOf(Color(0xFF1B1406), Color(0xFF0D0902), Color(0xFF241B08))
    )
    Pin3DStyle.ROTARY_VAULT_ORBITAL -> Brush.radialGradient(
      listOf(Color(0xFF081B2C), Color(0xFF040D16), Color(0xFF0D243A))
    )
    Pin3DStyle.OCTAGON_PRISM_BEVEL -> Brush.linearGradient(
      listOf(Color(0xFF160B2E), Color(0xFF090416), Color(0xFF221042))
    )
    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX -> Brush.linearGradient(
      listOf(Color(0xFF061E26), Color(0xFF030F14), Color(0xFF1E0A24))
    )
    Pin3DStyle.CURVED_ARC_HORIZON -> Brush.verticalGradient(
      listOf(Color(0xFF071834), Color(0xFF030B1A), Color(0xFF0C2248))
    )
    Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK -> Brush.linearGradient(
      listOf(Color(0xFF1C1606), Color(0xFF0E0B03), Color(0xFF081A24))
    )
    Pin3DStyle.SEGMENTED_CROSS_ARCADE -> Brush.verticalGradient(
      listOf(Color(0xFF0A142D), Color(0xFF050A18), Color(0xFF111E42))
    )
    Pin3DStyle.CONCENTRIC_RING_NESTED -> Brush.radialGradient(
      listOf(Color(0xFF06201C), Color(0xFF03100E), Color(0xFF0A2C26))
    )
    // Category 2: Luxury Materials
    Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR -> Brush.verticalGradient(
      listOf(Color(0xFF101520), Color(0xFF070A10), Color(0xFF171E2C))
    )
    Pin3DStyle.BRUSHED_TITANIUM_ALLOY -> Brush.linearGradient(
      listOf(Color(0xFF121824), Color(0xFF090C12), Color(0xFF1B2436))
    )
    Pin3DStyle.ROYAL_MARBLE_GOLD -> Brush.linearGradient(
      listOf(Color(0xFF0D0B14), Color(0xFF06050A), Color(0xFF181322))
    )
    Pin3DStyle.CAST_IRON_INDUSTRIAL -> Brush.verticalGradient(
      listOf(Color(0xFF16100C), Color(0xFF0B0806), Color(0xFF211711))
    )
    // Category 3: Cyber & Sci-Fi Reactors
    Pin3DStyle.CYBER_HUD_COCKPIT -> Brush.verticalGradient(
      listOf(Color(0xFF041C14), Color(0xFF020E0A), Color(0xFF07281D))
    )
    Pin3DStyle.ARC_REACTOR_CORE -> Brush.radialGradient(
      listOf(Color(0xFF062238), Color(0xFF03101C), Color(0xFF0A2E4A))
    )
    Pin3DStyle.SCRAMBLED_3D_MATRIX -> Brush.verticalGradient(
      listOf(Color(0xFF18082A), Color(0xFF0B0314), Color(0xFF220C3B))
    )
    Pin3DStyle.SUB_ZERO_CRYO_CHAMBER -> Brush.radialGradient(
      listOf(Color(0xFF072034), Color(0xFF03101B), Color(0xFF0C2C46))
    )
    Pin3DStyle.EMP_LIGHTNING_ARC -> Brush.linearGradient(
      listOf(Color(0xFF110A2E), Color(0xFF070418), Color(0xFF1B1044))
    )
    Pin3DStyle.CYBER_DECK_GLITCH -> Brush.linearGradient(
      listOf(Color(0xFF1F0618), Color(0xFF0A0416), Color(0xFF061E24))
    )
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE -> Brush.radialGradient(
      listOf(Color(0xFF051F1A), Color(0xFF020F0D), Color(0xFF092C25))
    )
    // Category 4: Neon, Laser & Holographic
    Pin3DStyle.FLOATING_GLASS_CUBES -> Brush.linearGradient(
      listOf(Color(0xFF081A36), Color(0xFF040D1C), Color(0xFF12103A))
    )
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> Brush.verticalGradient(
      listOf(Color(0xFF05182C), Color(0xFF020B16), Color(0xFF1A0826))
    )
    Pin3DStyle.SYNTHWAVE_RETRO_SUNSET -> Brush.verticalGradient(
      listOf(Color(0xFF1C0826), Color(0xFF0E0414), Color(0xFF2A0C1E))
    )
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE -> Brush.verticalGradient(
      listOf(Color(0xFF220610), Color(0xFF100207), Color(0xFF2E0916))
    )
    Pin3DStyle.BIOLUMINESCENT_ABYSS -> Brush.radialGradient(
      listOf(Color(0xFF031E22), Color(0xFF010E11), Color(0xFF062A30))
    )
    Pin3DStyle.VAPORWAVE_NEON_PASTEL -> Brush.linearGradient(
      listOf(Color(0xFF1B0E2E), Color(0xFF0C0618), Color(0xFF0E1D34))
    )
    // Category 5: Cosmic, Space & Celestial
    Pin3DStyle.BLACK_HOLE_HORIZON -> Brush.radialGradient(
      listOf(Color(0xFF020205), Color(0xFF090514), Color(0xFF1A0D06))
    )
    Pin3DStyle.STAR_CONSTELLATION_ZODIAC -> Brush.verticalGradient(
      listOf(Color(0xFF070E28), Color(0xFF030714), Color(0xFF0D173A))
    )
    Pin3DStyle.METEORITE_CHONDRITE_STONE -> Brush.verticalGradient(
      listOf(Color(0xFF14110E), Color(0xFF0A0807), Color(0xFF1E1915))
    )
    Pin3DStyle.LUNAR_APOLLO_DARK -> Brush.verticalGradient(
      listOf(Color(0xFF0F131A), Color(0xFF07090D), Color(0xFF171D28))
    )
    Pin3DStyle.PULSAR_NEUTRON_BEACON -> Brush.radialGradient(
      listOf(Color(0xFF061E2C), Color(0xFF030E16), Color(0xFF140C32))
    )
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON -> Brush.linearGradient(
      listOf(Color(0xFF04221C), Color(0xFF030D18), Color(0xFF140A2C))
    )
    Pin3DStyle.SATURN_ICE_RINGS -> Brush.linearGradient(
      listOf(Color(0xFF16120B), Color(0xFF0A0906), Color(0xFF0B1624))
    )
    Pin3DStyle.COSMIC_STARGATE_PORTAL -> Brush.radialGradient(
      listOf(Color(0xFF061A34), Color(0xFF030C1A), Color(0xFF120C38))
    )
    // Category 6: Mechanical & Heavy Vaults
    Pin3DStyle.BANK_VAULT_DIAL -> Brush.verticalGradient(
      listOf(Color(0xFF081426), Color(0xFF040A14), Color(0xFF0E1E36))
    )
    Pin3DStyle.TITAN_GEAR_KEYPAD -> Brush.verticalGradient(
      listOf(Color(0xFF1A1208), Color(0xFF0D0904), Color(0xFF24190B))
    )
    Pin3DStyle.CRYPTEX_CYLINDER -> Brush.verticalGradient(
      listOf(Color(0xFF1E1508), Color(0xFF0F0A04), Color(0xFF2A1E0B))
    )
    Pin3DStyle.ROTARY_SAFE_LOCK -> Brush.radialGradient(
      listOf(Color(0xFF140C28), Color(0xFF090514), Color(0xFF1E1238))
    )
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH -> Brush.radialGradient(
      listOf(Color(0xFF061A28), Color(0xFF030D14), Color(0xFF0A2436))
    )
    Pin3DStyle.BRASS_TUMBLER_SAFE -> Brush.verticalGradient(
      listOf(Color(0xFF1C1407), Color(0xFF0E0A03), Color(0xFF281D0A))
    )
    Pin3DStyle.HYDRAULIC_PISTON_GATE -> Brush.verticalGradient(
      listOf(Color(0xFF181108), Color(0xFF0C0804), Color(0xFF22180B))
    )
    // Category 7: 3D Models, Multi-Layout UI & Custom Architectures (71..80)
    Pin3DStyle.ORBITAL_WHEEL_360 -> Brush.radialGradient(
      listOf(Color(0xFF062038), Color(0xFF030D1C), Color(0xFF0A1832))
    )
    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD -> Brush.verticalGradient(
      listOf(Color(0xFF0B1917), Color(0xFF050D0C), Color(0xFF102420))
    )
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS -> Brush.linearGradient(
      listOf(Color(0xFF081834), Color(0xFF040B1A), Color(0xFF200A1E))
    )
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER -> Brush.verticalGradient(
      listOf(Color(0xFF1D1508), Color(0xFF0E0A04), Color(0xFF121C2D))
    )
    Pin3DStyle.HALF_MOON_CRESCENT_ARC -> Brush.radialGradient(
      listOf(Color(0xFF1A0D36), Color(0xFF090418), Color(0xFF071B30))
    )
    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT -> Brush.linearGradient(
      listOf(Color(0xFF052024), Color(0xFF030F14), Color(0xFF160C32))
    )
    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> Brush.radialGradient(
      listOf(Color(0xFF042214), Color(0xFF021009), Color(0xFF061B26))
    )
    Pin3DStyle.PYRAMID_APEX_DELTA -> Brush.verticalGradient(
      listOf(Color(0xFF1E1406), Color(0xFF0D0903), Color(0xFF071A2C))
    )
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> Brush.verticalGradient(
      listOf(Color(0xFF051832), Color(0xFF030B1A), Color(0xFF1D092C))
    )
    Pin3DStyle.QUANTUM_SPHERE_GYRO -> Brush.radialGradient(
      listOf(Color(0xFF180B34), Color(0xFF080416), Color(0xFF061E32))
    )
    // Category 8: 3D Hardware Consoles, Nixie Tubes & Mecha Decks (81..90)
    Pin3DStyle.NIXIE_VACUUM_TUBE_CONSOLE -> Brush.verticalGradient(
      listOf(Color(0xFF211205), Color(0xFF0E0803), Color(0xFF091826))
    )
    Pin3DStyle.CYBER_SAMURAI_KATANA_FORGE -> Brush.linearGradient(
      listOf(Color(0xFF240714), Color(0xFF0D040A), Color(0xFF071A28))
    )
    Pin3DStyle.CHRONO_TOURBILLON_WATCH -> Brush.radialGradient(
      listOf(Color(0xFF1D1608), Color(0xFF0A0D18), Color(0xFF121C30))
    )
    Pin3DStyle.SOUNDWAVE_EQUALIZER_DECK -> Brush.verticalGradient(
      listOf(Color(0xFF052022), Color(0xFF040B1A), Color(0xFF220824))
    )
    Pin3DStyle.TESLA_PLASMA_COIL_TOWER -> Brush.radialGradient(
      listOf(Color(0xFF1B0A38), Color(0xFF090418), Color(0xFF051C2E))
    )
    Pin3DStyle.DNA_CRYO_HELIX_CHAMBER -> Brush.linearGradient(
      listOf(Color(0xFF04221C), Color(0xFF030E18), Color(0xFF200924))
    )
    Pin3DStyle.STEAMPUNK_PRESSURE_BOILER -> Brush.verticalGradient(
      listOf(Color(0xFF201407), Color(0xFF100A04), Color(0xFF081C1B))
    )
    Pin3DStyle.ARCADE_MECHA_DPAD_DECK -> Brush.linearGradient(
      listOf(Color(0xFF081B36), Color(0xFF040B18), Color(0xFF24091B))
    )
    Pin3DStyle.CRYSTAL_THRONE_OBELISK -> Brush.radialGradient(
      listOf(Color(0xFF071E34), Color(0xFF050A1C), Color(0xFF1A0B32))
    )
    Pin3DStyle.MAINFRAME_SERVER_BLADE -> Brush.verticalGradient(
      listOf(Color(0xFF041D16), Color(0xFF020D0B), Color(0xFF07182E))
    )
    // Category 9: Hyper-Realistic 3D Reactors, Turbines & Omega Vaults (91..100)
    Pin3DStyle.DRAGON_CORE_DRAKE_SHIELD -> Brush.radialGradient(
      listOf(Color(0xFF260810), Color(0xFF0D0409), Color(0xFF061B28))
    )
    Pin3DStyle.ORBITAL_SATELLITE_ARRAY -> Brush.verticalGradient(
      listOf(Color(0xFF061830), Color(0xFF030B18), Color(0xFF1C1507))
    )
    Pin3DStyle.HYDRAULIC_CLAW_VAULT -> Brush.linearGradient(
      listOf(Color(0xFF1E1506), Color(0xFF0C0A06), Color(0xFF081928))
    )
    Pin3DStyle.PRISM_KALEIDOSCOPE_DOME -> Brush.radialGradient(
      listOf(Color(0xFF220926), Color(0xFF090518), Color(0xFF061E2C))
    )
    Pin3DStyle.SUBWOOFER_BASS_TURBINE -> Brush.radialGradient(
      listOf(Color(0xFF061E34), Color(0xFF040918), Color(0xFF180A30))
    )
    Pin3DStyle.CYBER_LOCOMOTIVE_TURBINE -> Brush.verticalGradient(
      listOf(Color(0xFF071B34), Color(0xFF040C18), Color(0xFF221106))
    )
    Pin3DStyle.RUNIC_CELESTIAL_ASTROLABE -> Brush.radialGradient(
      listOf(Color(0xFF1F1807), Color(0xFF0B0904), Color(0xFF071B2C))
    )
    Pin3DStyle.LASER_CNC_OPTICAL_HEAD -> Brush.linearGradient(
      listOf(Color(0xFF052014), Color(0xFF030E0A), Color(0xFF220814))
    )
    Pin3DStyle.NEURAL_BRAIN_CORE_3D -> Brush.radialGradient(
      listOf(Color(0xFF052220), Color(0xFF030E14), Color(0xFF160B30))
    )
    Pin3DStyle.OMEGA_CENTURION_100 -> Brush.radialGradient(
      listOf(Color(0xFF241B06), Color(0xFF090D24), Color(0xFF061E34))
    )
    // Category 10: Realistic 3D Safe Dials, 3-Ring Combos & Mechanical Locks (101..110)
    Pin3DStyle.BRUSHED_STEEL_3RING_SAFE -> Brush.verticalGradient(
      listOf(Color(0xFF2A2D32), Color(0xFF15171A), Color(0xFF23262B), Color(0xFF121417))
    )
    Pin3DStyle.GOLD_BULLION_3RING_VAULT -> Brush.verticalGradient(
      listOf(Color(0xFF282010), Color(0xFF141008), Color(0xFF221B0D))
    )
    Pin3DStyle.CYBER_NEON_3RING_DIAL -> Brush.radialGradient(
      listOf(Color(0xFF142234), Color(0xFF0A101A), Color(0xFF1F122B))
    )
    Pin3DStyle.BRIEFCASE_BARREL_TUMBLER -> Brush.verticalGradient(
      listOf(Color(0xFF22262C), Color(0xFF111317), Color(0xFF1B1F24))
    )
    Pin3DStyle.ROTARY_FINGER_DIAL_SAFE -> Brush.radialGradient(
      listOf(Color(0xFF1E2631), Color(0xFF0F1319), Color(0xFF181E27))
    )
    Pin3DStyle.SIMPLEX_PUSH_BUTTON_LOCK -> Brush.verticalGradient(
      listOf(Color(0xFF25231F), Color(0xFF12110F), Color(0xFF1E1C18))
    )
    Pin3DStyle.SWISS_BANK_SPOKE_HELM -> Brush.radialGradient(
      listOf(Color(0xFF122620), Color(0xFF0A1411), Color(0xFF182228))
    )
    Pin3DStyle.EMERALD_RADIUM_NIGHT_SAFE -> Brush.verticalGradient(
      listOf(Color(0xFF122117), Color(0xFF09110C), Color(0xFF15261B))
    )
    Pin3DStyle.CARBON_FIBER_SUPERCAR_DIAL -> Brush.linearGradient(
      listOf(Color(0xFF241214), Color(0xFF110B0C), Color(0xFF1E1814))
    )
    Pin3DStyle.TITANIUM_CRYPTEX_BARREL_PRO -> Brush.verticalGradient(
      listOf(Color(0xFF182230), Color(0xFF0C1118), Color(0xFF1E182C))
    )
    // Category 11: Holographic Spatial, Tarot, Piano & Cockpit UI (111..120)
    Pin3DStyle.LEVITATING_TAROT_DECK_3D -> Brush.verticalGradient(
      listOf(Color(0xFF1C1036), Color(0xFF0B0719), Color(0xFF28163E))
    )
    Pin3DStyle.LIQUID_MERCURY_MORPH_3D -> Brush.radialGradient(
      listOf(Color(0xFF1A2936), Color(0xFF0B1117), Color(0xFF1F242D))
    )
    Pin3DStyle.HOLO_DNA_HELIX_LADDER -> Brush.verticalGradient(
      listOf(Color(0xFF092428), Color(0xFF050F14), Color(0xFF240D2A))
    )
    Pin3DStyle.VISION_SPATIAL_GLASS_OS -> Brush.linearGradient(
      listOf(Color(0xFF18263C), Color(0xFF0A111D), Color(0xFF1E1A3A))
    )
    Pin3DStyle.CRYSTAL_PRISM_PIANO_KEYS -> Brush.verticalGradient(
      listOf(Color(0xFF141834), Color(0xFF080A17), Color(0xFF271232))
    )
    Pin3DStyle.SUPERCAR_V12_STEERING_WHEEL -> Brush.radialGradient(
      listOf(Color(0xFF2A0F14), Color(0xFF0E090B), Color(0xFF21170E))
    )
    Pin3DStyle.F35_FIGHTER_HELMET_VISOR -> Brush.verticalGradient(
      listOf(Color(0xFF0A2416), Color(0xFF05110B), Color(0xFF0B1E28))
    )
    Pin3DStyle.HYPERDRIVE_THROTTLE_QUADRANT -> Brush.verticalGradient(
      listOf(Color(0xFF26170A), Color(0xFF0E0B09), Color(0xFF0B1F2E))
    )
    Pin3DStyle.DJ_TURNTABLE_MPC_STUDIO -> Brush.radialGradient(
      listOf(Color(0xFF290D24), Color(0xFF0E0814), Color(0xFF0A222E))
    )
    Pin3DStyle.SUBSTATION_BREAKER_SWITCH_GRID -> Brush.verticalGradient(
      listOf(Color(0xFF262009), Color(0xFF100E07), Color(0xFF281209))
    )
    // Category 12: Horology Sub-Dials, Vault Bolts & Kinetic Artifacts (121..130)
    Pin3DStyle.SWISS_SKELETON_SUBDIALS_3D -> Brush.radialGradient(
      listOf(Color(0xFF292110), Color(0xFF0F0D09), Color(0xFF1D2430))
    )
    Pin3DStyle.VAULT_SLIDING_BOLT_LATCHES -> Brush.verticalGradient(
      listOf(Color(0xFF16242C), Color(0xFF0B1116), Color(0xFF1E242B))
    )
    Pin3DStyle.VINTAGE_TYPEWRITER_STRIKERS -> Brush.verticalGradient(
      listOf(Color(0xFF261D11), Color(0xFF110D08), Color(0xFF1E1710))
    )
    Pin3DStyle.SUBMARINE_TORPEDO_HATCH_POD -> Brush.radialGradient(
      listOf(Color(0xFF0A2420), Color(0xFF061110), Color(0xFF24160A))
    )
    Pin3DStyle.DAVINCI_PLANETARY_ORRERY -> Brush.radialGradient(
      listOf(Color(0xFF281F0C), Color(0xFF0E0B06), Color(0xFF141D2E))
    )
    Pin3DStyle.CYBER_KATANA_SHEATH_SLASH -> Brush.linearGradient(
      listOf(Color(0xFF2A0B14), Color(0xFF0D070A), Color(0xFF0A2129))
    )
    Pin3DStyle.EGYPTIAN_GOLD_SCARAB_PYRAMID -> Brush.verticalGradient(
      listOf(Color(0xFF292008), Color(0xFF110D05), Color(0xFF092320))
    )
    Pin3DStyle.BLACK_HOLE_GRAVITY_SPIRAL -> Brush.radialGradient(
      listOf(Color(0xFF241134), Color(0xFF090510), Color(0xFF291409))
    )
    Pin3DStyle.BIOTECH_CRYO_VEIN_SCANNER -> Brush.verticalGradient(
      listOf(Color(0xFF082622), Color(0xFF051012), Color(0xFF0A1E30))
    )
    Pin3DStyle.IMPERIAL_DIAMOND_CROWN_VAULT -> Brush.radialGradient(
      listOf(Color(0xFF2A1E0C), Color(0xFF110B1A), Color(0xFF280D22))
    )
    // Category 13: Reference Image 10 Rotary, Gear & Reactor Locks (131..140)
    Pin3DStyle.TRIPLE_RING_VAULT_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF242830), Color(0xFF0E1015), Color(0xFF1E1910))
    )
    Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF1E1C19), Color(0xFF0E0D0B), Color(0xFF221B0F))
    )
    Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF071A38), Color(0xFF040D1E), Color(0xFF09244A))
    )
    Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF1D2026), Color(0xFF0D0F13), Color(0xFF1A1712))
    )
    Pin3DStyle.CHRONO_GEAR_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF1C1E24), Color(0xFF0A0C10), Color(0xFF211A0E))
    )
    Pin3DStyle.PLASMA_REACTOR_LOCK_REF -> Brush.radialGradient(
      listOf(Color(0xFF261042), Color(0xFF0B0719), Color(0xFF160E36))
    )
    Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF131D2B), Color(0xFF080D14), Color(0xFF0D1B2E))
    )
    Pin3DStyle.ANTIQUE_BANK_VAULT_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF3A2912), Color(0xFF1E1508), Color(0xFF2E200D))
    )
    Pin3DStyle.CYBER_SPIN_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF072214), Color(0xFF031009), Color(0xFF072917))
    )
    Pin3DStyle.IRIS_APERTURE_LOCK_REF -> Brush.verticalGradient(
      listOf(Color(0xFF1B222E), Color(0xFF0A0E15), Color(0xFF141C29))
    )
    // Categories 14 & 15: 20 Live 60fps Background Animation Lock Styles (141..160)
    Pin3DStyle.GARGANTUA_BLACK_HOLE_LIVE_BG,
    Pin3DStyle.AURORA_BOREALIS_POLAR_LIVE_BG,
    Pin3DStyle.NEBULA_SUPERNOVA_STORM_LIVE_BG,
    Pin3DStyle.SOLAR_ECLIPSE_CORONA_LIVE_BG,
    Pin3DStyle.LIQUID_MERCURY_FERROFLUID_LIVE_BG,
    Pin3DStyle.THUNDERSTORM_CYBER_RAIN_LIVE_BG,
    Pin3DStyle.VOLCANIC_MAGMA_RIFT_LIVE_BG,
    Pin3DStyle.ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG,
    Pin3DStyle.QUANTUM_DNA_HELIX_LIVE_BG,
    Pin3DStyle.MATRIX_CODE_TUNNEL_LIVE_BG,
    Pin3DStyle.LASER_GRID_CORRIDOR_LIVE_BG,
    Pin3DStyle.SYNTHWAVE_RETRO_SUNRUNNER_LIVE_BG,
    Pin3DStyle.SWISS_TOURBILLON_PERPETUAL_LIVE_BG,
    Pin3DStyle.STEAMPUNK_STEAM_PISTON_LIVE_BG,
    Pin3DStyle.CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG,
    Pin3DStyle.HYDRAULIC_12BOLT_PISTON_LIVE_BG,
    Pin3DStyle.ELDRITCH_MANDALA_SHIELD_LIVE_BG,
    Pin3DStyle.PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG,
    Pin3DStyle.STARGATE_WORMHOLE_PORTAL_LIVE_BG,
    Pin3DStyle.NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG -> getLiveAnimatedSurfaceBrush(style)
    // Categories 16 & 17: 20 Professional Developer, IDE, Terminal & Flagship OS Styles (161..180)
    Pin3DStyle.JETBRAINS_DARCULA_IDE_PRO,
    Pin3DStyle.GITHUB_DARK_DIMMED_PRO,
    Pin3DStyle.LINUX_SUDO_TERMINAL_PRO,
    Pin3DStyle.VSCODE_MONOKAI_PALETTE_PRO,
    Pin3DStyle.VERCEL_GEIST_MONO_PRO,
    Pin3DStyle.LINEAR_PRECISION_DARK_PRO,
    Pin3DStyle.STRIPE_FINTECH_VAULT_PRO,
    Pin3DStyle.KUBERNETES_CLUSTER_NODE_PRO,
    Pin3DStyle.VIM_MODAL_STATUSLINE_PRO,
    Pin3DStyle.CLOUDFLARE_ZEROTRUST_EDGE_PRO,
    Pin3DStyle.NOTHING_OS_DOT_MATRIX_PRO,
    Pin3DStyle.PIXEL_MATERIAL_YOU_TONAL_PRO,
    Pin3DStyle.IOS_FROSTED_BLUR_SHEET_PRO,
    Pin3DStyle.BRAUN_DIETER_RAMS_MINIMAL_PRO,
    Pin3DStyle.SWISS_TYPOGRAPHIC_GRID_PRO,
    Pin3DStyle.OP1_FIELD_SYNTH_TECH_PRO,
    Pin3DStyle.BLOOMBERG_INSTITUTIONAL_PRO,
    Pin3DStyle.NOTION_ARC_WORKSPACE_PRO,
    Pin3DStyle.CYBER_BRUTALIST_MONO_PRO,
    Pin3DStyle.ONE_UI_ERGONOMIC_SPLIT_PRO -> getProDeveloperSurfaceBrush(style)
    // Category 18: 10 Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit Arcade & Toon Mascot Styles (181..190)
    Pin3DStyle.COMIC_BOOM_POP_ART_TOON,
    Pin3DStyle.KAWAII_CAT_PAW_BOBA_TOON,
    Pin3DStyle.RETRO_8BIT_PIXEL_ARCADE_TOON,
    Pin3DStyle.RUBBER_HOSE_1930_VINTAGE_TOON,
    Pin3DStyle.SPONGE_BUBBLE_OCEAN_TOON,
    Pin3DStyle.ANIME_MECHA_CHIBI_ROBOT_TOON,
    Pin3DStyle.GRAVITY_MONSTER_MUNCH_TOON,
    Pin3DStyle.CANDY_DONUT_SPRINKLE_TOON,
    Pin3DStyle.CARTOON_UFO_ALIEN_ABDUCTION_TOON,
    Pin3DStyle.DOODLE_SKETCHBOOK_PAPER_TOON -> getCartoonSurfaceBrush(style)
  }
}

/**
 * Draws full-screen / full-card 3D architectural background patterns so each style
 * has a genuinely different background environment (Perspective Cyber Grid, Vault Steel Door & Rivets,
 * Isometric Cube Lattice, Radar Polar Sweep, PCB Circuit Traces, Cosmic Starfield, or Hologram Beams).
 */
fun DrawScope.drawPinStudioBackgroundArchitecture(style: Pin3DStyle) {
  val w = size.width
  val h = size.height
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  when {
    // 00-CARTOON. 10 Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit Arcade & Toon Mascot Backgrounds (181..190)
    style.isCartoon10Style() -> {
      drawCartoonBackground(style)
    }

    // 00-PRO. 20 Professional Developer, IDE, Terminal & Flagship Minimalist UI Backgrounds (161..180)
    style.isProDeveloper20Style() -> {
      drawProDeveloperBackground(style)
    }

    // 00-LIVE. 20 Live 60fps Background Animation Lock Styles (141..160)
    style.isLiveBgAnimated20Style() -> {
      drawLiveAnimatedBackground(style)
    }

    // 00. Reference Image 10 Rotary, Gear, Reactor & Aperture Lock Backgrounds
    style.isReferenceRotary10Style() -> {
      drawReferenceRotaryBackground(style)
    }

    // 0. Realistic Horizontal Brushed Steel / Gunmetal Hairline Texture (Matches User's Screenshot)
    style.category == PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS ||
      style == Pin3DStyle.BRUSHED_TITANIUM_ALLOY ||
      style == Pin3DStyle.BRUSHED_DAMASCUS_STEEL -> {
      val lineCount = 42
      for (i in 0..lineCount) {
        val y = (i.toFloat() / lineCount) * h
        val alphaVal = if (i % 3 == 0) 0.14f else if (i % 2 == 0) 0.08f else 0.05f
        val lineColor = if (i % 2 == 0) Color.White.copy(alpha = alphaVal) else Color.Black.copy(alpha = 0.25f)
        drawLine(
          color = lineColor,
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = if (i % 4 == 0) 1.4.dp.toPx() else 0.8.dp.toPx()
        )
      }
      // Subtle vertical metallic specular sheen band down the center of the brushed steel plate
      drawRect(
        brush = Brush.horizontalGradient(
          listOf(
            Color.Transparent,
            Color.White.copy(alpha = 0.05f),
            primary.copy(alpha = 0.05f),
            Color.Transparent
          )
        ),
        topLeft = Offset(0f, 0f),
        size = Size(w, h)
      )
    }

    // 1. Perspective 3D Horizon Grid Floor (Pyramid, Synthwave, Cyber Cockpit, Hologram, Mecha D-Pad)
    style == Pin3DStyle.PYRAMID_APEX_DELTA ||
      style == Pin3DStyle.SYNTHWAVE_RETRO_SUNSET ||
      style == Pin3DStyle.SPLIT_ERGONOMIC_WINGS ||
      style == Pin3DStyle.ARCADE_MECHA_DPAD_DECK ||
      style == Pin3DStyle.PRISM_KALEIDOSCOPE_DOME ||
      style == Pin3DStyle.CYBER_HUD_COCKPIT -> {
      val horizonY = h * 0.42f
      drawLine(primary.copy(alpha = 0.28f), Offset(0f, horizonY), Offset(w, horizonY), 1.2.dp.toPx())
      for (i in -4..4) {
        val topX = w * 0.5f + i * (w * 0.06f)
        val botX = w * 0.5f + i * (w * 0.24f)
        drawLine(primary.copy(alpha = 0.16f), Offset(topX, horizonY), Offset(botX, h), 1.dp.toPx())
      }
      for (r in 1..5) {
        val ry = horizonY + (h - horizonY) * (r * r / 25f)
        drawLine(secondary.copy(alpha = 0.16f), Offset(0f, ry), Offset(w, ry), 1.dp.toPx())
      }
    }

    // 2. Heavy Armored Vault Door Plates, Corner Rivets & Diagonal Seams
    style == Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD ||
      style == Pin3DStyle.STEAMPUNK_PRESSURE_BOILER ||
      style == Pin3DStyle.HYDRAULIC_CLAW_VAULT ||
      style.category == PinStyleCategory.MECHANICAL_VAULTS ||
      style == Pin3DStyle.CAST_IRON_INDUSTRIAL ||
      style == Pin3DStyle.STEALTH_MILITARY_MATTE -> {
      val pad = 8.dp.toPx()
      drawRoundRect(
        color = primary.copy(alpha = 0.18f),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2, h - pad * 2),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(width = 1.2.dp.toPx())
      )
      val rivets = listOf(
        Offset(pad * 2f, pad * 2f),
        Offset(w - pad * 2f, pad * 2f),
        Offset(pad * 2f, h - pad * 2f),
        Offset(w - pad * 2f, h - pad * 2f)
      )
      rivets.forEach { pt ->
        drawCircle(secondary.copy(alpha = 0.45f), radius = 2.5.dp.toPx(), center = pt)
      }
    }

    // 3. Polar Radar Sonar & Horology Astrolabe Rings
    style == Pin3DStyle.CROSSHAIR_RADAR_SONAR ||
      style == Pin3DStyle.ORBITAL_WHEEL_360 ||
      style == Pin3DStyle.QUANTUM_SPHERE_GYRO ||
      style == Pin3DStyle.CHRONO_TOURBILLON_WATCH ||
      style == Pin3DStyle.SUBWOOFER_BASS_TURBINE ||
      style == Pin3DStyle.RUNIC_CELESTIAL_ASTROLABE ||
      style == Pin3DStyle.OMEGA_CENTURION_100 ||
      style == Pin3DStyle.ROTARY_VAULT_ORBITAL -> {
      val cx = w / 2f
      val cy = h * 0.62f
      for (ring in 1..3) {
        drawCircle(
          color = primary.copy(alpha = 0.15f),
          radius = w * 0.18f * ring,
          center = Offset(cx, cy),
          style = Stroke(width = 1.dp.toPx())
        )
      }
      drawLine(primary.copy(alpha = 0.12f), Offset(cx, 0f), Offset(cx, h), 1.dp.toPx())
      drawLine(primary.copy(alpha = 0.12f), Offset(0f, cy), Offset(w, cy), 1.dp.toPx())
    }

    // 4. Isometric 3D Cube & Dragon Hive Wireframe Lattice
    style == Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT ||
      style == Pin3DStyle.DRAGON_CORE_DRAKE_SHIELD ||
      style == Pin3DStyle.NEURAL_BRAIN_CORE_3D ||
      style == Pin3DStyle.LASER_CNC_OPTICAL_HEAD ||
      style == Pin3DStyle.FLOATING_GLASS_CUBES ||
      style == Pin3DStyle.HONEYCOMB_ARMOR ||
      style == Pin3DStyle.QUANTUM_HEXAGON -> {
      val step = w / 4f
      for (i in -2..5) {
        drawLine(primary.copy(alpha = 0.13f), Offset(i * step, 0f), Offset((i + 3) * step, h), 1.dp.toPx())
        drawLine(secondary.copy(alpha = 0.13f), Offset((i + 3) * step, 0f), Offset(i * step, h), 1.dp.toPx())
      }
    }

    // 5. Vertical Twin-Tower Busbars, Nixie Conduits & Server Data Buses
    style == Pin3DStyle.NIXIE_VACUUM_TUBE_CONSOLE ||
      style == Pin3DStyle.TESLA_PLASMA_COIL_TOWER ||
      style == Pin3DStyle.MAINFRAME_SERVER_BLADE ||
      style == Pin3DStyle.SOUNDWAVE_EQUALIZER_DECK -> {
      for (col in 1..5) {
        val lx = w * (col / 6f)
        drawLine(primary.copy(alpha = 0.15f), Offset(lx, 0f), Offset(lx, h), 1.2.dp.toPx())
      }
    }

    // 6. Cosmic Starfield & Planetary Rings
    style == Pin3DStyle.HALF_MOON_CRESCENT_ARC ||
      style == Pin3DStyle.ORBITAL_SATELLITE_ARRAY ||
      style == Pin3DStyle.CYBER_LOCOMOTIVE_TURBINE ||
      style.category == PinStyleCategory.COSMIC_CELESTIAL -> {
      for (s in 0 until 14) {
        val sx = ((s * 73) % 96) / 100f * w
        val sy = ((s * 41) % 92) / 100f * h
        drawCircle(
          color = if (s % 2 == 0) Color.White.copy(alpha = 0.45f) else primary.copy(alpha = 0.45f),
          radius = (1f + (s % 2)).dp.toPx(),
          center = Offset(sx, sy)
        )
      }
    }

    // 7. Volumetric Hologram & Katana Laser Slashes
    style == Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE ||
      style == Pin3DStyle.CYBER_SAMURAI_KATANA_FORGE ||
      style == Pin3DStyle.CRYSTAL_THRONE_OBELISK ||
      style == Pin3DStyle.DNA_CRYO_HELIX_CHAMBER ||
      style.category == PinStyleCategory.NEON_LASER_HOLO -> {
      drawLine(primary.copy(alpha = 0.22f), Offset(w * 0.5f, h), Offset(0f, h * 0.15f), 1.5.dp.toPx())
      drawLine(secondary.copy(alpha = 0.22f), Offset(w * 0.5f, h), Offset(w, h * 0.15f), 1.5.dp.toPx())
    }
  }
}

/**
 * Draws the style-specific 3D background atmosphere behind the 3D Shield & Padlock
 * for each of the 10 PIN Lock Styles in the reference image.
 */
fun DrawScope.drawImageStudioEmblem3D(
  style: Pin3DStyle,
  ambientDeg: Float,
  pulse: Float,
  enteredCount: Int
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.44f
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  // Base volumetric cyan-to-magenta glow aura behind the 3D Shield
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(
        primary.copy(alpha = 0.34f),
        secondary.copy(alpha = 0.18f),
        Color.Transparent
      ),
      center = Offset(cx, cy),
      radius = r * 1.35f
    ),
    radius = r * 1.35f,
    center = Offset(cx, cy)
  )

  when (style) {
    // 1. Glass Neon Style: Sweeping cyan/blue silk wave arcs + neon stardust
    Pin3DStyle.NEON_GLASS_3D -> {
      val wavePath = Path().apply {
        moveTo(cx - r * 1.6f, cy + r * 0.3f)
        cubicTo(
          cx - r * 0.6f, cy - r * 0.55f,
          cx + r * 0.6f, cy + r * 0.55f,
          cx + r * 1.6f, cy - r * 0.25f
        )
      }
      drawPath(
        path = wavePath,
        brush = Brush.horizontalGradient(
          listOf(Color.Transparent, primary.copy(alpha = 0.45f), secondary.copy(alpha = 0.4f), Color.Transparent)
        ),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
      )
      for (i in 0 until 12) {
        val a = (i * 30f + 15f) * (PI / 180f).toFloat()
        val dist = r * (0.88f + (i % 3) * 0.14f)
        drawCircle(
          color = if (i % 2 == 0) primary.copy(alpha = 0.65f) else secondary.copy(alpha = 0.65f),
          radius = (1.5f + (i % 2)).dp.toPx(),
          center = Offset(cx + cos(a) * dist, cy + sin(a) * dist)
        )
      }
    }

    // 2. Modern Square Style: Smooth royal-blue & cyan layered light ribbons
    Pin3DStyle.TITANIUM_METALLIC_3D -> {
      for (layer in -1..1) {
        val yOff = layer * r * 0.24f
        drawLine(
          brush = Brush.horizontalGradient(
            listOf(Color.Transparent, primary.copy(alpha = 0.38f), secondary.copy(alpha = 0.38f), Color.Transparent)
          ),
          start = Offset(cx - r * 1.5f, cy + yOff - r * 0.15f),
          end = Offset(cx + r * 1.5f, cy + yOff + r * 0.15f),
          strokeWidth = 2.2.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
    }

    // 3. Premium Circle Style: Glowing cyan & magenta circular orbital halo ring around the shield
    Pin3DStyle.LIQUID_GLASS_3D -> {
      drawCircle(
        brush = Brush.sweepGradient(
          listOf(
            primary.copy(alpha = 0.85f),
            secondary.copy(alpha = 0.85f),
            Color(0xFF6366F1).copy(alpha = 0.5f),
            primary.copy(alpha = 0.85f)
          ),
          center = Offset(cx, cy)
        ),
        radius = r * 0.96f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.4.dp.toPx())
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = r * 1.08f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx())
      )
      // Orbital flare nodes
      drawCircle(
        color = Color.White,
        radius = 3.dp.toPx(),
        center = Offset(cx + r * 0.96f * cos(0.6f), cy + r * 0.96f * sin(0.6f))
      )
      drawCircle(
        color = secondary,
        radius = 3.5.dp.toPx(),
        center = Offset(cx - r * 0.96f * cos(0.4f), cy + r * 0.96f * sin(0.4f))
      )
    }

    // 4. Metallic Style: Dark armored angled wing conduits with cyan/violet edge seams
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> {
      val wingLeft = Path().apply {
        moveTo(cx - r * 1.65f, cy - r * 0.55f)
        lineTo(cx - r * 0.45f, cy - r * 0.1f)
        lineTo(cx - r * 0.45f, cy + r * 0.35f)
        lineTo(cx - r * 1.65f, cy + r * 0.75f)
      }
      val wingRight = Path().apply {
        moveTo(cx + r * 1.65f, cy - r * 0.55f)
        lineTo(cx + r * 0.45f, cy - r * 0.1f)
        lineTo(cx + r * 0.45f, cy + r * 0.35f)
        lineTo(cx + r * 1.65f, cy + r * 0.75f)
      }
      drawPath(
        path = wingLeft,
        brush = Brush.horizontalGradient(listOf(primary.copy(alpha = 0.65f), Color(0xFF94A3B8).copy(alpha = 0.3f))),
        style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
      )
      drawPath(
        path = wingRight,
        brush = Brush.horizontalGradient(listOf(Color(0xFF94A3B8).copy(alpha = 0.3f), secondary.copy(alpha = 0.65f))),
        style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Miter)
      )
    }

    // 5. Holographic Style: Prismatic crystal facets (cyan, royal blue, magenta, gold-rose)
    Pin3DStyle.OBSIDIAN_LUXURY -> {
      val facetLeft = Path().apply {
        moveTo(cx - r * 1.55f, cy - r * 0.4f)
        lineTo(cx - r * 0.3f, cy - r * 0.75f)
        lineTo(cx - r * 0.65f, cy + r * 0.65f)
        close()
      }
      val facetRight = Path().apply {
        moveTo(cx + r * 1.55f, cy - r * 0.35f)
        lineTo(cx + r * 0.3f, cy - r * 0.75f)
        lineTo(cx + r * 0.75f, cy + r * 0.7f)
        close()
      }
      drawPath(
        path = facetLeft,
        brush = Brush.linearGradient(
          listOf(Color(0xFF00E5FF).copy(alpha = 0.32f), Color(0xFF3B82F6).copy(alpha = 0.12f))
        )
      )
      drawPath(
        path = facetRight,
        brush = Brush.linearGradient(
          listOf(Color(0xFFFF4081).copy(alpha = 0.32f), Color(0xFFF59E0B).copy(alpha = 0.22f))
        )
      )
    }

    // 6. Floating Style: Floating 3D glossy cyan/blue/violet spheres around the shield
    Pin3DStyle.CRYSTAL_DIAMOND_3D -> {
      val orbs = listOf(
        Triple(Offset(cx - r * 1.22f, cy + r * 0.28f), r * 0.22f, primary),
        Triple(Offset(cx - r * 0.92f, cy - r * 0.45f), r * 0.13f, Color(0xFF60A5FA)),
        Triple(Offset(cx + r * 1.18f, cy - r * 0.18f), r * 0.19f, secondary),
        Triple(Offset(cx + r * 1.02f, cy + r * 0.48f), r * 0.14f, primary)
      )
      orbs.forEach { (center, orbR, color) ->
        drawCircle(
          color = Color.Black.copy(alpha = 0.45f),
          radius = orbR,
          center = Offset(center.x + 2.dp.toPx(), center.y + 3.dp.toPx())
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), color.copy(alpha = 0.75f), Color(0xFF091336)),
            center = Offset(center.x - orbR * 0.3f, center.y - orbR * 0.3f),
            radius = orbR * 1.2f
          ),
          radius = orbR,
          center = center
        )
      }
    }

    // 7. Gradient Style: Sweeping cyan, blue, and pink gradient ribbons
    Pin3DStyle.CYBER_CORE_3D -> {
      val ribbon = Path().apply {
        moveTo(cx - r * 1.7f, cy - r * 0.35f)
        cubicTo(
          cx - r * 0.5f, cy + r * 0.65f,
          cx + r * 0.5f, cy - r * 0.65f,
          cx + r * 1.7f, cy + r * 0.35f
        )
      }
      drawPath(
        path = ribbon,
        brush = Brush.horizontalGradient(
          listOf(Color(0xFF00F0FF).copy(alpha = 0.5f), Color(0xFF3B82F6).copy(alpha = 0.45f), Color(0xFFEC4899).copy(alpha = 0.55f))
        ),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
      )
    }

    // 8. Minimal Style: Clean minimal subtle ring
    Pin3DStyle.FLOATING_ORB_3D -> {
      drawCircle(
        color = primary.copy(alpha = 0.22f),
        radius = r * 0.86f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx())
      )
    }

    // 9. 3D Button Style: Crisp diagonal cyan and magenta laser beams behind the shield
    Pin3DStyle.AURORA_GRADIENT_3D -> {
      drawLine(
        brush = Brush.linearGradient(
          listOf(Color.Transparent, primary.copy(alpha = 0.8f), Color.Transparent)
        ),
        start = Offset(cx - r * 1.6f, cy - r * 0.65f),
        end = Offset(cx + r * 0.4f, cy + r * 0.75f),
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        brush = Brush.linearGradient(
          listOf(Color.Transparent, Color(0xFFEC4899).copy(alpha = 0.85f), Color.Transparent)
        ),
        start = Offset(cx + r * 1.6f, cy - r * 0.65f),
        end = Offset(cx - r * 0.4f, cy + r * 0.75f),
        strokeWidth = 2.4.dp.toPx(),
        cap = StrokeCap.Round
      )
    }

    // 10. Neon Border Style: Geometric cyber-navy neon tube rails
    Pin3DStyle.SPATIAL_DEPTH_3D -> {
      val railW = r * 2.4f
      val railH = r * 1.25f
      drawRoundRect(
        brush = Brush.horizontalGradient(
          listOf(primary.copy(alpha = 0.65f), Color(0xFFA855F7).copy(alpha = 0.45f), secondary.copy(alpha = 0.65f))
        ),
        topLeft = Offset(cx - railW / 2f, cy - railH / 2f),
        size = Size(railW, railH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
      )
    }

    // 11. Cyber Matrix HUD: Matrix data-stream lines & brackets
    Pin3DStyle.CYBER_MATRIX_HUD -> {
      for (i in -3..3) {
        val lineX = cx + i * (r * 0.35f)
        drawLine(
          color = primary.copy(alpha = 0.35f),
          start = Offset(lineX, cy - r * 0.8f),
          end = Offset(lineX, cy + r * 0.8f),
          strokeWidth = 1.2.dp.toPx()
        )
      }
      drawCircle(color = primary.copy(alpha = 0.6f), radius = 3.dp.toPx(), center = Offset(cx - r * 0.9f, cy))
      drawCircle(color = primary.copy(alpha = 0.6f), radius = 3.dp.toPx(), center = Offset(cx + r * 0.9f, cy))
    }
    // 12. Quantum Hexagon: Quantum orbital rings
    Pin3DStyle.QUANTUM_HEXAGON -> {
      drawCircle(
        color = primary.copy(alpha = 0.45f),
        radius = r * 0.95f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.8.dp.toPx())
      )
      drawCircle(
        color = secondary.copy(alpha = 0.35f),
        radius = r * 1.2f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx())
      )
    }
    // 13. Biometric Vault Dial: Heavy radial graduation ticks
    Pin3DStyle.BIOMETRIC_VAULT_DIAL -> {
      for (i in 0 until 12) {
        val ang = (i * 30f) * (PI / 180f).toFloat()
        val sX = cx + cos(ang) * (r * 0.95f)
        val sY = cy + sin(ang) * (r * 0.95f)
        val eX = cx + cos(ang) * (r * 1.15f)
        val eY = cy + sin(ang) * (r * 1.15f)
        drawLine(secondary.copy(alpha = 0.55f), Offset(sX, sY), Offset(eX, eY), 2.dp.toPx(), StrokeCap.Round)
      }
    }
    // 14. Holo-Wireframe Prism: Laser prism diagonal crosses
    Pin3DStyle.HOLO_WIREFRAME_PRISM -> {
      drawLine(primary.copy(alpha = 0.45f), Offset(cx - r, cy - r * 0.6f), Offset(cx + r, cy + r * 0.6f), 1.5.dp.toPx())
      drawLine(secondary.copy(alpha = 0.45f), Offset(cx - r, cy + r * 0.6f), Offset(cx + r, cy - r * 0.6f), 1.5.dp.toPx())
    }
    // 15. Stealth Military Matte: Tactical chevron corner marks
    Pin3DStyle.STEALTH_MILITARY_MATTE -> {
      drawRect(
        color = primary.copy(alpha = 0.35f),
        topLeft = Offset(cx - r, cy - r * 0.7f),
        size = Size(r * 2f, r * 1.4f),
        style = Stroke(width = 1.8.dp.toPx())
      )
    }
    // 16. Obsidian Luxury Glass: Platinum specular arcs
    Pin3DStyle.OBSIDIAN_LUXURY_GLASS -> {
      drawArc(
        brush = Brush.sweepGradient(listOf(primary, Color.Transparent, secondary, Color.Transparent)),
        startAngle = 45f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 2.dp.toPx())
      )
    }
    // 17. Frosted Aurora Glass: Northern lights teal-magenta wash
    Pin3DStyle.FROSTED_AURORA_GLASS -> {
      drawCircle(
        brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.45f), secondary.copy(alpha = 0.25f), Color.Transparent)),
        radius = r * 1.4f,
        center = Offset(cx, cy)
      )
    }
    // 18. Brushed Damascus Steel: Damascus steel waves
    Pin3DStyle.BRUSHED_DAMASCUS_STEEL -> {
      for (i in -2..2) {
        drawLine(
          color = primary.copy(alpha = 0.35f),
          start = Offset(cx - r * 1.1f, cy + i * 16.dp.toPx()),
          end = Offset(cx + r * 1.1f, cy + i * 16.dp.toPx()),
          strokeWidth = 1.5.dp.toPx()
        )
      }
    }
    // 19. Rose Gold & Carbon: Rose gold aura
    Pin3DStyle.ROSE_GOLD_CARBON -> {
      drawCircle(
        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
        radius = r * 1.15f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
      )
    }
    // 20. Liquid Chrome Droplet: Liquid mercury ring
    Pin3DStyle.LIQUID_CHROME_DROPLET -> {
      drawCircle(
        brush = Brush.linearGradient(listOf(Color.White, primary, secondary)),
        radius = r * 1.05f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.5.dp.toPx())
      )
    }
    // 21. Nebula Deep Space: Deep space galaxy stars
    Pin3DStyle.NEBULA_DEEP_SPACE -> {
      for (i in 0 until 14) {
        val ang = (i * 26f) * (PI / 180f).toFloat()
        val dist = r * (0.8f + (i % 3) * 0.18f)
        drawCircle(
          color = if (i % 2 == 0) primary else secondary,
          radius = (1.5f + (i % 3)).dp.toPx(),
          center = Offset(cx + cos(ang) * dist, cy + sin(ang) * dist)
        )
      }
    }
    // 22. Supernova Solar Flare: Radiant solar flare spikes
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE -> {
      drawCircle(
        brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.5f), secondary.copy(alpha = 0.25f), Color.Transparent)),
        radius = r * 1.5f,
        center = Offset(cx, cy)
      )
    }
    // 23. Eclipse Dark Ring: Razor-thin solar corona
    Pin3DStyle.ECLIPSE_DARK_RING -> {
      drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = r * 0.95f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.2.dp.toPx())
      )
    }
    // 24. Crystal Quartz Prism: Prismatic facet rays
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM -> {
      for (i in 0 until 6) {
        val ang = (i * 60f) * (PI / 180f).toFloat()
        drawLine(
          color = primary.copy(alpha = 0.45f),
          start = Offset(cx, cy),
          end = Offset(cx + cos(ang) * (r * 1.2f), cy + sin(ang) * (r * 1.2f)),
          strokeWidth = 1.5.dp.toPx()
        )
      }
    }
    // 25. Plasma Core Reactor: Tokamak magnetic confinement coil
    Pin3DStyle.PLASMA_CORE_REACTOR -> {
      drawCircle(
        brush = Brush.sweepGradient(listOf(primary, secondary, Color.White, primary)),
        radius = r * 1.15f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.5.dp.toPx())
      )
    }
    // 26. Ghost Minimal Line: Minimal concentric rings
    Pin3DStyle.GHOST_MINIMAL_LINE -> {
      drawCircle(
        color = primary.copy(alpha = 0.35f),
        radius = r * 1.1f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx())
      )
    }
    // 27. Neomorphic Soft 3D: Soft extruded aura
    Pin3DStyle.NEOMORPHIC_SOFT_3D -> {
      drawCircle(
        color = primary.copy(alpha = 0.25f),
        radius = r * 1.25f,
        center = Offset(cx, cy)
      )
    }
    // 28. Pill Capsule Floating: Capsule contour ribbon
    Pin3DStyle.PILL_CAPSULE_FLOATING -> {
      drawRoundRect(
        color = primary.copy(alpha = 0.35f),
        topLeft = Offset(cx - r * 1.1f, cy - r * 0.45f),
        size = Size(r * 2.2f, r * 0.9f),
        cornerRadius = CornerRadius(20.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
      )
    }
    // 29. Segmented Digital LED: Digital HUD pulse
    Pin3DStyle.SEGMENTED_DIGITAL_LED -> {
      drawCircle(
        color = primary.copy(alpha = 0.4f),
        radius = r * 1.1f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.5.dp.toPx())
      )
    }
    // 30. Titanium Arcade Pad: Arcade mechanical crosshair
    Pin3DStyle.TITANIUM_ARCADE_PAD -> {
      drawLine(primary.copy(alpha = 0.45f), Offset(cx - r * 1.2f, cy), Offset(cx + r * 1.2f, cy), 1.5.dp.toPx())
      drawLine(primary.copy(alpha = 0.45f), Offset(cx, cy - r * 1.2f), Offset(cx, cy + r * 1.2f), 1.5.dp.toPx())
    }
    // Category-aware 3D emblem background atmosphere for the remaining styles across all 6 categories
    else -> {
      when (style.category) {
        PinStyleCategory.GEOMETRY_LAYOUTS -> {
          // Geometric polygon prism & orbital rings
          val poly = Path().apply {
            val sides = if (style == Pin3DStyle.OCTAGON_PRISM_BEVEL) 8 else if (style == Pin3DStyle.DIAMOND_RHOMBUS_MATRIX) 4 else 6
            for (i in 0 until sides) {
              val ang = (i * (360f / sides) - 90f) * (PI / 180f).toFloat()
              val px = cx + cos(ang) * (r * 1.05f)
              val py = cy + sin(ang) * (r * 1.05f)
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }
          drawPath(poly, primary.copy(alpha = 0.55f), style = Stroke(width = 1.8.dp.toPx()))
          drawCircle(secondary.copy(alpha = 0.35f), radius = r * 1.22f, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
        }
        PinStyleCategory.LUXURY_MATERIALS -> {
          // Luxury metallic / marble / polycarbonate specular arcs
          drawArc(
            brush = Brush.sweepGradient(listOf(primary, Color.White.copy(alpha = 0.7f), secondary, primary)),
            startAngle = 20f,
            sweepAngle = 320f,
            useCenter = false,
            topLeft = Offset(cx - r * 1.05f, cy - r * 1.05f),
            size = Size(r * 2.1f, r * 2.1f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
          )
        }
        PinStyleCategory.CYBER_SCIFI_REACTORS -> {
          // Sci-Fi reactor core & HUD brackets
          drawCircle(primary.copy(alpha = 0.5f), radius = r * 0.98f, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
          for (i in 0 until 8) {
            val ang = (i * 45f) * (PI / 180f).toFloat()
            drawLine(
              color = secondary.copy(alpha = 0.6f),
              start = Offset(cx + cos(ang) * (r * 0.85f), cy + sin(ang) * (r * 0.85f)),
              end = Offset(cx + cos(ang) * (r * 1.18f), cy + sin(ang) * (r * 1.18f)),
              strokeWidth = 1.6.dp.toPx()
            )
          }
        }
        PinStyleCategory.NEON_LASER_HOLO -> {
          // Laser beams & synthwave horizon lines
          drawLine(primary.copy(alpha = 0.65f), Offset(cx - r * 1.4f, cy - r * 0.45f), Offset(cx + r * 1.4f, cy + r * 0.45f), 1.8.dp.toPx())
          drawLine(secondary.copy(alpha = 0.65f), Offset(cx - r * 1.4f, cy + r * 0.45f), Offset(cx + r * 1.4f, cy - r * 0.45f), 1.8.dp.toPx())
          drawCircle(primary.copy(alpha = 0.4f), radius = r * 1.08f, center = Offset(cx, cy), style = Stroke(width = 1.4.dp.toPx()))
        }
        PinStyleCategory.COSMIC_CELESTIAL -> {
          // Celestial orbital ring & constellation star nodes
          drawOval(
            brush = Brush.linearGradient(listOf(primary.copy(alpha = 0.7f), secondary.copy(alpha = 0.6f))),
            topLeft = Offset(cx - r * 1.35f, cy - r * 0.5f),
            size = Size(r * 2.7f, r * 1.0f),
            style = Stroke(width = 1.8.dp.toPx())
          )
          for (i in 0 until 6) {
            val ang = (i * 60f + 15f) * (PI / 180f).toFloat()
            drawCircle(Color.White.copy(alpha = 0.85f), radius = 2.dp.toPx(), center = Offset(cx + cos(ang) * (r * 1.1f), cy + sin(ang) * (r * 0.85f)))
          }
        }
        PinStyleCategory.MECHANICAL_VAULTS -> {
          // Heavy vault gear teeth & bolt ring
          drawCircle(primary.copy(alpha = 0.55f), radius = r * 1.05f, center = Offset(cx, cy), style = Stroke(width = 2.4.dp.toPx()))
          for (i in 0 until 12) {
            val ang = (i * 30f) * (PI / 180f).toFloat()
            drawCircle(
              color = secondary.copy(alpha = 0.8f),
              radius = 2.2.dp.toPx(),
              center = Offset(cx + cos(ang) * (r * 1.05f), cy + sin(ang) * (r * 1.05f))
            )
          }
        }
        else -> {}
      }
    }
  }
}

/**
 * Draws the Special Successful PIN Unlock Animation overlay on top of the 3D Shield & Padlock:
 * 1. (0.00..0.45): A realistic 3D glowing Key appears near the lock icon and moves naturally toward the lock keyhole.
 * 2. (0.45..0.72): The 3D key visually enters the keyhole and rotates 90 degrees in 3D perspective.
 * 3. (0.72..1.00): The 3D padlock shackle lifts and rotates open with a cyan-violet-pink light burst.
 */
fun DrawScope.drawPinSuccessKeyUnlockAnimation(
  progress: Float,
  primaryAccent: Color,
  secondaryAccent: Color
) {
  val p = progress.coerceIn(0f, 1f)
  if (p <= 0.001f) return

  val cx = size.width / 2f
  val cy = size.height / 2f
  val shieldR = size.minDimension * 0.42f

  // Keyhole position on the 3D Padlock at the center of the shield
  val keyholeCenter = Offset(cx, cy + shieldR * 0.06f)

  // Phase timings
  val approachPhase = (p / 0.45f).coerceIn(0f, 1f)
  val insertAndTurnPhase = ((p - 0.45f) / 0.27f).coerceIn(0f, 1f)
  val openLockPhase = ((p - 0.72f) / 0.28f).coerceIn(0f, 1f)

  // 1. Lock-opening shackle & energy halo (0.72 .. 1.00)
  if (openLockPhase > 0f) {
    // Expanding cyan-violet-pink unlock light ring
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFF00E5FF).copy(alpha = 0.45f * (1f - openLockPhase * 0.4f)),
          Color(0xFFD946EF).copy(alpha = 0.30f * (1f - openLockPhase * 0.4f)),
          Color.Transparent
        ),
        center = Offset(cx, cy),
        radius = shieldR * (0.8f + 0.55f * openLockPhase)
      ),
      radius = shieldR * (0.8f + 0.55f * openLockPhase),
      center = Offset(cx, cy)
    )

    drawCircle(
      brush = Brush.sweepGradient(
        listOf(primaryAccent, Color.White, secondaryAccent, primaryAccent),
        center = Offset(cx, cy)
      ),
      radius = shieldR * (0.55f + 0.35f * openLockPhase),
      center = Offset(cx, cy),
      style = Stroke(width = (3.5f * (1f - openLockPhase * 0.5f)).dp.toPx())
    )

    // Mask the closed padlock shackle inside the shield and draw the 3D shackle lifting & pivoting open
    val bodyW = shieldR * 0.46f
    val bodyH = shieldR * 0.38f
    val bodyTop = cy - bodyH * 0.08f
    val shackleLift = (shieldR * 0.22f) * openLockPhase
    val shacklePivotDeg = 24f * openLockPhase

    // Mask over original closed shackle area with deep shield navy
    drawArc(
      color = Color(0xFF0B153A),
      startAngle = 180f,
      sweepAngle = 180f,
      useCenter = false,
      topLeft = Offset(cx - bodyW * 0.35f, bodyTop - bodyH * 0.68f),
      size = Size(bodyW * 0.70f, bodyH * 0.85f),
      style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
    )

    // Draw the newly lifted & rotated 3D glowing open shackle
    val pivotPoint = Offset(cx + bodyW * 0.32f, bodyTop - shackleLift)
    rotate(degrees = shacklePivotDeg, pivot = pivotPoint) {
      drawArc(
        color = Color(0xFF00E5FF).copy(alpha = 0.65f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - bodyW * 0.34f, bodyTop - bodyH * 0.68f - shackleLift),
        size = Size(bodyW * 0.68f, bodyH * 0.85f),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
      )
      drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - bodyW * 0.34f, bodyTop - bodyH * 0.68f - shackleLift),
        size = Size(bodyW * 0.68f, bodyH * 0.85f),
        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
      )
    }
  }

  // 2. Keyhole insertion spark glow (0.42 .. 0.85)
  if (p >= 0.40f) {
    val sparkIntensity = if (p < 0.72f) insertAndTurnPhase else (1f - openLockPhase * 0.5f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color.White.copy(alpha = 0.95f * sparkIntensity),
          primaryAccent.copy(alpha = 0.75f * sparkIntensity),
          secondaryAccent.copy(alpha = 0.45f * sparkIntensity),
          Color.Transparent
        ),
        center = keyholeCenter,
        radius = (22.dp.toPx() * sparkIntensity).coerceAtLeast(4f)
      ),
      radius = (22.dp.toPx() * sparkIntensity).coerceAtLeast(4f),
      center = keyholeCenter
    )
  }

  // 3. Realistic 3D Glowing Key (Approaches -> Enters Keyhole -> Turns Lock)
  val startOffset = Offset(cx + shieldR * 1.18f, cy + shieldR * 0.48f)
  val currentKeyTipX = startOffset.x + (keyholeCenter.x - startOffset.x) * approachPhase
  val currentKeyTipY = startOffset.y + (keyholeCenter.y - startOffset.y) * approachPhase

  // As the key enters the keyhole during insertAndTurnPhase (0..1), the blade foreshortens into the lock
  val bladeInsertionRatio = (insertAndTurnPhase * 0.68f).coerceIn(0f, 0.68f)
  val visibleBladeLength = (shieldR * 0.48f) * (1f - bladeInsertionRatio)

  // Key approach angle (-24 deg -> 0 deg horizontal)
  val approachAngleDeg = -24f * (1f - approachPhase)
  // 3D axial turn simulation: bow foreshortens vertically as the key turns 90 degrees in the lock
  val turnAngleRad = (insertAndTurnPhase * 75f) * (PI / 180f).toFloat()
  val bowVerticalScale = cos(turnAngleRad).coerceAtLeast(0.32f)

  val bowCenterX = currentKeyTipX + visibleBladeLength + shieldR * 0.22f
  val bowCenterY = currentKeyTipY

  rotate(degrees = approachAngleDeg, pivot = Offset(currentKeyTipX, currentKeyTipY)) {
    // Key volumetric neon glow aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          primaryAccent.copy(alpha = 0.45f),
          secondaryAccent.copy(alpha = 0.25f),
          Color.Transparent
        ),
        center = Offset((currentKeyTipX + bowCenterX) / 2f, currentKeyTipY),
        radius = shieldR * 0.55f
      ),
      radius = shieldR * 0.55f,
      center = Offset((currentKeyTipX + bowCenterX) / 2f, currentKeyTipY)
    )

    // 3D Key Drop Shadow
    drawLine(
      color = Color.Black.copy(alpha = 0.55f),
      start = Offset(currentKeyTipX + 2.dp.toPx(), currentKeyTipY + 4.dp.toPx()),
      end = Offset(bowCenterX - shieldR * 0.12f + 2.dp.toPx(), bowCenterY + 4.dp.toPx()),
      strokeWidth = 5.dp.toPx(),
      cap = StrokeCap.Round
    )

    // Key Teeth / Bit near the tip (fades inside the keyhole as it inserts)
    val teethVisibility = (1f - insertAndTurnPhase * 1.35f).coerceIn(0f, 1f)
    if (teethVisibility > 0.05f) {
      val tooth1X = currentKeyTipX + visibleBladeLength * 0.22f
      val tooth2X = currentKeyTipX + visibleBladeLength * 0.44f
      val toothDepth = shieldR * 0.14f * bowVerticalScale * teethVisibility

      drawLine(
        color = primaryAccent.copy(alpha = teethVisibility),
        start = Offset(tooth1X, currentKeyTipY),
        end = Offset(tooth1X, currentKeyTipY + toothDepth),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Square
      )
      drawLine(
        color = Color.White.copy(alpha = teethVisibility),
        start = Offset(tooth2X, currentKeyTipY),
        end = Offset(tooth2X, currentKeyTipY + toothDepth * 0.72f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Square
      )
    }

    // Key Cylindrical Shaft (3D gradient from cyan to white to violet-pink)
    drawLine(
      brush = Brush.horizontalGradient(
        colors = listOf(Color.White, primaryAccent, secondaryAccent),
        startX = currentKeyTipX,
        endX = bowCenterX
      ),
      start = Offset(currentKeyTipX, currentKeyTipY),
      end = Offset(bowCenterX - shieldR * 0.14f, bowCenterY),
      strokeWidth = 5.dp.toPx(),
      cap = StrokeCap.Round
    )
    // Specular highlight along top of key shaft
    drawLine(
      color = Color.White.copy(alpha = 0.9f),
      start = Offset(currentKeyTipX + 2.dp.toPx(), currentKeyTipY - 1.dp.toPx()),
      end = Offset(bowCenterX - shieldR * 0.15f, bowCenterY - 1.dp.toPx()),
      strokeWidth = 1.6.dp.toPx(),
      cap = StrokeCap.Round
    )

    // 3D Key Collar (ring between shaft and bow)
    val collarX = bowCenterX - shieldR * 0.16f
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(Color.White, primaryAccent, secondaryAccent)),
      topLeft = Offset(collarX - 2.5.dp.toPx(), bowCenterY - 5.dp.toPx() * bowVerticalScale),
      size = Size(5.dp.toPx(), 10.dp.toPx() * bowVerticalScale),
      cornerRadius = CornerRadius(2.dp.toPx())
    )

    // 3D Key Bow / Ornate Handle (foreshortens vertically as the key rotates in the lock)
    val bowW = shieldR * 0.34f
    val bowH = shieldR * 0.34f * bowVerticalScale
    drawOval(
      color = Color.Black.copy(alpha = 0.5f),
      topLeft = Offset(bowCenterX - bowW / 2f + 2.dp.toPx(), bowCenterY - bowH / 2f + 3.dp.toPx()),
      size = Size(bowW, bowH)
    )
    drawOval(
      brush = Brush.linearGradient(
        colors = listOf(Color(0xFF00F0FF), Color(0xFF3B82F6), Color(0xFFD946EF)),
        start = Offset(bowCenterX - bowW / 2f, bowCenterY - bowH / 2f),
        end = Offset(bowCenterX + bowW / 2f, bowCenterY + bowH / 2f)
      ),
      topLeft = Offset(bowCenterX - bowW / 2f, bowCenterY - bowH / 2f),
      size = Size(bowW, bowH),
      style = Stroke(width = 4.5.dp.toPx())
    )
    drawOval(
      color = Color.White.copy(alpha = 0.85f),
      topLeft = Offset(bowCenterX - bowW / 2f, bowCenterY - bowH / 2f),
      size = Size(bowW, bowH),
      style = Stroke(width = 1.4.dp.toPx())
    )
  }
}

/**
 * Miniature 3D Phone Preview Card matching the 10 cards ("1. Glass Neon Style" .. "10. Neon Border Style")
 * in the user's "10 PIN Lock Styles" reference image.
 * Includes:
 * - Glowing top neon pill badge with style number & name
 * - Unique 3D phone preview (3D Shield & Padlock, "Enter PIN", 4 dots, and style-specific 3x4 keypad with ⌫, 0, ✓)
 * - Short description and selected indicator
 */
@Composable
fun Mini3DPinPhonePreviewCard(
  style: Pin3DStyle,
  isSelected: Boolean,
  isActiveForTarget: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  lockMode: com.example.data.model.AuthMethod = com.example.data.model.AuthMethod.PIN
) {
  val primary = Color(style.accentColorHex)
  val secondary = Color(style.secondaryAccentHex)

  val keyShape = when (style) {
    Pin3DStyle.NEON_GLASS_3D,
    Pin3DStyle.LIQUID_GLASS_3D,
    Pin3DStyle.CRYSTAL_DIAMOND_3D,
    Pin3DStyle.FLOATING_ORB_3D,
    Pin3DStyle.ROTARY_VAULT_ORBITAL,
    Pin3DStyle.CURVED_ARC_HORIZON,
    Pin3DStyle.CONCENTRIC_RING_NESTED,
    Pin3DStyle.ROSE_GOLD_CARBON,
    Pin3DStyle.LIQUID_CHROME_DROPLET,
    Pin3DStyle.PLASMA_CORE_REACTOR,
    Pin3DStyle.ARC_REACTOR_CORE,
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE,
    Pin3DStyle.ECLIPSE_DARK_RING,
    Pin3DStyle.GHOST_MINIMAL_LINE,
    Pin3DStyle.BIOLUMINESCENT_ABYSS,
    Pin3DStyle.NEBULA_DEEP_SPACE,
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE,
    Pin3DStyle.BLACK_HOLE_HORIZON,
    Pin3DStyle.STAR_CONSTELLATION_ZODIAC,
    Pin3DStyle.LUNAR_APOLLO_DARK,
    Pin3DStyle.PULSAR_NEUTRON_BEACON,
    Pin3DStyle.SATURN_ICE_RINGS,
    Pin3DStyle.COSMIC_STARGATE_PORTAL,
    Pin3DStyle.BANK_VAULT_DIAL,
    Pin3DStyle.TITAN_GEAR_KEYPAD,
    Pin3DStyle.ROTARY_SAFE_LOCK,
    Pin3DStyle.BIOMETRIC_VAULT_DIAL,
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH,
    Pin3DStyle.BRASS_TUMBLER_SAFE,
    Pin3DStyle.ORBITAL_WHEEL_360,
    Pin3DStyle.QUANTUM_SPHERE_GYRO,
    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> CircleShape
    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX,
    Pin3DStyle.PYRAMID_APEX_DELTA -> CutCornerShape(percent = 50)
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.OCTAGON_PRISM_BEVEL,
    Pin3DStyle.QUANTUM_HEXAGON,
    Pin3DStyle.SUB_ZERO_CRYO_CHAMBER,
    Pin3DStyle.EMP_LIGHTNING_ARC,
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM,
    Pin3DStyle.METEORITE_CHONDRITE_STONE,
    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT,
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> CutCornerShape(percent = 28)
    Pin3DStyle.OBSIDIAN_LUXURY,
    Pin3DStyle.STEALTH_MILITARY_MATTE,
    Pin3DStyle.OBSIDIAN_LUXURY_GLASS,
    Pin3DStyle.BRUSHED_TITANIUM_ALLOY,
    Pin3DStyle.ROYAL_MARBLE_GOLD,
    Pin3DStyle.CAST_IRON_INDUSTRIAL,
    Pin3DStyle.CYBER_MATRIX_HUD,
    Pin3DStyle.CYBER_HUD_COCKPIT,
    Pin3DStyle.SCRAMBLED_3D_MATRIX,
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE,
    Pin3DStyle.HYDRAULIC_PISTON_GATE -> CutCornerShape(5.dp)
    Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK,
    Pin3DStyle.CYBER_DECK_GLITCH,
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS -> RoundedCornerShape(topStart = 9.dp, bottomEnd = 9.dp, topEnd = 2.dp, bottomStart = 2.dp)
    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.PILL_CAPSULE_FLOATING,
    Pin3DStyle.CRYPTEX_CYLINDER,
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON,
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER,
    Pin3DStyle.HALF_MOON_CRESCENT_ARC -> RoundedCornerShape(50)
    Pin3DStyle.SEGMENTED_DIGITAL_LED,
    Pin3DStyle.SEGMENTED_CROSS_ARCADE,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE,
    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD -> RoundedCornerShape(3.dp)
    else -> RoundedCornerShape(7.dp)
  }

  Column(
    modifier = modifier
      .clickable { onClick() }
      .testTag("card_3d_style_${style.storageKey}"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // 1. Top Glowing Pill Title Badge
    Box(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .clip(RoundedCornerShape(50))
        .background(
          Brush.horizontalGradient(
            listOf(
              Color(0xFF1D4ED8).copy(alpha = if (isSelected || isActiveForTarget) 0.95f else 0.72f),
              Color(0xFF6D28D9).copy(alpha = if (isSelected || isActiveForTarget) 0.95f else 0.72f),
              Color(0xFFBE185D).copy(alpha = if (isSelected || isActiveForTarget) 0.95f else 0.72f)
            )
          )
        )
        .border(
          width = if (isSelected || isActiveForTarget) 1.5.dp else 1.dp,
          brush = Brush.horizontalGradient(
            listOf(Color(0xFF00E5FF), Color.White.copy(alpha = 0.85f), Color(0xFFEC4899))
          ),
          shape = RoundedCornerShape(50)
        )
        .padding(horizontal = 8.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = style.studioCardLabel,
        style = MaterialTheme.typography.labelSmall.copy(
          fontSize = 10.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.2.sp
        ),
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    // 2. Outer 3D Smartphone Frame with glowing cyan/violet bezel
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(238.dp)
        .shadow(
          elevation = if (isSelected) 16.dp else 8.dp,
          shape = RoundedCornerShape(24.dp),
          ambientColor = primary,
          spotColor = secondary
        )
        .clip(RoundedCornerShape(24.dp))
        .background(Color(0xFF090F26))
        .border(
          width = if (isSelected || isActiveForTarget) 2.2.dp else 1.4.dp,
          brush = if (isSelected || isActiveForTarget) {
            Brush.linearGradient(listOf(Color(0xFF00F0FF), Color.White, Color(0xFFEC4899)))
          } else {
            Brush.verticalGradient(listOf(primary.copy(alpha = 0.65f), secondary.copy(alpha = 0.55f)))
          },
          shape = RoundedCornerShape(24.dp)
        )
        .padding(5.dp)
    ) {
      // Inner Phone Screen Surface with exact style atmosphere + 3D architectural backdrop
      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(RoundedCornerShape(19.dp))
          .background(getPinStudioSurfaceBrush(style))
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
              listOf(primary.copy(alpha = 0.45f), secondary.copy(alpha = 0.35f))
            ),
            shape = RoundedCornerShape(19.dp)
          )
      ) {
        // Full-Screen 3D Architectural Backdrop Canvas inside the mini phone
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawPinStudioBackgroundArchitecture(style)
        }

        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 7.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          // Mini Status Bar ("9:41")
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "9:41",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
              color = Color.White.copy(alpha = 0.85f)
            )
            Text(
              text = "•••",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
              color = Color.White.copy(alpha = 0.85f)
            )
          }

          // Mini 3D Hero Stage: Either Custom 3D Hardware Model OR 3D Shield & Padlock
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
            contentAlignment = Alignment.Center
          ) {
            if (style.isImageStudioSeries) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawImageStudioEmblem3D(
                  style = style,
                  ambientDeg = 0f,
                  pulse = 0f,
                  enteredCount = 2
                )
              }
              Image(
                painter = painterResource(id = R.drawable.hero_shield_padlock_3d),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
              )
            } else {
              // Render bespoke 3D Hardware / Architectural Model directly on the card!
              Canvas(modifier = Modifier.fillMaxSize()) {
                drawCustomArchitectural3DStage(
                  style = style,
                  accent = primary,
                  secondary = secondary,
                  enteredPin = "25",
                  expectedLength = 4,
                  progress = 0.5f
                )
              }
            }
          }

          // "Enter PIN" + Style-Specific Mini 3D Indicator (LCD Screen, Roller Drums, Energy Bars, Hex Cells, Laser Nodes, or Dots)
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = when (lockMode) {
                com.example.data.model.AuthMethod.PATTERN -> "Draw Pattern"
                com.example.data.model.AuthMethod.PASSWORD -> "Enter Password"
                else -> "Enter PIN"
              },
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold
              ),
              color = Color.White
            )

            Spacer(modifier = Modifier.height(2.dp))

            when (style.indicatorVisualType) {
              PinIndicatorVisualType.DIGITAL_LCD_SCREEN -> {
                Box(
                  modifier = Modifier
                    .width(76.dp)
                    .height(13.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF021410))
                    .border(0.8.dp, primary, RoundedCornerShape(4.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "[ ★ ★ — — ]",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp, fontWeight = FontWeight.Black),
                    color = primary
                  )
                }
              }
              PinIndicatorVisualType.CRYPTEX_DRUM_ROLLERS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                  listOf("8", "4", "0", "0").forEachIndexed { idx, dChar ->
                    val active = idx < 2
                    Box(
                      modifier = Modifier
                        .size(width = 12.dp, height = 13.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (active) primary.copy(alpha = 0.35f) else Color(0xFF101624))
                        .border(0.8.dp, if (active) primary else secondary.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = dChar,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.sp, fontWeight = FontWeight.Bold),
                        color = Color.White
                      )
                    }
                  }
                }
              }
              PinIndicatorVisualType.NEON_ENERGY_BARS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Box(
                      modifier = Modifier
                        .size(width = 14.dp, height = 5.dp)
                        .clip(CutCornerShape(1.5.dp))
                        .background(if (active) primary else Color(0xFF141E38))
                        .border(0.6.dp, Color.White.copy(alpha = 0.7f), CutCornerShape(1.5.dp))
                    )
                  }
                }
              }
              PinIndicatorVisualType.HEX_DIAMOND_CELLS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Box(
                      modifier = Modifier
                        .size(7.5.dp)
                        .clip(CutCornerShape(percent = 50))
                        .background(if (active) primary else Color.Transparent)
                        .border(0.9.dp, if (active) Color.White else primary, CutCornerShape(percent = 50))
                    )
                  }
                }
              }
              PinIndicatorVisualType.CONNECTED_LASER_NODES -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Box(
                      modifier = Modifier
                        .size(6.5.dp)
                        .clip(CircleShape)
                        .background(if (active) primary else Color.Transparent)
                        .border(0.9.dp, primary, CircleShape)
                    )
                    if (i < 3) {
                      Box(
                        modifier = Modifier
                          .width(6.dp)
                          .height(1.2.dp)
                          .background(if (i < 2) primary else primary.copy(alpha = 0.35f))
                      )
                    }
                  }
                }
              }
              PinIndicatorVisualType.NIXIE_GLOW_TUBES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(3.5.dp)) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Box(
                      modifier = Modifier
                        .size(width = 11.dp, height = 14.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(if (active) primary.copy(alpha = 0.45f) else Color(0xFF0A0E18))
                        .border(0.8.dp, if (active) Color.White else primary.copy(alpha = 0.5f), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(if (active) "★" else "8", fontSize = 5.5.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD166))
                    }
                  }
                }
              }
              PinIndicatorVisualType.EQUALIZER_WAVE_METERS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                      for (b in 2 downTo 1) {
                        Box(
                          modifier = Modifier
                            .size(width = 11.dp, height = 3.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(if (active) (if (b == 2) secondary else primary) else Color(0xFF141E38))
                        )
                      }
                    }
                  }
                }
              }
              PinIndicatorVisualType.ROTATING_GEAR_COGS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(4.5.dp)) {
                  for (i in 0 until 4) {
                    val active = i < 3
                    Box(
                      modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (active) primary else Color(0xFF141E34))
                        .border(1.dp, if (active) Color.White else secondary, CircleShape)
                    )
                  }
                }
              }
              PinIndicatorVisualType.SAFE_CODE_VERTICAL_PILL -> {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1B1E24))
                    .border(0.9.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                  Text(
                    text = "Enter Safe Code",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 5.8.sp,
                      fontWeight = FontWeight.Bold
                    ),
                    color = primary
                  )
                }
              }
              PinIndicatorVisualType.CLASSIC_DOTS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  for (dot in 0 until 4) {
                    val activeDot = dot < 3
                    Box(
                      modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                          if (activeDot) {
                            Brush.radialGradient(listOf(Color.White, primary, secondary))
                          } else {
                            Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
                          }
                        )
                        .border(
                          width = 0.9.dp,
                          color = if (activeDot) primary else Color.White.copy(alpha = 0.5f),
                          shape = CircleShape
                        )
                    )
                  }
                }
              }
            }
          }

          // Mode-Specific Mini 3D Control (Renders distinct mini keypad layouts per style!)
          when (lockMode) {
            com.example.data.model.AuthMethod.PATTERN -> {
              Canvas(
                modifier = Modifier
                  .size(102.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color.Black.copy(alpha = 0.32f))
                  .padding(8.dp)
              ) {
                val cellW = size.width / 3f
                val cellH = size.height / 3f
                fun nodeCenter(idx: Int): Offset {
                  val r = idx / 3
                  val c = idx % 3
                  return Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                }
                val samplePath = listOf(0, 1, 4, 7, 8)
                for (i in 0 until samplePath.size - 1) {
                  val s = nodeCenter(samplePath[i])
                  val e = nodeCenter(samplePath[i + 1])
                  drawLine(primary.copy(alpha = 0.42f), s, e, 5.dp.toPx(), StrokeCap.Round)
                  drawLine(Color.White, s, e, 2.dp.toPx(), StrokeCap.Round)
                }
                for (idx in 0 until 9) {
                  val c = nodeCenter(idx)
                  val active = samplePath.contains(idx)
                  drawCircle(if (active) primary else Color(0xFF283248), 6.dp.toPx(), c)
                }
              }
            }
            com.example.data.model.AuthMethod.PASSWORD -> {
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(1.dp, primary.copy(alpha = 0.8f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 6.dp),
                  contentAlignment = Alignment.CenterStart
                ) {
                  Text(
                    text = "Vault#3D•••",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                    color = Color.White
                  )
                }
                Box(
                  modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(primary, secondary)))
                    .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(999.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Confirm",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                  )
                }
              }
            }
            else -> {
              when (style.keypadLayoutType) {
                // 00-CARTOON. Mini 10 Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit & Toon Mascot Styles (181..190)
                PinKeypadLayoutType.CARTOON_10_KEYPAD -> {
                  MiniCartoonLockPreview(
                    style = style,
                    primary = primary,
                    secondary = secondary
                  )
                }

                // 00-PRO. Mini 20 Professional Developer, IDE, Terminal & Flagship OS Styles (161..180)
                PinKeypadLayoutType.PRO_DEVELOPER_20_KEYPAD -> {
                  MiniProDeveloperPreview(
                    style = style,
                    primary = primary,
                    secondary = secondary
                  )
                }

                // 00-LIVE. Mini 20 Live 60fps Background Animation + 3D Lock Styles (141..160)
                PinKeypadLayoutType.LIVE_BG_ANIMATED_20_KEYPAD -> {
                  MiniLiveAnimated3DPreview(
                    style = style,
                    primary = primary,
                    secondary = secondary
                  )
                }

                // 00. Mini 10 Reference Image Rotary, Gear, Reactor & Aperture Lock Dials
                PinKeypadLayoutType.REFERENCE_ROTARY_10_DIAL -> {
                  MiniReferenceRotaryDialPreview(
                    style = style,
                    primary = primary,
                    secondary = secondary
                  )
                }

                // 00A. Mini Levitating 3D Tarot / Holo Fan Deck
                PinKeypadLayoutType.TAROT_FAN_CARD_DECK -> {
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    listOf(
                      listOf("1", "2", "3", "4", "5"),
                      listOf("6", "7", "8", "9", "0")
                    ).forEach { deckRow ->
                      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        deckRow.forEachIndexed { idx, d ->
                          val tilt = (idx - 2) * 5f
                          Box(
                            modifier = Modifier
                              .graphicsLayer { rotationZ = tilt }
                              .size(width = 16.dp, height = 24.dp)
                              .clip(RoundedCornerShape(4.dp))
                              .background(
                                Brush.verticalGradient(
                                  listOf(primary.copy(alpha = 0.45f), Color(0xFF0F172A), secondary.copy(alpha = 0.4f))
                                )
                              )
                              .border(0.8.dp, primary, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text(d, fontSize = 6.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                          }
                        }
                      }
                    }
                  }
                }

                // 00B. Mini 3D Crystal Piano Octave Keys
                PinKeypadLayoutType.PIANO_OCTAVE_CRYSTAL_KEYS -> {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(7.dp))
                      .background(Color(0xFF090D18))
                      .border(0.8.dp, primary.copy(alpha = 0.7f), RoundedCornerShape(7.dp))
                      .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                      listOf("8", "9", "0").forEach { sKey ->
                        Box(
                          modifier = Modifier
                            .size(width = 18.dp, height = 16.dp)
                            .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(Color(0xFF1E293B))
                            .border(0.7.dp, secondary, RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)),
                          contentAlignment = Alignment.Center
                        ) {
                          Text(sKey, fontSize = 5.8.sp, fontWeight = FontWeight.Bold, color = primary)
                        }
                      }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                      listOf("1", "2", "3", "4", "5", "6", "7").forEach { wKey ->
                        Box(
                          modifier = Modifier
                            .size(width = 11.dp, height = 26.dp)
                            .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(
                              Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), primary.copy(alpha = 0.45f)))
                            )
                            .border(0.6.dp, Color.White, RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)),
                          contentAlignment = Alignment.BottomCenter
                        ) {
                          Text(wKey, fontSize = 5.5.sp, fontWeight = FontWeight.Black, color = Color(0xFF090D16))
                        }
                      }
                    }
                  }
                }

                // 00C. Mini 3D Swiss Chronograph 3-Subdials
                PinKeypadLayoutType.SWISS_CHRONO_3_SUBDIALS -> {
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      listOf("1•2•3", "4•5•6").forEach { subText ->
                        Box(
                          modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111622))
                            .border(1.dp, primary, CircleShape),
                          contentAlignment = Alignment.Center
                        ) {
                          Text(subText, fontSize = 5.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                      }
                    }
                    Box(
                      modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF111622))
                        .border(1.1.dp, secondary, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Text("7•8•9•0", fontSize = 5.2.sp, fontWeight = FontWeight.ExtraBold, color = primary)
                    }
                  }
                }

                // 00D. Mini 3D Supercar Carbon Steering Wheel Cockpit
                PinKeypadLayoutType.SUPERCAR_STEERING_COCKPIT -> {
                  Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      drawCircle(Color(0xFF151922), radius = 38.dp.toPx(), style = Stroke(width = 6.dp.toPx()))
                      drawCircle(primary, radius = 41.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
                      drawCircle(secondary, radius = 14.dp.toPx())
                    }
                    Text("V12", fontSize = 6.sp, fontWeight = FontWeight.Black, color = Color.White)
                  }
                }

                // 00E. Mini 3D Sliding Steel Vault Bolts / Knife Breakers
                PinKeypadLayoutType.SLIDING_VAULT_BOLT_RAILS -> {
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                  ) {
                    listOf(
                      Pair("1", "2"),
                      Pair("3", "4"),
                      Pair("5", "6"),
                      Pair("7", "8"),
                      Pair("9", "0")
                    ).forEach { (l, r) ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                      ) {
                        listOf(l, r).forEach { d ->
                          Box(
                            modifier = Modifier
                              .weight(1f)
                              .height(11.dp)
                              .clip(RoundedCornerShape(3.dp))
                              .background(Color(0xFF171E2B))
                              .border(0.6.dp, primary.copy(alpha = 0.8f), RoundedCornerShape(3.dp)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text("══ $d ══", fontSize = 5.sp, fontWeight = FontWeight.Black, color = Color.White)
                          }
                        }
                      }
                    }
                  }
                }

                // 0A. Mini 3-Ring Concentric Brushed-Steel Combination Safe Dial (Matches User's Screenshot)
                PinKeypadLayoutType.CONCENTRIC_3_RING_SAFE_DIAL -> {
                  Box(
                    modifier = Modifier.size(98.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      val cx = size.width / 2f
                      val cy = size.height / 2f
                      val rMax = size.minDimension * 0.46f
                      // 3 Concentric Brushed-Metal Safe Rings
                      listOf(rMax, rMax * 0.74f, rMax * 0.50f).forEachIndexed { idx, rad ->
                        drawCircle(
                          brush = Brush.sweepGradient(
                            listOf(
                              Color(0xFF141619),
                              Color(0xFF6B7280),
                              Color(0xFF181A1E),
                              Color(0xFF525866),
                              Color(0xFF141619)
                            )
                          ),
                          radius = rad,
                          center = Offset(cx, cy)
                        )
                        drawCircle(
                          color = if (idx == 0) primary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.4f),
                          radius = rad,
                          center = Offset(cx, cy),
                          style = Stroke(width = 1.dp.toPx())
                        )
                      }
                      // 12 o'clock Vertical Silver Pill Alignment Window [8/5/2]
                      val pillW = 14.dp.toPx()
                      val pillH = 30.dp.toPx()
                      drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(cx - pillW / 2f, cy - rMax + 1.dp.toPx()),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillW / 2f),
                        style = Stroke(width = 1.6.dp.toPx())
                      )
                      // Center 3D White-Chrome Spherical Knob
                      drawCircle(
                        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFD1D5DB), Color(0xFF6B7280))),
                        radius = rMax * 0.27f,
                        center = Offset(cx, cy)
                      )
                    }
                    // Stacked [8 / 5 / 2] digits inside the 12 o'clock pill
                    Column(
                      modifier = Modifier.offset(y = (-26).dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      listOf("8", "5", "2").forEach { d ->
                        Text(
                          text = d,
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 5.5.sp, fontWeight = FontWeight.Bold),
                          color = Color.White,
                          lineHeight = 6.sp
                        )
                      }
                    }
                    // Center Padlock Symbol
                    Text(
                      text = "🔒",
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                      color = Color.Black
                    )
                    // Bottom-right mini Brushed-Steel "Cancel" badge
                    Box(
                      modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF282C33))
                        .border(0.7.dp, Color(0xFF9CA3AF), RoundedCornerShape(3.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                      Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 5.sp, fontWeight = FontWeight.Bold),
                        color = primary
                      )
                    }
                  }
                }

                // 0B. Mini 3D Horizontal Barrel Tumbler Roller Wheels
                PinKeypadLayoutType.HORIZONTAL_BARREL_TUMBLER_WHEELS -> {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(7.dp))
                      .background(Color(0xFF171A20))
                      .border(0.9.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                      .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    listOf(
                      listOf("1", "2", "3", "4", "5"),
                      listOf("6", "7", "8", "9", "0")
                    ).forEach { rBarrels ->
                      Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                        rBarrels.forEach { d ->
                          Box(
                            modifier = Modifier
                              .size(width = 16.dp, height = 22.dp)
                              .clip(RoundedCornerShape(3.dp))
                              .background(
                                Brush.verticalGradient(
                                  listOf(Color(0xFF090B0E), Color(0xFF4B5563), Color(0xFF090B0E))
                                )
                              )
                              .border(0.7.dp, primary, RoundedCornerShape(3.dp)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text(d, fontSize = 6.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                          }
                        }
                      }
                    }
                  }
                }

                // 0C. Mini 3D Perforated Rotary Finger-Hole Safe Wheel
                PinKeypadLayoutType.CLASSIC_ROTARY_TELEPHONE_WHEEL -> {
                  Box(
                    modifier = Modifier.size(94.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      drawCircle(Color(0xFF1F242D), radius = 38.dp.toPx())
                      drawCircle(primary, radius = 38.dp.toPx(), style = Stroke(width = 1.4.dp.toPx()))
                    }
                    val digits = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
                    digits.forEachIndexed { idx, d ->
                      val ang = (idx * 32.0 - 110.0) * (PI / 180.0)
                      val rad = 30.dp
                      Box(
                        modifier = Modifier
                          .offset(x = (cos(ang) * rad.value).dp, y = (sin(ang) * rad.value).dp)
                          .size(14.dp)
                          .clip(CircleShape)
                          .background(Color(0xFF0F172A))
                          .border(0.9.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Text(d, fontSize = 5.8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                      }
                    }
                  }
                }

                // 0D. Mini 3D Simplex Mechanical Push-Button Chamber
                PinKeypadLayoutType.SIMPLEX_PUSH_BUTTON_CHAMBER -> {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth(0.9f)
                      .clip(RoundedCornerShape(7.dp))
                      .background(Color(0xFF1C2026))
                      .border(0.9.dp, primary, RoundedCornerShape(7.dp))
                      .padding(horizontal = 6.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                      listOf("1", "2", "3", "4", "5").forEach { d ->
                        Text("[$d]", fontSize = 5.8.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                      }
                    }
                    Box(
                      modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color.White, primary)))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                      listOf("6", "7", "8", "9", "0").forEach { d ->
                        Text("[$d]", fontSize = 5.8.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                      }
                    }
                  }
                }

                // 1. Mini 360-Degree Circular Orbital Wheel Keypad Preview
                PinKeypadLayoutType.ORBITAL_WHEEL_360 -> {
                  Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                      drawCircle(primary.copy(alpha = 0.45f), radius = 38.dp.toPx(), style = Stroke(width = 1.2.dp.toPx()))
                      drawCircle(secondary.copy(alpha = 0.35f), radius = 18.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
                    }
                    val digits = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
                    digits.forEachIndexed { idx, d ->
                      val ang = (idx * 36.0 - 90.0) * (PI / 180.0)
                      val rad = 36.dp
                      Box(
                        modifier = Modifier
                          .offset(
                            x = (cos(ang) * rad.value).dp,
                            y = (sin(ang) * rad.value).dp
                          )
                          .size(16.dp)
                          .clip(CircleShape)
                          .background(Color(0xFF0D1B3E))
                          .border(0.9.dp, if (idx % 2 == 0) primary else secondary, CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Text(
                          text = d,
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
                          color = Color.White
                        )
                      }
                    }
                    Box(
                      modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(primary, secondary)))
                        .border(1.dp, Color.White, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = "✓",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, fontWeight = FontWeight.Black),
                        color = Color.White
                      )
                    }
                  }
                }

                // 2. Mini 2x5 Panoramic Horizontal Matrix Preview
                PinKeypadLayoutType.PANORAMIC_2X5 -> {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color(0xFF0A122C).copy(alpha = 0.8f))
                      .border(0.9.dp, primary.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                      .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    listOf(
                      listOf("1", "2", "3", "4", "5"),
                      listOf("6", "7", "8", "9", "0")
                    ).forEach { row5 ->
                      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        row5.forEachIndexed { cIdx, d ->
                          Box(
                            modifier = Modifier
                              .size(width = 16.dp, height = 19.dp)
                              .clip(RoundedCornerShape(4.dp))
                              .background(primary.copy(alpha = 0.22f))
                              .border(0.8.dp, if (cIdx % 2 == 0) primary else secondary, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text(
                              text = d,
                              style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
                              color = Color.White
                            )
                          }
                        }
                      }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Box(
                        modifier = Modifier
                          .size(width = 40.dp, height = 16.dp)
                          .clip(RoundedCornerShape(50))
                          .background(Color(0xFF162448))
                          .border(0.8.dp, primary, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("⌫", fontSize = 6.5.sp, color = Color.White)
                      }
                      Box(
                        modifier = Modifier
                          .size(width = 40.dp, height = 16.dp)
                          .clip(RoundedCornerShape(50))
                          .background(Brush.horizontalGradient(listOf(primary, secondary)))
                          .border(0.8.dp, Color.White, RoundedCornerShape(50)),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("✓", fontSize = 6.5.sp, color = Color.White)
                      }
                    }
                  }
                }

                // 3. Mini Split Dual-Wing Cockpit UI Preview
                PinKeypadLayoutType.SPLIT_DUAL_WINGS -> {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(
                      modifier = Modifier
                        .clip(CutCornerShape(5.dp))
                        .background(Color(0xFF0B1532))
                        .border(0.8.dp, primary, CutCornerShape(5.dp))
                        .padding(3.dp),
                      verticalArrangement = Arrangement.spacedBy(2.5.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      listOf("1 2", "3 4", "  5  ").forEach { txt ->
                        Text(
                          text = txt,
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
                          color = Color.White
                        )
                      }
                    }
                    Column(
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      Box(
                        modifier = Modifier
                          .size(16.dp)
                          .clip(CircleShape)
                          .background(Color(0xFF14224A))
                          .border(0.8.dp, primary, CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("⌫", fontSize = 6.sp, color = Color.White)
                      }
                      Box(
                        modifier = Modifier
                          .size(16.dp)
                          .clip(CircleShape)
                          .background(Brush.linearGradient(listOf(primary, secondary)))
                          .border(0.8.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("✓", fontSize = 6.sp, color = Color.White)
                      }
                    }
                    Column(
                      modifier = Modifier
                        .clip(CutCornerShape(5.dp))
                        .background(Color(0xFF0B1532))
                        .border(0.8.dp, secondary, CutCornerShape(5.dp))
                        .padding(3.dp),
                      verticalArrangement = Arrangement.spacedBy(2.5.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      listOf("6 7", "8 9", "  0  ").forEach { txt ->
                        Text(
                          text = txt,
                          style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp, fontWeight = FontWeight.Bold),
                          color = Color.White
                        )
                      }
                    }
                  }
                }

                // 4. Mini Pyramid Delta Tiered Keypad Preview
                PinKeypadLayoutType.PYRAMID_DELTA_TIERED -> {
                  Column(
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    listOf(
                      listOf("1"),
                      listOf("2", "3"),
                      listOf("4", "5", "6"),
                      listOf("⌫", "7", "8", "0", "✓")
                    ).forEach { tier ->
                      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        tier.forEachIndexed { idx, d ->
                          Box(
                            modifier = Modifier
                              .size(width = 16.dp, height = 16.dp)
                              .clip(CutCornerShape(percent = 35))
                              .background(if (d == "✓") secondary else primary.copy(alpha = 0.25f))
                              .border(0.8.dp, if (idx % 2 == 0) primary else secondary, CutCornerShape(percent = 35)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text(d, fontSize = 6.sp, fontWeight = FontWeight.Bold, color = Color.White)
                          }
                        }
                      }
                    }
                  }
                }

                // 5. Mini Diamond Rhombus Cross Preview (1 - 2,3 - 4,5,6,7 - 8,9 - 0)
                PinKeypadLayoutType.DIAMOND_RHOMBUS_CROSS -> {
                  Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    listOf(
                      listOf("1"),
                      listOf("2", "3"),
                      listOf("4", "5", "6", "7"),
                      listOf("⌫", "8", "0", "✓")
                    ).forEach { rowD ->
                      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        rowD.forEachIndexed { idx, d ->
                          Box(
                            modifier = Modifier
                              .size(15.dp)
                              .clip(CutCornerShape(percent = 50))
                              .background(if (d == "✓") secondary else primary.copy(alpha = 0.28f))
                              .border(0.8.dp, if (idx % 2 == 0) primary else secondary, CutCornerShape(percent = 50)),
                            contentAlignment = Alignment.Center
                          ) {
                            Text(d, fontSize = 5.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                          }
                        }
                      }
                    }
                  }
                }

                // 6. Mini Vertical Twin-Pillar Towers Preview
                PinKeypadLayoutType.VERTICAL_TWIN_TOWERS -> {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(
                      modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF0A142E))
                        .border(0.8.dp, primary, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                      verticalArrangement = Arrangement.spacedBy(1.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      listOf("1", "2", "3", "4", "5").forEach { d ->
                        Text(d, fontSize = 6.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                      }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Box(
                        modifier = Modifier
                          .size(16.dp)
                          .clip(RoundedCornerShape(4.dp))
                          .background(Color(0xFF14224A))
                          .border(0.8.dp, primary, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("⌫", fontSize = 6.sp, color = Color.White)
                      }
                      Box(
                        modifier = Modifier
                          .size(16.dp)
                          .clip(RoundedCornerShape(4.dp))
                          .background(Brush.linearGradient(listOf(primary, secondary)))
                          .border(0.8.dp, Color.White, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                      ) {
                        Text("✓", fontSize = 6.sp, color = Color.White)
                      }
                    }
                    Column(
                      modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF0A142E))
                        .border(0.8.dp, secondary, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                      verticalArrangement = Arrangement.spacedBy(1.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      listOf("6", "7", "8", "9", "0").forEach { d ->
                        Text(d, fontSize = 6.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                      }
                    }
                  }
                }

                // 7. Recessed Safe Box, Crescent Arc, Hexagon Hive, Isometric Deck & Standard 3x4
                else -> {
                  val isCrescent = style.keypadLayoutType == PinKeypadLayoutType.CRESCENT_DEEP_ARC
                  val isHive = style.keypadLayoutType == PinKeypadLayoutType.HEXAGON_HIVE_CLUSTER
                  val isSafeBox = style.keypadLayoutType == PinKeypadLayoutType.SAFE_TERMINAL_BOX
                  Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                      .fillMaxWidth()
                      .then(
                        if (isSafeBox) {
                          Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFF0A101D))
                            .border(1.dp, primary.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                            .padding(vertical = 3.dp)
                        } else {
                          Modifier
                        }
                      )
                  ) {
                    val rows = listOf(
                      listOf("1", "2", "3"),
                      listOf("4", "5", "6"),
                      listOf("7", "8", "9"),
                      listOf("⌫", "0", "✓")
                    )
                    rows.forEach { rDigits ->
                      Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        rDigits.forEachIndexed { colIdx, d ->
                          val yOff = when {
                            isCrescent -> if (colIdx == 1) 2.dp else (-2).dp
                            isHive -> if (colIdx == 1) (-3).dp else 1.dp
                            else -> 0.dp
                          }
                          Box(modifier = Modifier.offset(y = yOff)) {
                            Mini3DKeyCap(
                              digit = d,
                              colIdx = colIdx,
                              style = style,
                              keyShape = keyShape,
                              primary = primary,
                              secondary = secondary
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(5.dp))

    // 3. Short Description Subtitle
    Text(
      text = style.description,
      style = MaterialTheme.typography.bodySmall.copy(
        fontSize = 9.5.sp,
        lineHeight = 12.sp
      ),
      color = if (isSelected || isActiveForTarget) Color.White else Color(0xFF93C5FD),
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 4.dp)
    )
  }
}

@Composable
private fun Mini3DKeyCap(
  digit: String,
  colIdx: Int,
  style: Pin3DStyle,
  keyShape: androidx.compose.ui.graphics.Shape,
  primary: Color,
  secondary: Color
) {
  val isCheckKey = digit == "✓"
  val isBackKey = digit == "⌫"
  val effectiveShape = if (style == Pin3DStyle.SPATIAL_DEPTH_3D && (isCheckKey || isBackKey)) {
    CircleShape
  } else {
    keyShape
  }

  val keyWidth = if (effectiveShape == CircleShape) 22.dp else 27.dp
  val keyHeight = 20.dp

  val borderColor = when {
    isCheckKey -> Color.White.copy(alpha = 0.9f)
    style == Pin3DStyle.SPATIAL_DEPTH_3D || style == Pin3DStyle.CYBER_CORE_3D -> when (colIdx) {
      0 -> Color(0xFF00F0FF)
      1 -> Color(0xFFA855F7)
      else -> Color(0xFFFF2E93)
    }
    style == Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> Color(0xFFE2E8F0)
    style == Pin3DStyle.OBSIDIAN_LUXURY -> Color.White.copy(alpha = 0.85f)
    else -> when (colIdx) {
      0 -> primary
      1 -> Color(
        red = (primary.red + secondary.red) * 0.5f,
        green = (primary.green + secondary.green) * 0.5f,
        blue = (primary.blue + secondary.blue) * 0.5f,
        alpha = 1f
      )
      else -> secondary
    }
  }

  val keyBg = when {
    isCheckKey -> when (style) {
      Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
      Pin3DStyle.AURORA_GRADIENT_3D,
      Pin3DStyle.SPATIAL_DEPTH_3D -> Brush.linearGradient(
        listOf(Color(0xFF00F0FF), Color(0xFF2563EB))
      )
      else -> Brush.linearGradient(
        listOf(primary, secondary)
      )
    }
    style == Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> Brush.linearGradient(
      listOf(Color(0xFF334155), Color(0xFF0F172A), Color(0xFF1E293B))
    )
    style == Pin3DStyle.OBSIDIAN_LUXURY -> Brush.linearGradient(
      listOf(
        Color(0xFF00E5FF).copy(alpha = 0.65f),
        Color(0xFF3B82F6).copy(alpha = 0.55f),
        Color(0xFFEC4899).copy(alpha = 0.65f),
        Color(0xFFF59E0B).copy(alpha = 0.55f)
      )
    )
    style == Pin3DStyle.CYBER_CORE_3D -> when (colIdx) {
      0 -> Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFF2563EB)))
      1 -> Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF7C3AED)))
      else -> Brush.horizontalGradient(listOf(Color(0xFF9333EA), Color(0xFFEC4899)))
    }
    style == Pin3DStyle.FLOATING_ORB_3D || style == Pin3DStyle.GHOST_MINIMAL_LINE -> Brush.verticalGradient(
      listOf(Color(0xFF040818).copy(alpha = 0.35f), Color(0xFF040818).copy(alpha = 0.35f))
    )
    style == Pin3DStyle.CRYSTAL_DIAMOND_3D -> Brush.radialGradient(
      listOf(Color.White.copy(alpha = 0.45f), Color(0xFF1E3A8A).copy(alpha = 0.7f), Color(0xFF091232))
    )
    style.category == PinStyleCategory.LUXURY_MATERIALS -> Brush.linearGradient(
      listOf(primary.copy(alpha = 0.38f), Color(0xFF0E1420), secondary.copy(alpha = 0.28f))
    )
    style.category == PinStyleCategory.MECHANICAL_VAULTS -> Brush.radialGradient(
      listOf(primary.copy(alpha = 0.36f), Color(0xFF121826), Color(0xFF070A12))
    )
    style.category == PinStyleCategory.COSMIC_CELESTIAL -> Brush.radialGradient(
      listOf(primary.copy(alpha = 0.42f), secondary.copy(alpha = 0.24f), Color(0xFF060918))
    )
    else -> Brush.verticalGradient(
      listOf(
        borderColor.copy(alpha = 0.30f),
        Color(0xFF0A122E).copy(alpha = 0.92f)
      )
    )
  }

  Box(
    modifier = Modifier
      .size(width = keyWidth, height = keyHeight)
      .clip(effectiveShape)
      .background(keyBg)
      .border(
        width = if (style == Pin3DStyle.SPATIAL_DEPTH_3D) 1.4.dp else 1.dp,
        color = borderColor.copy(alpha = 0.9f),
        shape = effectiveShape
      ),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = digit,
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 8.sp,
        fontWeight = FontWeight.ExtraBold
      ),
      color = Color.White
    )
  }
}
