package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BharatTubeDarkColorScheme = darkColorScheme(
    primary = SaffronFlame,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF451B0B),
    onPrimaryContainer = Color(0xFFFFD8C8),
    secondary = NeonBlue,
    onSecondary = Color(0xFF03101F),
    secondaryContainer = Color(0xFF0E294D),
    onSecondaryContainer = Color(0xFFBBEFFF),
    tertiary = NeonBlueGlow,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    error = Color(0xFFEF4444),
    onError = Color.White
)

private val BharatTubeLightColorScheme = lightColorScheme(
    primary = SaffronFlame,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4D6),
    onPrimaryContainer = Color(0xFF471600),
    secondary = NeonBlueGlow,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8E8FF),
    onSecondaryContainer = Color(0xFF071B3D),
    tertiary = RoyalIndigo,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    surfaceContainerHigh = LightSurfaceElevated,
    outline = LightOutline,
    error = Color(0xFFDC2626),
    onError = Color.White
)

val BharatTubeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

private fun scaledTypography(scale: Float): Typography {
    if (scale == 1f) return BharatTubeTypography
    val base = BharatTubeTypography
    return base.copy(
        displaySmall = base.displaySmall.copy(fontSize = base.displaySmall.fontSize * scale, lineHeight = base.displaySmall.lineHeight * scale),
        headlineMedium = base.headlineMedium.copy(fontSize = base.headlineMedium.fontSize * scale, lineHeight = base.headlineMedium.lineHeight * scale),
        headlineSmall = base.headlineSmall.copy(fontSize = base.headlineSmall.fontSize * scale, lineHeight = base.headlineSmall.lineHeight * scale),
        titleMedium = base.titleMedium.copy(fontSize = base.titleMedium.fontSize * scale, lineHeight = base.titleMedium.lineHeight * scale),
        titleSmall = base.titleSmall.copy(fontSize = base.titleSmall.fontSize * scale, lineHeight = base.titleSmall.lineHeight * scale),
        bodyLarge = base.bodyLarge.copy(fontSize = base.bodyLarge.fontSize * scale, lineHeight = base.bodyLarge.lineHeight * scale),
        bodyMedium = base.bodyMedium.copy(fontSize = base.bodyMedium.fontSize * scale, lineHeight = base.bodyMedium.lineHeight * scale),
        bodySmall = base.bodySmall.copy(fontSize = base.bodySmall.fontSize * scale, lineHeight = base.bodySmall.lineHeight * scale)
    )
}

@Composable
fun BharatTubeTheme(
    darkTheme: Boolean = true,
    appearanceMode: String = "DARK",
    fontSizeMode: String = "NORMAL",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearanceMode.uppercase()) {
        "LIGHT" -> false
        "SYSTEM" -> systemDark
        "DARK" -> true
        else -> darkTheme
    }
    val scale = when (fontSizeMode.uppercase()) {
        "SMALL" -> 0.90f
        "LARGE" -> 1.14f
        else -> 1f
    }
    val colorScheme = if (useDark) BharatTubeDarkColorScheme else BharatTubeLightColorScheme
    val typography = remember(scale) { scaledTypography(scale) }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = BharatTubeShapes,
        content = content
    )
}
