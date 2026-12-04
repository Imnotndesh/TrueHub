package com.imnotndesh.truehub.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * The colour schemes a user can pick. [MONOCHROME] is the default: the neutral palette every screen
 * is designed against. The TrueHub blue/teal scheme was removed; a saved preference that names it
 * falls back to [MONOCHROME] when read.
 */
enum class AppTheme(val displayName: String, val description: String) {
    MONOCHROME("Monochrome", "Neutral grayscale, the default"),
    DYNAMIC("Dynamic", "Adapts to your system colors"),
    OCEAN("Ocean", "Deep blue waters"),
    FOREST("Forest", "Natural greens"),
    SUNSET("Sunset", "Warm orange and pink"),
    LAVENDER("Lavender", "Soft purple tones"),
}

// Ocean Theme (Deep Blue)
val OceanLightColors = lightColorScheme(
    primary = Color(0xFF006494),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCAE6FF),
    onPrimaryContainer = Color(0xFF001E30),
    secondary = Color(0xFF4D5F7F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E3FF),
    onSecondaryContainer = Color(0xFF091E39)
)

val OceanDarkColors = darkColorScheme(
    primary = Color(0xFF8DCDFF),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004C6F),
    onPrimaryContainer = Color(0xFFCAE6FF),
    secondary = Color(0xFFB7C7E7),
    onSecondary = Color(0xFF21334F),
    secondaryContainer = Color(0xFF374A67),
    onSecondaryContainer = Color(0xFFD5E3FF)
)

// Forest Theme (Green)
val ForestLightColors = lightColorScheme(
    primary = Color(0xFF3D6B3A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBEF3B4),
    onPrimaryContainer = Color(0xFF002203),
    secondary = Color(0xFF53634F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E8CE),
    onSecondaryContainer = Color(0xFF111F0F)
)

val ForestDarkColors = darkColorScheme(
    primary = Color(0xFFA3D699),
    onPrimary = Color(0xFF0C390A),
    primaryContainer = Color(0xFF245223),
    onPrimaryContainer = Color(0xFFBEF3B4),
    secondary = Color(0xFFBADBB3),
    onSecondary = Color(0xFF263423),
    secondaryContainer = Color(0xFF3C4B38),
    onSecondaryContainer = Color(0xFFD6E8CE)
)

// Sunset Theme (Orange/Pink)
val SunsetLightColors = lightColorScheme(
    primary = Color(0xFFBB3F0C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCC),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = Color(0xFFB91B6A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD8E8),
    onSecondaryContainer = Color(0xFF3F0020)
)

val SunsetDarkColors = darkColorScheme(
    primary = Color(0xFFFFB599),
    onPrimary = Color(0xFF5F1900),
    primaryContainer = Color(0xFF8D2A00),
    onPrimaryContainer = Color(0xFFFFDBCC),
    secondary = Color(0xFFFFB0D4),
    onSecondary = Color(0xFF640039),
    secondaryContainer = Color(0xFF8F0050),
    onSecondaryContainer = Color(0xFFFFD8E8)
)

// Lavender Theme (Purple)
val LavenderLightColors = lightColorScheme(
    primary = Color(0xFF7E4FA4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0DBFF),
    onPrimaryContainer = Color(0xFF2D0052),
    secondary = Color(0xFF665A70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDDDF7),
    onSecondaryContainer = Color(0xFF21192A)
)

val LavenderDarkColors = darkColorScheme(
    primary = Color(0xFFDDB9FF),
    onPrimary = Color(0xFF471D6E),
    primaryContainer = Color(0xFF633689),
    onPrimaryContainer = Color(0xFFF0DBFF),
    secondary = Color(0xFFD0C1DB),
    onSecondary = Color(0xFF372D40),
    secondaryContainer = Color(0xFF4E4357),
    onSecondaryContainer = Color(0xFFEDDDF7)
)

// Monochrome Theme (Neutral). The default. Tokens follow the zinc ramp: ink for emphasis, one
// muted tone for secondary text, and surfaces that differ only in lightness. No hue anywhere, so
// the only colour on screen is the one an error asks for.
val MonochromeLightColors = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFFF4F4F5),
    onPrimaryContainer = Color(0xFF18181B),
    secondary = Color(0xFF52525B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF52525B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4F4F5),
    onTertiaryContainer = Color(0xFF18181B),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF71717A),
    outline = Color(0xFFA1A1AA),
    outlineVariant = Color(0xFFE4E4E7),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
)

val MonochromeDarkColors = darkColorScheme(
    primary = Color(0xFFFAFAFA),
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = Color(0xFFFAFAFA),
    tertiary = Color(0xFFA1A1AA),
    onTertiary = Color(0xFF18181B),
    tertiaryContainer = Color(0xFF27272A),
    onTertiaryContainer = Color(0xFFFAFAFA),
    background = Color(0xFF09090B),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF18181B),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF27272A),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFF2B2B32),
    error = Color(0xFFFF6467),
    onError = Color(0xFF18181B),
)