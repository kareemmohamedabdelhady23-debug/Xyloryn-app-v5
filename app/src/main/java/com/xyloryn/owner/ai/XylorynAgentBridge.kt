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
            val cloudResult = callGeminiAgent(
                apiKey = cleanKey,
                query = query,
                language = language,
                ownerName = ownerName,
                status = status,
                notifications = notifications,
                relevantKnowledge = relevantKnowledge
            )
            if (cloudResult != null) return cloudResult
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
    ): AgentResponse? = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            val kbText = if (relevantKnowledge.isEmpty()) {
                "No custom records found."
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

            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return@withContext null
            }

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

            if (rawText.isEmpty()) return@withContext null

            parseActionTags(rawText, language)
        }.getOrNull()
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

    private fun runLocalKnowledgeAgent(
        query: String,
        language: AppLanguage,
        status: VehicleStatusData,
        notifications: List<OwnerNotification>,
        relevantKnowledge: List<KnowledgeEntry>
    ): AgentResponse {
        val q = query.trim().lowercase()

        // 1. Check for direct agent control commands
        val actions = mutableListOf<AgentAction>()
        when {
            q.contains("lock") || q.contains("اقفل") || q.contains("قفل") -> actions.add(AgentAction.LOCK)
            q.contains("unlock") || q.contains("افتح الابواب") || q.contains("افتح الأبواب") || q.contains("افتح العربيه") || q.contains("افتح العربية") -> actions.add(AgentAction.UNLOCK)
        }
        when {
            q.contains("lights off") || q.contains("turn off light") || q.contains("اطفي النور") || q.contains("اقفل النور") || q.contains("إطفاء الإضاءة") -> actions.add(AgentAction.LIGHTS_OFF)
            q.contains("lights on") || q.contains("turn on light") || q.contains("شغل النور") || q.contains("ولع النور") || q.contains("افتح النور") || q.contains("تشغيل الإضاءة") -> actions.add(AgentAction.LIGHTS_ON)
        }
        when {
            q.contains("climate off") || q.contains("ac off") || q.contains("اطفي التكييف") || q.contains("اقفل التكييف") -> actions.add(AgentAction.CLIMATE_OFF)
            q.contains("climate") || q.contains("ac") || q.contains("تكييف") || q.contains("مكيف") -> actions.add(AgentAction.CLIMATE_ON)
        }

        if (actions.isNotEmpty()) {
            val label = formatActionLabel(actions, language)
            val reply = if (language == AppLanguage.AR) {
                "تم تنفيذ الأمر بنجاح: $label (وضع العرض التجريبي)."
            } else {
                "Executed vehicle command: $label (Demo mode)."
            }
            return AgentResponse(replyText = reply, actions = actions, actionLabel = label)
        }

        // 2. Check for custom/matching Knowledge DB entry
        val bestMatch = relevantKnowledge.firstOrNull { !it.isBuiltIn } ?: relevantKnowledge.firstOrNull()
        if (bestMatch != null && !bestMatch.isBuiltIn) {
            val prefix = if (language == AppLanguage.AR) "من قاعدة بيانات XYLORYN" else "From XYLORYN Knowledge DB"
            return AgentResponse(
                replyText = "$prefix (${bestMatch.title}):\n${bestMatch.content}"
            )
        }

        // 3. Built-in localized status & knowledge fallback
        val isSpecs = q.contains("spec") || q.contains("engine") || q.contains("rotary") || q.contains("مواصفات") || q.contains("محرك") || q.contains("规格") || q.contains("moteur") || q.contains("motor")
        val isNav = q.contains("nav") || q.contains("tab") || q.contains("page") || q.contains("تنقل") || q.contains("صفح") || q.contains("导航") || q.contains("aller") || q.contains("menü")
        val isNotif = q.contains("notif") || q.contains("alert") || q.contains("warn") || q.contains("تنبيه") || q.contains("إشعار") || q.contains("رسا") || q.contains("通知") || q.contains("alerte") || q.contains("meldung")
        val isLighting = q.contains("light") || q.contains("door") || q.contains("إضاءة") || q.contains("أبواب") || q.contains("نور") || q.contains("灯光") || q.contains("feu") || q.contains("licht")

        val text = when (language) {
            AppLanguage.AR -> when {
                isSpecs -> "مواصفات XYLORYN SUPER EDITION SP (عرض تجريبي): محرك دوار ثلاثي الدوار (3-Rotor Wankel)، هيكل أحادي من ألياف الكربون، فرامل كربون-سيراميك. الوقود الحالي ${status.fuelPercent}% (${status.rangeKm} كم) والبطارية ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "يمكنك التنقل عبر الشريط السفلي بين 5 أقسام: الرئيسية (فيديو و9 صور)، المركبة، XYLORYN AI (مع قاعدة المعرفة)، التحكم، والإعدادات."
                isNotif -> if (notifications.isEmpty()) "لا توجد إشعارات نشطة حالياً." else "لديك ${notifications.size} إشعار(ات) نشطة في تبويب التحكم."
                isLighting -> "الإضاءة الحالية: ${if (status.headlightsOn) "تعمل" else "مطفأة"}. يمكنك قول \"شغل النور\" أو \"اقفل العربية\" وسأنفذ الأمر فوراً."
                else -> {
                    val topKb = relevantKnowledge.firstOrNull()
                    if (topKb != null) {
                        "مساعد XYLORYN AI (قاعدة المعرفة المحلية):\n• ${topKb.title}: ${topKb.content}\n\nتقدر كمان تكتبلي أوامر زي \"اقفل العربية\" أو تضيف معلومات جديدة في Knowledge DB أو تضيف Gemini API Key في الإعدادات."
                    } else {
                        "أنا وكيل XYLORYN AI المحلي. اسألني عن السيارة، أضف معلوماتك في قاعدة البيانات، أو اطلب مني قفل السيارة أو تشغيل الإضاءة."
                    }
                }
            }
            else -> when {
                isSpecs -> "XYLORYN SUPER EDITION SP (Demo): Mid-mounted 3-rotor Wankel rotary powertrain, Obsidian carbon monocoque, carbon-ceramic brakes. Fuel ${status.fuelPercent}% (${status.rangeKm} km range), Battery ${status.batteryPercent}% (${status.batteryVoltage})."
                isNav -> "The Liquid Glass bottom bar has 5 sections: Home (Video & 9-Photo Showroom), Vehicle, XYLORYN AI (with Knowledge DB), Controls, and Settings."
                isNotif -> if (notifications.isEmpty()) "No active notifications right now." else "You have ${notifications.size} active notification(s) in Controls."
                isLighting -> "Lights are currently ${if (status.headlightsOn) "ON" else "OFF"}. You can ask me to \"turn lights on/off\" or \"lock the car\" directly."
                else -> {
                    val topKb = relevantKnowledge.firstOrNull()
                    if (topKb != null) {
                        "XYLORYN AI Agent (Local Knowledge DB):\n• ${topKb.title}: ${topKb.content}\n\nTip: You can command me (e.g. \"Lock car\", \"Turn lights off\"), add custom entries in Knowledge DB, or add a Gemini API Key in Settings."
                    } else {
                        "I am the XYLORYN AI Agent. Ask about specs, add custom entries to Knowledge DB, or command me to lock/unlock the car."
                    }
                }
            }
        }
        return AgentResponse(replyText = text)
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
