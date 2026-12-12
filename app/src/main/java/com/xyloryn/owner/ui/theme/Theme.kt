package com.xyloryn.owner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
        isDark = false,
        background = SoftWhiteBg,
        glassSurface = LightGlassSurface,
        glassElevated = PureWhiteSurface,
        glassBorder = LightSubtleBorder,
        accent = BloodRedPrimary,
        accentGlow = BloodRedGlow,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        subtleDivider = LightSubtleBorder
    )
}

@Composable
fun XylorynOwnerTheme(
    palette: AppThemePalette = AppThemePalette.ORIGINAL_XYLORYN,
    appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (appearanceMode) {
        ThemeAppearanceMode.LIGHT -> false
        ThemeAppearanceMode.DARK -> true
        ThemeAppearanceMode.SYSTEM -> isSystemInDarkTheme()
    }

    val (accent, glow) = when (palette) {
        AppThemePalette.ORIGINAL_XYLORYN -> BloodRedPrimary to BloodRedGlow
        AppThemePalette.RED -> CrimsonRedPrimary to CrimsonRedGlow
        AppThemePalette.BLUE -> SapphireBluePrimary to SapphireBlueGlow
        AppThemePalette.GRAPHITE -> GraphitePrimary to GraphiteGlow
        AppThemePalette.SILVER -> TitaniumSilverPrimary to TitaniumSilverGlow
        AppThemePalette.EMERALD -> EmeraldPrimary to EmeraldGlow
    }

    val extended = if (isDark) {
        XylorynExtendedColors(
            isDark = true,
            background = ObsidianDarkBg,
            glassSurface = DarkGlassSurface,
            glassElevated = ObsidianCardBg,
            glassBorder = DarkGlassBorder,
            accent = accent,
            accentGlow = glow,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            subtleDivider = Color(0x1FFFFFFF)
        )
    } else {
        XylorynExtendedColors(
            isDark = false,
            background = SoftWhiteBg,
            glassSurface = LightGlassSurface,
            glassElevated = PureWhiteSurface,
            glassBorder = LightSubtleBorder,
            accent = accent,
            accentGlow = glow,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            subtleDivider = Color(0x140B0D12)
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = glow,
            background = ObsidianDarkBg,
            surface = ObsidianCardBg,
            onBackground = DarkTextPrimary,
            onSurface = DarkTextPrimary,
            outline = DarkGlassBorder
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = glow,
            background = SoftWhiteBg,
            surface = PureWhiteSurface,
            onBackground = LightTextPrimary,
            onSurface = LightTextPrimary,
            outline = LightSubtleBorder
        )
    }

    CompositionLocalProvider(LocalXylorynColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = XylorynTypography,
            content = content
        )
    }
}
