package com.team.emergencydirection.ui.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.R
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.theme.WayfindingMidnightDark
import com.team.emergencydirection.ui.theme.WayfindingNavy
import kotlinx.coroutines.delay

/**
 * Android 16 Material 3 Expressive In-App Splash Screen.
 * Supports LIGHT, DARK, and SYSTEM (Material You Dynamic Color) modes with zero flicker.
 */
@Composable
fun SplashScreen(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSplashFinished: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        delay(1200L) // 1.2s smooth session verification
        onSplashFinished()
    }

    val isDynamicMode = themeMode == AppThemeMode.SYSTEM

    Surface(
        color = when (themeMode) {
            AppThemeMode.LIGHT -> Color.White
            AppThemeMode.DARK -> WayfindingMidnightDark
            AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.background
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Adaptive Splash Emblem Container
                if (isDynamicMode) {
                    // Material You Dynamic Color Mode: Tonal Container with Tinted Monochrome Vector
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(160.dp)
                            .shadow(elevation = 6.dp, shape = CircleShape)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_splash_logo_monochrome),
                                contentDescription = "Emergency Direction Splash Icon",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(120.dp)
                            )
                        }
                    }
                } else {
                    // Light & Dark Modes: Full-color circular adaptive emblem
                    Surface(
                        color = Color.Transparent,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(160.dp)
                            .shadow(
                                elevation = if (themeMode == AppThemeMode.LIGHT) 8.dp else 12.dp,
                                shape = CircleShape,
                                spotColor = if (themeMode == AppThemeMode.DARK) Color.Red.copy(alpha = 0.5f) else Color.Black.copy(alpha = 0.2f)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_splash_logo),
                            contentDescription = "Emergency Direction Adaptive Emblem",
                            modifier = Modifier.size(160.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // App Title & Subtitle
                Text(
                    text = "Emergency Direction",
                    color = when (themeMode) {
                        AppThemeMode.LIGHT -> WayfindingNavy
                        AppThemeMode.DARK -> Color.White
                        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onBackground
                    },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Evacuation & SOS Assistance",
                    color = when (themeMode) {
                        AppThemeMode.LIGHT -> Color(0xFF475569)
                        AppThemeMode.DARK -> Color(0xFF94A3B8)
                        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Android 16 System Badge Indicator
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = CircleShape
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🤖 Android 16 API",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// COMPOSE PREVIEWS COVERING ALL 3 THEME STATES (LIGHT, DARK, SYSTEM DYNAMIC)
// -----------------------------------------------------------------------------

@Preview(name = "1. Splash Screen - Light Theme")
@Composable
fun PreviewSplashScreenLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        SplashScreen(themeMode = AppThemeMode.LIGHT)
    }
}

@Preview(name = "2. Splash Screen - Dark Theme")
@Composable
fun PreviewSplashScreenDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        SplashScreen(themeMode = AppThemeMode.DARK)
    }
}

@Preview(name = "3. Splash Screen - System (Dynamic Color)")
@Composable
fun PreviewSplashScreenSystem() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.SYSTEM) {
        SplashScreen(themeMode = AppThemeMode.SYSTEM)
    }
}
