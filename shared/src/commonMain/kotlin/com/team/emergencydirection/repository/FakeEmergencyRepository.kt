package com.team.emergencydirection.repository

import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationDrill
import com.team.emergencydirection.model.SeverityLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeEmergencyRepository : EmergencyRepository {

    private val alertsList = MutableStateFlow(
        listOf(
            DisasterAlert(
                alertId = "alert-flood-01",
                disasterType = DisasterType.FLOOD,
                title = "Flash Flood Evacuation Warning",
                severity = SeverityLevel.RED,
                description = "Rising water levels near Riverside District and Lower Campus Ground. Evacuate to higher ground immediately.",
                instructions = listOf(
                    "Proceed to North Field Assembly Area A using CORS Verified Route 101.",
                    "Do not enter ground floor basements or subterranean stairwells.",
                    "Teachers must take class attendance immediately upon arrival.",
                    "Keep emergency kit and whistle ready."
                ),
                timestamp = "11:40 AM",
                distanceKm = 0.4,
                isActive = true
            ),
            DisasterAlert(
                alertId = "alert-eq-02",
                disasterType = DisasterType.EARTHQUAKE,
                title = "Earthquake Tremor Alert",
                severity = SeverityLevel.ORANGE,
                description = "Mild tremors detected in district region. Practice Drop, Cover, and Hold on.",
                instructions = listOf(
                    "Drop under sturdy desks away from windows and heavy lights.",
                    "Wait until shaking stops before evacuating via designated open routes.",
                    "Avoid glass facades and high walls."
                ),
                timestamp = "09:15 AM",
                distanceKm = 1.2,
                isActive = true
            )
        )
    )

    private val drillsList = MutableStateFlow(
        listOf(
            EvacuationDrill(
                drillId = "drill-101",
                title = "Quarterly Monsoon Evacuation Drill",
                disasterType = DisasterType.FLOOD,
                scheduledTime = "Today at 02:30 PM",
                status = "scheduled"
            )
        )
    )

    override fun getActiveAlerts(schoolId: String): Flow<List<DisasterAlert>> = alertsList.asStateFlow()

    override fun getEvacuationDrills(schoolId: String): Flow<List<EvacuationDrill>> = drillsList.asStateFlow()

    override suspend fun sendDisasterAlert(schoolId: String, alert: DisasterAlert): Result<Unit> {
        alertsList.value = listOf(alert) + alertsList.value
        return Result.success(Unit)
    }

    override suspend fun scheduleDrill(schoolId: String, drill: EvacuationDrill): Result<Unit> {
        drillsList.value = listOf(drill) + drillsList.value
        return Result.success(Unit)
    }

    override suspend fun triggerSosAlert(
        schoolId: String,
        studentUid: String,
        studentName: String,
        disasterType: DisasterType,
        location: CorsCoordinate
    ): Result<Unit> {
        // Mock SOS dispatch logging
        return Result.success(Unit)
    }
}
