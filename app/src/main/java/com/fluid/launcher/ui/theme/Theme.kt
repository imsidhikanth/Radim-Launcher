package com.fluid.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object NothingColors {
    val Red = Color(0xFFD71921)
    val Black = Color(0xFF000000)
    val DarkSurface = Color(0xFF1B1C1D)
    val DarkSurfaceElevated = Color(0xFF0D0D0D)
    val DarkBorder = Color(0x1FFFFFFF)
    val White = Color(0xFFFFFFFF)
    val LightBg = Color(0xFFF2F2F2)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFEAEAEA)
    val LightBorder = Color(0x1F000000)
    val MutedGray = Color(0xFF8E8E93)
}

private val NothingDarkScheme = darkColorScheme(
    background = NothingColors.Black,
    surface = NothingColors.DarkSurface,
    surfaceVariant = NothingColors.DarkSurfaceElevated,
    onBackground = NothingColors.White,
    onSurface = NothingColors.White,
    onSurfaceVariant = NothingColors.MutedGray,
    primary = NothingColors.Red,
    outline = NothingColors.DarkBorder
)

private val NothingLightScheme = lightColorScheme(
    background = NothingColors.LightBg,
    surface = NothingColors.LightSurface,
    surfaceVariant = NothingColors.LightSurfaceElevated,
    onBackground = NothingColors.Black,
    onSurface = NothingColors.Black,
    onSurfaceVariant = Color(0xFF5C5C5C),
    primary = NothingColors.Red,
    outline = NothingColors.LightBorder
)

val RadimTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 44.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun RadimLauncherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NothingDarkScheme else NothingLightScheme,
        typography = RadimTypography,
        content = content
    )
}
