package com.team.emergencydirection.platform

import android.location.Location
import kotlin.math.roundToInt

data class EvacuationNavigationInfo(
    val bearingToTargetDegrees: Float,
    val relativeArrowRotationDegrees: Float,
    val distanceMeters: Int,
    val estimatedMinutes: Int,
    val cardinalDirection: String
)

object EvacuationBearingCalculator {

    fun calculate(
        userLat: Double, userLng: Double,
        targetLat: Double, targetLng: Double,
        azimuthDegrees: Float
    ): EvacuationNavigationInfo {
        // Distance
        val results = FloatArray(1)
        Location.distanceBetween(userLat, userLng, targetLat, targetLng, results)
        val distanceMeters = results[0].roundToInt()
        
        // Walk ETA (approx 1.3 m/s)
        val estMinutes = (distanceMeters / (1.3 * 60)).coerceAtLeast(1.0).roundToInt()

        // Bearing
        val startLoc = Location("").apply { latitude = userLat; longitude = userLng }
        val targetLoc = Location("").apply { latitude = targetLat; longitude = targetLng }
        
        // 0 to 360 bearing
        val bearingToTargetDegrees = (startLoc.bearingTo(targetLoc) + 360f) % 360f

        // Relative arrow rotation for UI indicator
        val relativeArrowRotationDegrees = (bearingToTargetDegrees - azimuthDegrees + 360f) % 360f

        val cardinal = when (bearingToTargetDegrees) {
            in 0f..22.5f, in 337.5f..360f -> "North"
            in 22.5f..67.5f -> "Northeast"
            in 67.5f..112.5f -> "East"
            in 112.5f..157.5f -> "Southeast"
            in 157.5f..202.5f -> "South"
            in 202.5f..247.5f -> "Southwest"
            in 247.5f..292.5f -> "West"
            in 292.5f..337.5f -> "Northwest"
            else -> "Straight"
        }

        return EvacuationNavigationInfo(
            bearingToTargetDegrees = bearingToTargetDegrees,
            relativeArrowRotationDegrees = relativeArrowRotationDegrees,
            distanceMeters = distanceMeters,
            estimatedMinutes = estMinutes,
            cardinalDirection = cardinal
        )
    }
}
