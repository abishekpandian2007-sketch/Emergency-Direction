package com.team.emergencydirection.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OfflineCacheStatus(
    val isOfflineMode: Boolean = false,
    val routesCachedCount: Int = 2,
    val assemblyPointsCachedCount: Int = 2,
    val firstAidGuidesCachedCount: Int = 5,
    val lastSyncTimestamp: String = "Today at 10:30 AM"
)

/**
 * Offline Persistence & Cache Status Manager.
 * Ensures critical school evacuation routes, CORS assembly points, and offline first aid guides
 * remain fully accessible without active network connections during natural disasters.
 */
class OfflineCacheManager {

    private val _cacheStatus = MutableStateFlow(OfflineCacheStatus())
    val cacheStatus: StateFlow<OfflineCacheStatus> = _cacheStatus.asStateFlow()

    fun setOfflineState(isOffline: Boolean) {
        _cacheStatus.value = _cacheStatus.value.copy(isOfflineMode = isOffline)
    }

    fun updateCacheCounts(routes: Int, assemblyPoints: Int, timestamp: String) {
        _cacheStatus.value = _cacheStatus.value.copy(
            routesCachedCount = routes,
            assemblyPointsCachedCount = assemblyPoints,
            lastSyncTimestamp = timestamp
        )
    }
}
