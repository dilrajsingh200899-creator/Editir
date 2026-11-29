package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = IgBlue,
    onPrimary = Color.White,
    secondary = IgMagenta,
    onSecondary = Color.White,
    tertiary = IgViolet,
    background = IgDarkBackground,
    onBackground = IgDarkTextPrimary,
    surface = IgDarkSurface,
    onSurface = IgDarkTextPrimary,
    surfaceVariant = IgDarkSurfaceElevated,
    onSurfaceVariant = IgDarkTextSecondary,
    outline = IgDarkDivider,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = IgBlue,
    onPrimary = Color.White,
    secondary = IgMagenta,
    onSecondary = Color.White,
    tertiary = IgViolet,
    background = IgLightBackground,
    onBackground = IgLightTextPrimary,
    surface = IgLightSurface,
    onSurface = IgLightTextPrimary,
    surfaceVariant = IgLightSurfaceElevated,
    onSurfaceVariant = IgLightTextSecondary,
    outline = IgLightDivider,
  )

@Composable
fun ReelMetricsTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkIgExtendedColors else LightIgExtendedColors

  CompositionLocalProvider(LocalIgColors provides extendedColors) {
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
  }
}
