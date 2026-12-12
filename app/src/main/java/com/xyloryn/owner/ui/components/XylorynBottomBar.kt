package com.xyloryn.owner.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun XylorynBottomBar(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    val s = LocalStrings.current
    val shape = RoundedCornerShape(28.dp)

    val glassBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xDE161922), Color(0xEB0E1016)))
    } else {
        Brush.verticalGradient(listOf(Color(0xF0FFFFFF), Color(0xE0F1F5F9)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.55f else 0.12f)
                )
                .clip(shape)
                .background(glassBrush)
                .border(BorderStroke(1.dp, colors.glassBorder), shape)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTabItem(
                icon = Icons.Rounded.Home,
                label = s.navHome,
                selected = activeTab == BottomTab.HOME,
                onClick = { onSelectTab(BottomTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                icon = Icons.Rounded.DirectionsCar,
                label = s.navVehicle,
                selected = activeTab == BottomTab.VEHICLE,
                onClick = { onSelectTab(BottomTab.VEHICLE) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                icon = Icons.Rounded.AutoAwesome,
                label = s.navAi,
                selected = activeTab == BottomTab.AI,
                onClick = { onSelectTab(BottomTab.AI) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                icon = Icons.Rounded.Tune,
                label = s.navControls,
                selected = activeTab == BottomTab.CONTROLS,
                onClick = { onSelectTab(BottomTab.CONTROLS) },
                modifier = Modifier.weight(1f)
            )
            BottomTabItem(
                icon = Icons.Rounded.Settings,
                label = s.navSettings,
                selected = activeTab == BottomTab.SETTINGS,
                onClick = { onSelectTab(BottomTab.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalXylorynColors.current
    val fgColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.textSecondary,
        label = "tabColor"
    )
    val pillBg = if (selected) {
        colors.accent.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
    } else {
        Color.Transparent
    }

    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(pillBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            color = fgColor,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
