package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class CyberThemeTokens(
  val background: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val surfaceBorder: Color,
  val primary: Color,
  val secondary: Color,
  val tertiary: Color,
  val accentGlow: Color,
  val onPrimary: Color = Color(0xFF060919),
  val isDark: Boolean = true,
  val textPrimary: Color = DarkTextPrimary,
  val textSecondary: Color = DarkTextSecondary,
  val textMuted: Color = DarkTextMuted,
  val cardGradient: Brush = Brush.verticalGradient(
    colors = listOf(
      surfaceVariant.copy(alpha = if (isDark) 0.88f else 0.96f),
      surface.copy(alpha = if (isDark) 0.94f else 0.99f)
    )
  ),
  val headerGradient: Brush = Brush.horizontalGradient(
    colors = listOf(primary, secondary, tertiary)
  ),
  val glowBorderBrush: Brush = Brush.linearGradient(
    colors = listOf(
      primary.copy(alpha = if (isDark) 0.65f else 0.45f),
      secondary.copy(alpha = if (isDark) 0.50f else 0.35f),
      surfaceBorder
    )
  )
)

val LocalCyberThemeTokens = staticCompositionLocalOf {
  CyberThemeTokens(
    background = ObsidianBackground,
    surface = ObsidianSurface,
    surfaceVariant = ObsidianSurfaceSecondary,
    surfaceBorder = ObsidianBorder,
    primary = ElectricCyanPrimary,
    secondary = NeonVioletTertiary,
    tertiary = NeonPinkAccent,
    accentGlow = ElectricGlowSubtle
  )
}
