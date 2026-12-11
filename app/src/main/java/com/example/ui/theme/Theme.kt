package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = SkyPrimary,
  onPrimary = OnSkyPrimary,
  primaryContainer = SkyContainer,
  onPrimaryContainer = OnSkyContainer,
  secondary = SunSecondary,
  onSecondary = OnSunSecondary,
  secondaryContainer = SunContainer,
  onSecondaryContainer = OnSunContainer,
  tertiary = MintTertiary,
  onTertiary = OnMintTertiary,
  tertiaryContainer = MintContainer,
  onTertiaryContainer = OnMintContainer,
  background = WarmBackground,
  onBackground = InkDark,
  surface = WarmSurface,
  onSurface = InkDark,
  surfaceVariant = WarmSurfaceVariant,
  onSurfaceVariant = InkMuted,
  outline = WarmOutline,
  error = CoralError,
  onError = Color.White,
  errorContainer = CoralContainer,
  onErrorContainer = OnCoralContainer,
)

private val DarkColorScheme = darkColorScheme(
  primary = SkyPrimaryDark,
  onPrimary = Color(0xFF0A2463),
  primaryContainer = SkyContainerDark,
  onPrimaryContainer = Color(0xFFDBEAFE),
  secondary = SunSecondaryDark,
  onSecondary = Color(0xFF431407),
  secondaryContainer = SunContainerDark,
  onSecondaryContainer = Color(0xFFFFEDD5),
  tertiary = MintTertiaryDark,
  onTertiary = Color(0xFF022C22),
  tertiaryContainer = MintContainerDark,
  onTertiaryContainer = Color(0xFFD1FAE5),
  background = DarkBackground,
  onBackground = Color(0xFFF8FAFC),
  surface = DarkSurface,
  onSurface = Color(0xFFF8FAFC),
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFE2E8F0),
  outline = Color(0xFF475569),
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF450A0A),
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = Color(0xFFFEE2E2),
)

val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KikiNandoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
