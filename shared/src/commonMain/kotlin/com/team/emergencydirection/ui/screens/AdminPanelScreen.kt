package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.ui.components.ExpressiveButton

enum class AdminTab(val label: String) {
    CREATE_ALERT("Broadcast Alert"),
    SURVEY_POINTS("Assembly Points"),
    ROUTES_PATHS("Routes & Paths"),
    ACTIVE_PLANS("Evacuation Plans")
}

/**
 * Expressive Admin Evacuation Command Hub Screen.
 * Allows Admins to create & edit:
 * 1. Disaster Alerts & custom step-by-step instructions.
 * 2. CORS Assembly Points.
 * 3. CORS Safe Routes & Blocked Hazard Paths.
 * 4. Evacuation Plans.
 */
@Composable
fun AdminPanelScreen(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onSendAlert: (DisasterAlert) -> Unit = {},
    onAddAssemblyPoint: (AssemblyPoint) -> Unit,
    onAddSafeRoute: (SafeRoute) -> Unit,
    onMarkBlockedPath: (BlockedPath) -> Unit,
    onSavePlan: (EvacuationPlan) -> Unit,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    var selectedTab by remember { mutableStateOf(AdminTab.CREATE_ALERT) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "ADMIN EVACUATION COMMAND HUB",
            color = MaterialTheme.colorScheme.error,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Campus Safety Management",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Segmented Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            AdminTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            AdminTab.CREATE_ALERT -> CreateAlertAdminView(onSendAlert = onSendAlert)
            AdminTab.SURVEY_POINTS -> AssemblyPointsAdminView(assemblyPoints = assemblyPoints, onAddAssemblyPoint = onAddAssemblyPoint)
            AdminTab.ROUTES_PATHS -> RoutesAndPathsAdminView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                onAddSafeRoute = onAddSafeRoute,
                onMarkBlockedPath = onMarkBlockedPath
            )
            AdminTab.ACTIVE_PLANS -> PlansAdminView(
                assemblyPoints = assemblyPoints,
                safeRoutes = safeRoutes,
                blockedPaths = blockedPaths,
                evacuationPlans = evacuationPlans,
                onSavePlan = onSavePlan,
                onTogglePlanActive = onTogglePlanActive
            )
        }
    }
}

