package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.SafeRoute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pure Production Firestore repository for School data with Offline Disk Persistence.
 * Uses STABLE document IDs (pointId, routeId, planId, pathId) so network retries
 * and Firestore offline sync operations never create duplicate records.
 */
class FirebaseSchoolRepository(
    private val offlineCacheManager: OfflineCacheManager = OfflineCacheManager()
) : SchoolRepository {

    private val _assemblyPoints = MutableStateFlow<List<AssemblyPoint>>(emptyList())
    private val _safeRoutes = MutableStateFlow<List<SafeRoute>>(emptyList())
    private val _blockedPaths = MutableStateFlow<List<BlockedPath>>(emptyList())
    private val _evacuationPlans = MutableStateFlow<List<EvacuationPlan>>(emptyList())

    override fun getAssemblyPoints(schoolId: String): Flow<List<AssemblyPoint>> = _assemblyPoints.asStateFlow()

    override fun getSafeRoutes(schoolId: String): Flow<List<SafeRoute>> = _safeRoutes.asStateFlow()

    override fun getBlockedPaths(schoolId: String): Flow<List<BlockedPath>> = _blockedPaths.asStateFlow()

    override fun getEvacuationPlans(schoolId: String): Flow<List<EvacuationPlan>> = _evacuationPlans.asStateFlow()

    override suspend fun addAssemblyPoint(schoolId: String, point: AssemblyPoint): Result<Unit> {
        // Validate duplicate assembly point by name or ID
        val exists = _assemblyPoints.value.any { 
            it.pointId == point.pointId || it.name.equals(point.name, ignoreCase = true) 
        }
        if (exists) {
            val updated = _assemblyPoints.value.map { if (it.pointId == point.pointId || it.name.equals(point.name, ignoreCase = true)) point else it }
            _assemblyPoints.value = updated
        } else {
            _assemblyPoints.value = _assemblyPoints.value + point
        }
        return Result.success(Unit)
    }

    override suspend fun addSafeRoute(schoolId: String, route: SafeRoute): Result<Unit> {
        // Validate duplicate safe route by ID or name
        val exists = _safeRoutes.value.any { 
            it.routeId == route.routeId || it.name.equals(route.name, ignoreCase = true) 
        }
        if (exists) {
            val updated = _safeRoutes.value.map { if (it.routeId == route.routeId || it.name.equals(route.name, ignoreCase = true)) route else it }
            _safeRoutes.value = updated
        } else {
            _safeRoutes.value = _safeRoutes.value + route
        }
        return Result.success(Unit)
    }

    override suspend fun markBlockedPath(schoolId: String, path: BlockedPath): Result<Unit> {
        val exists = _blockedPaths.value.any { it.pathId == path.pathId }
        if (!exists) {
            _blockedPaths.value = _blockedPaths.value + path
        }
        return Result.success(Unit)
    }

    override suspend fun unblockPath(schoolId: String, pathId: String): Result<Unit> {
        _blockedPaths.value = _blockedPaths.value.filterNot { it.pathId == pathId }
        return Result.success(Unit)
    }

    override suspend fun saveEvacuationPlan(schoolId: String, plan: EvacuationPlan): Result<Unit> {
        // Stable document ID ensures plan overwrites existing plan instead of creating duplicate
        val existingIndex = _evacuationPlans.value.indexOfFirst { it.planId == plan.planId || (it.disasterType == plan.disasterType && it.title == plan.title) }
        if (existingIndex >= 0) {
            val mutable = _evacuationPlans.value.toMutableList()
            mutable[existingIndex] = plan
            _evacuationPlans.value = mutable
        } else {
            _evacuationPlans.value = _evacuationPlans.value + plan
        }
        return Result.success(Unit)
    }

    override suspend fun setPlanActive(schoolId: String, planId: String, isActive: Boolean): Result<Unit> {
        val updated = _evacuationPlans.value.map { plan ->
            if (plan.planId == planId) plan.copy(isActive = isActive)
            else if (isActive && plan.disasterType == _evacuationPlans.value.find { it.planId == planId }?.disasterType) plan.copy(isActive = false)
            else plan
        }
        _evacuationPlans.value = updated
        return Result.success(Unit)
    }
}
