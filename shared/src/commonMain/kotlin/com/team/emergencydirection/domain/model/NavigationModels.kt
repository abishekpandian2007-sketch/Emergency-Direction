package com.team.emergencydirection.domain.model

enum class SafetyPlaceCategory {
    ASSEMBLY_ZONE,
    CAMPUS_EXIT,
    HOSPITAL,
    POLICE,
    FIRE_STATION,
    SHELTER
}

enum class SafetyPlaceSource {
    CAMPUS_VERIFIED,
    GOOGLE_PLACES,
    OFFLINE_CACHE
}

enum class ManeuverType {
    STRAIGHT,
    TURN_LEFT,
    TURN_RIGHT,
    SLIGHT_LEFT,
    SLIGHT_RIGHT,
    UTURN,
    ARRIVE
}

enum class TravelMode {
    WALKING,
    DRIVING
}

data class GeoPoint(
    val latitude: Double,
    val longitude: Double
)

data class SafetyPlace(
    val id: String,
    val name: String,
    val category: SafetyPlaceCategory,
    val location: GeoPoint,
    val address: String,
    val isOpen: Boolean = true,
    val isBlockedByHazard: Boolean = false,
    val capacity: Int = 100,
    val distanceMeters: Int = 0,
    val estimatedWalkSeconds: Int = 0,
    val source: SafetyPlaceSource = SafetyPlaceSource.CAMPUS_VERIFIED
)

data class HazardZone(
    val id: String,
    val center: GeoPoint,
    val radiusMeters: Double,
    val severity: String,
    val label: String
)

data class NavigationStep(
    val instruction: String,
    val maneuver: ManeuverType,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val startLocation: GeoPoint,
    val endLocation: GeoPoint
)

data class EvacuationRoute(
    val id: String,
    val destination: SafetyPlace,
    val polylinePoints: List<GeoPoint>,
    val steps: List<NavigationStep>,
    val totalDistanceMeters: Int,
    val totalDurationSeconds: Int,
    val travelMode: TravelMode = TravelMode.WALKING,
    val isOfflineFallback: Boolean = false,
    val avoidsAllHazards: Boolean = true,
    val routeSummary: String
)

data class NavigationUiState(
    val userLocation: GeoPoint = GeoPoint(28.6128, 77.2082),
    val nearbySafetyPlaces: List<SafetyPlace> = emptyList(),
    val selectedCategoryFilter: SafetyPlaceCategory? = null,
    val availableRoutes: List<EvacuationRoute> = emptyList(),
    val activeRoute: EvacuationRoute? = null,
    val currentStepIndex: Int = 0,
    val remainingDistanceMeters: Int = 0,
    val remainingDurationSeconds: Int = 0,
    val isOffRoute: Boolean = false,
    val isRecalculating: Boolean = false,
    val hasArrivedAtSafeZone: Boolean = false,
    val isVoiceGuidanceEnabled: Boolean = true,
    val isOfflineMode: Boolean = false,
    val errorMessage: String? = null
)
