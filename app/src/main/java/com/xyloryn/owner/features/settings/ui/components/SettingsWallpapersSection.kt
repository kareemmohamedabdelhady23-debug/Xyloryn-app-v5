package com.xyloryn.owner.features.settings.ui.components

import android.app.WallpaperManager
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.model.RemoteWallpaper
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun SettingsWallpapersSection(
    isAr: Boolean,
    appWallpaperKey: String,
    remoteWallpapers: List<RemoteWallpaper>,
    onSelectAppWallpaper: (String) -> Unit,
    onSyncRemoteWallpapers: () -> Unit
) {
    val colors = LocalXylorynColors.current
    val context = LocalContext.current

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "XYLORYN Wallpapers",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidGlassPill(onClick = onSyncRemoteWallpapers) {
                        Text(
                            text = if (isAr) "تحديث المسؤول" else "Sync Admin",
                            color = colors.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (appWallpaperKey != "none") {
                        LiquidGlassPill(onClick = { onSelectAppWallpaper("none") }) {
                            Text(
                                text = if (isAr) "افتراضي" else "Reset",
                                color = colors.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            val wallpapers = listOf(
                Triple("wp_xyloryn_mountain", if (isAr) "XYLORYN • طريق الجبال" else "XYLORYN • Alpine Pass", R.drawable.wp_xyloryn_mountain),
                Triple("wp_xyloryn_coastal", if (isAr) "XYLORYN • طريق الساحل" else "XYLORYN • Coastal Cliff", R.drawable.wp_xyloryn_coastal),
                Triple("wp_xyloryn_forest", if (isAr) "XYLORYN • الغابة الخضراء" else "XYLORYN • Emerald Forest", R.drawable.wp_xyloryn_forest),
                Triple("wp_xyloryn_valley", if (isAr) "XYLORYN • الوادي المفتوح" else "XYLORYN • Open Valley", R.drawable.wp_xyloryn_valley),
                Triple("top_transparent", if (isAr) "سقف شفاف" else "Transparent Top", R.drawable.car_top_transparent),
                Triple("front", if (isAr) "الواجهة الأمامية" else "Front Hyper", R.drawable.car_front),
                Triple("angle1", if (isAr) "زاوية ٤٥°" else "Studio 45°", R.drawable.car_angle_45_1),
                Triple("angle3", if (isAr) "سباق ليلي" else "Night Track", R.drawable.car_angle_45_3),
                Triple("side", if (isAr) "الجانب الانسيابي" else "Aero Side", R.drawable.car_side_1),
                Triple("rear", if (isAr) "الخلفية الحمراء" else "Rear Wing", R.drawable.car_rear)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                wallpapers.forEach { (key, title, resId) ->
                    val selected = appWallpaperKey == key
                    Column(
                        modifier = Modifier
                            .width(136.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.glassSurface)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) colors.accent else colors.glassBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Text(
                            text = title,
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        LiquidGlassPill(
                            selected = selected,
                            onClick = { onSelectAppWallpaper(key) }
                        ) {
                            Text(
                                text = if (selected) (if (isAr) "مفعّلة ✓" else "Active ✓")
                                else (if (isAr) "خلفية التطبيق" else "App BG"),
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LiquidGlassPill(
                            onClick = {
                                val ok = runCatching {
                                    WallpaperManager.getInstance(context).setResource(resId)
                                    true
                                }.getOrDefault(false)
                                Toast.makeText(
                                    context,
                                    if (ok) (if (isAr) "تم تعيين خلفية الموبايل ✓" else "Phone wallpaper set ✓")
                                    else (if (isAr) "تعذر تعيين الخلفية" else "Could not set wallpaper"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        ) {
                            Text(
                                text = if (isAr) "خلفية الموبايل" else "Set Phone",
                                color = colors.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                remoteWallpapers.forEach { wp ->
                    val bmp = remember(wp.localPath) {
                        runCatching { BitmapFactory.decodeFile(wp.localPath) }.getOrNull()
                    }
                    if (bmp != null) {
                        val rKey = "remote_${wp.id}"
                        val selected = appWallpaperKey == rKey
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.glassSurface)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.accent else colors.glassBorder,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = wp.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Text(
                                text = wp.title,
                                color = colors.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            LiquidGlassPill(
                                selected = selected,
                                onClick = { onSelectAppWallpaper(rKey) }
                            ) {
                                Text(
                                    text = if (selected) (if (isAr) "مفعّلة ✓" else "Active ✓")
                                    else (if (isAr) "خلفية التطبيق" else "App BG"),
                                    color = if (selected) colors.accent else colors.textPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            LiquidGlassPill(
                                onClick = {
                                    val ok = runCatching {
                                        WallpaperManager.getInstance(context).setBitmap(bmp)
                                        true
                                    }.getOrDefault(false)
                                    Toast.makeText(
                                        context,
                                        if (ok) (if (isAr) "تم تعيين خلفية الموبايل ✓" else "Phone wallpaper set ✓")
                                        else (if (isAr) "تعذر تعيين الخلفية" else "Could not set wallpaper"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Text(
                                    text = if (isAr) "خلفية الموبايل" else "Set Phone",
                                    color = colors.accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
