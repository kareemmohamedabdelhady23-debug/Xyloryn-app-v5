package com.xyloryn.owner.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    contentPadding: Dp = 18.dp,
    highlightAccent: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalXylorynColors.current
    val glassGradient = if (colors.isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xCC181B24),
                Color(0xB3101219)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xEBFFFFFF),
                Color(0xC7F8FAFC)
            )
        )
    }

    val borderBrush = if (highlightAccent) {
        Brush.linearGradient(
            listOf(
                colors.accent.copy(alpha = 0.65f),
                colors.glassBorder
            )
        )
    } else if (colors.isDark) {
        Brush.linearGradient(
            listOf(
                Color(0x38FFFFFF),
                Color(0x12FFFFFF)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFFFFF),
                Color(0x260F172A)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 10.dp else 8.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.08f),
                spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.08f)
            )
            .clip(shape)
            .background(glassGradient)
            .border(BorderStroke(1.dp, borderBrush), shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalXylorynColors.current
    val shape = RoundedCornerShape(50)
    val bgColor = when {
        selected -> colors.accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
        colors.isDark -> Color(0x99181B24)
        else -> Color(0xD9FFFFFF)
    }
    val borderColor = if (selected) colors.accent else colors.glassBorder

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), content = content)
        }
    }
}
