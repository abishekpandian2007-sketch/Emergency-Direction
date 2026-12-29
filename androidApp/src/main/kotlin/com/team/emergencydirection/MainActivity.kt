package com.team.emergencydirection

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.team.emergencydirection.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Process Notification Launch Extras (Deep Linking from Closed App State)
        val alertId = intent?.getStringExtra("EXTRA_ALERT_ID")
        val targetScreen = intent?.getStringExtra("EXTRA_TARGET_SCREEN")

        // Initialize Notification Channels
        EmergencyMessagingService().createNotificationChannels(this)

        setContent {
            App(
                initialTargetScreen = targetScreen,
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
