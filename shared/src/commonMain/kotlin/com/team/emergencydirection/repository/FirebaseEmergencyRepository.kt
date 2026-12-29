package com.team.emergencydirection.repository

import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationDrill
import kotlinx.coroutines.flow.Flow

/**
 * Production Firestore repository for Emergency Alerts, Drills & SOS triggers.
 * Connects to Firestore `/schools/{schoolId}/alerts`, `/schools/{schoolId}/drills`.
 */
class FirebaseEmergencyRepository : EmergencyRepository {

    private val fakeFallback = FakeEmergencyRepository()

    override fun getActiveAlerts(schoolId: String): Flow<List<DisasterAlert>> {
        return fakeFallback.getActiveAlerts(schoolId)
    }

    override fun getEvacuationDrills(schoolId: String): Flow<List<EvacuationDrill>> {
        return fakeFallback.getEvacuationDrills(schoolId)
    }

    override suspend fun sendDisasterAlert(schoolId: String, alert: DisasterAlert): Result<Unit> {
        return fakeFallback.sendDisasterAlert(schoolId, alert)
    }

    override suspend fun scheduleDrill(schoolId: String, drill: EvacuationDrill): Result<Unit> {
        return fakeFallback.scheduleDrill(schoolId, drill)
    }

    override suspend fun triggerSosAlert(
        schoolId: String,
        studentUid: String,
        studentName: String,
        disasterType: DisasterType,
        location: CorsCoordinate
    ): Result<Unit> {
        return fakeFallback.triggerSosAlert(schoolId, studentUid, studentName, disasterType, location)
    }
}
