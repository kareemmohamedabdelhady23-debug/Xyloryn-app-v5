package com.xyloryn.owner.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
    ZH("zh", "简体中文", false),
    FR("fr", "Français", false),
    DE("de", "Deutsch", false),
    PT("pt", "Português", false),
    ES("es", "Español", false)
}

enum class AppThemePalette(val id: String) {
    ORIGINAL_XYLORYN("original"),
    RED("red"),
    BLUE("blue"),
    GRAPHITE("graphite"),
    SILVER("silver"),
    EMERALD("emerald")
}

enum class ThemeAppearanceMode {
    LIGHT,
    DARK,
    SYSTEM
}

enum class BottomTab(val route: String) {
    HOME("home"),
    MAP("map"),
    VEHICLE("vehicle"),
    AI("ai"),
    CONTROLS("controls"),
    SETTINGS("settings")
}

enum class Vehicle3DPart {
    NONE,
    DOORS,
    HEADLIGHTS,
    WHEELS,
    REAR,
    ENGINE
}

enum class TirePosition(val code: String) {
    FL("FL"),
    FR("FR"),
    RL("RL"),
    RR("RR")
}

data class TireStatus(
    val position: TirePosition,
    val psi: Int = 35,
    val fillPercent: Int = 97,
    val punctured: Boolean = false
)

enum class LinkedAuthProvider(val label: String) {
    NONE("Local"),
    GOOGLE("Google"),
    APPLE("Apple")
}

data class TripRecord(
    val id: String,
    val routeAr: String,
    val routeEn: String,
    val dateLabel: String,
    val distanceKm: Double,
    val durationMin: Int,
    val maxSpeedKmh: Int,
    val zeroToHundredSec: Double
)

data class WearItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val healthPercent: Int,
    val remainingKm: Int
)

data class RemoteWallpaper(
    val id: String,
    val title: String,
    val localPath: String,
    val sourceUrl: String
)

data class GloveboxDoc(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val docNumber: String,
    val expiryLabel: String
)

enum class NotificationSeverity {
    INFO,
    ADVISORY,
    PRIORITY
}

data class OwnerNotification(
    val id: String,
    val messageKey: String,
    val timestampLabel: String,
    val severity: NotificationSeverity,
    val customMessage: String? = null
)

data class AiMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String,
    val actionLabel: String? = null
)

data class KnowledgeEntry(
    val id: Long,
    val title: String,
    val category: String,
    val content: String,
    val isBuiltIn: Boolean = false
)

data class SecurityLogEntry(
    val id: String,
    val title: String,
    val timestamp: String,
    val isAlert: Boolean = false
)

data class ServiceRecord(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val dueKm: Int,
    val statusAr: String,
    val statusEn: String,
    val discountEligible: Boolean = true
)

data class VehicleStatusData(
    val isConnected: Boolean = true,
    val doorsLocked: Boolean = true,
    val windowsSealed: Boolean = true,
    val trunkOpen: Boolean = false,
    val headlightsOn: Boolean = true,
    val drlOn: Boolean = true,
    val taillightsOn: Boolean = true,
    val ambientOn: Boolean = true,
    val climateActive: Boolean = false,
    val climateTempC: Int = 21,
    val engineRunning: Boolean = false,
    val engineTempC: Int = 34,
    val checkEngineWarning: Boolean = false,
    val fuelPercent: Int = 78,
    val rangeKm: Int = 490,
    val batteryPercent: Int = 96,
    val batteryVoltage: String = "12.8V",
    val odometerKm: Int = 1430,
    val tripDistanceKm: Double = 42.6,
    val tripDurationMin: Int = 38,
    val tripAvgSpeedKmh: Int = 67,
    val tireFL: TireStatus = TireStatus(TirePosition.FL, psi = 35, fillPercent = 97, punctured = false),
    val tireFR: TireStatus = TireStatus(TirePosition.FR, psi = 35, fillPercent = 97, punctured = false),
    val tireRL: TireStatus = TireStatus(TirePosition.RL, psi = 36, fillPercent = 98, punctured = false),
    val tireRR: TireStatus = TireStatus(TirePosition.RR, psi = 36, fillPercent = 98, punctured = false)
)
