package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.SafeRoute
import kotlinx.coroutines.flow.Flow

interface SchoolRepository {
    fun getAssemblyPoints(schoolId: String): Flow<List<AssemblyPoint>>
    fun getSafeRoutes(schoolId: String): Flow<List<SafeRoute>>
    fun getBlockedPaths(schoolId: String): Flow<List<BlockedPath>>
    fun getEvacuationPlans(schoolId: String): Flow<List<EvacuationPlan>>

    suspend fun addAssemblyPoint(schoolId: String, point: AssemblyPoint): Result<Unit>
    suspend fun addSafeRoute(schoolId: String, route: SafeRoute): Result<Unit>
    suspend fun markBlockedPath(schoolId: String, path: BlockedPath): Result<Unit>
    suspend fun unblockPath(schoolId: String, pathId: String): Result<Unit>
    suspend fun saveEvacuationPlan(schoolId: String, plan: EvacuationPlan): Result<Unit>
    suspend fun setPlanActive(schoolId: String, planId: String, isActive: Boolean): Result<Unit>
}
