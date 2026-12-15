package com.xyloryn.owner.features.controls.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.TireStatus
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun ControlTiresSection(
    status: VehicleStatusData,
    isAr: Boolean,
    anyTirePunctured: Boolean,
    onReinflateTire: (TirePosition) -> Unit,
    onSimulateTirePuncture: (TirePosition) -> Unit
) {
    val colors = LocalXylorynColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            highlightAccent = anyTirePunctured
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TireRepair,
                            contentDescription = null,
                            tint = if (anyTirePunctured) Color(0xFFEF4444) else Color(0xFF10B981),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "حالة الكوتش الأربعة والضغط (TPMS)" else "Live 4-Tire Pressure & Puncture Map",
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill {
                        Text(
                            text = if (anyTirePunctured) (if (isAr) "تحذير ثقب!" else "PUNCTURE!")
                            else (if (isAr) "الكل سليم" else "ALL OK"),
                            color = if (anyTirePunctured) Color(0xFFEF4444) else Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(275.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TransparentTopDownCarCanvas(
                        status = status,
                        modifier = Modifier.fillMaxSize()
                    )
                    TireSideReadout(
                        tire = status.tireFL,
                        label = if (isAr) "أمامي شمال" else "Front Left",
                        isLeft = true,
                        modifier = Modifier.align(Alignment.TopStart).padding(top = 34.dp, start = 2.dp)
                    )
                    TireSideReadout(
                        tire = status.tireRL,
                        label = if (isAr) "خلفي شمال" else "Rear Left",
                        isLeft = true,
                        modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 34.dp, start = 2.dp)
                    )
                    TireSideReadout(
                        tire = status.tireFR,
                        label = if (isAr) "أمامي يمين" else "Front Right",
                        isLeft = false,
                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 34.dp, end = 2.dp)
                    )
                    TireSideReadout(
                        tire = status.tireRR,
                        label = if (isAr) "خلفي يمين" else "Rear Right",
                        isLeft = false,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 34.dp, end = 2.dp)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TireMiniCard(
                tire = status.tireFL,
                isAr = isAr,
                onReinflate = { onReinflateTire(TirePosition.FL) },
                onSimulate = { onSimulateTirePuncture(TirePosition.FL) },
                modifier = Modifier.weight(1f)
            )
            TireMiniCard(
                tire = status.tireFR,
                isAr = isAr,
                onReinflate = { onReinflateTire(TirePosition.FR) },
                onSimulate = { onSimulateTirePuncture(TirePosition.FR) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TireMiniCard(
                tire = status.tireRL,
                isAr = isAr,
                onReinflate = { onReinflateTire(TirePosition.RL) },
                onSimulate = { onSimulateTirePuncture(TirePosition.RL) },
                modifier = Modifier.weight(1f)
            )
            TireMiniCard(
                tire = status.tireRR,
                isAr = isAr,
                onReinflate = { onReinflateTire(TirePosition.RR) },
                onSimulate = { onSimulateTirePuncture(TirePosition.RR) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TransparentTopDownCarCanvas(
    status: VehicleStatusData,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "tireGlow")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1D2028))
    ) {
        Image(
            painter = painterResource(id = R.drawable.car_top_transparent),
            contentDescription = "XYLORYN Top-Down Transparent View",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 6.dp)
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            fun drawSideGauge(tire: TireStatus, isLeftSide: Boolean, isFront: Boolean) {
                val activeColor = if (tire.punctured) Color(0xFFEF4444) else Color(0xFF22C55E)
                val glowAlpha = if (tire.punctured) pulseAlpha else 0.45f
                val barW = 14f
                val barH = h * 0.19f
                val barX = if (isLeftSide) w * 0.23f else w * 0.77f - barW
                val barY = if (isFront) h * 0.21f else h * 0.63f

                drawRoundRect(
                    color = activeColor.copy(alpha = glowAlpha * 0.55f),
                    topLeft = Offset(barX - 5f, barY - 5f),
                    size = Size(barW + 10f, barH + 10f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0x44FFFFFF),
                    topLeft = Offset(barX, barY),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                val frac = (tire.fillPercent.coerceIn(8, 100)) / 100f
                val fillH = barH * frac
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(barX, barY + (barH - fillH)),
                    size = Size(barW, fillH),
                    cornerRadius = CornerRadius(7f, 7f)
                )
            }

            drawSideGauge(status.tireFL, isLeftSide = true, isFront = true)
            drawSideGauge(status.tireFR, isLeftSide = false, isFront = true)
            drawSideGauge(status.tireRL, isLeftSide = true, isFront = false)
            drawSideGauge(status.tireRR, isLeftSide = false, isFront = false)
        }
    }
}

@Composable
private fun TireSideReadout(
    tire: TireStatus,
    label: String,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    val statusColor = if (tire.punctured) Color(0xFFEF4444) else Color(0xFF10B981)
    Column(
        modifier = modifier,
        horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "${tire.position.code} • $label",
            color = colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${tire.fillPercent}%",
            color = statusColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "${tire.psi} PSI",
            color = colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TireMiniCard(
    tire: TireStatus,
    isAr: Boolean,
    onReinflate: () -> Unit,
    onSimulate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    val statusColor = if (tire.punctured) Color(0xFFEF4444) else Color(0xFF10B981)
    LiquidGlassCard(
        modifier = modifier,
        contentPadding = 12.dp,
        highlightAccent = tire.punctured
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tire.position.code,
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (tire.punctured) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "${tire.psi} PSI • ${tire.fillPercent}%",
                color = statusColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            if (tire.punctured) {
                LiquidGlassPill(onClick = onReinflate) {
                    Text(
                        text = if (isAr) "إعادة نفخ" else "Re-inflate",
                        color = Color(0xFF10B981),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LiquidGlassPill(onClick = onSimulate) {
                    Text(
                        text = if (isAr) "تجربة ثقب" else "Test Flat",
                        color = colors.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
