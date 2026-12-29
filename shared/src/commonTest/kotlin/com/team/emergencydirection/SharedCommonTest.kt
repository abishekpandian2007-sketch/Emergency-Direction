package com.team.emergencydirection

import com.team.emergencydirection.domain.model.*
import com.team.emergencydirection.domain.usecase.GeoNavigationMath
import com.team.emergencydirection.domain.usecase.OfflineRouteFallbackUseCase
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.repository.OfflineActionQueue
import com.team.emergencydirection.repository.OfflineCacheManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun testEvacuationStateResolverReroutingWhenPrimaryBlocked() {
        val alert = DisasterAlert(
            alertId = "alert-01",
            disasterType = DisasterType.FLOOD,
            title = "Flash Flood Warning",
            severity = SeverityLevel.RED,
            description = "High water levels.",
            instructions = listOf("Evacuate via Science Block Corridor"),
            timestamp = "11:40 AM",
            distanceKm = 0.4
        )

        val pointA = AssemblyPoint("point-north", "North Field Area A", CorsCoordinate(28.6139, 77.2090), 350, 100, emptyList(), "Mr. Verma", "+91 98000 00000")
        val pointB = AssemblyPoint("point-south", "South Auditorium Area B", CorsCoordinate(28.6128, 77.2082), 250, 50, emptyList(), "Ms. Kapoor", "+91 98000 00000")

        val route1 = SafeRoute("route-101", "Main Building East Exit to Area A", "point-north", emptyList(), 180, 3)
        val route2 = SafeRoute("route-102", "Science Block West Corridor to Area B", "point-south", emptyList(), 240, 4)

        val blocked = BlockedPath("blocked-01", "Central Courtyard Stairwell", CorsCoordinate(28.6132, 77.2086), DisasterType.FLOOD, "Water accumulation", "10:15 AM")

        val plan = EvacuationPlan(
            planId = "plan-01",
            schoolId = "school-01",
            disasterType = DisasterType.FLOOD,
            title = "Flood Evacuation Plan Alpha",
            primaryAssemblyPointId = "point-north",
            primaryRouteId = "route-101",
            alternateRouteId = "route-102",
            blockedPathIds = listOf("blocked-01"),
            isActive = true
        )

        val state = EvacuationStateResolver.resolve(
            activeAlerts = listOf(alert),
            evacuationPlans = listOf(plan),
            assemblyPoints = listOf(pointA, pointB),
            safeRoutes = listOf(route1, route2),
            blockedPaths = listOf(blocked)
        )

        assertTrue(state.isPrimaryBlocked)
        assertEquals("route-102", state.effectiveRoute?.routeId)
        assertEquals("point-south", state.effectiveAssemblyPoint?.pointId)
    }

    @Test
    fun testOfflineActionQueueEnqueueAndClear() {
        val queue = OfflineActionQueue()
        assertEquals(0, queue.queuedActions.value.size)

        queue.enqueue("ROLL_CALL_UPDATE", "Student Asha Sharma marked SAFE")
        assertEquals(1, queue.queuedActions.value.size)
        assertEquals("Not Sent Yet (Queued Offline)", queue.queuedActions.value.first().status)

        queue.clearQueue()
        assertEquals(0, queue.queuedActions.value.size)
    }

    @Test
    fun testCorsCoordinateQualityVerificationRules() {
        val validCors = CorsCoordinate(
            latitude = 28.6139,
            longitude = 77.2090,
            accuracyMeters = 0.03,
            fixType = FixType.RTK_FIXED,
            source = PositionSource.RTK_RECEIVER
        )
        assertTrue(validCors.isCorsVerified)
        assertTrue(validCors.qualityLabel.contains("CORS RTK FIXED"))

        val phoneGps = CorsCoordinate(
            latitude = 28.6139,
            longitude = 77.2090,
            accuracyMeters = 8.5,
            fixType = FixType.SINGLE,
            source = PositionSource.PHONE_GPS
        )
        assertFalse(phoneGps.isCorsVerified)
        assertTrue(phoneGps.qualityLabel.contains("UNVERIFIED"))
    }

    @Test
    fun testOfflineCacheManagerValidity() {
        val manager = OfflineCacheManager()
        assertNotNull(manager.cacheStatus.value.lastSyncTimestamp)
        assertEquals(2, manager.cacheStatus.value.routesCachedCount)
    }

    @Test
    fun testGeoNavigationMathHaversineAndOffRoute() {
        val p1 = GeoPoint(28.6139, 77.2090)
        val p2 = GeoPoint(28.6140, 77.2091)
        val dist = GeoNavigationMath.distanceBetweenMeters(p1, p2)
        assertTrue(dist > 0.0)

        val polyline = listOf(p1, p2)
        val offRouteUser = GeoPoint(28.6200, 77.2200)
        assertTrue(GeoNavigationMath.isUserOffRoute(offRouteUser, polyline, thresholdMeters = 35.0))
        assertFalse(GeoNavigationMath.isUserOffRoute(p1, polyline, thresholdMeters = 35.0))
    }

    @Test
    fun testOfflineRouteFallbackUseCase() {
        val userLoc = GeoPoint(28.6128, 77.2082)
        val safetyPlace = SafetyPlace(
            id = "place-1",
            name = "South Auditorium Area B",
            category = SafetyPlaceCategory.ASSEMBLY_ZONE,
            location = GeoPoint(28.6155, 77.2105),
            address = "Campus South Wing"
        )
        val route = OfflineRouteFallbackUseCase.generateFallbackRoute(userLoc, safetyPlace, emptyList())
        assertTrue(route.isOfflineFallback)
        assertTrue(route.totalDistanceMeters > 0)
        assertEquals("place-1", route.destination.id)
    }
}
