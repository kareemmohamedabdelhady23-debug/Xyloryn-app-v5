package com.xyloryn.owner.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val s = LocalStrings.current

    val trailProgress = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.92f) }
    val sheenProgress = remember { Animatable(-0.4f) }
    val sloganAlpha = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // 1. Subtle Blood Red light trails
        launch {
            trailProgress.animateTo(1f, tween(1300, easing = FastOutSlowInEasing))
        }
        delay(280)
        // 2. Gradual reveal of the exact metallic company logo
        launch {
            logoAlpha.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        }
        delay(650)
        // 3. Controlled metallic reflection sweep
        launch {
            sheenProgress.animateTo(1.4f, tween(950, easing = LinearEasing))
        }
        delay(350)
        // 4. Reveal POWER | SILENCE | CONTROL
        sloganAlpha.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        delay(850)
        // 5. Smooth transition to Home
        screenAlpha.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(Color(0xFF050608))
    ) {
        // Subtle Blood Red light trails & controlled studio glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val p = trailProgress.value

            // Top subtle red light trail
            val topLen = w * 0.65f * p
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFFD91E2A), Color(0xFFFF4D58), Color.Transparent),
                    startX = (w - topLen) * 0.5f,
                    endX = (w + topLen) * 0.5f
                ),
                start = Offset((w - topLen) * 0.5f, h * 0.14f),
                end = Offset((w + topLen) * 0.5f, h * 0.14f),
                strokeWidth = 2.5f
            )

            // Bottom subtle red light trail
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFFD91E2A), Color(0xFFFF4D58), Color.Transparent),
                    startX = (w - topLen) * 0.5f,
                    endX = (w + topLen) * 0.5f
                ),
                start = Offset((w - topLen) * 0.5f, h * 0.86f),
                end = Offset((w + topLen) * 0.5f, h * 0.86f),
                strokeWidth = 2.5f
            )

            // Controlled subtle ambient red halo behind logo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x2ED91E2A),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = w * 0.48f
                ),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = w * 0.48f
            )
        }

        // Skip button (top end)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(20.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x26FFFFFF))
                .clickable { onFinished() }
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = s.splashSkip,
                color = Color(0xFFD0D5DD),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Center Official Metallic Company Logo + Tagline
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .alpha(logoAlpha.value)
                    .scale(logoScale.value)
            ) {
                XylorynCompanyLogo(modifier = Modifier.fillMaxSize())

                // Controlled metallic sheen reflection sweep
                val sp = sheenProgress.value
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x0 = size.width * sp
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x28FFFFFF),
                                Color.Transparent
                            ),
                            start = Offset(x0 - 80f, 0f),
                            end = Offset(x0 + 80f, size.height)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = s.companySlogan,
                color = Color(0xFFE5E7EB),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.2.sp,
                modifier = Modifier.alpha(sloganAlpha.value)
            )
        }
    }
}