// 1. CREATE ALERT ADMIN VIEW (Allows editing custom instructions)
@Composable
private fun CreateAlertAdminView(onSendAlert: (DisasterAlert) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var disasterType by remember { mutableStateOf(DisasterType.FLOOD) }
    var severity by remember { mutableStateOf(SeverityLevel.RED) }
    var instructionText by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Broadcast Disaster Alert to Campus", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Alert Title") },
                        placeholder = { Text("Flash Flood Evacuation Warning") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Situation Description") },
                        placeholder = { Text("Rising water levels near Riverside District...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Custom Evacuation Instructions (One per line):", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = instructionText,
                        onValueChange = { instructionText = it },
                        label = { Text("Instructions List") },
                        placeholder = { Text("Proceed via Science Block Corridor\nReport directly to Area B\nCheck in with coordinator") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Broadcast Push Alert Now 📢",
                        onClick = {
                            if (title.isBlank() || description.isBlank()) return@ExpressiveButton

                            val instructionsList = instructionText.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                            val newAlert = DisasterAlert(
                                alertId = "alert-${title.hashCode()}",
                                disasterType = disasterType,
                                title = title,
                                severity = severity,
                                description = description,
                                instructions = if (instructionsList.isNotEmpty()) instructionsList else listOf("Follow emergency coordinator instructions immediately."),
                                timestamp = "Just Now",
                                distanceKm = 0.5,
                                isActive = true
                            )
                            onSendAlert(newAlert)
                            feedbackMessage = "Disaster Alert Broadcast Sent via FCM Cloud Messaging."
                            title = ""
                            description = ""
                            instructionText = ""
                        },
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )

                    if (feedbackMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(feedbackMessage!!, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 2. ASSEMBLY POINTS ADMIN VIEW
@Composable
private fun AssemblyPointsAdminView(
    assemblyPoints: List<AssemblyPoint>,
    onAddAssemblyPoint: (AssemblyPoint) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var capacityStr by remember { mutableStateOf("") }
    var coordinatorName by remember { mutableStateOf("") }
    var coordinatorPhone by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add CORS Assembly Point", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Assembly Point Name") },
                        placeholder = { Text("North Field - Assembly Area A") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = capacityStr,
                            onValueChange = { capacityStr = it },
                            label = { Text("Capacity") },
                            placeholder = { Text("350") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coordinatorName,
                            onValueChange = { coordinatorName = it },
                            label = { Text("Coordinator") },
                            placeholder = { Text("Mr. Verma") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = coordinatorPhone,
                        onValueChange = { coordinatorPhone = it },
                        label = { Text("Coordinator Phone") },
                        placeholder = { Text("+91 98000 00000") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save Assembly Point",
                        onClick = {
                            if (name.isBlank()) return@ExpressiveButton

                            val point = AssemblyPoint(
                                pointId = "point-${name.hashCode()}",
                                name = name,
                                location = CorsCoordinate(28.6139, 77.2090, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.RTK_RECEIVER),
                                capacity = capacityStr.toIntOrNull() ?: 200,
                                currentOccupancy = 0,
                                facilities = listOf("Drinking Water", "First Aid Desk"),
                                coordinatorName = coordinatorName.ifBlank { "Unassigned" },
                                coordinatorPhone = coordinatorPhone.ifBlank { "+91 98000 00000" }
                            )
                            onAddAssemblyPoint(point)
                            name = ""
                            capacityStr = ""
                            coordinatorName = ""
                            coordinatorPhone = ""
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Text("Configured Assembly Points (${assemblyPoints.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        items(assemblyPoints) { point ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(point.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Capacity: ${point.capacity} · Coordinator: ${point.coordinatorName} (${point.coordinatorPhone})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// 3. ROUTES AND PATHS ADMIN VIEW
@Composable
private fun RoutesAndPathsAdminView(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    onAddSafeRoute: (SafeRoute) -> Unit,
    onMarkBlockedPath: (BlockedPath) -> Unit
) {
    var routeName by remember { mutableStateOf("") }
    var distStr by remember { mutableStateOf("") }
    var blockedName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add CORS Safe Route", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = routeName,
                        onValueChange = { routeName = it },
                        label = { Text("Route Name") },
                        placeholder = { Text("Main Building East Exit to Area A") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = distStr,
                        onValueChange = { distStr = it },
                        label = { Text("Distance (Meters)") },
                        placeholder = { Text("180") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save Safe Route",
                        onClick = {
                            if (routeName.isBlank()) return@ExpressiveButton

                            val route = SafeRoute(
                                routeId = "route-${routeName.hashCode()}",
                                name = routeName,
                                targetAssemblyPointId = assemblyPoints.firstOrNull()?.pointId ?: "point-north-ground",
                                waypoints = listOf(CorsCoordinate(28.6135, 77.2088, accuracyMeters = 0.03, fixType = FixType.RTK_FIXED, source = PositionSource.RTK_RECEIVER)),
                                distanceMeters = distStr.toIntOrNull() ?: 180,
                                estimatedMinutes = ((distStr.toIntOrNull() ?: 180) / 60).coerceAtLeast(1)
                            )
                            onAddSafeRoute(route)
                            routeName = ""
                            distStr = ""
                        },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Mark Blocked Hazard Path", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = blockedName,
                        onValueChange = { blockedName = it },
                        label = { Text("Hazard Location / Path Name") },
                        placeholder = { Text("Central Courtyard Stairwell") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Block Path & Reroute Campus",
                        onClick = {
                            if (blockedName.isBlank()) return@ExpressiveButton

                            val path = BlockedPath(
                                pathId = "blocked-${blockedName.hashCode()}",
                                name = blockedName,
                                location = CorsCoordinate(28.6132, 77.2086, source = PositionSource.RTK_RECEIVER),
                                hazardType = DisasterType.FLOOD,
                                description = "Hazard reported by admin. Path obstructed.",
                                timestamp = "Just Now"
                            )
                            onMarkBlockedPath(path)
                            blockedName = ""
                        },
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}

// 4. PLANS ADMIN VIEW
@Composable
private fun PlansAdminView(
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    evacuationPlans: List<EvacuationPlan>,
    onSavePlan: (EvacuationPlan) -> Unit,
    onTogglePlanActive: (planId: String, isActive: Boolean) -> Unit
) {
    var planTitle by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Create Evacuation Plan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = { planTitle = it },
                        label = { Text("Plan Title") },
                        placeholder = { Text("Flash Flood Evacuation Plan Alpha") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExpressiveButton(
                        text = "Save & Activate Plan",
                        onClick = {
                            if (planTitle.isBlank()) return@ExpressiveButton

                            val plan = EvacuationPlan(
                                planId = "plan-${planTitle.hashCode()}",
                                schoolId = "school-springfield-01",
                                disasterType = DisasterType.FLOOD,
                                title = planTitle,
                                primaryAssemblyPointId = assemblyPoints.firstOrNull()?.pointId ?: "point-north-ground",
                                primaryRouteId = safeRoutes.firstOrNull()?.routeId ?: "route-101",
                                isActive = true
                            )
                            onSavePlan(plan)
                            planTitle = ""
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    )
                }
            }
        }

        item {
            Text("Evacuation Plans (${evacuationPlans.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        }

        items(evacuationPlans) { plan ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(plan.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("Disaster: ${plan.disasterType.label}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Switch(
                        checked = plan.isActive,
                        onCheckedChange = { isActive -> onTogglePlanActive(plan.planId, isActive) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Admin Panel Screen Preview")
@Composable
fun AdminPanelScreenPreview() {
    MaterialExpressiveTheme(useDarkTheme = true) {
        Surface {
            AdminPanelScreen(
                assemblyPoints = listOf(),
                safeRoutes = listOf(),
                blockedPaths = listOf(),
                evacuationPlans = listOf(),
                onAddAssemblyPoint = {},
                onAddSafeRoute = {},
                onMarkBlockedPath = {},
                onSavePlan = {},
                onTogglePlanActive = { _, _ -> }
            )
        }
    }
}
