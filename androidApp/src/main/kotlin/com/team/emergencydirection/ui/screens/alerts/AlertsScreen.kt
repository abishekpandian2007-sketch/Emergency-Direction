package com.team.emergencydirection.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

enum class AlertFilter(val label: String) {
    ALL("All Alerts"),
    CRITICAL("Critical"),
    DRILLS("Drills"),
    RESOLVED("Resolved")
}

/**
 * Material 3 Expressive Alerts Screen.
 * Features:
 * - Expressive filter chip row with counts.
 * - Hero pinned critical alert banner.
 * - Redesigned alert cards with tonal surfaces, severity badges, vector icons, and unread indicators.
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
            AlertFilter.CRITICAL -> alerts.filter { it.severity == SeverityLevel.RED && it.isActive }
            AlertFilter.DRILLS -> alerts.filter { it.title.contains("Drill", ignoreCase = true) }
            AlertFilter.RESOLVED -> alerts.filter { !it.isActive }
        }
    }

    val criticalAlerts = remember(alerts) {
        alerts.filter { it.severity == SeverityLevel.RED && it.isActive }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "DISASTER ALERTS & NOTICES",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Campus Emergency Bulletin",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Filter Chips Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                AlertFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        AlertFilter.ALL -> alerts.size
                        AlertFilter.CRITICAL -> alerts.count { it.severity == SeverityLevel.RED && it.isActive }
                        AlertFilter.DRILLS -> alerts.count { it.title.contains("Drill", ignoreCase = true) }
                        AlertFilter.RESOLVED -> alerts.count { !it.isActive }
                    }

                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(filter.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                if (count > 0 && filter == AlertFilter.CRITICAL) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.error,
                                        shape = CircleShape,
                                        modifier = Modifier.size(16.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(count.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Pinned Hero Critical Alert Banner (Only shows in 'All' or 'Critical' if active)
            if (criticalAlerts.isNotEmpty() && (selectedFilter == AlertFilter.ALL || selectedFilter == AlertFilter.CRITICAL)) {
                item {
                    Text(
                        text = "URGENT ACTION REQUIRED",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    criticalAlerts.take(1).forEach { alert ->
                        HeroAlertCard(alert, onClick = { onSelectAlert(alert) })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (filteredAlerts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Empty",
                                tint = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No matching notices",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = if (selectedFilter == AlertFilter.ALL) "ALL ALERTS" else selectedFilter.label.uppercase(),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Exclude the pinned hero alert from the general list if we are showing 'All'
                val listAlerts = if (selectedFilter == AlertFilter.ALL && criticalAlerts.isNotEmpty()) {
                    filteredAlerts.filter { it.alertId != criticalAlerts.first().alertId }
                } else {
                    filteredAlerts
                }

                items(listAlerts) { alert ->
                    StandardAlertCard(alert, onClick = { onSelectAlert(alert) })
                }
            }
        }
    }
}

@Composable
private fun HeroAlertCard(alert: DisasterAlert, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.error,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = "Critical", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = alert.severity.label,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = alert.timestamp,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = alert.title,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = alert.description,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f),
                fontSize = 13.sp,
                maxLines = 2,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            Surface(
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.15f),
                shape = CircleShape
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Read Critical Instructions",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "View", tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StandardAlertCard(alert: DisasterAlert, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Severity Icon Badge
            val badgeColor = when {
                !alert.isActive -> Color(0xFF10B981) // Green (Resolved)
                alert.severity == SeverityLevel.RED -> MaterialTheme.colorScheme.error
                alert.severity == SeverityLevel.ORANGE -> Color(0xFFF59E0B) // Amber
                else -> MaterialTheme.colorScheme.primary
            }

            val badgeIcon = when {
                !alert.isActive -> Icons.Rounded.Info
                alert.title.contains("Drill", ignoreCase = true) -> Icons.Rounded.Campaign
                alert.severity == SeverityLevel.RED -> Icons.Rounded.ErrorOutline
                else -> Icons.Rounded.WarningAmber
            }

            Surface(
                color = badgeColor.copy(alpha = 0.15f),
                shape = CircleShape,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = badgeIcon, contentDescription = "Severity", tint = badgeColor, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (alert.isActive) "Active Notice" else "Resolved",
                        color = if (alert.isActive) badgeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (alert.isActive) {
                            Icon(Icons.Rounded.Circle, contentDescription = "Unread", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(8.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = alert.timestamp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = alert.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = alert.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    maxLines = 2,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(name = "Alerts Screen Preview - Light")
@Composable
fun AlertsScreenPreviewLight() {
    val sampleAlerts = listOf(
        DisasterAlert("1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Rising water levels near Riverside District. Evacuate to higher ground.", listOf(), "11:40 AM", 0.4),
        DisasterAlert("2", DisasterType.EARTHQUAKE, "Scheduled Evacuation Drill", SeverityLevel.ORANGE, "Mandatory earthquake drill tomorrow at 10 AM.", listOf(), "09:15 AM", 1.2),
        DisasterAlert("3", DisasterType.CYCLONE, "Storm Watch Ended", SeverityLevel.YELLOW, "The severe weather system has passed. Campus operations returning to normal.", listOf(), "Yesterday", 0.0, isActive = false)
    )
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        Surface {
            AlertsScreen(alerts = sampleAlerts, onSelectAlert = {})
        }
    }
}

@Preview(name = "Alerts Screen Preview - Dark")
@Composable
fun AlertsScreenPreviewDark() {
    val sampleAlerts = listOf(
        DisasterAlert("1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Rising water levels near Riverside District. Evacuate to higher ground.", listOf(), "11:40 AM", 0.4)
    )
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        Surface {
            AlertsScreen(alerts = sampleAlerts, onSelectAlert = {})
        }
    }
}
