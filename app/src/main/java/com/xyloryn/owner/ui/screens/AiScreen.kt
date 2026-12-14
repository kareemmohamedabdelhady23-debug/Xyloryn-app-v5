package com.xyloryn.owner.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.ui.theme.LiquidGlassCard
import com.xyloryn.owner.ui.theme.LiquidGlassPill
import com.xyloryn.owner.ui.theme.LocalXylorynColors

@Composable
fun AiScreen(
    language: AppLanguage,
    messages: List<AiMessage>,
    isThinking: Boolean,
    hasCloudKey: Boolean,
    knowledgeEntries: List<KnowledgeEntry>,
    onSendMessage: (String) -> Unit,
    onAddKnowledge: (String, String, String) -> Unit,
    onDeleteKnowledge: (Long) -> Unit,
    contentPadding: PaddingValues
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    var inputText by remember { mutableStateOf("") }
    var showDbDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isAr = language == AppLanguage.AR

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty() && !isThinking) {
                onSendMessage(spoken)
            }
        }
    }

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    if (showDbDialog) {
        KnowledgeDbDialog(
            isAr = isAr,
            entries = knowledgeEntries,
            onAdd = onAddKnowledge,
            onDelete = onDeleteKnowledge,
            onDismiss = { showDbDialog = false }
        )
    }

    val density = LocalDensity.current
    val imeBottom = with(density) { WindowInsets.ime.getBottom(this).toDp() }
    val bottomPad = maxOf(contentPadding.calculateBottomPadding(), imeBottom)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(bottom = bottomPad)
    ) {
        // Header + Agent Mode & Knowledge DB Pills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = s.aiTitle,
                        color = colors.textPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.aiSubtitle,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPill(selected = hasCloudKey) {
                    Text(
                        text = when {
                            hasCloudKey && isAr -> "Gemini AI Agent • متصل"
                            hasCloudKey -> "Gemini AI Agent • Live"
                            isAr -> "وكيل محلي • قاعدة المعرفة"
                            else -> "Local Agent • Knowledge DB"
                        },
                        color = colors.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                LiquidGlassPill(onClick = { showDbDialog = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isAr) "قاعدة البيانات (${knowledgeEntries.size})" else "Knowledge DB (${knowledgeEntries.size})",
                            color = colors.textPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Quick Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                s.aiQuickSpecs,
                s.aiQuickSystems,
                s.aiQuickNav,
                s.aiQuickNotif
            ).forEach { prompt ->
                LiquidGlassPill(onClick = { onSendMessage(prompt) }) {
                    Text(
                        text = prompt,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    if (msg.isUser) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp))
                                .background(colors.accent)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = msg.text,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = msg.timestampLabel,
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    } else {
                        LiquidGlassCard(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                            contentPadding = 14.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!msg.actionLabel.isNullOrBlank()) {
                                    LiquidGlassPill(selected = true) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bolt,
                                                contentDescription = null,
                                                tint = colors.accent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = msg.actionLabel,
                                                color = colors.accent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = msg.timestampLabel,
                                    color = colors.textSecondary,
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item(key = "ai_thinking") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        LiquidGlassCard(
                            modifier = Modifier.widthIn(max = 240.dp),
                            shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp),
                            contentPadding = 12.dp,
                            highlightAccent = true
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GlowingXThinkingMark(accent = colors.accent)
                                Text(
                                    text = if (isAr) "جاري التفكير…" else "Thinking…",
                                    color = colors.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input Bar with Voice Command Mic + Send
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = s.aiInputHint,
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.glassBorder,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedContainerColor = colors.glassSurface,
                    unfocusedContainerColor = colors.glassSurface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !isThinking) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    }
                )
            )

            val waveTrans = rememberInfiniteTransition(label = "voiceWave")
            val bar1 by waveTrans.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "w1")
            val bar2 by waveTrans.animateFloat(0.9f, 0.25f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "w2")
            val bar3 by waveTrans.animateFloat(0.4f, 0.95f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "w3")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(end = 2.dp)
            ) {
                listOf(bar1, bar2, bar3).forEach { ratio ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height((8f + (if (isThinking) ratio * 14f else ratio * 6f)).dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = if (isThinking) 0.95f else 0.45f))
                    )
                }
            }
            IconButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isAr) "ar-EG" else "en-US")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, if (isAr) "قل أمرك لـ XYLORYN..." else "Speak your XYLORYN command...")
                    }
                    runCatching { voiceLauncher.launch(intent) }
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = colors.glassElevated,
                    contentColor = colors.accent
                ),
                modifier = Modifier.size(46.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice Command",
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = {
                    if (inputText.isNotBlank() && !isThinking) {
                        onSendMessage(inputText)
                        inputText = ""
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = colors.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier.size(46.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = s.aiSend,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun GlowingXThinkingMark(accent: Color) {
    val infinite = rememberInfiniteTransition(label = "xThink")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xPulse"
    )
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "xGlow"
    )

    Box(
        modifier = Modifier
            .size(28.dp)
            .scale(pulse),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = glowAlpha * 0.55f), Color.Transparent),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.65f
                ),
                center = Offset(w / 2f, h / 2f),
                radius = w * 0.65f
            )
            val pad = w * 0.24f
            val strokeW = 5.5f
            val xBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFF6D365), accent, Color.White.copy(alpha = glowAlpha))
            )
            drawLine(
                brush = xBrush,
                start = Offset(pad, pad),
                end = Offset(w - pad, h - pad),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                brush = xBrush,
                start = Offset(w - pad, pad),
                end = Offset(pad, h - pad),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun KnowledgeDbDialog(
    isAr: Boolean,
    entries: List<KnowledgeEntry>,
    onAdd: (String, String, String) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalXylorynColors.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.background,
        title = {
            Text(
                text = if (isAr) "قاعدة معرفة XYLORYN AI" else "XYLORYN AI Knowledge DB",
                color = colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isAr) "العنوان" else "Title", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(if (isAr) "التصنيف (اختياري)" else "Category (optional)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(if (isAr) "المعلومة / البيانات" else "Knowledge Content", fontSize = 12.sp) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onAdd(title, category.ifBlank { "Custom" }, content)
                            title = ""
                            category = ""
                            content = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "إضافة لقاعدة البيانات" else "Add to Knowledge DB", color = Color.White)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = 10.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "[${entry.category}] ${entry.title}",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = entry.content,
                                        color = colors.textPrimary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                                if (!entry.isBuiltIn) {
                                    IconButton(
                                        onClick = { onDelete(entry.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إغلاق" else "Close", color = colors.accent)
            }
        }
    )
}
