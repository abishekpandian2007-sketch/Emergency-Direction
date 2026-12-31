package com.team.emergencydirection.simulation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.domain.model.GeoPoint
import com.team.emergencydirection.domain.model.HazardZone
import com.team.emergencydirection.domain.model.RecommendedShelterType
import com.team.emergencydirection.domain.model.WeatherAlertSeverity
import com.team.emergencydirection.domain.model.WeatherEmergencyAlert
import com.team.emergencydirection.domain.model.WeatherHazardType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SimulationState(
    val isSimulationActive: Boolean = false,
    val simulatedAlert: WeatherEmergencyAlert? = null,
    val simulatedHazard: HazardZone? = null,
    val isSimulatedOffline: Boolean = false,
    val isSimulatingNavigation: Boolean = false,
    val simulatedUserLocation: GeoPoint? = null
)

object EmergencySimulatorController {
    private val _simulationState = MutableStateFlow(SimulationState())
    val simulationState: StateFlow<SimulationState> = _simulationState.asStateFlow()

    fun triggerSimulatedWeatherAlert() {
        val alert = WeatherEmergencyAlert(
            id = "sim-weather-1",
            title = "THUNDERSTORM & CYCLONE WARNING",
            description = "Severe lightning and 65 km/h gusts detected in campus sector. Proceed immediately to reinforced indoor assembly shelter.",
            severity = WeatherAlertSeverity.WARNING,
            hazardType = WeatherHazardType.THUNDERSTORM,
            recommendedShelterType = RecommendedShelterType.INDOOR_REINFORCED,
            effectiveFromMillis = System.currentTimeMillis(),
            expiresAtMillis = System.currentTimeMillis() + 3600000L,
            actionInstructions = listOf(
                "Move to South Auditorium Indoor Shield B.",
                "Stay clear of tall trees and glass corridors.",
                "Keep emergency notifications active."
            )
        )
        _simulationState.value = _simulationState.value.copy(
            isSimulationActive = true,
            simulatedAlert = alert
        )
    }

    fun injectSimulatedHazardZone() {
        val hazard = HazardZone(
            id = "sim-hazard-1",
            center = GeoPoint(28.6139, 77.2090),
            radiusMeters = 80.0,
            severity = "RED",
            label = "Simulated Debris & Flash Flood Barrier"
        )
        _simulationState.value = _simulationState.value.copy(
            isSimulationActive = true,
            simulatedHazard = hazard
        )
    }

    fun toggleOfflineSimulation() {
        _simulationState.value = _simulationState.value.copy(
            isSimulationActive = true,
            isSimulatedOffline = !_simulationState.value.isSimulatedOffline
        )
    }

    fun resetAllSimulations() {
        _simulationState.value = SimulationState()
    }
}

@Composable
fun SimulationActiveTopBanner(
    modifier: Modifier = Modifier,
    onReset: () -> Unit = { EmergencySimulatorController.resetAllSimulations() }
) {
    val state by EmergencySimulatorController.simulationState.collectAsState()

    AnimatedVisibility(visible = state.isSimulationActive, modifier = modifier) {
        Surface(
            color = Color(0xFFFBBF24),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = "Sim", tint = Color(0xFF291800), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DEMO SIMULATION ACTIVE",
                        color = Color(0xFF291800),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    onClick = onReset,
                    color = Color(0xFF291800),
                    shape = CircleShape
                ) {
                    Text(
                        text = "Reset",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencySimulatorBottomSheet(
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DRILL & DEMO SIMULATOR",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Non-Destructive Local Testing",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { EmergencySimulatorController.triggerSimulatedWeatherAlert() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Thunderstorm, contentDescription = "Weather", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simulate Severe Weather Alert")
                    }

                    OutlinedButton(
                        onClick = { EmergencySimulatorController.injectSimulatedHazardZone() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = "Hazard", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Inject Route Hazard Zone")
                    }

                    OutlinedButton(
                        onClick = { EmergencySimulatorController.toggleOfflineSimulation() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = "Offline", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Toggle Offline Simulation Mode")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    EmergencySimulatorController.resetAllSimulations()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset All Simulations", fontWeight = FontWeight.Bold)
            }
        }
    }
}
