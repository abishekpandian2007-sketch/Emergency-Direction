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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.ui.components.ButtonGroupItem
import com.team.emergencydirection.ui.components.ExpressiveButton
import com.team.emergencydirection.ui.components.ExpressiveButtonGroup

enum class AdminTab(val title: String, val icon: String) {
    SURVEY("CORS Survey", "📡"),
    BUILDER("Plan Builder", "📋"),
    PLANS("Active Plans", "🚨")
}

/**
 * Expressive Admin Evacuation Command Screen.
 * Admin Flow: Survey Points -> Mark Routes -> Create Plan -> Activate Plan -> View Reports.
 */
@Composable
fun AdminPanelScreen(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onAddAssemblyPoint: (AssemblyPoint) -> Unit,
    onAddSafeRoute: (SafeRoute) -> Unit,
    onMarkBlockedPath: (BlockedPath) -> Unit,
    onSavePlan: (EvacuationPlan) -> Unit,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(AdminTab.SURVEY) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Command Header
        Text(
            text = "ADMIN EVACUATION COMMAND",
            color = MaterialTheme.colorScheme.error,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "CORS Surveying & Disaster Plan Management",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Expressive Segmented View Selector
        ExpressiveButtonGroup(
            items = listOf(
                ButtonGroupItem(AdminTab.SURVEY, "RTK Survey", "📡"),
                ButtonGroupItem(AdminTab.BUILDER, "Plan Builder", "📋"),
                ButtonGroupItem(AdminTab.PLANS, "Plans (${evacuationPlans.size})", "🚨")
            ),
            selectedItem = selectedTab,
            onItemSelected = { selectedTab = it },
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedContentColor = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (selectedTab) {
            AdminTab.SURVEY -> CorsSurveyToolView(
                onAddAssemblyPoint = onAddAssemblyPoint
            )
            AdminTab.BUILDER -> EvacuationPlanBuilderView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                onSavePlan = onSavePlan
            )
            AdminTab.PLANS -> ActivePlansListView(
                evacuationPlans = evacuationPlans,
                onTogglePlanActive = onTogglePlanActive
            )
        }
    }
}

