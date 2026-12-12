package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = OnCobaltPrimary,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = AmberSecondary,
    onSecondary = OnAmberSecondary,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = TealTertiary,
    onTertiary = OnTealTertiary,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    background = PaperBackground,
    onBackground = OnPaperInk,
    surface = CardSurface,
    onSurface = OnPaperInk,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainerLow = CardSurface,
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = SurfaceMutedHigh,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = NightPrimary,
    onPrimary = OnNightPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = OnNightPrimaryContainer,
    secondary = NightSecondary,
    onSecondary = OnNightSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = OnNightSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = OnNightTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = OnNightTertiaryContainer,
    background = NightBackground,
    onBackground = OnNightInk,
    surface = NightSurface,
    onSurface = OnNightInk,
    surfaceVariant = NightSurfaceMuted,
    onSurfaceVariant = NightOnSurfaceMuted,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurfaceMuted,
    surfaceContainerHigh = NightSurfaceMutedHigh,
    outline = NightOutline,
    outlineVariant = NightOutline,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AgendaEscolarTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
