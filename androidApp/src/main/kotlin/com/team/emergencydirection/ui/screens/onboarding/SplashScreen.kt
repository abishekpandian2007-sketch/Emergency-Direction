package com.team.emergencydirection.ui.screens.onboarding

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.R
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Strict 5-Second Animated Splash Screen.
 * Runs for exactly 5000ms with single-fire guard and true edge-to-edge #0E1118 cover.
 */
@Composable
fun SplashScreen(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSplashFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val isDark = remember(themeMode, systemDark) {
        when (themeMode) {
            AppThemeMode.LIGHT -> false
            AppThemeMode.DARK -> true
            AppThemeMode.SYSTEM -> systemDark
        }
    }

    // Strict 5-second cap with single-fire guard
    var hasFinished by remember { mutableStateOf(false) }

    fun finishSplash() {
        if (!hasFinished) {
            hasFinished = true
            onSplashFinished()
        }
    }

    LaunchedEffect(Unit) {
        delay(5000L)
        finishSplash()
    }

    val backgroundColor = if (isDark) Color(0xFF0E1118) else Color(0xFFF7F5F0)
    val titleColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF10233F)
    val subtitleColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    val isAnimationDisabled = remember {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    val logoScale = remember { Animatable(if (isAnimationDisabled) 1f else 0f) }
    val needleRotation = remember { Animatable(if (isAnimationDisabled) 45f else 0f) }
    val ringScale = remember { Animatable(1f) }
    val ringAlpha = remember { Animatable(0f) }
    val logoOffsetY = remember { Animatable(if (isAnimationDisabled) -32f else 0f) }
    val textAlpha = remember { Animatable(if (isAnimationDisabled) 1f else 0f) }

    LaunchedEffect(isAnimationDisabled) {
        if (isAnimationDisabled) {
            delay(1000L)
            finishSplash()
            return@LaunchedEffect
        }

        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.75f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        delay(600L)

        launch {
            needleRotation.animateTo(
                targetValue = 405f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }
        delay(1200L)

        launch {
            ringAlpha.snapTo(0.6f)
            launch {
                ringScale.animateTo(
                    targetValue = 1.6f,
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                ringAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
                )
            }
        }
        delay(600L)

        launch {
            logoOffsetY.animateTo(
                targetValue = -32f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
        launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
    }

    // True edge-to-edge container filling behind both status bar and navigation bar
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, logoOffsetY.value.dp.roundToPx()) }
                    .scale(logoScale.value),
                contentAlignment = Alignment.Center
            ) {
                if (ringAlpha.value > 0f) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .scale(ringScale.value)
                            .alpha(ringAlpha.value)
                            .background(
                                color = if (isDark) Color(0xFFE53935) else Color(0xFFE85A4C),
                                shape = CircleShape
                            )
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_splash_logo_base),
                    contentDescription = "Compass Base",
                    modifier = Modifier.size(140.dp)
                )

                Image(
                    painter = painterResource(id = R.drawable.ic_splash_logo_needle),
                    contentDescription = "Compass Needle",
                    modifier = Modifier
                        .size(140.dp)
                        .rotate(needleRotation.value)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(0, logoOffsetY.value.dp.roundToPx()) }
                    .alpha(textAlpha.value)
            ) {
                Text(
                    text = "Emergency Direction",
                    color = titleColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Evacuation & SOS Assistance",
                    color = subtitleColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(name = "1. Splash Screen Light")
@Composable
fun PreviewSplashScreenLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        SplashScreen(themeMode = AppThemeMode.LIGHT)
    }
}

@Preview(name = "2. Splash Screen Dark")
@Composable
fun PreviewSplashScreenDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        SplashScreen(themeMode = AppThemeMode.DARK)
    }
}
