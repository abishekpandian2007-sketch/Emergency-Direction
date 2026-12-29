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

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedTab by remember { mutableStateOf(0) } // 0: CORS Survey Tool, 1: Plan Builder, 2: Active Plans

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(16.dp)
    ) {
        // Top Header
        Text(
            text = "ADMIN EVACUATION COMMAND",
            color = Color(0xFFEF4444),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "CORS Surveying & Disaster Plan Management",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Section Tabs
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF1E293B),
            contentColor = Color.White
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("RTK/CORS Survey", fontSize = 11.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Plan Builder", fontSize = 11.sp) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Active Plans (${evacuationPlans.size})", fontSize = 11.sp) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> CorsSurveyToolView(
                onAddAssemblyPoint = onAddAssemblyPoint,
                onAddSafeRoute = onAddSafeRoute
            )
            1 -> EvacuationPlanBuilderView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                onSavePlan = onSavePlan
            )
            2 -> ActivePlansListView(
                evacuationPlans = evacuationPlans,
                onTogglePlanActive = onTogglePlanActive
            )
        }
    }
}

@Composable
fun CorsSurveyToolView(
    onAddAssemblyPoint: (AssemblyPoint) -> Unit,
    onAddSafeRoute: (SafeRoute) -> Unit
) {
    var pointName by remember { mutableStateOf("") }
    var selectedSource by remember { mutableStateOf(PositionSource.RTK_RECEIVER) }
    var selectedFixType by remember { mutableStateOf(FixType.RTK_FIXED) }
    var accuracyMeters by remember { mutableStateOf("0.03") }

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
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📡 RTK Hardware / Input Source",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = selectedSource == PositionSource.RTK_RECEIVER,
                            onClick = {
                                selectedSource = PositionSource.RTK_RECEIVER
                                selectedFixType = FixType.RTK_FIXED
                                accuracyMeters = "0.03"
                            },
                            label = { Text("External RTK Receiver", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedSource == PositionSource.PHONE_GPS,
                            onClick = {
                                selectedSource = PositionSource.PHONE_GPS
                                selectedFixType = FixType.SINGLE
                                accuracyMeters = "8.50"
                            },
                            label = { Text("Phone Location", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedSource == PositionSource.SIMULATED,
                            onClick = {
                                selectedSource = PositionSource.SIMULATED
                                selectedFixType = FixType.MANUAL
                                accuracyMeters = "0.05"
                            },
                            label = { Text("Simulated Demo", fontSize = 11.sp) }
                        )
                    }

                    if (selectedSource == PositionSource.RTK_RECEIVER) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "RTK Fix Solution Quality:",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = selectedFixType == FixType.RTK_FIXED,
                                onClick = {
                                    selectedFixType = FixType.RTK_FIXED
                                    accuracyMeters = "0.03"
                                },
                                label = { Text("RTK FIXED (0.03m)", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = selectedFixType == FixType.RTK_FLOAT,
                                onClick = {
                                    selectedFixType = FixType.RTK_FLOAT
                                    accuracyMeters = "0.45"
                                },
                                label = { Text("RTK FLOAT (0.45m)", fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Quality Check Badge
                    Surface(
                        color = when {
                            currentCoord.source == PositionSource.SIMULATED -> Color(0xFF334155)
                            currentCoord.isCorsVerified -> Color(0xFF10B981).copy(alpha = 0.2f)
                            else -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "SURVEY QUALITY VERIFICATION:",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentCoord.qualityLabel,
                                color = when {
                                    currentCoord.source == PositionSource.SIMULATED -> Color(0xFFCBD5E1)
                                    currentCoord.isCorsVerified -> Color(0xFF34D399)
                                    else -> Color(0xFFFBBF24)
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!currentCoord.isCorsVerified && currentCoord.source != PositionSource.SIMULATED) {
                                Text(
                                    text = "⚠️ Quality Rule: Only real RTK Fixed solutions are saved as CORS Verified.",
                                    color = Color(0xFFF87171),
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
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Mark Assembly Point or Safe Route",
                        color = Color.White,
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
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (pointName.isNotBlank()) {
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
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Record CORS Assembly Point", color = Color.White, fontWeight = FontWeight.Bold)
                    }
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Create Disaster Evacuation Plan",
                        color = Color.White,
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
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Target Natural Disaster Type:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DisasterType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedDisaster == type,
                                onClick = { selectedDisaster = type },
                                label = { Text(type.label.substringBefore(" "), fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (planTitle.isNotBlank()) {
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
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save & Register Evacuation Plan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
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
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp)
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
                            color = Color(0xFFEF4444).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = plan.disasterType.label,
                                color = Color(0xFFF87171),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = plan.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = "Status: ${if (plan.isActive) "ACTIVE" else "Inactive"}",
                            color = if (plan.isActive) Color(0xFF10B981) else Color(0xFF94A3B8),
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
