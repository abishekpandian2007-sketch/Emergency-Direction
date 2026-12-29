package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

enum class AlertFilter(val label: String) {
    ALL("All Alerts"),
    NEARBY("Nearby"),
    WEATHER("Weather"),
    OFFICIAL("Official")
}

/**
 * Material 3 Expressive Alerts Screen.
 * Features: Disaster filter chips, compact alert list items with severity indicators,
 * and zero emojis.
 */
@Composable
fun AlertsScreen(
    alerts: List<DisasterAlert>,
    onSelectAlert: (DisasterAlert) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(AlertFilter.ALL) }

    val filteredAlerts = remember(alerts, selectedFilter) {
        when (selectedFilter) {
            AlertFilter.ALL -> alerts
            AlertFilter.NEARBY -> alerts.filter { it.distanceKm <= 1.0 }
            AlertFilter.WEATHER -> alerts.filter { it.disasterType.label.contains("Flood", ignoreCase = true) || it.disasterType.label.contains("Cyclone", ignoreCase = true) }
            AlertFilter.OFFICIAL -> alerts.filter { it.severity == SeverityLevel.RED }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "DISASTER ALERTS & BULLETIN",
            color = MaterialTheme.colorScheme.error,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Campus Emergency Notices",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Filter Chips Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            AlertFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label, fontSize = 11.sp) }
                )
            }
        }

        if (filteredAlerts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No active disaster alerts matching filter.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredAlerts) { alert ->
                    Card(
                        onClick = { onSelectAlert(alert) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (alert.isActive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = when (alert.severity) {
                                        SeverityLevel.RED -> MaterialTheme.colorScheme.error
                                        SeverityLevel.ORANGE -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.secondary
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = alert.severity.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = alert.timestamp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = alert.title,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = alert.description,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                maxLines = 2,
                                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                            )

                            Text(
                                text = "View Instructions ➔",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Alerts Screen Preview")
@Composable
fun AlertsScreenPreview() {
    val sampleAlerts = listOf(
        DisasterAlert("1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Rising water levels near Riverside District. Evacuate to higher ground.", listOf(), "11:40 AM", 0.4),
        DisasterAlert("2", DisasterType.EARTHQUAKE, "Earthquake Tremor Alert", SeverityLevel.ORANGE, "Mild tremors detected in district region.", listOf(), "09:15 AM", 1.2)
    )
    MaterialExpressiveTheme(useDarkTheme = true) {
        Surface {
            AlertsScreen(alerts = sampleAlerts, onSelectAlert = {})
        }
    }
}
