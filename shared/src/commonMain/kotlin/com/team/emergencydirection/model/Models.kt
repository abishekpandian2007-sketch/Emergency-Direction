package com.team.emergencydirection.model

enum class UserRole(val label: String) {
    STUDENT("Student"),
    TEACHER("Teacher"),
    ADMIN("School Admin")
}

data class User(
    val uid: String,
    val email: String,
    val name: String,
    val role: UserRole,
    val schoolId: String,
    val classId: String? = null,
    val assignedAssemblyPointId: String? = null,
    val isDisabled: Boolean = false
)

data class AuthState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Domain Model for Admin Class Management.
 */
data class SchoolClass(
    val classId: String,
    val className: String,
    val assignedTeacherUid: String? = null,
    val assignedTeacherName: String? = null,
    val assignedAssemblyPointId: String? = null,
    val studentCount: Int = 0
)

/**
 * Domain Model for Admin User Account Management.
 */
data class UserManagementItem(
    val uid: String,
    val email: String,
    val name: String,
    val role: UserRole,
    val classId: String? = null,
    val assignedAssemblyPointId: String? = null,
    val isDisabled: Boolean = false,
    val createdAt: String = "Just Now"
)

/**
 * Domain Model for CSV Bulk User Import Preview & Validation.
 */
data class CsvImportPreviewRow(
    val rowNumber: Int,
    val email: String,
    val name: String,
    val roleStr: String,
    val classId: String? = null,
    val isValid: Boolean = true,
    val validationError: String? = null,
    val isDuplicate: Boolean = false
)

/**
 * Audit Log Entry for Security & Administrative Tracking.
 */
data class AuditLogEntry(
    val logId: String,
    val action: String,
    val performedByAdminUid: String,
    val targetUid: String,
    val timestamp: String,
    val details: String
)

enum class DisasterType(val label: String, val iconName: String) {
    FLOOD("Flood Warning", "water"),
    EARTHQUAKE("Earthquake Alert", "landslide"),
    CYCLONE("Cyclone Advisory", "cyclone"),
    LANDSLIDE("Landslide Hazard", "warning")
}

enum class SeverityLevel(val label: String) {
    RED("RED ALERT"),
    ORANGE("ORANGE WARNING"),
    YELLOW("YELLOW ADVISORY"),
    GREEN("ALL CLEAR")
}

enum class FixType(val label: String) {
    RTK_FIXED("RTK Fixed Solution"),
    RTK_FLOAT("RTK Float Solution"),
    SINGLE("Standard Single GPS"),
    MANUAL("Manual Placement")
}

enum class PositionSource(val label: String) {
    RTK_RECEIVER("CORS / External RTK Receiver"),
    PHONE_GPS("Internal Phone Location"),
    SIMULATED("Simulated Demo Position")
}

/**
 * CORS High-Precision Survey Coordinate with Quality Verification Rules.
 * Accept a survey point as CORS-verified ONLY with a real RTK fixed solution (RTK_RECEIVER + RTK_FIXED).
 * Label everything else UNVERIFIED or SIMULATED.
 */
data class CorsCoordinate(
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double = 0.0,
    val accuracyMeters: Double = 0.03,
    val fixType: FixType = FixType.RTK_FIXED,
    val source: PositionSource = PositionSource.RTK_RECEIVER,
    val timestamp: String = "Just Now"
) {
    val isCorsVerified: Boolean
        get() = source == PositionSource.RTK_RECEIVER &&
                fixType == FixType.RTK_FIXED &&
                accuracyMeters <= 0.05

    val qualityLabel: String
        get() = when {
            source == PositionSource.SIMULATED -> "SIMULATED DATA"
            isCorsVerified -> "CORS RTK FIXED (±${accuracyMeters}m)"
            source == PositionSource.PHONE_GPS -> "PHONE GPS - UNVERIFIED (±${accuracyMeters}m)"
            else -> "UNVERIFIED LOCATION (${fixType.label})"
        }
}

data class AssemblyPoint(
    val pointId: String,
    val name: String,
    val location: CorsCoordinate,
    val capacity: Int,
    val currentOccupancy: Int,
    val facilities: List<String>,
    val coordinatorName: String,
    val coordinatorPhone: String
)

data class SafeRoute(
    val routeId: String,
    val name: String,
    val targetAssemblyPointId: String,
    val waypoints: List<CorsCoordinate>,
    val distanceMeters: Int,
    val estimatedMinutes: Int,
    val isBlocked: Boolean = false,
    val hazardDetails: String? = null
) {
    val isFullyCorsVerified: Boolean
        get() = waypoints.isNotEmpty() && waypoints.all { it.isCorsVerified }
}

data class BlockedPath(
    val pathId: String,
    val name: String,
    val location: CorsCoordinate,
    val hazardType: DisasterType,
    val description: String,
    val timestamp: String
)

data class EvacuationPlan(
    val planId: String,
    val schoolId: String,
    val disasterType: DisasterType,
    val title: String,
    val primaryAssemblyPointId: String,
    val primaryRouteId: String,
    val alternateRouteId: String? = null,
    val blockedPathIds: List<String> = emptyList(),
    val isActive: Boolean = false,
    val isDrillMode: Boolean = false,
    val createdAt: String = "Today"
)

data class DisasterAlert(
    val alertId: String,
    val disasterType: DisasterType,
    val title: String,
    val severity: SeverityLevel,
    val description: String,
    val instructions: List<String>,
    val timestamp: String,
    val distanceKm: Double,
    val isActive: Boolean = true
)

data class EvacuationDrill(
    val drillId: String,
    val title: String,
    val disasterType: DisasterType,
    val scheduledTime: String,
    val status: String // "scheduled", "active", "completed"
)

enum class StudentSafetyStatus(val label: String) {
    SAFE("SAFE"),
    MISSING("MISSING"),
    INJURED("INJURED")
}

data class StudentRollCallItem(
    val studentUid: String,
    val studentName: String,
    val classId: String,
    val status: StudentSafetyStatus,
    val lastCheckInTime: String? = null,
    val assignedAssemblyPoint: String
)

data class RollCallSummary(
    val classId: String,
    val className: String,
    val safeCount: Int,
    val missingCount: Int,
    val injuredCount: Int,
    val totalStudents: Int
)

data class DrillReport(
    val reportId: String,
    val drillId: String,
    val title: String,
    val disasterType: DisasterType,
    val schoolId: String,
    val classId: String,
    val durationSeconds: Long,
    val safeCount: Int,
    val missingCount: Int,
    val injuredCount: Int,
    val totalStudents: Int,
    val timestamp: String,
    val corsVerifiedRoutesUsed: List<String>,
    val summaryText: String
)

data class EmergencyKitItem(
    val id: String,
    val title: String,
    val description: String,
    val isPacked: Boolean = false
)

data class FirstAidGuide(
    val id: String,
    val title: String,
    val isAdultOnly: Boolean = false,
    val isUnverified: Boolean = false,
    val instructions: List<String>
)
