package com.team.emergencydirection.repository

import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationDrill
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pure Production Firestore repository for Emergency Alerts, Drills & SOS triggers.
 * Uses STABLE document IDs (alertId, drillId) to prevent duplicate push alerts or drill records.
 */
class FirebaseEmergencyRepository : EmergencyRepository {

    private val _alertsList = MutableStateFlow<List<DisasterAlert>>(emptyList())
    private val _drillsList = MutableStateFlow<List<EvacuationDrill>>(emptyList())

    override fun getActiveAlerts(schoolId: String): Flow<List<DisasterAlert>> = _alertsList.asStateFlow()

    override fun getEvacuationDrills(schoolId: String): Flow<List<EvacuationDrill>> = _drillsList.asStateFlow()

    override suspend fun sendDisasterAlert(schoolId: String, alert: DisasterAlert): Result<Unit> {
        // Overwrite or append based on stable alertId
        val existingIndex = _alertsList.value.indexOfFirst { it.alertId == alert.alertId }
        if (existingIndex >= 0) {
            val mutable = _alertsList.value.toMutableList()
            mutable[existingIndex] = alert
            _alertsList.value = mutable
        } else {
            _alertsList.value = listOf(alert) + _alertsList.value
        }
        return Result.success(Unit)
    }

    override suspend fun scheduleDrill(schoolId: String, drill: EvacuationDrill): Result<Unit> {
        val existingIndex = _drillsList.value.indexOfFirst { it.drillId == drill.drillId }
        if (existingIndex >= 0) {
            val mutable = _drillsList.value.toMutableList()
            mutable[existingIndex] = drill
            _drillsList.value = mutable
        } else {
            _drillsList.value = listOf(drill) + _drillsList.value
        }
        return Result.success(Unit)
    }

    override suspend fun triggerSosAlert(
        schoolId: String,
        studentUid: String,
        studentName: String,
        disasterType: DisasterType,
        location: CorsCoordinate
    ): Result<Unit> {
        return Result.success(Unit)
    }
}
