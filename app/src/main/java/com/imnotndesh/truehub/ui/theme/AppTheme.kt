package com.imnotndesh.truehub.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AppTheme(val displayName: String, val description: String) {
    MONOCHROME("Monochrome", "Neutral grayscale, the default"),
    DYNAMIC("Dynamic", "Adapts to your system colors"),
    OCEAN("Ocean", "Deep blue waters"),
    FOREST("Forest", "Natural greens"),
    SUNSET("Sunset", "Warm orange and pink"),
    LAVENDER("Lavender", "Soft purple tones"),
}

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
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    surfaceTint = Color(0xFF18181B),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDEDEE1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFA),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFEBEBEF),
    surfaceContainerHighest = Color(0xFFE4E4E7),
    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = Color(0xFFFAFAFA),
    inversePrimary = Color(0xFFFAFAFA),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFE4E4E7),
    primaryFixedDim = Color(0xFFD4D4D8),
    onPrimaryFixed = Color(0xFF18181B),
    onPrimaryFixedVariant = Color(0xFF52525B),
    secondaryFixed = Color(0xFFE4E4E7),
    secondaryFixedDim = Color(0xFFD4D4D8),
    onSecondaryFixed = Color(0xFF18181B),
    onSecondaryFixedVariant = Color(0xFF52525B),
    tertiaryFixed = Color(0xFFE4E4E7),
    tertiaryFixedDim = Color(0xFFD4D4D8),
    onTertiaryFixed = Color(0xFF18181B),
    onTertiaryFixedVariant = Color(0xFF52525B),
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
    errorContainer = Color(0xFF991B1B),
    onErrorContainer = Color(0xFFFEE2E2),
    surfaceTint = Color(0xFFFAFAFA),
    surfaceBright = Color(0xFF3F3F46),
    surfaceDim = Color(0xFF09090B),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF18181B),
    surfaceContainer = Color(0xFF1F1F23),
    surfaceContainerHigh = Color(0xFF27272A),
    surfaceContainerHighest = Color(0xFF323236),
    inverseSurface = Color(0xFFF4F4F5),
    inverseOnSurface = Color(0xFF18181B),
    inversePrimary = Color(0xFF18181B),
    scrim = Color(0xFF000000),
    primaryFixed = Color(0xFFE4E4E7),
    primaryFixedDim = Color(0xFFD4D4D8),
    onPrimaryFixed = Color(0xFF18181B),
    onPrimaryFixedVariant = Color(0xFF52525B),
    secondaryFixed = Color(0xFFE4E4E7),
    secondaryFixedDim = Color(0xFFD4D4D8),
    onSecondaryFixed = Color(0xFF18181B),
    onSecondaryFixedVariant = Color(0xFF52525B),
    tertiaryFixed = Color(0xFFE4E4E7),
    tertiaryFixedDim = Color(0xFFD4D4D8),
    onTertiaryFixed = Color(0xFF18181B),
    onTertiaryFixedVariant = Color(0xFF52525B),
)