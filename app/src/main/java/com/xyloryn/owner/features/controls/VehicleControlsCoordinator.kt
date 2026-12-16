package com.xyloryn.owner.features.controls

import android.app.Application
import android.content.SharedPreferences
import com.xyloryn.owner.model.AiMessage
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.NotificationSeverity
import com.xyloryn.owner.model.OwnerNotification
import com.xyloryn.owner.model.TirePosition
import com.xyloryn.owner.model.TireStatus
import com.xyloryn.owner.model.VehicleStatusData
import com.xyloryn.owner.notifications.XylorynMessageSync
import com.xyloryn.owner.viewmodel.OwnerUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray

class VehicleControlsCoordinator(
    private val app: Application,
    private val prefs: SharedPreferences,
    private val uiState: MutableStateFlow<OwnerUiState>,
    private val scope: CoroutineScope,
    private val nowTime: () -> String,
    private val sendRemote: (String, Boolean?, Int?, Int?, String?, String?) -> Unit,
    private val syncWidget: (VehicleStatusData) -> Unit,
    private val appendSecurityLog: (String, Boolean) -> Unit
) {
    private var engineJob: Job? = null

    fun secureVehicleNow() {
        uiState.update { state ->
            val updated = state.vehicleStatus.copy(
                doorsLocked = true,
                trunkOpen = false,
                headlightsOn = false,
                drlOn = false,
                taillightsOn = false,
                ambientOn = false
            )
            syncWidget(updated)
            state.copy(vehicleStatus = updated)
        }
        sendRemote("LOCK", null, null, null, null, null)
        sendRemote("LIGHTS_OFF", null, null, null, null, null)
    }

    fun toggleLock() {
        var nowLocked = true
        uiState.update { state ->
            nowLocked = !state.vehicleStatus.doorsLocked
            val updated = state.vehicleStatus.copy(doorsLocked = nowLocked)
            syncWidget(updated)
            state.copy(vehicleStatus = updated)
        }
        sendRemote(if (nowLocked) "LOCK" else "UNLOCK", null, null, null, null, null)
    }

    fun toggleAllLights() {
        var target = true
        uiState.update { state ->
            val anyOn = state.vehicleStatus.headlightsOn || state.vehicleStatus.taillightsOn
            target = !anyOn
            val updated = state.vehicleStatus.copy(
                headlightsOn = target,
                drlOn = target,
                taillightsOn = target,
                ambientOn = target
            )
            syncWidget(updated)
            state.copy(vehicleStatus = updated)
        }
        sendRemote(if (target) "LIGHTS_ON" else "LIGHTS_OFF", null, null, null, null, null)
    }

    fun setHeadlights(on: Boolean) {
        uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(headlightsOn = on)) }
        sendRemote("HEADLIGHTS", on, null, null, null, null)
    }

    fun setDrl(on: Boolean) {
        uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(drlOn = on)) }
        sendRemote("DRL", on, null, null, null, null)
    }

    fun setTaillights(on: Boolean) {
        uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(taillightsOn = on)) }
        sendRemote("TAILLIGHTS", on, null, null, null, null)
    }

    fun setAmbient(on: Boolean) {
        uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(ambientOn = on)) }
        sendRemote("AMBIENT", on, null, null, null, null)
    }

    fun setAmbientRgbColor(hex: String) {
        val clean = hex.trim().uppercase()
        prefs.edit().putString("ambient_rgb_hex", clean).apply()
        uiState.update { st ->
            st.copy(
                ambientRgbHex = clean,
                vehicleStatus = st.vehicleStatus.copy(ambientOn = true)
            )
        }
        sendRemote("AMBIENT_RGB", true, null, null, null, clean)
    }

    fun toggleClimate() {
        var nextOn = false
        var temp = 21
        uiState.update { state ->
            nextOn = !state.vehicleStatus.climateActive
            temp = state.vehicleStatus.climateTempC
            state.copy(vehicleStatus = state.vehicleStatus.copy(climateActive = nextOn))
        }
        sendRemote("CLIMATE", nextOn, temp, null, null, null)
    }

    fun adjustClimateTemp(delta: Int) {
        var nextTemp = 21
        uiState.update { state ->
            nextTemp = (state.vehicleStatus.climateTempC + delta).coerceIn(16, 28)
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    climateActive = true,
                    climateTempC = nextTemp
                )
            )
        }
        sendRemote("CLIMATE", true, nextTemp, null, null, null)
    }

    fun toggleTrunk() {
        val nextOpen = !uiState.value.vehicleStatus.trunkOpen
        uiState.update { it.copy(vehicleStatus = it.vehicleStatus.copy(trunkOpen = nextOpen)) }
        sendRemote("TRUNK", nextOpen, null, null, null, null)
    }

    fun refreshDemoTelemetry() {
        uiState.update { state ->
            val nextFuel = if (state.vehicleStatus.fuelPercent > 75) 76 else 78
            val updated = state.vehicleStatus.copy(
                fuelPercent = nextFuel,
                rangeKm = nextFuel * 6 + 22
            )
            syncWidget(updated)
            state.copy(vehicleStatus = updated)
        }
    }

    fun toggleEngineStart() {
        val turningOn = !uiState.value.vehicleStatus.engineRunning
        engineJob?.cancel()
        if (!turningOn) {
            uiState.update { state ->
                val updated = state.vehicleStatus.copy(engineRunning = false, engineTempC = 34)
                syncWidget(updated)
                state.copy(engineWarmupSeconds = 0, vehicleStatus = updated)
            }
            sendRemote("STOP_ENGINE", null, null, null, null, null)
            return
        }

        uiState.update { state ->
            val updated = state.vehicleStatus.copy(engineRunning = true, engineTempC = 38)
            syncWidget(updated)
            state.copy(engineWarmupSeconds = 0, vehicleStatus = updated)
        }
        sendRemote("START_ENGINE", null, null, null, null, null)
        engineJob = scope.launch {
            for (sec in 1..30) {
                delay(1000L)
                if (!uiState.value.vehicleStatus.engineRunning) break
                val nextTemp = (38 + (sec * 50) / 30).coerceAtMost(88)
                uiState.update { state ->
                    state.copy(
                        engineWarmupSeconds = sec,
                        vehicleStatus = state.vehicleStatus.copy(engineTempC = nextTemp)
                    )
                }
            }
        }
    }

    fun toggleCheckEngineTest() {
        val nextWarning = !uiState.value.vehicleStatus.checkEngineWarning
        uiState.update { state ->
            val updatedNotifs = if (nextWarning) {
                val testNotif = OwnerNotification(
                    id = "chk_${System.currentTimeMillis()}",
                    messageKey = "check_engine",
                    customMessage = if (state.language == AppLanguage.AR) {
                        "اختبار لمبة Check Engine نشط (Demo) — فحص مستشعرات المحرك"
                    } else {
                        "Check Engine Warning Test Active (Demo) — Powertrain sensor alert"
                    },
                    timestampLabel = nowTime(),
                    severity = NotificationSeverity.PRIORITY
                )
                (listOf(testNotif) + state.notifications).take(30)
            } else {
                state.notifications
            }
            val proactiveMsg = if (nextWarning) {
                val diagText = if (state.language == AppLanguage.AR) {
                    "تنبيه الميكانيكي الذكي: تم رصد إشارة Check Engine (وضع الاختبار). التوصية: فحص مستشعرات الـ 3-Rotor وApex Seals عند صيانة 1,500 كم (خصم 7% متاح عبر XYLORYN PAY)."
                } else {
                    "Proactive AI Mechanic Alert: Check Engine test signal detected. Recommendation: Inspect 3-Rotor sensors & Apex Seals at the 1,500 km service (7% XYLORYN PAY discount available)."
                }
                state.aiMessages + AiMessage(
                    id = "ai_diag_${System.currentTimeMillis()}",
                    isUser = false,
                    text = diagText,
                    timestampLabel = nowTime(),
                    actionLabel = "Diagnostic"
                )
            } else {
                state.aiMessages
            }
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(checkEngineWarning = nextWarning),
                notifications = updatedNotifs,
                aiMessages = proactiveMsg
            )
        }
        sendRemote("CHECK_ENGINE", nextWarning, null, null, null, null)
        if (nextWarning) {
            appendSecurityLog("Check Engine Warning Triggered (Test)", true)
        }
    }

    fun triggerAlarmTest() {
        sendRemote("ALARM_TEST", null, null, null, null, null)
        val msg = if (uiState.value.language == AppLanguage.AR) {
            "تم تشغيل اختبار الإنذار والكلاكس على اللاب والسيارة"
        } else {
            "Alarm & Horn test triggered on Laptop Cockpit"
        }
        appendSecurityLog(msg, true)
        uiState.update { st ->
            val notif = OwnerNotification(
                id = "alm_${System.currentTimeMillis()}",
                messageKey = "alarm",
                customMessage = msg,
                timestampLabel = nowTime(),
                severity = NotificationSeverity.PRIORITY
            )
            st.copy(notifications = (listOf(notif) + st.notifications).take(30))
        }
    }

    fun setSpeedLimitConfig(enabled: Boolean, kmh: Int) {
        val clamped = kmh.coerceIn(80, 260)
        prefs.edit()
            .putBoolean("speed_limit_enabled", enabled)
            .putInt("speed_limit_kmh", clamped)
            .apply()
        uiState.update { it.copy(speedLimitEnabled = enabled, speedLimitKmh = clamped) }
        sendRemote("SPEED_LIMIT", enabled, clamped, null, null, null)
    }

    fun setGeofenceConfig(enabled: Boolean, radiusKm: Int) {
        val clamped = radiusKm.coerceIn(5, 100)
        prefs.edit()
            .putBoolean("geofence_enabled", enabled)
            .putInt("geofence_radius_km", clamped)
            .apply()
        uiState.update { it.copy(geofenceEnabled = enabled, geofenceRadiusKm = clamped) }
    }

    fun drainPendingTireTelemetry() {
        val raw = prefs.getString("pending_tire_json", "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        if (arr.length() == 0) return
        prefs.edit().putString("pending_tire_json", "[]").apply()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val pos = TirePosition.entries.firstOrNull { it.code == o.optString("tire") } ?: continue
            applyTireStatus(
                position = pos,
                psi = o.optInt("psi", 35),
                fillPercent = o.optInt("fillPercent", 97),
                punctured = o.optBoolean("punctured", false),
                notifySystem = false
            )
        }
    }

    fun applyTireStatus(
        position: TirePosition,
        psi: Int,
        fillPercent: Int,
        punctured: Boolean,
        notifySystem: Boolean = true
    ) {
        val updatedTire = TireStatus(
            position = position,
            psi = psi.coerceIn(0, 60),
            fillPercent = fillPercent.coerceIn(0, 100),
            punctured = punctured
        )
        val isAr = uiState.value.language == AppLanguage.AR
        val tireLabelAr = when (position) {
            TirePosition.FL -> "الأمامي الشمال (FL)"
            TirePosition.FR -> "الأمامي اليمين (FR)"
            TirePosition.RL -> "الخلفي الشمال (RL)"
            TirePosition.RR -> "الخلفي اليمين (RR)"
        }
        val tireLabelEn = when (position) {
            TirePosition.FL -> "Front Left (FL)"
            TirePosition.FR -> "Front Right (FR)"
            TirePosition.RL -> "Rear Left (RL)"
            TirePosition.RR -> "Rear Right (RR)"
        }

        uiState.update { state ->
            val vs = state.vehicleStatus
            val newVs = when (position) {
                TirePosition.FL -> vs.copy(tireFL = updatedTire)
                TirePosition.FR -> vs.copy(tireFR = updatedTire)
                TirePosition.RL -> vs.copy(tireRL = updatedTire)
                TirePosition.RR -> vs.copy(tireRR = updatedTire)
            }
            val updatedNotifs = if (punctured) {
                val msg = if (isAr) {
                    "⚠️ تحذير: الكوتش $tireLabelAr اتخرم! الضغط هبط إلى ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                } else {
                    "⚠️ Warning: $tireLabelEn tire punctured! Pressure dropped to ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                }
                val notif = OwnerNotification(
                    id = "tire_${position.code}_${System.currentTimeMillis()}",
                    messageKey = "tire_puncture",
                    customMessage = msg,
                    timestampLabel = nowTime(),
                    severity = NotificationSeverity.PRIORITY
                )
                (listOf(notif) + state.notifications).take(30)
            } else {
                state.notifications
            }
            state.copy(vehicleStatus = newVs, notifications = updatedNotifs)
        }

        if (punctured) {
            val logTitle = if (isAr) {
                "تحذير: الكوتش $tireLabelAr اتخرم (${updatedTire.psi} PSI)"
            } else {
                "Tire Puncture Alert: $tireLabelEn (${updatedTire.psi} PSI)"
            }
            appendSecurityLog(logTitle, true)
            if (notifySystem) {
                val title = if (isAr) "⚠️ تحذير: الكوتش اتخرم!" else "⚠️ Tire Puncture Alert!"
                val body = if (isAr) {
                    "الكوتش $tireLabelAr مفسي — الضغط ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                } else {
                    "$tireLabelEn tire punctured — ${updatedTire.psi} PSI (${updatedTire.fillPercent}%)"
                }
                XylorynMessageSync.showSystemNotification(
                    context = app,
                    title = title,
                    message = body,
                    notifId = ("tire_live_${position.code}").hashCode()
                )
            }
        }
    }

    fun reinflateTire(position: TirePosition) {
        val defaultPsi = if (position == TirePosition.FL || position == TirePosition.FR) 35 else 36
        val defaultFill = if (position == TirePosition.FL || position == TirePosition.FR) 97 else 98
        applyTireStatus(position, defaultPsi, defaultFill, punctured = false, notifySystem = false)
        sendRemote("INFLATE_TIRE", null, null, null, position.code, null)
        appendSecurityLog("Tire ${position.code} re-inflated to $defaultPsi PSI", false)
    }

    fun simulateTirePuncture(position: TirePosition) {
        applyTireStatus(position, psi = 14, fillPercent = 38, punctured = true, notifySystem = true)
    }

    fun clearJobs() {
        engineJob?.cancel()
    }
}
