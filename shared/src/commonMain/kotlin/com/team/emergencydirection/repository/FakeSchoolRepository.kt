package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSchoolRepository : SchoolRepository {

    private val initialAssemblyPoints = listOf(
        AssemblyPoint(
            pointId = "point-north-ground",
            name = "North Field - Assembly Area A",
            location = CorsCoordinate(
                latitude = 28.6139,
                longitude = 77.2090,
                elevationMeters = 215.4,
                accuracyMeters = 0.03,
                fixType = FixType.RTK_FIXED,
                source = PositionSource.SIMULATED
            ),
            capacity = 350,
            currentOccupancy = 124,
            facilities = listOf("Drinking Water", "First Aid Station", "Emergency Power", "Wheelchair Access"),
            coordinatorName = "Mr. Verma",
            coordinatorPhone = "+91 98765 43210"
        ),
        AssemblyPoint(
            pointId = "point-south-auditorium",
            name = "South Auditorium - Assembly Area B",
            location = CorsCoordinate(
                latitude = 28.6128,
                longitude = 77.2082,
                elevationMeters = 218.1,
                accuracyMeters = 0.04,
                fixType = FixType.RTK_FIXED,
                source = PositionSource.SIMULATED
            ),
            capacity = 250,
            currentOccupancy = 88,
            facilities = listOf("Covered Shelter", "Emergency Supplies", "Medical Desk", "Communication Relay"),
            coordinatorName = "Ms. Kapoor",
            coordinatorPhone = "+91 98765 12345"
        )
    )

    private val initialSafeRoutes = listOf(
        SafeRoute(
            routeId = "route-101",
            name = "Main Building East Exit to Area A",
            targetAssemblyPointId = "point-north-ground",
            waypoints = listOf(
                CorsCoordinate(28.6135, 77.2088, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.SIMULATED),
                CorsCoordinate(28.6137, 77.2089, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.SIMULATED),
                CorsCoordinate(28.6139, 77.2090, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.SIMULATED)
            ),
            distanceMeters = 180,
            estimatedMinutes = 3,
            isBlocked = false
        ),
        SafeRoute(
            routeId = "route-102",
            name = "Science Block West Corridor to Area B",
            targetAssemblyPointId = "point-south-auditorium",
            waypoints = listOf(
                CorsCoordinate(28.6130, 77.2084, accuracyMeters = 0.04, fixType = FixType.RTK_FIXED, source = PositionSource.SIMULATED),
                CorsCoordinate(28.6128, 77.2082, accuracyMeters = 0.04, fixType = FixType.RTK_FIXED, source = PositionSource.SIMULATED)
            ),
            distanceMeters = 240,
            estimatedMinutes = 4,
            isBlocked = false
        )
    )

    private val initialBlockedPaths = listOf(
        BlockedPath(
            pathId = "blocked-01",
            name = "Central Courtyard Stairwell",
            location = CorsCoordinate(28.6132, 77.2086, accuracyMeters = 8.5, fixType = FixType.SINGLE, source = PositionSource.SIMULATED),
            hazardType = DisasterType.FLOOD,
            description = "Water accumulation from heavy rain. Path blocked; rerouted to Science Block West Corridor to Area B.",
            timestamp = "10:15 AM"
        )
    )

    private val initialPlans = listOf(
        EvacuationPlan(
            planId = "plan-flood-01",
            schoolId = "school-springfield-01",
            disasterType = DisasterType.FLOOD,
            title = "Flash Flood Evacuation Plan Alpha",
            primaryAssemblyPointId = "point-north-ground",
            primaryRouteId = "route-101",
            alternateRouteId = "route-102",
            blockedPathIds = listOf("blocked-01"),
            isActive = true,
            isDrillMode = false
        ),
        EvacuationPlan(
            planId = "plan-eq-02",
            schoolId = "school-springfield-01",
            disasterType = DisasterType.EARTHQUAKE,
            title = "Earthquake Open Ground Plan Bravo",
            primaryAssemblyPointId = "point-south-auditorium",
            primaryRouteId = "route-102",
            blockedPathIds = emptyList(),
            isActive = false,
            isDrillMode = false
        )
    )

    private val assemblyPointsList = MutableStateFlow(initialAssemblyPoints)
    private val safeRoutesList = MutableStateFlow(initialSafeRoutes)
    private val blockedPathsList = MutableStateFlow(initialBlockedPaths)
    private val plansList = MutableStateFlow(initialPlans)

    fun resetDemoData() {
        assemblyPointsList.value = initialAssemblyPoints
        safeRoutesList.value = initialSafeRoutes
        blockedPathsList.value = initialBlockedPaths
        plansList.value = initialPlans
    }

    override fun getAssemblyPoints(schoolId: String): Flow<List<AssemblyPoint>> = assemblyPointsList.asStateFlow()

    override fun getSafeRoutes(schoolId: String): Flow<List<SafeRoute>> = safeRoutesList.asStateFlow()

    override fun getBlockedPaths(schoolId: String): Flow<List<BlockedPath>> = blockedPathsList.asStateFlow()

    override fun getEvacuationPlans(schoolId: String): Flow<List<EvacuationPlan>> = plansList.asStateFlow()

    override suspend fun addAssemblyPoint(schoolId: String, point: AssemblyPoint): Result<Unit> {
        assemblyPointsList.value = assemblyPointsList.value + point
        return Result.success(Unit)
    }

    override suspend fun addSafeRoute(schoolId: String, route: SafeRoute): Result<Unit> {
        safeRoutesList.value = safeRoutesList.value + route
        return Result.success(Unit)
    }

    override suspend fun markBlockedPath(schoolId: String, path: BlockedPath): Result<Unit> {
        blockedPathsList.value = blockedPathsList.value + path
        return Result.success(Unit)
    }

    override suspend fun unblockPath(schoolId: String, pathId: String): Result<Unit> {
        blockedPathsList.value = blockedPathsList.value.filterNot { it.pathId == pathId }
        return Result.success(Unit)
    }

    override suspend fun saveEvacuationPlan(schoolId: String, plan: EvacuationPlan): Result<Unit> {
        val existingIndex = plansList.value.indexOfFirst { it.planId == plan.planId }
        if (existingIndex >= 0) {
            val mutable = plansList.value.toMutableList()
            mutable[existingIndex] = plan
            plansList.value = mutable
        } else {
            plansList.value = plansList.value + plan
        }
        return Result.success(Unit)
    }

    override suspend fun setPlanActive(schoolId: String, planId: String, isActive: Boolean): Result<Unit> {
        val updated = plansList.value.map { plan ->
            if (plan.planId == planId) plan.copy(isActive = isActive)
            else if (isActive && plan.disasterType == plansList.value.find { it.planId == planId }?.disasterType) plan.copy(isActive = false)
            else plan
        }
        plansList.value = updated
        return Result.success(Unit)
    }
}
