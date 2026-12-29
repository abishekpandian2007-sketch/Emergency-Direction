package com.team.emergencydirection.repository

import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationDrill
import kotlinx.coroutines.flow.Flow

interface EmergencyRepository {
    fun getActiveAlerts(schoolId: String): Flow<List<DisasterAlert>>
    fun getEvacuationDrills(schoolId: String): Flow<List<EvacuationDrill>>

    suspend fun sendDisasterAlert(schoolId: String, alert: DisasterAlert): Result<Unit>
    suspend fun scheduleDrill(schoolId: String, drill: EvacuationDrill): Result<Unit>
    suspend fun triggerSosAlert(
        schoolId: String,
        studentUid: String,
        studentName: String,
        disasterType: DisasterType,
        location: CorsCoordinate
    ): Result<Unit>
}
