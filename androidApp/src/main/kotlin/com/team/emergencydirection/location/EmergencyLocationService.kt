package com.team.emergencydirection.location

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.team.emergencydirection.MainActivity

/**
 * Android 16 Emergency Evacuation & SOS Active Location Service.
 * Runs as a foreground service with type location ONLY during active SOS alerts or evacuation navigation.
 * Validates FINE/COARSE location permissions prior to calling startForeground to prevent Android 14-16 SecurityException.
 */
class EmergencyLocationService : Service() {

    companion object {
        const val CHANNEL_ID = "emergency_location_channel"
        const val NOTIFICATION_ID = 2001
        const val ACTION_START = "ACTION_START_EMERGENCY_TRACKING"
        const val ACTION_STOP = "ACTION_STOP_EMERGENCY_TRACKING"
        const val EXTRA_IS_SOS = "EXTRA_IS_SOS"

        fun start(context: Context, isSos: Boolean = false) {
            val intent = Intent(context, EmergencyLocationService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_IS_SOS, isSos)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, EmergencyLocationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var liveLocationTracker: LiveLocationTracker? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        liveLocationTracker = LiveLocationTracker(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val isSos = intent.getBooleanExtra(EXTRA_IS_SOS, false)
                startEmergencyForegroundTracking(isSos)
            }
            ACTION_STOP -> {
                stopEmergencyForegroundTracking()
            }
        }
        return START_STICKY
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            this, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineGranted || coarseGranted
    }

    private fun startEmergencyForegroundTracking(isSos: Boolean) {
        if (!hasLocationPermission()) {
            stopSelf()
            return
        }

        val notification = buildEmergencyNotification(isSos)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            liveLocationTracker?.startTracking()
        } catch (e: Exception) {
            // Safety catch for Android 14-16 edge-cases
            stopSelf()
        }
    }

    private fun stopEmergencyForegroundTracking() {
        liveLocationTracker?.stopTracking()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun buildEmergencyNotification(isSos: Boolean): Notification {
        val appIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("EXTRA_TARGET_SCREEN", "MAP")
        }
        val pendingAppIntent = PendingIntent.getActivity(
            this, 0, appIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, EmergencyLocationService::class.java).apply {
            action = ACTION_STOP
        }
        val pendingStopIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isSos) "🚨 ACTIVE EMERGENCY SOS RESCUE BEACON" else "📍 Active Evacuation GPS Navigation"
        val text = if (isSos) "Broadcasting exact CORS coordinates to school emergency command" else "Tracking live position to designated safe assembly point"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setContentIntent(pendingAppIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop Tracking", pendingStopIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Emergency Location Tracking",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Live high-precision location updates during emergency evacuations"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
