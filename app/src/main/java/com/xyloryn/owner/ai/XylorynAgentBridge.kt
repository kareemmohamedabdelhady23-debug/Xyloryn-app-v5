package com.xyloryn.owner.ai

import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.KnowledgeEntry
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.VehicleStatusData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

enum class AgentAction {
    LOCK,
    UNLOCK,
    LIGHTS_ON,
    LIGHTS_OFF,
    CLIMATE_ON,
    CLIMATE_OFF
}

data class AgentResponse(
    val replyText: String,
    val actions: List<AgentAction> = emptyList(),
    val actionLabel: String? = null
)

object XylorynAgentBridge {

    suspend fun askAgent(
        query: String,
        language: AppLanguage,
        ownerName: String,
        status: VehicleStatusData,
        notifications: List<OwnerNotification>,
        relevantKnowledge: List<KnowledgeEntry>,
        geminiApiKey: String
    ): AgentResponse {
        val cleanKey = geminiApiKey.trim()
        if (cleanKey.isNotEmpty()) {
            val (cloudResult, errorMsg) = callGeminiAgent(
                apiKey = cleanKey,
                query = query,
                language = language,
                ownerName = ownerName,
                status = status,
                notifications = notifications,
                relevantKnowledge = relevantKnowledge
            )
            if (cloudResult != null) return cloudResult

            val fallback = runLocalKnowledgeAgent(
                query = query,
                language = language,
                status = status,
                notifications = notifications,
                relevantKnowledge = relevantKnowledge
            )
            val errNote = if (language == AppLanguage.AR) {
                "\n\n(ملاحظة: تعذر الاتصال بـ Gemini API: ${errorMsg ?: "تحقق من المفتاح أو الإنترنت"} — تم الرد من قاعدة المعرفة المحلية)."
            } else {
                "\n\n(Note: Gemini API unavailable: ${errorMsg ?: "check key/network"} — answered from Local Knowledge DB)."
            }
            return fallback.copy(replyText = fallback.replyText + errNote)
        }

        return runLocalKnowledgeAgent(
            query = query,
            language = language,
            status = status,
            notifications = notifications,
            relevantKnowledge = relevantKnowledge
        )
    }

