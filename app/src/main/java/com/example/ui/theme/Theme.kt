package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.VisualTheme

val LocalVisualThemeTokens = staticCompositionLocalOf {
    visualThemeTokens(VisualTheme.ELECTRIC_NEON, true)
}

val LocalColorBlindMode = staticCompositionLocalOf { false }
val LocalReducedMotion = staticCompositionLocalOf { false }

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun BlockverseTheme(
    darkTheme: Boolean = true,
    visualTheme: VisualTheme = VisualTheme.ELECTRIC_NEON,
    colorBlindMode: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val tokens = visualThemeTokens(visualTheme, darkTheme)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = tokens.accentPrimary,
            onPrimary = ElectricNavyDeep,
            primaryContainer = tokens.boardBg,
            onPrimaryContainer = CrispWhite,
            secondary = tokens.accentSecondary,
            onSecondary = CrispWhite,
            tertiary = NeonViolet,
            onTertiary = CrispWhite,
            background = tokens.bgTop,
            onBackground = CrispWhite,
            surface = ElectricNavySurface,
            onSurface = CrispWhite,
            surfaceVariant = ElectricNavyElevated,
            onSurfaceVariant = SoftSlate,
            outline = tokens.cellBorder,
            error = NeonCoral,
            onError = CrispWhite
        )
    } else {
        lightColorScheme(
            primary = tokens.accentPrimary,
            onPrimary = Color.White,
            primaryContainer = tokens.boardBg,
            onPrimaryContainer = LightInk,
            secondary = tokens.accentSecondary,
            onSecondary = Color.White,
            tertiary = NeonViolet,
            onTertiary = Color.White,
            background = tokens.bgTop,
            onBackground = LightInk,
            surface = LightCardSurface,
            onSurface = LightInk,
            surfaceVariant = LightCardElevated,
            onSurfaceVariant = LightSubInk,
            outline = tokens.cellBorder,
            error = Color(0xFFD92654),
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalVisualThemeTokens provides tokens,
        LocalColorBlindMode provides colorBlindMode,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
