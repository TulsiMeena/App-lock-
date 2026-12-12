package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================================
// ADVANCED APP LOCK — COSMIC NEON GLASS DESIGN SYSTEM
// Matches Reference Images 1, 2, and 3:
// Deep navy/black backgrounds, electric blue & cyan highlights,
// violet/purple/pink gradients, and frosted glass panels.
// ==========================================================

// Dark Theme Core Tokens (Deep Cosmic Navy & Frosted Glass)
val ObsidianBackground = Color(0xFF060919)
val ObsidianSurface = Color(0xFF101736)
val ObsidianSurfaceSecondary = Color(0xFF17214A)
val ObsidianBorder = Color(0xFF2E4282)

val ElectricCyanPrimary = Color(0xFF00E5FF)
val ElectricBlueSecondary = Color(0xFF38BDF8)
val NeonVioletTertiary = Color(0xFFA855F7)
val NeonPinkAccent = Color(0xFFEC4899)
val ElectricGlowSubtle = Color(0x3300E5FF)

// Backward-compatible aliases used across screens
val CinematicGoldPrimary = ElectricCyanPrimary
val CinematicGoldSecondary = ElectricBlueSecondary
val CinematicGoldTertiary = NeonVioletTertiary
val CinematicGoldSubtle = ElectricGlowSubtle

val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFFB4C6E7)
val DarkTextMuted = Color(0xFF7589B8)

// Light Theme Tokens (Frosted Ice Glass & Electric Indigo/Cyan)
val IvoryBackground = Color(0xFFF0F4FF)
val IvoryCardSurface = Color(0xFFFFFFFF)
val IvorySurfaceSecondary = Color(0xFFE2EAFC)
val IvoryBorder = Color(0xFFBDD0F7)
val AntiqueGoldPrimary = Color(0xFF2563EB)
val AntiqueGoldSecondary = Color(0xFF7C3AED)
val AntiqueGoldTertiary = Color(0xFF0891B2)
val AntiqueGoldSubtle = Color(0x242563EB)
val LightTextPrimary = Color(0xFF0B132B)
val LightTextSecondary = Color(0xFF3B4D7A)
val LightTextMuted = Color(0xFF64749E)

// ==========================================================
// 1. CYBER REACTOR (Default -> Cosmic Electric Cyan & Violet Glass)
// ==========================================================
val CyberReactorBackground = Color(0xFF060919)
val CyberReactorSurface = Color(0xFF101736)
val CyberReactorSurfaceVariant = Color(0xFF18224D)
val CyberReactorBorder = Color(0xFF3352A3)
val CyberReactorPrimary = Color(0xFF00E5FF)
val CyberReactorSecondary = Color(0xFFA855F7)
val CyberReactorTertiary = Color(0xFFEC4899)
val CyberReactorGlow = Color(0x3300E5FF)
val CyberReactorAccent = Color(0xFF38BDF8)

// ==========================================================
// 2. NEON PHANTOM (Neon Pink & Violet Prism)
// ==========================================================
val NeonPhantomBackground = Color(0xFF08071C)
val NeonPhantomSurface = Color(0xFF151238)
val NeonPhantomSurfaceVariant = Color(0xFF211B52)
val NeonPhantomBorder = Color(0xFF5A359E)
val NeonPhantomPrimary = Color(0xFFF43F5E)
val NeonPhantomSecondary = Color(0xFFC084FC)
val NeonPhantomTertiary = Color(0xFF38BDF8)
val NeonPhantomGlow = Color(0x33F43F5E)
val NeonPhantomAccent = Color(0xFFEC4899)

// ==========================================================
// 3. DARK TITANIUM (Royal Gold & Deep Sapphire Glass)
// ==========================================================
val DarkTitaniumBackground = Color(0xFF070A18)
val DarkTitaniumSurface = Color(0xFF121833)
val DarkTitaniumSurfaceVariant = Color(0xFF1B2347)
val DarkTitaniumBorder = Color(0xFF47558E)
val DarkTitaniumPrimary = Color(0xFFFBBF24)
val DarkTitaniumSecondary = Color(0xFF38BDF8)
val DarkTitaniumTertiary = Color(0xFFA855F7)
val DarkTitaniumGlow = Color(0x33FBBF24)
val DarkTitaniumAccent = Color(0xFFFDE68A)

// ==========================================================
// 4. HOLOGRAPHIC BLUE (Emerald Matrix & Cyan Glass)
// ==========================================================
val HolographicBlueBackground = Color(0xFF050B1A)
val HolographicBlueSurface = Color(0xFF0E1B38)
val HolographicBlueSurfaceVariant = Color(0xFF15274F)
val HolographicBlueBorder = Color(0xFF1E6091)
val HolographicBluePrimary = Color(0xFF10B981)
val HolographicBlueSecondary = Color(0xFF00E5FF)
val HolographicBlueTertiary = Color(0xFF8B5CF6)
val HolographicBlueGlow = Color(0x3310B981)
val HolographicBlueAccent = Color(0xFF34D399)

// ==========================================================
// 5. CRIMSON SECURITY (Sunset Orange, Pink & Violet Glass)
// ==========================================================
val CrimsonSecurityBackground = Color(0xFF09071A)
val CrimsonSecuritySurface = Color(0xFF171336)
val CrimsonSecuritySurfaceVariant = Color(0xFF231C4E)
val CrimsonSecurityBorder = Color(0xFF5D3A8A)
val CrimsonSecurityPrimary = Color(0xFFFF7A45)
val CrimsonSecuritySecondary = Color(0xFFEC4899)
val CrimsonSecurityTertiary = Color(0xFF6366F1)
val CrimsonSecurityGlow = Color(0x33FF7A45)
val CrimsonSecurityAccent = Color(0xFFF472B6)

// ==========================================================
// SHARED TYPOGRAPHY & SEMANTIC STATUS TOKENS
// ==========================================================
val TextPrimary = DarkTextPrimary
val TextSecondary = DarkTextSecondary
val TextMuted = DarkTextMuted

val StatusUnarmed = Color(0xFFFBBF24) // Glowing Gold / Amber
val StatusAlert = Color(0xFFEF4444)   // Neon Crimson Alert
val StatusArmed = Color(0xFF10B981)   // Glowing Emerald Shield Green
val StatusInfo = ElectricCyanPrimary  // Electric Cyan
