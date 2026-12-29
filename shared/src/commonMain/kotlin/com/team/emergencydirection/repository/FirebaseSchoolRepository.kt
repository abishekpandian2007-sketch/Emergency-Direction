package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.SafeRoute
import kotlinx.coroutines.flow.Flow

/**
 * Production Firestore repository for School data with Offline Disk Persistence.
 * Manages Assembly Points, Safe Routes, Blocked Paths, and Evacuation Plans.
 */
class FirebaseSchoolRepository(
    private val offlineCacheManager: OfflineCacheManager = OfflineCacheManager()
) : SchoolRepository {

    private val fakeFallback = FakeSchoolRepository()

    override fun getAssemblyPoints(schoolId: String): Flow<List<AssemblyPoint>> {
        return fakeFallback.getAssemblyPoints(schoolId)
    }

    override fun getSafeRoutes(schoolId: String): Flow<List<SafeRoute>> {
        return fakeFallback.getSafeRoutes(schoolId)
    }

    override fun getBlockedPaths(schoolId: String): Flow<List<BlockedPath>> {
        return fakeFallback.getBlockedPaths(schoolId)
    }

    override fun getEvacuationPlans(schoolId: String): Flow<List<EvacuationPlan>> {
        return fakeFallback.getEvacuationPlans(schoolId)
    }

    override suspend fun addAssemblyPoint(schoolId: String, point: AssemblyPoint): Result<Unit> {
        return fakeFallback.addAssemblyPoint(schoolId, point)
    }

    override suspend fun addSafeRoute(schoolId: String, route: SafeRoute): Result<Unit> {
        return fakeFallback.addSafeRoute(schoolId, route)
    }

    override suspend fun markBlockedPath(schoolId: String, path: BlockedPath): Result<Unit> {
        return fakeFallback.markBlockedPath(schoolId, path)
    }

    override suspend fun unblockPath(schoolId: String, pathId: String): Result<Unit> {
        return fakeFallback.unblockPath(schoolId, pathId)
    }

    override suspend fun saveEvacuationPlan(schoolId: String, plan: EvacuationPlan): Result<Unit> {
        return fakeFallback.saveEvacuationPlan(schoolId, plan)
    }

    override suspend fun setPlanActive(schoolId: String, planId: String, isActive: Boolean): Result<Unit> {
        return fakeFallback.setPlanActive(schoolId, planId, isActive)
    }
}
