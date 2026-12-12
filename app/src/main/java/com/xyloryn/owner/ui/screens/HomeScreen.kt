package com.xyloryn.owner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ThreeSixty
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.i18n.formatLocalizedNumber
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.Vehicle3DPart
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.three_d.Xyloryn3DVehicleView
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun HomeScreen(
    ownerName: String,
    status: VehicleStatusData,
    language: AppLanguage,
    vehicleArrived: Boolean,
    isAutoRotating: Boolean,
    selectedPart: Vehicle3DPart,
    cameraResetTrigger: Int,
    onArrivalComplete: () -> Unit,
    onPartTapped: (Vehicle3DPart) -> Unit,
    onDismissPart: () -> Unit,
    onToggleRotate: () -> Unit,
    onResetCamera: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleLights: () -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Company Identity + Vehicle Model + Demo Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                XylorynCompanyLogo(
                    modifier = Modifier.size(44.dp),
                    contentDescription = s.brandName
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${s.homeGreeting} • $ownerName",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = s.vehicleModel,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            LiquidGlassPill {
                Text(
                    text = s.demoBadge,
                    color = colors.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3D Interactive Showroom Viewport
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp),
            contentPadding = 0.dp,
            highlightAccent = true
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Xyloryn3DVehicleView(
                    modifier = Modifier.fillMaxSize(),
                    isDark = colors.isDark,
                    accentColor = colors.accent,
                    headlightsOn = status.headlightsOn,
                    drlOn = status.drlOn,
                    taillightsOn = status.taillightsOn,
                    ambientOn = status.ambientOn,
                    isAutoRotating = isAutoRotating,
                    resetTrigger = cameraResetTrigger,
                    onArrivalComplete = onArrivalComplete,
                    onPartTapped = onPartTapped
                )

                // Top-left Arrival / Parked Status Pill
                LiquidGlassPill(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (vehicleArrived) Color(0xFF10B981) else colors.accent)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = if (vehicleArrived) s.vehicleParked else s.vehicleArriving,
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Top-right Rotate Car + Reset View Pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPill(
                        selected = isAutoRotating,
                        onClick = onToggleRotate
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ThreeSixty,
                                contentDescription = if (isAutoRotating) s.stopRotateCar else s.rotateCar,
                                tint = if (isAutoRotating) colors.accent else colors.textPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isAutoRotating) s.stopRotateCar else s.rotateCar,
                                color = if (isAutoRotating) colors.accent else colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    LiquidGlassPill(onClick = onResetCamera) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = s.resetCamera,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = s.resetCamera,
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Bottom-center Interaction Hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (colors.isDark) Color(0x990B0D12) else Color(0xBFFFFFFF)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = s.tapCarHint,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Interactive 3D Part Inspector Card
        AnimatedVisibility(
            visible = selectedPart != Vehicle3DPart.NONE,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 }
        ) {
            val (partTitle, partBody) = when (selectedPart) {
                Vehicle3DPart.HEADLIGHTS -> s.partHeadlightsTitle to s.partHeadlightsBody
                Vehicle3DPart.WHEELS -> s.partWheelsTitle to s.partWheelsBody
                Vehicle3DPart.REAR -> s.partRearTitle to s.partRearBody
                Vehicle3DPart.ENGINE -> s.partEngineTitle to s.partEngineBody
                Vehicle3DPart.DOORS -> s.partDoorsTitle to s.partDoorsBody
                Vehicle3DPart.NONE -> "" to ""
            }
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                highlightAccent = true,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = partTitle,
                            color = colors.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onDismissPart,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = s.closeLabel,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = partBody,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Quick Ownership Actions (Lock/Unlock + All Lights)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isLocked = status.doorsLocked
            Button(
                onClick = onToggleLock,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLocked) colors.accent else colors.glassElevated,
                    contentColor = if (isLocked) Color.White else colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLocked) s.unlockAction else s.lockAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val lightsActive = status.headlightsOn || status.taillightsOn
            Button(
                onClick = onToggleLights,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (lightsActive) colors.accent.copy(alpha = 0.16f) else colors.glassElevated,
                    contentColor = if (lightsActive) colors.accent else colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = s.lightsAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Compact Status Summary (Fuel, Battery, Lock & Lighting States)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalGasStation,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.fuelLabel,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.fuelPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${formatLocalizedNumber(status.rangeKm, language)} ${s.rangeUnitKm}",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            LiquidGlassCard(
                modifier = Modifier.weight(1f),
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.batteryLabel,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "${formatLocalizedNumber(status.batteryPercent, language)}%",
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = status.batteryVoltage,
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Security & Lighting State Readout
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (status.doorsLocked) s.lockedLabel else s.unlockedLabel,
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (status.headlightsOn || status.taillightsOn) s.lightsOnLabel else s.lightsOffLabel,
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Text(
            text = s.demoDisclaimer,
            color = colors.textSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
