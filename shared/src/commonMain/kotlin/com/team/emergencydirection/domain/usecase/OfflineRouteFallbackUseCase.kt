package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.domain.model.*

object OfflineRouteFallbackUseCase {

    fun generateFallbackRoute(
        userLocation: GeoPoint,
        destination: SafetyPlace,
        hazards: List<HazardZone>
    ): EvacuationRoute {
        val distMeters = GeoNavigationMath.distanceBetweenMeters(userLocation, destination.location).toInt()
        val estSeconds = (distMeters / 1.3).toInt().coerceAtLeast(30)

        // Generate clean interpolation waypoints avoiding hazards if possible
        val midPoint = GeoPoint(
            (userLocation.latitude + destination.location.latitude) / 2.0,
            (userLocation.longitude + destination.location.longitude) / 2.0
        )
        val polyline = listOf(userLocation, midPoint, destination.location)
        val isHazardFree = !GeoNavigationMath.intersectsHazard(polyline, hazards)

        val steps = listOf(
            NavigationStep(
                instruction = "Proceed directly towards ${destination.name}",
                maneuver = ManeuverType.STRAIGHT,
                distanceMeters = distMeters,
                durationSeconds = estSeconds,
                startLocation = userLocation,
                endLocation = destination.location
            )
        )

        return EvacuationRoute(
            id = "offline-fallback-${destination.id}",
            destination = destination,
            polylinePoints = polyline,
            steps = steps,
            totalDistanceMeters = distMeters,
            totalDurationSeconds = estSeconds,
            travelMode = TravelMode.WALKING,
            isOfflineFallback = true,
            avoidsAllHazards = isHazardFree,
            routeSummary = "Offline Bearing-Guided Path (${distMeters}m)"
        )
    }
}
