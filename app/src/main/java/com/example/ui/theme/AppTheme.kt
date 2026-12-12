package com.example.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.R

enum class AppTheme(
  @param:StringRes val titleRes: Int,
  @param:StringRes val descRes: Int,
  val previewPrimary: Color,
  val previewSecondary: Color,
  val previewBackground: Color
) {
  CYBER_REACTOR(
    titleRes = R.string.theme_cyber_reactor_name,
    descRes = R.string.theme_cyber_reactor_desc,
    previewPrimary = CyberReactorPrimary,
    previewSecondary = CyberReactorSecondary,
    previewBackground = CyberReactorBackground
  ),
  NEON_PHANTOM(
    titleRes = R.string.theme_neon_phantom_name,
    descRes = R.string.theme_neon_phantom_desc,
    previewPrimary = NeonPhantomPrimary,
    previewSecondary = NeonPhantomSecondary,
    previewBackground = NeonPhantomBackground
  ),
  DARK_TITANIUM(
    titleRes = R.string.theme_dark_titanium_name,
    descRes = R.string.theme_dark_titanium_desc,
    previewPrimary = DarkTitaniumPrimary,
    previewSecondary = DarkTitaniumSecondary,
    previewBackground = DarkTitaniumBackground
  ),
  HOLOGRAPHIC_BLUE(
    titleRes = R.string.theme_holographic_blue_name,
    descRes = R.string.theme_holographic_blue_desc,
    previewPrimary = HolographicBluePrimary,
    previewSecondary = HolographicBlueSecondary,
    previewBackground = HolographicBlueBackground
  ),
  CRIMSON_SECURITY(
    titleRes = R.string.theme_crimson_security_name,
    descRes = R.string.theme_crimson_security_desc,
    previewPrimary = CrimsonSecurityPrimary,
    previewSecondary = CrimsonSecuritySecondary,
    previewBackground = CrimsonSecurityBackground
  );

  fun toCyberTokens(darkTheme: Boolean = true): CyberThemeTokens {
    return if (darkTheme) {
      when (this) {
        CYBER_REACTOR -> CyberThemeTokens(
          background = ObsidianBackground,
          surface = ObsidianSurface,
          surfaceVariant = ObsidianSurfaceSecondary,
          surfaceBorder = ObsidianBorder,
          primary = CinematicGoldPrimary,
          secondary = CinematicGoldSecondary,
          tertiary = CinematicGoldTertiary,
          accentGlow = CinematicGoldSubtle,
          onPrimary = ObsidianBackground,
          isDark = true,
          textPrimary = DarkTextPrimary,
          textSecondary = DarkTextSecondary,
          textMuted = DarkTextMuted
        )
        NEON_PHANTOM -> CyberThemeTokens(
          background = NeonPhantomBackground,
          surface = NeonPhantomSurface,
          surfaceVariant = NeonPhantomSurfaceVariant,
          surfaceBorder = NeonPhantomBorder,
          primary = NeonPhantomPrimary,
          secondary = NeonPhantomSecondary,
          tertiary = NeonPhantomTertiary,
          accentGlow = NeonPhantomGlow,
          onPrimary = ObsidianBackground,
          isDark = true,
          textPrimary = DarkTextPrimary,
          textSecondary = DarkTextSecondary,
          textMuted = DarkTextMuted
        )
        DARK_TITANIUM -> CyberThemeTokens(
          background = DarkTitaniumBackground,
          surface = DarkTitaniumSurface,
          surfaceVariant = DarkTitaniumSurfaceVariant,
          surfaceBorder = DarkTitaniumBorder,
          primary = DarkTitaniumPrimary,
          secondary = DarkTitaniumSecondary,
          tertiary = DarkTitaniumTertiary,
          accentGlow = DarkTitaniumGlow,
          onPrimary = ObsidianBackground,
          isDark = true,
          textPrimary = DarkTextPrimary,
          textSecondary = DarkTextSecondary,
          textMuted = DarkTextMuted
        )
        HOLOGRAPHIC_BLUE -> CyberThemeTokens(
          background = HolographicBlueBackground,
          surface = HolographicBlueSurface,
          surfaceVariant = HolographicBlueSurfaceVariant,
          surfaceBorder = HolographicBlueBorder,
          primary = HolographicBluePrimary,
          secondary = HolographicBlueSecondary,
          tertiary = HolographicBlueTertiary,
          accentGlow = HolographicBlueGlow,
          onPrimary = ObsidianBackground,
          isDark = true,
          textPrimary = DarkTextPrimary,
          textSecondary = DarkTextSecondary,
          textMuted = DarkTextMuted
        )
        CRIMSON_SECURITY -> CyberThemeTokens(
          background = CrimsonSecurityBackground,
          surface = CrimsonSecuritySurface,
          surfaceVariant = CrimsonSecuritySurfaceVariant,
          surfaceBorder = CrimsonSecurityBorder,
          primary = CrimsonSecurityPrimary,
          secondary = CrimsonSecuritySecondary,
          tertiary = CrimsonSecurityTertiary,
          accentGlow = CrimsonSecurityGlow,
          onPrimary = ObsidianBackground,
          isDark = true,
          textPrimary = DarkTextPrimary,
          textSecondary = DarkTextSecondary,
          textMuted = DarkTextMuted
        )
      }
    } else {
      // Light Theme — Black & Gold Cinematic Security
      // Primary background: #F5F2EA, Card: #FFFFFF, Secondary surface: #ECE7DC, Accent: #9A762A, Text: #171719 / #62605A
      when (this) {
        CYBER_REACTOR -> CyberThemeTokens(
          background = IvoryBackground,
          surface = IvoryCardSurface,
          surfaceVariant = IvorySurfaceSecondary,
          surfaceBorder = IvoryBorder,
          primary = AntiqueGoldPrimary,
          secondary = AntiqueGoldPrimary,
          tertiary = AntiqueGoldTertiary,
          accentGlow = AntiqueGoldSubtle,
          onPrimary = IvoryCardSurface,
          isDark = false,
          textPrimary = LightTextPrimary,
          textSecondary = LightTextSecondary,
          textMuted = LightTextMuted
        )
        NEON_PHANTOM -> CyberThemeTokens(
          background = IvoryBackground,
          surface = IvoryCardSurface,
          surfaceVariant = IvorySurfaceSecondary,
          surfaceBorder = IvoryBorder,
          primary = AntiqueGoldPrimary,
          secondary = AntiqueGoldSecondary,
          tertiary = AntiqueGoldTertiary,
          accentGlow = AntiqueGoldSubtle,
          onPrimary = IvoryCardSurface,
          isDark = false,
          textPrimary = LightTextPrimary,
          textSecondary = LightTextSecondary,
          textMuted = LightTextMuted
        )
        DARK_TITANIUM -> CyberThemeTokens(
          background = IvoryBackground,
          surface = IvoryCardSurface,
          surfaceVariant = IvorySurfaceSecondary,
          surfaceBorder = IvoryBorder,
          primary = AntiqueGoldPrimary,
          secondary = Color(0xFF4A4843),
          tertiary = AntiqueGoldTertiary,
          accentGlow = AntiqueGoldSubtle,
          onPrimary = IvoryCardSurface,
          isDark = false,
          textPrimary = LightTextPrimary,
          textSecondary = LightTextSecondary,
          textMuted = LightTextMuted
        )
        HOLOGRAPHIC_BLUE -> CyberThemeTokens(
          background = IvoryBackground,
          surface = IvoryCardSurface,
          surfaceVariant = IvorySurfaceSecondary,
          surfaceBorder = IvoryBorder,
          primary = AntiqueGoldPrimary,
          secondary = AntiqueGoldSecondary,
          tertiary = AntiqueGoldTertiary,
          accentGlow = AntiqueGoldSubtle,
          onPrimary = IvoryCardSurface,
          isDark = false,
          textPrimary = LightTextPrimary,
          textSecondary = LightTextSecondary,
          textMuted = LightTextMuted
        )
        CRIMSON_SECURITY -> CyberThemeTokens(
          background = IvoryBackground,
          surface = IvoryCardSurface,
          surfaceVariant = IvorySurfaceSecondary,
          surfaceBorder = IvoryBorder,
          primary = AntiqueGoldPrimary,
          secondary = AntiqueGoldSecondary,
          tertiary = Color(0xFFA63A3A),
          accentGlow = AntiqueGoldSubtle,
          onPrimary = IvoryCardSurface,
          isDark = false,
          textPrimary = LightTextPrimary,
          textSecondary = LightTextSecondary,
          textMuted = LightTextMuted
        )
      }
    }
  }

  fun toM3ColorScheme(darkTheme: Boolean = true): ColorScheme {
    val tokens = toCyberTokens(darkTheme)
    return if (darkTheme) {
      darkColorScheme(
        primary = tokens.primary,
        onPrimary = tokens.onPrimary,
        primaryContainer = tokens.surfaceVariant,
        onPrimaryContainer = tokens.secondary,
        secondary = tokens.secondary,
        onSecondary = ObsidianBackground,
        secondaryContainer = tokens.surfaceVariant,
        onSecondaryContainer = tokens.secondary,
        tertiary = tokens.tertiary,
        onTertiary = ObsidianBackground,
        background = tokens.background,
        onBackground = tokens.textPrimary,
        surface = tokens.surface,
        onSurface = tokens.textPrimary,
        surfaceVariant = tokens.surfaceVariant,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.surfaceBorder,
        outlineVariant = tokens.accentGlow
      )
    } else {
      lightColorScheme(
        primary = tokens.primary,
        onPrimary = tokens.onPrimary,
        primaryContainer = tokens.surfaceVariant,
        onPrimaryContainer = tokens.primary,
        secondary = tokens.secondary,
        onSecondary = IvoryCardSurface,
        secondaryContainer = tokens.surfaceVariant,
        onSecondaryContainer = tokens.secondary,
        tertiary = tokens.tertiary,
        onTertiary = IvoryCardSurface,
        background = tokens.background,
        onBackground = tokens.textPrimary,
        surface = tokens.surface,
        onSurface = tokens.textPrimary,
        surfaceVariant = tokens.surfaceVariant,
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.surfaceBorder,
        outlineVariant = tokens.accentGlow
      )
    }
  }
}
