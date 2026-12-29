package com.team.emergencydirection.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.theme.AppThemeMode
import com.team.emergencydirection.ui.theme.MaterialExpressiveTheme

enum class AdminTab(val label: String) {
    BROADCAST("Broadcast"),
    LIVE_MONITOR("Live Monitor"),
    DRILLS("Drills & Reports")
}

/**
 * Material 3 Expressive Admin Evacuation Command Hub Screen.
 * Modern Tabbed layout for Alert Broadcasting, Live SOS Monitoring, and Drill Management.
 */
@Composable
fun AdminPanelScreen(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onAddAssemblyPoint: (AssemblyPoint) -> Unit = {},
    onAddSafeRoute: (SafeRoute) -> Unit = {},
    onMarkBlockedPath: (BlockedPath) -> Unit = {},
    onSavePlan: (EvacuationPlan) -> Unit = {},
    onTogglePlanActive: (String, Boolean) -> Unit = { _, _ -> }
) {
    var selectedTab by remember { mutableStateOf(AdminTab.BROADCAST) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ADMIN COMMAND HUB",
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Evacuation Administration",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Segmented Material 3 TabRow
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                AdminTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                AdminTab.BROADCAST -> BroadcastAlertView()
                AdminTab.LIVE_MONITOR -> LiveMonitorView()
                AdminTab.DRILLS -> DrillsManagementView()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BroadcastAlertView() {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSeverity by remember { mutableStateOf(SeverityLevel.RED) }
    var showConfirmSheet by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "SELECT SEVERITY LEVEL",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedSeverity == SeverityLevel.RED,
                    onClick = { selectedSeverity = SeverityLevel.RED },
                    label = { Text("Critical Emergency", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.error, selectedLabelColor = Color.White)
                )
                FilterChip(
                    selected = selectedSeverity == SeverityLevel.ORANGE,
                    onClick = { selectedSeverity = SeverityLevel.ORANGE },
                    label = { Text("Warning / Drill", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.tertiary, selectedLabelColor = Color.White)
                )
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Alert Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Instructions & Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            ExpressiveButton(
                text = "Broadcast to Campus ➔",
                onClick = { showConfirmSheet = true },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White
            )
        }
    }

    if (showConfirmSheet) {
        ModalBottomSheet(onDismissRequest = { showConfirmSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = "Broadcast", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Confirm Campus Broadcast",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "This will immediately push high-priority notifications to all student and staff devices.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                Button(
                    onClick = { showConfirmSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("YES, BROADCAST NOW", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { showConfirmSheet = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun LiveMonitorView() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("Active SOS", "1", MaterialTheme.colorScheme.error, Modifier.weight(1f))
                MetricCard("Campus Safe %", "85%", Color(0xFF10B981), Modifier.weight(1f))
                MetricCard("Evacuating", "142", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ACTIVE SOS DISTRESS SIGNALS",
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Warning, contentDescription = "SOS", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Meena Joshi", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Grade 10-A · Trapped / Collapse", color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text("Lat: 28.6142, Lng: 77.2081", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
                    }
                    Icon(Icons.Rounded.Map, contentDescription = "Locate", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun DrillsManagementView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Campaign, contentDescription = "Drill", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.tertiary)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No Active Drills",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Initiate a campus-wide evacuation drill to test readiness.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        ExpressiveButton(
            text = "Start Evacuation Drill",
            onClick = { /* Start Drill Logic */ },
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary
        )
    }
}

@Composable
private fun MetricCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = value, color = accentColor, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Preview(name = "1. Light Theme", showSystemUi = true)
@Composable
fun AdminPanelPreviewLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        AdminPanelScreen(emptyList(), emptyList(), emptyList(), emptyList())
    }
}

@Preview(name = "2. Dark Theme", showSystemUi = true)
@Composable
fun AdminPanelPreviewDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        AdminPanelScreen(emptyList(), emptyList(), emptyList(), emptyList())
    }
}