    private suspend fun callGeminiAgent(
        apiKey: String,
        query: String,
        language: AppLanguage,
        ownerName: String,
        status: VehicleStatusData,
        notifications: List<OwnerNotification>,
        relevantKnowledge: List<KnowledgeEntry>
    ): Pair<AgentResponse?, String?> = withContext(Dispatchers.IO) {
        val kbText = if (relevantKnowledge.isEmpty()) {
            "No records found."
        } else {
            relevantKnowledge.joinToString("\n") {
                "- [${it.category}] ${it.title}: ${it.content}"
            }
        }

        val systemPrompt = """
            You are XYLORYN AI, the intelligent owner agent for XYLORYN SUPER EDITION SP (Demo/Simulation mode).
            Reply in the user's language (${language.nativeLabel} / code=${language.code}), concisely and helpfully.
            Owner: $ownerName | Demo VIN: XYL-SP-2026-0001
            Live Vehicle State:
            - Doors: ${if (status.doorsLocked) "LOCKED" else "UNLOCKED"}
            - Headlights/DRL/Taillights: ${if (status.headlightsOn) "ON" else "OFF"}
            - Climate: ${if (status.climateActive) "ON (${status.climateTempC}°C)" else "OFF"}
            - Fuel: ${status.fuelPercent}% (${status.rangeKm} km) | Battery: ${status.batteryPercent}% (${status.batteryVoltage})
            - Active Notifications: ${notifications.size}

            Knowledge Database Context:
            $kbText

            Agent Control Tags:
            If the user explicitly asks to lock/unlock doors, turn lights on/off, or turn climate/AC on/off, include ONE or more exact tags at the very end of your reply:
            [ACTION:LOCK], [ACTION:UNLOCK], [ACTION:LIGHTS_ON], [ACTION:LIGHTS_OFF], [ACTION:CLIMATE_ON], [ACTION:CLIMATE_OFF]
            Only include an action tag when the user actually requests that vehicle control.
        """.trimIndent()

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt))
                )
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", query))
                    )
                )
            )
        }

        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val initialModels = listOf(
            "gemini-3.5-flash-lite",
            "gemini-4-hydrogen",
            "gemini-3.8-flash",
            "gemini-3.6-flash",
            "gemini-2.5-flash"
        )
        var lastError: String? = null

        fun tryModel(modelId: String): AgentResponse? {
            return runCatching {
                val cleanModel = modelId.removePrefix("models/")
                val endpoint =
                    "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$encodedKey"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10000
                    readTimeout = 15000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
                conn.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val errBody = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    conn.disconnect()
                    lastError = "HTTP $code" + if (errBody.isNotBlank()) " (${errBody.take(100)})" else ""
                    null
                } else {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    conn.disconnect()
                    val root = JSONObject(body)
                    val rawText = root
                        .optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")
                        ?.trim()
                        .orEmpty()
                    if (rawText.isEmpty()) null else parseActionTags(rawText, language)
                }
            }.getOrElse {
                lastError = it.message
                null
            }
        }

        for (model in initialModels) {
            val result = tryModel(model)
            if (result != null) return@withContext result to null
        }

        // Auto-discover active generateContent models on this API key if hardcoded names returned 404
        val discovered = discoverGenerateContentModels(encodedKey).filterNot { it in initialModels }
        for (model in discovered.take(5)) {
            val result = tryModel(model)
            if (result != null) return@withContext result to null
        }

        null to lastError
    }


    private fun discoverGenerateContentModels(encodedKey: String): List<String> {
        return runCatching {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val arr = JSONObject(body).optJSONArray("models") ?: return emptyList()
            val candidates = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").removePrefix("models/")
                val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (j in 0 until methods.length()) {
                    if (methods.optString(j) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                val lower = name.lowercase()
                val isTextChat = lower.contains("gemini") &&
                    !lower.contains("image") &&
                    !lower.contains("tts") &&
                    !lower.contains("embedding") &&
                    !lower.contains("live") &&
                    !lower.contains("robotics")
                if (supportsGenerate && isTextChat) {
                    candidates.add(name)
                }
            }
            candidates.sortedByDescending {
                when {
                    it.contains("flash") -> 3
                    it.contains("hydrogen") -> 2
                    else -> 1
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseActionTags(rawText: String, language: AppLanguage): AgentResponse {
        val actions = mutableListOf<AgentAction>()
        var cleaned = rawText
        val tagMap = mapOf(
            "[ACTION:LOCK]" to AgentAction.LOCK,
            "[ACTION:UNLOCK]" to AgentAction.UNLOCK,
            "[ACTION:LIGHTS_ON]" to AgentAction.LIGHTS_ON,
            "[ACTION:LIGHTS_OFF]" to AgentAction.LIGHTS_OFF,
            "[ACTION:CLIMATE_ON]" to AgentAction.CLIMATE_ON,
            "[ACTION:CLIMATE_OFF]" to AgentAction.CLIMATE_OFF
        )
        tagMap.forEach { (tag, action) ->
            if (cleaned.contains(tag)) {
                actions.add(action)
                cleaned = cleaned.replace(tag, "")
            }
        }
        return AgentResponse(
            replyText = cleaned.trim(),
            actions = actions,
            actionLabel = formatActionLabel(actions, language)
        )
    }

    private fun normalizeArabic(input: String): String {
        return input.lowercase()
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
    }

    private fun runLocalKnowledgeAgent(
        query: String,
        language: AppLanguage,
        status: VehicleStatusData,
        notifications: List<OwnerNotification>,
        relevantKnowledge: List<KnowledgeEntry>
    ): AgentResponse {
        val q = normalizeArabic(query.trim())

        // 1. Direct agent control commands
        val actions = mutableListOf<AgentAction>()
        when {
            q.contains("lock") || q.contains("اقفل العربيه") || q.contains("اقفل السياره") || q.contains("قفل الابواب") -> actions.add(AgentAction.LOCK)
            q.contains("unlock") || q.contains("افتح الابواب") || q.contains("افتح العربيه") || q.contains("افتح السياره") -> actions.add(AgentAction.UNLOCK)
        }
        when {
            q.contains("lights off") || q.contains("turn off light") || q.contains("اطفي النور") || q.contains("اقفل النور") -> actions.add(AgentAction.LIGHTS_OFF)
            q.contains("lights on") || q.contains("turn on light") || q.contains("شغل النور") || q.contains("ولع النور") || q.contains("افتح النور") -> actions.add(AgentAction.LIGHTS_ON)
        }
        when {
            q.contains("climate off") || q.contains("ac off") || q.contains("اطفي التكييف") || q.contains("اقفل التكييف") -> actions.add(AgentAction.CLIMATE_OFF)
            q.contains("climate") || q.contains("ac on") || q.contains("شغل التكييف") || q.contains("التكييف") -> actions.add(AgentAction.CLIMATE_ON)
        }

        if (actions.isNotEmpty()) {
            val label = formatActionLabel(actions, language)
            val reply = if (language == AppLanguage.AR) {
                "تم تنفيذ الأمر: $label (وضع العرض التجريبي)."
            } else {
                "Executed vehicle command: $label (Demo mode)."
            }
            return AgentResponse(replyText = reply, actions = actions, actionLabel = label)
        }

        // 1.5 Greeting handler
        val isGreeting = q in listOf("hello", "hi", "hey", "hola", "bonjour", "hallo", "اهلا", "مرحبا", "السلام عليكم", "ازيك", "هلو") ||
            q.startsWith("hello ") || q.startsWith("hi ") || q.startsWith("السلام عليكم")
        if (isGreeting) {
            val greetReply = if (language == AppLanguage.AR) {
                "أهلاً بيك! أنا مساعد XYLORYN AI. اسألني عن سيارة XYLORYN SUPER EDITION SP، أو اطلب مني قفل السيارة أو تشغيل الإضاءة أو التكييف."
            } else {
                "Hello! I'm XYLORYN AI. Ask me anything about XYLORYN SUPER EDITION SP, or command me to lock/unlock the car, control lights, or toggle climate."
            }
            return AgentResponse(replyText = greetReply)
        }

        // 2. Live telemetry / status query
        val isStatusQuery = q.contains("حاله") || q.contains("بطاريه") || q.contains("وقود") || q.contains("بنزين") ||
            q.contains("status") || q.contains("fuel") || q.contains("battery") || q.contains("range")
        if (isStatusQuery) {
            val statusReply = if (language == AppLanguage.AR) {
                "حالة XYLORYN SUPER EDITION SP الحالية (Demo):\n" +
                    "• الأبواب: ${if (status.doorsLocked) "مقفولة" else "مفتوحة"}\n" +
                    "• الإضاءة: ${if (status.headlightsOn) "تعمل" else "مطفأة"}\n" +
                    "• الوقود: ${status.fuelPercent}% (مدى ${status.rangeKm} كم)\n" +
                    "• البطارية: ${status.batteryPercent}% (${status.batteryVoltage})\n" +
                    "• الإشعارات النشطة: ${notifications.size}"
            } else {
                "Current XYLORYN SUPER EDITION SP Status (Demo):\n" +
                    "• Doors: ${if (status.doorsLocked) "Locked" else "Unlocked"}\n" +
                    "• Lights: ${if (status.headlightsOn) "ON" else "OFF"}\n" +
                    "• Fuel: ${status.fuelPercent}% (${status.rangeKm} km range)\n" +
                    "• Battery: ${status.batteryPercent}% (${status.batteryVoltage})\n" +
                    "• Active Notifications: ${notifications.size}"
            }
            return AgentResponse(replyText = statusReply)
        }

        // 3. Return top matching Knowledge DB records directly
        if (relevantKnowledge.isNotEmpty()) {
            val topEntries = relevantKnowledge.take(2)
            val header = if (language == AppLanguage.AR) {
                "من قاعدة معرفة XYLORYN:"
            } else {
                "From XYLORYN Knowledge DB:"
            }
            val body = topEntries.joinToString("\n\n") { "• ${it.title}\n${it.content}" }
            return AgentResponse(replyText = "$header\n\n$body")
        }

        val fallback = if (language == AppLanguage.AR) {
            "أنا وكيل XYLORYN AI المحلي. اسألني عن أي جزء في مشروع XYLORYN، أو اطلب قفل السيارة / تشغيل الإضاءة، أو أضف Gemini API Key في الإعدادات للذكاء الكامل."
        } else {
            "I am the XYLORYN AI Agent. Ask about any part of the XYLORYN project, command vehicle controls, or add a Gemini API Key in Settings for full generative AI."
        }
        return AgentResponse(replyText = fallback)
    }

    private fun formatActionLabel(actions: List<AgentAction>, language: AppLanguage): String? {
        if (actions.isEmpty()) return null
        return actions.joinToString(" • ") { action ->
            when (action) {
                AgentAction.LOCK -> if (language == AppLanguage.AR) "تم قفل السيارة" else "Locked Vehicle"
                AgentAction.UNLOCK -> if (language == AppLanguage.AR) "تم فتح القفل" else "Unlocked Vehicle"
                AgentAction.LIGHTS_ON -> if (language == AppLanguage.AR) "تم تشغيل الإضاءة" else "Lights ON"
                AgentAction.LIGHTS_OFF -> if (language == AppLanguage.AR) "تم إطفاء الإضاءة" else "Lights OFF"
                AgentAction.CLIMATE_ON -> if (language == AppLanguage.AR) "تم تشغيل التكييف" else "Climate ON"
                AgentAction.CLIMATE_OFF -> if (language == AppLanguage.AR) "تم إطفاء التكييف" else "Climate OFF"
            }
        }
    }
}
