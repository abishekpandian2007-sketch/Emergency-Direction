package com.team.emergencydirection.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Expressive SOS Emergency Trigger Component.
 * - Primary Action: Press and Hold for 1.5 seconds to dispatch emergency distress signal.
 * - Haptic feedback integration during hold and upon successful trigger.
 * - Zero Emojis (Vector Icons only).
 */
@Composable
fun ExpressiveSosButton(
    onSosTriggered: () -> Unit,
    modifier: Modifier = Modifier,
    isActiveState: Boolean = false,
    onCancelSos: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var isPressing by remember { mutableStateOf(false) }
    var pressProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPressing) {
        if (isPressing && !isActiveState) {
            pressProgress = 0f
            while (isPressing && pressProgress < 1f) {
                delay(50L) // Smoother progress update
                pressProgress += 0.033f // ~1.5 seconds to fill 100%
                if (pressProgress > 0.2f && (pressProgress * 100).toInt() % 15 == 0) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            if (pressProgress >= 1f) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onSosTriggered()
                isPressing = false
                pressProgress = 0f
            }
        } else {
            pressProgress = 0f
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActiveState) 1.5f else 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isActiveState) {
            Text(
                text = "SOS BROADCAST ACTIVE",
                color = Color(0xFFE53935),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(200.dp)
        ) {
            // Animated Radar Pulse
            if (isActiveState || isPressing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(pulseScale)
                        .background(Color(0xFFE53935).copy(alpha = pulseAlpha), CircleShape)
                )
            }

            // Progress Ring (Only shows when holding)
            if (!isActiveState) {
                CircularProgressIndicator(
                    progress = { pressProgress },
                    modifier = Modifier.size(170.dp),
                    color = Color(0xFFE53935),
                    strokeWidth = 10.dp,
                    trackColor = Color(0xFF7F1D1D).copy(alpha = 0.3f)
                )
            }

            // Main Hold Button
            Surface(
                color = if (isActiveState) Color.Transparent else Color(0xFFE53935),
                shape = CircleShape,
                shadowElevation = if (isActiveState) 0.dp else 12.dp,
                border = if (isActiveState) androidx.compose.foundation.BorderStroke(4.dp, Color(0xFFE53935)) else null,
                modifier = Modifier
                    .size(150.dp)
                    .pointerInput(isActiveState) {
                        if (!isActiveState) {
                            detectTapGestures(
                                onPress = {
                                    isPressing = true
                                    tryAwaitRelease()
                                    isPressing = false
                                }
                            )
                        }
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "SOS",
                        tint = if (isActiveState) Color(0xFFE53935) else Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SOS",
                        color = if (isActiveState) Color(0xFFE53935) else Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    if (!isActiveState) {
                        Text(
                            text = "HOLD 1.5s",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (isActiveState) {
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedButton(
                onClick = onCancelSos,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier.height(50.dp)
            ) {
                Text("Hold to Cancel SOS", fontWeight = FontWeight.Bold)
            }
        }
    }
}
@com.team.emergencydirection.ui.preview.ComponentPreviews
@Composable
fun ExpressiveSosButtonPreviewIdle() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme {
        Box(modifier = Modifier.padding(16.dp).background(Color(0xFF0E1118))) {
            ExpressiveSosButton(onSosTriggered = {})
        }
    }
}

@com.team.emergencydirection.ui.preview.ComponentPreviews
@Composable
fun ExpressiveSosButtonPreviewActive() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme {
        Box(modifier = Modifier.padding(16.dp).background(Color(0xFF0E1118))) {
            ExpressiveSosButton(onSosTriggered = {}, isActiveState = true)
        }
    }
}