@Composable
fun CorsSurveyToolView(
    onAddAssemblyPoint: (AssemblyPoint) -> Unit
) {
    var pointName by remember { mutableStateOf("") }
    var selectedSource by remember { mutableStateOf(PositionSource.RTK_RECEIVER) }
    var selectedFixType by remember { mutableStateOf(FixType.RTK_FIXED) }
    var accuracyMeters by remember { mutableStateOf("0.03") }
    var isSaving by remember { mutableStateOf(false) }

    val currentCoord = remember(selectedSource, selectedFixType, accuracyMeters) {
        CorsCoordinate(
            latitude = 28.6142,
            longitude = 77.2095,
            elevationMeters = 216.0,
            accuracyMeters = accuracyMeters.toDoubleOrNull() ?: 0.03,
            fixType = selectedFixType,
            source = selectedSource,
            timestamp = "Just Now"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📡 RTK Hardware / Input Source",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ExpressiveButtonGroup(
                        items = listOf(
                            ButtonGroupItem(PositionSource.RTK_RECEIVER, "External RTK", "📡"),
                            ButtonGroupItem(PositionSource.PHONE_GPS, "Phone GPS", "📱"),
                            ButtonGroupItem(PositionSource.SIMULATED, "Simulated", "🎮")
                        ),
                        selectedItem = selectedSource,
                        onItemSelected = {
                            selectedSource = it
                            if (it == PositionSource.RTK_RECEIVER) {
                                selectedFixType = FixType.RTK_FIXED
                                accuracyMeters = "0.03"
                            } else if (it == PositionSource.PHONE_GPS) {
                                selectedFixType = FixType.SINGLE
                                accuracyMeters = "8.50"
                            }
                        }
                    )

                    if (selectedSource == PositionSource.RTK_RECEIVER) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "RTK Solution Quality Fix:",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ExpressiveButtonGroup(
                            items = listOf(
                                ButtonGroupItem(FixType.RTK_FIXED, "RTK FIXED (0.03m)", "✅"),
                                ButtonGroupItem(FixType.RTK_FLOAT, "RTK FLOAT (0.45m)", "⚠️")
                            ),
                            selectedItem = selectedFixType,
                            onItemSelected = {
                                selectedFixType = it
                                accuracyMeters = if (it == FixType.RTK_FIXED) "0.03" else "0.45"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live CORS Quality Check Badge
                    Surface(
                        color = when {
                            currentCoord.source == PositionSource.SIMULATED -> MaterialTheme.colorScheme.surfaceVariant
                            currentCoord.isCorsVerified -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "SURVEY QUALITY VERIFICATION:",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentCoord.qualityLabel,
                                color = when {
                                    currentCoord.source == PositionSource.SIMULATED -> MaterialTheme.colorScheme.onSurface
                                    currentCoord.isCorsVerified -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onTertiaryContainer
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!currentCoord.isCorsVerified && currentCoord.source != PositionSource.SIMULATED) {
                                Text(
                                    text = "⚠️ Quality Rule: Only real RTK Fixed solutions are saved as CORS Verified.",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Mark Assembly Point or Safe Route",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = pointName,
                        onValueChange = { pointName = it },
                        label = { Text("Assembly Point / Route Name") },
                        placeholder = { Text("e.g. East Ground Area C") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Record CORS Verified Point",
                        onClick = {
                            if (pointName.isNotBlank()) {
                                isSaving = true
                                onAddAssemblyPoint(
                                    AssemblyPoint(
                                        pointId = "point-${pointName.hashCode()}",
                                        name = pointName,
                                        location = currentCoord,
                                        capacity = 300,
                                        currentOccupancy = 0,
                                        facilities = listOf("Water", "First Aid Kit", "CORS Beacon"),
                                        coordinatorName = "Admin On Duty",
                                        coordinatorPhone = "+91 99000 00000"
                                    )
                                )
                                pointName = ""
                                isSaving = false
                            }
                        },
                        isLoading = isSaving,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun EvacuationPlanBuilderView(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    onSavePlan: (EvacuationPlan) -> Unit
) {
    var planTitle by remember { mutableStateOf("") }
    var selectedDisaster by remember { mutableStateOf(DisasterType.FLOOD) }
    var selectedPoint by remember { mutableStateOf(assemblyPoints.firstOrNull()?.pointId ?: "") }
    var selectedRoute by remember { mutableStateOf(safeRoutes.firstOrNull()?.routeId ?: "") }
    var isSaving by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Create Disaster Evacuation Plan",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = { planTitle = it },
                        label = { Text("Plan Title") },
                        placeholder = { Text("e.g. Monsoon Flood Evacuation Plan") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Target Natural Disaster Type:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))

                    ExpressiveButtonGroup(
                        items = DisasterType.entries.map { type ->
                            ButtonGroupItem(type, type.label.substringBefore(" "), "🚨")
                        },
                        selectedItem = selectedDisaster,
                        onItemSelected = { selectedDisaster = it }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ExpressiveButton(
                        text = "Save & Register Evacuation Plan",
                        onClick = {
                            if (planTitle.isNotBlank()) {
                                isSaving = true
                                onSavePlan(
                                    EvacuationPlan(
                                        planId = "plan-${planTitle.hashCode()}",
                                        schoolId = "school-springfield-01",
                                        disasterType = selectedDisaster,
                                        title = planTitle,
                                        primaryAssemblyPointId = selectedPoint.ifBlank { assemblyPoints.firstOrNull()?.pointId ?: "" },
                                        primaryRouteId = selectedRoute.ifBlank { safeRoutes.firstOrNull()?.routeId ?: "" },
                                        blockedPathIds = blockedPaths.map { it.pathId },
                                        isActive = false,
                                        isDrillMode = false
                                    )
                                )
                                planTitle = ""
                                isSaving = false
                            }
                        },
                        isLoading = isSaving,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ActivePlansListView(
    evacuationPlans: List<EvacuationPlan>,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(evacuationPlans) { plan ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = plan.disasterType.label,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = plan.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = "Status: ${if (plan.isActive) "ACTIVE" else "Inactive"}",
                            color = if (plan.isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = plan.isActive,
                        onCheckedChange = { onTogglePlanActive(plan.planId, it) }
                    )
                }
            }
        }
    }
}
