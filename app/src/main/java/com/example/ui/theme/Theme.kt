package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ArxtonBurgundy,
    onPrimary = ArxtonWhite,
    primaryContainer = ArxtonWine,
    onPrimaryContainer = ArxtonDarkInk,
    secondary = ArxtonGold,
    onSecondary = ArxtonInk,
    secondaryContainer = ArxtonStone,
    onSecondaryContainer = ArxtonInk,
    tertiary = ArxtonWine,
    onTertiary = ArxtonWhite,
    background = ArxtonWhite,
    onBackground = ArxtonInk,
    surface = ArxtonWhite,
    onSurface = ArxtonInk,
    surfaceVariant = ArxtonStone,
    onSurfaceVariant = ArxtonMid,
    outline = ArxtonLine,
    outlineVariant = ArxtonLine,
    error = ArxtonBurgundy,
    onError = ArxtonWhite,
)

private val DarkColorScheme = darkColorScheme(
    primary = ArxtonBurgundy,
    onPrimary = ArxtonWhite,
    primaryContainer = ArxtonWine,
    onPrimaryContainer = ArxtonDarkInk,
    secondary = ArxtonGold,
    onSecondary = ArxtonInk,
    secondaryContainer = ArxtonDarkStone,
    onSecondaryContainer = ArxtonDarkInk,
    tertiary = ArxtonWine,
    onTertiary = ArxtonDarkInk,
    background = ArxtonDarkBg,
    onBackground = ArxtonDarkInk,
    surface = ArxtonDarkBg,
    onSurface = ArxtonDarkInk,
    surfaceVariant = ArxtonDarkStone,
    onSurfaceVariant = ArxtonDarkMid,
    outline = ArxtonDarkLine,
    outlineVariant = ArxtonDarkLine,
    error = ArxtonBurgundy,
    onError = ArxtonWhite,
)

val ArxtonShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(2.dp),
)

object ArxtonThemeTokens {
    val colors: ArxtonExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalArxtonColors.current
}

@Composable
fun ArxtonTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkArxtonColors else LightArxtonColors

    CompositionLocalProvider(LocalArxtonColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArxtonTypography,
            shapes = ArxtonShapes,
            content = content,
        )
    }
}
