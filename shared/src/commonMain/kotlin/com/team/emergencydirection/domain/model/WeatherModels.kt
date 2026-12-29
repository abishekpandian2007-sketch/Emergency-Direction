package com.team.emergencydirection.domain.model

enum class WeatherConditionType {
    CLEAR,
    CLOUDY,
    RAIN,
    HEAVY_RAIN,
    THUNDERSTORM,
    HIGH_WIND,
    EXTREME_HEAT,
    FOG,
    SEVERE_STORM
}

enum class WeatherAlertSeverity {
    ADVISORY,
    WATCH,
    WARNING,
    EXTREME
}

enum class WeatherHazardType {
    THUNDERSTORM,
    FLOOD,
    CYCLONE_WIND,
    HEATWAVE,
    LOW_VISIBILITY,
    OTHER
}

enum class RecommendedShelterType {
    INDOOR_REINFORCED,
    ELEVATED_SHELTER,
    OPEN_ASSEMBLY,
    MEDICAL_AI
}

enum class ShelterType {
    INDOOR_SHELTER,
    OUTDOOR_ASSEMBLY,
    ELEVATED_SAFE_ZONE,
    HOSPITAL,
    CAMPUS_EXIT,
    CUSTOM_MARKED
}

data class LiveWeather(
    val temperatureC: Double = 28.5,
    val feelsLikeC: Double = 31.0,
    val humidityPercent: Int = 65,
    val windSpeedKmh: Double = 12.0,
    val windGustKmh: Double = 18.0,
    val windDirectionDegrees: Float = 180f,
    val precipitationMm: Double = 0.0,
    val thunderstormProbability: Int = 5,
    val visibilityMeters: Int = 10000,
    val conditionCode: String = "CLEAR_DAY",
    val conditionLabel: String = "Clear & Calm",
    val conditionType: WeatherConditionType = WeatherConditionType.CLEAR,
    val fetchedAtMillis: Long = 0L,
    val source: String = "CAMPUS_STATION"
)

data class WeatherEmergencyAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: WeatherAlertSeverity,
    val hazardType: WeatherHazardType,
    val recommendedShelterType: RecommendedShelterType,
    val effectiveFromMillis: Long,
    val expiresAtMillis: Long,
    val actionInstructions: List<String>
)
