package com.imnotndesh.truehub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * One type scale for the whole app, so hierarchy comes from the scale and not from per-screen
 * overrides. Headlines and titles are SemiBold with slightly tightened tracking; body and label
 * are regular or medium. Screens should pick a role, not a size. Mirrors the reference app's
 * scale (see docs/design/visual-hierarchy.md).
 */
val TrueHubTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.6.sp),
)

@Composable
fun TrueHubAppTheme(
    theme: AppTheme = AppTheme.MONOCHROME,
    darkTheme: Boolean = isSystemInDarkTheme(),
    isBlackMode: Boolean = false,
    content: @Composable () -> Unit
) {
    var colorScheme = when (theme) {
        AppTheme.DYNAMIC -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        AppTheme.OCEAN -> if (darkTheme) OceanDarkColors else OceanLightColors
        AppTheme.FOREST -> if (darkTheme) ForestDarkColors else ForestLightColors
        AppTheme.SUNSET -> if (darkTheme) SunsetDarkColors else SunsetLightColors
        AppTheme.LAVENDER -> if (darkTheme) LavenderDarkColors else LavenderLightColors
        AppTheme.MONOCHROME -> if (darkTheme) MonochromeDarkColors else MonochromeLightColors
    }

    if (darkTheme && isBlackMode) {
        colorScheme = colorScheme.copy(
            // True OLED black canvas — no grey bleed-through on any surface role.
            surface = Color.Black,
            background = Color.Black,
            surfaceTint = Color.Black,
            surfaceDim = Color.Black,
            surfaceBright = Color.Black,
            surfaceContainer = Color(0xFF0A0A0A),
            surfaceContainerLow = Color(0xFF030303),
            surfaceContainerLowest = Color.Black,
            surfaceContainerHigh = Color(0xFF101010),
            surfaceContainerHighest = Color(0xFF141414),
            surfaceVariant = Color(0xFF151515)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TrueHubTypography,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}