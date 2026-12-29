package com.team.emergencydirection

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.team.emergencydirection.ui.App

class MainActivity : ComponentActivity() {

    private var isAppReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        // Keep system splash screen until initial state is ready
        splashScreen.setKeepOnScreenCondition { !isAppReady }

        // Subtle, fast fade-out exit animation for seamless transition into Compose
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val fadeOut = ObjectAnimator.ofFloat(splashScreenView.iconView, View.ALPHA, 1f, 0f)
            fadeOut.interpolator = AnticipateInterpolator()
            fadeOut.duration = 200L
            fadeOut.doOnEnd { splashScreenView.remove() }
            fadeOut.start()
        }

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

        // Signal app readiness to dismiss system splash screen
        isAppReady = true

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

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
