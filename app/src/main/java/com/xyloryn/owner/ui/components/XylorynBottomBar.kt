package com.xyloryn.owner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.BottomTab

@Composable
fun XylorynBottomBar(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val barBg = Color(0xFF141619)
    val activeColor = Color(0xFFE6C875) // Warm Metallic Gold
    val inactiveColor = Color(0xFF8E95A5)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color(0x33E6C875), thickness = 0.75.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockedTabItem(
                icon = Icons.Rounded.Home,
                label = s.navHome,
                selected = activeTab == BottomTab.HOME,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onClick = { onSelectTab(BottomTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            DockedTabItem(
                icon = Icons.Rounded.Map,
                label = "Map",
                selected = activeTab == BottomTab.MAP,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onClick = { onSelectTab(BottomTab.MAP) },
                modifier = Modifier.weight(1f)
            )
            DockedTabItem(
                icon = Icons.Rounded.DirectionsCar,
                label = s.navVehicle,
                selected = activeTab == BottomTab.VEHICLE,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onClick = { onSelectTab(BottomTab.VEHICLE) },
                modifier = Modifier.weight(1f)
            )
            DockedTabItem(
                icon = Icons.Rounded.Tune,
                label = s.navControls,
                selected = activeTab == BottomTab.CONTROLS,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onClick = { onSelectTab(BottomTab.CONTROLS) },
                modifier = Modifier.weight(1f)
            )
            DockedTabItem(
                icon = Icons.Rounded.Settings,
                label = s.navSettings,
                selected = activeTab == BottomTab.SETTINGS,
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                onClick = { onSelectTab(BottomTab.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DockedTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fgColor by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveColor,
        label = "dockedTabColor"
    )

    Box(
        modifier = modifier
            .background(
                if (selected) {
                    Brush.radialGradient(
                        colors = listOf(
                            activeColor.copy(alpha = 0.28f),
                            activeColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(110f, 0f),
                        radius = 180f
                    )
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(bottom = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Soft glowing gold top indicator bar
            Box(
                modifier = Modifier
                    .width(if (selected) 42.dp else 0.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFD6B05A),
                                    Color(0xFFFBE7A6),
                                    Color(0xFFD6B05A)
                                )
                            )
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
            )
            Spacer(modifier = Modifier.height(7.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = fgColor,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
