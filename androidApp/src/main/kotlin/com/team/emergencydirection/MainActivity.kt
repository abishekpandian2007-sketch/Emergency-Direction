package com.team.emergencydirection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.team.emergencydirection.ui.App

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install native splash screen before onCreate
        installSplashScreen()

        // Theme-aware status & navigation bar edge-to-edge styling
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        super.onCreate(savedInstanceState)

        // Process Notification Launch Extras (Emergency Bypass Detection)
        val alertId = intent?.getStringExtra("EXTRA_ALERT_ID")
        val targetScreen = intent?.getStringExtra("EXTRA_TARGET_SCREEN")
        val isEmergencyLaunch = alertId != null || targetScreen == "MAP"

        // Initialize Notification Channels
        EmergencyMessagingService().createNotificationChannels(this)

        setContent {
            App(
                initialTargetScreen = targetScreen,
                isEmergencyLaunch = isEmergencyLaunch,
                onGoogleSignIn = {
                    AndroidGoogleAuthHelper(this@MainActivity).getGoogleIdToken()
                }
            )
        }
    }
}
