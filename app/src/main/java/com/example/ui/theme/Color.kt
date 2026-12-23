package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.BlockColor
import com.example.data.VisualTheme

// Core Blockverse 2026 Electric Navy Palette
val ElectricNavyDeep = Color(0xFF070C1D)
val ElectricNavyBase = Color(0xFF0B1430)
val ElectricNavySurface = Color(0xFF132048)
val ElectricNavyElevated = Color(0xFF1B2C60)
val ElectricCyan = Color(0xFF00E5FF)
val ElectricBlue = Color(0xFF2979FF)
val NeonViolet = Color(0xFFA855F7)
val HotOrange = Color(0xFFFF6B2B)
val SolarYellow = Color(0xFFFFD60A)
val NeonCoral = Color(0xFFFF3B6B)
val EmeraldPulse = Color(0xFF00E676)
val BlockyPink = Color(0xFFFF70B8)
val CrispWhite = Color(0xFFF4F7FF)
val SoftSlate = Color(0xFF9FB0D9)

// Light Mode Surfaces
val LightSkyBase = Color(0xFFEEF4FF)
val LightCardSurface = Color(0xFFFFFFFF)
val LightCardElevated = Color(0xFFE1EBFF)
val LightInk = Color(0xFF0E1B3D)
val LightSubInk = Color(0xFF4F628E)

data class BlockPaletteColors(
    val top: Color,
    val base: Color,
    val deep: Color,
    val glow: Color
)

fun blockColorsFor(color: BlockColor, colorBlindMode: Boolean): BlockPaletteColors {
    if (colorBlindMode) {
        // Okabe-Ito inspired high-contrast color-blind safe palette
        return when (color) {
            BlockColor.CYAN -> BlockPaletteColors(Color(0xFF8CD6FF), Color(0xFF56B4E9), Color(0xFF1C75A6), Color(0xFF56B4E9))
            BlockColor.ORANGE -> BlockPaletteColors(Color(0xFFFFC14D), Color(0xFFE69F00), Color(0xFF996700), Color(0xFFE69F00))
            BlockColor.YELLOW -> BlockPaletteColors(Color(0xFFFFFF80), Color(0xFFF0E442), Color(0xFFA89F00), Color(0xFFF0E442))
            BlockColor.RED -> BlockPaletteColors(Color(0xFFFF8C5A), Color(0xFFD55E00), Color(0xFF873900), Color(0xFFD55E00))
            BlockColor.GREEN -> BlockPaletteColors(Color(0xFF4CE0B3), Color(0xFF009E73), Color(0xFF005E44), Color(0xFF009E73))
            BlockColor.PURPLE -> BlockPaletteColors(Color(0xFFEC9EC7), Color(0xFFCC79A7), Color(0xFF853C65), Color(0xFFCC79A7))
            BlockColor.RAINBOW -> BlockPaletteColors(Color(0xFFFFFFFF), Color(0xFF56B4E9), Color(0xFFCC79A7), Color(0xFFF0E442))
            BlockColor.FROZEN -> BlockPaletteColors(Color(0xFFE8F7FF), Color(0xFF9FD6F2), Color(0xFF498FB3), Color(0xFF8CD6FF))
        }
    }
    return when (color) {
        BlockColor.CYAN -> BlockPaletteColors(Color(0xFF7AF2FF), Color(0xFF00CBE8), Color(0xFF007EA3), Color(0xFF00E5FF))
        BlockColor.ORANGE -> BlockPaletteColors(Color(0xFFFFAA66), Color(0xFFFF6B2B), Color(0xFFB53B08), Color(0xFFFF7A33))
        BlockColor.YELLOW -> BlockPaletteColors(Color(0xFFFFEE75), Color(0xFFFFC80A), Color(0xFFC28200), Color(0xFFFFD60A))
        BlockColor.RED -> BlockPaletteColors(Color(0xFFFF7E9D), Color(0xFFFF3366), Color(0xFFA8123D), Color(0xFFFF3B6B))
        BlockColor.GREEN -> BlockPaletteColors(Color(0xFF75FFAD), Color(0xFF00D96D), Color(0xFF008543), Color(0xFF00E676))
        BlockColor.PURPLE -> BlockPaletteColors(Color(0xFFD69BFF), Color(0xFFA044FF), Color(0xFF6016B0), Color(0xFFB56CFF))
        BlockColor.RAINBOW -> BlockPaletteColors(Color(0xFFFFFFFF), Color(0xFFFF70B8), Color(0xFF00CBE8), Color(0xFFFFD60A))
        BlockColor.FROZEN -> BlockPaletteColors(Color(0xFFE6FAFF), Color(0xFF88D8FF), Color(0xFF3A82B8), Color(0xFF9EE6FF))
    }
}

data class VisualThemeTokens(
    val bgTop: Color,
    val bgBottom: Color,
    val boardBg: Color,
    val cellEmpty: Color,
    val cellBorder: Color,
    val accentPrimary: Color,
    val accentSecondary: Color
)

fun visualThemeTokens(theme: VisualTheme, darkMode: Boolean): VisualThemeTokens {
    if (!darkMode) {
        return when (theme) {
            VisualTheme.GALAXY -> VisualThemeTokens(
                Color(0xFFF3EEFF), Color(0xFFE4DAFF), Color(0xFFD9CCFA), Color(0xFFECE4FF), Color(0xFFBBA8EC), Color(0xFF7C3AED), Color(0xFFDB2777)
            )
            VisualTheme.CYBERPUNK -> VisualThemeTokens(
                Color(0xFFEEFFF9), Color(0xFFDDF5FF), Color(0xFFCDE9F5), Color(0xFFE7F9FF), Color(0xFF90CBD9), Color(0xFF0099B8), Color(0xFFE61E73)
            )
            VisualTheme.PASTEL -> VisualThemeTokens(
                Color(0xFFFFF4F7), Color(0xFFEFF4FF), Color(0xFFE2E8FB), Color(0xFFF5F7FF), Color(0xFFC3CEE8), Color(0xFFEC4899), Color(0xFF38BDF8)
            )
            VisualTheme.ELECTRIC_NEON -> VisualThemeTokens(
                Color(0xFFECF3FF), Color(0xFFD8E6FF), Color(0xFFCADBFF), Color(0xFFE8F0FF), Color(0xFFA7C1F2), Color(0xFF0077FF), Color(0xFF00B8D4)
            )
        }
    }
    return when (theme) {
        VisualTheme.ELECTRIC_NEON -> VisualThemeTokens(
            Color(0xFF060B1D), Color(0xFF0E1B42), Color(0xFF09122B), Color(0xFF14214A), Color(0xFF213673), Color(0xFF00E5FF), Color(0xFFFF6B2B)
        )
        VisualTheme.GALAXY -> VisualThemeTokens(
            Color(0xFF0D0724), Color(0xFF251254), Color(0xFF160B35), Color(0xFF28165C), Color(0xFF472B94), Color(0xFFE879F9), Color(0xFF38BDF8)
        )
        VisualTheme.CYBERPUNK -> VisualThemeTokens(
            Color(0xFF0B0A18), Color(0xFF1D1030), Color(0xFF110D22), Color(0xFF20183A), Color(0xFF4D2B78), Color(0xFFFF2A85), Color(0xFF39FF14)
        )
        VisualTheme.PASTEL -> VisualThemeTokens(
            Color(0xFF1E2242), Color(0xFF342E5E), Color(0xFF24234A), Color(0xFF353263), Color(0xFF534E8C), Color(0xFFFF9EC7), Color(0xFF8BE9FD)
        )
    }
}
