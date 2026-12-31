package com.example.data

import androidx.annotation.DrawableRes

enum class LocoType {
    ELECTRIC_WAP7,
    DIESEL_WDP4D,
    VANDE_BHARAT_EMU,
}

data class LocomotiveSpec(
    val id: String,
    val name: String,
    val code: String,
    val type: LocoType,
    val powerKw: Float,          // Continuous traction power in kW
    val maxTractiveKn: Float,    // Starting tractive effort in kN
    val maxDynamicBrakeKn: Float,// Max rheostatic/regen brake force in kN
    val maxServiceBrakeKn: Float,// Max air brake force across consist in kN
    val maxSpeedKmh: Float,      // Maximum permissible speed
    val locoMassTonnes: Float,
    val coachCount: Int,
    val coachMassTonnes: Float,
    val hasOhe: Boolean,
) {
    val totalMassTonnes: Float get() = locoMassTonnes + (coachCount * coachMassTonnes)
    val totalMassKg: Float get() = totalMassTonnes * 1000f
}

enum class WeatherCondition(val label: String, val dryAdhesion: Float) {
    CLEAR("Clear", 0.30f),
    MONSOON("Monsoon", 0.17f),
    DUSK("Golden Dusk", 0.27f),
}

enum class AnnouncementLanguage(val label: String, val shortLabel: String) {
    BILINGUAL("Hindi + English", "HI+EN"),
    ENGLISH("English Only", "EN"),
    HINDI("Hindi Only", "HI"),
}

enum class SignalAspect(val label: String, val speedAdvisoryKmh: Float?) {
    GREEN("PROCEED", null),
    DOUBLE_YELLOW("ATTENTION", 75f),
    YELLOW("CAUTION", 45f),
    RED("STOP", 0f),
}

enum class BrakeLeverPosition(
    val label: String,
    val targetBpKgCm2: Float,
    val targetBcKgCm2: Float,
) {
    RELEASE("REL", 5.0f, 0.0f),
    MINIMUM("MIN", 4.5f, 1.0f),
    SERVICE("SRV", 4.1f, 2.2f),
    FULL("FULL", 3.5f, 3.6f),
    EMERGENCY("EMG", 0.0f, 4.4f),
}

enum class TerrainFeature {
    PLAINS,
    VIADUCT,
    TUNNEL,
    GHAT_CLIFF,
}

data class GradientSegment(
    val startM: Float,
    val endM: Float,
    val percent: Float,       // +ve = uphill climb, -ve = downhill
    val ratioLabel: String,   // e.g. "1:37 ▲" or "LEVEL"
)

data class SpeedLimitSegment(
    val startM: Float,
    val endM: Float,
    val limitKmh: Float,
    val label: String? = null, // e.g. "C/30" caution order
)

data class TerrainSegment(
    val startM: Float,
    val endM: Float,
    val feature: TerrainFeature,
)

data class StationStop(
    val index: Int,
    val name: String,
    val hindiName: String,
    val code: String,
    val platformNumber: Int,
    val distanceM: Float,     // Exact stopping board marker in meters
    val scheduledTimeSec: Int,
    val dwellSeconds: Int,
    val isTerminus: Boolean = false,
)

data class RouteDefinition(
    val id: String,
    val trainNumber: String,
    val trainName: String,
    val trainHindiName: String,
    val title: String,
    val subtitle: String,
    val zone: String,
    val difficulty: String,
    val defaultWeather: WeatherCondition,
    @DrawableRes val thumbnailRes: Int,
    val loco: LocomotiveSpec,
    val totalDistanceM: Float,
    val displayTotalKm: Int,
    val stations: List<StationStop>,
    val gradients: List<GradientSegment>,
    val speedLimits: List<SpeedLimitSegment>,
    val terrain: List<TerrainSegment>,
)

data class StopResult(
    val station: StationStop,
    val errorMeters: Float,       // -ve = undershot, +ve = overshot
    val arrivalTimeSec: Int,
    val delaySec: Int,
    val accuracyLabel: String,
    val score: Int,
)

data class AnnouncementEvent(
    val id: Long,
    val headline: String,
    val tickerText: String,
    val englishScript: String,
    val hindiScript: String,
    val stationCode: String,
    val kind: AnnouncementKind,
)

enum class AnnouncementKind {
    DEPARTURE,
    APPROACHING,
    PLATFORM_ARRIVAL,
    CAUTION_ORDER,
    WELCOME,
}

data class RunSummary(
    val route: RouteDefinition,
    val grade: String,
    val overallScore: Int,
    val distanceDrivenKm: Float,
    val elapsedSeconds: Int,
    val maxSpeedKmh: Float,
    val averageSpeedKmh: Float,
    val smoothnessScore: Int,
    val overspeedCount: Int,
    val spadCount: Int,
    val stopResults: List<StopResult>,
)

data class CareerStats(
    val totalKmDriven: Float = 0f,
    val runsCompleted: Int = 0,
    val bestScore: Int = 0,
    val bestGrade: String = "—",
    val perfectStops: Int = 0,
    val preferredLanguage: AnnouncementLanguage = AnnouncementLanguage.BILINGUAL,
    val preferredWeather: WeatherCondition = WeatherCondition.CLEAR,
    val audioMuted: Boolean = false,
    val sfxVolume: Float = 0.85f,
    val paVolume: Float = 0.95f,
)
