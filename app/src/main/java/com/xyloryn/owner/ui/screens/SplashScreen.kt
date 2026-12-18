package com.xyloryn.owner.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val glowAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textScale = remember { Animatable(0.84f) }
    val shimmerProgress = remember { Animatable(-0.3f) }
    val lineAlpha = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Pure black -> golden XYLORYN V7 emerging from nothing with soft glow & shimmer (no Skip)
        launch {
            glowAlpha.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            textAlpha.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        }
        launch {
            textScale.animateTo(1f, tween(1350, easing = FastOutSlowInEasing))
        }
        delay(350)
        launch {
            shimmerProgress.animateTo(1.35f, tween(1150, easing = LinearEasing))
        }
        delay(400)
        launch {
            lineAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        delay(1050)
        screenAlpha.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        onFinished()
    }

    val goldDark = Color(0xFFB88D38)
    val goldMid = Color(0xFFE6C875)
    val goldBright = Color(0xFFFFF0B8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient radial golden glow behind the wordmark
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        goldMid.copy(alpha = 0.22f * glowAlpha.value),
                        goldDark.copy(alpha = 0.08f * glowAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.65f
                ),
                center = center,
                radius = size.minDimension * 0.65f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(textScale.value)
                .alpha(textAlpha.value)
                .padding(horizontal = 24.dp)
        ) {
            val p = shimmerProgress.value
            val wordmarkBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to goldDark,
                    (p - 0.18f).coerceIn(0f, 1f) to goldMid,
                    p.coerceIn(0f, 1f) to goldBright,
                    (p + 0.18f).coerceIn(0f, 1f) to goldMid,
                    1.0f to goldDark
                )
            )

            Text(
                text = "XYLORYN V7",
                style = TextStyle(
                    brush = wordmarkBrush,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle golden hairline accent fading in beneath the wordmark
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(1.5.dp)
                    .alpha(lineAlpha.value)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                goldMid,
                                goldBright,
                                goldMid,
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "SUPER EDITION SP",
                color = goldMid.copy(alpha = 0.72f * lineAlpha.value),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 4.sp
            )
        }
    }
}
