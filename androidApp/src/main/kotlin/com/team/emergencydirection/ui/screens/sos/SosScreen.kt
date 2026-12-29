package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.ExpressiveSosButton

/**
 * Material 3 Expressive SOS Screen.
 * Features: Large hold button with progress ring, emergency types in 2x2 grid,
 * Call 112 always visible, accessible 1-tap with Confirm Dialog (prevents accidental sends),
 * and zero emojis.
 */
@Composable
fun SosScreen(
    onTriggerSos: (disasterType: DisasterType) -> Unit,
    onCallEmergency112: () -> Unit,
    onCancel: () -> Unit
) {
    var selectedReason by remember { mutableStateOf(DisasterType.FLOOD) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var sosSentMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EMERGENCY SOS COMMAND",
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Direct Alert to Teachers & Admins",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Emergency Reason 2x2 Grid
            Text(
                text = "Select Emergency Type:",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val gridItems = listOf(
                    DisasterType.FLOOD to "Flood Emergency",
                    DisasterType.EARTHQUAKE to "Trapped / Collapse",
                    DisasterType.CYCLONE to "Severe Storm / Wind",
                    DisasterType.LANDSLIDE to "Medical Assistance"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val type1 = gridItems[0].first
                    val label1 = gridItems[0].second
                    FilterChip(
                        selected = selectedReason == type1,
                        onClick = { selectedReason = type1 },
                        label = { Text(label1, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.error,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    val type2 = gridItems[1].first
                    val label2 = gridItems[1].second
                    FilterChip(
                        selected = selectedReason == type2,
                        onClick = { selectedReason = type2 },
                        label = { Text(label2, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.error,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val type3 = gridItems[2].first
                    val label3 = gridItems[2].second
                    FilterChip(
                        selected = selectedReason == type3,
                        onClick = { selectedReason = type3 },
                        label = { Text(label3, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.error,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    val type4 = gridItems[3].first
                    val label4 = gridItems[3].second
                    FilterChip(
                        selected = selectedReason == type4,
                        onClick = { selectedReason = type4 },
                        label = { Text(label4, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.error,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Large Hold SOS Button
            ExpressiveSosButton(
                onSosTriggered = {
                    onTriggerSos(selectedReason)
                    sosSentMessage = "SOS Distress Alert Dispatched to Springfield Teachers & Admins."
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Accessible 1-Tap Alternative Button with Confirmation Dialog
            OutlinedButton(
                onClick = { showConfirmDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .defaultMinSize(minHeight = 44.dp)
            ) {
                Text("1-Tap Accessible SOS (Requires Confirmation)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            if (sosSentMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = sosSentMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Call 112 Always Visible at Bottom
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCallEmergency112,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("CALL 112 EMERGENCY SERVICES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
        }
    }

    // Accessible 1-Tap SOS Confirmation Step Dialog (Prevents Accidental Sends)
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Emergency SOS Dispatch") },
            text = { Text("Are you sure you want to send a high-priority emergency distress signal for ${selectedReason.label}?") },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onTriggerSos(selectedReason)
                        sosSentMessage = "SOS Distress Alert Dispatched to Springfield Teachers & Admins."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Confirm SOS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Preview(name = "1. Light Theme")
@Composable
fun SosScreenPreviewLight() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme(themeMode = com.team.emergencydirection.ui.theme.AppThemeMode.LIGHT) {
        SosScreen(
            onTriggerSos = {},
            onCallEmergency112 = {},
            onCancel = {}
        )
    }
}

@Preview(name = "2. Dark Theme")
@Composable
fun SosScreenPreviewDark() {
    com.team.emergencydirection.ui.theme.MaterialExpressiveTheme(themeMode = com.team.emergencydirection.ui.theme.AppThemeMode.DARK) {
        SosScreen(
            onTriggerSos = {},
            onCallEmergency112 = {},
            onCancel = {}
        )
    }
}
