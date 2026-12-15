package com.xyloryn.owner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.xyloryn.owner.model.AppThemePalette
import com.xyloryn.owner.model.ThemeAppearanceMode

@Immutable
data class XylorynExtendedColors(
    val isDark: Boolean,
    val background: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassBorder: Color,
    val accent: Color,
    val accentGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val subtleDivider: Color
)

val LocalXylorynColors = staticCompositionLocalOf {
    XylorynExtendedColors(
        isDark = true,
        background = ObsidianDarkBg,
        glassSurface = DarkGlassSurface,
        glassElevated = ObsidianCardBg,
        glassBorder = DarkGlassBorder,
        accent = LightGoldPrimary,
        accentGlow = LightGoldGlow,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        subtleDivider = Color(0x1FFFFFFF)
    )
}

@Composable
fun XylorynOwnerTheme(
    palette: AppThemePalette = AppThemePalette.ORIGINAL_XYLORYN,
    appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.DARK,
    content: @Composable () -> Unit
) {
    val accent = LightGoldPrimary
    val glow = LightGoldGlow

    val extended = XylorynExtendedColors(
        isDark = true,
        background = ObsidianDarkBg,
        glassSurface = DarkGlassSurface,
        glassElevated = ObsidianCardBg,
        glassBorder = DarkGlassBorder,
        accent = accent,
        accentGlow = glow,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        subtleDivider = Color(0x1FE6C875)
    )

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF1A1D24),
        secondary = glow,
        background = ObsidianDarkBg,
        surface = ObsidianCardBg,
        onBackground = DarkTextPrimary,
        onSurface = DarkTextPrimary,
        outline = DarkGlassBorder
    )

    CompositionLocalProvider(LocalXylorynColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = XylorynTypography,
            content = content
        )
    }
}
