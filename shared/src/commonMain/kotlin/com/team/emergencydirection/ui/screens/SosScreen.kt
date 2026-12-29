package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.ui.components.ButtonGroupItem
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.ExpressiveButtonGroup
import com.team.emergencydirection.ui.components.ExpressiveSosButton

@Composable
fun SosScreen(
    isDemoMode: Boolean = true,
    onTriggerSos: (disasterType: DisasterType) -> Unit,
    onCallEmergency112: () -> Unit,
    onCancel: () -> Unit
) {
    var selectedReason by remember { mutableStateOf(DisasterType.FLOOD) }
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
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (isDemoMode) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "🎮 DEMO MODE: SOS dispatch to teachers & admins is SIMULATED.",
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Reason Selector
            Text(
                text = "Select Emergency Type:",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            ExpressiveButtonGroup(
                items = DisasterType.entries.map { type ->
                    ButtonGroupItem(type, type.label.substringBefore(" "), "🚨")
                },
                selectedItem = selectedReason,
                onItemSelected = { selectedReason = it },
                selectedContainerColor = MaterialTheme.colorScheme.error,
                selectedContentColor = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // SOS Press and Hold Trigger
            ExpressiveSosButton(
                onSosTriggered = {
                    onTriggerSos(selectedReason)
                    sosSentMessage = "🚨 SOS Distress Alert Dispatched (${if (isDemoMode) "SIMULATED DEMO" else "LIVE"}) to Springfield Teachers & Admins."
                }
            )

            if (sosSentMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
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

        // Bottom Actions: Call 112 & Cancel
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
                Text("📞 CALL 112 EMERGENCY SERVICES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
}
