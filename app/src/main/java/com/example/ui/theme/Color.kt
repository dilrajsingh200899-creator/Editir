package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val IgDarkBackground = Color(0xFF000000)
val IgDarkSurface = Color(0xFF121212)
val IgDarkSurfaceElevated = Color(0xFF262626)
val IgDarkSurfaceCard = Color(0xFF1A1A1D)
val IgDarkTextPrimary = Color(0xFFF5F5F5)
val IgDarkTextSecondary = Color(0xFFA8A8A8)
val IgDarkDivider = Color(0xFF262626)
val IgDarkLinkBlue = Color(0xFFE0F1FF)

val IgLightBackground = Color(0xFFFFFFFF)
val IgLightSurface = Color(0xFFFFFFFF)
val IgLightSurfaceElevated = Color(0xFFF0F1F3)
val IgLightSurfaceCard = Color(0xFFF3F4F6)
val IgLightSummaryCard = Color(0xFFF5F6F8)
val IgLightSummaryBorder = Color(0xFFECEEF1)
val IgLightTextPrimary = Color(0xFF000000)
val IgLightTextSecondary = Color(0xFF6B6E73)
val IgLightDivider = Color(0xFFE5E6EA)
val IgLightLinkBlue = Color(0xFF284EA8)

val IgBlue = Color(0xFF0095F6)
val IgVerifiedBlue = Color(0xFF0095F6)
val IgMagenta = Color(0xFFC900C1)
val IgPurple = Color(0xFF9E00E6)
val IgViolet = Color(0xFF6018E8)
val IgDeepViolet = Color(0xFF4810D4)
val IgOrange = Color(0xFFFF7A00)
val IgAmber = Color(0xFFFFD600)
val IgHeartRed = Color(0xFFFF3040)
val IgGrowthGreen = Color(0xFF18A957)
val IgMutedBaseline = Color(0xFF8E8E93)

@Immutable
data class IgExtendedColors(
  val background: Color,
  val surface: Color,
  val surfaceElevated: Color,
  val surfaceCard: Color,
  val summaryCardSurface: Color,
  val summaryCardBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val divider: Color,
  val linkBlue: Color,
  val blue: Color = IgBlue,
  val magenta: Color = IgMagenta,
  val purple: Color = IgPurple,
  val violet: Color = IgViolet,
  val deepViolet: Color = IgDeepViolet,
  val orange: Color = IgOrange,
  val amber: Color = IgAmber,
  val heartRed: Color = IgHeartRed,
  val growthGreen: Color = IgGrowthGreen,
  val mutedBaseline: Color = IgMutedBaseline,
  val isDark: Boolean,
)

val DarkIgExtendedColors =
  IgExtendedColors(
    background = IgDarkBackground,
    surface = IgDarkSurface,
    surfaceElevated = IgDarkSurfaceElevated,
    surfaceCard = IgDarkSurfaceCard,
    summaryCardSurface = IgDarkSurfaceCard,
    summaryCardBorder = IgDarkDivider,
    textPrimary = IgDarkTextPrimary,
    textSecondary = IgDarkTextSecondary,
    divider = IgDarkDivider,
    linkBlue = IgDarkLinkBlue,
    isDark = true,
  )

val LightIgExtendedColors =
  IgExtendedColors(
    background = IgLightBackground,
    surface = IgLightSurface,
    surfaceElevated = IgLightSurfaceElevated,
    surfaceCard = IgLightSurfaceCard,
    summaryCardSurface = IgLightSummaryCard,
    summaryCardBorder = IgLightSummaryBorder,
    textPrimary = IgLightTextPrimary,
    textSecondary = IgLightTextSecondary,
    divider = IgLightDivider,
    linkBlue = IgLightLinkBlue,
    isDark = false,
  )

val LocalIgColors = staticCompositionLocalOf { DarkIgExtendedColors }
