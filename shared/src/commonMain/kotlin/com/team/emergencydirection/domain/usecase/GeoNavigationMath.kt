package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.domain.model.GeoPoint
import com.team.emergencydirection.domain.model.HazardZone
import kotlin.math.*

object GeoNavigationMath {

    /**
     * Decodes a Google encoded polyline string into a list of GeoPoints.
     */
    fun decodePolyline(encoded: String): List<GeoPoint> {
        val poly = mutableListOf<GeoPoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lat += dlat

            shift = 0
            result = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lng += dlng

            poly.add(GeoPoint(lat.toDouble() / 1E5, lng.toDouble() / 1E5))
        }
        return poly
    }

    /**
     * Haversine distance in meters between two GeoPoints.
     */
    fun distanceBetweenMeters(p1: GeoPoint, p2: GeoPoint): Double {
        val earthRadius = 6371000.0 // meters
        val dLat = (p2.latitude - p1.latitude) * PI / 180.0
        val dLon = (p2.longitude - p1.longitude) * PI / 180.0
        val lat1 = p1.latitude * PI / 180.0
        val lat2 = p2.latitude * PI / 180.0

        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    /**
     * Checks if a polyline intersects any hazard zone.
     */
    fun intersectsHazard(polyline: List<GeoPoint>, hazards: List<HazardZone>): Boolean {
        if (hazards.isEmpty() || polyline.isEmpty()) return false
        for (point in polyline) {
            for (hazard in hazards) {
                val dist = distanceBetweenMeters(point, hazard.center)
                if (dist <= hazard.radiusMeters) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Checks if the user is off-route (> 35 meters from the nearest point on the route polyline).
     */
    fun isUserOffRoute(userLocation: GeoPoint, polyline: List<GeoPoint>, thresholdMeters: Double = 35.0): Boolean {
        if (polyline.isEmpty()) return false
        var minDistance = Double.MAX_VALUE
        for (pt in polyline) {
            val d = distanceBetweenMeters(userLocation, pt)
            if (d < minDistance) {
                minDistance = d
            }
        }
        return minDistance > thresholdMeters
    }
}
