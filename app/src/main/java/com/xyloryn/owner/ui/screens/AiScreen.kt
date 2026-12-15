package com.xyloryn.owner.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.i18n.LocalStrings
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.ui.components.XylorynCompanyLogo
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
    contentPadding: PaddingValues,
    ownerName: String = "Kareem"
) {
    val s = LocalStrings.current
    val colors = LocalXylorynColors.current
    val isAr = language == AppLanguage.AR

    var inputText by remember { mutableStateOf("") }
    var showDbDialog by remember { mutableStateOf(false) }
    var voiceMode by remember { mutableStateOf(false) }
    var feedbackState by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty() && !isThinking) {
                voiceMode = false
                onSendMessage(spoken)
            }
        }
    }

    fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isAr) "ar-EG" else "en-US")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isAr) "تحدث مع مساعد XYLORYN AI..." else "Speak to XYLORYN AI..."
            )
        }
        runCatching { voiceLauncher.launch(intent) }
    }

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty() && !voiceMode) {
            listState.scrollToItem(messages.lastIndex)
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

    if (voiceMode) {
        // SECOND SCREEN: Voice Assistant Mode (inspired by right screen of reference)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .padding(bottom = bottomPad)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.glassSurface)
                        .border(1.dp, colors.glassBorder, CircleShape)
                        .clickable { voiceMode = false },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to chat",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "XYLORYN VOICE AI",
                    color = colors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.size(40.dp))
            }

            // Center Robot / AI Companion + Greeting Pill
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(180.dp)) {
                        // Head shell
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF343A46), Color(0xFF1D2129))
                            ),
                            topLeft = Offset(size.width * 0.16f, size.height * 0.08f),
                            size = Size(size.width * 0.68f, size.height * 0.52f),
                            cornerRadius = CornerRadius(64f, 64f)
                        )
                        // Visor
                        drawRoundRect(
                            color = Color(0xFF282E38),
                            topLeft = Offset(size.width * 0.25f, size.height * 0.22f),
                            size = Size(size.width * 0.50f, size.height * 0.24f),
                            cornerRadius = CornerRadius(24f, 24f)
                        )
                        // Happy glowing eyes in light gold
                        drawArc(
                            color = Color(0xFFE6C875),
                            startAngle = 195f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.32f, size.height * 0.30f),
                            size = Size(size.width * 0.12f, size.height * 0.08f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFFE6C875),
                            startAngle = 195f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.56f, size.height * 0.30f),
                            size = Size(size.width * 0.12f, size.height * 0.08f),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                        // Lower floating body
                        drawArc(
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFF343A46), Color(0xFF1D2129))
                            ),
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(size.width * 0.24f, size.height * 0.60f),
                            size = Size(size.width * 0.52f, size.height * 0.34f)
                        )
                    }

                    // Floating "Hey <Owner>" pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.glassElevated)
                            .border(1.dp, colors.accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isAr) "أهلاً $ownerName 👋" else "Hey $ownerName 👋",
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isAr) "مرحباً بعودتك" else "Welcome back",
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAr) "كيف يمكنني مساعدتك اليوم؟" else "How may I help\nyou today",
                        color = colors.textPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )
                }
            }

            // Bottom Voice Orb Bar: Mic | Glowing Orb | Keyboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { launchVoiceInput() }) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Speak",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFF6DFA0), Color(0xFFE6C875), Color(0xFF8C6D23))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                        .clickable { launchVoiceInput() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Tap to speak",
                        tint = Color(0xFF1A1D24),
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(onClick = { voiceMode = false }) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = "Switch to Keyboard",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        return
    }

    // FIRST SCREEN: Clean Chat Mode (inspired by left screen of reference)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(bottom = bottomPad)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                XylorynCompanyLogo(modifier = Modifier.size(38.dp))
                Column {
                    Text(
                        text = "XYLORYN AI",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                        Text(
                            text = if (hasCloudKey) (if (isAr) "متصل" else "Online") else (if (isAr) "محلي" else "Local"),
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.glassSurface)
                        .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                        .clickable { showDbDialog = true }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${knowledgeEntries.size}",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.accent.copy(alpha = 0.16f))
                        .border(1.dp, colors.accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable { voiceMode = true }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice Mode",
                            tint = colors.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isAr) "صوت" else "Voice",
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(messages) { idx, msg ->
                val isUser = msg.isUser
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 290.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isUser) 18.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 18.dp
                                )
                            )
                            .background(if (isUser) colors.accent else colors.glassSurface)
                            .border(
                                1.dp,
                                if (isUser) colors.accent else colors.glassBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg.text,
                            color = if (isUser) Color(0xFF1A1D24) else colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (isUser) FontWeight.SemiBold else FontWeight.Normal,
                            lineHeight = 19.sp
                        )
                    }

                    // Quick feedback pills on latest assistant message (like "Great / Bad")
                    if (!isUser && idx == messages.lastIndex) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (feedbackState == "up") colors.accent.copy(alpha = 0.2f) else colors.glassSurface)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { feedbackState = "up" }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ThumbUp, null, tint = colors.accent, modifier = Modifier.size(12.dp))
                                Text(if (isAr) "ممتاز" else "Great", color = colors.textPrimary, fontSize = 11.sp)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (feedbackState == "down") Color(0x33EF4444) else colors.glassSurface)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable { feedbackState = "down" }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.ThumbDown, null, tint = colors.textSecondary, modifier = Modifier.size(12.dp))
                                Text(if (isAr) "سيء" else "Bad", color = colors.textSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.glassSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (isAr) "جاري التفكير..." else "Thinking...",
                            color = colors.accent,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Bottom Input Bar (+ | Ask anything... | Mic/VoiceMode | Send)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.glassSurface)
                    .border(1.dp, colors.glassBorder, CircleShape)
                    .clickable { showDbDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Knowledge DB", tint = colors.textPrimary, modifier = Modifier.size(20.dp))
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = if (isAr) "اسأل أي شيء..." else "Ask anything",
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
                trailingIcon = {
                    if (inputText.isBlank()) {
                        IconButton(onClick = { voiceMode = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Open Voice Mode",
                                tint = colors.accent
                            )
                        }
                    } else {
                        IconButton(
                            onClick = {
                                val clean = inputText.trim()
                                if (clean.isNotEmpty() && !isThinking) {
                                    inputText = ""
                                    onSendMessage(clean)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = colors.accent
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        val clean = inputText.trim()
                        if (clean.isNotEmpty() && !isThinking) {
                            inputText = ""
                            onSendMessage(clean)
                        }
                    }
                ),
                modifier = Modifier.weight(1f)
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
    var q by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassElevated,
        title = {
            Text(
                text = if (isAr) "قاعدة معرفة XYLORYN" else "XYLORYN Knowledge DB",
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = q,
                    onValueChange = { q = it },
                    label = { Text(if (isAr) "السؤال / الكلمة المفتاحية" else "Keyword / Question") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = a,
                    onValueChange = { a = it },
                    label = { Text(if (isAr) "الإجابة" else "Answer") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (q.isNotBlank() && a.isNotBlank()) {
                            onAdd("custom", q.trim(), a.trim())
                            q = ""
                            a = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isAr) "إضافة" else "Add Entry", color = Color(0xFF1A1D24), fontWeight = FontWeight.Bold)
                }
                entries.take(4).forEach { e ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = e.questionPattern,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDelete(e.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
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
