package com.team.emergencydirection

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * Android Firebase Cloud Messaging Push Service for Emergency Direction alerts.
 * Configures 3 notification channels (Emergency Alerts, Drills, Updates)
 * and dispatches PendingIntents that launch MainActivity directly to the active alert & route.
 */
class EmergencyMessagingService {

    companion object {
        const val CHANNEL_EMERGENCY_ALERTS = "emergency_alerts_channel"
        const val CHANNEL_DRILLS = "drills_channel"
        const val CHANNEL_UPDATES = "updates_channel"
    }

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val emergencyChannel = NotificationChannel(
                CHANNEL_EMERGENCY_ALERTS,
                "School Disaster Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-priority natural disaster evacuation warnings"
                enableVibration(true)
            }

            val drillsChannel = NotificationChannel(
                CHANNEL_DRILLS,
                "Evacuation Drills",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timed evacuation drills clearly marked [DRILL]"
                enableVibration(true)
            }

            val updatesChannel = NotificationChannel(
                CHANNEL_UPDATES,
                "Campus Evacuation Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General campus safety and assembly point updates"
            }

            notificationManager.createNotificationChannel(emergencyChannel)
            notificationManager.createNotificationChannel(drillsChannel)
            notificationManager.createNotificationChannel(updatesChannel)
        }
    }

    fun showEmergencyNotification(
        context: Context,
        title: String,
        message: String,
        alertId: String = "alert-flood-01",
        isDrill: Boolean = false,
        channelId: String = if (isDrill) CHANNEL_DRILLS else CHANNEL_EMERGENCY_ALERTS
    ) {
        createNotificationChannels(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val displayTitle = if (isDrill && !title.contains("[DRILL]")) "[DRILL] $title" else title

        // Deep Link PendingIntent launching MainActivity directly to the active alert & map route
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("EXTRA_ALERT_ID", alertId)
            putExtra("EXTRA_TARGET_SCREEN", "MAP")
            putExtra("EXTRA_IS_DRILL", isDrill)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            alertId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_emergency)
            .setContentTitle(displayTitle)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(alertId.hashCode(), notification)
    }
}
