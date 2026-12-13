package com.xyloryn.owner.ui.components

import android.content.Intent
import android.nfc.NfcAdapter
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xyloryn.owner.model.AppLanguage
import kotlin.math.cos
import kotlin.math.sin

private val GoldLight = Color(0xFFF6D365)
private val GoldMid = Color(0xFFD4AF37)
private val GoldDim = Color(0xFFA67C00)

@Composable
fun XylorynPayOverlay(
    ownerName: String,
    points: Int,
    language: AppLanguage,
    onSimulateServicePoints: () -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = language == AppLanguage.AR
    val context = LocalContext.current
    val nfcAdapter = remember { runCatching { NfcAdapter.getDefaultAdapter(context) }.getOrNull() }
    val hasNfcHardware = nfcAdapter != null
    val isNfcEnabled = nfcAdapter?.isEnabled == true
    var showFullQr by remember { mutableStateOf(false) }
    var nfcTapTriggered by remember { mutableStateOf(false) }

    val qrPayload = remember(ownerName, points) {
        "XYLORYN://PAY?ID=2026-0001&OWN=${ownerName.take(10)}&PTS=$points"
    }

    val infinite = rememberInfiniteTransition(label = "payBg")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val shimmer by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val nfcPulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nfcPulse"
    )

    if (showFullQr) {
        AlertDialog(
            onDismissRequest = { showFullQr = false },
            containerColor = Color(0xFF0E1118),
            title = {
                Text(
                    text = if (isAr) "رمز QR للبطاقة السوداء" else "Black Card Dealer QR",
                    color = GoldLight,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    XylorynQrCodeView(
                        payload = qrPayload,
                        moduleColor = Color(0xFF0A0C12),
                        backgroundColor = GoldLight,
                        modifier = Modifier.size(210.dp)
                    )
                    Text(
                        text = qrPayload,
                        color = Color(0xFF94A3B8),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullQr = false }) {
                    Text(if (isAr) "إغلاق" else "Close", color = GoldLight)
                }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040508)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val c1 = Offset(w * (0.5f + 0.28f * cos(phase)), h * (0.42f + 0.14f * sin(phase)))
                val c2 = Offset(w * (0.5f - 0.25f * cos(phase)), h * (0.58f - 0.14f * sin(phase)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GoldMid.copy(alpha = 0.30f), Color.Transparent),
                        center = c1,
                        radius = w * 0.65f
                    ),
                    center = c1,
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD91E2A).copy(alpha = 0.22f), Color.Transparent),
                        center = c2,
                        radius = w * 0.55f
                    ),
                    center = c2,
                    radius = w * 0.55f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "XYLORYN BLACK CARD",
                            color = GoldLight,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = if (isNfcEnabled) "NFC READY • QR ACTIVE" else if (hasNfcHardware) "NFC OFF • QR ACTIVE" else "QR ACTIVE",
                            color = if (isNfcEnabled) Color(0xFF22C55E) else GoldMid,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = GoldLight
                        )
                    }
                }

                // Luxury Obsidian Black Card with NFC & Real Scannable QR
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF0A0C12),
                    border = BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(colors = listOf(GoldDim, GoldLight, GoldDim))
                    ),
                    shadowElevation = 24.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF07090E), Color(0xFF151924), Color(0xFF090B10))
                                )
                            )
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color.Transparent, GoldLight.copy(alpha = 0.09f), Color.Transparent),
                                    start = Offset(shimmer * 600f, 0f),
                                    end = Offset(shimmer * 600f + 320f, 420f)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "XYLORYN",
                                        color = GoldLight,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 3.sp
                                    )
                                    Text(
                                        text = if (isAr) "البطاقة السوداء • NFC & QR" else "BLACK EDITION • NFC & QR",
                                        color = GoldMid,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Contactless,
                                        contentDescription = "NFC",
                                        tint = if (isNfcEnabled || nfcTapTriggered) Color(0xFF22C55E) else GoldLight,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .scale(if (isNfcEnabled || nfcTapTriggered) nfcPulse else 1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GoldMid.copy(alpha = 0.16f))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.WorkspacePremium,
                                                contentDescription = null,
                                                tint = GoldLight,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isAr) "خصم 7%" else "7% OFF",
                                                color = GoldLight,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isAr) "رصيد النقاط" else "LOYALTY POINTS",
                                        color = GoldDim,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "$points PTS",
                                        color = GoldLight,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (nfcTapTriggered) {
                                            if (isAr) "تم إرسال إشارة NFC بنجاح ✓" else "NFC Pass Transmitted ✓"
                                        } else {
                                            if (isAr) "اضغط على الـ QR للتكبير" else "Tap QR to enlarge"
                                        },
                                        color = if (nfcTapTriggered) Color(0xFF22C55E) else Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }

                                XylorynQrCodeView(
                                    payload = qrPayload,
                                    moduleColor = Color(0xFF0A0C12),
                                    backgroundColor = GoldLight,
                                    modifier = Modifier
                                        .size(74.dp)
                                        .clickable { showFullQr = true }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = if (isAr) "اسم المالك" else "OWNER",
                                        color = GoldDim,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = ownerName.uppercase(),
                                        color = GoldLight,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "MEMBER ID",
                                        color = GoldDim,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "XYL-PAY-2026-0001",
                                        color = GoldMid,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // NFC & QR Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (hasNfcHardware && !isNfcEnabled) {
                                runCatching { context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS)) }
                            } else {
                                nfcTapTriggered = true
                            }
                        },
                        border = BorderStroke(1.dp, GoldMid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contactless,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                hasNfcHardware && !isNfcEnabled -> if (isAr) "تفعيل NFC" else "Enable NFC"
                                isAr -> "تمرير NFC"
                                else -> "NFC Tap"
                            },
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showFullQr = true },
                        border = BorderStroke(1.dp, GoldMid),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "عرض QR" else "Show QR",
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onSimulateServicePoints,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldMid,
                        contentColor = Color(0xFF0A0C12)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "تجربة تجميع نقاط الصيانة (+250 نقطة)" else "Simulate Service Points (+250 PTS)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
