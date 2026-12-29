package com.team.emergencydirection

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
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

        // Full Android 16 Edge-to-Edge configuration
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        super.onCreate(savedInstanceState)

        val alertId = intent?.getStringExtra("EXTRA_ALERT_ID")
        val targetScreen = intent?.getStringExtra("EXTRA_TARGET_SCREEN")
        val isEmergencyLaunch = alertId != null || targetScreen == "MAP"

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
