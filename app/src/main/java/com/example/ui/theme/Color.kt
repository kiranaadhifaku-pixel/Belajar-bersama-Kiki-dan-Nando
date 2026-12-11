package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Cheerful yet modern Indonesian SD palette ("Ceria Modern Nusantara")
// Every foreground/background pair is tuned for crisp WCAG contrast (>= 4.5:1)
val SkyPrimary = Color(0xFF1D4ED8)         // Vivid Cobalt Blue
val OnSkyPrimary = Color(0xFFFFFFFF)
val SkyContainer = Color(0xFFDBEAFE)       // Soft Sky Wash
val OnSkyContainer = Color(0xFF0F2557)     // Deep Navy on container

val SunSecondary = Color(0xFFC2410C)       // Cheerful Warm Tangerine-Coral (5.18:1 on white)
val OnSunSecondary = Color(0xFFFFFFFF)
val SunContainer = Color(0xFFFFEDD5)       // Soft Warm Apricot
val OnSunContainer = Color(0xFF5C1D04)     // Deep Espresso on container

val MintTertiary = Color(0xFF047857)       // Fresh Tropical Emerald (5.47:1 on white)
val OnMintTertiary = Color(0xFFFFFFFF)
val MintContainer = Color(0xFFD1FAE5)      // Crisp Mint Wash
val OnMintContainer = Color(0xFF064E3B)    // Deep Forest on container

val WarmBackground = Color(0xFFF8FAFC)     // Clean Bright Ivory-Mist
val WarmSurface = Color(0xFFFFFFFF)        // Pure White Cards
val WarmSurfaceVariant = Color(0xFFEDF2F9) // Soft Cool Mist for Tabs/Chips
val WarmOutline = Color(0xFFCBD5E1)
val InkDark = Color(0xFF0F172A)            // Deep Ink Slate (>16:1 on white)
val InkMuted = Color(0xFF334155)           // High-contrast Slate-700 (>9.5:1 on white)

val CoralError = Color(0xFFB91C1C)
val CoralContainer = Color(0xFFFEE2E2)
val OnCoralContainer = Color(0xFF7F1D1D)

// Dark Theme Palette
val SkyPrimaryDark = Color(0xFF93C5FD)
val SkyContainerDark = Color(0xFF1E3A8A)
val SunSecondaryDark = Color(0xFFFDBA74)
val SunContainerDark = Color(0xFF7C2D12)
val MintTertiaryDark = Color(0xFF6EE7B7)
val MintContainerDark = Color(0xFF065F46)
val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF162032)
val DarkSurfaceVariant = Color(0xFF23324D)

object AppBrandColors {
  val GoldStar = Color(0xFFD97706)      // Rich Amber-Gold (readable on light backgrounds)
  val KikiTeal = Color(0xFF0E7490)      // Rich Cyan-Teal (high contrast with white text)
  val NandoOrange = Color(0xFFC2410C)   // Warm Coral-Orange
  val GrapePurple = Color(0xFF6D28D9)   // Crisp Modern Violet
  val RosePink = Color(0xFFBE185D)      // Vibrant Berry Pink
  val LeafGreen = Color(0xFF15803D)     // Crisp Leaf Green
  val MerahPutihRed = Color(0xFFDC2626) // Indonesian SD Merah Putih Accent
}
