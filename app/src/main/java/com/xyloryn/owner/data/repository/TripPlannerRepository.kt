package com.xyloryn.owner.data.repository

import android.content.Context
import com.xyloryn.owner.domain.model.ScheduledTripPlan
import com.xyloryn.owner.domain.model.TripRoutePreset
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TripPlannerRepository(context: Context) {
    private val prefs = context.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)

    val presets: List<TripRoutePreset> = listOf(
        TripRoutePreset("sokhna", "العين السخنة", "Ain Sokhna", 118, 72, 0.82f, 0.72f),
        TripRoutePreset("alex", "الإسكندرية", "Alexandria", 220, 145, 0.24f, 0.18f),
        TripRoutePreset("alamein", "العلمين الجديدة", "New Alamein", 295, 190, 0.14f, 0.16f),
        TripRoutePreset("zayed", "الشيخ زايد", "Sheikh Zayed", 48, 42, 0.36f, 0.44f),
        TripRoutePreset("nac", "العاصمة الإدارية", "New Capital", 38, 32, 0.74f, 0.56f)
    )

    fun defaultTomorrowDate(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        return SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun loadTripPlan(): ScheduledTripPlan {
        val raw = prefs.getString("scheduled_trip_json", null)
        val tomorrow = defaultTomorrowDate()
        if (raw.isNullOrBlank()) {
            return ScheduledTripPlan(departureDateLabel = tomorrow)
        }
        return runCatching {
            val j = JSONObject(raw)
            ScheduledTripPlan(
                originName = j.optString("origin", "New Cairo • القاهرة الجديدة"),
                destinationName = j.optString("dest", "Ain Sokhna • العين السخنة"),
                departureDateLabel = j.optString("date", tomorrow).ifBlank { tomorrow },
                departureTimeLabel = j.optString("time", "08:30"),
                distanceKm = j.optInt("km", 118),
                etaMin = j.optInt("eta", 72),
                endX = j.optDouble("endX", 0.82).toFloat(),
                endY = j.optDouble("endY", 0.72).toFloat(),
                isScheduled = j.optBoolean("scheduled", false)
            )
        }.getOrDefault(ScheduledTripPlan(departureDateLabel = tomorrow))
    }

    fun saveTripPlan(plan: ScheduledTripPlan) {
        val json = JSONObject().apply {
            put("origin", plan.originName)
            put("dest", plan.destinationName)
            put("date", plan.departureDateLabel)
            put("time", plan.departureTimeLabel)
            put("km", plan.distanceKm)
            put("eta", plan.etaMin)
            put("endX", plan.endX.toDouble())
            put("endY", plan.endY.toDouble())
            put("scheduled", plan.isScheduled)
        }.toString()
        prefs.edit().putString("scheduled_trip_json", json).apply()
    }
}
