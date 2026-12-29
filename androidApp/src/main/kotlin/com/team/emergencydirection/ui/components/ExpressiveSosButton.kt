package com.team.emergencydirection.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Expressive SOS Emergency Trigger Component.
 * - Primary Action: Press and Hold for 3 seconds to dispatch emergency distress signal.
 * - Accessible Fallback: Explicit 1-Tap button for users unable to perform long presses.
 */
@Composable
fun ExpressiveSosButton(
    onSosTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressing by remember { mutableStateOf(false) }
    var pressProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPressing) {
        if (isPressing) {
            pressProgress = 0f
            while (isPressing && pressProgress < 1f) {
                delay(100L)
                pressProgress += 0.033f // ~3 seconds to fill 100%
            }
            if (pressProgress >= 1f) {
                onSosTriggered()
                isPressing = false
                pressProgress = 0f
            }
        } else {
            pressProgress = 0f
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Press and Hold Primary Circular SOS Button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(160.dp)
        ) {
            CircularProgressIndicator(
                progress = { pressProgress },
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFEF4444),
                strokeWidth = 8.dp,
                trackColor = Color(0xFF7F1D1D)
            )

            Surface(
                color = Color(0xFFEF4444), // STRICTLY RESERVED FOR SOS DANGER
                shape = CircleShape,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .size(136.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isPressing = true
                                tryAwaitRelease()
                                isPressing = false
                            }
                        )
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "🚨",
                        fontSize = 32.sp
                    )
                    Text(
                        text = "SOS",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "HOLD 3s",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Accessible Alternative 1-Tap SOS Button
        Button(
            onClick = onSosTriggered,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D)),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .fillMaxWidth(0.85f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("🚨", fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                Text(
                    text = "Accessible 1-Tap Emergency SOS",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
