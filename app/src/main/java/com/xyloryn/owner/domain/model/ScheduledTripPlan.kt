package com.xyloryn.owner.domain.model

data class TripRoutePreset(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val distanceKm: Int,
    val etaMin: Int,
    val endX: Float,
    val endY: Float
)

data class ScheduledTripPlan(
    val originName: String = "New Cairo • القاهرة الجديدة",
    val destinationName: String = "Ain Sokhna • العين السخنة",
    val departureDateLabel: String = "",
    val departureTimeLabel: String = "08:30",
    val distanceKm: Int = 118,
    val etaMin: Int = 72,
    val endX: Float = 0.80f,
    val endY: Float = 0.72f,
    val isScheduled: Boolean = false
)
