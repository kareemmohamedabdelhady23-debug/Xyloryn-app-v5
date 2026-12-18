package com.xyloryn.owner.features.controls.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
                            tint = if (anyTirePunctured) Color(0xFFEF4444) else colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "ضغط الإطارات المباشر (TPMS)" else "Live 4-Tire Pressure",
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LiquidGlassPill {
                        Text(
                            text = if (anyTirePunctured) (if (isAr) "تحذير!" else "LOW / ALERT")
                            else (if (isAr) "ممتاز" else "ALL OK"),
                            color = if (anyTirePunctured) Color(0xFFEF4444) else Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Large Seamless Top-Down XYLORYN Supercar with Warm Golden Halo Glow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF141619)),
                    contentAlignment = Alignment.Center
                ) {
                    // Warm golden ambient glow underneath the overhead supercar
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFE6C875).copy(alpha = 0.24f),
                                        Color(0xFFE6C875).copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.car_top_transparent),
                        contentDescription = "XYLORYN Top-Down Supercar",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF141619).copy(alpha = 0.35f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color(0xFF141619).copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )

                    TireFloatingBadge(
                        tire = status.tireFL,
                        isAr = isAr,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 56.dp, start = 10.dp)
                    )
                    TireFloatingBadge(
                        tire = status.tireFR,
                        isAr = isAr,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 56.dp, end = 10.dp)
                    )
                    TireFloatingBadge(
                        tire = status.tireRL,
                        isAr = isAr,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 56.dp, start = 10.dp)
                    )
                    TireFloatingBadge(
                        tire = status.tireRR,
                        isAr = isAr,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 56.dp, end = 10.dp)
                    )

                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .size(20.dp)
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
private fun TireFloatingBadge(
    tire: TireStatus,
    isAr: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    val isLow = tire.punctured || tire.psi < 28
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xCC252A34))
            .border(
                1.dp,
                if (isLow) Color(0xFFEF4444) else colors.glassBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = "${tire.psi}.00",
            color = if (isLow) Color(0xFFEF4444) else colors.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "psi",
                color = colors.textSecondary,
                fontSize = 10.sp
            )
            if (isLow) {
                Text(
                    text = if (isAr) "منخفض" else "Low",
                    color = Color(0xFFEF4444),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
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
    val isLow = tire.punctured || tire.psi < 28
    LiquidGlassCard(
        modifier = modifier,
        highlightAccent = isLow,
        contentPadding = 12.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tire.position.code,
                    color = colors.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${tire.psi} PSI",
                    color = if (isLow) Color(0xFFEF4444) else colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidGlassPill(onClick = onReinflate) {
                    Text(
                        text = if (isAr) "نفخ" else "Fill",
                        color = Color(0xFF10B981),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                LiquidGlassPill(onClick = onSimulate) {
                    Text(
                        text = if (isAr) "ثقب" else "Test Low",
                        color = Color(0xFFEF4444),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
