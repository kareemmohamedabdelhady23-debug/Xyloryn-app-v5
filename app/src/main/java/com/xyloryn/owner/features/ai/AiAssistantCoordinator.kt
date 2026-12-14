package com.xyloryn.owner.features.ai

import com.xyloryn.owner.ai.AgentAction
import com.xyloryn.owner.ai.XylorynAgentBridge
import com.xyloryn.owner.ai.XylorynKnowledgeDb
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.BottomTab
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.viewmodel.OwnerUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AiAssistantCoordinator(
    private val knowledgeDb: XylorynKnowledgeDb,
    private val uiState: MutableStateFlow<OwnerUiState>,
    private val scope: CoroutineScope,
    private val nowTime: () -> String,
    private val sendRemote: (String, Boolean?, Int?, Int?, String?, String?) -> Unit,
    private val syncWidget: (VehicleStatusData) -> Unit
) {
    fun addKnowledgeEntry(title: String, category: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        knowledgeDb.insertEntry(title, category, content)
        uiState.update { it.copy(knowledgeEntries = knowledgeDb.getAllEntries()) }
    }

    fun deleteKnowledgeEntry(id: Long) {
        knowledgeDb.deleteEntry(id)
        uiState.update { it.copy(knowledgeEntries = knowledgeDb.getAllEntries()) }
    }

    fun askProactiveMechanic() {
        uiState.update { it.copy(activeTab = BottomTab.AI) }
        val query = if (uiState.value.language == AppLanguage.AR) {
            "افحص حالة لمبة Check Engine وجدول الصيانة القادم"
        } else {
            "Diagnose the Check Engine status and upcoming service schedule"
        }
        sendAiMessage(query)
    }

    fun sendAiMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = uiState.value
        val userMsg = AiMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            timestampLabel = nowTime()
        )
        uiState.update {
            it.copy(
                aiMessages = it.aiMessages + userMsg,
                isAiThinking = true
            )
        }

        scope.launch {
            val relevant = knowledgeDb.searchRelevant(trimmed)
            val response = XylorynAgentBridge.askAgent(
                query = trimmed,
                language = current.language,
                ownerName = current.ownerName,
                status = uiState.value.vehicleStatus,
                notifications = uiState.value.notifications,
                relevantKnowledge = relevant,
                geminiApiKey = uiState.value.geminiApiKey
            )
            if (response.actions.isNotEmpty()) {
                applyAgentActions(response.actions)
            }
            val aiMsg = AiMessage(
                id = "a_${System.currentTimeMillis() + 1}",
                isUser = false,
                text = response.replyText,
                timestampLabel = nowTime(),
                actionLabel = response.actionLabel
            )
            uiState.update {
                it.copy(
                    aiMessages = it.aiMessages + aiMsg,
                    isAiThinking = false
                )
            }
        }
    }

    private fun applyAgentActions(actions: List<AgentAction>) {
        var updated = uiState.value.vehicleStatus
        actions.forEach { action ->
            updated = when (action) {
                AgentAction.LOCK -> {
                    sendRemote("LOCK", null, null, null, null, null)
                    updated.copy(doorsLocked = true, windowsSealed = true)
                }
                AgentAction.UNLOCK -> {
                    sendRemote("UNLOCK", null, null, null, null, null)
                    updated.copy(doorsLocked = false)
                }
                AgentAction.LIGHTS_ON -> {
                    sendRemote("LIGHTS_ON", null, null, null, null, null)
                    updated.copy(headlightsOn = true, drlOn = true, taillightsOn = true, ambientOn = true)
                }
                AgentAction.LIGHTS_OFF -> {
                    sendRemote("LIGHTS_OFF", null, null, null, null, null)
                    updated.copy(headlightsOn = false, drlOn = false, taillightsOn = false, ambientOn = false)
                }
                AgentAction.CLIMATE_ON -> {
                    sendRemote("CLIMATE", true, updated.climateTempC, null, null, null)
                    updated.copy(climateActive = true)
                }
                AgentAction.CLIMATE_OFF -> {
                    sendRemote("CLIMATE", false, updated.climateTempC, null, null, null)
                    updated.copy(climateActive = false)
                }
            }
        }
        uiState.update { it.copy(vehicleStatus = updated) }
        syncWidget(updated)
    }
}
