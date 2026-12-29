package com.team.emergencydirection.ui.preview

import com.team.emergencydirection.location.GpsStatus
import com.team.emergencydirection.location.LiveLocationState
import com.team.emergencydirection.model.*

object PreviewData {
    val MockStudentUser = User(
        uid = "stu-101",
        email = "asha.student@school.edu",
        name = "Asha Sharma",
        role = UserRole.STUDENT,
        schoolId = "school-01",
        classId = "Grade 10-A",
        assignedAssemblyPointId = "point-1"
    )

    val MockTeacherUser = User(
        uid = "tch-202",
        email = "raj.teacher@school.edu",
        name = "Mr. Raj Kumar",
        role = UserRole.TEACHER,
        schoolId = "school-01",
        classId = "Grade 10-A",
        assignedAssemblyPointId = "point-1"
    )

    val MockAdminUser = User(
        uid = "adm-303",
        email = "admin@school.edu",
        name = "Principal Roy",
        role = UserRole.ADMIN,
        schoolId = "school-01",
        assignedAssemblyPointId = "point-1"
    )

    val MockAssemblyPoint = AssemblyPoint(
        pointId = "point-1",
        name = "South Auditorium Area B",
        location = CorsCoordinate(28.6128, 77.2082, source = PositionSource.SIMULATED),
        capacity = 250,
        currentOccupancy = 88,
        facilities = listOf("First Aid", "Water", "Power Backup"),
        coordinatorName = "Ms. Kapoor",
        coordinatorPhone = "+91 98000 00000"
    )
    val MockAssemblyPoints = listOf(MockAssemblyPoint)

    val MockSafeRoute = SafeRoute(
        routeId = "route-1",
        name = "Science Block West Corridor",
        targetAssemblyPointId = "point-1",
        waypoints = listOf(
            CorsCoordinate(28.6135, 77.2090, source = PositionSource.SIMULATED),
            CorsCoordinate(28.6148, 77.2098, source = PositionSource.SIMULATED)
        ),
        distanceMeters = 240,
        estimatedMinutes = 4
    )
    val MockSafeRoutes = listOf(MockSafeRoute)

    val MockCriticalAlert = DisasterAlert(
        alertId = "alert-1",
        disasterType = DisasterType.FLOOD,
        title = "Flash Flood Evacuation Warning",
        severity = SeverityLevel.RED,
        description = "Rising water levels near Riverside District. Evacuate to higher ground immediately.",
        instructions = listOf(
            "Proceed via Science Block Corridor to Area B.",
            "Report directly to South Auditorium Area B.",
            "Check in with Ms. Kapoor upon arrival."
        ),
        timestamp = "11:40 AM",
        distanceKm = 0.4
    )

    val MockDrillAlert = DisasterAlert(
        alertId = "alert-2",
        disasterType = DisasterType.EARTHQUAKE,
        title = "Scheduled Evacuation Drill",
        severity = SeverityLevel.ORANGE,
        description = "Mandatory earthquake drill tomorrow at 10 AM.",
        instructions = listOf(
            "Drop and cover under a sturdy desk.",
            "Wait for the all-clear bell.",
            "Proceed to designated assembly area."
        ),
        timestamp = "09:15 AM",
        distanceKm = 1.2
    )

    val MockResolvedAlert = DisasterAlert(
        alertId = "alert-3",
        disasterType = DisasterType.CYCLONE,
        title = "Storm Watch Ended",
        severity = SeverityLevel.YELLOW,
        description = "The severe weather system has passed. Campus operations returning to normal.",
        instructions = listOf("Return to standard class schedule."),
        timestamp = "Yesterday",
        distanceKm = 0.0,
        isActive = false
    )

    val MockAlerts = listOf(MockCriticalAlert, MockDrillAlert, MockResolvedAlert)

    val MockEvacuationPlanActive = EvacuationPlan(
        planId = "plan-1",
        schoolId = "school-01",
        disasterType = DisasterType.FLOOD,
        title = "Flash Flood Plan Alpha",
        primaryAssemblyPointId = "point-1",
        primaryRouteId = "route-1",
        blockedPathIds = listOf(),
        isActive = true
    )
    val MockEvacuationPlansActive = listOf(MockEvacuationPlanActive)

    val MockBlockedPath = BlockedPath(
        pathId = "blocked-1",
        name = "Central Courtyard Stairwell",
        location = CorsCoordinate(28.6132, 77.2086, source = PositionSource.SIMULATED),
        hazardType = DisasterType.FLOOD,
        description = "Water accumulation.",
        timestamp = "10:15 AM"
    )

    val MockRollCallSummary = RollCallSummary("class-10a", "Grade 10-A", 2, 1, 1, 4)
    val MockRollCallStudents = listOf(
        StudentRollCallItem("1", "Asha Sharma", "class-10a", StudentSafetyStatus.SAFE, "11:42 AM", "Area B"),
        StudentRollCallItem("2", "Rohan Verma", "class-10a", StudentSafetyStatus.SAFE, "11:45 AM", "Area B"),
        StudentRollCallItem("3", "Kiran Patel", "class-10a", StudentSafetyStatus.MISSING, null, "Area B"),
        StudentRollCallItem("4", "Meena Joshi", "class-10a", StudentSafetyStatus.INJURED, "11:48 AM", "Area B")
    )

    val MockLiveLocationLocked = LiveLocationState(
        latitude = 28.6128,
        longitude = 77.2082,
        accuracyMeters = 4f,
        status = GpsStatus.LOCKED,
        isApproximateOnly = false
    )

    val MockLiveLocationApproximate = LiveLocationState(
        latitude = 28.61,
        longitude = 77.20,
        accuracyMeters = 2000f,
        status = GpsStatus.SEARCHING,
        isApproximateOnly = true
    )
}
