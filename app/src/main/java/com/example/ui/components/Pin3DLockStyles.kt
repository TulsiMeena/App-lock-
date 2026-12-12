package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.rememberAppSoundPlayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PinStyleCategory(
  val id: String,
  val categoryNumber: Int,
  val shortLabel: String,
  val fullTitle: String,
  val hindiSubtitle: String,
  val accentColorHex: Long
) {
  SIGNATURE_REFERENCE(
    id = "SIGNATURE_10",
    categoryNumber = 0,
    shortLabel = "Signature (10)",
    fullTitle = "Signature Reference 10 Styles",
    hindiSubtitle = "प्रीमियम रेफरेंस 10 स्टाइल्स",
    accentColorHex = 0xFF00E5FF
  ),
  GEOMETRY_LAYOUTS(
    id = "CAT_1_GEOMETRY",
    categoryNumber = 1,
    shortLabel = "1. Geometry (10)",
    fullTitle = "Category 1: Unique Geometries & Keypad Layouts",
    hindiSubtitle = "यूनिक कीपैड आकार और आर्किटेक्चरल लेआउट (10 Advance Styles)",
    accentColorHex = 0xFF38BDF8
  ),
  LUXURY_MATERIALS(
    id = "CAT_2_LUXURY",
    categoryNumber = 2,
    shortLabel = "2. Luxury Materials (10)",
    fullTitle = "Category 2: Hyper-Realistic Luxury & Industrial Materials",
    hindiSubtitle = "रियलिस्टिक लक्ज़री ग्लास, कार्बन और मेटल मटेरियल्स (10 Advance Styles)",
    accentColorHex = 0xFFFB7185
  ),
  CYBER_SCIFI_REACTORS(
    id = "CAT_3_CYBER",
    categoryNumber = 3,
    shortLabel = "3. Cyber & Sci-Fi (10)",
    fullTitle = "Category 3: Cyberpunk, Sci-Fi & Energy Reactors",
    hindiSubtitle = "साइबरपंक HUD, साई-फाई और प्लाज्मा एनर्जी रिएक्टर (10 Advance Styles)",
    accentColorHex = 0xFF00FF66
  ),
  NEON_LASER_HOLO(
    id = "CAT_4_NEON",
    categoryNumber = 4,
    shortLabel = "4. Neon & Laser (10)",
    fullTitle = "Category 4: Neon, Laser & Holographic Lighting",
    hindiSubtitle = "नियॉन, लेज़र वायरफ्रेम और होलोग्राफिक प्रिज्म (10 Advance Styles)",
    accentColorHex = 0xFFD946EF
  ),
  COSMIC_CELESTIAL(
    id = "CAT_5_COSMIC",
    categoryNumber = 5,
    shortLabel = "5. Cosmic Space (10)",
    fullTitle = "Category 5: Cosmic, Astral & Celestial Dimensions",
    hindiSubtitle = "अंतरिक्ष, नेबुला गैलेक्सी, ब्लैक होल और सोलर स्टाइल्स (10 Advance Styles)",
    accentColorHex = 0xFFC084FC
  ),
  MECHANICAL_VAULTS(
    id = "CAT_6_MECHANICAL",
    categoryNumber = 6,
    shortLabel = "6. Mechanical Vaults (10)",
    fullTitle = "Category 6: Mechanical, Tactile & Heavy Safe-Vault Systems",
    hindiSubtitle = "असली मैकेनिकल गियर्स, बैंक तिजोरी और हाइड्रोलिक लॉक (10 Advance Styles)",
    accentColorHex = 0xFFD4AF37
  ),
  ARCHITECTURAL_3D_MODELS(
    id = "CAT_7_3D_ARCHITECTURES",
    categoryNumber = 7,
    shortLabel = "7. 3D Models & UI (10)",
    fullTitle = "Category 7: 3D Models, Multi-Layout UI & Custom Architectures",
    hindiSubtitle = "पूरी तरह अलग UI लेआउट्स, 3D मॉडल्स, डिजिटल स्क्रीन और बैकग्राउंड (10 Styles)",
    accentColorHex = 0xFF00F5D4
  ),
  FUTURISTIC_HARDWARE_CONSOLES(
    id = "CAT_8_3D_CONSOLES",
    categoryNumber = 8,
    shortLabel = "8. 3D Consoles & Tech (10)",
    fullTitle = "Category 8: 3D Hardware Consoles, Nixie Tubes & Mecha Decks",
    hindiSubtitle = "3D निक्सी ट्यूब, साइबर कटाना, टूरबिलॉन वॉच, टेस्ला कॉइल और ट्विन-टावर UI (10 Styles)",
    accentColorHex = 0xFFFF9E00
  ),
  BIOMECH_HYPER_VAULTS(
    id = "CAT_9_HYPER_VAULTS",
    categoryNumber = 9,
    shortLabel = "9. Hyper 3D Vaults (10)",
    fullTitle = "Category 9: Hyper-Realistic 3D Reactors, Turbines & Omega Vaults",
    hindiSubtitle = "3D जेट टरबाइन, हाइड्रोलिक क्लॉ, ड्रैगन कोर, एस्ट्रोलैब और ओमेगा 100 वॉल्ट (10 Styles)",
    accentColorHex = 0xFF38BDF8
  ),
  REALISTIC_SAFE_DIALS_AND_MECHANISMS(
    id = "CAT_10_SAFE_DIALS",
    categoryNumber = 10,
    shortLabel = "10. Safe Dials & Locks (10)",
    fullTitle = "Category 10: Realistic 3D Safe Dials, 3-Ring Combos & Mechanical Locks",
    hindiSubtitle = "असली 3-रिंग ब्रश्ड स्टील सेफ डायल, बैरल टम्बलर, रोटरी व्हील और पुश-पिन लॉक (10 Styles)",
    accentColorHex = 0xFF84CC16
  ),
  HOLO_SPATIAL_AND_COCKPIT_UI(
    id = "CAT_11_SPATIAL_COCKPIT",
    categoryNumber = 11,
    shortLabel = "11. Spatial & Cockpit (10)",
    fullTitle = "Category 11: Spatial Glass, Tarot Decks, Piano Octaves & Supercar Cockpits",
    hindiSubtitle = "3D टैरो कार्ड डेक, क्रिस्टल पियानो कीज़, सुपरकार स्टीयरिंग व्हील और जेट वाइज़र UI (10 Styles)",
    accentColorHex = 0xFF00F0FF
  ),
  HOROLOGY_VAULT_AND_ARTIFACTS_3D(
    id = "CAT_12_HOROLOGY_ARTIFACTS",
    categoryNumber = 12,
    shortLabel = "12. Horology & Artifacts (10)",
    fullTitle = "Category 12: 3D Horology Sub-Dials, Sliding Vault Bolts & Royal Artifacts",
    hindiSubtitle = "स्विस 3-सबडायल घड़ी, स्लाइडिंग वॉल्ट बोल्ट्स, टाइपराइटर, कटाना और रॉयल क्राउन (10 Styles)",
    accentColorHex = 0xFFF59E0B
  ),
  REFERENCE_ROTARY_AND_GEAR_LOCKS(
    id = "CAT_13_REF_ROTARY_10",
    categoryNumber = 13,
    shortLabel = "★ Ref Rotary 10",
    fullTitle = "Reference Image: 10 Rotary, Gear & Reactor Locks",
    hindiSubtitle = "रेफरेंस इमेज के 10 रोटरी डायल, इंटरलॉकिंग गियर, प्लाज्मा रिएक्टर और आइरिस एपर्चर लॉक",
    accentColorHex = 0xFFF59E0B
  ),
  COSMIC_ELEMENTAL_LIVE_BG_LOCKS(
    id = "CAT_14_LIVE_COSMIC_ELEMENTAL",
    categoryNumber = 14,
    shortLabel = "★ Live BG: Cosmic (10)",
    fullTitle = "Category 14: Live 60fps Cosmic, Elemental & Quantum Shader Locks",
    hindiSubtitle = "लाइव ब्लैक होल, अरोरा लाइट्स, फेरोफ्लुइड, साइबर रेन, ज्वालामुखी लावा और 3D DNA बैकग्राउंड एनिमेशन (10 Styles)",
    accentColorHex = 0xFF38BDF8
  ),
  CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS(
    id = "CAT_15_LIVE_KINETIC_PORTALS",
    categoryNumber = 15,
    shortLabel = "★ Live BG: Portals (10)",
    fullTitle = "Category 15: Live 60fps Portals, Horology & Kinetic Mecha Locks",
    hindiSubtitle = "लाइव लेज़र कॉरिडोर, सिंथवेव ग्रिड, टूरबिलॉन गियर्स, स्टीम पिस्टन, मंडला पोर्टल और स्टारगेट वर्महोल (10 Styles)",
    accentColorHex = 0xFFA855F7
  ),
  PRO_DEVELOPER_AND_TERMINAL_UI(
    id = "CAT_16_PRO_DEV_TERMINAL",
    categoryNumber = 16,
    shortLabel = "★ Pro Dev & IDE (10)",
    fullTitle = "Category 16: Professional Developer, IDE, Terminal & Zero-Trust UI",
    hindiSubtitle = "प्रोफेशनल डेवलपर IDE, GitHub Dark, Linux Sudo CLI, VS Code, Vercel Geist और Stripe Fintech UI (10 Styles)",
    accentColorHex = 0xFF38BDF8
  ),
  FLAGSHIP_OS_AND_SWISS_MINIMAL_UI(
    id = "CAT_17_FLAGSHIP_OS_MINIMAL",
    categoryNumber = 17,
    shortLabel = "★ Pro Flagship UI (10)",
    fullTitle = "Category 17: Flagship OS, Swiss Grid, Nothing Dot-Matrix & Braun Minimal UI",
    hindiSubtitle = "फ्लैगशिप OS, Nothing Dot-Matrix, Material You, iOS Frosted, Braun Industrial और Swiss Grid UI (10 Styles)",
    accentColorHex = 0xFF10B981
  ),
  CARTOON_TOON_AND_COMIC_UI(
    id = "CAT_18_CARTOON_TOON",
    categoryNumber = 18,
    shortLabel = "★ Cartoon & Toon (10)",
    fullTitle = "Category 18: Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit Arcade & Toon Mascot Locks",
    hindiSubtitle = "कार्टून कॉमिक पॉप-आर्ट, कवाई कैट पॉ, 8-बिट पिक्सेल आर्केड, 1930s विंटेज टून, मॉन्स्टर मंच और UFO लॉक (10 Styles)",
    accentColorHex = 0xFFFACC15
  );

  companion object {
    val sixAdvancedCategories: List<PinStyleCategory> = listOf(
      CARTOON_TOON_AND_COMIC_UI,
      PRO_DEVELOPER_AND_TERMINAL_UI,
      FLAGSHIP_OS_AND_SWISS_MINIMAL_UI,
      COSMIC_ELEMENTAL_LIVE_BG_LOCKS,
      CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS,
      REFERENCE_ROTARY_AND_GEAR_LOCKS,
      GEOMETRY_LAYOUTS,
      LUXURY_MATERIALS,
      CYBER_SCIFI_REACTORS,
      NEON_LASER_HOLO,
      COSMIC_CELESTIAL,
      MECHANICAL_VAULTS,
      ARCHITECTURAL_3D_MODELS,
      FUTURISTIC_HARDWARE_CONSOLES,
      BIOMECH_HYPER_VAULTS,
      REALISTIC_SAFE_DIALS_AND_MECHANISMS,
      HOLO_SPATIAL_AND_COCKPIT_UI,
      HOROLOGY_VAULT_AND_ARTIFACTS_3D
    )
  }
}

enum class Pin3DStyle(
  val id: Int,
  val codeNumber: String,
  val storageKey: String,
  val title: String,
  val studioCardLabel: String,
  val hindiSubtitle: String,
  val description: String,
  val badge: String,
  val accentColorHex: Long,
  val secondaryAccentHex: Long = accentColorHex,
  val isImageStudioSeries: Boolean = true,
  val isLightSurface: Boolean = false,
  val category: PinStyleCategory = PinStyleCategory.SIGNATURE_REFERENCE
) {
  // =========================================================================
  // SIGNATURE REFERENCE 10 SERIES (Original 10 Reference Styles Preserved)
  // =========================================================================
  NEON_GLASS_3D(
    id = 1,
    codeNumber = "01",
    storageKey = "NEON_GLASS_3D",
    title = "1. Glass Neon Style",
    studioCardLabel = "1. Glass Neon Style",
    hindiSubtitle = "ग्लास नियॉन स्टाइल (Cyan-Violet Glow)",
    description = "Circular frosted dark-navy glass keys with glowing cyan-to-violet neon rings and specular glass arcs.",
    badge = "1. Glass Neon Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFD946EF,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  TITANIUM_METALLIC_3D(
    id = 2,
    codeNumber = "02",
    storageKey = "TITANIUM_METALLIC_3D",
    title = "2. Modern Square Style",
    studioCardLabel = "2. Modern Square Style",
    hindiSubtitle = "मॉडर्न स्क्वायर ग्लास स्टाइल",
    description = "Rounded-square dark frosted glass tiles with electric blue-cyan borders and soft inner glow.",
    badge = "2. Modern Square Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  LIQUID_GLASS_3D(
    id = 3,
    codeNumber = "03",
    storageKey = "LIQUID_GLASS_3D",
    title = "3. Premium Circle Style",
    studioCardLabel = "3. Premium Circle Style",
    hindiSubtitle = "प्रीमियम सर्कल हैलो स्टाइल",
    description = "Orbital halo shield with double-rimmed 3D glossy circle keys and cyan-magenta edge lighting.",
    badge = "3. Premium Circle Style",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  HOLOGRAPHIC_PRISM_3D(
    id = 4,
    codeNumber = "04",
    storageKey = "HOLOGRAPHIC_PRISM_3D",
    title = "4. Metallic Style",
    studioCardLabel = "4. Metallic Style",
    hindiSubtitle = "मेटैलिक आर्मर हेक्सागोन स्टाइल",
    description = "Armored hexagonal brushed gunmetal-titanium 3D keys with chrome bevels and neon accents.",
    badge = "4. Metallic Style",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  OBSIDIAN_LUXURY(
    id = 5,
    codeNumber = "05",
    storageKey = "OBSIDIAN_LUXURY",
    title = "5. Holographic Style",
    studioCardLabel = "5. Holographic Style",
    hindiSubtitle = "होलोग्राफिक क्रिस्टल प्रिज्म स्टाइल",
    description = "Iridescent prism-cut 3D keys shimmering with cyan, royal blue, magenta, and warm gold-rose light.",
    badge = "5. Holographic Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFFF4081,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  CRYSTAL_DIAMOND_3D(
    id = 6,
    codeNumber = "06",
    storageKey = "CRYSTAL_DIAMOND_3D",
    title = "6. Floating Style",
    studioCardLabel = "6. Floating Style",
    hindiSubtitle = "फ्लोटिंग 3D बबल ऑर्ब स्टाइल",
    description = "Levitating 3D glass bubble spheres surrounded by floating cosmic orbs and soft depth shadows.",
    badge = "6. Floating Style",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF8B5CF6,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  CYBER_CORE_3D(
    id = 7,
    codeNumber = "07",
    storageKey = "CYBER_CORE_3D",
    title = "7. Gradient Style",
    studioCardLabel = "7. Gradient Style",
    hindiSubtitle = "नियॉन ग्रेडिएंट पिल स्टाइल",
    description = "Vibrant 3D stadium pill keys transitioning across columns from electric cyan to royal blue and neon magenta.",
    badge = "7. Gradient Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  FLOATING_ORB_3D(
    id = 8,
    codeNumber = "08",
    storageKey = "FLOATING_ORB_3D",
    title = "8. Minimal Style",
    studioCardLabel = "8. Minimal Style",
    hindiSubtitle = "मिनिमल नियॉन रिंग स्टाइल",
    description = "Ultra-clean midnight void with razor-sharp neon circular outline rings and zero visual clutter.",
    badge = "8. Minimal Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFD946EF,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  AURORA_GRADIENT_3D(
    id = 9,
    codeNumber = "09",
    storageKey = "AURORA_GRADIENT_3D",
    title = "9. 3D Button Style",
    studioCardLabel = "9. 3D Button Style",
    hindiSubtitle = "डीप 3D बेवल बटन स्टाइल",
    description = "Deeply sculpted tactile 3D rectangular keycaps with raised bevels, thick plinths, and laser backdrops.",
    badge = "9. 3D Button Style",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),
  SPATIAL_DEPTH_3D(
    id = 10,
    codeNumber = "10",
    storageKey = "SPATIAL_DEPTH_3D",
    title = "10. Neon Border Style",
    studioCardLabel = "10. Neon Border Style",
    hindiSubtitle = "नियॉन बॉर्डर ट्यूब स्टाइल",
    description = "High-contrast cyber-navy rounded-square keys framed by intense cyan, violet, and magenta neon tube borders.",
    badge = "10. Neon Border Style",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFFF2E93,
    isImageStudioSeries = true,
    isLightSurface = false,
    category = PinStyleCategory.SIGNATURE_REFERENCE
  ),

  // =========================================================================
  // CATEGORY 1: UNIQUE GEOMETRIES & KEYPAD LAYOUTS (10 Advance Styles)
  // =========================================================================
  ROTARY_VAULT_ORBITAL(
    id = 11,
    codeNumber = "G01",
    storageKey = "ROTARY_VAULT_ORBITAL",
    title = "Rotary Vault Orbital",
    studioCardLabel = "G01. Rotary Orbital",
    hindiSubtitle = "ऑर्बिटल रोटरी डायल ज्योमेट्री",
    description = "Circular orbital dial ring keys with 12 micro-graduation tick marks, brushed steel-blue rings, and golden orbital axes.",
    badge = "GEOMETRY 01",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  HONEYCOMB_ARMOR(
    id = 12,
    codeNumber = "G02",
    storageKey = "HONEYCOMB_ARMOR",
    title = "Interlocking Honeycomb",
    studioCardLabel = "G02. Honeycomb Hex",
    hindiSubtitle = "इंटरलॉकिंग हेक्सागोन कवच कीपैड",
    description = "Interlocking 3D hexagonal nano-armor plates with beveled metallic edges and golden shockwave ripples across the shield.",
    badge = "GEOMETRY 02",
    accentColorHex = 0xFFFFCA28,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  OCTAGON_PRISM_BEVEL(
    id = 13,
    codeNumber = "G03",
    storageKey = "OCTAGON_PRISM_BEVEL",
    title = "Octagon Prism Bevel",
    studioCardLabel = "G03. Octagon Prism",
    hindiSubtitle = "8-कोण प्रिज्म बेवल ज्योमेट्री",
    description = "8-sided faceted cut-corner octagon blocks with angled inner prism bevel lines that refract electric cyan and royal indigo light.",
    badge = "GEOMETRY 03",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  PILL_CAPSULE_FLOATING(
    id = 14,
    codeNumber = "G04",
    storageKey = "PILL_CAPSULE_FLOATING",
    title = "Stadium Dual-Pill",
    studioCardLabel = "G04. Stadium Dual-Pill",
    hindiSubtitle = "फ्लोटिंग स्टेडियम पिल कैप्सूल",
    description = "Horizontal stadium capsule keys floating in layered depth with split violet-to-pink gradient fills and glossy end-cap rims.",
    badge = "GEOMETRY 04",
    accentColorHex = 0xFF8B5CF6,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  TITANIUM_ARCADE_PAD(
    id = 15,
    codeNumber = "G05",
    storageKey = "TITANIUM_ARCADE_PAD",
    title = "Staggered Mechanical Pad",
    studioCardLabel = "G05. Staggered Keycap",
    hindiSubtitle = "स्टैगर्ड मैकेनिकल कीकैप लेआउट",
    description = "Physical concave mechanical keyboard switch keycaps with ergonomic row stagger, brushed titanium plinths, and cobalt underglow.",
    badge = "GEOMETRY 05",
    accentColorHex = 0xFF3B82F6,
    secondaryAccentHex = 0xFF64748B,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  DIAMOND_RHOMBUS_MATRIX(
    id = 16,
    codeNumber = "G06",
    storageKey = "DIAMOND_RHOMBUS_MATRIX",
    title = "Diamond Rhombus Matrix",
    studioCardLabel = "G06. Diamond Rhombus",
    hindiSubtitle = "डायमंड रोम्बस 45° ज्योमेट्री",
    description = "45-degree diamond-cut geometric crystal tiles featuring an internal laser rhombus frame and four glowing cardinal vertices.",
    badge = "GEOMETRY 06",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFE879F9,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  CURVED_ARC_HORIZON(
    id = 17,
    codeNumber = "G07",
    storageKey = "CURVED_ARC_HORIZON",
    title = "Curved Arc Horizon",
    studioCardLabel = "G07. Curved Arc Horizon",
    hindiSubtitle = "कर्व्ड पैनोरमिक आर्क लेआउट",
    description = "Panoramic curved cockpit arc keypad where columns follow a 3D parabolic horizon curve with sweeping sky-blue light ribbons.",
    badge = "GEOMETRY 07",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF818CF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  ASYMMETRICAL_CYBER_BLOCK(
    id = 18,
    codeNumber = "G08",
    storageKey = "ASYMMETRICAL_CYBER_BLOCK",
    title = "Asymmetrical Cyber Block",
    studioCardLabel = "G08. Asymmetric Block",
    hindiSubtitle = "असिमेट्रिकल नियो-ब्रूटलिस्ट ब्लॉक",
    description = "Neo-brutalist cyber blocks with opposing sharp chamfered and smooth curved corners, L-bracket callouts, and tactical accents.",
    badge = "GEOMETRY 08",
    accentColorHex = 0xFF22D3EE,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  SEGMENTED_CROSS_ARCADE(
    id = 19,
    codeNumber = "G09",
    storageKey = "SEGMENTED_CROSS_ARCADE",
    title = "Segmented Cross Arcade",
    studioCardLabel = "G09. Segmented D-Pad",
    hindiSubtitle = "4-पॉइंट क्रॉस आर्केड ज्योमेट्री",
    description = "Industrial 4-quadrant cross-segmented D-pad control keys with directional cardinal notches and a precision center ring.",
    badge = "GEOMETRY 09",
    accentColorHex = 0xFF60A5FA,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),
  CONCENTRIC_RING_NESTED(
    id = 20,
    codeNumber = "G10",
    storageKey = "CONCENTRIC_RING_NESTED",
    title = "Concentric Ring Nested",
    studioCardLabel = "G10. Concentric Rings",
    hindiSubtitle = "ट्रिपल कंसेंट्रिक रिंग ज्योमेट्री",
    description = "Nested triple-ring circular target keys with alternating cyan and magenta orbital rings converging on the central numeral.",
    badge = "GEOMETRY 10",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = true,
    category = PinStyleCategory.GEOMETRY_LAYOUTS
  ),

  // =========================================================================
  // CATEGORY 2: HYPER-REALISTIC LUXURY & INDUSTRIAL MATERIALS (10 Advance Styles)
  // =========================================================================
  OBSIDIAN_LUXURY_GLASS(
    id = 21,
    codeNumber = "L01",
    storageKey = "OBSIDIAN_LUXURY_GLASS",
    title = "Obsidian Jewel Glass",
    studioCardLabel = "L01. Obsidian Luxury",
    hindiSubtitle = "ऑब्सिडियन लक्ज़री ब्लैक जेम ग्लास",
    description = "Pitch-black glossy obsidian gemstone glass with diamond-cut bevels, diagonal mirror specular slash, and platinum chrome trim.",
    badge = "LUXURY 01",
    accentColorHex = 0xFFE2E8F0,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  ROSE_GOLD_CARBON(
    id = 22,
    codeNumber = "L02",
    storageKey = "ROSE_GOLD_CARBON",
    title = "Woven Carbon Supercar",
    studioCardLabel = "L02. Rose Gold Carbon",
    hindiSubtitle = "रोज़ गोल्ड और सुपरकार कार्बन फाइबर",
    description = "Ultra-luxury supercar aesthetic with 45-degree woven carbon-fiber faceplates, polished 18K rose-gold bezels, and warm glow.",
    badge = "LUXURY 02",
    accentColorHex = 0xFFFB7185,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  LIQUID_CHROME_DROPLET(
    id = 23,
    codeNumber = "L03",
    storageKey = "LIQUID_CHROME_DROPLET",
    title = "Liquid Mercury Droplet",
    studioCardLabel = "L03. Liquid Chrome",
    hindiSubtitle = "लिक्विड क्रोम मरकरी ड्रॉपलेट",
    description = "Molten liquid mercury spheres with dynamic chrome light reflections, liquid surface tension ovals, and sky-blue highlight arcs.",
    badge = "LUXURY 03",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  BRUSHED_DAMASCUS_STEEL(
    id = 24,
    codeNumber = "L04",
    storageKey = "BRUSHED_DAMASCUS_STEEL",
    title = "Forged Damascus Steel",
    studioCardLabel = "L04. Damascus Steel",
    hindiSubtitle = "दमिश्क स्टील फोर्ज्ड मेटल",
    description = "Woven wavy forged Damascus steel textured keys with CNC chamfered metallic rims and cold ice-blue edge illumination.",
    badge = "LUXURY 04",
    accentColorHex = 0xFF94A3B8,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  SMOKED_POLYCARBONATE_CLEAR(
    id = 25,
    codeNumber = "L05",
    storageKey = "SMOKED_POLYCARBONATE_CLEAR",
    title = "Smoked Polycarbonate",
    studioCardLabel = "L05. Smoked Clear PCB",
    hindiSubtitle = "ट्रांसपेरेंट स्मोक्ड पॉलीकार्बोनेट",
    description = "Nothing-inspired translucent smoked polycarbonate casing revealing intricate gold-cyan micro-circuit traces beneath the surface.",
    badge = "LUXURY 05",
    accentColorHex = 0xFFCBD5E1,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  BRUSHED_TITANIUM_ALLOY(
    id = 26,
    codeNumber = "L06",
    storageKey = "BRUSHED_TITANIUM_ALLOY",
    title = "Brushed Titanium Alloy",
    studioCardLabel = "L06. Brushed Titanium",
    hindiSubtitle = "एयरोस्पेस ब्रश्ड टाइटेनियम अलॉय",
    description = "Grade-5 aerospace matte brushed titanium with fine horizontal metal grain lines and precision diamond-chamfered corners.",
    badge = "LUXURY 06",
    accentColorHex = 0xFF94A3B8,
    secondaryAccentHex = 0xFF60A5FA,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  ROYAL_MARBLE_GOLD(
    id = 27,
    codeNumber = "L07",
    storageKey = "ROYAL_MARBLE_GOLD",
    title = "Royal Marble & 24K Gold",
    studioCardLabel = "L07. Marble & 24K Gold",
    hindiSubtitle = "रॉयल ब्लैक मार्बल और 24K गोल्ड",
    description = "Polished Italian Nero Marquina black stone tiles veined with natural 24K liquid gold seams and warm imperial borders.",
    badge = "LUXURY 07",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  STEALTH_MILITARY_MATTE(
    id = 28,
    codeNumber = "L08",
    storageKey = "STEALTH_MILITARY_MATTE",
    title = "Stealth Ceramic Matte",
    studioCardLabel = "L08. Stealth Military",
    hindiSubtitle = "टैक्टिकल मिलिट्री मैट सेरेमिक",
    description = "Industrial stealth carbon-ceramic armor plates with chamfered corners, tactical amber LED slits, and recessed surfaces.",
    badge = "LUXURY 08",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFFEF4444,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  FROSTED_AURORA_GLASS(
    id = 29,
    codeNumber = "L09",
    storageKey = "FROSTED_AURORA_GLASS",
    title = "Frosted Nordic Aurora",
    studioCardLabel = "L09. Frosted Aurora",
    hindiSubtitle = "फ्रॉस्टेड नॉर्डिक ऑरोरा ग्लास",
    description = "Smoked translucent Nordic frosted sea-glass keys drifting over soft boreal northern lights of teal, magenta, and ice cyan.",
    badge = "LUXURY 09",
    accentColorHex = 0xFF2DD4BF,
    secondaryAccentHex = 0xFFE879F9,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),
  CAST_IRON_INDUSTRIAL(
    id = 30,
    codeNumber = "L10",
    storageKey = "CAST_IRON_INDUSTRIAL",
    title = "Cast Iron Industrial Vault",
    studioCardLabel = "L10. Cast Iron Vault",
    hindiSubtitle = "हैवी कास्ट आयरन इंडस्ट्रियल वॉल्ट",
    description = "Heavy sand-cast textured gunmetal iron plates secured by four corner hex-head steel rivets and warm furnace-amber glow.",
    badge = "LUXURY 10",
    accentColorHex = 0xFFFB923C,
    secondaryAccentHex = 0xFF94A3B8,
    isImageStudioSeries = true,
    category = PinStyleCategory.LUXURY_MATERIALS
  ),

  // =========================================================================
  // CATEGORY 3: CYBERPUNK, SCI-FI & ENERGY REACTORS (10 Advance Styles)
  // =========================================================================
  CYBER_MATRIX_HUD(
    id = 31,
    codeNumber = "C01",
    storageKey = "CYBER_MATRIX_HUD",
    title = "Cyber Matrix HUD Terminal",
    studioCardLabel = "C01. Cyber Matrix HUD",
    hindiSubtitle = "साइबर मैट्रिक्स HUD टर्मिनल",
    description = "Futuristic digital matrix terminal with glowing emerald-cyan brackets, micro-circuitry, and sci-fi data stream telemetry.",
    badge = "CYBER 01",
    accentColorHex = 0xFF00FF66,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  PLASMA_CORE_REACTOR(
    id = 32,
    codeNumber = "C02",
    storageKey = "PLASMA_CORE_REACTOR",
    title = "Tokamak Plasma Reactor",
    studioCardLabel = "C02. Plasma Reactor",
    hindiSubtitle = "टोकामक प्लाज्मा फ्यूजन रिएक्टर",
    description = "Tokamak-inspired magnetic plasma fusion chamber with electric-blue circular containment coils and violet discharge arcs.",
    badge = "CYBER 02",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFF8B5CF6,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  QUANTUM_HEXAGON(
    id = 33,
    codeNumber = "C03",
    storageKey = "QUANTUM_HEXAGON",
    title = "Quantum Flux Core",
    studioCardLabel = "C03. Quantum Hexagon",
    hindiSubtitle = "क्वांटम फ्लक्स हेक्सागोन कोर",
    description = "Beveled 3D honeycomb quantum cells with electric indigo and cyan laser prism refraction and central quantum flux glow.",
    badge = "CYBER 03",
    accentColorHex = 0xFF6366F1,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  SUB_ZERO_CRYO_CHAMBER(
    id = 34,
    codeNumber = "C04",
    storageKey = "SUB_ZERO_CRYO_CHAMBER",
    title = "Sub-Zero Cryo Chamber",
    studioCardLabel = "C04. Sub-Zero Cryo",
    hindiSubtitle = "सब-ज़ीरो क्रायो आइस चैंबर",
    description = "Liquid-nitrogen cryogenic glass keys with crystalline frost fractures at the corners and sub-zero glacial cyan illumination.",
    badge = "CYBER 04",
    accentColorHex = 0xFF67E8F9,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  CYBER_HUD_COCKPIT(
    id = 35,
    codeNumber = "C05",
    storageKey = "CYBER_HUD_COCKPIT",
    title = "Fighter Jet Cockpit HUD",
    studioCardLabel = "C05. Fighter Jet HUD",
    hindiSubtitle = "फाइटर जेट 3D रडार कॉकपिट स्क्रीन",
    description = "Fighter-jet 3D tactical cockpit HUD with sweeping radar horizon, pitch ladder, and target-lock reticle keys.",
    badge = "CYBER 05",
    accentColorHex = 0xFF26C6DA,
    secondaryAccentHex = 0xFF00E676,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  ARC_REACTOR_CORE(
    id = 36,
    codeNumber = "C06",
    storageKey = "ARC_REACTOR_CORE",
    title = "3D Arc Reactor Core",
    studioCardLabel = "C06. Arc Reactor 3D",
    hindiSubtitle = "आयरन-मैन स्टाइल 3D एनर्जी रिएक्टर",
    description = "3D plasma fusion reactor core with hexagonal energy cells that fire concentrated photon beams into the center on tap.",
    badge = "CYBER 06",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  EMP_LIGHTNING_ARC(
    id = 37,
    codeNumber = "C07",
    storageKey = "EMP_LIGHTNING_ARC",
    title = "EMP Electromagnetic Arc",
    studioCardLabel = "C07. EMP Lightning",
    hindiSubtitle = "हाई-वोल्टेज EMP लाइटनिंग आर्क",
    description = "High-voltage Tesla coil keys crackling with jagged electric-blue and ultraviolet plasma lightning filaments across the surface.",
    badge = "CYBER 07",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  CYBER_DECK_GLITCH(
    id = 38,
    codeNumber = "C08",
    storageKey = "CYBER_DECK_GLITCH",
    title = "Cyber Deck Chromatic",
    studioCardLabel = "C08. Cyber Deck RGB",
    hindiSubtitle = "साइबर डेक क्रोमैटिक RGB स्प्लिट",
    description = "Night-City cyber-deck keys with dual offset cyan-magenta chromatic aberration frames and fine CRT horizontal scanlines.",
    badge = "CYBER 08",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFFF0055,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  BIONIC_NEURAL_SYNAPSE(
    id = 39,
    codeNumber = "C09",
    storageKey = "BIONIC_NEURAL_SYNAPSE",
    title = "Bionic Neural Synapse",
    studioCardLabel = "C09. Bionic Synapse",
    hindiSubtitle = "बायोनिक न्यूरल सिनेप्स नेटवर्क",
    description = "Bio-cybernetic keys etched with glowing neural dendrite pathways and synaptic nodes that converge into the central digit.",
    badge = "CYBER 09",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF06B6D4,
    isImageStudioSeries = true,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),
  SCRAMBLED_3D_MATRIX(
    id = 40,
    codeNumber = "C10",
    storageKey = "SCRAMBLED_3D_MATRIX",
    title = "Anti-Spy Scrambled Matrix",
    studioCardLabel = "C10. Anti-Spy Matrix",
    hindiSubtitle = "हर बार जगह बदलने वाला एंटी-स्पाई कीपैड",
    description = "Anti-spy 3D metallic vault blocks that automatically shuffle digit positions on every lock screen while keeping your PIN unchanged.",
    badge = "CYBER 10",
    accentColorHex = 0xFFFFAB00,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_SCIFI_REACTORS
  ),

  // =========================================================================
  // CATEGORY 4: NEON, LASER & HOLOGRAPHIC LIGHTING (10 Advance Styles)
  // =========================================================================
  HOLO_WIREFRAME_PRISM(
    id = 41,
    codeNumber = "N01",
    storageKey = "HOLO_WIREFRAME_PRISM",
    title = "Holo-Wireframe Laser Prism",
    studioCardLabel = "N01. Holo-Wireframe",
    hindiSubtitle = "होलो-वायरफ्रेम लेज़र प्रिज्म",
    description = "Floating 3D isometric laser wireframe cubes with receding perspective edges and radiant violet-cyan perimeter borders.",
    badge = "NEON 01",
    accentColorHex = 0xFFA855F7,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  FLOATING_GLASS_CUBES(
    id = 42,
    codeNumber = "N02",
    storageKey = "FLOATING_GLASS_CUBES",
    title = "Underglow Parallax Cubes",
    studioCardLabel = "N02. Parallax Cubes",
    hindiSubtitle = "हवा में तैरते 3D अंडरग्लो ग्लास क्यूब्स",
    description = "Perspective-tilted 3D obsidian glass cubes with multi-layered gold bevels, deep parallax shadows, and 360-degree neon bloom.",
    badge = "NEON 02",
    accentColorHex = 0xFFF5D77F,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  ECLIPSE_DARK_RING(
    id = 43,
    codeNumber = "N03",
    storageKey = "ECLIPSE_DARK_RING",
    title = "Solar Eclipse Corona Rim",
    studioCardLabel = "N03. Eclipse Dark Ring",
    hindiSubtitle = "ग्रहण सोलर कोरोना डार्क रिंग",
    description = "Ultra-pure jet black eclipse discs surrounded by razor-thin white-gold and cyan solar corona rings with diamond-ring flare.",
    badge = "NEON 03",
    accentColorHex = 0xFFF8FAFC,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  CRYSTAL_QUARTZ_PRISM(
    id = 44,
    codeNumber = "N04",
    storageKey = "CRYSTAL_QUARTZ_PRISM",
    title = "Prismatic Crystal Refraction",
    studioCardLabel = "N04. Crystal Quartz",
    hindiSubtitle = "क्रिस्टल क्वार्ट्ज़ लेज़र रिफ्रैक्शन",
    description = "Geometric faceted crystal quartz gemstones reflecting sharp cyan, violet, and ruby laser refractions across internal facets.",
    badge = "NEON 04",
    accentColorHex = 0xFF67E8F9,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  FIBER_OPTIC_EDGE_TUBE(
    id = 45,
    codeNumber = "N05",
    storageKey = "FIBER_OPTIC_EDGE_TUBE",
    title = "Fiber-Optic Edge Tube",
    studioCardLabel = "N05. Fiber-Optic Tube",
    hindiSubtitle = "फाइबर-ऑप्टिक ग्लास एज ट्यूब",
    description = "Dual-core glowing fiber-optic glass light tubes tightly wrapping every key with intense white-hot inner filaments.",
    badge = "NEON 05",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFD946EF,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  SYNTHWAVE_RETRO_SUNSET(
    id = 46,
    codeNumber = "N06",
    storageKey = "SYNTHWAVE_RETRO_SUNSET",
    title = "Synthwave 80s Sunset",
    studioCardLabel = "N06. Synthwave Sunset",
    hindiSubtitle = "सिंथवेव 80s रेट्रो सनसेट ग्रिड",
    description = "Outrun 80s synthwave keys featuring a glowing sunset orange-magenta horizon and perspective laser wireframe floor grid.",
    badge = "NEON 06",
    accentColorHex = 0xFFFF2E93,
    secondaryAccentHex = 0xFFFF9E00,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  LASER_PERIMETER_TRIPWIRE(
    id = 47,
    codeNumber = "N07",
    storageKey = "LASER_PERIMETER_TRIPWIRE",
    title = "Laser Perimeter Tripwire",
    studioCardLabel = "N07. Laser Tripwire",
    hindiSubtitle = "सिक्योरिटी लेज़र ट्रिपवायर ग्रिड",
    description = "High-security vault laser tripwires crisscrossing key corners with crimson-red and electric-cyan optical emitter nodes.",
    badge = "NEON 07",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  GHOST_MINIMAL_LINE(
    id = 48,
    codeNumber = "N08",
    storageKey = "GHOST_MINIMAL_LINE",
    title = "Ghost Minimal Baseline",
    studioCardLabel = "N08. Ghost Minimal",
    hindiSubtitle = "घोस्ट मिनिमल बेसलाइन फिलामेंट",
    description = "Completely borderless floating numerals suspended above whisper-thin baseline light filaments with soft radial aura.",
    badge = "NEON 08",
    accentColorHex = 0xFFFFFFFF,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  BIOLUMINESCENT_ABYSS(
    id = 49,
    codeNumber = "N09",
    storageKey = "BIOLUMINESCENT_ABYSS",
    title = "Bioluminescent Deep Sea",
    studioCardLabel = "N09. Bioluminescent",
    hindiSubtitle = "डीप-सी बायोलुमिनेसेंट ग्लो",
    description = "Mariana-trench midnight glass orbs illuminated by organic bioluminescent cyan and electric-indigo spore rings.",
    badge = "NEON 09",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),
  VAPORWAVE_NEON_PASTEL(
    id = 50,
    codeNumber = "N10",
    storageKey = "VAPORWAVE_NEON_PASTEL",
    title = "Vaporwave Neon Pastel",
    studioCardLabel = "N10. Vaporwave Pastel",
    hindiSubtitle = "वेपरवेव नियॉन पेस्टल ग्लास",
    description = "Dreamy cyber-pastel frosted glass blending electric lavender, mint-cyan, and bubblegum-pink neon rim lighting.",
    badge = "NEON 10",
    accentColorHex = 0xFFF472B6,
    secondaryAccentHex = 0xFF67E8F9,
    isImageStudioSeries = true,
    category = PinStyleCategory.NEON_LASER_HOLO
  ),

  // =========================================================================
  // CATEGORY 5: COSMIC, ASTRAL & CELESTIAL DIMENSIONS (10 Advance Styles)
  // =========================================================================
  NEBULA_DEEP_SPACE(
    id = 51,
    codeNumber = "S01",
    storageKey = "NEBULA_DEEP_SPACE",
    title = "Nebula Deep Space Dust",
    studioCardLabel = "S01. Nebula Space",
    hindiSubtitle = "नेबुला डीप स्पेस गैलेक्सी डस्ट",
    description = "Interstellar cosmic dust clouds with luminous violet-magenta orb keys and sparkling starlight constellation indicators.",
    badge = "COSMIC 01",
    accentColorHex = 0xFFC084FC,
    secondaryAccentHex = 0xFFF472B6,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  SUPERNOVA_SOLAR_FLARE(
    id = 52,
    codeNumber = "S02",
    storageKey = "SUPERNOVA_SOLAR_FLARE",
    title = "Supernova Solar Flare",
    studioCardLabel = "S02. Supernova Flare",
    hindiSubtitle = "सुपरनोवा सोलर फ्लेयर कोरोना",
    description = "High-energy radiant amber-gold and crimson solar flare corona keys with incandescent core lighting and dark solar shields.",
    badge = "COSMIC 02",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFFDC2626,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  BLACK_HOLE_HORIZON(
    id = 53,
    codeNumber = "S03",
    storageKey = "BLACK_HOLE_HORIZON",
    title = "Black Hole Event Horizon",
    studioCardLabel = "S03. Black Hole",
    hindiSubtitle = "ब्लैक होल इवेंट होराइजन रिंग",
    description = "Gravitational singularity dark cores warped by a tilted golden-orange and photon-blue relativistic accretion disk.",
    badge = "COSMIC 03",
    accentColorHex = 0xFFFB923C,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  STAR_CONSTELLATION_ZODIAC(
    id = 54,
    codeNumber = "S04",
    storageKey = "STAR_CONSTELLATION_ZODIAC",
    title = "Star Constellation Zodiac",
    studioCardLabel = "S04. Star Zodiac",
    hindiSubtitle = "नक्षत्र और तारामंडल ज़ोडिएक",
    description = "Celestial observatory keys mapped with glowing star clusters linked by fine golden-cyan astronomical constellation lines.",
    badge = "COSMIC 04",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFFDE047,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  METEORITE_CHONDRITE_STONE(
    id = 55,
    codeNumber = "S05",
    storageKey = "METEORITE_CHONDRITE_STONE",
    title = "Meteorite Chondrite Stone",
    studioCardLabel = "S05. Meteorite Stone",
    hindiSubtitle = "उल्कापिंड मेटियोराइट क्रिस्टल स्टोन",
    description = "Authentic extraterrestrial iron-nickel meteorite keys etched with geometric Widmanstätten crystalline bands and olivine flecks.",
    badge = "COSMIC 05",
    accentColorHex = 0xFF94A3B8,
    secondaryAccentHex = 0xFFA3E635,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  LUNAR_APOLLO_DARK(
    id = 56,
    codeNumber = "S06",
    storageKey = "LUNAR_APOLLO_DARK",
    title = "Lunar Dark Side Apollo",
    studioCardLabel = "S06. Lunar Apollo",
    hindiSubtitle = "लूनर डार्क साइड अपोलो क्रेटर",
    description = "Textured dark lunar basalt spheres with subtle impact craters, crisp orbital shadow rims, and astronaut visor gold accents.",
    badge = "COSMIC 06",
    accentColorHex = 0xFFE2E8F0,
    secondaryAccentHex = 0xFFFBBF24,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  PULSAR_NEUTRON_BEACON(
    id = 57,
    codeNumber = "S07",
    storageKey = "PULSAR_NEUTRON_BEACON",
    title = "Pulsar Neutron Star",
    studioCardLabel = "S07. Pulsar Beacon",
    hindiSubtitle = "पल्सर न्यूट्रॉन स्टार बीकन",
    description = "Hyper-magnetized neutron star orbs projecting twin diagonal cyan and violet synchrotron radiation beams from the core.",
    badge = "COSMIC 07",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  BOREALIS_CURTAIN_RIBBON(
    id = 58,
    codeNumber = "S08",
    storageKey = "BOREALIS_CURTAIN_RIBBON",
    title = "Aurora Borealis Curtains",
    studioCardLabel = "S08. Borealis Ribbon",
    hindiSubtitle = "ऑरोरा बोरियालिस लाइट रिबन",
    description = "Polar night sky keys draped in vertical shimmering curtains of emerald green, arctic turquoise, and cosmic violet aurora.",
    badge = "COSMIC 08",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  SATURN_ICE_RINGS(
    id = 59,
    codeNumber = "S09",
    storageKey = "SATURN_ICE_RINGS",
    title = "Saturn Ring Ice Particles",
    studioCardLabel = "S09. Saturn Ice Rings",
    hindiSubtitle = "शनि ग्रह आइस रिंग ऑर्बिट",
    description = "Planetary gas-giant spheres encircled by tilted 3D concentric rings of shimmering cyan and golden ice particles.",
    badge = "COSMIC 09",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFFDE68A,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),
  COSMIC_STARGATE_PORTAL(
    id = 60,
    codeNumber = "S10",
    storageKey = "COSMIC_STARGATE_PORTAL",
    title = "Cosmic Stargate Portal",
    studioCardLabel = "S10. Stargate Portal",
    hindiSubtitle = "कॉस्मिक स्टारगेट पोर्टल रिंग",
    description = "Ancient interstellar portal rings inscribed with 9 glowing chevron lock glyphs surrounding a shimmering wormhole horizon.",
    badge = "COSMIC 10",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFF3B82F6,
    isImageStudioSeries = true,
    category = PinStyleCategory.COSMIC_CELESTIAL
  ),

  // =========================================================================
  // CATEGORY 6: MECHANICAL, TACTILE & HEAVY SAFE-VAULT SYSTEMS (10 Advance Styles)
  // =========================================================================
  BANK_VAULT_DIAL(
    id = 61,
    codeNumber = "M01",
    storageKey = "BANK_VAULT_DIAL",
    title = "3D Gold Bank Vault",
    studioCardLabel = "M01. Gold Bank Vault",
    hindiSubtitle = "तिजोरी वाला 3D घूमने वाला वॉल्ट",
    description = "Heavy brushed-gold bank vault wheel with rotating mechanical dial and retracting steel bolts on every digit press.",
    badge = "MECHANICAL 01",
    accentColorHex = 0xFFD4AF37,
    secondaryAccentHex = 0xFFFDE047,
    isImageStudioSeries = false,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  TITAN_GEAR_KEYPAD(
    id = 62,
    codeNumber = "M02",
    storageKey = "TITAN_GEAR_KEYPAD",
    title = "3D Titan Gear Keypad",
    studioCardLabel = "M02. Titan Gears 3D",
    hindiSubtitle = "घूमते हुए 3D गियर्स वाला कीपैड",
    description = "Each number 0–9 is mounted inside a 3D interlocking titanium-gold tooth gear that spins and drives the central master cog.",
    badge = "MECHANICAL 02",
    accentColorHex = 0xFFE5C158,
    secondaryAccentHex = 0xFF94A3B8,
    isImageStudioSeries = false,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  CRYPTEX_CYLINDER(
    id = 63,
    codeNumber = "M03",
    storageKey = "CRYPTEX_CYLINDER",
    title = "3D Cryptex Cylinder",
    studioCardLabel = "M03. Cryptex Drum 3D",
    hindiSubtitle = "रोलिंग 3D मेटल सिलेंडर लॉक",
    description = "Da Vinci-inspired 3D rotating metallic cipher drums that spin vertically and lock into gold alignment with each digit.",
    badge = "MECHANICAL 03",
    accentColorHex = 0xFFDAA520,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = false,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  ROTARY_SAFE_LOCK(
    id = 64,
    codeNumber = "M04",
    storageKey = "ROTARY_SAFE_LOCK",
    title = "3D Rotary Safe Dial",
    studioCardLabel = "M04. Rotary Safe Dial",
    hindiSubtitle = "घुमाकर नंबर डालने वाला 3D सेफ लॉक",
    description = "Authentic 3D circular combination safe dial with precision radial graduations that spins to align each entered PIN digit.",
    badge = "MECHANICAL 04",
    accentColorHex = 0xFFFFB300,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  NEOMORPHIC_SOFT_3D(
    id = 65,
    codeNumber = "M05",
    storageKey = "NEOMORPHIC_SOFT_3D",
    title = "Tactical Neumorphic Inset",
    studioCardLabel = "M05. Neomorphic 3D",
    hindiSubtitle = "सॉफ्ट न्यूमॉर्फिक 3D टैक्टाइल इनसेट",
    description = "Tactile extruded dark clay-plastic neumorphic buttons with physical recessed press travel, soft drop-shadows, and smooth bevels.",
    badge = "MECHANICAL 05",
    accentColorHex = 0xFF818CF8,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  BIOMETRIC_VAULT_DIAL(
    id = 66,
    codeNumber = "M06",
    storageKey = "BIOMETRIC_VAULT_DIAL",
    title = "Biometric Swiss Vault",
    studioCardLabel = "M06. Swiss Vault Dial",
    hindiSubtitle = "स्विस बैंक बायोमेट्रिक सेफ डायल",
    description = "Swiss bank high-security vault dial keys with brushed dark titanium rings, gold Vernier scale ticks, and precision bevels.",
    badge = "MECHANICAL 06",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFD4AF37,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  SUBMARINE_PRESSURE_HATCH(
    id = 67,
    codeNumber = "M07",
    storageKey = "SUBMARINE_PRESSURE_HATCH",
    title = "Submarine Pressure Hatch",
    studioCardLabel = "M07. Submarine Hatch",
    hindiSubtitle = "सबमरीन प्रेशर बल्कहेड हैच",
    description = "Heavy naval steel submarine bulkhead wheels equipped with four diagonal dogging latch bars and deep-sea pressure gauges.",
    badge = "MECHANICAL 07",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF97316,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  BRASS_TUMBLER_SAFE(
    id = 68,
    codeNumber = "M08",
    storageKey = "BRASS_TUMBLER_SAFE",
    title = "Brass Tumbler Combination",
    studioCardLabel = "M08. Brass Tumbler",
    hindiSubtitle = "विंटेज ब्रास टंबलर कॉम्बिनेशन लॉक",
    description = "Precision-machined vintage brass combination tumbler wheels with mechanical alignment gates and jewel-bearing pivots.",
    badge = "MECHANICAL 08",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFFD97706,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  SEGMENTED_DIGITAL_LED(
    id = 69,
    codeNumber = "M09",
    storageKey = "SEGMENTED_DIGITAL_LED",
    title = "VFD Segmented Digital Tube",
    studioCardLabel = "M09. VFD Digital LED",
    hindiSubtitle = "सेगमेंटेड VFD डिजिटल क्लॉक ट्यूब",
    description = "Retro-futuristic cyan vacuum-fluorescent display (VFD) 7-segment clock digits mounted behind dark acrylic filter glass.",
    badge = "MECHANICAL 09",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFF00BBF9,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),
  HYDRAULIC_PISTON_GATE(
    id = 70,
    codeNumber = "M10",
    storageKey = "HYDRAULIC_PISTON_GATE",
    title = "Hydraulic Piston Vault",
    studioCardLabel = "M10. Hydraulic Piston",
    hindiSubtitle = "हाइड्रोलिक पिस्टन स्टील गेट",
    description = "Heavy armored steel keys suspended on twin vertical chrome hydraulic dampers that compress with high-pressure precision.",
    badge = "MECHANICAL 10",
    accentColorHex = 0xFF60A5FA,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = true,
    category = PinStyleCategory.MECHANICAL_VAULTS
  ),

  // =========================================================================
  // CATEGORY 7: 3D MODELS, MULTI-LAYOUT UI & CUSTOM ARCHITECTURES (10 Styles)
  // Completely different keypad structures, 3D hero models, PIN indicators & BGs
  // =========================================================================
  ORBITAL_WHEEL_360(
    id = 71,
    codeNumber = "X01",
    storageKey = "ORBITAL_WHEEL_360",
    title = "3D Orbital Click-Wheel",
    studioCardLabel = "X01. 360° Orbital Wheel",
    hindiSubtitle = "360° गोल घूमने वाला सर्कल व्हील कीपैड + 3D जायरो मॉडल",
    description = "Full 360-degree circular ring keypad where digits 0–9 orbit a central 3D gyroscope core with connected laser PIN nodes.",
    badge = "3D MODEL 01",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFF3B82F6,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  HOTEL_DIGITAL_SAFE_LCD(
    id = 72,
    codeNumber = "X02",
    storageKey = "HOTEL_DIGITAL_SAFE_LCD",
    title = "3D Digital Safe Terminal",
    studioCardLabel = "X02. Digital LCD Safe",
    hindiSubtitle = "असली डिजिटल तिजोरी LCD स्क्रीन + आर्मर्ड बॉक्स कीपैड",
    description = "Armored hotel/bank digital safe terminal featuring a live glowing 7-segment LCD screen [ * * - - ] and recessed steel keypad box.",
    badge = "3D MODEL 02",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  SPLIT_ERGONOMIC_WINGS(
    id = 73,
    codeNumber = "X03",
    storageKey = "SPLIT_ERGONOMIC_WINGS",
    title = "3D Split Dual-Wing Cockpit",
    studioCardLabel = "X03. Split Dual-Wing UI",
    hindiSubtitle = "लेफ्ट-राइट स्प्लिट कॉकपिट विंग कीपैड + ट्विन-टरबाइन 3D कोर",
    description = "Ergonomic dual-wing split cockpit UI with digits 1–5 on the left wing, 6–0 on the right wing, and a central 3D turbine core.",
    badge = "3D MODEL 03",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  CRYPTEX_DRUM_TUMBLER(
    id = 74,
    codeNumber = "X04",
    storageKey = "CRYPTEX_DRUM_TUMBLER",
    title = "3D Cryptex Roller Drums",
    studioCardLabel = "X04. Cryptex Drum 2x5",
    hindiSubtitle = "4 घूमने वाले 3D मेटल सिलेंडर ड्रम + 2×5 चौड़ा कीपैड",
    description = "4 rotating 3D metallic number tumbler barrels at the top paired with a wide 2×5 panoramic horizontal capsule keypad.",
    badge = "3D MODEL 04",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  HALF_MOON_CRESCENT_ARC(
    id = 75,
    codeNumber = "X05",
    storageKey = "HALF_MOON_CRESCENT_ARC",
    title = "3D Crescent Moon Arc",
    studioCardLabel = "X05. Crescent Moon Arc",
    hindiSubtitle = "अर्ध-चंद्राकार कर्व्ड फैन कीपैड + 3D एक्लिप्स मून मॉडल",
    description = "Levitating 3D planetary crescent sphere above a deep parabolic half-moon curved keypad with glowing plasma bar indicators.",
    badge = "3D MODEL 05",
    accentColorHex = 0xFFC084FC,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  ISOMETRIC_3D_CUBE_VAULT(
    id = 76,
    codeNumber = "X06",
    storageKey = "ISOMETRIC_3D_CUBE_VAULT",
    title = "3D Isometric Cube Matrix",
    studioCardLabel = "X06. Isometric 3D Cubes",
    hindiSubtitle = "असली 3D आइसोमेट्रिक क्यूब ब्लॉक्स + टेसरैक्ट 3D मॉडल",
    description = "Extruded 3D isometric tesseract vault model paired with 3-faced shaded isometric cube keys over a 3D wireframe lattice floor.",
    badge = "3D MODEL 06",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFF8B5CF6,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  CROSSHAIR_RADAR_SONAR(
    id = 77,
    codeNumber = "X07",
    storageKey = "CROSSHAIR_RADAR_SONAR",
    title = "3D Radar Sonar Dome",
    studioCardLabel = "X07. Radar Sonar Dome",
    hindiSubtitle = "3D सोनार रडार डोम मॉडल + क्रॉसहेयर टैक्टिकल लेआउट",
    description = "Naval 3D hemispherical sonar radar dome with sweeping target lock blips, polar coordinate grid, and diamond crosshair keypad.",
    badge = "3D MODEL 07",
    accentColorHex = 0xFF00FF66,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  PYRAMID_APEX_DELTA(
    id = 78,
    codeNumber = "X08",
    storageKey = "PYRAMID_APEX_DELTA",
    title = "3D Pyramid Apex Delta",
    studioCardLabel = "X08. Pyramid Delta UI",
    hindiSubtitle = "पिरामिड त्रिकोण लेआउट (1-2-3-3) + 3D साइबर पिरामिड मॉडल",
    description = "Illuminated 3D cyber pyramid with levitating golden-cyan apex above a true pyramid-tiered keypad (1, 2-3, 4-5-6, 7-8-9).",
    badge = "3D MODEL 08",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  HOLOGRAM_PROJECTOR_STAGE(
    id = 79,
    codeNumber = "X09",
    storageKey = "HOLOGRAM_PROJECTOR_STAGE",
    title = "3D Hologram Emitter Stage",
    studioCardLabel = "X09. 3D Hologram Stage",
    hindiSubtitle = "3D होलोग्राम लेज़र प्रोजेक्टर + फ्लोटिंग होलो-डेक UI",
    description = "Bottom-up 3D holographic laser emitter pedestal projecting volumetric light cones, a wireframe 3D lock, and hexagon cells.",
    badge = "3D MODEL 09",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),
  QUANTUM_SPHERE_GYRO(
    id = 80,
    codeNumber = "X10",
    storageKey = "QUANTUM_SPHERE_GYRO",
    title = "3D Quantum Gyro Sphere",
    studioCardLabel = "X10. Quantum Gyro Sphere",
    hindiSubtitle = "3D मल्टी-एक्सिस क्वांटम जायरोस्कोप + ड्यूल रिंग ऑर्बिट UI",
    description = "Multi-axis 3D quantum gyroscope atom core with 3 intersecting elliptical rings and a 360-degree orbital ring keypad.",
    badge = "3D MODEL 10",
    accentColorHex = 0xFFA855F7,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.ARCHITECTURAL_3D_MODELS
  ),

  // =========================================================================
  // CATEGORY 8: 3D HARDWARE CONSOLES, NIXIE TUBES & MECHA DECKS (10 Styles: 81..90)
  // =========================================================================
  NIXIE_VACUUM_TUBE_CONSOLE(
    id = 81,
    codeNumber = "Z01",
    storageKey = "NIXIE_VACUUM_TUBE_CONSOLE",
    title = "3D Nixie Vacuum Tube Console",
    studioCardLabel = "Z01. 3D Nixie Tube Lab",
    hindiSubtitle = "3D ग्लास वैक्यूम निक्सी ट्यूब + वर्टिकल ट्विन-टावर कीपैड",
    description = "Glowing 3D glass vacuum Nixie tubes with warm amber-orange and cyan cathode filaments over a vertical twin-tower console.",
    badge = "CONSOLE 01",
    accentColorHex = 0xFFFF9E00,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  CYBER_SAMURAI_KATANA_FORGE(
    id = 82,
    codeNumber = "Z02",
    storageKey = "CYBER_SAMURAI_KATANA_FORGE",
    title = "3D Cyber Katana Blade Shield",
    studioCardLabel = "Z02. Cyber Katana 3D",
    hindiSubtitle = "क्रॉस्ड 3D नियॉन कटाना ब्लेड मॉडल + डायमंड क्रॉस कीपैड",
    description = "Crossed 3D plasma-edged cyber katana blades guarding an armored mecha crest with a diamond-rhombus cross keypad layout.",
    badge = "CONSOLE 02",
    accentColorHex = 0xFFF43F5E,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  CHRONO_TOURBILLON_WATCH(
    id = 83,
    codeNumber = "Z03",
    storageKey = "CHRONO_TOURBILLON_WATCH",
    title = "3D Swiss Tourbillon Movement",
    studioCardLabel = "Z03. 3D Tourbillon Watch",
    hindiSubtitle = "3D स्विस टूरबिलॉन मैकेनिकल घड़ी + 360° रिंग डायल कीपैड",
    description = "Exposed luxury 3D Swiss horology tourbillon cage with balance wheel, ruby bearings, and a 360-degree watch bezel keypad.",
    badge = "CONSOLE 03",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  SOUNDWAVE_EQUALIZER_DECK(
    id = 84,
    codeNumber = "Z04",
    storageKey = "SOUNDWAVE_EQUALIZER_DECK",
    title = "3D Sonic Equalizer Studio",
    studioCardLabel = "Z04. 3D Sonic Equalizer",
    hindiSubtitle = "3D ऑडियो स्पेक्ट्रम इक्वलाइज़र + 2×5 स्टूडियो डेक UI",
    description = "3D studio acoustic frequency spectrum analyzer dome with vertical equalizer bar PIN indicators and a 2×5 console deck.",
    badge = "CONSOLE 04",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  TESLA_PLASMA_COIL_TOWER(
    id = 85,
    codeNumber = "Z05",
    storageKey = "TESLA_PLASMA_COIL_TOWER",
    title = "3D Dual Tesla Coil Towers",
    studioCardLabel = "Z05. 3D Tesla Coil Arc",
    hindiSubtitle = "ट्विन 3D टेस्ला हाई-वोल्टेज कॉइल + ट्विन-पिलर टावर कीपैड",
    description = "Twin 3D copper-wound Tesla transformer towers firing high-voltage violet-cyan lightning arcs across a vertical twin-pillar UI.",
    badge = "CONSOLE 05",
    accentColorHex = 0xFFA855F7,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  DNA_CRYO_HELIX_CHAMBER(
    id = 86,
    codeNumber = "Z06",
    storageKey = "DNA_CRYO_HELIX_CHAMBER",
    title = "3D DNA Cryo-Helix Cylinder",
    studioCardLabel = "Z06. 3D DNA Cryo Helix",
    hindiSubtitle = "3D बायो-क्रायो DNA डबल-हेलिक्स सिलेंडर + स्प्लिट विंग UI",
    description = "Pressurized 3D glass bio-containment cylinder suspending a glowing cyan-magenta DNA double helix with split dual-wing keys.",
    badge = "CONSOLE 06",
    accentColorHex = 0xFF06D6A0,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  STEAMPUNK_PRESSURE_BOILER(
    id = 87,
    codeNumber = "Z07",
    storageKey = "STEAMPUNK_PRESSURE_BOILER",
    title = "3D Brass Steam Manometer",
    studioCardLabel = "Z07. Steampunk Gauge 3D",
    hindiSubtitle = "3D ब्रास स्टीम प्रेशर गेज और कॉपर पाइप + सेफ बॉक्स UI",
    description = "Industrial 3D vintage brass steam-pressure manometer dial with copper manifold pipes, gear cogs, and bolted safe box keys.",
    badge = "CONSOLE 07",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF2DD4BF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  ARCADE_MECHA_DPAD_DECK(
    id = 88,
    codeNumber = "Z08",
    storageKey = "ARCADE_MECHA_DPAD_DECK",
    title = "3D Mecha Arcade D-Pad Deck",
    studioCardLabel = "Z08. Mecha Arcade D-Pad",
    hindiSubtitle = "3D मेका बैटल वाइज़र + गेमिंग क्रॉस D-Pad कंट्रोलर लेआउट",
    description = "Armored 3D mecha combat visor stage paired with a tactile gaming cross D-Pad controller keypad and neon trigger buttons.",
    badge = "CONSOLE 08",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  CRYSTAL_THRONE_OBELISK(
    id = 89,
    codeNumber = "Z09",
    storageKey = "CRYSTAL_THRONE_OBELISK",
    title = "3D Floating Crystal Obelisk",
    studioCardLabel = "Z09. 3D Crystal Obelisk",
    hindiSubtitle = "हवा में तैरता 3D क्रिस्टल ओबेलिस्क + डायमंड जूल ग्रिड",
    description = "Levitating 3D fractured obsidian-cyan monolith obelisk surrounded by orbiting crystal shards and a diamond-cut keypad.",
    badge = "CONSOLE 09",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFC084FC,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),
  MAINFRAME_SERVER_BLADE(
    id = 90,
    codeNumber = "Z10",
    storageKey = "MAINFRAME_SERVER_BLADE",
    title = "3D Quantum Server Mainframe",
    studioCardLabel = "Z10. 3D Server Mainframe",
    hindiSubtitle = "3D क्वांटम सर्वर रैक मेनफ्रेम + ट्विन-टावर डेटा बस UI",
    description = "High-density 3D quantum data-center server blade enclosure with live LCD telemetry and vertical twin-tower rack keys.",
    badge = "CONSOLE 10",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF3B82F6,
    isImageStudioSeries = false,
    category = PinStyleCategory.FUTURISTIC_HARDWARE_CONSOLES
  ),

  // =========================================================================
  // CATEGORY 9: HYPER-REALISTIC 3D REACTORS, TURBINES & OMEGA VAULTS (10 Styles: 91..100)
  // =========================================================================
  DRAGON_CORE_DRAKE_SHIELD(
    id = 91,
    codeNumber = "V01",
    storageKey = "DRAGON_CORE_DRAKE_SHIELD",
    title = "3D Cyber Dragon Scale Core",
    studioCardLabel = "V01. 3D Dragon Scale Core",
    hindiSubtitle = "3D आर्मर्ड ड्रैगन-स्केल रिएक्टर + हनीकॉम्ब हाइव क्लस्टर UI",
    description = "Layered 3D cyber-dragon scale armor plates guarding a molten cyan-crimson heart with an interlocking hexagon hive keypad.",
    badge = "HYPER 01",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  ORBITAL_SATELLITE_ARRAY(
    id = 92,
    codeNumber = "V02",
    storageKey = "ORBITAL_SATELLITE_ARRAY",
    title = "3D Orbital Satellite Array",
    studioCardLabel = "V02. 3D Satellite Array",
    hindiSubtitle = "3D स्पेस सैटेलाइट सोलर विंग मॉडल + स्प्लिट कॉकपिट UI",
    description = "Deep-space 3D reconnaissance satellite with twin golden-blue solar array wings, telemetry dish, and split dual-wing keypad.",
    badge = "HYPER 02",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFFBBF24,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  HYDRAULIC_CLAW_VAULT(
    id = 93,
    codeNumber = "V03",
    storageKey = "HYDRAULIC_CLAW_VAULT",
    title = "3D 4-Jaw Hydraulic Claw",
    studioCardLabel = "V03. 3D Hydraulic Claw",
    hindiSubtitle = "4-जबड़े वाला 3D हाइड्रोलिक क्लॉ लॉक + हैवी आर्मर्ड बॉक्स UI",
    description = "Four heavy 3D titanium-steel hydraulic clamping jaws gripping a high-energy plasma sphere above an armored safe terminal box.",
    badge = "HYPER 03",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  PRISM_KALEIDOSCOPE_DOME(
    id = 94,
    codeNumber = "V04",
    storageKey = "PRISM_KALEIDOSCOPE_DOME",
    title = "3D Geodesic Prism Dome",
    studioCardLabel = "V04. 3D Geodesic Dome",
    hindiSubtitle = "3D जियोडेसिक क्रिस्टल डोम मॉडल + पिरामिड डेल्टा लेआउट",
    description = "Multi-faceted 3D geodesic diamond dome refracting cyan, violet, and magenta light beams over a pyramid-tiered keypad.",
    badge = "HYPER 04",
    accentColorHex = 0xFFEC4899,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  SUBWOOFER_BASS_TURBINE(
    id = 95,
    codeNumber = "V05",
    storageKey = "SUBWOOFER_BASS_TURBINE",
    title = "3D Sonic Subwoofer Cone",
    studioCardLabel = "V05. 3D Bass Subwoofer",
    hindiSubtitle = "3D कार्बन सबवूफर साउंड कोन + 360° ऑर्बिटल व्हील कीपैड",
    description = "Deep 3D carbon-kevlar acoustic subwoofer cone with glowing neon excursion rings, equalizer meters, and 360° wheel keypad.",
    badge = "HYPER 05",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  CYBER_LOCOMOTIVE_TURBINE(
    id = 96,
    codeNumber = "V06",
    storageKey = "CYBER_LOCOMOTIVE_TURBINE",
    title = "3D Jet Engine Afterburner",
    studioCardLabel = "V06. 3D Jet Afterburner",
    hindiSubtitle = "3D सुपरसोनिक जेट इंजन टरबाइन + क्रेसेंट आर्क कीपैड",
    description = "Supersonic 3D titanium fan-blade jet turbine glowing with electric-blue and violet afterburner thrust above a crescent arc UI.",
    badge = "HYPER 06",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF97316,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  RUNIC_CELESTIAL_ASTROLABE(
    id = 97,
    codeNumber = "V07",
    storageKey = "RUNIC_CELESTIAL_ASTROLABE",
    title = "3D Celestial Astrolabe Rings",
    studioCardLabel = "V07. 3D Star Astrolabe",
    hindiSubtitle = "3D सेलेस्टियल एस्ट्रोलैब रिंग्स + 360° नक्षत्र डायल UI",
    description = "Ancient-futuristic 3D gold and cyan celestial armillary astrolabe with intersecting zodiac rings and a 360° rotary keypad.",
    badge = "HYPER 07",
    accentColorHex = 0xFFFDE047,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  LASER_CNC_OPTICAL_HEAD(
    id = 98,
    codeNumber = "V08",
    storageKey = "LASER_CNC_OPTICAL_HEAD",
    title = "3D Tri-Beam Laser Emitter",
    studioCardLabel = "V08. 3D Tri-Beam Laser",
    hindiSubtitle = "3D ट्राई-बीम लेज़र नोज़ल हेड + आइसोमेट्रिक 3D क्यूब डेक",
    description = "Three precision 3D optical laser nozzles firing converging cyan-crimson beams into a levitating diamond over isometric 3D cubes.",
    badge = "HYPER 08",
    accentColorHex = 0xFF00FF66,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  NEURAL_BRAIN_CORE_3D(
    id = 99,
    codeNumber = "V09",
    storageKey = "NEURAL_BRAIN_CORE_3D",
    title = "3D AI Neural Cortex Sphere",
    studioCardLabel = "V09. 3D Neural Cortex",
    hindiSubtitle = "3D न्यूरल ब्रेन सिनैप्स कोर + हनीकॉम्ब हाइव क्लस्टर UI",
    description = "Suspended 3D bioluminescent neural cortex network pulsing inside a glass containment sphere with a hexagonal hive keypad.",
    badge = "HYPER 09",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFF8B5CF6,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),
  OMEGA_CENTURION_100(
    id = 100,
    codeNumber = "V10",
    storageKey = "OMEGA_CENTURION_100",
    title = "3D Omega Centurion 100 Vault",
    studioCardLabel = "V10. Omega Centurion 100",
    hindiSubtitle = "स्पेशल 100th एडिशन 3D ओमेगा क्राउन रिएक्टर + 2×5 रॉयल डेक",
    description = "Flagship 100th Edition 3D Imperial Gold, Cyan & Magenta Omega Centurion Reactor Crown with Cryptex drums and 2×5 royal deck.",
    badge = "OMEGA 100",
    accentColorHex = 0xFFFFD700,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.BIOMECH_HYPER_VAULTS
  ),

  // =========================================================================
  // CATEGORY 10: REALISTIC 3D SAFE DIALS, 3-RING COMBOS & MECHANICAL LOCKS (10 Styles: 101..110)
  // =========================================================================
  BRUSHED_STEEL_3RING_SAFE(
    id = 101,
    codeNumber = "D01",
    storageKey = "BRUSHED_STEEL_3RING_SAFE",
    title = "3-Ring Brushed Safe Code",
    studioCardLabel = "D01. 3-Ring Safe Code",
    hindiSubtitle = "असली 3-रिंग ब्रश्ड स्टील सेफ डायल ([8-5-2] पिल विंडो + पैडलॉक डोम)",
    description = "Exact brushed gunmetal-steel 3-ring concentric combination safe dial with 12 o'clock silver pill window [8-5-2], center chrome padlock dome, and brushed Cancel key.",
    badge = "SAFE DIAL 01",
    accentColorHex = 0xFF84CC16,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  GOLD_BULLION_3RING_VAULT(
    id = 102,
    codeNumber = "D02",
    storageKey = "GOLD_BULLION_3RING_VAULT",
    title = "24K Gold 3-Ring Safe Dial",
    studioCardLabel = "D02. 24K Gold 3-Ring Safe",
    hindiSubtitle = "24K ब्रश्ड गोल्ड 3-रिंग तिजोरी व्हील + गोल्डन पिल विंडो",
    description = "Imperial 24K brushed gold and obsidian 3-ring concentric combination wheel with golden vernier ticks and top bullion alignment window.",
    badge = "SAFE DIAL 02",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFFFEF08A,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  CYBER_NEON_3RING_DIAL(
    id = 103,
    codeNumber = "D03",
    storageKey = "CYBER_NEON_3RING_DIAL",
    title = "Cyber Neon 3-Ring Safe Dial",
    studioCardLabel = "D03. Cyber Neon 3-Ring",
    hindiSubtitle = "साइबर नियॉन सियान-मैजेंटा 3-रिंग रोटरी सेफ व्हील",
    description = "Anodized dark-titanium 3-ring concentric safe dial illuminated by electric cyan and neon magenta vernier ticks and laser pill window.",
    badge = "SAFE DIAL 03",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  BRIEFCASE_BARREL_TUMBLER(
    id = 104,
    codeNumber = "D04",
    storageKey = "BRIEFCASE_BARREL_TUMBLER",
    title = "3D Briefcase Barrel Roller Lock",
    studioCardLabel = "D04. 3D Barrel Roller Lock",
    hindiSubtitle = "असली ब्रीफकेस 3D नर्ल्ड मेटल रोलिंग नंबर बैरल व्हील्स",
    description = "Tactile 3D knurled steel briefcase & cryptex horizontal rolling number barrels with recessed chrome thumb-wheels and red-lime lock latch.",
    badge = "SAFE DIAL 04",
    accentColorHex = 0xFFA3E635,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  ROTARY_FINGER_DIAL_SAFE(
    id = 105,
    codeNumber = "D05",
    storageKey = "ROTARY_FINGER_DIAL_SAFE",
    title = "3D Rotary Finger-Hole Wheel",
    studioCardLabel = "D05. 3D Rotary Finger Dial",
    hindiSubtitle = "असली 3D फिंगर-होल रोटरी टेलीफोन/सेफ स्पिनर व्हील",
    description = "Mechanical 3D perforated chrome rotary wheel with 10 translucent finger sockets over brushed steel numerals and a 4 o'clock metal pawl stop.",
    badge = "SAFE DIAL 05",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  SIMPLEX_PUSH_BUTTON_LOCK(
    id = 106,
    codeNumber = "D06",
    storageKey = "SIMPLEX_PUSH_BUTTON_LOCK",
    title = "3D Simplex Push-Pin Safe Lock",
    studioCardLabel = "D06. 3D Push-Pin Chamber",
    hindiSubtitle = "हैवी-ड्यूटी 3D मैकेनिकल पुश-बटन डोर तिजोरी लॉक चैंबर",
    description = "Heavy industrial 3D Simplex mechanical door lock with twin vertical columns of recessed steel push-pins, guard collars, and bottom turn-knob.",
    badge = "SAFE DIAL 06",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF94A3B8,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  SWISS_BANK_SPOKE_HELM(
    id = 107,
    codeNumber = "D07",
    storageKey = "SWISS_BANK_SPOKE_HELM",
    title = "3D Swiss 3-Spoke Safe Wheel",
    studioCardLabel = "D07. Swiss 3-Spoke Safe",
    hindiSubtitle = "स्विस बैंक 3-स्पोक क्रोम हैंडल और 3-रिंग कॉम्बिनेशन तिजोरी",
    description = "Heavy Swiss bullion vault 3-ring combination wheel crowned with a 3-spoke chrome capstan lever handle and emerald alignment capsule.",
    badge = "SAFE DIAL 07",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  EMERALD_RADIUM_NIGHT_SAFE(
    id = 108,
    codeNumber = "D08",
    storageKey = "EMERALD_RADIUM_NIGHT_SAFE",
    title = "3D Radium Night-Vision Safe",
    studioCardLabel = "D08. Radium Night 3-Ring",
    hindiSubtitle = "रेडियम नाइट-विज़न ग्रीन 3-रिंग मिलिट्री तिजोरी डायल",
    description = "Military-spec tritium-radium night-vision 3-ring concentric safe dial with glowing phosphor-green vernier ticks on matte black steel.",
    badge = "SAFE DIAL 08",
    accentColorHex = 0xFF22C55E,
    secondaryAccentHex = 0xFFA3E635,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  CARBON_FIBER_SUPERCAR_DIAL(
    id = 109,
    codeNumber = "D09",
    storageKey = "CARBON_FIBER_SUPERCAR_DIAL",
    title = "3D Supercar Tachometer Safe",
    studioCardLabel = "D09. Carbon Tachometer Safe",
    hindiSubtitle = "सुपरकार कार्बन-फाइबर 3-रिंग टैकोमीटर सेफ डायल",
    description = "Forged carbon-kevlar 3-ring concentric supercar gauge safe dial with crimson redline ticks, silver alignment capsule, and center ignition lock.",
    badge = "SAFE DIAL 09",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),
  TITANIUM_CRYPTEX_BARREL_PRO(
    id = 110,
    codeNumber = "D10",
    storageKey = "TITANIUM_CRYPTEX_BARREL_PRO",
    title = "3D Titanium Barrel Vault Pro",
    studioCardLabel = "D10. Titanium Barrel Vault",
    hindiSubtitle = "ग्रेड-5 ब्रश्ड टाइटेनियम 3D सिलेंडर रोलर टम्बलर लॉक",
    description = "Aerospace grade-5 brushed titanium horizontal barrel tumbler rollers with diamond-knurled edges and sapphire alignment window.",
    badge = "SAFE DIAL 10",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS
  ),

  // =========================================================================
  // CATEGORY 11: SPATIAL GLASS, TAROT DECKS, PIANO OCTAVES & SUPERCAR COCKPITS (10 Styles: 111..120)
  // =========================================================================
  LEVITATING_TAROT_DECK_3D(
    id = 111,
    codeNumber = "X01",
    storageKey = "LEVITATING_TAROT_DECK_3D",
    title = "3D Levitating Tarot Glass Deck",
    studioCardLabel = "X01. 3D Tarot Card Deck",
    hindiSubtitle = "हवा में तैरते 10 फ्रॉस्टेड 3D टैरो कार्ड्स (Fan Arc Layout + Laser Flip)",
    description = "10 levitating 3D frosted holo-tarot cards fanned in a curved arc that flip and fire cyan-violet portal beams on tap.",
    badge = "SPATIAL 01",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFD946EF,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  LIQUID_MERCURY_MORPH_3D(
    id = 112,
    codeNumber = "X02",
    storageKey = "LIQUID_MERCURY_MORPH_3D",
    title = "3D Liquid Mercury Morph Orbs",
    studioCardLabel = "X02. Liquid Mercury Morph",
    hindiSubtitle = "पिघले हुए चाँदी/पारे की 3D बूँदें + रिपल वेव और ड्रॉपलेट मर्ज इफ़ेक्ट",
    description = "Molten liquid-silver mercury spheres suspended over an obsidian mirror pool that ripple and merge into a chrome core.",
    badge = "SPATIAL 02",
    accentColorHex = 0xFFE2E8F0,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  HOLO_DNA_HELIX_LADDER(
    id = 113,
    codeNumber = "X03",
    storageKey = "HOLO_DNA_HELIX_LADDER",
    title = "3D Holographic DNA Helix Ladder",
    studioCardLabel = "X03. 3D DNA Helix Ladder",
    hindiSubtitle = "घूमती हुई 3D DNA डबल-हेलिक्स सीढ़ी + बायो-नोड चार्ज एनिमेशन",
    description = "Twisted 3D holographic DNA double-helix ladder with left/right nucleotide digit nodes that charge with bio-cyan energy.",
    badge = "SPATIAL 03",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  VISION_SPATIAL_GLASS_OS(
    id = 114,
    codeNumber = "X04",
    storageKey = "VISION_SPATIAL_GLASS_OS",
    title = "3D Vision-OS Spatial Depth Glass",
    studioCardLabel = "X04. Spatial Vision Glass",
    hindiSubtitle = "3D मल्टी-डेप्थ स्पैशियल ग्लास विंडो + प्रिज्म रिफ्रैक्शन टिल्ट इफ़ेक्ट",
    description = "Three Z-depth layered spatial glass planes with rainbow prism edge refraction and parallax tilt response on every key tap.",
    badge = "SPATIAL 04",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  CRYSTAL_PRISM_PIANO_KEYS(
    id = 115,
    codeNumber = "X05",
    storageKey = "CRYSTAL_PRISM_PIANO_KEYS",
    title = "3D Crystal Prism Piano Octave",
    studioCardLabel = "X05. 3D Crystal Piano Keys",
    hindiSubtitle = "असली 3D क्रिस्टल पियानो कीबोर्ड लेआउट (7 White + 3 Sharp Keys) + लाइट कॉर्ड",
    description = "Grand 3D diamond-cut crystal piano octave keyboard (7 tall crystal keys + 3 raised obsidian sharp keys) firing harmonic laser chords.",
    badge = "SPATIAL 05",
    accentColorHex = 0xFF00E5FF,
    secondaryAccentHex = 0xFFF472B6,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  SUPERCAR_V12_STEERING_WHEEL(
    id = 116,
    codeNumber = "X06",
    storageKey = "SUPERCAR_V12_STEERING_WHEEL",
    title = "3D Supercar V12 Steering Wheel",
    studioCardLabel = "X06. V12 Steering Cockpit",
    hindiSubtitle = "3D कार्बन सुपरकार स्टीयरिंग व्हील + एल्युमिनियम पैडल शिफ्टर्स + Redline RPM",
    description = "Forged carbon-fiber V12 hypercar steering wheel with thumb-pod digit controls, aluminum paddle shifters, and redline LED shift bar.",
    badge = "COCKPIT 06",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  F35_FIGHTER_HELMET_VISOR(
    id = 117,
    codeNumber = "X07",
    storageKey = "F35_FIGHTER_HELMET_VISOR",
    title = "3D F-35 Helmet Target-Lock HUD",
    studioCardLabel = "X07. F-35 Target Visor HUD",
    hindiSubtitle = "कर्व्ड फाइटर जेट हेलमेट वाइज़र + रडार मिसाइल Target-Lock बॉक्स एनिमेशन",
    description = "Curved panoramic F-35 helmet visor HUD with target-lock reticle keys and animated radar lock-on telemetry brackets.",
    badge = "COCKPIT 07",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  HYPERDRIVE_THROTTLE_QUADRANT(
    id = 118,
    codeNumber = "X08",
    storageKey = "HYPERDRIVE_THROTTLE_QUADRANT",
    title = "3D Spaceship Hyperdrive Throttle",
    studioCardLabel = "X08. Hyperdrive Throttle",
    hindiSubtitle = "स्पेसशिप ट्विन-थ्रस्टर थ्रॉटल क्वाड्रेंट + Warp Speed Starfield इफ़ेक्ट",
    description = "Starship dual-thruster throttle quadrant with angled plasma lever pads and warp-speed starlight streak propulsion.",
    badge = "COCKPIT 08",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  DJ_TURNTABLE_MPC_STUDIO(
    id = 119,
    codeNumber = "X09",
    storageKey = "DJ_TURNTABLE_MPC_STUDIO",
    title = "3D DJ Turntable & Neon MPC Pads",
    studioCardLabel = "X09. DJ Turntable & MPC",
    hindiSubtitle = "3D नियॉन विनाइल टर्नटेबल जॉग-व्हील + RGB स्टूडियो बीट-पैड साउंड वेव",
    description = "3D spinning neon vinyl turntable platter paired with velocity-sensitive RGB studio beat-pads and acoustic spectrum waves.",
    badge = "COCKPIT 09",
    accentColorHex = 0xFFEC4899,
    secondaryAccentHex = 0xFF00F5D4,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),
  SUBSTATION_BREAKER_SWITCH_GRID(
    id = 120,
    codeNumber = "X10",
    storageKey = "SUBSTATION_BREAKER_SWITCH_GRID",
    title = "3D High-Voltage Breaker Switches",
    studioCardLabel = "X10. HV Breaker Switches",
    hindiSubtitle = "इंडस्ट्रियल हाई-वोल्टेज कॉपर टॉगल ब्रेकर रेल + Jacob's Ladder प्लाज्मा आर्क",
    description = "Heavy substation copper knife-breaker switch rails that snap into a high-voltage busbar with Jacob's Ladder plasma arcs.",
    badge = "COCKPIT 10",
    accentColorHex = 0xFFFACC15,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOLO_SPATIAL_AND_COCKPIT_UI
  ),

  // =========================================================================
  // CATEGORY 12: 3D HOROLOGY SUB-DIALS, SLIDING VAULT BOLTS & ROYAL ARTIFACTS (10 Styles: 121..130)
  // =========================================================================
  SWISS_SKELETON_SUBDIALS_3D(
    id = 121,
    codeNumber = "A01",
    storageKey = "SWISS_SKELETON_SUBDIALS_3D",
    title = "3D Swiss Skeleton 3-Subdial Watch",
    studioCardLabel = "A01. Swiss 3-Subdial Watch",
    hindiSubtitle = "लक्ज़री स्विस घड़ी के 3 इंटरलॉकिंग सब-डायल्स (1-3, 4-6, 7-0) + गियर मेश",
    description = "Haute-horlogerie skeleton watch caliber with 3 separate interlocking chronograph sub-dials (1-3, 4-6, 7-0) and golden gears.",
    badge = "ARTIFACT 01",
    accentColorHex = 0xFFD4AF37,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  VAULT_SLIDING_BOLT_LATCHES(
    id = 122,
    codeNumber = "A02",
    storageKey = "VAULT_SLIDING_BOLT_LATCHES",
    title = "3D Bank Vault Sliding Bolt Rails",
    studioCardLabel = "A02. 3D Sliding Vault Bolts",
    hindiSubtitle = "10 हॉरिजॉन्टल स्लाइडिंग स्टील तिजोरी बोल्ट्स + हाइड्रोलिक अनलॉक एनिमेशन",
    description = "Armored bank door with 10 horizontal CNC-machined steel sliding latch bolts that lock into a central hydraulic spine.",
    badge = "ARTIFACT 02",
    accentColorHex = 0xFF94A3B8,
    secondaryAccentHex = 0xFF10B981,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  VINTAGE_TYPEWRITER_STRIKERS(
    id = 123,
    codeNumber = "A03",
    storageKey = "VINTAGE_TYPEWRITER_STRIKERS",
    title = "3D Vintage Typewriter Striker Keys",
    studioCardLabel = "A03. 3D Typewriter Keys",
    hindiSubtitle = "विंटेज क्रोम-रिंग टाइपराइटर कुंजियाँ + मैकेनिकल स्ट्राइकर हैमर आर्म",
    description = "Classic round chrome-rimmed black enamel typewriter keys linked to 3D mechanical striker typebars and a brass platen roller.",
    badge = "ARTIFACT 03",
    accentColorHex = 0xFFFDE68A,
    secondaryAccentHex = 0xFFCBD5E1,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  SUBMARINE_TORPEDO_HATCH_POD(
    id = 124,
    codeNumber = "A04",
    storageKey = "SUBMARINE_TORPEDO_HATCH_POD",
    title = "3D Submarine Torpedo Valve Pod",
    studioCardLabel = "A04. Torpedo Hatch Console",
    hindiSubtitle = "पनडुब्बी टॉरपीडो प्रेशर हैच व्हील + सोनार पल्स और स्टीम बर्स्ट इफ़ेक्ट",
    description = "Deep-ocean submarine torpedo tube hatch wheel with 4 corner pressure manometers, sonar ping rings, and armored valve keys.",
    badge = "ARTIFACT 04",
    accentColorHex = 0xFF2DD4BF,
    secondaryAccentHex = 0xFFF59E0B,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  DAVINCI_PLANETARY_ORRERY(
    id = 125,
    codeNumber = "A05",
    storageKey = "DAVINCI_PLANETARY_ORRERY",
    title = "3D Da Vinci Brass Planetary Orrery",
    studioCardLabel = "A05. 3D Planetary Orrery",
    hindiSubtitle = "दा विंची 3D गोल्ड-ब्रास खगोलीय ग्रह मंडल (Planetary Orbit Rings)",
    description = "Clockwork 3D brass and gold celestial planetary orrery where 10 orbiting spheres align beneath a golden meridian pointer.",
    badge = "ARTIFACT 05",
    accentColorHex = 0xFFFBBF24,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  CYBER_KATANA_SHEATH_SLASH(
    id = 126,
    codeNumber = "A06",
    storageKey = "CYBER_KATANA_SHEATH_SLASH",
    title = "3D Cyber Katana Sheath & Slash",
    studioCardLabel = "A06. Cyber Katana Slash",
    hindiSubtitle = "45° डायगोनल 3D कटाना म्यान (Scabbard) + नियॉन ब्लेड स्लैश अनलॉक इफ़ेक्ट",
    description = "Diagonal 3D carbon-titanium katana scabbard with glowing chakra seal locks that unsheathes a blazing neon blade on unlock.",
    badge = "ARTIFACT 06",
    accentColorHex = 0xFFF43F5E,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  EGYPTIAN_GOLD_SCARAB_PYRAMID(
    id = 127,
    codeNumber = "A07",
    storageKey = "EGYPTIAN_GOLD_SCARAB_PYRAMID",
    title = "3D Egyptian Gold Scarab Pyramid",
    studioCardLabel = "A07. Gold Scarab Pyramid",
    hindiSubtitle = "प्राचीन ग्रेनाइट और 24K गोल्ड स्कारब पिरामिड + पिघला हुआ सोना (Molten Gold)",
    description = "Black granite & 24K gold pharaoh pyramid chamber with hieroglyph stone blocks and molten gold channels feeding a winged scarab.",
    badge = "ARTIFACT 07",
    accentColorHex = 0xFFFFD700,
    secondaryAccentHex = 0xFF14B8A6,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  BLACK_HOLE_GRAVITY_SPIRAL(
    id = 128,
    codeNumber = "A08",
    storageKey = "BLACK_HOLE_GRAVITY_SPIRAL",
    title = "3D Quantum Black-Hole Spiral Lens",
    studioCardLabel = "A08. Black-Hole Spiral Lens",
    hindiSubtitle = "3D ब्लैक-होल ग्रैविटेशनल लेंस + स्पाइरल ऑर्बिट और सुपरनोवा बर्स्ट",
    description = "Relativistic 3D black-hole singularity lens that pulls photon key orbs along a spiral accretion disk into the event horizon.",
    badge = "ARTIFACT 08",
    accentColorHex = 0xFFFB923C,
    secondaryAccentHex = 0xFF818CF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  BIOTECH_CRYO_VEIN_SCANNER(
    id = 129,
    codeNumber = "A09",
    storageKey = "BIOTECH_CRYO_VEIN_SCANNER",
    title = "3D Bio-Tech Cryo Vein Matrix",
    studioCardLabel = "A09. Bio-Cryo Vein Matrix",
    hindiSubtitle = "लिक्विड-नाइट्रोजन 3D बायो-सेल कैप्सूल + बायो-पल्स वेन नेटवर्क",
    description = "Cryo-stasis glass containment matrix with hexagonal bio-cell capsules that pump bioluminescent emerald-cyan plasma through veins.",
    badge = "ARTIFACT 09",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF06B6D4,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),
  IMPERIAL_DIAMOND_CROWN_VAULT(
    id = 130,
    codeNumber = "A10",
    storageKey = "IMPERIAL_DIAMOND_CROWN_VAULT",
    title = "3D Imperial Diamond Crown Vault",
    studioCardLabel = "A10. Imperial Diamond Crown",
    hindiSubtitle = "रॉयल 10-जेमस्टोन डायमंड क्राउन शैंडलियर + प्रिज्मैटिक लेज़र कॉस्टिक्स",
    description = "Royal velvet & platinum chandelier formation of 10 faceted diamonds, rubies, emeralds, and sapphires firing prismatic laser caustics.",
    badge = "ARTIFACT 10",
    accentColorHex = 0xFFE879F9,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.HOROLOGY_VAULT_AND_ARTIFACTS_3D
  ),

  // =========================================================================
  // CATEGORY 13: REFERENCE IMAGE 10 ROTARY, GEAR & REACTOR LOCKS (IDs 131..140)
  // Exact 1:1 Functional Implementations of the 10 Reference Image Lock Designs
  // =========================================================================
  TRIPLE_RING_VAULT_LOCK_REF(
    id = 131,
    codeNumber = "R01",
    storageKey = "TRIPLE_RING_VAULT_LOCK_REF",
    title = "1. Triple Ring Vault Lock",
    studioCardLabel = "1. Triple Ring Vault Lock",
    hindiSubtitle = "गोल्ड रिवेटेड आउटर रिंग + ब्लैक नंबर ट्रैक + ब्रश्ड सिल्वर कोन हब",
    description = "Concentric gold-riveted and charcoal-black metallic rings with precision vernier ticks, brushed silver conical center hub, and bottom 0 capsule.",
    badge = "REF ROTARY 01",
    accentColorHex = 0xFFEAB308,
    secondaryAccentHex = 0xFF94A3B8,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  ROTARY_TELEPHONE_LOCK_REF(
    id = 132,
    codeNumber = "R02",
    storageKey = "ROTARY_TELEPHONE_LOCK_REF",
    title = "2. Rotary Telephone Lock",
    studioCardLabel = "2. Rotary Telephone Lock",
    hindiSubtitle = "विंटेज रोटरी टेलीफोन व्हील + गोल्ड हैंडसेट मेडलियन और फिंगर-स्टॉप",
    description = "Vintage brass and dark leather rotary telephone dial with 10 recessed finger holes, central gold handset emblem, and 4 o'clock brass finger-stop pawl.",
    badge = "REF ROTARY 02",
    accentColorHex = 0xFFD4AF37,
    secondaryAccentHex = 0xFF78350F,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  HOLOGRAPHIC_ORBIT_LOCK_REF(
    id = 133,
    codeNumber = "R03",
    storageKey = "HOLOGRAPHIC_ORBIT_LOCK_REF",
    title = "3. Holographic Orbit Lock",
    studioCardLabel = "3. Holographic Orbit Lock",
    hindiSubtitle = "इलेक्ट्रिक ब्लू-सियान होलोग्राफिक ऑर्बिट रिंग + फिंगरप्रिंट कोर",
    description = "Luminous cyan and electric-blue holographic orbit rings over a 3D perspective emitter grid with a glowing biometric fingerprint center.",
    badge = "REF ROTARY 03",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFF3B82F6,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  INDUSTRIAL_GEAR_LOCK_REF(
    id = 134,
    codeNumber = "R04",
    storageKey = "INDUSTRIAL_GEAR_LOCK_REF",
    title = "4. Industrial Gear Lock",
    studioCardLabel = "4. Industrial Gear Lock",
    hindiSubtitle = "इंटरलॉकिंग 3D ब्रास और स्टील मैकेनिकल गियर्स क्लस्टर लॉक",
    description = "Interlocking 3D toothed brass and dark-steel mechanical cogwheels where each digit is mounted inside its own rotating gear wheel.",
    badge = "REF ROTARY 04",
    accentColorHex = 0xFFD97706,
    secondaryAccentHex = 0xFF64748B,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  CHRONO_GEAR_LOCK_REF(
    id = 135,
    codeNumber = "R05",
    storageKey = "CHRONO_GEAR_LOCK_REF",
    title = "5. Chrono Gear Lock",
    studioCardLabel = "5. Chrono Gear Lock",
    hindiSubtitle = "लक्ज़री गोल्ड क्रोनोग्रॉफ वॉच डायल + 12 बजे गोल्ड क्राउन और क्रॉसहेयर",
    description = "Luxury gold and matte-black precision chronograph watch bezel with a 12 o'clock winding crown, golden radial crosshairs, and central 5 hub.",
    badge = "REF ROTARY 05",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF1E293B,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  PLASMA_REACTOR_LOCK_REF(
    id = 136,
    codeNumber = "R06",
    storageKey = "PLASMA_REACTOR_LOCK_REF",
    title = "6. Plasma Reactor Lock",
    studioCardLabel = "6. Plasma Reactor Lock",
    hindiSubtitle = "पर्पल-ब्लू इलेक्ट्रिक प्लाज्मा रिंग + सेंट्रल लाइटनिंग बोल्ट रिएक्टर",
    description = "Dramatic blue-violet and magenta plasma energy containment ring surrounded by branching electric arcs and a pulsing central lightning reactor.",
    badge = "REF ROTARY 06",
    accentColorHex = 0xFFA855F7,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  GLASS_SPIN_DIAL_LOCK_REF(
    id = 137,
    codeNumber = "R07",
    storageKey = "GLASS_SPIN_DIAL_LOCK_REF",
    title = "7. Glass Spin Dial Lock",
    studioCardLabel = "7. Glass Spin Dial Lock",
    hindiSubtitle = "डीप-ब्लैक और सियान ट्रांसलूसेंट ग्लास स्पिन डायल + पॉलिश्ड एज",
    description = "Deep-black and cyan translucent smoked-glass rotary interface with polished specular bevels, subtle reflections, and smooth circular spin.",
    badge = "REF ROTARY 07",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF0EA5E9,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  ANTIQUE_BANK_VAULT_LOCK_REF(
    id = 138,
    codeNumber = "R08",
    storageKey = "ANTIQUE_BANK_VAULT_LOCK_REF",
    title = "8. Antique Bank Vault Lock",
    studioCardLabel = "8. Antique Bank Vault Lock",
    hindiSubtitle = "एंटीक ब्रास बैंक-सेफ डायल + 6-स्पोक ब्रास वॉल्ट व्हील और रिवेटेड डोर",
    description = "Antique cast-brass bank vault dial with 12 dome bolts and a central 6-spoke brass helm wheel set against a vertical riveted bronze safe door.",
    badge = "REF ROTARY 08",
    accentColorHex = 0xFFD97706,
    secondaryAccentHex = 0xFF92400E,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  CYBER_SPIN_LOCK_REF(
    id = 139,
    codeNumber = "R09",
    storageKey = "CYBER_SPIN_LOCK_REF",
    title = "9. Cyber Spin Lock",
    studioCardLabel = "9. Cyber Spin Lock",
    hindiSubtitle = "ग्रीन डिजिटल PCB सर्किट बोर्ड + नियॉन-ग्रीन स्कैनर रिंग और रडार कोर",
    description = "Dark emerald digital-security interface with green illuminated PCB circuitry, a rotating numbered scanner ring, and laser target core.",
    badge = "REF ROTARY 09",
    accentColorHex = 0xFF22C55E,
    secondaryAccentHex = 0xFF10B981,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),
  IRIS_APERTURE_LOCK_REF(
    id = 140,
    codeNumber = "R10",
    storageKey = "IRIS_APERTURE_LOCK_REF",
    title = "10. Iris Aperture Lock",
    studioCardLabel = "10. Iris Aperture Lock",
    hindiSubtitle = "ब्रश्ड स्टील आइरिस एपर्चर ब्लेड्स + ब्लू ऑप्टिकल लेंस कोर",
    description = "Circular metallic iris aperture with precision overlapping steel blades and a glowing blue-steel central diaphragm that reacts to digit entry.",
    badge = "REF ROTARY 10",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF94A3B8,
    isImageStudioSeries = false,
    category = PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS
  ),

  // =========================================================================
  // CATEGORY 14: LIVE 60FPS COSMIC, ELEMENTAL & QUANTUM SHADER LOCKS (IDs 141..150)
  // =========================================================================
  GARGANTUA_BLACK_HOLE_LIVE_BG(
    id = 141,
    codeNumber = "L01",
    storageKey = "GARGANTUA_BLACK_HOLE_LIVE_BG",
    title = "1. Supermassive Black Hole Lock",
    studioCardLabel = "L01. Gargantua Black Hole",
    hindiSubtitle = "लाइव घूमती हुई ब्लैक-होल एक्रीशन डिस्क + ग्रैविटेशनल लेंसिंग ऑर्बिटल रिंग",
    description = "Live rotating golden-orange relativistic black hole accretion disk with inflowing starlight particles and an orbital event-horizon dial.",
    badge = "LIVE BG 01",
    accentColorHex = 0xFFF97316,
    secondaryAccentHex = 0xFFFACC15,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  AURORA_BOREALIS_POLAR_LIVE_BG(
    id = 142,
    codeNumber = "L02",
    storageKey = "AURORA_BOREALIS_POLAR_LIVE_BG",
    title = "2. Aurora Borealis Polar Lock",
    studioCardLabel = "L02. Live Aurora Borealis",
    hindiSubtitle = "लाइव लहराती हुई नॉर्दर्न लाइट्स (Aurora) + फ्रॉस्टेड आइस-क्रिस्टल कीपैड",
    description = "Live flowing emerald, cyan, and violet Northern Lights ribbons over twinkling polar stars with frosted ice-crystal hexagonal keys.",
    badge = "LIVE BG 02",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  NEBULA_SUPERNOVA_STORM_LIVE_BG(
    id = 143,
    codeNumber = "L03",
    storageKey = "NEBULA_SUPERNOVA_STORM_LIVE_BG",
    title = "3. Nebula Supernova Storm Lock",
    studioCardLabel = "L03. Live Supernova Nebula",
    hindiSubtitle = "लाइव घूमते नेबुला बादल और सुपरनोवा शॉकवेव + नक्षत्र स्टार-मैप कीपैड",
    description = "Live swirling deep-space purple-gold supernova dust clouds, expanding shockwave rings, and constellation star-map keys.",
    badge = "LIVE BG 03",
    accentColorHex = 0xFFC084FC,
    secondaryAccentHex = 0xFFFBBF24,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  SOLAR_ECLIPSE_CORONA_LIVE_BG(
    id = 144,
    codeNumber = "L04",
    storageKey = "SOLAR_ECLIPSE_CORONA_LIVE_BG",
    title = "4. Solar Eclipse Corona Lock",
    studioCardLabel = "L04. Live Solar Eclipse",
    hindiSubtitle = "लाइव सूर्य ग्रहण कोरोना ज्वालाएं + डायमंड-रिंग रोटरी डायल",
    description = "Live total solar eclipse with animated blazing plasma corona flares, orbiting diamond-ring flash, and concentric eclipse dial.",
    badge = "LIVE BG 04",
    accentColorHex = 0xFFFB923C,
    secondaryAccentHex = 0xFFFEF08A,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  LIQUID_MERCURY_FERROFLUID_LIVE_BG(
    id = 145,
    codeNumber = "L05",
    storageKey = "LIQUID_MERCURY_FERROFLUID_LIVE_BG",
    title = "5. Liquid Mercury Ferrofluid Lock",
    studioCardLabel = "L05. Live Ferrofluid Chrome",
    hindiSubtitle = "लाइव मैग्नेटिक लिक्विड क्रोम फेरोफ्लुइड वेव्स + मर्करी ड्रॉपलेट कीपैड",
    description = "Live morphing magnetic silver-chrome ferrofluid spikes pulsing over dark obsidian with liquid mercury droplet keys.",
    badge = "LIVE BG 05",
    accentColorHex = 0xFFE2E8F0,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  THUNDERSTORM_CYBER_RAIN_LIVE_BG(
    id = 146,
    codeNumber = "L06",
    storageKey = "THUNDERSTORM_CYBER_RAIN_LIVE_BG",
    title = "6. Thunderstorm Cyber Rain Lock",
    studioCardLabel = "L06. Live Cyber Rain & Bolt",
    hindiSubtitle = "लाइव बारिश की बूँदें, बिजली की चमक और वाटर-रिपल ग्लास डेक",
    description = "Live falling cyber rain streaks, expanding water ripples, and periodic volumetric lightning flashes behind wet refractive glass tiles.",
    badge = "LIVE BG 06",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF818CF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  VOLCANIC_MAGMA_RIFT_LIVE_BG(
    id = 147,
    codeNumber = "L07",
    storageKey = "VOLCANIC_MAGMA_RIFT_LIVE_BG",
    title = "7. Volcanic Magma Rift Lock",
    studioCardLabel = "L07. Live Volcanic Magma",
    hindiSubtitle = "लाइव बहता हुआ ज्वालामुखी लावा और उठती चिंगारियाँ + बेसाल्ट रॉक कीपैड",
    description = "Live glowing sub-crust molten magma fissures and rising volcanic fire embers beneath jagged basalt tectonic stone keys.",
    badge = "LIVE BG 07",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFFFACC15,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG(
    id = 148,
    codeNumber = "L08",
    storageKey = "ABYSSAL_BIOLUMINESCENT_OCEAN_LIVE_BG",
    title = "8. Abyssal Bioluminescent Lock",
    studioCardLabel = "L08. Live Abyssal Ocean",
    hindiSubtitle = "लाइव गहरा समुद्र, बायो-ल्यूमिनेसेंट प्लैंकटन और सोनार बबल कीपैड",
    description = "Live underwater caustic light rays and drifting bioluminescent deep-sea plankton with pressurized sonar bubble keys.",
    badge = "LIVE BG 08",
    accentColorHex = 0xFF06B6D4,
    secondaryAccentHex = 0xFF10B981,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  QUANTUM_DNA_HELIX_LIVE_BG(
    id = 149,
    codeNumber = "L09",
    storageKey = "QUANTUM_DNA_HELIX_LIVE_BG",
    title = "9. Quantum DNA Double-Helix Lock",
    studioCardLabel = "L09. Live 3D DNA Helix",
    hindiSubtitle = "लाइव घूमता हुआ 3D सियान-मैजेंटा DNA डबल-हेलिक्स + बायो-लैडर कीपैड",
    description = "Live twisting 3D cyan-magenta DNA double-helix strand with glowing nucleotide rungs and dual-column genetic ladder keys.",
    badge = "LIVE BG 09",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),
  MATRIX_CODE_TUNNEL_LIVE_BG(
    id = 150,
    codeNumber = "L10",
    storageKey = "MATRIX_CODE_TUNNEL_LIVE_BG",
    title = "10. Matrix Digital Rain Tunnel Lock",
    studioCardLabel = "L10. Live Matrix Code Rain",
    hindiSubtitle = "लाइव गिरती हुई नियॉन-ग्रीन मैट्रिक्स कोड रेन और 3D टनल डेक",
    description = "Live cascading neon-green digital code rain and zooming 3D wireframe tunnel frames behind translucent cyber-cube keys.",
    badge = "LIVE BG 10",
    accentColorHex = 0xFF22C55E,
    secondaryAccentHex = 0xFFA3E635,
    isImageStudioSeries = false,
    category = PinStyleCategory.COSMIC_ELEMENTAL_LIVE_BG_LOCKS
  ),

  // =========================================================================
  // CATEGORY 15: LIVE 60FPS PORTALS, HOROLOGY & KINETIC MECHA LOCKS (IDs 151..160)
  // =========================================================================
  LASER_GRID_CORRIDOR_LIVE_BG(
    id = 151,
    codeNumber = "L11",
    storageKey = "LASER_GRID_CORRIDOR_LIVE_BG",
    title = "11. Laser Grid Vault Corridor Lock",
    studioCardLabel = "L11. Live Laser Vault Grid",
    hindiSubtitle = "लाइव स्कैन करती हुई रेड-सियान सिक्योरिटी लेज़र बीम्स + 3D वॉल्ट कॉरिडोर",
    description = "Live 3D bank vault corridor with sweeping crimson and cyan security laser tripwires and a tactical infrared touch matrix.",
    badge = "LIVE BG 11",
    accentColorHex = 0xFFF43F5E,
    secondaryAccentHex = 0xFF00F0FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  SYNTHWAVE_RETRO_SUNRUNNER_LIVE_BG(
    id = 152,
    codeNumber = "L12",
    storageKey = "SYNTHWAVE_RETRO_SUNRUNNER_LIVE_BG",
    title = "12. Synthwave Retro-Grid Lock",
    studioCardLabel = "L12. Live Synthwave Grid",
    hindiSubtitle = "लाइव चलती हुई 3D नियॉन सिंथवेव ग्रिड और रेट्रो सनसेट डेक",
    description = "Live scrolling 3D neon magenta perspective wireframe terrain and segmented retro sun with chrome arcade-synth keys.",
    badge = "LIVE BG 12",
    accentColorHex = 0xFFEC4899,
    secondaryAccentHex = 0xFF00E5FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  SWISS_TOURBILLON_PERPETUAL_LIVE_BG(
    id = 153,
    codeNumber = "L13",
    storageKey = "SWISS_TOURBILLON_PERPETUAL_LIVE_BG",
    title = "13. Swiss Tourbillon Perpetual Lock",
    studioCardLabel = "L13. Live Swiss Tourbillon",
    hindiSubtitle = "लाइव घूमते हुए स्विस स्केलेटन वॉच गियर्स + सफायर क्रोनोग्रॉफ डायल",
    description = "Live multi-gear rotating Swiss skeleton tourbillon escapement with ruby bearings, Geneva stripes, and rotary exhibition dial.",
    badge = "LIVE BG 13",
    accentColorHex = 0xFFD4AF37,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  STEAMPUNK_STEAM_PISTON_LIVE_BG(
    id = 154,
    codeNumber = "L14",
    storageKey = "STEAMPUNK_STEAM_PISTON_LIVE_BG",
    title = "14. Steampunk Steam Piston Lock",
    studioCardLabel = "L14. Live Steam Pistons",
    hindiSubtitle = "लाइव चलते हुए कॉपर स्टीम पिस्टन और उठती भाप (Steam) + ब्रास वाल्व लैडर",
    description = "Live reciprocating copper steam cylinders and rising translucent vapor clouds paired with a twin-column brass valve keypad.",
    badge = "LIVE BG 14",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF2DD4BF,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG(
    id = 155,
    codeNumber = "L15",
    storageKey = "CYBERPUNK_MECHA_EXOSKELETON_LIVE_BG",
    title = "15. Cyberpunk Mecha Armor Lock",
    studioCardLabel = "L15. Live Mecha Exoskeleton",
    hindiSubtitle = "लाइव ब्रीदिंग कार्बन-टाइटेनियम मेका आर्मर प्लेट्स + कूलिंग वेंट ग्लो",
    description = "Live breathing carbon-titanium mecha armor plates with glowing neon-orange hydraulic cooling vents and split cockpit keys.",
    badge = "LIVE BG 15",
    accentColorHex = 0xFFF97316,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  HYDRAULIC_12BOLT_PISTON_LIVE_BG(
    id = 156,
    codeNumber = "L16",
    storageKey = "HYDRAULIC_12BOLT_PISTON_LIVE_BG",
    title = "16. Hydraulic 12-Bolt Vault Lock",
    studioCardLabel = "L16. Live 12-Bolt Hydraulic",
    hindiSubtitle = "लाइव स्लाइड होते 12 हैवी स्टील तिजोरी बोल्ट्स + हाइड्रोलिक ब्रिज कीपैड",
    description = "Live 12 massive brushed-steel hydraulic locking bolts that reciprocate along the vault frame with armored twin-pillar keys.",
    badge = "LIVE BG 16",
    accentColorHex = 0xFF94A3B8,
    secondaryAccentHex = 0xFF10B981,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  ELDRITCH_MANDALA_SHIELD_LIVE_BG(
    id = 157,
    codeNumber = "L17",
    storageKey = "ELDRITCH_MANDALA_SHIELD_LIVE_BG",
    title = "17. Eldritch Mandala Shield Lock",
    studioCardLabel = "L17. Live Eldritch Mandala",
    hindiSubtitle = "लाइव घूमता हुआ गोल्डन मिस्टिक मंडला शील्ड और स्पार्क एम्बर्स डायल",
    description = "Live counter-rotating fiery golden sacred geometric rune mandalas and flying magic embers with a 360° runic sigil ring.",
    badge = "LIVE BG 17",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFFEF4444,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG(
    id = 158,
    codeNumber = "L18",
    storageKey = "PRISMATIC_DIAMOND_CHANDELIER_LIVE_BG",
    title = "18. Prismatic Diamond Refraction Lock",
    studioCardLabel = "L18. Live Diamond Caustics",
    hindiSubtitle = "लाइव घूमती हुई रेनबो डायमंड कॉस्टिक लाइट बीम्स + क्रिस्टल जेम कीपैड",
    description = "Live rotating rainbow caustic light beams refracting through cut diamond facets behind a crown-cut crystal gem keypad.",
    badge = "LIVE BG 18",
    accentColorHex = 0xFF00F0FF,
    secondaryAccentHex = 0xFFEC4899,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  STARGATE_WORMHOLE_PORTAL_LIVE_BG(
    id = 159,
    codeNumber = "L19",
    storageKey = "STARGATE_WORMHOLE_PORTAL_LIVE_BG",
    title = "19. Stargate Wormhole Portal Lock",
    studioCardLabel = "L19. Live Stargate Wormhole",
    hindiSubtitle = "लाइव भंवर बनाता हुआ स्टारगेट वर्महोल पोर्टल + शेवरॉन ऑर्बिटल रिंग",
    description = "Live swirling blue-white wormhole event-horizon vortex ripples inside a 360° rotating metallic chevron glyph ring.",
    badge = "LIVE BG 19",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),
  NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG(
    id = 160,
    codeNumber = "L20",
    storageKey = "NEON_SOUNDWAVE_PULSE_SPHERE_LIVE_BG",
    title = "20. Neon Soundwave Pulse Sphere Lock",
    studioCardLabel = "L20. Live 360° Soundwave",
    hindiSubtitle = "लाइव 360° ऑडियो-रिएक्टिव साउंडवेव इक्वलाइज़र बार्स + पल्स डिस्क डायल",
    description = "Live 360° radial frequency equalizer spectrum bars pulsing in harmonic rhythm around an interactive acoustic rotary disc.",
    badge = "LIVE BG 20",
    accentColorHex = 0xFF00F5D4,
    secondaryAccentHex = 0xFFD946EF,
    isImageStudioSeries = false,
    category = PinStyleCategory.CYBER_KINETIC_PORTAL_LIVE_BG_LOCKS
  ),

  // =========================================================================
  // CATEGORY 16: PROFESSIONAL DEVELOPER, IDE, TERMINAL & ZERO-TRUST UI (IDs 161..170)
  // Clean, Non-3D, Software Engineer & Enterprise Security Interfaces
  // =========================================================================
  JETBRAINS_DARCULA_IDE_PRO(
    id = 161,
    codeNumber = "P01",
    storageKey = "JETBRAINS_DARCULA_IDE_PRO",
    title = "1. JetBrains Darcula IDE Lock",
    studioCardLabel = "P01. JetBrains Darcula IDE",
    hindiSubtitle = "प्रोफेशनल डेवलपर IDE एडिटर गटर (`01..10`), ब्रेडक्रम्ब बार और मोनोस्पेस कीपैड",
    description = "Clean JetBrains Darcula IDE editor layout with line-number gutter, syntax-highlighted Kotlin token buffer, and flat mechanical keys.",
    badge = "PRO DEV 01",
    accentColorHex = 0xFFCC7832,
    secondaryAccentHex = 0xFF6A8759,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  GITHUB_DARK_DIMMED_PRO(
    id = 162,
    codeNumber = "P02",
    storageKey = "GITHUB_DARK_DIMMED_PRO",
    title = "2. GitHub Dark Primer Gate",
    studioCardLabel = "P02. GitHub Dark Primer",
    hindiSubtitle = "क्लीन GitHub Dark स्लेट UI, `Verified` कमिट बैज और सेगमेंटेड OTP इनपुट बॉक्स",
    description = "Crisp GitHub Primer dark-dimmed slate interface with 1dp hairline borders, verified commit status pill, and segmented OTP cells.",
    badge = "PRO DEV 02",
    accentColorHex = 0xFF2EA043,
    secondaryAccentHex = 0xFF58A6FF,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  LINUX_SUDO_TERMINAL_PRO(
    id = 163,
    codeNumber = "P03",
    storageKey = "LINUX_SUDO_TERMINAL_PRO",
    title = "3. Linux Root Sudo CLI Lock",
    studioCardLabel = "P03. Linux Root Sudo CLI",
    hindiSubtitle = "असली लिनक्स टर्मिनल `root@vault:~# sudo` प्रॉम्प्ट + कर्सर और CLI नंबर पैड",
    description = "Pure developer root shell CLI prompt with live masked sudo password buffer, block cursor, and indexed monospace keycaps.",
    badge = "PRO DEV 03",
    accentColorHex = 0xFF22C55E,
    secondaryAccentHex = 0xFFA3E635,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  VSCODE_MONOKAI_PALETTE_PRO(
    id = 164,
    codeNumber = "P04",
    storageKey = "VSCODE_MONOKAI_PALETTE_PRO",
    title = "4. VS Code Command Palette UI",
    studioCardLabel = "P04. VS Code Command Bar",
    hindiSubtitle = "VS Code मोनोकाई कमांड पैलेट हेडर + `⌘0..⌘9` डेवलपर शॉर्टकट बार लेआउट",
    description = "Floating VS Code Monokai Pro command palette bar paired with a compact 2×5 developer keyboard-shortcut bar (`⌘1..⌘0`).",
    badge = "PRO DEV 04",
    accentColorHex = 0xFFF92672,
    secondaryAccentHex = 0xFFA6E22E,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  VERCEL_GEIST_MONO_PRO(
    id = 165,
    codeNumber = "P05",
    storageKey = "VERCEL_GEIST_MONO_PRO",
    title = "5. Vercel Geist Mono Grid",
    studioCardLabel = "P05. Vercel Geist Mono UI",
    hindiSubtitle = "हाई-कॉन्ट्रास्ट पिच-ब्लैक और व्हाइट रेज़र-थिन हेयरलाइन आर्किटेक्चरल ग्रिड",
    description = "Stark pitch-black and pure-white Vercel Geist architectural grid with exposed 0.5dp hairlines and corner cell coordinates.",
    badge = "PRO DEV 05",
    accentColorHex = 0xFFFFFFFF,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  LINEAR_PRECISION_DARK_PRO(
    id = 166,
    codeNumber = "P06",
    storageKey = "LINEAR_PRECISION_DARK_PRO",
    title = "6. Linear Precision Issue UI",
    studioCardLabel = "P06. Linear Precision UI",
    hindiSubtitle = "अल्ट्रा-क्लीन Linear ऐप डार्क स्लेट UI + कीबोर्ड शॉर्टकट बैज और पिल इंडिकेटर",
    description = "Refined Linear-inspired dark indigo workspace with subtle top radial spotlight, micro-borders, and `⌘` shortcut keys.",
    badge = "PRO DEV 06",
    accentColorHex = 0xFF6366F1,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  STRIPE_FINTECH_VAULT_PRO(
    id = 167,
    codeNumber = "P07",
    storageKey = "STRIPE_FINTECH_VAULT_PRO",
    title = "7. Stripe Fintech Security Gate",
    studioCardLabel = "P07. Stripe Fintech Gate",
    hindiSubtitle = "एंटरप्राइज बैंकिंग और फिनटेक PCI-DSS सेगमेंटेड OTP बॉक्स + क्लीन कीपैड",
    description = "Institutional Stripe fintech dark-navy security gate with focused OTP verification cells and crisp flat banking keys.",
    badge = "PRO DEV 07",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  KUBERNETES_CLUSTER_NODE_PRO(
    id = 168,
    codeNumber = "P08",
    storageKey = "KUBERNETES_CLUSTER_NODE_PRO",
    title = "8. Kubernetes Cluster Node UI",
    studioCardLabel = "P08. Kubernetes DevOps UI",
    hindiSubtitle = "DevOps कंटेनर क्लस्टर टेलीमेट्री बार (`READY 4/4`) + 2×5 नोड कंट्रोल डेक",
    description = "Cloud-native Kubernetes cluster dashboard aesthetic with pod readiness telemetry and a 2×5 node control shortcut bar.",
    badge = "PRO DEV 08",
    accentColorHex = 0xFF326CE5,
    secondaryAccentHex = 0xFF00F5D4,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  VIM_MODAL_STATUSLINE_PRO(
    id = 169,
    codeNumber = "P09",
    storageKey = "VIM_MODAL_STATUSLINE_PRO",
    title = "9. Neovim Modal Statusline Lock",
    studioCardLabel = "P09. Neovim Statusline UI",
    hindiSubtitle = "Neovim `NORMAL` मोड पावरलाइन स्टेटस बार + `:auth verify` कमांड बफर",
    description = "Modal Neovim editor interface featuring a powerline status header, `:auth verify` command buffer, and line-numbered keycaps.",
    badge = "PRO DEV 09",
    accentColorHex = 0xFF7AA2F7,
    secondaryAccentHex = 0xFF9ECE6A,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),
  CLOUDFLARE_ZEROTRUST_EDGE_PRO(
    id = 170,
    codeNumber = "P10",
    storageKey = "CLOUDFLARE_ZEROTRUST_EDGE_PRO",
    title = "10. Cloudflare Zero-Trust Gate",
    studioCardLabel = "P10. Zero-Trust Edge UI",
    hindiSubtitle = "एंटरप्राइज Zero-Trust TLS 1.3 एज सिक्योरिटी हेडर और OTP वेरिफिकेशन बॉक्स",
    description = "Enterprise Zero-Trust network access gate with amber/cyan edge telemetry, segmented OTP token boxes, and clean flat keys.",
    badge = "PRO DEV 10",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.PRO_DEVELOPER_AND_TERMINAL_UI
  ),

  // =========================================================================
  // CATEGORY 17: FLAGSHIP OS, SWISS GRID, NOTHING DOT-MATRIX & BRAUN MINIMAL UI (IDs 171..180)
  // Modern Smartphone OS, Industrial Design & Typographic Minimalist Layouts
  // =========================================================================
  NOTHING_OS_DOT_MATRIX_PRO(
    id = 171,
    codeNumber = "P11",
    storageKey = "NOTHING_OS_DOT_MATRIX_PRO",
    title = "11. Nothing OS Dot-Matrix UI",
    studioCardLabel = "P11. Nothing Dot-Matrix",
    hindiSubtitle = "आइकॉनिक मोनोक्रोम डॉट-मैट्रिक्स ग्रिड + सिग्नेचर क्रिमसन एक्सेंट और फ्लैट सर्कल्स",
    description = "Monochrome dot-matrix technical aesthetic with stark white circular keys, dotted substrate, and signature crimson status accents.",
    badge = "PRO OS 11",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFFFFFFFF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  PIXEL_MATERIAL_YOU_TONAL_PRO(
    id = 172,
    codeNumber = "P12",
    storageKey = "PIXEL_MATERIAL_YOU_TONAL_PRO",
    title = "12. Material You Expressive UI",
    studioCardLabel = "P12. Material You Tonal",
    hindiSubtitle = "पिक्सल Android 16 Material 3 Expressive टोनल स्क्विर्कल पिल्स और क्लीन लेआउट",
    description = "Modern Android Material 3 Expressive lock screen with soft tonal squircle buttons, expanding pill indicators, and clean typography.",
    badge = "PRO OS 12",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFA855F7,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  IOS_FROSTED_BLUR_SHEET_PRO(
    id = 173,
    codeNumber = "P13",
    storageKey = "IOS_FROSTED_BLUR_SHEET_PRO",
    title = "13. Cupertino Frosted Circle UI",
    studioCardLabel = "P13. Frosted Circle OS",
    hindiSubtitle = "क्लीन ट्रांसलूसेंट फ्रॉस्टेड सर्कल बटन्स (`2 ABC`, `3 DEF` सब-लेबल्स के साथ)",
    description = "Refined translucent frosted circular buttons with classic `ABC / DEF / GHI` letter sub-labels and ultra-thin specular rims.",
    badge = "PRO OS 13",
    accentColorHex = 0xFF60A5FA,
    secondaryAccentHex = 0xFFE2E8F0,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  BRAUN_DIETER_RAMS_MINIMAL_PRO(
    id = 174,
    codeNumber = "P14",
    storageKey = "BRAUN_DIETER_RAMS_MINIMAL_PRO",
    title = "14. Braun Industrial Minimal UI",
    studioCardLabel = "P14. Braun Dieter Rams",
    hindiSubtitle = "जर्मन Braun इंडस्ट्रियल मिनिमलिज्म + मैट चारकोल कीज़ और सिग्नेचर ऑरेंज `OK` बटन",
    description = "Dieter Rams BraunET66 functionalist calculator layout with matte charcoal square keys and a signature orange confirmation key.",
    badge = "PRO OS 14",
    accentColorHex = 0xFFEA580C,
    secondaryAccentHex = 0xFFA1A1AA,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  SWISS_TYPOGRAPHIC_GRID_PRO(
    id = 175,
    codeNumber = "P15",
    storageKey = "SWISS_TYPOGRAPHIC_GRID_PRO",
    title = "15. Swiss International Grid UI",
    studioCardLabel = "P15. Swiss Typographic",
    hindiSubtitle = "स्विस इंटरनेशनल टाइपोग्राफिक ग्रिड + एक्सपोज़्ड रूल लाइन्स और बोल्ड कॉर्नर नंबर्स",
    description = "Josef Müller-Brockmann inspired Swiss modernist layout with exposed structural grid lines, index coordinates, and bold numerals.",
    badge = "PRO OS 15",
    accentColorHex = 0xFFEF4444,
    secondaryAccentHex = 0xFFF8FAFC,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  OP1_FIELD_SYNTH_TECH_PRO(
    id = 176,
    codeNumber = "P16",
    storageKey = "OP1_FIELD_SYNTH_TECH_PRO",
    title = "16. OP-1 Field Technical Synth UI",
    studioCardLabel = "P16. OP-1 Field Technical",
    hindiSubtitle = "स्कैंडिनेवियन हार्डवेयर-सिंथ टेक्निकल ग्रिड + फ्लैट स्क्वायर टैक्टाइल कीपैड",
    description = "Scandinavian teenage-engineering inspired technical hardware interface with vector rule lines and flat square tactile keys.",
    badge = "PRO OS 16",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  BLOOMBERG_INSTITUTIONAL_PRO(
    id = 177,
    codeNumber = "P17",
    storageKey = "BLOOMBERG_INSTITUTIONAL_PRO",
    title = "17. Bloomberg Institutional Desk",
    studioCardLabel = "P17. Institutional Desk",
    hindiSubtitle = "हाई-डेंसिटी फाइनेंशियल टर्मिनल एम्बर-सियान डेटा हेडर + फास्ट 2×5 ट्रेडर कीपैड",
    description = "High-density institutional financial terminal aesthetic with amber and cyan monospace telemetry and a fast 2×5 trader bar.",
    badge = "PRO OS 17",
    accentColorHex = 0xFFF59E0B,
    secondaryAccentHex = 0xFF06B6D4,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  NOTION_ARC_WORKSPACE_PRO(
    id = 178,
    codeNumber = "P18",
    storageKey = "NOTION_ARC_WORKSPACE_PRO",
    title = "18. Clean Workspace Card UI",
    studioCardLabel = "P18. Clean Workspace UI",
    hindiSubtitle = "मॉडर्न Notion & Arc स्टाइल डार्क ग्रेफाइट वर्कस्पेस कार्ड और OTP इनपुट बॉक्स",
    description = "Warm dark-graphite productivity workspace sheet with clean segmented OTP input boxes and soft-cornered flat keys.",
    badge = "PRO OS 18",
    accentColorHex = 0xFF10B981,
    secondaryAccentHex = 0xFF6366F1,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  CYBER_BRUTALIST_MONO_PRO(
    id = 179,
    codeNumber = "P19",
    storageKey = "CYBER_BRUTALIST_MONO_PRO",
    title = "19. Neo-Brutalist Mono Grid",
    studioCardLabel = "P19. Neo-Brutalist Grid",
    hindiSubtitle = "हाई-कॉन्ट्रास्ट नियो-ब्रूटलिस्ट एसिड-लाइम बॉर्डर टेबल और मोनोस्पेस इंडेक्स कीपैड",
    description = "High-contrast neo-brutalist developer architecture with sharp 2dp acid-lime borders, exposed table cells, and bold numerals.",
    badge = "PRO OS 19",
    accentColorHex = 0xFFA3E635,
    secondaryAccentHex = 0xFFFFFFFF,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),
  ONE_UI_ERGONOMIC_SPLIT_PRO(
    id = 180,
    codeNumber = "P20",
    storageKey = "ONE_UI_ERGONOMIC_SPLIT_PRO",
    title = "20. Flagship Split-Thumb UI",
    studioCardLabel = "P20. Ergonomic Split-Thumb",
    hindiSubtitle = "वन-हैंडेड फ्लैगशिप डुअल-थंब स्प्लिट लेआउट (Left 1-5 | Right 6-0) क्लीन UI",
    description = "Ergonomic flagship split-thumb interface dividing digits into left (`1–5`) and right (`6–0`) thumb zones for effortless reach.",
    badge = "PRO OS 20",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFF10B981,
    isImageStudioSeries = false,
    category = PinStyleCategory.FLAGSHIP_OS_AND_SWISS_MINIMAL_UI
  ),

  // =========================================================================
  // CATEGORY 18: CARTOON, COMIC POP-ART, KAWAII CAT, 8-BIT & TOON MASCOT LOCKS (IDs 181..190)
  // 10 Distinct Playful Cartoon Mascot Characters, Backgrounds & Keypad Layouts
  // =========================================================================
  COMIC_BOOM_POP_ART_TOON(
    id = 181,
    codeNumber = "T01",
    storageKey = "COMIC_BOOM_POP_ART_TOON",
    title = "1. Comic Pop-Art Boom Lock",
    studioCardLabel = "T01. Comic Pop-Art Boom",
    hindiSubtitle = "मार्वल/स्पाइडर-वर्स स्टाइल कॉमिक हाफटोन डॉट्स, सुपरहीरो मास्क और 'BAM! POW!' स्पीच-बबल कीपैड",
    description = "Spider-Verse inspired halftone comic pop-art lock with a masked superhero starburst emblem, speech bubble callouts, and tilted ink-bordered keys.",
    badge = "CARTOON 01",
    accentColorHex = 0xFFFACC15,
    secondaryAccentHex = 0xFFF43F5E,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  KAWAII_CAT_PAW_BOBA_TOON(
    id = 182,
    codeNumber = "T02",
    storageKey = "KAWAII_CAT_PAW_BOBA_TOON",
    title = "2. Kawaii Neko Cat Paw Lock",
    studioCardLabel = "T02. Kawaii Neko Cat Paw",
    hindiSubtitle = "क्यूट एनीमे बिल्ली (Neko) मस्कट + हर बटन पर असली 3-टो-बीन कैट पॉ (Cat Paw) कुशन कीपैड",
    description = "Adorable winking Kawaii Neko cat mascot with pastel twinkling stars, paw-print PIN tokens, and squishy cat-paw-pad digit keys.",
    badge = "CARTOON 02",
    accentColorHex = 0xFFFF6B9D,
    secondaryAccentHex = 0xFFC084FC,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  RETRO_8BIT_PIXEL_ARCADE_TOON(
    id = 183,
    codeNumber = "T03",
    storageKey = "RETRO_8BIT_PIXEL_ARCADE_TOON",
    title = "3. 8-Bit Pixel Monster Lock",
    studioCardLabel = "T03. 8-Bit Pixel Monster",
    hindiSubtitle = "रेट्रो 8-बिट पिक्सेल आर्केड मॉन्स्टर मस्कट, पिक्सेल हार्ट लाइव्स (`♥`) और 2×5 गेमबॉय कार्ट्रिज पैड",
    description = "Retro 8-bit pixel arcade monster lock with pixel heart lives indicators, high-score header, and a 2×5 Gameboy-style A/B cartridge pad.",
    badge = "CARTOON 03",
    accentColorHex = 0xFF4ADE80,
    secondaryAccentHex = 0xFFFACC15,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  RUBBER_HOSE_1930_VINTAGE_TOON(
    id = 184,
    codeNumber = "T04",
    storageKey = "RUBBER_HOSE_1930_VINTAGE_TOON",
    title = "4. 1930s Vintage Rubber-Hose Toon",
    studioCardLabel = "T04. 1930s Vintage Toon",
    hindiSubtitle = "1930s क्लासिक कपहेड/स्टीमबोट पाई-आइड कार्टून तिजोरी मस्कट + 360° घूमने वाला विंटेज टून व्हील",
    description = "Classic 1930s rubber-hose ink-and-sepia cartoon safe character with pie-cut eyes, film-strip borders, and a circular vintage toon wheel.",
    badge = "CARTOON 04",
    accentColorHex = 0xFFFDE047,
    secondaryAccentHex = 0xFFFB923C,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  SPONGE_BUBBLE_OCEAN_TOON(
    id = 185,
    codeNumber = "T05",
    storageKey = "SPONGE_BUBBLE_OCEAN_TOON",
    title = "5. Jellyfish Ocean Bubble Toon",
    studioCardLabel = "T05. Ocean Bubble Toon",
    hindiSubtitle = "अंडरवाटर कार्टून जेलीफ़िश मस्कट, तैरते हुए साबुन के बुलबुले और ग्लॉसी बबल-पॉप कीपैड",
    description = "Cheerful undersea cartoon jellyfish mascot floating among glossy ocean soap bubbles with bouncy bubble-pop circular keys.",
    badge = "CARTOON 05",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFF472B6,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  ANIME_MECHA_CHIBI_ROBOT_TOON(
    id = 186,
    codeNumber = "T06",
    storageKey = "ANIME_MECHA_CHIBI_ROBOT_TOON",
    title = "6. Chibi Mecha Gundam Toon Lock",
    studioCardLabel = "T06. Chibi Mecha Gundam",
    hindiSubtitle = "क्यूट SD चिबी एनीमे रोबोट हेलमेट (गोल्डन V-Fin के साथ) + लेफ्ट/राइट मेका विंग-पॉड कीपैड",
    description = "Super-deformed Chibi anime mecha robot helmet with a golden V-fin crest, glowing visor eyes, and split left/right wing-pod keys.",
    badge = "CARTOON 06",
    accentColorHex = 0xFF38BDF8,
    secondaryAccentHex = 0xFFFACC15,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  GRAVITY_MONSTER_MUNCH_TOON(
    id = 187,
    codeNumber = "T07",
    storageKey = "GRAVITY_MONSTER_MUNCH_TOON",
    title = "7. Monster Mouth Munch Toon",
    studioCardLabel = "T07. Monster Mouth Munch",
    hindiSubtitle = "नंबर खाने वाला फनी साइक्लॉप्स कार्टून मॉन्स्टर मस्कट + स्लाइम ड्रिप्स और मॉन्स्टर-टीथ (दांत) कीपैड",
    description = "Playful horned cyclops cartoon monster that chomps every PIN digit you tap, paired with neon slime drips and monster-tooth keys.",
    badge = "CARTOON 07",
    accentColorHex = 0xFFA855F7,
    secondaryAccentHex = 0xFFA3E635,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  CANDY_DONUT_SPRINKLE_TOON(
    id = 188,
    codeNumber = "T08",
    storageKey = "CANDY_DONUT_SPRINKLE_TOON",
    title = "8. Sweet Donut & Sprinkle Toon",
    studioCardLabel = "T08. Sweet Donut & Candy",
    hindiSubtitle = "स्ट्रॉबेरी फ्रॉस्टेड डोनट कार्टून मस्कट, रंग-बिरंगे स्प्रिंकल्स और शुगर-ग्लेज़्ड डोनट रिंग कीपैड",
    description = "Sugar-rush cartoon strawberry frosted donut mascot with rainbow candy sprinkles, donut slot tokens, and glazed ring keys.",
    badge = "CARTOON 08",
    accentColorHex = 0xFFFB7185,
    secondaryAccentHex = 0xFFFBBF24,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  CARTOON_UFO_ALIEN_ABDUCTION_TOON(
    id = 189,
    codeNumber = "T09",
    storageKey = "CARTOON_UFO_ALIEN_ABDUCTION_TOON",
    title = "9. Alien UFO Tractor Beam Toon",
    studioCardLabel = "T09. Alien UFO Tractor Beam",
    hindiSubtitle = "3-आंखों वाला ग्रीन एलियन और फ्लाइंग सॉसर UFO + ट्रैक्टर-बीम पिरामिड (`1, 2-3, 4-5-6`) कीपैड",
    description = "Three-eyed cartoon green alien piloting a flying saucer that projects a glowing tractor-beam cone over a pyramid-tiered keypad.",
    badge = "CARTOON 09",
    accentColorHex = 0xFF4ADE80,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  ),
  DOODLE_SKETCHBOOK_PAPER_TOON(
    id = 190,
    codeNumber = "T10",
    storageKey = "DOODLE_SKETCHBOOK_PAPER_TOON",
    title = "10. Notebook Doodle Sketch Toon",
    studioCardLabel = "T10. Notebook Doodle Sketch",
    hindiSubtitle = "स्पाइरल नोटबुक चॉकबोर्ड डूडल पैडलॉक मस्कट + टेप लगे हुए हैंड-ड्रॉन स्टिकी-नोट बटन्स",
    description = "Hand-drawn spiral notebook sketchpad lock with a grinning doodle padlock mascot, binder rings, and taped sticky-note keys.",
    badge = "CARTOON 10",
    accentColorHex = 0xFFFACC15,
    secondaryAccentHex = 0xFF38BDF8,
    isImageStudioSeries = false,
    category = PinStyleCategory.CARTOON_TOON_AND_COMIC_UI
  );

  companion object {
    val signatureReference10Styles: List<Pin3DStyle>
      get() = entries.filter { it.category == PinStyleCategory.SIGNATURE_REFERENCE }

    val referenceRotary10Styles: List<Pin3DStyle>
      get() = entries.filter { it.category == PinStyleCategory.REFERENCE_ROTARY_AND_GEAR_LOCKS }

    val liveBgAnimated20Styles: List<Pin3DStyle>
      get() = entries.filter { it.isLiveBgAnimated20Style() }

    val proDeveloper20Styles: List<Pin3DStyle>
      get() = entries.filter { it.isProDeveloper20Style() }

    val cartoon10Styles: List<Pin3DStyle>
      get() = entries.filter { it.isCartoon10Style() }

    val imageStudio10Styles: List<Pin3DStyle>
      get() = entries

    val advanced60Styles: List<Pin3DStyle>
      get() = entries.filter { it.category != PinStyleCategory.SIGNATURE_REFERENCE }

    val mechanicalVaultStyles: List<Pin3DStyle>
      get() = entries.filter { !it.isImageStudioSeries }

    fun byCategory(category: PinStyleCategory?): List<Pin3DStyle> =
      if (category == null) entries else entries.filter { it.category == category }

    fun fromStorageKey(key: String?): Pin3DStyle {
      if (key.isNullOrBlank()) return NEON_GLASS_3D
      return entries.find {
        it.storageKey.equals(key, ignoreCase = true) ||
          it.name.equals(key, ignoreCase = true) ||
          it.title.equals(key, ignoreCase = true)
      } ?: NEON_GLASS_3D
    }

    fun fromId(id: Int): Pin3DStyle {
      return entries.find { it.id == id } ?: NEON_GLASS_3D
    }
  }
}

enum class PinKeypadLayoutType {
  STANDARD_3X4,
  ORBITAL_WHEEL_360,
  PANORAMIC_2X5,
  SPLIT_DUAL_WINGS,
  PYRAMID_DELTA_TIERED,
  SAFE_TERMINAL_BOX,
  CRESCENT_DEEP_ARC,
  ISOMETRIC_CUBE_DECK,
  DIAMOND_RHOMBUS_CROSS,
  HEXAGON_HIVE_CLUSTER,
  VERTICAL_TWIN_TOWERS,
  ARCADE_CROSS_DPAD,
  CONCENTRIC_3_RING_SAFE_DIAL,
  HORIZONTAL_BARREL_TUMBLER_WHEELS,
  CLASSIC_ROTARY_TELEPHONE_WHEEL,
  SIMPLEX_PUSH_BUTTON_CHAMBER,
  TAROT_FAN_CARD_DECK,
  PIANO_OCTAVE_CRYSTAL_KEYS,
  SWISS_CHRONO_3_SUBDIALS,
  SUPERCAR_STEERING_COCKPIT,
  SLIDING_VAULT_BOLT_RAILS,
  REFERENCE_ROTARY_10_DIAL,
  LIVE_BG_ANIMATED_20_KEYPAD,
  PRO_DEVELOPER_20_KEYPAD,
  CARTOON_10_KEYPAD
}

enum class PinIndicatorVisualType {
  CLASSIC_DOTS,
  DIGITAL_LCD_SCREEN,
  CRYPTEX_DRUM_ROLLERS,
  NEON_ENERGY_BARS,
  HEX_DIAMOND_CELLS,
  CONNECTED_LASER_NODES,
  NIXIE_GLOW_TUBES,
  EQUALIZER_WAVE_METERS,
  ROTATING_GEAR_COGS,
  SAFE_CODE_VERTICAL_PILL
}

val Pin3DStyle.keypadLayoutType: PinKeypadLayoutType
  get() = when {
    this.isCartoon10Style() -> PinKeypadLayoutType.CARTOON_10_KEYPAD
    this.isProDeveloper20Style() -> PinKeypadLayoutType.PRO_DEVELOPER_20_KEYPAD
    this.isLiveBgAnimated20Style() -> PinKeypadLayoutType.LIVE_BG_ANIMATED_20_KEYPAD
    else -> when (this) {
      // 00. Exact 10 Reference Image Rotary, Gear, Reactor & Aperture Lock Dials (131..140)
      Pin3DStyle.TRIPLE_RING_VAULT_LOCK_REF,
      Pin3DStyle.ROTARY_TELEPHONE_LOCK_REF,
      Pin3DStyle.HOLOGRAPHIC_ORBIT_LOCK_REF,
      Pin3DStyle.INDUSTRIAL_GEAR_LOCK_REF,
      Pin3DStyle.CHRONO_GEAR_LOCK_REF,
      Pin3DStyle.PLASMA_REACTOR_LOCK_REF,
      Pin3DStyle.GLASS_SPIN_DIAL_LOCK_REF,
      Pin3DStyle.ANTIQUE_BANK_VAULT_LOCK_REF,
      Pin3DStyle.CYBER_SPIN_LOCK_REF,
      Pin3DStyle.IRIS_APERTURE_LOCK_REF -> PinKeypadLayoutType.REFERENCE_ROTARY_10_DIAL

    // 0A. Exact 3-Ring Concentric Brushed-Steel Combination Safe Dial (Matches User's Screenshot)
    Pin3DStyle.BRUSHED_STEEL_3RING_SAFE,
    Pin3DStyle.GOLD_BULLION_3RING_VAULT,
    Pin3DStyle.CYBER_NEON_3RING_DIAL,
    Pin3DStyle.SWISS_BANK_SPOKE_HELM,
    Pin3DStyle.EMERALD_RADIUM_NIGHT_SAFE,
    Pin3DStyle.CARBON_FIBER_SUPERCAR_DIAL -> PinKeypadLayoutType.CONCENTRIC_3_RING_SAFE_DIAL

    // 0B. 3D Knurled Horizontal Barrel Tumbler Roller Wheels
    Pin3DStyle.BRIEFCASE_BARREL_TUMBLER,
    Pin3DStyle.TITANIUM_CRYPTEX_BARREL_PRO,
    Pin3DStyle.BRASS_TUMBLER_SAFE -> PinKeypadLayoutType.HORIZONTAL_BARREL_TUMBLER_WHEELS

    // 0C. 3D Perforated Rotary Finger-Hole Safe/Telephone Wheel
    Pin3DStyle.ROTARY_FINGER_DIAL_SAFE,
    Pin3DStyle.VINTAGE_TYPEWRITER_STRIKERS,
    Pin3DStyle.BIOMETRIC_VAULT_DIAL -> PinKeypadLayoutType.CLASSIC_ROTARY_TELEPHONE_WHEEL

    // 0D. 3D Simplex Mechanical Push-Button Safe Chamber
    Pin3DStyle.SIMPLEX_PUSH_BUTTON_LOCK -> PinKeypadLayoutType.SIMPLEX_PUSH_BUTTON_CHAMBER

    // 0E. 3D Levitating Tarot / Spatial Glass Fan Card Deck Layout
    Pin3DStyle.LEVITATING_TAROT_DECK_3D,
    Pin3DStyle.VISION_SPATIAL_GLASS_OS,
    Pin3DStyle.IMPERIAL_DIAMOND_CROWN_VAULT -> PinKeypadLayoutType.TAROT_FAN_CARD_DECK

    // 0F. 3D Crystal Prism Piano Octave Keyboard Layout (7 White + 3 Sharp Keys)
    Pin3DStyle.CRYSTAL_PRISM_PIANO_KEYS,
    Pin3DStyle.DJ_TURNTABLE_MPC_STUDIO -> PinKeypadLayoutType.PIANO_OCTAVE_CRYSTAL_KEYS

    // 0G. 3D Swiss Skeleton Watch 3-Subdial Chronograph Layout
    Pin3DStyle.SWISS_SKELETON_SUBDIALS_3D,
    Pin3DStyle.DAVINCI_PLANETARY_ORRERY,
    Pin3DStyle.BLACK_HOLE_GRAVITY_SPIRAL -> PinKeypadLayoutType.SWISS_CHRONO_3_SUBDIALS

    // 0H. 3D Supercar V12 Carbon Steering Wheel & Paddle Shifter Cockpit Layout
    Pin3DStyle.SUPERCAR_V12_STEERING_WHEEL,
    Pin3DStyle.F35_FIGHTER_HELMET_VISOR,
    Pin3DStyle.HYPERDRIVE_THROTTLE_QUADRANT -> PinKeypadLayoutType.SUPERCAR_STEERING_COCKPIT

    // 0I. 3D Sliding Vault Latch Bolts & High-Voltage Knife-Breaker Rails Layout
    Pin3DStyle.VAULT_SLIDING_BOLT_LATCHES,
    Pin3DStyle.SUBSTATION_BREAKER_SWITCH_GRID,
    Pin3DStyle.HOLO_DNA_HELIX_LADDER -> PinKeypadLayoutType.SLIDING_VAULT_BOLT_RAILS

    // 1. 360-Degree Circular Orbital Wheel Layout
    Pin3DStyle.ORBITAL_WHEEL_360,
    Pin3DStyle.QUANTUM_SPHERE_GYRO,
    Pin3DStyle.CHRONO_TOURBILLON_WATCH,
    Pin3DStyle.SUBWOOFER_BASS_TURBINE,
    Pin3DStyle.RUNIC_CELESTIAL_ASTROLABE,
    Pin3DStyle.ROTARY_VAULT_ORBITAL,
    Pin3DStyle.ROTARY_SAFE_LOCK,
    Pin3DStyle.CONCENTRIC_RING_NESTED,
    Pin3DStyle.BLACK_HOLE_HORIZON,
    Pin3DStyle.COSMIC_STARGATE_PORTAL -> PinKeypadLayoutType.ORBITAL_WHEEL_360

    // 2. 2x5 Panoramic Horizontal Matrix Layout
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER,
    Pin3DStyle.SOUNDWAVE_EQUALIZER_DECK,
    Pin3DStyle.OMEGA_CENTURION_100,
    Pin3DStyle.PILL_CAPSULE_FLOATING,
    Pin3DStyle.CRYPTEX_CYLINDER,
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON,
    Pin3DStyle.SYNTHWAVE_RETRO_SUNSET -> PinKeypadLayoutType.PANORAMIC_2X5

    // 3. Split Left/Right Dual-Wing Cockpit Layout
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS,
    Pin3DStyle.DNA_CRYO_HELIX_CHAMBER,
    Pin3DStyle.ORBITAL_SATELLITE_ARRAY,
    Pin3DStyle.CYBER_HUD_COCKPIT,
    Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK,
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE,
    Pin3DStyle.PULSAR_NEUTRON_BEACON -> PinKeypadLayoutType.SPLIT_DUAL_WINGS

    // 4. Pyramid / Delta Tiered Layout (1, 2-3, 4-5-6, 7-8-9-0)
    Pin3DStyle.PYRAMID_APEX_DELTA,
    Pin3DStyle.EGYPTIAN_GOLD_SCARAB_PYRAMID,
    Pin3DStyle.PRISM_KALEIDOSCOPE_DOME,
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM,
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE -> PinKeypadLayoutType.PYRAMID_DELTA_TIERED

    // 5. Recessed Digital Safe Terminal Box Layout
    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD,
    Pin3DStyle.SUBMARINE_TORPEDO_HATCH_POD,
    Pin3DStyle.STEAMPUNK_PRESSURE_BOILER,
    Pin3DStyle.HYDRAULIC_CLAW_VAULT,
    Pin3DStyle.SEGMENTED_DIGITAL_LED,
    Pin3DStyle.BANK_VAULT_DIAL,
    Pin3DStyle.STEALTH_MILITARY_MATTE,
    Pin3DStyle.CAST_IRON_INDUSTRIAL,
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH,
    Pin3DStyle.HYDRAULIC_PISTON_GATE -> PinKeypadLayoutType.SAFE_TERMINAL_BOX

    // 6. Deep Parabolic Crescent Arc Layout
    Pin3DStyle.HALF_MOON_CRESCENT_ARC,
    Pin3DStyle.LIQUID_MERCURY_MORPH_3D,
    Pin3DStyle.CYBER_LOCOMOTIVE_TURBINE,
    Pin3DStyle.CURVED_ARC_HORIZON,
    Pin3DStyle.SATURN_ICE_RINGS,
    Pin3DStyle.ECLIPSE_DARK_RING -> PinKeypadLayoutType.CRESCENT_DEEP_ARC

    // 7. Isometric 3D Extruded Cube Deck Layout
    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT,
    Pin3DStyle.LASER_CNC_OPTICAL_HEAD,
    Pin3DStyle.FLOATING_GLASS_CUBES,
    Pin3DStyle.OCTAGON_PRISM_BEVEL,
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> PinKeypadLayoutType.ISOMETRIC_CUBE_DECK

    // 8. Diamond Rhombus Cross Formation (1, 2-3, 4-5-6-7, 8-9, 0)
    Pin3DStyle.CYBER_SAMURAI_KATANA_FORGE,
    Pin3DStyle.CYBER_KATANA_SHEATH_SLASH,
    Pin3DStyle.CRYSTAL_THRONE_OBELISK,
    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX,
    Pin3DStyle.HOLO_WIREFRAME_PRISM,
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE -> PinKeypadLayoutType.DIAMOND_RHOMBUS_CROSS

    // 9. Interlocking 3D Honeycomb Hive Cluster Layout
    Pin3DStyle.DRAGON_CORE_DRAKE_SHIELD,
    Pin3DStyle.BIOTECH_CRYO_VEIN_SCANNER,
    Pin3DStyle.NEURAL_BRAIN_CORE_3D,
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.QUANTUM_HEXAGON -> PinKeypadLayoutType.HEXAGON_HIVE_CLUSTER

    // 10. Vertical Twin-Pillar Skyscraper Towers Layout
    Pin3DStyle.NIXIE_VACUUM_TUBE_CONSOLE,
    Pin3DStyle.TESLA_PLASMA_COIL_TOWER,
    Pin3DStyle.MAINFRAME_SERVER_BLADE,
    Pin3DStyle.CYBER_MATRIX_HUD,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> PinKeypadLayoutType.VERTICAL_TWIN_TOWERS

    // 11. Gaming Cross D-Pad & Mecha Controller Layout
    Pin3DStyle.ARCADE_MECHA_DPAD_DECK,
    Pin3DStyle.SEGMENTED_CROSS_ARCADE,
    Pin3DStyle.TITANIUM_ARCADE_PAD,
    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> PinKeypadLayoutType.ARCADE_CROSS_DPAD

    else -> PinKeypadLayoutType.STANDARD_3X4
    }
  }

val Pin3DStyle.indicatorVisualType: PinIndicatorVisualType
  get() = when (this) {
    Pin3DStyle.BRUSHED_STEEL_3RING_SAFE,
    Pin3DStyle.GOLD_BULLION_3RING_VAULT,
    Pin3DStyle.CYBER_NEON_3RING_DIAL,
    Pin3DStyle.ROTARY_FINGER_DIAL_SAFE,
    Pin3DStyle.SIMPLEX_PUSH_BUTTON_LOCK,
    Pin3DStyle.SWISS_BANK_SPOKE_HELM,
    Pin3DStyle.EMERALD_RADIUM_NIGHT_SAFE,
    Pin3DStyle.CARBON_FIBER_SUPERCAR_DIAL -> PinIndicatorVisualType.SAFE_CODE_VERTICAL_PILL

    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD,
    Pin3DStyle.F35_FIGHTER_HELMET_VISOR,
    Pin3DStyle.SUBMARINE_TORPEDO_HATCH_POD,
    Pin3DStyle.MAINFRAME_SERVER_BLADE,
    Pin3DStyle.SEGMENTED_DIGITAL_LED,
    Pin3DStyle.CYBER_MATRIX_HUD,
    Pin3DStyle.CYBER_DECK_GLITCH,
    Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR -> PinIndicatorVisualType.DIGITAL_LCD_SCREEN

    Pin3DStyle.BRIEFCASE_BARREL_TUMBLER,
    Pin3DStyle.TITANIUM_CRYPTEX_BARREL_PRO,
    Pin3DStyle.VINTAGE_TYPEWRITER_STRIKERS,
    Pin3DStyle.VAULT_SLIDING_BOLT_LATCHES,
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER,
    Pin3DStyle.OMEGA_CENTURION_100,
    Pin3DStyle.CRYPTEX_CYLINDER,
    Pin3DStyle.BRASS_TUMBLER_SAFE,
    Pin3DStyle.BANK_VAULT_DIAL -> PinIndicatorVisualType.CRYPTEX_DRUM_ROLLERS

    Pin3DStyle.NIXIE_VACUUM_TUBE_CONSOLE,
    Pin3DStyle.SUBSTATION_BREAKER_SWITCH_GRID,
    Pin3DStyle.TESLA_PLASMA_COIL_TOWER,
    Pin3DStyle.PLASMA_CORE_REACTOR,
    Pin3DStyle.EMP_LIGHTNING_ARC,
    Pin3DStyle.SUB_ZERO_CRYO_CHAMBER -> PinIndicatorVisualType.NIXIE_GLOW_TUBES

    Pin3DStyle.SOUNDWAVE_EQUALIZER_DECK,
    Pin3DStyle.DJ_TURNTABLE_MPC_STUDIO,
    Pin3DStyle.CRYSTAL_PRISM_PIANO_KEYS,
    Pin3DStyle.SUBWOOFER_BASS_TURBINE,
    Pin3DStyle.CYBER_LOCOMOTIVE_TURBINE,
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON,
    Pin3DStyle.ARCADE_MECHA_DPAD_DECK -> PinIndicatorVisualType.EQUALIZER_WAVE_METERS

    Pin3DStyle.CHRONO_TOURBILLON_WATCH,
    Pin3DStyle.SWISS_SKELETON_SUBDIALS_3D,
    Pin3DStyle.DAVINCI_PLANETARY_ORRERY,
    Pin3DStyle.STEAMPUNK_PRESSURE_BOILER,
    Pin3DStyle.HYDRAULIC_CLAW_VAULT,
    Pin3DStyle.TITAN_GEAR_KEYPAD,
    Pin3DStyle.ROTARY_SAFE_LOCK,
    Pin3DStyle.BIOMETRIC_VAULT_DIAL,
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH -> PinIndicatorVisualType.ROTATING_GEAR_COGS

    Pin3DStyle.HALF_MOON_CRESCENT_ARC,
    Pin3DStyle.SUPERCAR_V12_STEERING_WHEEL,
    Pin3DStyle.HYPERDRIVE_THROTTLE_QUADRANT,
    Pin3DStyle.CYBER_KATANA_SHEATH_SLASH,
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS,
    Pin3DStyle.CYBER_SAMURAI_KATANA_FORGE,
    Pin3DStyle.ORBITAL_SATELLITE_ARRAY,
    Pin3DStyle.CYBER_HUD_COCKPIT,
    Pin3DStyle.SYNTHWAVE_RETRO_SUNSET,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE,
    Pin3DStyle.HYDRAULIC_PISTON_GATE,
    Pin3DStyle.STEALTH_MILITARY_MATTE -> PinIndicatorVisualType.NEON_ENERGY_BARS

    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT,
    Pin3DStyle.LEVITATING_TAROT_DECK_3D,
    Pin3DStyle.VISION_SPATIAL_GLASS_OS,
    Pin3DStyle.EGYPTIAN_GOLD_SCARAB_PYRAMID,
    Pin3DStyle.IMPERIAL_DIAMOND_CROWN_VAULT,
    Pin3DStyle.PYRAMID_APEX_DELTA,
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE,
    Pin3DStyle.CRYSTAL_THRONE_OBELISK,
    Pin3DStyle.DRAGON_CORE_DRAKE_SHIELD,
    Pin3DStyle.PRISM_KALEIDOSCOPE_DOME,
    Pin3DStyle.LASER_CNC_OPTICAL_HEAD,
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.QUANTUM_HEXAGON,
    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX,
    Pin3DStyle.OCTAGON_PRISM_BEVEL,
    Pin3DStyle.FLOATING_GLASS_CUBES -> PinIndicatorVisualType.HEX_DIAMOND_CELLS

    Pin3DStyle.ORBITAL_WHEEL_360,
    Pin3DStyle.LIQUID_MERCURY_MORPH_3D,
    Pin3DStyle.HOLO_DNA_HELIX_LADDER,
    Pin3DStyle.BLACK_HOLE_GRAVITY_SPIRAL,
    Pin3DStyle.BIOTECH_CRYO_VEIN_SCANNER,
    Pin3DStyle.CROSSHAIR_RADAR_SONAR,
    Pin3DStyle.QUANTUM_SPHERE_GYRO,
    Pin3DStyle.DNA_CRYO_HELIX_CHAMBER,
    Pin3DStyle.RUNIC_CELESTIAL_ASTROLABE,
    Pin3DStyle.NEURAL_BRAIN_CORE_3D,
    Pin3DStyle.ROTARY_VAULT_ORBITAL,
    Pin3DStyle.STAR_CONSTELLATION_ZODIAC,
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE,
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE -> PinIndicatorVisualType.CONNECTED_LASER_NODES

    else -> PinIndicatorVisualType.CLASSIC_DOTS
  }

/**
 * Interactive 3D Hero Stage at the top of the PIN Lock screen.
 * Static 3D rendering by default; plays ONLY the Special Successful PIN Unlock
 * Key-Moving-Into-Lock & Lock-Opening Animation when [isSuccess] becomes true after genuine verification.
 */
@Composable
fun Realistic3DLockHeroStage(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  lastPressedDigit: String?,
  isError: Boolean = false,
  isSuccess: Boolean = false,
  reducedMotion: Boolean = false,
  appLabel: String? = null,
  stageHeight: androidx.compose.ui.unit.Dp = 185.dp,
  onCycleStyle: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current
  val accentColor = when {
    isError -> StatusAlert
    isSuccess -> StatusArmed
    else -> Color(style.accentColorHex)
  }
  val secondaryColor = Color(style.secondaryAccentHex)

  // Special Successful PIN Unlock Key-and-Lock Animation (Requirement 5)
  // Triggered ONLY when `isSuccess == true` after genuine PIN authentication succeeds.
  val unlockKeyProgress = remember { Animatable(0f) }
  LaunchedEffect(isSuccess, reducedMotion) {
    if (isSuccess) {
      if (reducedMotion) {
        unlockKeyProgress.snapTo(1f)
      } else {
        unlockKeyProgress.snapTo(0f)
        unlockKeyProgress.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
        )
      }
    } else {
      unlockKeyProgress.snapTo(0f)
    }
  }

  // Interactive Key-Tap Reaction Pulse (triggers ONLY when user taps a digit, never idle)
  val tapReactionAnim = remember { Animatable(0f) }
  LaunchedEffect(enteredPin.length, lastPressedDigit) {
    if (enteredPin.isNotEmpty() && !reducedMotion) {
      tapReactionAnim.snapTo(1f)
      tapReactionAnim.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
      )
    } else {
      tapReactionAnim.snapTo(0f)
    }
  }

  val ambientPhase = 0f
  val stepAngle = enteredPin.length * 18f
  val pulseValue = tapReactionAnim.value

  // If this is one of the 10 Reference Image Rotary, Gear & Reactor Lock Styles (131..140),
  // render the exact Reference Image Top Padlock + "Enter PIN" + 4/6 PIN Indicator Dots header!
  if (style.isReferenceRotary10Style()) {
    ReferenceRotaryLockHeroHeader(
      style = style,
      enteredPin = enteredPin,
      expectedPinLength = expectedPinLength,
      isError = isError,
      isSuccess = isSuccess,
      unlockKeyProgress = unlockKeyProgress.value,
      onCycleStyle = onCycleStyle,
      modifier = modifier
    )
    return
  }

  // If this is one of the 20 Live 60fps Background Animation Lock Styles (141..160),
  // render the Live Animated 3D Emblem + Padlock + Glowing PIN Indicators header!
  if (style.isLiveBgAnimated20Style()) {
    LiveAnimated3DLockHeroHeader(
      style = style,
      enteredPin = enteredPin,
      expectedPinLength = expectedPinLength,
      isError = isError,
      isSuccess = isSuccess,
      unlockKeyProgress = unlockKeyProgress.value,
      onCycleStyle = onCycleStyle,
      modifier = modifier
    )
    return
  }

  // If this is one of the 20 Professional Developer & Flagship Minimalist UI Lock Styles (161..180),
  // render the clean IDE/Terminal/Fintech/Flagship OS Header!
  if (style.isProDeveloper20Style()) {
    ProDeveloperLockHeroHeader(
      style = style,
      enteredPin = enteredPin,
      expectedPinLength = expectedPinLength,
      isError = isError,
      isSuccess = isSuccess,
      unlockKeyProgress = unlockKeyProgress.value,
      onCycleStyle = onCycleStyle,
      modifier = modifier
    )
    return
  }

  // If this is one of the 10 Cartoon, Comic Pop-Art, Kawaii Cat, 8-Bit Arcade & Toon Mascot Lock Styles (181..190),
  // render the custom Cartoon Mascot Character + Speech Bubble + Toon PIN Tokens Header!
  if (style.isCartoon10Style()) {
    CartoonLockHeroHeader(
      style = style,
      enteredPin = enteredPin,
      expectedPinLength = expectedPinLength,
      isError = isError,
      isSuccess = isSuccess,
      unlockKeyProgress = unlockKeyProgress.value,
      onCycleStyle = onCycleStyle,
      modifier = modifier
    )
    return
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(24.dp))
      .background(
        when {
          style.isImageStudioSeries -> Brush.verticalGradient(
            colors = listOf(
              Color(0xFF0A1438).copy(alpha = 0.56f),
              Color(0xFF050A22).copy(alpha = 0.64f)
            )
          )
          else -> Brush.verticalGradient(
            colors = listOf(
              Color(0xFF15161B).copy(alpha = 0.72f),
              Color(0xFF090A0D).copy(alpha = 0.80f),
              Color(0xFF121318).copy(alpha = 0.75f)
            )
          )
        }
      )
      .border(
        width = 1.4.dp,
        brush = Brush.linearGradient(
          colors = listOf(
            accentColor.copy(alpha = 0.85f),
            tokens.surfaceBorder,
            secondaryColor.copy(alpha = 0.75f)
          )
        ),
        shape = RoundedCornerShape(24.dp)
      )
      .padding(horizontal = 16.dp, vertical = 12.dp)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Top style pill badge row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF1E3A8A).copy(alpha = 0.75f),
                  Color(0xFF6D28D9).copy(alpha = 0.75f),
                  Color(0xFFBE185D).copy(alpha = 0.75f)
                )
              )
            )
            .border(
              1.dp,
              Brush.horizontalGradient(listOf(accentColor, secondaryColor)),
              RoundedCornerShape(50)
            )
            .then(
              if (onCycleStyle != null) {
                Modifier.clickable { onCycleStyle() }
              } else {
                Modifier
              }
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
          Text(
            text = style.studioCardLabel,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 11.sp
            ),
            color = Color.White
          )
        }

        if (onCycleStyle != null) {
          Text(
            text = "CHANGE STYLE",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onCycleStyle() }
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("btn_cycle_3d_pin_style")
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      if (style.isImageStudioSeries) {
        // 3D Shield & Padlock Stage + Style Atmosphere + Special Key-Moving-Into-Lock Unlock Animation
        val animVal = unlockKeyProgress.value
        val openLockPhase = ((animVal - 0.72f) / 0.28f).coerceIn(0f, 1f)
        val shieldTiltZ = if (isSuccess) (-6f * sin(openLockPhase * PI).toFloat()) else 0f
        val shieldScale = if (isSuccess) (1f + 0.06f * sin(openLockPhase * PI).toFloat()) else 1f

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((stageHeight - 48.dp).coerceAtLeast(94.dp)),
          contentAlignment = Alignment.Center
        ) {
          // 1. Background style-specific 3D atmosphere behind the shield
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .testTag("canvas_3d_pin_stage_${style.storageKey}")
          ) {
            drawImageStudioEmblem3D(
              style = style,
              ambientDeg = ambientPhase,
              pulse = pulseValue,
              enteredCount = enteredPin.length
            )
          }

          // 2. Photorealistic 3D Glowing Shield with Padlock
          Image(
            painter = painterResource(id = R.drawable.hero_shield_padlock_3d),
            contentDescription = "3D Security Shield and Lock",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxSize(0.88f)
              .graphicsLayer {
                rotationZ = shieldTiltZ
                scaleX = shieldScale
                scaleY = shieldScale
              }
          )

          // 3. Special Successful PIN Unlock Key-Moving-Into-Lock & Lock-Opening Overlay
          if (isSuccess && animVal > 0f) {
            Canvas(
              modifier = Modifier
                .fillMaxSize()
                .testTag("canvas_pin_unlock_key_animation")
            ) {
              drawPinSuccessKeyUnlockAnimation(
                progress = animVal,
                primaryAccent = Color(style.accentColorHex),
                secondaryAccent = Color(style.secondaryAccentHex)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = if (isSuccess) "PIN Verified • Unlocking..." else (appLabel ?: "Enter PIN"),
          style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp
          ),
          color = if (isSuccess) StatusArmed else Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Style-Specific 3D PIN Indicator Display (Dots, Digital LCD, 3D Roller Drums, Energy Bars, Hex Cells, Laser Nodes)
        Realistic3DPinIndicatorDisplay(
          style = style,
          enteredPin = enteredPin,
          expectedPinLength = expectedPinLength,
          accentColor = accentColor,
          secondaryColor = secondaryColor
        )
      } else {
        // Custom 3D Models & Procedural Mechanical Viewport (Category 7 3D Models + Mechanical Vaults)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((stageHeight - 36.dp).coerceAtLeast(108.dp)),
          contentAlignment = Alignment.Center
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .testTag("canvas_3d_pin_stage_${style.storageKey}")
          ) {
            val progressRatio = (enteredPin.length.toFloat() / expectedPinLength.coerceAtLeast(4)).coerceIn(0f, 1f)
            when (style) {
              Pin3DStyle.BANK_VAULT_DIAL -> draw3DBankVaultStage(
                ambientDeg = ambientPhase,
                wheelDeg = stepAngle,
                pulse = pulseValue,
                progress = progressRatio,
                accent = accentColor,
                enteredCount = enteredPin.length,
                maxCount = expectedPinLength
              )
              Pin3DStyle.TITAN_GEAR_KEYPAD -> draw3DTitanGearStage(
                ambientDeg = ambientPhase,
                wheelDeg = stepAngle,
                pulse = pulseValue,
                progress = progressRatio,
                accent = accentColor
              )
              Pin3DStyle.ARC_REACTOR_CORE -> draw3DArcReactorStage(
                ambientDeg = ambientPhase,
                pulse = pulseValue,
                progress = progressRatio,
                accent = accentColor,
                enteredCount = enteredPin.length
              )
              Pin3DStyle.FLOATING_GLASS_CUBES -> draw3DFloatingCubesStage(
                ambientDeg = ambientPhase,
                pulse = pulseValue,
                progress = progressRatio,
                accent = accentColor,
                enteredCount = enteredPin.length,
                maxCount = expectedPinLength
              )
              Pin3DStyle.ROTARY_SAFE_LOCK -> draw3DRotarySafeStage(
                wheelDeg = stepAngle,
                pulse = pulseValue,
                accent = accentColor,
                lastDigit = lastPressedDigit
              )
              Pin3DStyle.CRYPTEX_CYLINDER -> draw3DCryptexStage(
                enteredPin = enteredPin,
                expectedLength = expectedPinLength,
                pulse = pulseValue,
                accent = accentColor
              )
              Pin3DStyle.HONEYCOMB_ARMOR -> draw3DHoneycombStage(
                ambientDeg = ambientPhase,
                pulse = pulseValue,
                progress = progressRatio,
                accent = accentColor,
                enteredCount = enteredPin.length
              )
              Pin3DStyle.CYBER_HUD_COCKPIT -> draw3DCyberHudStage(
                ambientDeg = ambientPhase,
                wheelDeg = stepAngle,
                pulse = pulseValue,
                accent = accentColor,
                progress = progressRatio
              )
              Pin3DStyle.SCRAMBLED_3D_MATRIX -> draw3DScrambledMatrixStage(
                ambientDeg = ambientPhase,
                pulse = pulseValue,
                accent = accentColor,
                enteredCount = enteredPin.length,
                maxCount = expectedPinLength
              )
              else -> drawCustomArchitectural3DStage(
                style = style,
                accent = accentColor,
                secondary = secondaryColor,
                enteredPin = enteredPin,
                expectedLength = expectedPinLength,
                progress = progressRatio
              )
            }
          }

          if (isSuccess && unlockKeyProgress.value > 0f) {
            Canvas(
              modifier = Modifier
                .fillMaxSize()
                .testTag("canvas_pin_unlock_key_animation")
            ) {
              drawPinSuccessKeyUnlockAnimation(
                progress = unlockKeyProgress.value,
                primaryAccent = accentColor,
                secondaryAccent = secondaryColor
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = when {
            isSuccess -> "PIN Verified • Unlocking..."
            style.category == PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS -> "Enter Safe Code"
            else -> (appLabel ?: style.title)
          },
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = if (style.category == PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS) FontWeight.SemiBold else FontWeight.ExtraBold,
            fontSize = if (style.category == PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS) 20.sp else 14.sp,
            letterSpacing = 0.8.sp
          ),
          color = when {
            isSuccess -> StatusArmed
            style.category == PinStyleCategory.REALISTIC_SAFE_DIALS_AND_MECHANISMS -> accentColor
            else -> Color.White
          }
        )

        Spacer(modifier = Modifier.height(6.dp))

        Realistic3DPinIndicatorDisplay(
          style = style,
          enteredPin = enteredPin,
          expectedPinLength = expectedPinLength,
          accentColor = accentColor,
          secondaryColor = secondaryColor
        )
      }
    }
  }
}

@Composable
fun Realistic3DPinIndicatorDisplay(
  style: Pin3DStyle,
  enteredPin: String,
  expectedPinLength: Int,
  accentColor: Color,
  secondaryColor: Color
) {
  val totalSlots = expectedPinLength.coerceAtLeast(enteredPin.length).coerceIn(4, 8)
  when (style.indicatorVisualType) {
    // 1. Digital Bank/Hotel Safe 7-Segment LCD Screen Box: [ * * - - ] ARMED
    PinIndicatorVisualType.DIGITAL_LCD_SCREEN -> {
      Box(
        modifier = Modifier
          .fillMaxWidth(0.86f)
          .height(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF02100E), Color(0xFF041E19), Color(0xFF020C0A))
            )
          )
          .border(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(listOf(accentColor, Color.White.copy(alpha = 0.7f), secondaryColor)),
            shape = RoundedCornerShape(10.dp)
          )
          .padding(horizontal = 12.dp)
          .testTag("pin_indicator_3d_slots"),
        contentAlignment = Alignment.Center
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (enteredPin.isEmpty()) "LOCKED" else "CODE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.sp
            ),
            color = accentColor.copy(alpha = 0.85f)
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in 0 until totalSlots) {
              val isFilled = i < enteredPin.length
              val charText = if (isFilled) "★" else "—"
              Text(
                text = charText,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 14.sp
                ),
                color = if (isFilled) Color.White else accentColor.copy(alpha = 0.45f)
              )
            }
          }
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (enteredPin.isNotEmpty()) StatusArmed else accentColor)
          )
        }
      }
    }

    // 2. 4 Rotating 3D Cylindrical Mechanical Number Tumbler Drums
    PinIndicatorVisualType.CRYPTEX_DRUM_ROLLERS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          val drumChar = if (isFilled) enteredPin[i].toString() else "0"
          Box(
            modifier = Modifier
              .size(width = 30.dp, height = 34.dp)
              .shadow(if (isFilled) 8.dp else 2.dp, RoundedCornerShape(6.dp), ambientColor = accentColor)
              .clip(RoundedCornerShape(6.dp))
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0xFF080B12),
                    if (isFilled) accentColor.copy(alpha = 0.42f) else Color(0xFF1E2638),
                    Color(0xFF080B12)
                  )
                )
              )
              .border(
                width = if (isFilled) 1.6.dp else 1.dp,
                color = if (isFilled) accentColor else secondaryColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(6.dp)
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = if (isFilled) "●" else drumChar,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
              ),
              color = if (isFilled) Color.White else Color.White.copy(alpha = 0.38f)
            )
          }
        }
      }
    }

    // 3. Glowing Segmented Plasma / Laser Energy Bars (▬ ▬ ▬ ▬)
    PinIndicatorVisualType.NEON_ENERGY_BARS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          Box(
            modifier = Modifier
              .size(width = 32.dp, height = 10.dp)
              .shadow(if (isFilled) 10.dp else 0.dp, CutCornerShape(3.dp), ambientColor = accentColor)
              .clip(CutCornerShape(3.dp))
              .background(
                if (isFilled) {
                  Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor))
                } else {
                  Brush.horizontalGradient(listOf(Color(0xFF0E1738), Color(0xFF090F24)))
                }
              )
              .border(
                width = 1.2.dp,
                color = if (isFilled) Color.White else accentColor.copy(alpha = 0.55f),
                shape = CutCornerShape(3.dp)
              )
          )
        }
      }
    }

    // 4. 3D Hexagonal / Isometric Prism Cells (⬡ ⬡ ⬡ ⬡)
    PinIndicatorVisualType.HEX_DIAMOND_CELLS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          Box(
            modifier = Modifier
              .size(20.dp)
              .shadow(if (isFilled) 8.dp else 0.dp, CutCornerShape(percent = 50), ambientColor = accentColor)
              .clip(CutCornerShape(percent = 50))
              .background(
                if (isFilled) {
                  Brush.linearGradient(listOf(Color.White, accentColor, secondaryColor))
                } else {
                  Brush.linearGradient(listOf(Color(0xFF0B132B), Color(0xFF060A18)))
                }
              )
              .border(
                width = 1.5.dp,
                color = if (isFilled) Color.White else accentColor.copy(alpha = 0.65f),
                shape = CutCornerShape(percent = 50)
              )
          )
        }
      }
    }

    // 5. Connected Laser Orbital Nodes (●━━●━━○━━○)
    PinIndicatorVisualType.CONNECTED_LASER_NODES -> {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .background(
                if (isFilled) {
                  Brush.radialGradient(listOf(Color.White, accentColor, secondaryColor))
                } else {
                  Brush.radialGradient(listOf(Color(0xFF0A122C), Color(0xFF050918)))
                }
              )
              .border(1.5.dp, if (isFilled) Color.White else accentColor.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            if (isFilled) {
              Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.White))
            }
          }
          if (i < totalSlots - 1) {
            val linkActive = i + 1 < enteredPin.length
            Box(
              modifier = Modifier
                .width(16.dp)
                .height(2.5.dp)
                .background(
                  if (linkActive) accentColor else accentColor.copy(alpha = 0.28f)
                )
            )
          }
        }
      }
    }

    // 6. 3D Glass Vacuum Nixie Glow Tubes (4 vertical glass bulbs with glowing filament cages)
    PinIndicatorVisualType.NIXIE_GLOW_TUBES -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          val tubeDigit = if (isFilled) enteredPin[i].toString() else "8"
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(width = 26.dp, height = 34.dp)
                .shadow(if (isFilled) 10.dp else 0.dp, RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp, bottomStart = 4.dp, bottomEnd = 4.dp), ambientColor = accentColor)
                .clip(RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                .background(
                  Brush.verticalGradient(
                    listOf(
                      Color(0xFF1A1008).copy(alpha = 0.85f),
                      if (isFilled) accentColor.copy(alpha = 0.45f) else Color(0xFF0A0E1C),
                      Color(0xFF080A14)
                    )
                  )
                )
                .border(
                  width = 1.3.dp,
                  color = if (isFilled) Color.White else accentColor.copy(alpha = 0.55f),
                  shape = RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (isFilled) "★" else tubeDigit,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Black,
                  fontSize = 13.sp
                ),
                color = if (isFilled) Color(0xFFFFD166) else accentColor.copy(alpha = 0.25f)
              )
            }
            // Copper socket base
            Box(
              modifier = Modifier
                .size(width = 22.dp, height = 4.dp)
                .background(Brush.horizontalGradient(listOf(Color(0xFF78350F), accentColor, Color(0xFF78350F))))
            )
          }
        }
      }
    }

    // 7. 3D Sonic / Biometric Equalizer Spectrum Columns (4 multi-bar vertical meters)
    PinIndicatorVisualType.EQUALIZER_WAVE_METERS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (bar in 3 downTo 1) {
              val lit = isFilled || bar == 1
              Box(
                modifier = Modifier
                  .size(width = 24.dp, height = 6.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(
                    if (isFilled) {
                      when (bar) {
                        3 -> secondaryColor
                        2 -> accentColor
                        else -> Color.White
                      }
                    } else if (lit) {
                      accentColor.copy(alpha = 0.32f)
                    } else {
                      Color(0xFF0B132B)
                    }
                  )
                  .border(
                    0.8.dp,
                    if (isFilled) Color.White.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.35f),
                    RoundedCornerShape(2.dp)
                  )
              )
            }
          }
        }
      }
    }

    // 8. 4 Interlocking 3D Mechanical Gear Cogs (⚙ ⚙ ⚙ ⚙)
    PinIndicatorVisualType.ROTATING_GEAR_COGS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          Canvas(modifier = Modifier.size(26.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rad = size.minDimension * 0.38f
            for (t in 0 until 8) {
              val a = (t * 45f) * (PI / 180f).toFloat()
              drawLine(
                color = if (isFilled) accentColor else accentColor.copy(alpha = 0.4f),
                start = Offset(c.x + cos(a) * (rad * 0.7f), c.y + sin(a) * (rad * 0.7f)),
                end = Offset(c.x + cos(a) * (rad * 1.18f), c.y + sin(a) * (rad * 1.18f)),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Square
              )
            }
            drawCircle(
              brush = Brush.radialGradient(
                if (isFilled) listOf(Color.White, accentColor, secondaryColor)
                else listOf(Color(0xFF1E293B), Color(0xFF090D16))
              ),
              radius = rad,
              center = c
            )
            drawCircle(
              color = if (isFilled) Color.White else accentColor.copy(alpha = 0.6f),
              radius = rad,
              center = c,
              style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(color = Color(0xFF060912), radius = rad * 0.35f, center = c)
          }
        }
      }
    }

    // 8B. Safe Code Vertical Silver Pill Readout ([ 8 | 5 | 2 ] Alignment Window Capsule)
    PinIndicatorVisualType.SAFE_CODE_VERTICAL_PILL -> {
      val defaultCombo = listOf("8", "5", "2", "0", "4", "9", "1", "7")
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF272A30), Color(0xFF121418), Color(0xFF22252B))
            )
          )
          .border(
            width = 2.dp,
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF94A3B8), Color.White)),
            shape = RoundedCornerShape(50)
          )
          .padding(horizontal = 14.dp, vertical = 4.dp)
          .testTag("pin_indicator_3d_slots")
      ) {
        Text(
          text = "SAFE",
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
          ),
          color = accentColor
        )
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          val dispChar = if (isFilled) enteredPin[i].toString() else defaultCombo[i % defaultCombo.size]
          Box(
            modifier = Modifier
              .size(width = 22.dp, height = 22.dp)
              .clip(CircleShape)
              .background(if (isFilled) accentColor.copy(alpha = 0.28f) else Color(0xFF0B0D10))
              .border(
                width = 1.2.dp,
                color = if (isFilled) accentColor else Color.White.copy(alpha = 0.65f),
                shape = CircleShape
              ),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = dispChar,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              ),
              color = if (isFilled) accentColor else Color.White
            )
          }
        }
      }
    }

    // 9. Classic 3D Glowing Spheres (Signature 1..10 & Luxury Styles)
    PinIndicatorVisualType.CLASSIC_DOTS -> {
      Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.testTag("pin_indicator_3d_slots")
      ) {
        for (i in 0 until totalSlots) {
          val isFilled = i < enteredPin.length
          StyleSpecificPinDot(
            style = style,
            dotIndex = i,
            isFilled = isFilled,
            accentColor = accentColor,
            secondaryColor = secondaryColor
          )
        }
      }
    }
  }
}

/**
 * Draws the 10 bespoke 3D Hardware & Architectural Models for Category 7 (IDs 71..80):
 * - 71 ORBITAL_WHEEL_360: 3D Gyroscopic Ring Sphere Lock
 * - 72 HOTEL_DIGITAL_SAFE_LCD: Armored Digital Bank Safe Vault Housing with LED Matrix
 * - 73 SPLIT_ERGONOMIC_WINGS: Twin-Turbine 3D Mecha Lock Core
 * - 74 CRYPTEX_DRUM_TUMBLER: 4-Barrel 3D Brass/Titanium Cryptex Cylinder Lock
 * - 75 HALF_MOON_CRESCENT_ARC: 3D Levitating Planetary Crescent Sphere & Corona
 * - 76 ISOMETRIC_3D_CUBE_VAULT: 3D Shaded Isometric Hypercube (Tesseract) Lock
 * - 77 CROSSHAIR_RADAR_SONAR: 3D Naval Tactical Sonar Radar Hemisphere Dome
 * - 78 PYRAMID_APEX_DELTA: 3D Illuminated Cyber Pyramid with Levitating Capstone
 * - 79 HOLOGRAM_PROJECTOR_STAGE: 3D Bottom-Up Holographic Laser Emitter Pedestal
 * - 80 QUANTUM_SPHERE_GYRO: 3D Multi-Axis Quantum Gyroscope Atom Core
 */
fun DrawScope.drawCustomArchitectural3DStage(
  style: Pin3DStyle,
  accent: Color,
  secondary: Color,
  enteredPin: String,
  expectedLength: Int,
  progress: Float
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.42f

  // Volumetric aura
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(accent.copy(alpha = 0.32f), secondary.copy(alpha = 0.16f), Color.Transparent),
      center = Offset(cx, cy),
      radius = r * 1.45f
    ),
    radius = r * 1.45f,
    center = Offset(cx, cy)
  )

  when (style) {
    Pin3DStyle.ORBITAL_WHEEL_360 -> {
      // 3D Multi-Ring Gyroscopic Click-Wheel Core
      drawCircle(Color.Black.copy(alpha = 0.55f), radius = r * 1.05f, center = Offset(cx, cy + 4.dp.toPx()))
      drawCircle(
        brush = Brush.sweepGradient(listOf(accent, secondary, Color.White, accent)),
        radius = r * 0.98f,
        center = Offset(cx, cy),
        style = Stroke(width = 5.dp.toPx())
      )
      for (i in 0 until 24) {
        val ang = (i * 15f) * (PI / 180f).toFloat()
        drawLine(
          color = if (i % 2 == 0) Color.White else accent,
          start = Offset(cx + cos(ang) * (r * 0.78f), cy + sin(ang) * (r * 0.78f)),
          end = Offset(cx + cos(ang) * (r * 0.92f), cy + sin(ang) * (r * 0.92f)),
          strokeWidth = if (i % 6 == 0) 2.5.dp.toPx() else 1.2.dp.toPx()
        )
      }
      // Tilted 3D gyro ovals
      drawOval(
        color = secondary.copy(alpha = 0.85f),
        topLeft = Offset(cx - r * 0.85f, cy - r * 0.38f),
        size = Size(r * 1.7f, r * 0.76f),
        style = Stroke(width = 2.2.dp.toPx())
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, accent, Color(0xFF06102A))),
        radius = r * 0.34f,
        center = Offset(cx, cy)
      )
    }

    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD -> {
      // 3D Armored Digital Safe Door Head with Twin Steel Bolts & Handle Wheel
      val boxW = r * 2.5f
      val boxH = r * 1.45f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF283446), Color(0xFF0F1622), Color(0xFF1E293B))),
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(14.dp.toPx())
      )
      drawRoundRect(
        brush = Brush.linearGradient(listOf(accent, Color.White.copy(alpha = 0.6f), secondary)),
        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
        size = Size(boxW, boxH),
        cornerRadius = CornerRadius(14.dp.toPx()),
        style = Stroke(width = 2.2.dp.toPx())
      )
      // Left 3D Safe Spoke Wheel
      val wheelCenter = Offset(cx - boxW * 0.25f, cy)
      drawCircle(Color(0xFF090D16), radius = r * 0.48f, center = wheelCenter)
      drawCircle(accent, radius = r * 0.48f, center = wheelCenter, style = Stroke(width = 2.5.dp.toPx()))
      for (i in 0 until 3) {
        val ang = (i * 120f - 30f) * (PI / 180f).toFloat()
        drawLine(Color.White, wheelCenter, Offset(wheelCenter.x + cos(ang) * (r * 0.42f), wheelCenter.y + sin(ang) * (r * 0.42f)), 3.dp.toPx(), StrokeCap.Round)
      }
      // Right Recessed Digital LED Readout Window
      val lcdLeft = cx - boxW * 0.02f
      val lcdW = boxW * 0.44f
      val lcdH = boxH * 0.54f
      drawRoundRect(
        color = Color(0xFF021610),
        topLeft = Offset(lcdLeft, cy - lcdH / 2f),
        size = Size(lcdW, lcdH),
        cornerRadius = CornerRadius(6.dp.toPx())
      )
      drawRoundRect(
        color = accent,
        topLeft = Offset(lcdLeft, cy - lcdH / 2f),
        size = Size(lcdW, lcdH),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx())
      )
      // Simulated 7-segment bars inside safe LCD
      for (slot in 0 until 4) {
        val sx = lcdLeft + 10.dp.toPx() + slot * (lcdW * 0.21f)
        val active = slot < enteredPin.length
        drawRoundRect(
          color = if (active) accent else accent.copy(alpha = 0.25f),
          topLeft = Offset(sx, cy - 6.dp.toPx()),
          size = Size(8.dp.toPx(), 12.dp.toPx()),
          cornerRadius = CornerRadius(2.dp.toPx())
        )
      }
    }

    Pin3DStyle.SPLIT_ERGONOMIC_WINGS -> {
      // Twin-Turbine 3D Mecha Cockpit Core
      val leftWing = Offset(cx - r * 0.85f, cy)
      val rightWing = Offset(cx + r * 0.85f, cy)
      drawLine(accent, leftWing, rightWing, strokeWidth = 4.dp.toPx())
      listOf(leftWing, rightWing).forEach { wCenter ->
        drawCircle(Color(0xFF0B132B), radius = r * 0.52f, center = wCenter)
        drawCircle(secondary, radius = r * 0.52f, center = wCenter, style = Stroke(width = 2.5.dp.toPx()))
        for (b in 0 until 6) {
          val a = (b * 60f) * (PI / 180f).toFloat()
          drawLine(accent, wCenter, Offset(wCenter.x + cos(a) * (r * 0.44f), wCenter.y + sin(a) * (r * 0.44f)), 2.dp.toPx())
        }
      }
      // Center hexagonal reactor shield
      val hex = createHexagonPath(Offset(cx, cy), r * 0.62f)
      drawPath(hex, Brush.radialGradient(listOf(Color.White, accent, Color(0xFF09122C)), center = Offset(cx, cy), radius = r * 0.65f))
      drawPath(hex, Color.White, style = Stroke(width = 2.dp.toPx()))
    }

    Pin3DStyle.CRYPTEX_DRUM_TUMBLER -> {
      // 3D Da Vinci Cylindrical Cryptex Barrel Assembly
      draw3DCryptexStage(
        enteredPin = enteredPin,
        expectedLength = expectedLength,
        pulse = 0f,
        accent = accent
      )
    }

    Pin3DStyle.HALF_MOON_CRESCENT_ARC -> {
      // 3D Levitating Planetary Crescent Sphere & Solar Corona
      drawCircle(
        brush = Brush.radialGradient(listOf(secondary.copy(alpha = 0.6f), accent.copy(alpha = 0.3f), Color.Transparent)),
        radius = r * 1.25f,
        center = Offset(cx, cy)
      )
      drawCircle(
        brush = Brush.linearGradient(listOf(accent, secondary, Color(0xFF1E1040))),
        radius = r * 0.82f,
        center = Offset(cx, cy)
      )
      // Shadow sphere carving out the 3D crescent moon
      drawCircle(
        color = Color(0xFF070516),
        radius = r * 0.70f,
        center = Offset(cx + r * 0.28f, cy - r * 0.14f)
      )
      // Orbital ring around crescent planet
      drawOval(
        brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White, secondary, Color.Transparent)),
        topLeft = Offset(cx - r * 1.35f, cy - r * 0.25f),
        size = Size(r * 2.7f, r * 0.5f),
        style = Stroke(width = 2.5.dp.toPx())
      )
    }

    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT -> {
      // 3D Shaded Isometric Extruded Hypercube (Tesseract)
      for (layer in listOf(r * 0.92f to 0.45f, r * 0.56f to 0.95f)) {
        val cr = layer.first
        val alpha = layer.second
        val topFace = Path().apply {
          moveTo(cx, cy - cr)
          lineTo(cx + cr * 0.86f, cy - cr * 0.5f)
          lineTo(cx, cy)
          lineTo(cx - cr * 0.86f, cy - cr * 0.5f)
          close()
        }
        val leftFace = Path().apply {
          moveTo(cx - cr * 0.86f, cy - cr * 0.5f)
          lineTo(cx, cy)
          lineTo(cx, cy + cr)
          lineTo(cx - cr * 0.86f, cy + cr * 0.5f)
          close()
        }
        val rightFace = Path().apply {
          moveTo(cx, cy)
          lineTo(cx + cr * 0.86f, cy - cr * 0.5f)
          lineTo(cx + cr * 0.86f, cy + cr * 0.5f)
          lineTo(cx, cy + cr)
          close()
        }
        drawPath(topFace, accent.copy(alpha = 0.55f * alpha))
        drawPath(leftFace, secondary.copy(alpha = 0.45f * alpha))
        drawPath(rightFace, Color(0xFF0D1B3E).copy(alpha = 0.85f * alpha))
        drawPath(topFace, Color.White.copy(alpha = alpha), style = Stroke(width = 1.8.dp.toPx()))
        drawPath(leftFace, accent.copy(alpha = alpha), style = Stroke(width = 1.5.dp.toPx()))
        drawPath(rightFace, secondary.copy(alpha = alpha), style = Stroke(width = 1.5.dp.toPx()))
      }
    }

    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> {
      // 3D Naval Sonar / Radar Hemisphere Dome
      drawCircle(Color(0xFF031810), radius = r * 0.96f, center = Offset(cx, cy))
      for (ring in 1..3) {
        drawCircle(
          color = accent.copy(alpha = 0.35f + ring * 0.15f),
          radius = r * (ring * 0.32f),
          center = Offset(cx, cy),
          style = Stroke(width = 1.4.dp.toPx())
        )
      }
      drawLine(accent.copy(alpha = 0.6f), Offset(cx - r, cy), Offset(cx + r, cy), 1.4.dp.toPx())
      drawLine(accent.copy(alpha = 0.6f), Offset(cx, cy - r), Offset(cx, cy + r), 1.4.dp.toPx())
      // Radar sweep cone
      drawArc(
        brush = Brush.sweepGradient(listOf(Color.Transparent, accent.copy(alpha = 0.55f), Color.White)),
        startAngle = -60f,
        sweepAngle = 65f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.94f, cy - r * 0.94f),
        size = Size(r * 1.88f, r * 1.88f)
      )
      // Glowing target blips
      drawCircle(Color.White, radius = 3.5.dp.toPx(), center = Offset(cx + r * 0.42f, cy - r * 0.35f))
      drawCircle(secondary, radius = 4.dp.toPx(), center = Offset(cx - r * 0.48f, cy + r * 0.28f))
    }

    Pin3DStyle.PYRAMID_APEX_DELTA -> {
      // 3D Illuminated Cyber Pyramid with Levitating Golden-Cyan Apex Capstone
      val apex = Offset(cx, cy - r * 0.92f)
      val leftBase = Offset(cx - r * 1.05f, cy + r * 0.68f)
      val centerBase = Offset(cx, cy + r * 0.92f)
      val rightBase = Offset(cx + r * 1.05f, cy + r * 0.68f)

      val leftSide = Path().apply {
        moveTo(apex.x, apex.y)
        lineTo(leftBase.x, leftBase.y)
        lineTo(centerBase.x, centerBase.y)
        close()
      }
      val rightSide = Path().apply {
        moveTo(apex.x, apex.y)
        lineTo(centerBase.x, centerBase.y)
        lineTo(rightBase.x, rightBase.y)
        close()
      }
      drawPath(leftSide, Brush.linearGradient(listOf(accent.copy(alpha = 0.65f), Color(0xFF1E1408))))
      drawPath(rightSide, Brush.linearGradient(listOf(secondary.copy(alpha = 0.55f), Color(0xFF0A1628))))
      drawPath(leftSide, Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.dp.toPx()))
      drawPath(rightSide, accent, style = Stroke(width = 2.dp.toPx()))
      // Glowing all-seeing cyber core inside pyramid
      drawCircle(Color.White, radius = r * 0.16f, center = Offset(cx, cy + r * 0.08f))
    }

    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> {
      // 3D Bottom-Up Holographic Emitter Pedestal & Volumetric Light Cone
      val baseY = cy + r * 0.78f
      drawOval(
        brush = Brush.horizontalGradient(listOf(accent, Color.White, secondary)),
        topLeft = Offset(cx - r * 0.75f, baseY - r * 0.18f),
        size = Size(r * 1.5f, r * 0.36f)
      )
      val cone = Path().apply {
        moveTo(cx - r * 0.65f, baseY)
        lineTo(cx - r * 1.15f, cy - r * 0.75f)
        lineTo(cx + r * 1.15f, cy - r * 0.75f)
        lineTo(cx + r * 0.65f, baseY)
        close()
      }
      drawPath(
        path = cone,
        brush = Brush.verticalGradient(listOf(secondary.copy(alpha = 0.08f), accent.copy(alpha = 0.38f)))
      )
      // Floating hologram wireframe padlock in mid-air
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - r * 0.32f, cy - r * 0.22f),
        size = Size(r * 0.64f, r * 0.52f),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
      )
      drawArc(
        color = accent,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.22f, cy - r * 0.55f),
        size = Size(r * 0.44f, r * 0.50f),
        style = Stroke(width = 2.2.dp.toPx())
      )
    }

    Pin3DStyle.QUANTUM_SPHERE_GYRO -> {
      // 3D Multi-Axis Quantum Gyroscope Atom Sphere
      for (angle in listOf(0f, 60f, 120f)) {
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
          drawOval(
            brush = Brush.linearGradient(listOf(accent, Color.White, secondary)),
            topLeft = Offset(cx - r * 1.05f, cy - r * 0.36f),
            size = Size(r * 2.1f, r * 0.72f),
            style = Stroke(width = 2.2.dp.toPx())
          )
        }
      }
      drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, accent, secondary, Color.Transparent)),
        radius = r * 0.42f,
        center = Offset(cx, cy)
      )
    }

    // =========================================================================
    // CATEGORY 8 & 9: 20 NEW BESPOKE 3D HARDWARE MODELS (IDs 81..100)
    // =========================================================================
    Pin3DStyle.NIXIE_VACUUM_TUBE_CONSOLE -> {
      // 3D Glass Vacuum Nixie Tube Array on Copper Busbar
      val tubeCount = 3
      val spacing = r * 0.85f
      for (i in -1..1) {
        val tx = cx + i * spacing
        val tubeW = r * 0.56f
        val tubeH = r * 1.35f
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(secondary.copy(alpha = 0.25f), accent.copy(alpha = 0.38f), Color(0xFF140B04))),
          topLeft = Offset(tx - tubeW / 2f, cy - tubeH / 2f),
          size = Size(tubeW, tubeH),
          cornerRadius = CornerRadius(tubeW / 2f)
        )
        drawRoundRect(
          color = Color.White.copy(alpha = 0.8f),
          topLeft = Offset(tx - tubeW / 2f, cy - tubeH / 2f),
          size = Size(tubeW, tubeH),
          cornerRadius = CornerRadius(tubeW / 2f),
          style = Stroke(width = 1.8.dp.toPx())
        )
        // Glowing cathode filament coil inside glass tube
        drawCircle(
          brush = Brush.radialGradient(listOf(Color.White, accent, Color.Transparent)),
          radius = tubeW * 0.42f,
          center = Offset(tx, cy)
        )
        // Copper base collar
        drawRect(
          color = accent,
          topLeft = Offset(tx - tubeW * 0.45f, cy + tubeH * 0.35f),
          size = Size(tubeW * 0.9f, r * 0.22f)
        )
      }
    }

    Pin3DStyle.CYBER_SAMURAI_KATANA_FORGE -> {
      // Crossed 3D Plasma Katana Blades + Armored Mecha Crest
      drawLine(
        brush = Brush.linearGradient(listOf(Color.White, accent, secondary)),
        start = Offset(cx - r * 1.25f, cy + r * 0.85f),
        end = Offset(cx + r * 1.25f, cy - r * 0.85f),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawLine(
        brush = Brush.linearGradient(listOf(Color.White, secondary, accent)),
        start = Offset(cx + r * 1.25f, cy + r * 0.85f),
        end = Offset(cx - r * 1.25f, cy - r * 0.85f),
        strokeWidth = 5.dp.toPx(),
        cap = StrokeCap.Round
      )
      // Central Diamond Samurai Crest
      val crest = Path().apply {
        moveTo(cx, cy - r * 0.78f)
        lineTo(cx + r * 0.68f, cy)
        lineTo(cx, cy + r * 0.78f)
        lineTo(cx - r * 0.68f, cy)
        close()
      }
      drawPath(crest, Brush.verticalGradient(listOf(accent, Color(0xFF180814), secondary)))
      drawPath(crest, Color.White, style = Stroke(width = 2.2.dp.toPx()))
    }

    Pin3DStyle.CHRONO_TOURBILLON_WATCH -> {
      // 3D Swiss Mechanical Tourbillon Watch Escapement Cage
      drawCircle(Color(0xFF0A0E1A), radius = r * 1.02f, center = Offset(cx, cy))
      drawCircle(accent, radius = r * 1.02f, center = Offset(cx, cy), style = Stroke(width = 4.dp.toPx()))
      drawMechanicalGear3D(Offset(cx - r * 0.35f, cy), r * 0.48f, 10, 15f, accent, Color.White)
      drawMechanicalGear3D(Offset(cx + r * 0.35f, cy), r * 0.42f, 8, -20f, secondary, Color.White)
      // Tourbillon bridge bar & ruby jewel bearing
      drawLine(Color.White, Offset(cx - r * 0.9f, cy), Offset(cx + r * 0.9f, cy), 3.dp.toPx(), StrokeCap.Round)
      drawCircle(Color(0xFFF43F5E), radius = r * 0.16f, center = Offset(cx, cy))
    }

    Pin3DStyle.SOUNDWAVE_EQUALIZER_DECK -> {
      // 3D Studio Spectrum Visualizer Bars in Semi-Circular Dome
      val bars = 11
      val totalW = r * 2.2f
      val startX = cx - totalW / 2f
      for (b in 0 until bars) {
        val bx = startX + b * (totalW / (bars - 1))
        val distFromCenter = kotlin.math.abs(b - 5) / 5f
        val barH = r * (1.45f - distFromCenter * 0.85f)
        drawLine(
          brush = Brush.verticalGradient(listOf(Color.White, secondary, accent)),
          start = Offset(bx, cy + barH / 2f),
          end = Offset(bx, cy - barH / 2f),
          strokeWidth = 5.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
    }

    Pin3DStyle.TESLA_PLASMA_COIL_TOWER -> {
      // Twin 3D Copper Tesla Coils Shooting Lightning Arcs to Central Orb
      val leftX = cx - r * 0.95f
      val rightX = cx + r * 0.95f
      listOf(leftX, rightX).forEach { tx ->
        drawRoundRect(
          color = Color(0xFF28183E),
          topLeft = Offset(tx - r * 0.22f, cy - r * 0.55f),
          size = Size(r * 0.44f, r * 1.25f),
          cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawCircle(secondary, radius = r * 0.32f, center = Offset(tx, cy - r * 0.62f))
      }
      // High-voltage lightning arcs to center plasma sphere
      val bolt = Path().apply {
        moveTo(leftX, cy - r * 0.62f)
        lineTo(cx - r * 0.42f, cy - r * 0.25f)
        lineTo(cx, cy)
        lineTo(cx + r * 0.42f, cy - r * 0.32f)
        lineTo(rightX, cy - r * 0.62f)
      }
      drawPath(bolt, Color.White, style = Stroke(width = 2.5.dp.toPx()))
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, secondary)), radius = r * 0.36f, center = Offset(cx, cy))
    }

    Pin3DStyle.DNA_CRYO_HELIX_CHAMBER -> {
      // 3D Glass Bio-Cryo Cylinder with Double-Helix Strands
      val cylW = r * 1.35f
      val cylH = r * 1.65f
      drawRoundRect(
        color = accent.copy(alpha = 0.16f),
        topLeft = Offset(cx - cylW / 2f, cy - cylH / 2f),
        size = Size(cylW, cylH),
        cornerRadius = CornerRadius(18.dp.toPx())
      )
      drawRoundRect(
        color = accent,
        topLeft = Offset(cx - cylW / 2f, cy - cylH / 2f),
        size = Size(cylW, cylH),
        cornerRadius = CornerRadius(18.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
      )
      for (rung in -3..3) {
        val ry = cy + rung * (r * 0.20f)
        val wave = sin(rung * 0.8f) * (r * 0.42f)
        drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - wave, ry), Offset(cx + wave, ry), 2.dp.toPx())
        drawCircle(accent, radius = 4.dp.toPx(), center = Offset(cx - wave, ry))
        drawCircle(secondary, radius = 4.dp.toPx(), center = Offset(cx + wave, ry))
      }
    }

    Pin3DStyle.STEAMPUNK_PRESSURE_BOILER -> {
      // 3D Brass Steam Manometer Gauge & Copper Pipes
      drawLine(accent, Offset(cx - r * 1.3f, cy), Offset(cx + r * 1.3f, cy), strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
      drawCircle(Color(0xFF1A1208), radius = r * 0.88f, center = Offset(cx, cy))
      drawCircle(accent, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = 4.5.dp.toPx()))
      // Pressure needle
      val needleAng = (-120f + progress * 180f) * (PI / 180f).toFloat()
      drawLine(
        color = secondary,
        start = Offset(cx, cy),
        end = Offset(cx + cos(needleAng) * (r * 0.68f), cy + sin(needleAng) * (r * 0.68f)),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawCircle(Color.White, radius = r * 0.14f, center = Offset(cx, cy))
    }

    Pin3DStyle.ARCADE_MECHA_DPAD_DECK -> {
      // 3D Mecha Combat Visor & Cross Controller Core
      val visor = Path().apply {
        moveTo(cx - r * 1.25f, cy - r * 0.35f)
        lineTo(cx, cy + r * 0.25f)
        lineTo(cx + r * 1.25f, cy - r * 0.35f)
        lineTo(cx + r * 0.95f, cy - r * 0.75f)
        lineTo(cx, cy - r * 0.35f)
        lineTo(cx - r * 0.95f, cy - r * 0.75f)
        close()
      }
      drawPath(visor, Brush.horizontalGradient(listOf(accent, Color.White, secondary)))
      drawPath(visor, Color.White, style = Stroke(width = 2.dp.toPx()))
      drawCircle(secondary, radius = r * 0.28f, center = Offset(cx, cy + r * 0.55f))
    }

    Pin3DStyle.CRYSTAL_THRONE_OBELISK -> {
      // 3D Levitating Fractured Crystal Obelisk Monolith
      val obelisk = Path().apply {
        moveTo(cx, cy - r * 0.98f)
        lineTo(cx + r * 0.42f, cy - r * 0.45f)
        lineTo(cx + r * 0.32f, cy + r * 0.75f)
        lineTo(cx, cy + r * 0.95f)
        lineTo(cx - r * 0.32f, cy + r * 0.75f)
        lineTo(cx - r * 0.42f, cy - r * 0.45f)
        close()
      }
      drawPath(obelisk, Brush.verticalGradient(listOf(Color.White, accent, secondary, Color(0xFF090D24))))
      drawPath(obelisk, Color.White, style = Stroke(width = 2.dp.toPx()))
      // Orbiting crystal shards
      drawCircle(accent, radius = 4.5.dp.toPx(), center = Offset(cx - r * 0.85f, cy - r * 0.15f))
      drawCircle(secondary, radius = 4.5.dp.toPx(), center = Offset(cx + r * 0.85f, cy + r * 0.15f))
    }

    Pin3DStyle.MAINFRAME_SERVER_BLADE -> {
      // 3D Quantum Data-Center Server Rack Enclosure
      val rackW = r * 1.9f
      val rackH = r * 1.55f
      drawRoundRect(
        color = Color(0xFF06101E),
        topLeft = Offset(cx - rackW / 2f, cy - rackH / 2f),
        size = Size(rackW, rackH),
        cornerRadius = CornerRadius(10.dp.toPx())
      )
      drawRoundRect(
        color = accent,
        topLeft = Offset(cx - rackW / 2f, cy - rackH / 2f),
        size = Size(rackW, rackH),
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
      )
      for (blade in 0 until 4) {
        val by = cy - rackH * 0.35f + blade * (rackH * 0.22f)
        drawLine(secondary.copy(alpha = 0.75f), Offset(cx - rackW * 0.38f, by), Offset(cx + rackW * 0.38f, by), 4.dp.toPx(), StrokeCap.Round)
        drawCircle(accent, radius = 3.dp.toPx(), center = Offset(cx - rackW * 0.32f, by))
      }
    }

    Pin3DStyle.DRAGON_CORE_DRAKE_SHIELD -> {
      // 3D Cyber-Dragon Scale Shield & Molten Core
      val hexOuter = createHexagonPath(Offset(cx, cy), r * 0.96f)
      val hexInner = createHexagonPath(Offset(cx, cy), r * 0.58f)
      drawPath(hexOuter, Brush.verticalGradient(listOf(accent, Color(0xFF1F0812), secondary)))
      drawPath(hexOuter, Color.White, style = Stroke(width = 2.2.dp.toPx()))
      drawPath(hexInner, Brush.radialGradient(listOf(Color.White, secondary, accent)))
    }

    Pin3DStyle.ORBITAL_SATELLITE_ARRAY -> {
      // 3D Orbital Space Satellite with Twin Solar Array Wings
      drawRect(
        brush = Brush.horizontalGradient(listOf(accent, secondary)),
        topLeft = Offset(cx - r * 1.35f, cy - r * 0.28f),
        size = Size(r * 0.75f, r * 0.56f)
      )
      drawRect(
        brush = Brush.horizontalGradient(listOf(secondary, accent)),
        topLeft = Offset(cx + r * 0.60f, cy - r * 0.28f),
        size = Size(r * 0.75f, r * 0.56f)
      )
      drawCircle(Color.White, radius = r * 0.42f, center = Offset(cx, cy))
      drawCircle(accent, radius = r * 0.26f, center = Offset(cx, cy))
    }

    Pin3DStyle.HYDRAULIC_CLAW_VAULT -> {
      // 4-Jaw 3D Hydraulic Titanium Claws Gripping Energy Sphere
      for (i in 0 until 4) {
        val ang = (i * 90f + 45f) * (PI / 180f).toFloat()
        drawLine(
          color = accent,
          start = Offset(cx + cos(ang) * (r * 1.15f), cy + sin(ang) * (r * 1.15f)),
          end = Offset(cx + cos(ang) * (r * 0.38f), cy + sin(ang) * (r * 0.38f)),
          strokeWidth = 7.dp.toPx(),
          cap = StrokeCap.Round
        )
      }
      drawCircle(Brush.radialGradient(listOf(Color.White, secondary, accent)), radius = r * 0.42f, center = Offset(cx, cy))
    }

    Pin3DStyle.PRISM_KALEIDOSCOPE_DOME -> {
      // 3D Multi-Faceted Geodesic Crystal Dome
      for (rot in listOf(0f, 30f, 60f)) {
        rotate(rot, pivot = Offset(cx, cy)) {
          val hex = createHexagonPath(Offset(cx, cy), r * 0.88f)
          drawPath(hex, Brush.sweepGradient(listOf(accent, Color.White, secondary, accent)), style = Stroke(width = 1.8.dp.toPx()))
        }
      }
      drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx, cy))
    }

    Pin3DStyle.SUBWOOFER_BASS_TURBINE -> {
      // 3D Carbon-Kevlar Subwoofer Acoustic Cone
      for (ring in 4 downTo 1) {
        drawCircle(
          brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF080C1A))),
          radius = r * (ring * 0.24f),
          center = Offset(cx, cy)
        )
        drawCircle(
          color = if (ring % 2 == 0) accent else secondary,
          radius = r * (ring * 0.24f),
          center = Offset(cx, cy),
          style = Stroke(width = 2.dp.toPx())
        )
      }
    }

    Pin3DStyle.CYBER_LOCOMOTIVE_TURBINE -> {
      // 3D Multi-Blade Jet Engine Afterburner Turbine
      drawCircle(Color(0xFF071226), radius = r * 0.96f, center = Offset(cx, cy))
      for (b in 0 until 12) {
        val a = (b * 30f) * (PI / 180f).toFloat()
        drawLine(accent, Offset(cx, cy), Offset(cx + cos(a) * (r * 0.92f), cy + sin(a) * (r * 0.92f)), 3.dp.toPx())
      }
      drawCircle(Brush.radialGradient(listOf(Color.White, secondary, accent)), radius = r * 0.36f, center = Offset(cx, cy))
    }

    Pin3DStyle.RUNIC_CELESTIAL_ASTROLABE -> {
      // 3D Golden & Cyan Celestial Astrolabe Rings
      drawCircle(accent, radius = r * 0.96f, center = Offset(cx, cy), style = Stroke(width = 2.5.dp.toPx()))
      drawOval(secondary, topLeft = Offset(cx - r * 0.9f, cy - r * 0.45f), size = Size(r * 1.8f, r * 0.9f), style = Stroke(width = 2.dp.toPx()))
      drawOval(Color.White, topLeft = Offset(cx - r * 0.45f, cy - r * 0.9f), size = Size(r * 0.9f, r * 1.8f), style = Stroke(width = 2.dp.toPx()))
      drawCircle(accent, radius = r * 0.22f, center = Offset(cx, cy))
    }

    Pin3DStyle.LASER_CNC_OPTICAL_HEAD -> {
      // 3 Converging 3D Optical Laser Nozzles Firing Into Central Diamond
      for (i in 0 until 3) {
        val a = (i * 120f - 90f) * (PI / 180f).toFloat()
        drawLine(
          brush = Brush.linearGradient(listOf(accent, Color.White)),
          start = Offset(cx + cos(a) * (r * 1.15f), cy + sin(a) * (r * 1.15f)),
          end = Offset(cx, cy),
          strokeWidth = 3.5.dp.toPx()
        )
      }
      drawCircle(Color.White, radius = r * 0.26f, center = Offset(cx, cy))
    }

    Pin3DStyle.NEURAL_BRAIN_CORE_3D -> {
      // 3D Neural Synapse Cortex Network Inside Glass Containment Orb
      drawCircle(accent.copy(alpha = 0.22f), radius = r * 0.95f, center = Offset(cx, cy))
      drawCircle(Color.White.copy(alpha = 0.75f), radius = r * 0.95f, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
      for (n in 0 until 7) {
        val a = (n * 51.4f) * (PI / 180f).toFloat()
        val nx = cx + cos(a) * (r * 0.58f)
        val ny = cy + sin(a) * (r * 0.58f)
        drawLine(secondary, Offset(cx, cy), Offset(nx, ny), 1.8.dp.toPx())
        drawCircle(accent, radius = 4.dp.toPx(), center = Offset(nx, ny))
      }
      drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(cx, cy))
    }

    Pin3DStyle.OMEGA_CENTURION_100 -> {
      // Flagship 100th Edition 3D Imperial Gold & Cyan Omega Reactor Crown
      drawCircle(
        brush = Brush.sweepGradient(listOf(accent, secondary, Color.White, accent)),
        radius = r * 1.02f,
        center = Offset(cx, cy),
        style = Stroke(width = 5.dp.toPx())
      )
      val hex = createHexagonPath(Offset(cx, cy), r * 0.74f)
      drawPath(hex, Brush.radialGradient(listOf(Color.White, accent, secondary, Color(0xFF090D24))))
      drawPath(hex, Color.White, style = Stroke(width = 2.4.dp.toPx()))
    }

    // =========================================================================
    // CATEGORY 10: 10 REALISTIC 3D SAFE DIALS & MECHANICAL LOCK STAGES (101..110)
    // =========================================================================
    Pin3DStyle.BRUSHED_STEEL_3RING_SAFE,
    Pin3DStyle.GOLD_BULLION_3RING_VAULT,
    Pin3DStyle.CYBER_NEON_3RING_DIAL,
    Pin3DStyle.SWISS_BANK_SPOKE_HELM,
    Pin3DStyle.EMERALD_RADIUM_NIGHT_SAFE,
    Pin3DStyle.CARBON_FIBER_SUPERCAR_DIAL -> {
      // Realistic 3-Ring Concentric Brushed-Steel Combination Safe Wheel Emblem with 12 o'clock Silver Pill & Center Chrome Padlock
      drawCircle(Color.Black.copy(alpha = 0.7f), radius = r * 1.06f, center = Offset(cx, cy + 3.dp.toPx()))
      // Outer, Middle & Inner Brushed Anisotropic Metallic Rings
      val ringRadii = listOf(r * 0.98f, r * 0.74f, r * 0.52f)
      ringRadii.forEachIndexed { idx, rad ->
        drawCircle(
          brush = Brush.sweepGradient(
            listOf(
              Color(0xFF141619),
              Color(0xFF6B7280),
              Color(0xFF181A1E),
              Color(0xFF101214),
              Color(0xFF525866),
              Color(0xFF141619)
            ),
            center = Offset(cx, cy)
          ),
          radius = rad,
          center = Offset(cx, cy)
        )
        drawCircle(
          color = if (idx == 0) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.45f),
          radius = rad,
          center = Offset(cx, cy),
          style = Stroke(width = if (idx == 0) 2.5.dp.toPx() else 1.4.dp.toPx())
        )
        // Vernier tick marks around each ring
        for (t in 0 until 24) {
          val a = (t * 15f) * (PI / 180f).toFloat()
          drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(cx + cos(a) * (rad * 0.90f), cy + sin(a) * (rad * 0.90f)),
            end = Offset(cx + cos(a) * (rad * 0.98f), cy + sin(a) * (rad * 0.98f)),
            strokeWidth = if (t % 3 == 0) 1.5.dp.toPx() else 0.9.dp.toPx()
          )
        }
      }
      // 12 o'clock Vertical Silver Pill Alignment Window
      val pillW = r * 0.34f
      val pillH = r * 0.72f
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - pillW / 2f, cy - r * 0.96f),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillW / 2f),
        style = Stroke(width = 2.6.dp.toPx())
      )
      // Center 3D Glossy White-Chrome Spherical Knob + Black Padlock
      drawCircle(
        brush = Brush.radialGradient(
          listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
          center = Offset(cx - r * 0.08f, cy - r * 0.08f),
          radius = r * 0.34f
        ),
        radius = r * 0.30f,
        center = Offset(cx, cy)
      )
      drawRoundRect(
        color = Color(0xFF111827),
        topLeft = Offset(cx - r * 0.10f, cy - r * 0.02f),
        size = Size(r * 0.20f, r * 0.16f),
        cornerRadius = CornerRadius(2.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
      )
      drawArc(
        color = Color(0xFF111827),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.07f, cy - r * 0.13f),
        size = Size(r * 0.14f, r * 0.16f),
        style = Stroke(width = 1.6.dp.toPx())
      )
    }

    Pin3DStyle.BRIEFCASE_BARREL_TUMBLER,
    Pin3DStyle.TITANIUM_CRYPTEX_BARREL_PRO -> {
      // 3D Knurled Horizontal Briefcase / Cryptex Barrel Roller Assembly
      draw3DCryptexStage(
        enteredPin = enteredPin,
        expectedLength = expectedLength,
        pulse = 0f,
        accent = accent
      )
    }

    Pin3DStyle.ROTARY_FINGER_DIAL_SAFE -> {
      // 3D Perforated Chrome Rotary Finger-Hole Safe Wheel
      drawCircle(Color(0xFF111418), radius = r * 0.98f, center = Offset(cx, cy))
      drawCircle(accent, radius = r * 0.98f, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
      for (i in 0 until 10) {
        val a = (i * 30f - 60f) * (PI / 180f).toFloat()
        val hx = cx + cos(a) * (r * 0.68f)
        val hy = cy + sin(a) * (r * 0.68f)
        drawCircle(Color(0xFF262B33), radius = r * 0.15f, center = Offset(hx, hy))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.15f, center = Offset(hx, hy), style = Stroke(width = 1.5.dp.toPx()))
      }
      // Chrome finger-stop pawl at 4 o'clock
      val pawl = Path().apply {
        moveTo(cx + r * 0.95f, cy + r * 0.45f)
        lineTo(cx + r * 0.45f, cy + r * 0.22f)
        lineTo(cx + r * 0.62f, cy + r * 0.65f)
        close()
      }
      drawPath(pawl, Color.White)
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, Color(0xFF1E293B))), radius = r * 0.28f, center = Offset(cx, cy))
    }

    Pin3DStyle.SIMPLEX_PUSH_BUTTON_LOCK -> {
      // 3D Heavy Mechanical Simplex Push-Button Door Safe Housing
      val bodyW = r * 1.45f
      val bodyH = r * 1.75f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF333842), Color(0xFF171A20), Color(0xFF282C34))),
        topLeft = Offset(cx - bodyW / 2f, cy - bodyH / 2f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(12.dp.toPx())
      )
      drawRoundRect(
        color = accent,
        topLeft = Offset(cx - bodyW / 2f, cy - bodyH / 2f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(12.dp.toPx()),
        style = Stroke(width = 2.2.dp.toPx())
      )
      for (row in 0 until 5) {
        val py = cy - bodyH * 0.36f + row * (bodyH * 0.14f)
        drawCircle(Color.White, radius = 3.5.dp.toPx(), center = Offset(cx - bodyW * 0.24f, py))
        drawCircle(accent, radius = 3.5.dp.toPx(), center = Offset(cx + bodyW * 0.24f, py))
      }
      drawCircle(Color.White, radius = r * 0.22f, center = Offset(cx, cy + bodyH * 0.30f))
    }

    // =========================================================================
    // CATEGORY 11 & 12: 20 NEW BESPOKE 3D MODELS & INTERACTIVE EFFECTS (111..130)
    // =========================================================================
    Pin3DStyle.LEVITATING_TAROT_DECK_3D,
    Pin3DStyle.VISION_SPATIAL_GLASS_OS,
    Pin3DStyle.IMPERIAL_DIAMOND_CROWN_VAULT -> {
      // 3D Fanned Holo-Tarot Glass Cards / Imperial Diamond Crown Chandelier with Prismatic Laser Portal
      for (cardIdx in -2..2) {
        val rotDeg = cardIdx * 14f
        rotate(degrees = rotDeg, pivot = Offset(cx, cy + r * 0.45f)) {
          val cw = r * 0.62f
          val ch = r * 1.05f
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.42f), secondary.copy(alpha = 0.22f), Color(0xFF0A1028))),
            topLeft = Offset(cx - cw / 2f, cy - ch * 0.65f),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(8.dp.toPx())
          )
          drawRoundRect(
            color = if (cardIdx == 0) Color.White else accent.copy(alpha = 0.8f),
            topLeft = Offset(cx - cw / 2f, cy - ch * 0.65f),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(8.dp.toPx()),
            style = Stroke(width = if (cardIdx == 0) 2.2.dp.toPx() else 1.3.dp.toPx())
          )
        }
      }
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, Color.Transparent)), radius = r * (0.28f + 0.12f * progress), center = Offset(cx, cy))
    }

    Pin3DStyle.LIQUID_MERCURY_MORPH_3D -> {
      // Molten Liquid Silver Mercury Pool with Concentric Ripple Waves & Merging Droplets
      for (wave in 1..3) {
        val waveR = r * (0.35f * wave + progress * 0.1f)
        drawCircle(
          color = accent.copy(alpha = (0.75f - wave * 0.18f).coerceAtLeast(0.15f)),
          radius = waveR,
          center = Offset(cx, cy),
          style = Stroke(width = (3f - wave * 0.6f).dp.toPx())
        )
      }
      drawCircle(
        brush = Brush.radialGradient(
          listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFF0F172A)),
          center = Offset(cx - r * 0.12f, cy - r * 0.12f),
          radius = r * 0.52f
        ),
        radius = r * 0.44f,
        center = Offset(cx, cy)
      )
    }

    Pin3DStyle.HOLO_DNA_HELIX_LADDER,
    Pin3DStyle.BIOTECH_CRYO_VEIN_SCANNER -> {
      // Twisted 3D DNA Double-Helix / Bio-Cryo Vein Network
      for (rung in -4..4) {
        val ry = cy + rung * (r * 0.19f)
        val xSpan = sin(rung * 0.75f + progress * 3.14f) * (r * 0.68f)
        val isLit = (rung + 4) <= enteredPin.length * 2
        drawLine(
          color = if (isLit) Color.White else accent.copy(alpha = 0.45f),
          start = Offset(cx - xSpan, ry),
          end = Offset(cx + xSpan, ry),
          strokeWidth = 2.2.dp.toPx()
        )
        drawCircle(if (isLit) accent else secondary.copy(alpha = 0.6f), radius = 4.5.dp.toPx(), center = Offset(cx - xSpan, ry))
        drawCircle(if (isLit) secondary else accent.copy(alpha = 0.6f), radius = 4.5.dp.toPx(), center = Offset(cx + xSpan, ry))
      }
    }

    Pin3DStyle.CRYSTAL_PRISM_PIANO_KEYS,
    Pin3DStyle.DJ_TURNTABLE_MPC_STUDIO -> {
      // 3D Spinning Neon Vinyl Turntable Platter / Harmonic Crystal Chord Stage
      drawCircle(Color(0xFF090D1E), radius = r * 0.96f, center = Offset(cx, cy))
      for (groove in 1..4) {
        drawCircle(
          brush = Brush.sweepGradient(listOf(accent, secondary, Color.White, accent)),
          radius = r * (0.22f * groove),
          center = Offset(cx, cy),
          style = Stroke(width = if (groove == 4) 2.6.dp.toPx() else 1.2.dp.toPx())
        )
      }
      // Tonearm & Harmonic Laser Beam
      drawLine(Color.White, Offset(cx + r * 0.85f, cy - r * 0.65f), Offset(cx + r * 0.28f, cy + r * 0.15f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, secondary)), radius = r * 0.24f, center = Offset(cx, cy))
    }

    Pin3DStyle.SUPERCAR_V12_STEERING_WHEEL,
    Pin3DStyle.F35_FIGHTER_HELMET_VISOR,
    Pin3DStyle.HYPERDRIVE_THROTTLE_QUADRANT -> {
      // 3D Supercar Tachometer / F-35 Target-Lock Visor / Hyperdrive Warp Core
      drawArc(
        brush = Brush.sweepGradient(listOf(Color(0xFF22C55E), Color(0xFFFACC15), accent, secondary)),
        startAngle = 140f,
        sweepAngle = 260f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.96f, cy - r * 0.96f),
        size = Size(r * 1.92f, r * 1.92f),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
      )
      // Target lock reticle box + RPM needle
      val needleRad = (140f + progress * 240f) * (PI / 180f).toFloat()
      drawLine(
        color = Color.White,
        start = Offset(cx, cy),
        end = Offset(cx + cos(needleRad) * (r * 0.78f), cy + sin(needleRad) * (r * 0.78f)),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawCircle(accent, radius = r * 0.24f, center = Offset(cx, cy))
    }

    Pin3DStyle.SUBSTATION_BREAKER_SWITCH_GRID,
    Pin3DStyle.VAULT_SLIDING_BOLT_LATCHES -> {
      // High-Voltage Jacob's Ladder Plasma Arcs & Sliding Steel Vault Bolts
      val leftBus = cx - r * 0.75f
      val rightBus = cx + r * 0.75f
      drawLine(accent, Offset(leftBus, cy - r * 0.8f), Offset(leftBus, cy + r * 0.8f), 5.dp.toPx(), StrokeCap.Round)
      drawLine(secondary, Offset(rightBus, cy - r * 0.8f), Offset(rightBus, cy + r * 0.8f), 5.dp.toPx(), StrokeCap.Round)
      for (b in -1..1) {
        val by = cy + b * (r * 0.45f)
        val slideOffset = progress * (r * 0.25f)
        drawLine(Color.White, Offset(leftBus, by), Offset(cx - r * 0.1f + slideOffset, by), 4.dp.toPx(), StrokeCap.Round)
        drawLine(accent, Offset(rightBus, by), Offset(cx + r * 0.1f - slideOffset, by), 4.dp.toPx(), StrokeCap.Round)
      }
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, Color.Transparent)), radius = r * 0.35f, center = Offset(cx, cy))
    }

    Pin3DStyle.SWISS_SKELETON_SUBDIALS_3D,
    Pin3DStyle.DAVINCI_PLANETARY_ORRERY,
    Pin3DStyle.BLACK_HOLE_GRAVITY_SPIRAL -> {
      // 3 Interlocking Swiss Chronograph Sub-Dials / Planetary Orrery / Black-Hole Accretion Spiral
      val subCenters = listOf(
        Offset(cx - r * 0.58f, cy - r * 0.18f),
        Offset(cx + r * 0.58f, cy - r * 0.18f),
        Offset(cx, cy + r * 0.38f)
      )
      subCenters.forEachIndexed { idx, sc ->
        val subR = if (idx == 2) r * 0.48f else r * 0.40f
        drawCircle(Color(0xFF0B1020), radius = subR, center = sc)
        drawCircle(if (idx % 2 == 0) accent else secondary, radius = subR, center = sc, style = Stroke(width = 2.2.dp.toPx()))
        val handAng = (-90f + progress * 360f + idx * 60f) * (PI / 180f).toFloat()
        drawLine(Color.White, sc, Offset(sc.x + cos(handAng) * (subR * 0.75f), sc.y + sin(handAng) * (subR * 0.75f)), 2.dp.toPx(), StrokeCap.Round)
      }
    }

    Pin3DStyle.VINTAGE_TYPEWRITER_STRIKERS,
    Pin3DStyle.SUBMARINE_TORPEDO_HATCH_POD,
    Pin3DStyle.CYBER_KATANA_SHEATH_SLASH,
    Pin3DStyle.EGYPTIAN_GOLD_SCARAB_PYRAMID -> {
      // Royal Gold Scarab / Cyber Katana Slash / Typewriter Striker Arc
      drawCircle(Color(0xFF0D111C), radius = r * 0.94f, center = Offset(cx, cy))
      drawCircle(accent, radius = r * 0.94f, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
      // Diagonal Katana / Molten Gold Channels
      drawLine(
        brush = Brush.linearGradient(listOf(Color.White, accent, secondary)),
        start = Offset(cx - r * 1.15f, cy + r * 0.65f),
        end = Offset(cx + r * 1.15f, cy - r * 0.65f),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawCircle(Brush.radialGradient(listOf(Color.White, accent, secondary)), radius = r * 0.34f, center = Offset(cx, cy))
    }

    else -> {
      if (style.isCartoon10Style()) {
        drawCartoonMascotCharacter(
          style = style,
          primary = accent,
          secondary = secondary,
          enteredCount = enteredPin.length,
          expectedLength = expectedLength,
          isError = false,
          isSuccess = false
        )
      } else {
        draw3DObsidianChronoStage(
          ambientDeg = 0f,
          wheelDeg = 0f,
          pulse = 0f,
          accent = accent,
          progress = progress
        )
      }
    }
  }
}

@Composable
private fun StyleSpecificPinDot(
  style: Pin3DStyle,
  dotIndex: Int,
  isFilled: Boolean,
  accentColor: Color,
  secondaryColor: Color
) {
  val dotColor = when (style) {
    Pin3DStyle.CYBER_CORE_3D, Pin3DStyle.SPATIAL_DEPTH_3D -> when (dotIndex % 3) {
      0 -> Color(0xFF00F0FF)
      1 -> Color(0xFF6366F1)
      else -> Color(0xFFEC4899)
    }
    Pin3DStyle.OBSIDIAN_LUXURY -> when (dotIndex % 4) {
      0 -> Color(0xFF00E5FF)
      1 -> Color(0xFF3B82F6)
      2 -> Color(0xFFEC4899)
      else -> Color(0xFFF59E0B)
    }
    else -> accentColor
  }

  val dotShape = when (style) {
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> CutCornerShape(percent = 28)
    Pin3DStyle.AURORA_GRADIENT_3D -> RoundedCornerShape(4.dp)
    else -> CircleShape
  }

  Box(
    modifier = Modifier
      .size(14.dp)
      .shadow(
        elevation = if (isFilled) 8.dp else 0.dp,
        shape = dotShape,
        ambientColor = dotColor,
        spotColor = secondaryColor
      )
      .clip(dotShape)
      .background(
        when {
          !isFilled && style == Pin3DStyle.FLOATING_ORB_3D ->
            Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
          !isFilled ->
            Brush.radialGradient(listOf(Color(0xFF0B1330).copy(alpha = 0.7f), Color(0xFF05091B).copy(alpha = 0.85f)))
          style == Pin3DStyle.FLOATING_ORB_3D ->
            Brush.radialGradient(listOf(dotColor, dotColor))
          else ->
            Brush.radialGradient(
              colors = listOf(Color.White, dotColor, secondaryColor.copy(alpha = 0.85f)),
              center = Offset(10f, 10f)
            )
        }
      )
      .border(
        width = if (style == Pin3DStyle.SPATIAL_DEPTH_3D || style == Pin3DStyle.LIQUID_GLASS_3D) 1.8.dp else 1.4.dp,
        color = if (isFilled) Color.White.copy(alpha = 0.9f) else dotColor.copy(alpha = 0.65f),
        shape = dotShape
      )
  )
}

private fun DrawScope.draw3DBankVaultStage(
  ambientDeg: Float,
  wheelDeg: Float,
  pulse: Float,
  progress: Float,
  accent: Color,
  enteredCount: Int,
  maxCount: Int
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val outerR = size.minDimension * 0.44f

  drawCircle(
    color = Color.Black.copy(alpha = 0.65f),
    radius = outerR * 1.08f,
    center = Offset(cx + 4.dp.toPx(), cy + 6.dp.toPx())
  )

  val boltCount = maxCount.coerceIn(4, 8)
  for (i in 0 until boltCount) {
    val angleRad = (i * (360f / boltCount) - 90f) * (PI / 180f).toFloat()
    val unlockedBolt = i < enteredCount
    val boltExtend = if (unlockedBolt) outerR * 0.88f else outerR * 1.12f
    val startP = Offset(cx + cos(angleRad) * (outerR * 0.65f), cy + sin(angleRad) * (outerR * 0.65f))
    val endP = Offset(cx + cos(angleRad) * boltExtend, cy + sin(angleRad) * boltExtend)
    drawLine(
      color = if (unlockedBolt) StatusArmed else accent,
      start = startP,
      end = endP,
      strokeWidth = 7.dp.toPx(),
      cap = StrokeCap.Round
    )
  }

  drawCircle(
    brush = Brush.sweepGradient(
      listOf(Color(0xFF3E3524), accent, Color(0xFF1E1B16), accent.copy(alpha = 0.85f), Color(0xFF3E3524)),
      center = Offset(cx, cy)
    ),
    radius = outerR,
    center = Offset(cx, cy)
  )

  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0xFF23252E), Color(0xFF0B0C10)),
      center = Offset(cx - outerR * 0.15f, cy - outerR * 0.15f),
      radius = outerR * 0.86f
    ),
    radius = outerR * 0.84f,
    center = Offset(cx, cy)
  )

  rotate(degrees = wheelDeg + ambientDeg * 0.1f, pivot = Offset(cx, cy)) {
    for (spoke in 0 until 6) {
      val sAngle = spoke * 60f * (PI / 180f).toFloat()
      val endX = cx + cos(sAngle) * (outerR * 0.72f)
      val endY = cy + sin(sAngle) * (outerR * 0.72f)
      drawLine(
        color = accent,
        start = Offset(cx, cy),
        end = Offset(endX, endY),
        strokeWidth = 4.5.dp.toPx(),
        cap = StrokeCap.Round
      )
      drawCircle(color = Color(0xFFFFF3C4), radius = 4.5.dp.toPx(), center = Offset(endX, endY))
    }
  }

  drawCircle(
    brush = Brush.radialGradient(
      listOf(Color(0xFFFFF8E1), accent, Color(0xFF5D4612)),
      center = Offset(cx - 3f, cy - 3f),
      radius = outerR * 0.26f
    ),
    radius = outerR * 0.24f,
    center = Offset(cx, cy)
  )
}

private fun DrawScope.draw3DTitanGearStage(
  ambientDeg: Float,
  wheelDeg: Float,
  pulse: Float,
  progress: Float,
  accent: Color
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val mainR = size.minDimension * 0.36f
  val leftCenter = Offset(cx - mainR * 1.45f, cy + mainR * 0.15f)
  val rightCenter = Offset(cx + mainR * 1.45f, cy - mainR * 0.15f)

  drawMechanicalGear3D(leftCenter, mainR * 0.68f, 10, -wheelDeg * 1.4f, Color(0xFF8D7B52), accent.copy(alpha = 0.7f))
  drawMechanicalGear3D(rightCenter, mainR * 0.68f, 10, -wheelDeg * 1.4f + 18f, Color(0xFF8D7B52), accent.copy(alpha = 0.7f))
  drawMechanicalGear3D(Offset(cx, cy), mainR, 14, wheelDeg, accent, Color(0xFFFFF5CC))

  drawArc(
    color = StatusArmed,
    startAngle = -90f,
    sweepAngle = 360f * progress,
    useCenter = false,
    topLeft = Offset(cx - mainR * 0.55f, cy - mainR * 0.55f),
    size = Size(mainR * 1.1f, mainR * 1.1f),
    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
  )
}

private fun DrawScope.drawMechanicalGear3D(
  center: Offset,
  radius: Float,
  teeth: Int,
  rotationDeg: Float,
  gearColor: Color,
  rimColor: Color
) {
  drawCircle(
    color = Color.Black.copy(alpha = 0.55f),
    radius = radius * 1.12f,
    center = Offset(center.x + 3.dp.toPx(), center.y + 5.dp.toPx())
  )
  rotate(rotationDeg, pivot = center) {
    for (i in 0 until teeth) {
      val angle = (i * 360f / teeth) * (PI / 180f).toFloat()
      val innerP = Offset(center.x + cos(angle) * (radius * 0.82f), center.y + sin(angle) * (radius * 0.82f))
      val outerP = Offset(center.x + cos(angle) * (radius * 1.12f), center.y + sin(angle) * (radius * 1.12f))
      drawLine(gearColor, innerP, outerP, (radius * 0.24f).coerceAtLeast(5f), StrokeCap.Square)
    }
    drawCircle(
      brush = Brush.radialGradient(listOf(rimColor, gearColor, Color(0xFF1B1C22)), center, radius),
      radius = radius * 0.88f,
      center = center
    )
    drawCircle(color = Color(0xFF0E0F13), radius = radius * 0.36f, center = center)
  }
}

private fun DrawScope.draw3DArcReactorStage(
  ambientDeg: Float,
  pulse: Float,
  progress: Float,
  accent: Color,
  enteredCount: Int
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.44f

  drawCircle(
    brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.55f), accent.copy(alpha = 0.15f), Color.Transparent), Offset(cx, cy), r * 1.25f),
    radius = r * 1.35f,
    center = Offset(cx, cy)
  )

  for (i in 0 until 10) {
    drawArc(
      color = if (i < enteredCount * 2) Color.White else accent,
      startAngle = i * 36f,
      sweepAngle = 22f,
      useCenter = false,
      topLeft = Offset(cx - r * 0.9f, cy - r * 0.9f),
      size = Size(r * 1.8f, r * 1.8f),
      style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
    )
  }

  drawCircle(
    brush = Brush.radialGradient(listOf(Color.White, accent, Color(0xFF002B36)), Offset(cx, cy), r * (0.38f + 0.08f * progress)),
    radius = r * 0.35f,
    center = Offset(cx, cy)
  )
}

private fun DrawScope.draw3DFloatingCubesStage(
  ambientDeg: Float,
  pulse: Float,
  progress: Float,
  accent: Color,
  enteredCount: Int,
  maxCount: Int
) {
  val total = maxCount.coerceIn(4, 8)
  val spacing = size.width / (total + 1)
  val cy = size.height / 2f
  val cubeSize = (size.minDimension * 0.36f).coerceAtMost(spacing * 0.78f)

  for (i in 0 until total) {
    val active = i < enteredCount
    val x = spacing * (i + 1)
    val y = cy - (if (active) 5.dp.toPx() else 0f)
    drawRoundRect(
      brush = Brush.linearGradient(
        colors = if (active) listOf(Color(0xFFFFF4C8), accent, Color(0xFF3A2E0E))
        else listOf(Color(0xFF2E3240), Color(0xFF15171E))
      ),
      topLeft = Offset(x - cubeSize / 2f, y - cubeSize / 2f),
      size = Size(cubeSize, cubeSize),
      cornerRadius = CornerRadius(8.dp.toPx())
    )
  }
}

private fun DrawScope.draw3DRotarySafeStage(
  wheelDeg: Float,
  pulse: Float,
  accent: Color,
  lastDigit: String?
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.45f

  drawCircle(
    brush = Brush.radialGradient(listOf(Color(0xFF2D303B), Color(0xFF0D0E12)), Offset(cx, cy), r),
    radius = r * 0.9f,
    center = Offset(cx, cy)
  )
  drawCircle(color = accent, radius = r * 0.9f, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))
  drawCircle(
    brush = Brush.sweepGradient(listOf(accent, Color(0xFF4A3B12), Color(0xFFFFF3C0), accent), Offset(cx, cy)),
    radius = r * 0.42f,
    center = Offset(cx, cy)
  )
}

private fun DrawScope.draw3DCryptexStage(
  enteredPin: String,
  expectedLength: Int,
  pulse: Float,
  accent: Color
) {
  val drums = expectedLength.coerceIn(4, 8)
  val drumWidth = (size.width * 0.78f) / drums
  val startX = (size.width - drumWidth * drums) / 2f
  val cy = size.height / 2f
  val drumHeight = size.height * 0.78f

  for (i in 0 until drums) {
    val locked = i < enteredPin.length
    val x = startX + i * drumWidth + 3.dp.toPx()
    val w = drumWidth - 6.dp.toPx()
    drawRoundRect(
      brush = Brush.verticalGradient(
        colors = if (locked) listOf(Color(0xFF2A210B), accent, Color(0xFFFFF6D1), accent, Color(0xFF2A210B))
        else listOf(Color(0xFF0A0B0E), Color(0xFF282B36), Color(0xFF3E4251), Color(0xFF282B36), Color(0xFF0A0B0E))
      ),
      topLeft = Offset(x, cy - drumHeight / 2f),
      size = Size(w, drumHeight),
      cornerRadius = CornerRadius(6.dp.toPx())
    )
  }
}

private fun DrawScope.draw3DHoneycombStage(
  ambientDeg: Float,
  pulse: Float,
  progress: Float,
  accent: Color,
  enteredCount: Int
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val hexR = size.minDimension * 0.22f
  val offsets = listOf(
    Offset(0f, 0f),
    Offset(-hexR * 1.65f, 0f),
    Offset(hexR * 1.65f, 0f)
  )
  offsets.forEachIndexed { index, off ->
    val isLit = index == 0 || index <= enteredCount
    val path = createHexagonPath(Offset(cx + off.x, cy + off.y), hexR)
    drawPath(
      path = path,
      brush = Brush.linearGradient(
        colors = if (isLit) listOf(accent.copy(alpha = 0.85f), Color(0xFF2A220D))
        else listOf(Color(0xFF232630), Color(0xFF101217))
      )
    )
  }
}

private fun DrawScope.draw3DCyberHudStage(
  ambientDeg: Float,
  wheelDeg: Float,
  pulse: Float,
  accent: Color,
  progress: Float
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.44f
  drawCircle(color = accent.copy(alpha = 0.4f), radius = r, center = Offset(cx, cy), style = Stroke(width = 1.8.dp.toPx()))
  val reticle = r * 0.55f
  drawLine(accent, Offset(cx - reticle, cy), Offset(cx + reticle, cy), strokeWidth = 2.dp.toPx())
  drawLine(accent, Offset(cx, cy - reticle), Offset(cx, cy + reticle), strokeWidth = 2.dp.toPx())
}

private fun DrawScope.draw3DObsidianChronoStage(
  ambientDeg: Float,
  wheelDeg: Float,
  pulse: Float,
  accent: Color,
  progress: Float
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val r = size.minDimension * 0.45f
  drawCircle(color = Color(0xFF08090C), radius = r * 0.86f, center = Offset(cx, cy))
  drawCircle(color = accent, radius = 5.dp.toPx(), center = Offset(cx, cy))
}

private fun DrawScope.draw3DScrambledMatrixStage(
  ambientDeg: Float,
  pulse: Float,
  accent: Color,
  enteredCount: Int,
  maxCount: Int
) {
  val cols = 5
  val rows = 2
  val cellW = (size.width * 0.82f) / cols
  val cellH = (size.height * 0.75f) / rows
  val startX = (size.width - cellW * cols) / 2f
  val startY = (size.height - cellH * rows) / 2f

  for (r in 0 until rows) {
    for (c in 0 until cols) {
      val idx = r * cols + c
      val active = idx < enteredCount * 2
      val x = startX + c * cellW + 4.dp.toPx()
      val y = startY + r * cellH + 4.dp.toPx()
      drawRoundRect(
        color = if (active) accent else Color(0xFF2B2F3C),
        topLeft = Offset(x, y),
        size = Size(cellW - 8.dp.toPx(), cellH - 8.dp.toPx()),
        cornerRadius = CornerRadius(6.dp.toPx())
      )
    }
  }
}

private fun createHexagonPath(center: Offset, radius: Float): Path {
  val path = Path()
  for (i in 0 until 6) {
    val angle = (i * 60f - 30f) * (PI / 180f).toFloat()
    val px = center.x + cos(angle) * radius
    val py = center.y + sin(angle) * radius
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
  return path
}

/**
 * Interactive 3D PIN Keypad reproducing the exact 10 PIN Lock Styles from the reference image:
 * - Rows 1..3: Digits 1..9
 * - Row 4: [⌫ Backspace] (left), [0] (center), [✓ Checkmark] (right)
 * Preserves all existing PIN verification logic and Compose testTags (`keypad_digit_0`..`9`, `keypad_backspace`, `keypad_clear`).
 */
@Composable
fun Realistic3DPinKeypad(
  style: Pin3DStyle,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onConfirm: (() -> Unit)? = null
) {
  val accentColor = Color(style.accentColorHex)

  var scrambleSeed by remember { mutableIntStateOf(0) }
  val orderedDigits = remember(style, scrambleSeed) {
    val base = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    if (style == Pin3DStyle.SCRAMBLED_3D_MATRIX) {
      base.shuffled()
    } else {
      base
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    if (style == Pin3DStyle.SCRAMBLED_3D_MATRIX) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "ANTI-SPY 3D SCRAMBLED KEYPAD",
          style = MaterialTheme.typography.labelSmall,
          color = accentColor
        )
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { scrambleSeed++ }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("btn_reshuffle_3d_keypad"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reshuffle 3D Keypad",
            tint = accentColor,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "SHUFFLE",
            style = MaterialTheme.typography.labelSmall,
            color = accentColor
          )
        }
      }
    }

    val secondaryColor = Color(style.secondaryAccentHex)
    val confirmAction = {
      if (onConfirm != null) onConfirm() else onClear()
    }
    // Live 3-ring combination state for the 3-Ring Concentric Safe Dial (starts at [8, 5, 2] like the reference screenshot)
    val safeRingDigits = remember { mutableStateListOf("8", "5", "2") }
    var safeDialRotationStep by remember { mutableIntStateOf(0) }

    when (style.keypadLayoutType) {
      // =======================================================================
      // 00-CARTOON. 10 CARTOON, COMIC POP-ART, KAWAII CAT, 8-BIT & TOON MASCOT LOCKS (181..190)
      // 6 Playful Cartoon Layouts: Cat Paw Pads, 8-Bit Arcade Cartridge, 1930s Toon Wheel,
      // Chibi Mecha Split Wings, UFO Tractor-Beam Pyramid, and Expressive Comic/Bubble/Donut Grids
      // =======================================================================
      PinKeypadLayoutType.CARTOON_10_KEYPAD -> {
        CartoonPinKeypad(
          style = style,
          orderedDigits = orderedDigits,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onDigitPress = onDigitPress,
          onBackspace = onBackspace,
          onConfirm = onConfirm,
          confirmAction = confirmAction
        )
      }

      // =======================================================================
      // 00-PRO. 20 PROFESSIONAL DEVELOPER, IDE, TERMINAL & FLAGSHIP OS LOCKS (161..180)
      // 6 Clean Non-3D Layouts: IDE Gutter, Swiss Grid, 2x5 Shortcut Bar,
      // Braun/OP-1 Square Deck, Split-Thumb Flagship, Fintech/OS Minimal
      // =======================================================================
      PinKeypadLayoutType.PRO_DEVELOPER_20_KEYPAD -> {
        ProDeveloperPinKeypad(
          style = style,
          orderedDigits = orderedDigits,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onDigitPress = onDigitPress,
          onBackspace = onBackspace,
          onConfirm = onConfirm,
          confirmAction = confirmAction
        )
      }

      // =======================================================================
      // 00-LIVE. 20 LIVE 60FPS BACKGROUND ANIMATION + 3D LOCK STYLES (141..160)
      // 5 Distinct 3D Geometries: Orbital Portal Dial, Kinetic Twin Ladder,
      // Crystal/Droplet Hive, Constellation/Tectonic Arch, Perspective Cyber Deck
      // =======================================================================
      PinKeypadLayoutType.LIVE_BG_ANIMATED_20_KEYPAD -> {
        LiveAnimated3DPinKeypad(
          style = style,
          orderedDigits = orderedDigits,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onDigitPress = onDigitPress,
          onBackspace = onBackspace,
          onConfirm = onConfirm,
          confirmAction = confirmAction
        )
      }

      // =======================================================================
      // 00. 10 REFERENCE-IMAGE ROTARY, GEAR, REACTOR & APERTURE LOCK DIALS (131..140)
      // Real touch-drag rotary interaction + direct digit tap (0..9) + Delete & Unlock
      // =======================================================================
      PinKeypadLayoutType.REFERENCE_ROTARY_10_DIAL -> {
        ReferenceRotaryPinLockDial(
          style = style,
          orderedDigits = orderedDigits,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onDigitPress = onDigitPress,
          onBackspace = onBackspace,
          onConfirm = onConfirm,
          confirmAction = confirmAction
        )
      }

      // =======================================================================
      // 0A. EXACT 3-RING CONCENTRIC BRUSHED-STEEL COMBINATION SAFE DIAL
      // Matches User's Screenshot:
      // - 3 Concentric Rotating Number Rings with Anisotropic Metallic Sheen & Vernier Ticks
      // - 12 O'Clock Vertical Silver-White Pill Alignment Window [ 8 / 5 / 2 ]
      // - Center 3D Glossy White/Chrome Spherical Knob with Black Padlock Icon
      // - Bottom Brushed-Steel Recessed "Cancel" Button with Glowing Lime-Green Text
      // =======================================================================
      PinKeypadLayoutType.CONCENTRIC_3_RING_SAFE_DIAL -> {
        val limeOrAccent = if (style == Pin3DStyle.BRUSHED_STEEL_3RING_SAFE) Color(0xFF84CC16) else accentColor
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(292.dp)
              .padding(2.dp),
            contentAlignment = Alignment.Center
          ) {
            // 1. 3D Concentric 3-Ring Brushed-Steel Safe Wheel + Vernier Ticks + 12 o'clock Silver Pill + Center Chrome Padlock Dome
            Canvas(modifier = Modifier.fillMaxSize()) {
              val cx = size.width / 2f
              val cy = size.height / 2f
              val maxR = size.minDimension * 0.48f

              // Heavy drop shadow beneath safe wheel
              drawCircle(
                color = Color.Black.copy(alpha = 0.78f),
                radius = maxR * 1.03f,
                center = Offset(cx + 3.dp.toPx(), cy + 6.dp.toPx())
              )

              // Outer 3D Beveled Gunmetal Safe Bezel
              drawCircle(
                brush = Brush.linearGradient(
                  listOf(Color(0xFF6B7280), Color(0xFF1F2328), Color(0xFF4B5563), Color(0xFF0E1013))
                ),
                radius = maxR,
                center = Offset(cx, cy)
              )
              drawCircle(
                color = Color(0xFF9CA3AF).copy(alpha = 0.65f),
                radius = maxR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx())
              )

              // 3 Concentric Rotating Brushed-Steel Number Rings (Outer, Middle, Inner)
              val outerRingR = maxR * 0.93f
              val midRingR = maxR * 0.71f
              val innerRingR = maxR * 0.50f
              val centerKnobR = maxR * 0.28f

              val rings = listOf(
                Triple(outerRingR, midRingR, safeDialRotationStep * 12f),
                Triple(midRingR, innerRingR, -safeDialRotationStep * 18f),
                Triple(innerRingR, centerKnobR, safeDialRotationStep * 24f)
              )

              rings.forEachIndexed { ringIdx, (rOut, rIn, rotDeg) ->
                // Anisotropic Diagonal Metallic Specular Reflection (Matches screenshot's silver/charcoal cone sheen)
                drawCircle(
                  brush = Brush.sweepGradient(
                    colors = listOf(
                      Color(0xFF121417),
                      Color(0xFF5A6069),
                      Color(0xFF8C929C),
                      Color(0xFF484E56),
                      Color(0xFF101215),
                      Color(0xFF0C0E10),
                      Color(0xFF4A5058),
                      Color(0xFF7E858F),
                      Color(0xFF3E434A),
                      Color(0xFF121417)
                    ),
                    center = Offset(cx, cy)
                  ),
                  radius = rOut,
                  center = Offset(cx, cy)
                )

                // Dark metallic groove between concentric rings
                drawCircle(
                  color = Color(0xFF07080A),
                  radius = rOut,
                  center = Offset(cx, cy),
                  style = Stroke(width = 2.8.dp.toPx())
                )
                drawCircle(
                  color = if (ringIdx == 0) limeOrAccent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.35f),
                  radius = rOut - 1.5.dp.toPx(),
                  center = Offset(cx, cy),
                  style = Stroke(width = 1.dp.toPx())
                )

                // Fine White Vernier Graduation Ticks around the outer edge of each ring
                val tickCount = if (ringIdx == 0) 90 else if (ringIdx == 1) 70 else 50
                rotate(degrees = rotDeg, pivot = Offset(cx, cy)) {
                  for (t in 0 until tickCount) {
                    val ang = (t * (360f / tickCount)) * (PI / 180f).toFloat()
                    val isMajor = t % 5 == 0
                    val tickStart = rOut - (if (isMajor) 6.5.dp.toPx() else 4.dp.toPx())
                    val tickEnd = rOut - 1.2.dp.toPx()
                    drawLine(
                      color = Color.White.copy(alpha = if (isMajor) 0.78f else 0.45f),
                      start = Offset(cx + cos(ang) * tickStart, cy + sin(ang) * tickStart),
                      end = Offset(cx + cos(ang) * tickEnd, cy + sin(ang) * tickEnd),
                      strokeWidth = if (isMajor) 1.3.dp.toPx() else 0.8.dp.toPx()
                    )
                  }
                }
              }

              // 12 O'Clock Vertical Silver-White Pill Alignment Window ([ 8 / 5 / 2 ])
              val pillWidth = 42.dp.toPx()
              val pillTop = cy - outerRingR + 3.dp.toPx()
              val pillBottom = cy - centerKnobR - 2.dp.toPx()
              val pillHeight = (pillBottom - pillTop).coerceAtLeast(60.dp.toPx())

              // Pill shadow
              drawRoundRect(
                color = Color.Black.copy(alpha = 0.7f),
                topLeft = Offset(cx - pillWidth / 2f + 2.dp.toPx(), pillTop + 2.dp.toPx()),
                size = Size(pillWidth, pillHeight),
                cornerRadius = CornerRadius(pillWidth / 2f),
                style = Stroke(width = 4.5.dp.toPx())
              )
              // Glossy 3D Silver-White Pill Frame
              drawRoundRect(
                brush = Brush.verticalGradient(
                  listOf(Color.White, Color(0xFFD1D5DB), Color.White)
                ),
                topLeft = Offset(cx - pillWidth / 2f, pillTop),
                size = Size(pillWidth, pillHeight),
                cornerRadius = CornerRadius(pillWidth / 2f),
                style = Stroke(width = 3.4.dp.toPx())
              )

              // Center 3D Glossy White/Chrome Spherical Knob with Padlock Icon
              drawCircle(
                color = Color.Black.copy(alpha = 0.75f),
                radius = centerKnobR + 3.dp.toPx(),
                center = Offset(cx, cy + 2.dp.toPx())
              )
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White,
                    Color(0xFFF3F4F6),
                    Color(0xFFD1D5DB),
                    Color(0xFF6B7280)
                  ),
                  center = Offset(cx - centerKnobR * 0.22f, cy - centerKnobR * 0.22f),
                  radius = centerKnobR * 1.25f
                ),
                radius = centerKnobR,
                center = Offset(cx, cy)
              )
              drawCircle(
                color = Color(0xFF374151),
                radius = centerKnobR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
              )

              // Crisp Black Padlock Icon at the exact center of the white 3D sphere (matching screenshot)
              val lockW = 18.dp.toPx()
              val lockH = 14.dp.toPx()
              val shackleW = 11.dp.toPx()
              val shackleH = 11.dp.toPx()
              // Shackle arch
              drawArc(
                color = Color(0xFF111827),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - shackleW / 2f, cy - lockH * 0.78f),
                size = Size(shackleW, shackleH),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
              )
              // Padlock body
              drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - lockW / 2f, cy - lockH * 0.22f),
                size = Size(lockW, lockH),
                cornerRadius = CornerRadius(2.5.dp.toPx())
              )
              drawRoundRect(
                color = Color(0xFF111827),
                topLeft = Offset(cx - lockW / 2f, cy - lockH * 0.22f),
                size = Size(lockW, lockH),
                cornerRadius = CornerRadius(2.5.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
              )
              // Keyhole dot & slot inside padlock
              drawCircle(
                color = Color(0xFF111827),
                radius = 1.8.dp.toPx(),
                center = Offset(cx, cy + lockH * 0.18f)
              )
              drawLine(
                color = Color(0xFF111827),
                start = Offset(cx, cy + lockH * 0.18f),
                end = Offset(cx, cy + lockH * 0.50f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
              )
            }

            // 2. Inner & Middle Ring Decorative Rotating Numerals + 12 O'Clock Pill Digits [ 8 / 5 / 2 ]
            // Top 12 O'Clock Vertical Silver Pill Aligned Digits (Outer = safeRingDigits[0], Mid = safeRingDigits[1], Inner = safeRingDigits[2])
            Text(
              text = safeRingDigits[1],
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
              ),
              color = Color.White,
              modifier = Modifier.offset(y = (-83).dp)
            )
            Text(
              text = safeRingDigits[2],
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
              ),
              color = Color.White,
              modifier = Modifier.offset(y = (-54).dp)
            )

            // Middle Ring Decorative Rotated Numerals (skipping 12 o'clock which is inside the pill)
            val midRingSampleDigits = listOf("6", "7", "8", "9", "0", "1", "2", "3", "4")
            midRingSampleDigits.forEachIndexed { i, mDigit ->
              val deg = (i + 1) * 36f
              val rad = (deg - 90f) * (PI / 180f).toFloat()
              val rDp = 83.dp
              Text(
                text = mDigit,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp
                ),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                  .offset(
                    x = (cos(rad) * rDp.value).dp,
                    y = (sin(rad) * rDp.value).dp
                  )
                  .graphicsLayer { rotationZ = deg }
              )
            }

            // Inner Ring Decorative Rotated Numerals (skipping 12 o'clock which is inside the pill)
            val innerRingSampleDigits = listOf("3", "4", "5", "6", "7", "8", "9", "0", "1")
            innerRingSampleDigits.forEachIndexed { i, iDigit ->
              val deg = (i + 1) * 36f
              val rad = (deg - 90f) * (PI / 180f).toFloat()
              val rDp = 54.dp
              Text(
                text = iDigit,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp
                ),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                  .offset(
                    x = (cos(rad) * rDp.value).dp,
                    y = (sin(rad) * rDp.value).dp
                  )
                  .graphicsLayer { rotationZ = deg }
              )
            }

            // 3. 10 Interactive Outer-Ring Safe Dial Digit Stations (keypad_digit_0 .. keypad_digit_9)
            // Ordered around the dial starting with "8" at 12 o'clock to match the screenshot's [8 / 5 / 2] alignment!
            val dialClockwiseOrder = listOf("8", "9", "0", "1", "2", "3", "4", "5", "6", "7")
            dialClockwiseOrder.forEachIndexed { stationIdx, digit ->
              val deg = stationIdx * 36f
              val angleRad = (deg - 90.0) * (PI / 180.0)
              val radiusDp = 114.dp
              val xOff = (cos(angleRad) * radiusDp.value).dp
              val yOff = (sin(angleRad) * radiusDp.value).dp
              val isTopPillStation = stationIdx == 0

              Box(
                modifier = Modifier
                  .offset(x = xOff, y = yOff)
                  .size(48.dp)
                  .clip(CircleShape)
                  .clickable(enabled = enabled) {
                    safeRingDigits[2] = safeRingDigits[1]
                    safeRingDigits[1] = safeRingDigits[0]
                    safeRingDigits[0] = digit
                    safeDialRotationStep++
                    onDigitPress(digit)
                  }
                  .semantics {
                    role = Role.Button
                    contentDescription = "Safe Dial Digit $digit"
                  }
                  .testTag("keypad_digit_$digit"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = if (isTopPillStation) safeRingDigits[0] else digit,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                  ),
                  color = if (isTopPillStation) Color.White else Color.White.copy(alpha = 0.92f),
                  modifier = Modifier.graphicsLayer {
                    rotationZ = if (isTopPillStation) 0f else deg
                  }
                )
              }
            }
          }

          // 4. Bottom Hardware Row: Left Brushed Steel [⌫ Back] & Right Brushed Steel ["Cancel"] Button (Exact Match to Screenshot)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Left Brushed-Steel Recessed Backspace Button
            Box(
              modifier = Modifier
                .size(width = 96.dp, height = 46.dp)
                .shadow(8.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(
                  Brush.verticalGradient(
                    listOf(Color(0xFF3A3F47), Color(0xFF1F2328), Color(0xFF2D3238))
                  )
                )
                .border(
                  width = 2.dp,
                  brush = Brush.verticalGradient(
                    listOf(Color(0xFF9CA3AF), Color(0xFF374151), Color(0xFF6B7280))
                  ),
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = enabled) {
                  safeDialRotationStep--
                  onBackspace()
                }
                .semantics {
                  role = Role.Button
                  contentDescription = "Backspace"
                }
                .testTag("keypad_backspace"),
              contentAlignment = Alignment.Center
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Backspace,
                  contentDescription = null,
                  tint = limeOrAccent,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = "Back",
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                  ),
                  color = limeOrAccent
                )
              }
            }

            // Right Brushed-Steel Recessed "Cancel" Button (Exact match to bottom-right button in user's screenshot!)
            Box(
              modifier = Modifier
                .size(width = 112.dp, height = 48.dp)
                .shadow(10.dp, RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
                .background(
                  Brush.verticalGradient(
                    listOf(Color(0xFF40454E), Color(0xFF22262B), Color(0xFF32373E))
                  )
                )
                .border(
                  width = 2.2.dp,
                  brush = Brush.verticalGradient(
                    listOf(Color(0xFFD1D5DB), Color(0xFF374151), Color(0xFF9CA3AF))
                  ),
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = enabled, onClick = confirmAction)
                .semantics {
                  role = Role.Button
                  contentDescription = if (onConfirm != null) "Confirm PIN" else "Cancel"
                }
                .testTag("keypad_clear"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (onConfirm != null) "Unlock" else "Cancel",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Medium,
                  fontSize = 16.sp,
                  letterSpacing = 0.5.sp
                ),
                color = limeOrAccent
              )
            }
          }
        }
      }

      // =======================================================================
      // 0B. 3D HORIZONTAL BARREL TUMBLER ROLLER WHEELS (Briefcase / Cryptex Rollers)
      // =======================================================================
      PinKeypadLayoutType.HORIZONTAL_BARREL_TUMBLER_WHEELS -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.verticalGradient(
                listOf(Color(0xFF252930), Color(0xFF111318), Color(0xFF1F232A))
              )
            )
            .border(
              2.dp,
              Brush.horizontalGradient(listOf(accentColor, Color(0xFF94A3B8), secondaryColor)),
              RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "3D KNURLED BARREL TUMBLER WHEELS • ROLL TO ALIGN",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.8.sp
            ),
            color = accentColor
          )

          val row1 = orderedDigits.subList(0, 5)
          val row2 = orderedDigits.subList(5, 10)
          listOf(row1, row2).forEach { barrelRow ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically
            ) {
              barrelRow.forEach { digit ->
                val dInt = digit.toIntOrNull() ?: 0
                val prevDigit = ((dInt + 9) % 10).toString()
                val nextDigit = ((dInt + 1) % 10).toString()
                Box(
                  modifier = Modifier
                    .size(width = 52.dp, height = 74.dp)
                    .shadow(8.dp, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      Brush.verticalGradient(
                        listOf(
                          Color(0xFF090B0E),
                          Color(0xFF374151),
                          Color(0xFF4B5563),
                          Color(0xFF374151),
                          Color(0xFF090B0E)
                        )
                      )
                    )
                    .border(
                      1.6.dp,
                      Brush.verticalGradient(listOf(Color(0xFF6B7280), accentColor, Color(0xFF6B7280))),
                      RoundedCornerShape(10.dp)
                    )
                    .clickable(enabled = enabled) { onDigitPress(digit) }
                    .semantics {
                      role = Role.Button
                      contentDescription = "Barrel Roller Digit $digit"
                    }
                    .testTag("keypad_digit_$digit"),
                  contentAlignment = Alignment.Center
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize().padding(vertical = 4.dp)
                  ) {
                    Text(
                      text = prevDigit,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                      color = Color.White.copy(alpha = 0.35f)
                    )
                    Box(
                      modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(26.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFF0F1319))
                        .border(1.dp, accentColor, RoundedCornerShape(5.dp)),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = digit,
                        style = MaterialTheme.typography.titleMedium.copy(
                          fontWeight = FontWeight.Black,
                          fontSize = 17.sp
                        ),
                        color = Color.White
                      )
                    }
                    Text(
                      text = nextDigit,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                      color = Color.White.copy(alpha = 0.35f)
                    )
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 128.dp,
              heightOverride = 46.dp,
              modifier = Modifier.weight(1f).testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 128.dp,
              heightOverride = 46.dp,
              modifier = Modifier.weight(1f).testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 0C. 3D PERFORATED ROTARY FINGER-HOLE SAFE / TELEPHONE WHEEL
      // =======================================================================
      PinKeypadLayoutType.CLASSIC_ROTARY_TELEPHONE_WHEEL -> {
        Box(
          modifier = Modifier
            .size(288.dp)
            .padding(2.dp),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = size.minDimension * 0.47f
            // Brushed steel base plate
            drawCircle(
              brush = Brush.sweepGradient(
                listOf(Color(0xFF1F242D), Color(0xFF525B6C), Color(0xFF171B22), Color(0xFF475060), Color(0xFF1F242D))
              ),
              radius = outerR,
              center = Offset(cx, cy)
            )
            drawCircle(
              brush = Brush.linearGradient(listOf(accentColor, Color.White, secondaryColor)),
              radius = outerR,
              center = Offset(cx, cy),
              style = Stroke(width = 3.5.dp.toPx())
            )
            // Chrome triangular finger-stop pawl at 4 o'clock
            val stopPawl = Path().apply {
              moveTo(cx + outerR * 0.96f, cy + outerR * 0.42f)
              lineTo(cx + outerR * 0.46f, cy + outerR * 0.18f)
              lineTo(cx + outerR * 0.62f, cy + outerR * 0.58f)
              close()
            }
            drawPath(stopPawl, Brush.linearGradient(listOf(Color.White, Color(0xFF94A3B8))))
          }

          // 10 Translucent 3D Finger Sockets Around the Rotary Wheel
          orderedDigits.forEachIndexed { idx, digit ->
            val angleRad = (idx * 32.0 - 110.0) * (PI / 180.0)
            val radiusDp = 104.dp
            val xOff = (cos(angleRad) * radiusDp.value).dp
            val yOff = (sin(angleRad) * radiusDp.value).dp
            Box(
              modifier = Modifier
                .offset(x = xOff, y = yOff)
                .size(50.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF334155))
                  )
                )
                .border(
                  2.dp,
                  Brush.linearGradient(listOf(Color.White, accentColor)),
                  CircleShape
                )
                .clickable(enabled = enabled) { onDigitPress(digit) }
                .semantics {
                  role = Role.Button
                  contentDescription = "Rotary Finger Hole $digit"
                }
                .testTag("keypad_digit_$digit"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = digit,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 18.sp
                ),
                color = Color.White
              )
            }
          }

          // Center Chrome Hub with Backspace & Confirm/Clear
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 44.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 44.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 0D. 3D SIMPLEX MECHANICAL PUSH-BUTTON SAFE CHAMBER
      // Twin vertical columns of deeply recessed steel push-pins + central turn-knob
      // =======================================================================
      PinKeypadLayoutType.SIMPLEX_PUSH_BUTTON_CHAMBER -> {
        Row(
          modifier = Modifier
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.verticalGradient(
                listOf(Color(0xFF2B303A), Color(0xFF14171D), Color(0xFF22262E))
              )
            )
            .border(
              2.2.dp,
              Brush.linearGradient(listOf(Color(0xFFD1D5DB), accentColor, Color(0xFF6B7280))),
              RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Left Column: Push-Pins 1..5
          Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (i in 0..4) {
              val d = orderedDigits[i]
              Realistic3DDigitKey(
                digit = d,
                colIndex = 0,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 78.dp,
                heightOverride = 42.dp,
                modifier = Modifier.testTag("keypad_digit_$d")
              )
            }
          }

          // Center Mechanical Turn-Knob & Chamber Switches
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Text(
              text = "SIMPLEX\nCHAMBER",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
              ),
              color = accentColor,
              textAlign = TextAlign.Center
            )
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 56.dp,
              heightOverride = 52.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 56.dp,
              heightOverride = 52.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }

          // Right Column: Push-Pins 6..0
          Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (i in 5..9) {
              val d = orderedDigits[i]
              Realistic3DDigitKey(
                digit = d,
                colIndex = 2,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 78.dp,
                heightOverride = 42.dp,
                modifier = Modifier.testTag("keypad_digit_$d")
              )
            }
          }
        }
      }

      PinKeypadLayoutType.TAROT_FAN_CARD_DECK,
      PinKeypadLayoutType.PIANO_OCTAVE_CRYSTAL_KEYS,
      PinKeypadLayoutType.SWISS_CHRONO_3_SUBDIALS,
      PinKeypadLayoutType.SUPERCAR_STEERING_COCKPIT,
      PinKeypadLayoutType.SLIDING_VAULT_BOLT_RAILS -> {
        RenderCategory11And12Keypad(
          style = style,
          orderedDigits = orderedDigits,
          accentColor = accentColor,
          secondaryColor = secondaryColor,
          enabled = enabled,
          onDigitPress = onDigitPress,
          onBackspace = onBackspace,
          onConfirm = onConfirm,
          confirmAction = confirmAction
        )
      }

      // =======================================================================
      // 1. FULL 360-DEGREE CIRCULAR ORBITAL WHEEL KEYPAD
      // Digits 1..9, 0 arranged in a real 3D circle around a central 3D Hub
      // =======================================================================
      PinKeypadLayoutType.ORBITAL_WHEEL_360 -> {
        Box(
          modifier = Modifier
            .size(286.dp)
            .padding(vertical = 2.dp),
          contentAlignment = Alignment.Center
        ) {
          // 3D Orbital Wheel Track, Spokes & Inner Hub Ring
          Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val wheelR = 104.dp.toPx()
            drawCircle(
              brush = Brush.radialGradient(
                listOf(accentColor.copy(alpha = 0.18f), Color(0xFF070E28).copy(alpha = 0.85f), Color.Transparent)
              ),
              radius = wheelR + 30.dp.toPx(),
              center = Offset(cx, cy)
            )
            // Outer & Inner 3D Metallic Track Rings
            drawCircle(
              brush = Brush.sweepGradient(listOf(accentColor, secondaryColor, Color.White, accentColor)),
              radius = wheelR + 24.dp.toPx(),
              center = Offset(cx, cy),
              style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
              color = accentColor.copy(alpha = 0.45f),
              radius = wheelR,
              center = Offset(cx, cy),
              style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
              color = secondaryColor.copy(alpha = 0.5f),
              radius = 52.dp.toPx(),
              center = Offset(cx, cy),
              style = Stroke(width = 1.8.dp.toPx())
            )
            for (i in 0 until 10) {
              val ang = (i * 36f - 90f) * (PI / 180f).toFloat()
              drawLine(
                color = accentColor.copy(alpha = 0.28f),
                start = Offset(cx + cos(ang) * 52.dp.toPx(), cy + sin(ang) * 52.dp.toPx()),
                end = Offset(cx + cos(ang) * wheelR, cy + sin(ang) * wheelR),
                strokeWidth = 1.2.dp.toPx()
              )
            }
          }

          // 10 Digits Orbiting 360 Degrees Around the Wheel
          orderedDigits.forEachIndexed { idx, digit ->
            val angleRad = (idx * 36.0 - 90.0) * (PI / 180.0)
            val radiusDp = 104.dp
            val xOff = (cos(angleRad) * radiusDp.value).dp
            val yOff = (sin(angleRad) * radiusDp.value).dp
            Realistic3DDigitKey(
              digit = digit,
              colIndex = idx % 3,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(digit) },
              widthOverride = 50.dp,
              heightOverride = 50.dp,
              modifier = Modifier
                .offset(x = xOff, y = yOff)
                .testTag("keypad_digit_$digit")
            )
          }

          // Center 3D Reactor Core Hub with [⌫] and [✓]
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 44.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 44.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 2. 2×5 PANORAMIC HORIZONTAL CONSOLE MATRIX
      // Row 1: [1 2 3 4 5], Row 2: [6 7 8 9 0], Row 3: [⌫ BACK] [✓ UNLOCK]
      // =======================================================================
      PinKeypadLayoutType.PANORAMIC_2X5 -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.verticalGradient(
                listOf(Color(0xFF101938).copy(alpha = 0.85f), Color(0xFF070C1E).copy(alpha = 0.92f))
              )
            )
            .border(
              1.5.dp,
              Brush.horizontalGradient(listOf(accentColor, Color.White.copy(alpha = 0.6f), secondaryColor)),
              RoundedCornerShape(22.dp)
            )
            .padding(horizontal = 10.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          val row1 = orderedDigits.subList(0, 5)
          val row2 = orderedDigits.subList(5, 10)
          listOf(row1, row2).forEach { rowDigits ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically
            ) {
              rowDigits.forEachIndexed { cIdx, digit ->
                Realistic3DDigitKey(
                  digit = digit,
                  colIndex = cIdx % 3,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(digit) },
                  widthOverride = 54.dp,
                  heightOverride = 52.dp,
                  modifier = Modifier.testTag("keypad_digit_$digit")
                )
              }
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 128.dp,
              heightOverride = 48.dp,
              modifier = Modifier
                .weight(1f)
                .testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 128.dp,
              heightOverride = 48.dp,
              modifier = Modifier
                .weight(1f)
                .testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 3. SPLIT DUAL-WING ERGONOMIC COCKPIT UI
      // Left Wing: 1..5 | Center 3D Reactor Spine (⌫, ✓) | Right Wing: 6..0
      // =======================================================================
      PinKeypadLayoutType.SPLIT_DUAL_WINGS -> {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Left Wing (Digits 1..5)
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(CutCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp))
              .background(Color(0xFF0A1430).copy(alpha = 0.78f))
              .border(
                1.4.dp,
                accentColor.copy(alpha = 0.75f),
                CutCornerShape(topStart = 18.dp, bottomStart = 18.dp, topEnd = 6.dp, bottomEnd = 6.dp)
              )
              .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 0..1) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 0,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 52.dp,
                  heightOverride = 48.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 2..3) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 0,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 52.dp,
                  heightOverride = 48.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            val d5 = orderedDigits[4]
            Realistic3DDigitKey(
              digit = d5,
              colIndex = 0,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(d5) },
              widthOverride = 110.dp,
              heightOverride = 46.dp,
              modifier = Modifier.testTag("keypad_digit_$d5")
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Center 3D Turbine Reactor Spine (⌫ & ✓)
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(
                Brush.verticalGradient(
                  listOf(accentColor.copy(alpha = 0.25f), Color(0xFF090F26), secondaryColor.copy(alpha = 0.25f))
                )
              )
              .border(1.4.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(50))
              .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 48.dp,
              heightOverride = 52.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Box(
              modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color.White, accentColor)))
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 48.dp,
              heightOverride = 52.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Right Wing (Digits 6..9, 0)
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(CutCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 6.dp, bottomStart = 6.dp))
              .background(Color(0xFF0A1430).copy(alpha = 0.78f))
              .border(
                1.4.dp,
                secondaryColor.copy(alpha = 0.75f),
                CutCornerShape(topEnd = 18.dp, bottomEnd = 18.dp, topStart = 6.dp, bottomStart = 6.dp)
              )
              .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 5..6) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 2,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 52.dp,
                  heightOverride = 48.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 7..8) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 2,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 52.dp,
                  heightOverride = 48.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            val d0 = orderedDigits[9]
            Realistic3DDigitKey(
              digit = d0,
              colIndex = 2,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(d0) },
              widthOverride = 110.dp,
              heightOverride = 46.dp,
              modifier = Modifier.testTag("keypad_digit_$d0")
            )
          }
        }
      }

      // =======================================================================
      // 4. PYRAMID / DELTA TIERED KEYPAD LAYOUT
      // Tier 1: [1], Tier 2: [2 3], Tier 3: [4 5 6], Tier 4: [⌫ 7 8 9 0 ✓]
      // =======================================================================
      PinKeypadLayoutType.PYRAMID_DELTA_TIERED -> {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          // Glowing 3D Pyramid Delta Frame behind the tiered keys
          Canvas(modifier = Modifier.fillMaxWidth().height(255.dp)) {
            val triangle = Path().apply {
              moveTo(size.width / 2f, 4.dp.toPx())
              lineTo(size.width * 0.96f, size.height - 6.dp.toPx())
              lineTo(size.width * 0.04f, size.height - 6.dp.toPx())
              close()
            }
            drawPath(
              path = triangle,
              brush = Brush.verticalGradient(
                listOf(accentColor.copy(alpha = 0.22f), secondaryColor.copy(alpha = 0.12f), Color.Transparent)
              )
            )
            drawPath(
              path = triangle,
              brush = Brush.linearGradient(listOf(accentColor, Color.White, secondaryColor)),
              style = Stroke(width = 2.dp.toPx())
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            // Tier 1: [1]
            Realistic3DDigitKey(
              digit = orderedDigits[0],
              colIndex = 1,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(orderedDigits[0]) },
              widthOverride = 64.dp,
              heightOverride = 46.dp,
              modifier = Modifier.testTag("keypad_digit_${orderedDigits[0]}")
            )
            // Tier 2: [2] [3]
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              for (i in 1..2) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 64.dp,
                  heightOverride = 46.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Tier 3: [4] [5] [6]
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              for (i in 3..5) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i - 3,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 64.dp,
                  heightOverride = 46.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Tier 4: [7] [8] [9] [0]
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              for (i in 6..9) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i % 3,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 60.dp,
                  heightOverride = 46.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Base Control Wing Bar: [⌫] [✓]
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
              Realistic3DActionKey(
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                isConfirmKey = false,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = onBackspace,
                widthOverride = 96.dp,
                heightOverride = 44.dp,
                modifier = Modifier.testTag("keypad_backspace")
              )
              Realistic3DActionKey(
                icon = Icons.Default.Check,
                contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
                isConfirmKey = true,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = confirmAction,
                widthOverride = 96.dp,
                heightOverride = 44.dp,
                modifier = Modifier.testTag("keypad_clear")
              )
            }
          }
        }
      }

      // =======================================================================
      // 5. RECESSED ARMORED DIGITAL SAFE TERMINAL BOX
      // Heavy bolted bank-safe keypad box with top LED status strip
      // =======================================================================
      PinKeypadLayoutType.SAFE_TERMINAL_BOX -> {
        Column(
          modifier = Modifier
            .fillMaxWidth(0.94f)
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.verticalGradient(
                listOf(Color(0xFF1E293B), Color(0xFF0B111E), Color(0xFF172030))
              )
            )
            .border(
              width = 2.dp,
              brush = Brush.linearGradient(listOf(accentColor, Color(0xFF94A3B8), secondaryColor)),
              shape = RoundedCornerShape(18.dp)
            )
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Armored Safe Terminal Header Strip with corner rivets
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(6.dp))
              .background(Color(0xFF050A14))
              .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
              .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "VAULT TERMINAL • ARMORED",
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
              ),
              color = accentColor
            )
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(StatusArmed)
            )
          }

          val rows = listOf(
            orderedDigits.subList(0, 3),
            orderedDigits.subList(3, 6),
            orderedDigits.subList(6, 9)
          )
          rows.forEach { rowDigits ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
              verticalAlignment = Alignment.CenterVertically
            ) {
              rowDigits.forEachIndexed { colIndex, digit ->
                Realistic3DDigitKey(
                  digit = digit,
                  colIndex = colIndex,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(digit) },
                  widthOverride = 82.dp,
                  heightOverride = 50.dp,
                  modifier = Modifier.testTag("keypad_digit_$digit")
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 82.dp,
              heightOverride = 50.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DDigitKey(
              digit = orderedDigits[9],
              colIndex = 1,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(orderedDigits[9]) },
              widthOverride = 82.dp,
              heightOverride = 50.dp,
              modifier = Modifier.testTag("keypad_digit_${orderedDigits[9]}")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 82.dp,
              heightOverride = 50.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 6. DIAMOND RHOMBUS CROSS FORMATION (1 - 2,3 - 4,5,6,7 - 8,9 - ⌫,0,✓)
      // =======================================================================
      PinKeypadLayoutType.DIAMOND_RHOMBUS_CROSS -> {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.fillMaxWidth().height(260.dp)) {
            val diamond = Path().apply {
              moveTo(size.width / 2f, 2.dp.toPx())
              lineTo(size.width * 0.96f, size.height * 0.48f)
              lineTo(size.width / 2f, size.height - 4.dp.toPx())
              lineTo(size.width * 0.04f, size.height * 0.48f)
              close()
            }
            drawPath(
              diamond,
              Brush.radialGradient(listOf(accentColor.copy(alpha = 0.20f), secondaryColor.copy(alpha = 0.08f), Color.Transparent))
            )
            drawPath(
              diamond,
              Brush.linearGradient(listOf(accentColor, Color.White, secondaryColor)),
              style = Stroke(width = 1.8.dp.toPx())
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            // Row 1 (Apex): [1]
            Realistic3DDigitKey(
              digit = orderedDigits[0],
              colIndex = 1,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(orderedDigits[0]) },
              widthOverride = 58.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_digit_${orderedDigits[0]}")
            )
            // Row 2: [2] [3]
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
              for (i in 1..2) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 60.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Row 3 (Widest Equator): [4] [5] [6] [7]
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              for (i in 3..6) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i % 3,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 58.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Row 4: [8] [9]
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
              for (i in 7..8) {
                Realistic3DDigitKey(
                  digit = orderedDigits[i],
                  colIndex = i % 3,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(orderedDigits[i]) },
                  widthOverride = 60.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_${orderedDigits[i]}")
                )
              }
            }
            // Row 5 (Bottom Point): [⌫] [0] [✓]
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Realistic3DActionKey(
                icon = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Backspace",
                isConfirmKey = false,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = onBackspace,
                widthOverride = 62.dp,
                heightOverride = 44.dp,
                modifier = Modifier.testTag("keypad_backspace")
              )
              Realistic3DDigitKey(
                digit = orderedDigits[9],
                colIndex = 1,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(orderedDigits[9]) },
                widthOverride = 62.dp,
                heightOverride = 44.dp,
                modifier = Modifier.testTag("keypad_digit_${orderedDigits[9]}")
              )
              Realistic3DActionKey(
                icon = Icons.Default.Check,
                contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
                isConfirmKey = true,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = confirmAction,
                widthOverride = 62.dp,
                heightOverride = 44.dp,
                modifier = Modifier.testTag("keypad_clear")
              )
            }
          }
        }
      }

      // =======================================================================
      // 7. INTERLOCKING 3D HONEYCOMB HIVE CLUSTER LAYOUT
      // =======================================================================
      PinKeypadLayoutType.HEXAGON_HIVE_CLUSTER -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          val rows = listOf(
            orderedDigits.subList(0, 3),
            orderedDigits.subList(3, 6),
            orderedDigits.subList(6, 9)
          )
          rows.forEach { rowDigits ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              rowDigits.forEachIndexed { colIndex, digit ->
                Realistic3DDigitKey(
                  digit = digit,
                  colIndex = colIndex,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(digit) },
                  widthOverride = 74.dp,
                  heightOverride = 52.dp,
                  modifier = Modifier
                    .offset(y = if (colIndex == 1) (-10).dp else 4.dp)
                    .testTag("keypad_digit_$digit")
                )
              }
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 74.dp,
              heightOverride = 52.dp,
              modifier = Modifier
                .offset(y = 4.dp)
                .testTag("keypad_backspace")
            )
            Realistic3DDigitKey(
              digit = orderedDigits[9],
              colIndex = 1,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(orderedDigits[9]) },
              widthOverride = 74.dp,
              heightOverride = 52.dp,
              modifier = Modifier
                .offset(y = (-10).dp)
                .testTag("keypad_digit_${orderedDigits[9]}")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 74.dp,
              heightOverride = 52.dp,
              modifier = Modifier
                .offset(y = 4.dp)
                .testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 8. VERTICAL TWIN-PILLAR SKYSCRAPER TOWERS CONSOLE
      // Left Tower: [1, 2, 3, 4, 5] | Center Bridge: [⌫, ✓] | Right Tower: [6, 7, 8, 9, 0]
      // =======================================================================
      PinKeypadLayoutType.VERTICAL_TWIN_TOWERS -> {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Left Vertical 5-Key Tower (1..5)
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF09132C).copy(alpha = 0.85f))
              .border(1.4.dp, accentColor, RoundedCornerShape(16.dp))
              .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (i in 0..4) {
              val d = orderedDigits[i]
              Realistic3DDigitKey(
                digit = d,
                colIndex = 0,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 86.dp,
                heightOverride = 40.dp,
                modifier = Modifier.testTag("keypad_digit_$d")
              )
            }
          }

          // Center High-Voltage Bridge Column
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 56.dp,
              heightOverride = 56.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 56.dp,
              heightOverride = 56.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }

          // Right Vertical 5-Key Tower (6..0)
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF09132C).copy(alpha = 0.85f))
              .border(1.4.dp, secondaryColor, RoundedCornerShape(16.dp))
              .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (i in 5..9) {
              val d = orderedDigits[i]
              Realistic3DDigitKey(
                digit = d,
                colIndex = 2,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 86.dp,
                heightOverride = 40.dp,
                modifier = Modifier.testTag("keypad_digit_$d")
              )
            }
          }
        }
      }

      // =======================================================================
      // 9. GAMING CROSS D-PAD & MECHA CONTROLLER DECK
      // =======================================================================
      PinKeypadLayoutType.ARCADE_CROSS_DPAD -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(CutCornerShape(18.dp))
            .background(Color(0xFF0A142E).copy(alpha = 0.82f))
            .border(1.5.dp, Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor)), CutCornerShape(18.dp))
            .padding(vertical = 10.dp, horizontal = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val rows = listOf(
            orderedDigits.subList(0, 3),
            orderedDigits.subList(3, 6),
            orderedDigits.subList(6, 9)
          )
          rows.forEachIndexed { rIdx, rowDigits ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(if (rIdx == 1) 14.dp else 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              rowDigits.forEachIndexed { cIdx, digit ->
                val isCenterCross = rIdx == 1 || cIdx == 1
                Realistic3DDigitKey(
                  digit = digit,
                  colIndex = if (isCenterCross) 1 else cIdx,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(digit) },
                  widthOverride = if (isCenterCross) 78.dp else 68.dp,
                  heightOverride = 48.dp,
                  modifier = Modifier.testTag("keypad_digit_$digit")
                )
              }
            }
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DActionKey(
              icon = Icons.AutoMirrored.Filled.Backspace,
              contentDescription = "Backspace",
              isConfirmKey = false,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = onBackspace,
              widthOverride = 72.dp,
              heightOverride = 48.dp,
              modifier = Modifier.testTag("keypad_backspace")
            )
            Realistic3DDigitKey(
              digit = orderedDigits[9],
              colIndex = 1,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(orderedDigits[9]) },
              widthOverride = 78.dp,
              heightOverride = 48.dp,
              modifier = Modifier.testTag("keypad_digit_${orderedDigits[9]}")
            )
            Realistic3DActionKey(
              icon = Icons.Default.Check,
              contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
              isConfirmKey = true,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = confirmAction,
              widthOverride = 72.dp,
              heightOverride = 48.dp,
              modifier = Modifier.testTag("keypad_clear")
            )
          }
        }
      }

      // =======================================================================
      // 10. DEEP CRESCENT HALF-MOON ARC & 11. ISOMETRIC 3D CUBE DECK & 12. STANDARD
      // =======================================================================
      else -> {
        val isCrescent = style.keypadLayoutType == PinKeypadLayoutType.CRESCENT_DEEP_ARC
        val isIsometric = style.keypadLayoutType == PinKeypadLayoutType.ISOMETRIC_CUBE_DECK

        val rows = listOf(
          orderedDigits.subList(0, 3),
          orderedDigits.subList(3, 6),
          orderedDigits.subList(6, 9)
        )

        rows.forEachIndexed { rowIdx, rowDigits ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .offset(x = if (isIsometric) ((rowIdx - 1) * 8).dp else 0.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            rowDigits.forEachIndexed { colIndex, digit ->
              val staggerOffset = when {
                isCrescent -> if (colIndex == 1) 8.dp else (-10).dp
                isIsometric -> ((colIndex - 1) * (-5)).dp
                (style == Pin3DStyle.HONEYCOMB_ARMOR || style == Pin3DStyle.QUANTUM_HEXAGON) && colIndex == 1 -> (-5).dp
                style == Pin3DStyle.TITANIUM_ARCADE_PAD && rowIdx % 2 == 1 -> (-2).dp
                else -> 0.dp
              }
              val rotationDeg = when {
                isCrescent && colIndex == 0 -> -10f
                isCrescent && colIndex == 2 -> 10f
                else -> 0f
              }
              Realistic3DDigitKey(
                digit = digit,
                colIndex = colIndex,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(digit) },
                modifier = Modifier
                  .offset(y = staggerOffset)
                  .graphicsLayer { rotationZ = rotationDeg }
                  .testTag("keypad_digit_$digit")
              )
            }
          }
        }

        // Bottom Row: [⌫ Backspace] (left), [0] (center), [✓ Checkmark] (right)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .offset(x = if (isIsometric) 12.dp else 0.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            modifier = Modifier
              .offset(y = if (isCrescent) (-10).dp else 0.dp)
              .graphicsLayer { rotationZ = if (isCrescent) -10f else 0f }
              .testTag("keypad_backspace")
          )

          Realistic3DDigitKey(
            digit = orderedDigits[9],
            colIndex = 1,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = { onDigitPress(orderedDigits[9]) },
            modifier = Modifier
              .offset(y = if (isCrescent) 8.dp else 0.dp)
              .testTag("keypad_digit_${orderedDigits[9]}")
          )

          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            modifier = Modifier
              .offset(y = if (isCrescent) (-10).dp else 0.dp)
              .graphicsLayer { rotationZ = if (isCrescent) 10f else 0f }
              .testTag("keypad_clear")
          )
        }
      }
    }
  }
}

@Composable
private fun RenderCategory11And12Keypad(
  style: Pin3DStyle,
  orderedDigits: List<String>,
  accentColor: Color,
  secondaryColor: Color,
  enabled: Boolean,
  onDigitPress: (String) -> Unit,
  onBackspace: () -> Unit,
  onConfirm: (() -> Unit)?,
  confirmAction: () -> Unit
) {
  when (style.keypadLayoutType) {
    PinKeypadLayoutType.TAROT_FAN_CARD_DECK -> {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        val upperFan = orderedDigits.subList(0, 5)
        val lowerFan = orderedDigits.subList(5, 10)
        listOf(upperFan, lowerFan).forEach { fanRow ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
          ) {
            fanRow.forEachIndexed { idx, digit ->
              val fanTilt = (idx - 2) * 7f
              val fanYOffset = kotlin.math.abs(idx - 2) * 5
              Realistic3DDigitKey(
                digit = digit,
                colIndex = idx % 3,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(digit) },
                widthOverride = 56.dp,
                heightOverride = 72.dp,
                modifier = Modifier
                  .offset(y = fanYOffset.dp)
                  .graphicsLayer { rotationZ = fanTilt }
                  .testTag("keypad_digit_$digit")
              )
            }
          }
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            widthOverride = 108.dp,
            heightOverride = 46.dp,
            modifier = Modifier.testTag("keypad_backspace")
          )
          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            widthOverride = 108.dp,
            heightOverride = 46.dp,
            modifier = Modifier.testTag("keypad_clear")
          )
        }
      }
    }

    PinKeypadLayoutType.PIANO_OCTAVE_CRYSTAL_KEYS -> {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF0A1026), Color(0xFF050814), Color(0xFF0E1734))
            )
          )
          .border(1.8.dp, Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor)), RoundedCornerShape(20.dp))
          .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "3D CRYSTAL PRISM OCTAVE • HARMONIC CHORD KEYS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp
          ),
          color = accentColor
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          for (i in 7..9) {
            val sharpDigit = orderedDigits[i]
            Realistic3DDigitKey(
              digit = sharpDigit,
              colIndex = 1,
              style = style,
              accentColor = secondaryColor,
              enabled = enabled,
              onClick = { onDigitPress(sharpDigit) },
              widthOverride = 56.dp,
              heightOverride = 52.dp,
              modifier = Modifier.testTag("keypad_digit_$sharpDigit")
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.Bottom
        ) {
          for (i in 0..6) {
            val whiteKeyDigit = orderedDigits[i]
            Realistic3DDigitKey(
              digit = whiteKeyDigit,
              colIndex = i % 3,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(whiteKeyDigit) },
              widthOverride = 40.dp,
              heightOverride = 82.dp,
              modifier = Modifier.testTag("keypad_digit_$whiteKeyDigit")
            )
          }
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            widthOverride = 112.dp,
            heightOverride = 44.dp,
            modifier = Modifier.testTag("keypad_backspace")
          )
          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            widthOverride = 112.dp,
            heightOverride = 44.dp,
            modifier = Modifier.testTag("keypad_clear")
          )
        }
      }
    }

    PinKeypadLayoutType.SWISS_CHRONO_3_SUBDIALS -> {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(136.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF090D16))))
              .border(2.dp, Brush.sweepGradient(listOf(accentColor, Color.White, secondaryColor, accentColor)), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            for (i in 0..2) {
              val d = orderedDigits[i]
              val ang = (i * 120.0 - 90.0) * (PI / 180.0)
              val rad = 38.dp
              Realistic3DDigitKey(
                digit = d,
                colIndex = 0,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 44.dp,
                heightOverride = 44.dp,
                modifier = Modifier
                  .offset(x = (cos(ang) * rad.value).dp, y = (sin(ang) * rad.value).dp)
                  .testTag("keypad_digit_$d")
              )
            }
          }

          Box(
            modifier = Modifier
              .size(136.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF090D16))))
              .border(2.dp, Brush.sweepGradient(listOf(secondaryColor, Color.White, accentColor, secondaryColor)), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            for (i in 3..5) {
              val d = orderedDigits[i]
              val ang = ((i - 3) * 120.0 - 90.0) * (PI / 180.0)
              val rad = 38.dp
              Realistic3DDigitKey(
                digit = d,
                colIndex = 2,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 44.dp,
                heightOverride = 44.dp,
                modifier = Modifier
                  .offset(x = (cos(ang) * rad.value).dp, y = (sin(ang) * rad.value).dp)
                  .testTag("keypad_digit_$d")
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            widthOverride = 56.dp,
            heightOverride = 56.dp,
            modifier = Modifier.testTag("keypad_backspace")
          )

          Box(
            modifier = Modifier
              .size(148.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(Color(0xFF241C0C), Color(0xFF0B0E17))))
              .border(2.2.dp, Brush.linearGradient(listOf(accentColor, Color.White, secondaryColor)), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            for (i in 6..9) {
              val d = orderedDigits[i]
              val ang = ((i - 6) * 90.0 - 90.0) * (PI / 180.0)
              val rad = 44.dp
              Realistic3DDigitKey(
                digit = d,
                colIndex = 1,
                style = style,
                accentColor = accentColor,
                enabled = enabled,
                onClick = { onDigitPress(d) },
                widthOverride = 44.dp,
                heightOverride = 44.dp,
                modifier = Modifier
                  .offset(x = (cos(ang) * rad.value).dp, y = (sin(ang) * rad.value).dp)
                  .testTag("keypad_digit_$d")
              )
            }
          }

          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            widthOverride = 56.dp,
            heightOverride = 56.dp,
            modifier = Modifier.testTag("keypad_clear")
          )
        }
      }
    }

    PinKeypadLayoutType.SUPERCAR_STEERING_COCKPIT -> {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(28.dp))
          .background(
            Brush.verticalGradient(listOf(Color(0xFF1B1E26), Color(0xFF0B0D12), Color(0xFF171A22)))
          )
          .border(2.dp, Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor)), RoundedCornerShape(28.dp))
          .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            widthOverride = 84.dp,
            heightOverride = 42.dp,
            modifier = Modifier.testTag("keypad_backspace")
          )
          Text(
            text = "V12 COCKPIT\nRPM SHIFT",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 8.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 1.sp
            ),
            color = accentColor,
            textAlign = TextAlign.Center
          )
          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            widthOverride = 84.dp,
            heightOverride = 42.dp,
            modifier = Modifier.testTag("keypad_clear")
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 0..1) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 0,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 54.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 2..3) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 0,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 54.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            val d5 = orderedDigits[4]
            Realistic3DDigitKey(
              digit = d5,
              colIndex = 0,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(d5) },
              widthOverride = 114.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_digit_$d5")
            )
          }

          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(Brush.radialGradient(listOf(accentColor, Color(0xFF111827))))
              .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "START\nENGINE",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontWeight = FontWeight.Black),
              color = Color.White,
              textAlign = TextAlign.Center
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 5..6) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 2,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 54.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              for (i in 7..8) {
                val d = orderedDigits[i]
                Realistic3DDigitKey(
                  digit = d,
                  colIndex = 2,
                  style = style,
                  accentColor = accentColor,
                  enabled = enabled,
                  onClick = { onDigitPress(d) },
                  widthOverride = 54.dp,
                  heightOverride = 44.dp,
                  modifier = Modifier.testTag("keypad_digit_$d")
                )
              }
            }
            val d0 = orderedDigits[9]
            Realistic3DDigitKey(
              digit = d0,
              colIndex = 2,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(d0) },
              widthOverride = 114.dp,
              heightOverride = 44.dp,
              modifier = Modifier.testTag("keypad_digit_$d0")
            )
          }
        }
      }
    }

    else -> {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.verticalGradient(listOf(Color(0xFF161B26), Color(0xFF0A0D14), Color(0xFF141822)))
          )
          .border(1.8.dp, Brush.horizontalGradient(listOf(accentColor, Color.White, secondaryColor)), RoundedCornerShape(18.dp))
          .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        for (rowIdx in 0..4) {
          val leftDigit = orderedDigits[rowIdx]
          val rightDigit = orderedDigits[rowIdx + 5]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Realistic3DDigitKey(
              digit = leftDigit,
              colIndex = 0,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(leftDigit) },
              widthOverride = 112.dp,
              heightOverride = 40.dp,
              modifier = Modifier.testTag("keypad_digit_$leftDigit")
            )
            Box(
              modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color.White, accentColor, Color.Transparent)))
            )
            Realistic3DDigitKey(
              digit = rightDigit,
              colIndex = 2,
              style = style,
              accentColor = accentColor,
              enabled = enabled,
              onClick = { onDigitPress(rightDigit) },
              widthOverride = 112.dp,
              heightOverride = 40.dp,
              modifier = Modifier.testTag("keypad_digit_$rightDigit")
            )
          }
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Realistic3DActionKey(
            icon = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = "Backspace",
            isConfirmKey = false,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = onBackspace,
            widthOverride = 112.dp,
            heightOverride = 42.dp,
            modifier = Modifier.testTag("keypad_backspace")
          )
          Realistic3DActionKey(
            icon = Icons.Default.Check,
            contentDescription = if (onConfirm != null) "Confirm PIN" else "Clear PIN",
            isConfirmKey = true,
            style = style,
            accentColor = accentColor,
            enabled = enabled,
            onClick = confirmAction,
            widthOverride = 112.dp,
            heightOverride = 42.dp,
            modifier = Modifier.testTag("keypad_clear")
          )
        }
      }
    }
  }
}

@Composable
private fun Realistic3DDigitKey(
  digit: String,
  colIndex: Int,
  style: Pin3DStyle,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  widthOverride: androidx.compose.ui.unit.Dp? = null,
  heightOverride: androidx.compose.ui.unit.Dp? = null
) {
  var isPressed by remember { mutableStateOf(false) }
  val secondaryColor = Color(style.secondaryAccentHex)

  // Distinct key geometry per style across all 80 styles
  val keyShape = when (style) {
    Pin3DStyle.NEON_GLASS_3D,
    Pin3DStyle.LIQUID_GLASS_3D,
    Pin3DStyle.CRYSTAL_DIAMOND_3D,
    Pin3DStyle.FLOATING_ORB_3D,
    Pin3DStyle.ROTARY_VAULT_ORBITAL,
    Pin3DStyle.CONCENTRIC_RING_NESTED,
    Pin3DStyle.BIOMETRIC_VAULT_DIAL,
    Pin3DStyle.ROSE_GOLD_CARBON,
    Pin3DStyle.LIQUID_CHROME_DROPLET,
    Pin3DStyle.NEBULA_DEEP_SPACE,
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE,
    Pin3DStyle.BLACK_HOLE_HORIZON,
    Pin3DStyle.LUNAR_APOLLO_DARK,
    Pin3DStyle.PULSAR_NEUTRON_BEACON,
    Pin3DStyle.SATURN_ICE_RINGS,
    Pin3DStyle.COSMIC_STARGATE_PORTAL,
    Pin3DStyle.ECLIPSE_DARK_RING,
    Pin3DStyle.PLASMA_CORE_REACTOR,
    Pin3DStyle.GHOST_MINIMAL_LINE,
    Pin3DStyle.BIOLUMINESCENT_ABYSS,
    Pin3DStyle.BANK_VAULT_DIAL,
    Pin3DStyle.TITAN_GEAR_KEYPAD,
    Pin3DStyle.ROTARY_SAFE_LOCK,
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH,
    Pin3DStyle.BRASS_TUMBLER_SAFE,
    Pin3DStyle.ORBITAL_WHEEL_360,
    Pin3DStyle.QUANTUM_SPHERE_GYRO,
    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> CircleShape

    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX,
    Pin3DStyle.PYRAMID_APEX_DELTA -> CutCornerShape(percent = 36)

    Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
    Pin3DStyle.QUANTUM_HEXAGON,
    Pin3DStyle.OCTAGON_PRISM_BEVEL,
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM,
    Pin3DStyle.METEORITE_CHONDRITE_STONE,
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.ARC_REACTOR_CORE,
    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT,
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> CutCornerShape(percent = 28)

    Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK,
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS -> RoundedCornerShape(
      topStart = 4.dp,
      topEnd = 20.dp,
      bottomEnd = 4.dp,
      bottomStart = 20.dp
    )

    Pin3DStyle.OBSIDIAN_LUXURY,
    Pin3DStyle.CYBER_MATRIX_HUD,
    Pin3DStyle.STEALTH_MILITARY_MATTE,
    Pin3DStyle.OBSIDIAN_LUXURY_GLASS,
    Pin3DStyle.CAST_IRON_INDUSTRIAL,
    Pin3DStyle.SUB_ZERO_CRYO_CHAMBER,
    Pin3DStyle.EMP_LIGHTNING_ARC,
    Pin3DStyle.CYBER_DECK_GLITCH,
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE,
    Pin3DStyle.HYDRAULIC_PISTON_GATE,
    Pin3DStyle.CYBER_HUD_COCKPIT -> CutCornerShape(12.dp)

    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.PILL_CAPSULE_FLOATING,
    Pin3DStyle.CURVED_ARC_HORIZON,
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER,
    Pin3DStyle.HALF_MOON_CRESCENT_ARC -> RoundedCornerShape(50)

    Pin3DStyle.AURORA_GRADIENT_3D,
    Pin3DStyle.TITANIUM_ARCADE_PAD,
    Pin3DStyle.SEGMENTED_CROSS_ARCADE,
    Pin3DStyle.BRUSHED_DAMASCUS_STEEL,
    Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR,
    Pin3DStyle.BRUSHED_TITANIUM_ALLOY,
    Pin3DStyle.ROYAL_MARBLE_GOLD,
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE,
    Pin3DStyle.SYNTHWAVE_RETRO_SUNSET,
    Pin3DStyle.STAR_CONSTELLATION_ZODIAC,
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON,
    Pin3DStyle.HOLO_WIREFRAME_PRISM -> RoundedCornerShape(14.dp)

    Pin3DStyle.NEOMORPHIC_SOFT_3D,
    Pin3DStyle.FROSTED_AURORA_GLASS,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE,
    Pin3DStyle.VAPORWAVE_NEON_PASTEL -> RoundedCornerShape(18.dp)

    Pin3DStyle.SEGMENTED_DIGITAL_LED,
    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD -> RoundedCornerShape(8.dp)
    Pin3DStyle.SPATIAL_DEPTH_3D -> RoundedCornerShape(15.dp)
    else -> RoundedCornerShape(16.dp)
  }

  val isCircular = keyShape == CircleShape
  val keyWidth = widthOverride ?: when {
    isCircular -> 66.dp
    style == Pin3DStyle.CYBER_CORE_3D || style == Pin3DStyle.PILL_CAPSULE_FLOATING || style == Pin3DStyle.CURVED_ARC_HORIZON || style == Pin3DStyle.HALF_MOON_CRESCENT_ARC -> 82.dp
    else -> 78.dp
  }
  val keyHeight = heightOverride ?: if (isCircular) 66.dp else 56.dp

  // Column-aware border/glow color
  val columnRimColor = when (style) {
    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.SPATIAL_DEPTH_3D,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> when (colIndex) {
      0 -> Color(0xFF00F0FF)
      1 -> Color(0xFFA855F7)
      else -> Color(0xFFFF2E93)
    }
    Pin3DStyle.FLOATING_ORB_3D -> when (colIndex) {
      0 -> Color(0xFF00E5FF)
      1 -> Color(0xFF60A5FA)
      else -> Color(0xFFD946EF)
    }
    Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
    Pin3DStyle.BRUSHED_TITANIUM_ALLOY -> Color(0xFFE2E8F0)
    else -> when (colIndex) {
      0 -> accentColor
      1 -> Color(0xFF60A5FA)
      else -> secondaryColor
    }
  }

  // Distinct surface material per style across all 70 styles
  val topFaceBrush = when {
    isPressed -> Brush.linearGradient(
      listOf(columnRimColor.copy(alpha = 0.55f), Color(0xFF14204A), secondaryColor.copy(alpha = 0.45f))
    )
    style == Pin3DStyle.NEON_GLASS_3D -> Brush.radialGradient(
      colors = listOf(
        Color(0xFF15296B).copy(alpha = 0.72f),
        Color(0xFF091234).copy(alpha = 0.88f),
        columnRimColor.copy(alpha = 0.35f)
      )
    )
    style == Pin3DStyle.TITANIUM_METALLIC_3D -> Brush.verticalGradient(
      colors = listOf(
        Color(0xFF162B70).copy(alpha = 0.76f),
        Color(0xFF0A143A).copy(alpha = 0.88f),
        Color(0xFF070D28).copy(alpha = 0.92f)
      )
    )
    style == Pin3DStyle.LIQUID_GLASS_3D -> Brush.radialGradient(
      colors = listOf(
        Color(0xFF1E3A8A).copy(alpha = 0.82f),
        Color(0xFF0B153E).copy(alpha = 0.90f),
        Color(0xFF060B24).copy(alpha = 0.95f)
      )
    )
    style == Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> Brush.linearGradient(
      colors = listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF283548))
    )
    style == Pin3DStyle.OBSIDIAN_LUXURY -> Brush.linearGradient(
      colors = listOf(
        Color(0xFF00E5FF).copy(alpha = 0.62f),
        Color(0xFF3B82F6).copy(alpha = 0.52f),
        Color(0xFFEC4899).copy(alpha = 0.62f),
        Color(0xFFF59E0B).copy(alpha = 0.52f),
        Color(0xFF8B5CF6).copy(alpha = 0.62f)
      )
    )
    style == Pin3DStyle.CRYSTAL_DIAMOND_3D -> Brush.radialGradient(
      colors = listOf(
        Color(0xFF25489E).copy(alpha = 0.72f),
        Color(0xFF0E1D4E).copy(alpha = 0.84f),
        Color(0xFF070E2A).copy(alpha = 0.92f)
      )
    )
    style == Pin3DStyle.CYBER_CORE_3D -> when (colIndex) {
      0 -> Brush.horizontalGradient(listOf(Color(0xFF00F0FF), Color(0xFF0284C7), Color(0xFF2563EB)))
      1 -> Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF4F46E5), Color(0xFF7C3AED)))
      else -> Brush.horizontalGradient(listOf(Color(0xFF9333EA), Color(0xFFC026D3), Color(0xFFEC4899)))
    }
    style == Pin3DStyle.FLOATING_ORB_3D -> Brush.verticalGradient(
      colors = listOf(Color(0xFF050A1F).copy(alpha = 0.35f), Color(0xFF030614).copy(alpha = 0.35f))
    )
    style == Pin3DStyle.AURORA_GRADIENT_3D -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1D3378), Color(0xFF0D1842), Color(0xFF070D26))
    )
    style == Pin3DStyle.SPATIAL_DEPTH_3D -> Brush.verticalGradient(
      colors = listOf(
        columnRimColor.copy(alpha = 0.18f),
        Color(0xFF060B22).copy(alpha = 0.94f),
        columnRimColor.copy(alpha = 0.14f)
      )
    )
    // Category 1: Geometry & Layouts
    style == Pin3DStyle.ROTARY_VAULT_ORBITAL -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E3A5F), Color(0xFF0F1E36), Color(0xFF070D19))
    )
    style == Pin3DStyle.OCTAGON_PRISM_BEVEL -> Brush.linearGradient(
      colors = listOf(Color(0xFF0E2A47), Color(0xFF1E1B4B), Color(0xFF090D24))
    )
    style == Pin3DStyle.PILL_CAPSULE_FLOATING -> Brush.horizontalGradient(
      listOf(Color(0xFF4C1D95).copy(alpha = 0.85f), Color(0xFF831843).copy(alpha = 0.85f))
    )
    style == Pin3DStyle.TITANIUM_ARCADE_PAD -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A), Color(0xFF020617))
    )
    style == Pin3DStyle.DIAMOND_RHOMBUS_MATRIX -> Brush.linearGradient(
      colors = listOf(Color(0xFF082F49), Color(0xFF3B0764), Color(0xFF090D1E))
    )
    style == Pin3DStyle.CURVED_ARC_HORIZON -> Brush.horizontalGradient(
      colors = listOf(Color(0xFF0C4A6E), Color(0xFF1E3A8A), Color(0xFF312E81))
    )
    style == Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK -> Brush.linearGradient(
      colors = listOf(Color(0xFF083344), Color(0xFF0F172A), Color(0xFF4C0519))
    )
    style == Pin3DStyle.SEGMENTED_CROSS_ARCADE -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF090D16))
    )
    style == Pin3DStyle.CONCENTRIC_RING_NESTED -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E1B4B), Color(0xFF090D26), Color(0xFF040714))
    )
    // Category 2: Luxury & Industrial Materials
    style == Pin3DStyle.OBSIDIAN_LUXURY_GLASS -> Brush.radialGradient(
      colors = listOf(Color(0xFF18181B), Color(0xFF09090B), Color(0xFF000000))
    )
    style == Pin3DStyle.ROSE_GOLD_CARBON -> Brush.radialGradient(
      colors = listOf(Color(0xFF271318), Color(0xFF12070A), Color(0xFF050203))
    )
    style == Pin3DStyle.LIQUID_CHROME_DROPLET -> Brush.radialGradient(
      colors = listOf(Color(0xFFE2E8F0).copy(alpha = 0.85f), Color(0xFF334155), Color(0xFF0F172A))
    )
    style == Pin3DStyle.BRUSHED_DAMASCUS_STEEL -> Brush.linearGradient(
      colors = listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A))
    )
    style == Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1E293B).copy(alpha = 0.62f), Color(0xFF090D16).copy(alpha = 0.78f))
    )
    style == Pin3DStyle.BRUSHED_TITANIUM_ALLOY -> Brush.horizontalGradient(
      colors = listOf(Color(0xFF334155), Color(0xFF475569), Color(0xFF1E293B), Color(0xFF334155))
    )
    style == Pin3DStyle.ROYAL_MARBLE_GOLD -> Brush.linearGradient(
      colors = listOf(Color(0xFF1C1917), Color(0xFF0C0A09), Color(0xFF292524))
    )
    style == Pin3DStyle.STEALTH_MILITARY_MATTE -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1C1917), Color(0xFF0C0A09), Color(0xFF1C1917))
    )
    style == Pin3DStyle.FROSTED_AURORA_GLASS -> Brush.linearGradient(
      colors = listOf(Color(0xFF134E4A).copy(alpha = 0.65f), Color(0xFF701A75).copy(alpha = 0.55f))
    )
    style == Pin3DStyle.CAST_IRON_INDUSTRIAL -> Brush.verticalGradient(
      colors = listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))
    )
    // Category 3: Cyberpunk, Sci-Fi & Energy Reactors
    style == Pin3DStyle.CYBER_MATRIX_HUD -> Brush.verticalGradient(
      colors = listOf(Color(0xFF042419), Color(0xFF02140D), Color(0xFF010A06))
    )
    style == Pin3DStyle.PLASMA_CORE_REACTOR -> Brush.radialGradient(
      colors = listOf(Color(0xFF0C4A6E).copy(alpha = 0.82f), Color(0xFF082F49), Color(0xFF02131F))
    )
    style == Pin3DStyle.QUANTUM_HEXAGON -> Brush.linearGradient(
      colors = listOf(Color(0xFF1E1B4B), Color(0xFF0F172A), Color(0xFF1E1B4B))
    )
    style == Pin3DStyle.SUB_ZERO_CRYO_CHAMBER -> Brush.radialGradient(
      colors = listOf(Color(0xFF164E63).copy(alpha = 0.82f), Color(0xFF083344), Color(0xFF041E2B))
    )
    style == Pin3DStyle.EMP_LIGHTNING_ARC -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E1B4B), Color(0xFF0C1938), Color(0xFF050816))
    )
    style == Pin3DStyle.CYBER_DECK_GLITCH -> Brush.horizontalGradient(
      colors = listOf(Color(0xFF091E2C), Color(0xFF120B29), Color(0xFF29091E))
    )
    style == Pin3DStyle.BIONIC_NEURAL_SYNAPSE -> Brush.radialGradient(
      colors = listOf(Color(0xFF064E3B).copy(alpha = 0.78f), Color(0xFF042F2E), Color(0xFF021716))
    )
    // Category 4: Neon, Laser & Holographic
    style == Pin3DStyle.HOLO_WIREFRAME_PRISM -> Brush.linearGradient(
      colors = listOf(Color(0xFF2E1065).copy(alpha = 0.72f), Color(0xFF0F172A).copy(alpha = 0.88f))
    )
    style == Pin3DStyle.ECLIPSE_DARK_RING -> Brush.radialGradient(
      colors = listOf(Color(0xFF030305), Color(0xFF010102), Color(0xFF000000))
    )
    style == Pin3DStyle.CRYSTAL_QUARTZ_PRISM -> Brush.linearGradient(
      colors = listOf(Color(0xFF083344).copy(alpha = 0.75f), Color(0xFF4C0519).copy(alpha = 0.65f))
    )
    style == Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> Brush.verticalGradient(
      colors = listOf(Color(0xFF091534), Color(0xFF04091A), Color(0xFF160B30))
    )
    style == Pin3DStyle.SYNTHWAVE_RETRO_SUNSET -> Brush.verticalGradient(
      colors = listOf(Color(0xFF4A0E4E), Color(0xFF2C0735), Color(0xFF0F051D))
    )
    style == Pin3DStyle.LASER_PERIMETER_TRIPWIRE -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1F0910), Color(0xFF0A0612), Color(0xFF061624))
    )
    style == Pin3DStyle.GHOST_MINIMAL_LINE -> Brush.verticalGradient(
      colors = listOf(Color(0xFF030712).copy(alpha = 0.25f), Color(0xFF030712).copy(alpha = 0.25f))
    )
    style == Pin3DStyle.BIOLUMINESCENT_ABYSS -> Brush.radialGradient(
      colors = listOf(Color(0xFF042F2E).copy(alpha = 0.8f), Color(0xFF0B132B), Color(0xFF030712))
    )
    style == Pin3DStyle.VAPORWAVE_NEON_PASTEL -> Brush.linearGradient(
      colors = listOf(Color(0xFF3B1D5E).copy(alpha = 0.78f), Color(0xFF163A59).copy(alpha = 0.78f))
    )
    // Category 5: Cosmic, Astral & Celestial
    style == Pin3DStyle.NEBULA_DEEP_SPACE -> Brush.radialGradient(
      colors = listOf(Color(0xFF3B0764).copy(alpha = 0.82f), Color(0xFF18032E), Color(0xFF06000F))
    )
    style == Pin3DStyle.SUPERNOVA_SOLAR_FLARE -> Brush.radialGradient(
      colors = listOf(Color(0xFF78350F), Color(0xFF451A03), Color(0xFF1C0A02))
    )
    style == Pin3DStyle.BLACK_HOLE_HORIZON -> Brush.radialGradient(
      colors = listOf(Color(0xFF000000), Color(0xFF05050A), Color(0xFF271206))
    )
    style == Pin3DStyle.STAR_CONSTELLATION_ZODIAC -> Brush.verticalGradient(
      colors = listOf(Color(0xFF0B1636), Color(0xFF050A1C), Color(0xFF0E1B42))
    )
    style == Pin3DStyle.METEORITE_CHONDRITE_STONE -> Brush.linearGradient(
      colors = listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF1E293B))
    )
    style == Pin3DStyle.LUNAR_APOLLO_DARK -> Brush.radialGradient(
      colors = listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF090D16))
    )
    style == Pin3DStyle.PULSAR_NEUTRON_BEACON -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E3A8A), Color(0xFF0F172A), Color(0xFF040711))
    )
    style == Pin3DStyle.BOREALIS_CURTAIN_RIBBON -> Brush.verticalGradient(
      colors = listOf(Color(0xFF064E3B).copy(alpha = 0.75f), Color(0xFF1E1B4B), Color(0xFF3B0764))
    )
    style == Pin3DStyle.SATURN_ICE_RINGS -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF060B19))
    )
    style == Pin3DStyle.COSMIC_STARGATE_PORTAL -> Brush.radialGradient(
      colors = listOf(Color(0xFF0284C7).copy(alpha = 0.65f), Color(0xFF0F172A), Color(0xFF020617))
    )
    // Category 6: Mechanical, Tactile & Safe Vaults
    style == Pin3DStyle.NEOMORPHIC_SOFT_3D -> Brush.verticalGradient(
      colors = listOf(Color(0xFF1E2235), Color(0xFF121522), Color(0xFF0A0C14))
    )
    style == Pin3DStyle.BIOMETRIC_VAULT_DIAL -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF020617))
    )
    style == Pin3DStyle.SUBMARINE_PRESSURE_HATCH -> Brush.radialGradient(
      colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF090D14))
    )
    style == Pin3DStyle.BRASS_TUMBLER_SAFE -> Brush.radialGradient(
      colors = listOf(Color(0xFF451A03), Color(0xFF271002), Color(0xFF120701))
    )
    style == Pin3DStyle.SEGMENTED_DIGITAL_LED -> Brush.verticalGradient(
      colors = listOf(Color(0xFF042F2E).copy(alpha = 0.78f), Color(0xFF021817))
    )
    style == Pin3DStyle.HYDRAULIC_PISTON_GATE -> Brush.verticalGradient(
      colors = listOf(Color(0xFF27272A), Color(0xFF18181B), Color(0xFF09090B))
    )
    else -> Brush.verticalGradient(
      listOf(Color(0xFF1A2652), Color(0xFF0B122C))
    )
  }

  val plinthDepth = when (style) {
    Pin3DStyle.FLOATING_ORB_3D, Pin3DStyle.GHOST_MINIMAL_LINE -> 0.dp
    Pin3DStyle.AURORA_GRADIENT_3D,
    Pin3DStyle.TITANIUM_ARCADE_PAD,
    Pin3DStyle.NEOMORPHIC_SOFT_3D,
    Pin3DStyle.HYDRAULIC_PISTON_GATE,
    Pin3DStyle.CAST_IRON_INDUSTRIAL -> 7.dp
    else -> 4.dp
  }

  val (soundEngine, view) = rememberAppSoundPlayer()

  Box(
    modifier = modifier
      .size(width = keyWidth, height = keyHeight + plinthDepth)
      .semantics {
        role = Role.Button
        contentDescription = "Digit $digit"
      }
      .pointerInput(enabled, digit) {
        if (!enabled) return@pointerInput
        detectTapGestures(
          onPress = {
            isPressed = true
            soundEngine.playKeypad(view, digit.toIntOrNull() ?: 0)
            tryAwaitRelease()
            isPressed = false
          },
          onTap = { onClick() }
        )
      },
    contentAlignment = Alignment.TopCenter
  ) {
    // 1. 3D Extruded Bottom Plinth (for styles with physical key depth)
    if (plinthDepth > 0.dp) {
      Box(
        modifier = Modifier
          .offset(y = plinthDepth)
          .size(width = keyWidth, height = keyHeight)
          .clip(keyShape)
          .background(
            Brush.verticalGradient(
              listOf(
                columnRimColor.copy(alpha = if (style == Pin3DStyle.AURORA_GRADIENT_3D) 0.75f else 0.45f),
                Color(0xFF030614)
              )
            )
          )
      )
    }

    // 2. Top 3D Key Surface + Style-Specific Specular & Border Details
    Box(
      modifier = Modifier
        .size(width = keyWidth, height = keyHeight)
        .shadow(
          elevation = when (style) {
            Pin3DStyle.FLOATING_ORB_3D, Pin3DStyle.GHOST_MINIMAL_LINE -> 0.dp
            Pin3DStyle.CRYSTAL_DIAMOND_3D, Pin3DStyle.AURORA_GRADIENT_3D, Pin3DStyle.FLOATING_GLASS_CUBES -> 12.dp
            else -> 8.dp
          },
          shape = keyShape,
          ambientColor = columnRimColor,
          spotColor = secondaryColor
        )
        .clip(keyShape)
        .background(topFaceBrush)
        .border(
          width = when {
            isPressed -> 2.4.dp
            style == Pin3DStyle.GHOST_MINIMAL_LINE -> 0.dp
            style == Pin3DStyle.SPATIAL_DEPTH_3D || style == Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> 2.2.dp
            style == Pin3DStyle.FLOATING_ORB_3D || style == Pin3DStyle.ECLIPSE_DARK_RING -> 1.4.dp
            else -> 1.6.dp
          },
          brush = when (style) {
            Pin3DStyle.GHOST_MINIMAL_LINE -> Brush.linearGradient(
              listOf(Color.Transparent, Color.Transparent)
            )
            Pin3DStyle.SPATIAL_DEPTH_3D, Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> Brush.verticalGradient(
              listOf(Color.White.copy(alpha = 0.9f), columnRimColor, secondaryColor)
            )
            Pin3DStyle.HOLOGRAPHIC_PRISM_3D, Pin3DStyle.BRUSHED_TITANIUM_ALLOY -> Brush.linearGradient(
              listOf(Color.White, Color(0xFF94A3B8), accentColor, secondaryColor)
            )
            Pin3DStyle.FLOATING_ORB_3D -> Brush.linearGradient(
              listOf(columnRimColor, secondaryColor.copy(alpha = 0.85f))
            )
            else -> Brush.linearGradient(
              listOf(Color.White.copy(alpha = 0.85f), columnRimColor, secondaryColor.copy(alpha = 0.8f))
            )
          },
          shape = keyShape
        ),
      contentAlignment = Alignment.Center
    ) {
      // Style-specific inner specular highlights & realistic 3D hardware/material surface details
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minDim = size.minDimension
        when (style) {
          // 1. Glass Neon Style & 6. Floating Style: Upper-left 3D crescent specular highlight
          Pin3DStyle.NEON_GLASS_3D, Pin3DStyle.CRYSTAL_DIAMOND_3D, Pin3DStyle.LIQUID_CHROME_DROPLET -> {
            val inset = 5.dp.toPx()
            drawArc(
              color = Color.White.copy(alpha = if (style == Pin3DStyle.NEON_GLASS_3D) 0.38f else 0.65f),
              startAngle = 195f,
              sweepAngle = 75f,
              useCenter = false,
              topLeft = Offset(inset, inset),
              size = Size(size.width - inset * 2, size.height - inset * 2),
              style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
          }
          // 3. Premium Circle Style & Concentric Ring Nested: Concentric inner neon rings
          Pin3DStyle.LIQUID_GLASS_3D, Pin3DStyle.CONCENTRIC_RING_NESTED -> {
            drawCircle(
              brush = Brush.sweepGradient(
                listOf(columnRimColor.copy(alpha = 0.65f), secondaryColor.copy(alpha = 0.65f), columnRimColor.copy(alpha = 0.65f))
              ),
              radius = minDim * 0.41f,
              style = Stroke(width = 1.2.dp.toPx())
            )
            if (style == Pin3DStyle.CONCENTRIC_RING_NESTED) {
              drawCircle(
                color = secondaryColor.copy(alpha = 0.45f),
                radius = minDim * 0.31f,
                style = Stroke(width = 1.dp.toPx())
              )
            }
          }
          // Rotary Vault Orbital / Biometric Vault Dial / Rotary Safe Lock / Brass Tumbler: Precision radial dial ticks
          Pin3DStyle.ROTARY_VAULT_ORBITAL,
          Pin3DStyle.BIOMETRIC_VAULT_DIAL,
          Pin3DStyle.ROTARY_SAFE_LOCK,
          Pin3DStyle.BRASS_TUMBLER_SAFE -> {
            val rOuter = minDim * 0.44f
            val rInner = minDim * 0.37f
            for (t in 0 until 12) {
              val ang = (t * 30f) * (PI / 180f).toFloat()
              drawLine(
                color = secondaryColor.copy(alpha = 0.65f),
                start = Offset(cx + cos(ang) * rInner, cy + sin(ang) * rInner),
                end = Offset(cx + cos(ang) * rOuter, cy + sin(ang) * rOuter),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
              )
            }
          }
          // Octagon Prism Bevel & Crystal Quartz Prism: Corner facet refraction lines
          Pin3DStyle.OCTAGON_PRISM_BEVEL, Pin3DStyle.CRYSTAL_QUARTZ_PRISM -> {
            val pad = 6.dp.toPx()
            drawLine(accentColor.copy(alpha = 0.4f), Offset(0f, 0f), Offset(pad * 2, pad * 2), 1.2.dp.toPx())
            drawLine(secondaryColor.copy(alpha = 0.4f), Offset(size.width, 0f), Offset(size.width - pad * 2, pad * 2), 1.2.dp.toPx())
            drawLine(secondaryColor.copy(alpha = 0.4f), Offset(0f, size.height), Offset(pad * 2, size.height - pad * 2), 1.2.dp.toPx())
            drawLine(accentColor.copy(alpha = 0.4f), Offset(size.width, size.height), Offset(size.width - pad * 2, size.height - pad * 2), 1.2.dp.toPx())
          }
          // Diamond Rhombus Matrix: Inner rotated diamond laser frame
          Pin3DStyle.DIAMOND_RHOMBUS_MATRIX -> {
            val path = Path().apply {
              moveTo(cx, 4.dp.toPx())
              lineTo(size.width - 6.dp.toPx(), cy)
              lineTo(cx, size.height - 4.dp.toPx())
              lineTo(6.dp.toPx(), cy)
              close()
            }
            drawPath(path, accentColor.copy(alpha = 0.45f), style = Stroke(width = 1.2.dp.toPx()))
          }
          // Asymmetrical Cyber Block & Cyber Matrix HUD: Corner tactical L-brackets
          Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK, Pin3DStyle.CYBER_MATRIX_HUD -> {
            val b = 6.dp.toPx()
            val len = 10.dp.toPx()
            drawLine(accentColor, Offset(b, b), Offset(b + len, b), 1.8.dp.toPx())
            drawLine(accentColor, Offset(b, b), Offset(b, b + len), 1.8.dp.toPx())
            drawLine(secondaryColor, Offset(size.width - b, size.height - b), Offset(size.width - b - len, size.height - b), 1.8.dp.toPx())
            drawLine(secondaryColor, Offset(size.width - b, size.height - b), Offset(size.width - b, size.height - b - len), 1.8.dp.toPx())
          }
          // Segmented Cross Arcade: 4 directional D-pad notch marks
          Pin3DStyle.SEGMENTED_CROSS_ARCADE -> {
            val tick = 6.dp.toPx()
            drawLine(accentColor.copy(alpha = 0.6f), Offset(cx, 2.dp.toPx()), Offset(cx, 2.dp.toPx() + tick), 2.dp.toPx())
            drawLine(accentColor.copy(alpha = 0.6f), Offset(cx, size.height - 2.dp.toPx()), Offset(cx, size.height - 2.dp.toPx() - tick), 2.dp.toPx())
            drawLine(secondaryColor.copy(alpha = 0.6f), Offset(2.dp.toPx(), cy), Offset(2.dp.toPx() + tick, cy), 2.dp.toPx())
            drawLine(secondaryColor.copy(alpha = 0.6f), Offset(size.width - 2.dp.toPx(), cy), Offset(size.width - 2.dp.toPx() - tick, cy), 2.dp.toPx())
          }
          // Obsidian Luxury Glass: Diagonal mirror reflection slash
          Pin3DStyle.OBSIDIAN_LUXURY_GLASS -> {
            drawLine(
              brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent)),
              start = Offset(size.width * 0.15f, size.height * 0.85f),
              end = Offset(size.width * 0.85f, size.height * 0.15f),
              strokeWidth = 3.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
          // Rose Gold Carbon & Meteorite Stone: 45-degree cross-hatch weave
          Pin3DStyle.ROSE_GOLD_CARBON, Pin3DStyle.METEORITE_CHONDRITE_STONE -> {
            for (i in -2..2) {
              val offset = i * 10.dp.toPx()
              drawLine(
                color = accentColor.copy(alpha = 0.18f),
                start = Offset(cx + offset - 16.dp.toPx(), 4.dp.toPx()),
                end = Offset(cx + offset + 16.dp.toPx(), size.height - 4.dp.toPx()),
                strokeWidth = 1.2.dp.toPx()
              )
            }
          }
          // Brushed Damascus Steel: Wavy forged metal contours
          Pin3DStyle.BRUSHED_DAMASCUS_STEEL -> {
            for (row in 1..3) {
              val y = size.height * (row / 4f)
              drawLine(
                color = accentColor.copy(alpha = 0.25f),
                start = Offset(8.dp.toPx(), y),
                end = Offset(size.width - 8.dp.toPx(), y + (if (row % 2 == 0) 3.dp.toPx() else -3.dp.toPx())),
                strokeWidth = 1.2.dp.toPx()
              )
            }
          }
          // Smoked Polycarbonate Clear & Bionic Neural Synapse: Micro-circuit / neural traces
          Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR, Pin3DStyle.BIONIC_NEURAL_SYNAPSE -> {
            drawLine(accentColor.copy(alpha = 0.4f), Offset(6.dp.toPx(), 8.dp.toPx()), Offset(cx - 8.dp.toPx(), cy), 1.3.dp.toPx())
            drawCircle(secondaryColor.copy(alpha = 0.65f), 2.2.dp.toPx(), Offset(6.dp.toPx(), 8.dp.toPx()))
            drawLine(secondaryColor.copy(alpha = 0.4f), Offset(size.width - 6.dp.toPx(), size.height - 8.dp.toPx()), Offset(cx + 8.dp.toPx(), cy), 1.3.dp.toPx())
            drawCircle(accentColor.copy(alpha = 0.65f), 2.2.dp.toPx(), Offset(size.width - 6.dp.toPx(), size.height - 8.dp.toPx()))
          }
          // Royal Marble & 24K Gold: Diagonal liquid gold vein
          Pin3DStyle.ROYAL_MARBLE_GOLD -> {
            val vein = Path().apply {
              moveTo(8.dp.toPx(), size.height - 6.dp.toPx())
              quadraticTo(cx - 4.dp.toPx(), cy, size.width - 10.dp.toPx(), 6.dp.toPx())
            }
            drawPath(vein, accentColor.copy(alpha = 0.45f), style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))
          }
          // Cast Iron Industrial & Stealth Military Matte: 4 corner hex rivets
          Pin3DStyle.CAST_IRON_INDUSTRIAL, Pin3DStyle.STEALTH_MILITARY_MATTE -> {
            val rPad = 6.5.dp.toPx()
            val rSize = 2.dp.toPx()
            drawCircle(accentColor.copy(alpha = 0.7f), rSize, Offset(rPad, rPad))
            drawCircle(accentColor.copy(alpha = 0.7f), rSize, Offset(size.width - rPad, rPad))
            drawCircle(accentColor.copy(alpha = 0.7f), rSize, Offset(rPad, size.height - rPad))
            drawCircle(accentColor.copy(alpha = 0.7f), rSize, Offset(size.width - rPad, size.height - rPad))
          }
          // EMP Lightning Arc & Sub-Zero Cryo: Jagged energy / frost filaments
          Pin3DStyle.EMP_LIGHTNING_ARC, Pin3DStyle.SUB_ZERO_CRYO_CHAMBER -> {
            val bolt = Path().apply {
              moveTo(8.dp.toPx(), 10.dp.toPx())
              lineTo(cx - 6.dp.toPx(), 6.dp.toPx())
              lineTo(cx + 4.dp.toPx(), 12.dp.toPx())
              lineTo(size.width - 8.dp.toPx(), 7.dp.toPx())
            }
            drawPath(bolt, accentColor.copy(alpha = 0.55f), style = Stroke(width = 1.4.dp.toPx()))
          }
          // Cyber Deck Glitch: RGB chromatic horizontal scanlines
          Pin3DStyle.CYBER_DECK_GLITCH -> {
            drawLine( Color(0xFF00F0FF).copy(alpha = 0.5f), Offset(4.dp.toPx(), 6.dp.toPx()), Offset(size.width - 10.dp.toPx(), 6.dp.toPx()), 1.4.dp.toPx())
            drawLine( Color(0xFFFF0055).copy(alpha = 0.5f), Offset(10.dp.toPx(), size.height - 6.dp.toPx()), Offset(size.width - 4.dp.toPx(), size.height - 6.dp.toPx()), 1.4.dp.toPx())
          }
          // Holo-Wireframe Prism: Inner receding isometric cube frame
          Pin3DStyle.HOLO_WIREFRAME_PRISM -> {
            val inset = 7.dp.toPx()
            drawRoundRect(
              color = secondaryColor.copy(alpha = 0.42f),
              topLeft = Offset(inset, inset),
              size = Size(size.width - inset * 2, size.height - inset * 2),
              cornerRadius = CornerRadius(8.dp.toPx()),
              style = Stroke(width = 1.1.dp.toPx())
            )
          }
          // Synthwave 80s Sunset: Horizon line + lower neon grid
          Pin3DStyle.SYNTHWAVE_RETRO_SUNSET -> {
            val hY = size.height * 0.65f
            drawLine(secondaryColor.copy(alpha = 0.65f), Offset(4.dp.toPx(), hY), Offset(size.width - 4.dp.toPx(), hY), 1.4.dp.toPx())
            drawLine(accentColor.copy(alpha = 0.45f), Offset(cx, hY), Offset(8.dp.toPx(), size.height), 1.dp.toPx())
            drawLine(accentColor.copy(alpha = 0.45f), Offset(cx, hY), Offset(size.width - 8.dp.toPx(), size.height), 1.dp.toPx())
          }
          // Ghost Minimal Line: Glowing baseline whisper filament under digit
          Pin3DStyle.GHOST_MINIMAL_LINE -> {
            val baseY = size.height - 7.dp.toPx()
            drawLine(
              brush = Brush.horizontalGradient(listOf(Color.Transparent, accentColor, secondaryColor, Color.Transparent)),
              start = Offset(size.width * 0.18f, baseY),
              end = Offset(size.width * 0.82f, baseY),
              strokeWidth = 1.8.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
          // Black Hole Horizon & Saturn Ice Rings: Tilted orbital ring ellipse
          Pin3DStyle.BLACK_HOLE_HORIZON, Pin3DStyle.SATURN_ICE_RINGS -> {
            rotate(degrees = -18f, pivot = Offset(cx, cy)) {
              drawOval(
                brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.7f), Color.White.copy(alpha = 0.8f), secondaryColor.copy(alpha = 0.7f))),
                topLeft = Offset(4.dp.toPx(), cy - 8.dp.toPx()),
                size = Size(size.width - 8.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
              )
            }
          }
          // Submarine Hatch & Cosmic Stargate: Radial latch / chevron marks
          Pin3DStyle.SUBMARINE_PRESSURE_HATCH, Pin3DStyle.COSMIC_STARGATE_PORTAL -> {
            val count = if (style == Pin3DStyle.COSMIC_STARGATE_PORTAL) 9 else 4
            for (i in 0 until count) {
              val ang = (i * (360f / count) - 90f) * (PI / 180f).toFloat()
              val p1 = Offset(cx + cos(ang) * (minDim * 0.36f), cy + sin(ang) * (minDim * 0.36f))
              val p2 = Offset(cx + cos(ang) * (minDim * 0.46f), cy + sin(ang) * (minDim * 0.46f))
              drawLine(secondaryColor.copy(alpha = 0.8f), p1, p2, 2.2.dp.toPx(), StrokeCap.Round)
            }
          }
          // Hydraulic Piston Gate: Twin vertical chrome piston rods on left & right
          Pin3DStyle.HYDRAULIC_PISTON_GATE -> {
            drawLine(Color(0xFFE2E8F0).copy(alpha = 0.65f), Offset(6.dp.toPx(), 6.dp.toPx()), Offset(6.dp.toPx(), size.height - 6.dp.toPx()), 2.5.dp.toPx(), StrokeCap.Round)
            drawLine(Color(0xFFE2E8F0).copy(alpha = 0.65f), Offset(size.width - 6.dp.toPx(), 6.dp.toPx()), Offset(size.width - 6.dp.toPx(), size.height - 6.dp.toPx()), 2.5.dp.toPx(), StrokeCap.Round)
          }
          // 4. Metallic Style & Brushed Titanium: Inner brushed chrome bevel line
          Pin3DStyle.HOLOGRAPHIC_PRISM_3D, Pin3DStyle.BRUSHED_TITANIUM_ALLOY -> {
            drawLine(
              color = Color.White.copy(alpha = 0.35f),
              start = Offset(size.width * 0.22f, 4.dp.toPx()),
              end = Offset(size.width * 0.78f, 4.dp.toPx()),
              strokeWidth = 1.5.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
          // 7. Gradient Style & 9. 3D Button Style & Pill Capsule: Top glossy specular bar
          Pin3DStyle.CYBER_CORE_3D,
          Pin3DStyle.AURORA_GRADIENT_3D,
          Pin3DStyle.TITANIUM_METALLIC_3D,
          Pin3DStyle.PILL_CAPSULE_FLOATING,
          Pin3DStyle.CURVED_ARC_HORIZON -> {
            drawLine(
              brush = Brush.horizontalGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent)
              ),
              start = Offset(size.width * 0.18f, 3.5.dp.toPx()),
              end = Offset(size.width * 0.82f, 3.5.dp.toPx()),
              strokeWidth = 1.8.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
          // 10. Neon Border Style & Fiber Optic Tube: Inner neon tube glow frame
          Pin3DStyle.SPATIAL_DEPTH_3D, Pin3DStyle.FIBER_OPTIC_EDGE_TUBE -> {
            val pad = 3.5.dp.toPx()
            drawRoundRect(
              color = columnRimColor.copy(alpha = 0.36f),
              topLeft = Offset(pad, pad),
              size = Size(size.width - pad * 2, size.height - pad * 2),
              cornerRadius = CornerRadius(12.dp.toPx()),
              style = Stroke(width = 1.5.dp.toPx())
            )
          }
          else -> {
            // Subtle top specular highlight for remaining styles
            drawLine(
              brush = Brush.horizontalGradient(
                listOf(Color.Transparent, accentColor.copy(alpha = 0.4f), Color.Transparent)
              ),
              start = Offset(size.width * 0.24f, 4.dp.toPx()),
              end = Offset(size.width * 0.76f, 4.dp.toPx()),
              strokeWidth = 1.4.dp.toPx(),
              cap = StrokeCap.Round
            )
          }
        }
      }

      Text(
        text = digit,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = if (style == Pin3DStyle.FLOATING_ORB_3D || style == Pin3DStyle.GHOST_MINIMAL_LINE) FontWeight.SemiBold else FontWeight.ExtraBold,
          letterSpacing = 0.5.sp
        ),
        color = if (style == Pin3DStyle.ROYAL_MARBLE_GOLD || style == Pin3DStyle.BRASS_TUMBLER_SAFE) Color(0xFFFEF08A) else Color.White,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun Realistic3DActionKey(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  isConfirmKey: Boolean,
  style: Pin3DStyle,
  accentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  widthOverride: androidx.compose.ui.unit.Dp? = null,
  heightOverride: androidx.compose.ui.unit.Dp? = null
) {
  var isPressed by remember { mutableStateOf(false) }
  val secondaryColor = Color(style.secondaryAccentHex)

  val keyShape = when (style) {
    Pin3DStyle.NEON_GLASS_3D,
    Pin3DStyle.LIQUID_GLASS_3D,
    Pin3DStyle.CRYSTAL_DIAMOND_3D,
    Pin3DStyle.FLOATING_ORB_3D,
    Pin3DStyle.SPATIAL_DEPTH_3D,
    Pin3DStyle.ROTARY_VAULT_ORBITAL,
    Pin3DStyle.CONCENTRIC_RING_NESTED,
    Pin3DStyle.BIOMETRIC_VAULT_DIAL,
    Pin3DStyle.ROSE_GOLD_CARBON,
    Pin3DStyle.LIQUID_CHROME_DROPLET,
    Pin3DStyle.NEBULA_DEEP_SPACE,
    Pin3DStyle.SUPERNOVA_SOLAR_FLARE,
    Pin3DStyle.BLACK_HOLE_HORIZON,
    Pin3DStyle.LUNAR_APOLLO_DARK,
    Pin3DStyle.PULSAR_NEUTRON_BEACON,
    Pin3DStyle.SATURN_ICE_RINGS,
    Pin3DStyle.COSMIC_STARGATE_PORTAL,
    Pin3DStyle.ECLIPSE_DARK_RING,
    Pin3DStyle.PLASMA_CORE_REACTOR,
    Pin3DStyle.GHOST_MINIMAL_LINE,
    Pin3DStyle.BIOLUMINESCENT_ABYSS,
    Pin3DStyle.BANK_VAULT_DIAL,
    Pin3DStyle.TITAN_GEAR_KEYPAD,
    Pin3DStyle.ROTARY_SAFE_LOCK,
    Pin3DStyle.SUBMARINE_PRESSURE_HATCH,
    Pin3DStyle.BRASS_TUMBLER_SAFE,
    Pin3DStyle.ORBITAL_WHEEL_360,
    Pin3DStyle.QUANTUM_SPHERE_GYRO,
    Pin3DStyle.CROSSHAIR_RADAR_SONAR -> CircleShape

    Pin3DStyle.DIAMOND_RHOMBUS_MATRIX,
    Pin3DStyle.PYRAMID_APEX_DELTA -> CutCornerShape(percent = 36)

    Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
    Pin3DStyle.QUANTUM_HEXAGON,
    Pin3DStyle.OCTAGON_PRISM_BEVEL,
    Pin3DStyle.CRYSTAL_QUARTZ_PRISM,
    Pin3DStyle.METEORITE_CHONDRITE_STONE,
    Pin3DStyle.HONEYCOMB_ARMOR,
    Pin3DStyle.ARC_REACTOR_CORE,
    Pin3DStyle.ISOMETRIC_3D_CUBE_VAULT,
    Pin3DStyle.HOLOGRAM_PROJECTOR_STAGE -> CutCornerShape(percent = 28)

    Pin3DStyle.ASYMMETRICAL_CYBER_BLOCK,
    Pin3DStyle.SPLIT_ERGONOMIC_WINGS -> RoundedCornerShape(
      topStart = 4.dp,
      topEnd = 20.dp,
      bottomEnd = 4.dp,
      bottomStart = 20.dp
    )

    Pin3DStyle.OBSIDIAN_LUXURY,
    Pin3DStyle.CYBER_MATRIX_HUD,
    Pin3DStyle.STEALTH_MILITARY_MATTE,
    Pin3DStyle.OBSIDIAN_LUXURY_GLASS,
    Pin3DStyle.CAST_IRON_INDUSTRIAL,
    Pin3DStyle.SUB_ZERO_CRYO_CHAMBER,
    Pin3DStyle.EMP_LIGHTNING_ARC,
    Pin3DStyle.CYBER_DECK_GLITCH,
    Pin3DStyle.LASER_PERIMETER_TRIPWIRE,
    Pin3DStyle.HYDRAULIC_PISTON_GATE,
    Pin3DStyle.CYBER_HUD_COCKPIT -> CutCornerShape(12.dp)

    Pin3DStyle.CYBER_CORE_3D,
    Pin3DStyle.PILL_CAPSULE_FLOATING,
    Pin3DStyle.CURVED_ARC_HORIZON,
    Pin3DStyle.CRYPTEX_DRUM_TUMBLER,
    Pin3DStyle.HALF_MOON_CRESCENT_ARC -> RoundedCornerShape(50)

    Pin3DStyle.AURORA_GRADIENT_3D,
    Pin3DStyle.TITANIUM_ARCADE_PAD,
    Pin3DStyle.SEGMENTED_CROSS_ARCADE,
    Pin3DStyle.BRUSHED_DAMASCUS_STEEL,
    Pin3DStyle.SMOKED_POLYCARBONATE_CLEAR,
    Pin3DStyle.BRUSHED_TITANIUM_ALLOY,
    Pin3DStyle.ROYAL_MARBLE_GOLD,
    Pin3DStyle.BIONIC_NEURAL_SYNAPSE,
    Pin3DStyle.SYNTHWAVE_RETRO_SUNSET,
    Pin3DStyle.STAR_CONSTELLATION_ZODIAC,
    Pin3DStyle.BOREALIS_CURTAIN_RIBBON,
    Pin3DStyle.HOLO_WIREFRAME_PRISM -> RoundedCornerShape(14.dp)

    Pin3DStyle.NEOMORPHIC_SOFT_3D,
    Pin3DStyle.FROSTED_AURORA_GLASS,
    Pin3DStyle.FIBER_OPTIC_EDGE_TUBE,
    Pin3DStyle.VAPORWAVE_NEON_PASTEL -> RoundedCornerShape(18.dp)

    Pin3DStyle.SEGMENTED_DIGITAL_LED,
    Pin3DStyle.HOTEL_DIGITAL_SAFE_LCD -> RoundedCornerShape(8.dp)
    else -> RoundedCornerShape(16.dp)
  }

  val isCircular = keyShape == CircleShape
  val keyWidth = widthOverride ?: when {
    isCircular -> 66.dp
    style == Pin3DStyle.CYBER_CORE_3D || style == Pin3DStyle.PILL_CAPSULE_FLOATING || style == Pin3DStyle.CURVED_ARC_HORIZON || style == Pin3DStyle.HALF_MOON_CRESCENT_ARC -> 82.dp
    else -> 78.dp
  }
  val keyHeight = heightOverride ?: if (isCircular) 66.dp else 56.dp

  val topBrush = when {
    isConfirmKey -> when (style) {
      Pin3DStyle.HOLOGRAPHIC_PRISM_3D,
      Pin3DStyle.AURORA_GRADIENT_3D,
      Pin3DStyle.SPATIAL_DEPTH_3D -> Brush.linearGradient(
        listOf(Color(0xFF00F0FF), Color(0xFF0284C7), Color(0xFF2563EB))
      )
      // Styles 1, 2, 3, 5, 6, 7, 8 have a glowing violet-to-magenta/pink ✓ key in the reference image
      else -> Brush.linearGradient(
        listOf(Color(0xFF7C3AED), Color(0xFFC026D3), Color(0xFFEC4899))
      )
    }
    style == Pin3DStyle.CYBER_CORE_3D -> Brush.horizontalGradient(
      listOf(Color(0xFF00F0FF), Color(0xFF2563EB))
    )
    style == Pin3DStyle.FLOATING_ORB_3D -> Brush.verticalGradient(
      listOf(Color(0xFF050A1F).copy(alpha = 0.35f), Color(0xFF030614).copy(alpha = 0.35f))
    )
    style == Pin3DStyle.HOLOGRAPHIC_PRISM_3D -> Brush.linearGradient(
      listOf(Color(0xFF334155), Color(0xFF0F172A), Color(0xFF1E293B))
    )
    else -> Brush.verticalGradient(
      listOf(Color(0xFF162860).copy(alpha = 0.8f), Color(0xFF08102C).copy(alpha = 0.92f))
    )
  }

  val borderColor = if (isConfirmKey) Color.White else accentColor
  val plinthDepth = if (style == Pin3DStyle.FLOATING_ORB_3D) 0.dp else 4.dp
  val (soundEngine, view) = rememberAppSoundPlayer()

  Box(
    modifier = modifier
      .size(width = keyWidth, height = keyHeight + plinthDepth)
      .semantics {
        role = Role.Button
        this.contentDescription = contentDescription
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectTapGestures(
          onPress = {
            isPressed = true
            soundEngine.playClick(view)
            tryAwaitRelease()
            isPressed = false
          },
          onTap = { onClick() }
        )
      },
    contentAlignment = Alignment.TopCenter
  ) {
    if (plinthDepth > 0.dp) {
      Box(
        modifier = Modifier
          .offset(y = plinthDepth)
          .size(width = keyWidth, height = keyHeight)
          .clip(keyShape)
          .background(Color(0xFF040818))
          .border(1.dp, borderColor.copy(alpha = 0.35f), keyShape)
      )
    }

    Box(
      modifier = Modifier
        .size(width = keyWidth, height = keyHeight)
        .shadow(
          elevation = if (isConfirmKey) 12.dp else if (style == Pin3DStyle.FLOATING_ORB_3D) 0.dp else 6.dp,
          shape = keyShape,
          ambientColor = if (isConfirmKey) secondaryColor else accentColor,
          spotColor = if (isConfirmKey) accentColor else secondaryColor
        )
        .clip(keyShape)
        .background(topBrush)
        .border(
          width = if (isPressed) 2.2.dp else 1.6.dp,
          brush = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.9f), borderColor, secondaryColor.copy(alpha = 0.85f))
          ),
          shape = keyShape
        ),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(22.dp)
      )
    }
  }
}
