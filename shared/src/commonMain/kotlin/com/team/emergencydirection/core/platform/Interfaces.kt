package com.team.emergencydirection.core.platform

import com.team.emergencydirection.model.DrillReport

interface PermissionManager {
    fun isLocationGranted(): Boolean
    fun isNotificationsGranted(): Boolean
    fun isGpsHardwareEnabled(): Boolean
    fun openAppSettings()
    fun openGpsSettings()
}

interface PdfReportExporter {
    fun generateReportText(report: DrillReport): String
}

interface PushTokenProvider {
    fun getPushToken(): String?
}

interface GoogleAuthProvider {
    suspend fun getGoogleIdToken(): Result<Pair<String, String>>
}
