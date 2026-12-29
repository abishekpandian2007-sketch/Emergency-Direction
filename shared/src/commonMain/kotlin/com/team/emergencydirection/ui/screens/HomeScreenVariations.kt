package com.team.emergencydirection.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.CorsCoordinate
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.DisasterType
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.FixType
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.SeverityLevel
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.theme.WayfindingAmber
import com.team.emergencydirection.theme.WayfindingEmergencyRed
import com.team.emergencydirection.theme.WayfindingNavy
import com.team.emergencydirection.theme.WayfindingSafeGreen
import com.team.emergencydirection.theme.WayfindingWarmOffWhite

// -----------------------------------------------------------------------------
// VARIATION A: Industrial Signage & Bold Vertical Stepper
// -----------------------------------------------------------------------------
@Composable
fun HomeScreenVariationA(
    user: User,
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath> = emptyList(),
    onStartEvacuation: () -> Unit = {},
    onNavigateToKit: () -> Unit = {},
    onNavigateToFirstAid: () -> Unit = {},
    onNavigateToSos: () -> Unit = {}
) {
    val activeState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    val activeAlert = activeState.activeAlert
    val effectiveRoute = activeState.effectiveRoute
    val assignedPoint = activeState.effectiveAssemblyPoint
    val isPrimaryBlocked = activeState.isPrimaryBlocked

    val isEmergency = activeAlert != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WayfindingWarmOffWhite)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Full-width Hero Reaching Top Edge with 32dp Bottom Corners
            item {
                Surface(
                    color = if (isEmergency) WayfindingEmergencyRed else WayfindingNavy,
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isEmergency) Color.White.copy(alpha = 0.2f) else WayfindingSafeGreen,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isEmergency) "EVACUATION IN PROGRESS" else "CAMPUS ALL CLEAR",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = "Grade 10-A",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isEmergency) {
                            Text(
                                text = "TARGET DESTINATION",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = assignedPoint?.name ?: "South Auditorium Area B",
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(text = "➔", color = Color.White, fontSize = 28.sp)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${effectiveRoute?.distanceMeters ?: 240} meters · ${effectiveRoute?.estimatedMinutes ?: 4} min walk",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (isPrimaryBlocked) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = WayfindingAmber,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Rerouted via ${effectiveRoute?.name ?: "Science Block West Corridor"} due to Courtyard hazard.",
                                        color = WayfindingNavy,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Large Spring Action Button
                            SpringWayfindingButton(
                                text = "START EVACUATION ➔",
                                containerColor = Color.White,
                                contentColor = WayfindingEmergencyRed,
                                onClick = onStartEvacuation
                            )
                        } else {
                            Text(
                                text = "Springfield High Campus Safe",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Next Scheduled Evacuation Drill: Thursday at 02:30 PM",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Map Route Preview Card
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "EVACUATION MAP PREVIEW",
                        color = WayfindingNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Campus Building
                            drawRect(Color(0xFFCBD5E1), topLeft = Offset(w * 0.1f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.5f))
                            // Route Path
                            drawLine(
                                color = if (isEmergency) WayfindingEmergencyRed else WayfindingSafeGreen,
                                start = Offset(w * 0.25f, h * 0.7f),
                                end = Offset(w * 0.8f, h * 0.7f),
                                strokeWidth = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                            // User Circle
                            drawCircle(WayfindingNavy, radius = 12f, center = Offset(w * 0.25f, h * 0.7f))
                            // Target Point
                            drawCircle(if (isEmergency) WayfindingEmergencyRed else WayfindingSafeGreen, radius = 14f, center = Offset(w * 0.8f, h * 0.7f))
                        }
                    }
                }
            }

            // Checklist Stepper
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "STEP-BY-STEP EVACUATION GUIDANCE",
                        color = WayfindingNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val steps = listOf(
                        "Proceed via ${effectiveRoute?.name ?: "Science Block Corridor"}.",
                        "Report directly to ${assignedPoint?.name ?: "South Auditorium Area B"}.",
                        "Check in with coordinator upon arrival."
                    )

                    steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = WayfindingNavy,
                                shape = CircleShape,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${idx + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(step, color = WayfindingNavy, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Asymmetric Action Tiles (65% / 35%)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        onClick = onNavigateToKit,
                        colors = CardDefaults.cardColors(containerColor = WayfindingNavy),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.65f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("EMERGENCY KIT", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Text("7-Item Evacuation Checklist", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                        }
                    }

                    Card(
                        onClick = onNavigateToFirstAid,
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.35f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("FIRST AID", color = WayfindingNavy, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            Text("Offline Guide", color = WayfindingNavy.copy(alpha = 0.7f), fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Floating Navigation Bar with Separated Red SOS Button
        FloatingWayfindingNavigationBar(
            selectedTab = 0,
            onTabSelected = {},
            onSosClicked = onNavigateToSos,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// -----------------------------------------------------------------------------
// VARIATION B: Architectural Wayfinding & Map Focus
// -----------------------------------------------------------------------------
@Composable
fun HomeScreenVariationB(
    user: User,
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath> = emptyList(),
    onStartEvacuation: () -> Unit = {},
    onNavigateToKit: () -> Unit = {},
    onNavigateToFirstAid: () -> Unit = {},
    onNavigateToSos: () -> Unit = {}
) {
    val activeState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    val activeAlert = activeState.activeAlert
    val effectiveRoute = activeState.effectiveRoute
    val assignedPoint = activeState.effectiveAssemblyPoint
    val isEmergency = activeAlert != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WayfindingWarmOffWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Floating Card Hero
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isEmergency) WayfindingEmergencyRed else WayfindingNavy),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20)
                        ) {
                            Text(
                                text = if (isEmergency) "ALERT BROADCAST ACTIVE" else "CAMPUS OPERATIONAL",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isEmergency) (assignedPoint?.name ?: "Area B") else "No Active Emergency Alerts",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text(
                            text = if (isEmergency) "${effectiveRoute?.distanceMeters ?: 240}m · ${effectiveRoute?.estimatedMinutes ?: 4} min walk via ${effectiveRoute?.name ?: "Science Block Corridor"}" else "Springfield High School Campus Operating Normally",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                        )

                        SpringWayfindingButton(
                            text = if (isEmergency) "START EVACUATION ➔" else "VIEW EVACUATION MAP",
                            containerColor = Color.White,
                            contentColor = if (isEmergency) WayfindingEmergencyRed else WayfindingNavy,
                            onClick = onStartEvacuation
                        )
                    }
                }
            }

            // Map Focus Preview
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(WayfindingNavy, radius = 14f, center = Offset(size.width * 0.2f, size.height * 0.5f))
                            drawCircle(if (isEmergency) WayfindingEmergencyRed else WayfindingSafeGreen, radius = 16f, center = Offset(size.width * 0.8f, size.height * 0.5f))
                            drawLine(
                                color = if (isEmergency) WayfindingEmergencyRed else WayfindingSafeGreen,
                                start = Offset(size.width * 0.2f, size.height * 0.5f),
                                end = Offset(size.width * 0.8f, size.height * 0.5f),
                                strokeWidth = 8f
                            )
                        }
                    }
                }
            }

            // Horizontal Segmented Stepper
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("1. Corridor", "2. Area B", "3. Check-In").forEach { label ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label, color = WayfindingNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }

            // Vertical Stacked Action Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(onClick = onNavigateToKit, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Emergency Checklist Kit", color = WayfindingNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("➔", color = WayfindingNavy)
                        }
                    }
                    Card(onClick = onNavigateToFirstAid, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Offline First Aid Guides", color = WayfindingNavy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("➔", color = WayfindingNavy)
                        }
                    }
                }
            }
        }

        FloatingWayfindingNavigationBar(selectedTab = 0, onTabSelected = {}, onSosClicked = onNavigateToSos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

// -----------------------------------------------------------------------------
// VARIATION C: Tactical Minimalist Safety Signage
// -----------------------------------------------------------------------------
@Composable
fun HomeScreenVariationC(
    user: User,
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath> = emptyList(),
    onStartEvacuation: () -> Unit = {},
    onNavigateToKit: () -> Unit = {},
    onNavigateToFirstAid: () -> Unit = {},
    onNavigateToSos: () -> Unit = {}
) {
    val activeState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    val activeAlert = activeState.activeAlert
    val effectiveRoute = activeState.effectiveRoute
    val assignedPoint = activeState.effectiveAssemblyPoint
    val isEmergency = activeAlert != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WayfindingWarmOffWhite)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Split Top Banner Hero
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = if (isEmergency) WayfindingEmergencyRed else WayfindingNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("SPRINGFIELD EVACUATION COMMAND", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Text(
                                text = if (isEmergency) (assignedPoint?.name ?: "AREA B") else "ALL CLEAR",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Surface(
                        color = WayfindingAmber,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("CORS RTK ACCURACY: ±0.03m", color = WayfindingNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${effectiveRoute?.distanceMeters ?: 240}M", color = WayfindingNavy, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // Stepper & Map Preview
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    SpringWayfindingButton(
                        text = "START EVACUATION NOW",
                        containerColor = WayfindingEmergencyRed,
                        contentColor = Color.White,
                        onClick = onStartEvacuation
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(onClick = onNavigateToKit, colors = CardDefaults.cardColors(containerColor = WayfindingNavy), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("EVACUATION KIT", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(onClick = onNavigateToFirstAid, colors = CardDefaults.cardColors(containerColor = WayfindingNavy), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("FIRST AID", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        FloatingWayfindingNavigationBar(selectedTab = 0, onTabSelected = {}, onSosClicked = onNavigateToSos, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

// -----------------------------------------------------------------------------
// SHARED EXPRESSIVE COMPONENTS (Spring Buttons & Floating Nav Bar)
// -----------------------------------------------------------------------------
@Composable
fun SpringWayfindingButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.96f else 1f, animationSpec = spring())

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun FloatingWayfindingNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onSosClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WayfindingNavy,
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 8.dp,
        modifier = modifier
            .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf("Home", "Alerts", "Map", "More")
            tabs.forEachIndexed { idx, label ->
                TextButton(onClick = { onTabSelected(idx) }) {
                    Text(
                        text = label,
                        color = if (selectedTab == idx) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            // Visually Separated Elevated SOS Button
            Button(
                onClick = onSosClicked,
                colors = ButtonDefaults.buttonColors(containerColor = WayfindingEmergencyRed),
                shape = CircleShape,
                modifier = Modifier.size(48.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("SOS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEWS FOR PROCESS STEP 1
// -----------------------------------------------------------------------------
@Preview(name = "Variation A - Emergency State")
@Composable
fun PreviewVariationAEmergency() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    val sampleAlert = DisasterAlert("a-1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Water levels rising. Evacuate immediately.", listOf("Proceed via Science Block Corridor"), "11:40 AM", 0.4)
    val samplePoint = AssemblyPoint("p-2", "South Auditorium Area B", CorsCoordinate(28.6128, 77.2082, source = PositionSource.SIMULATED), 250, 88, listOf(), "Ms. Kapoor", "+91 98000 00000")
    val sampleRoute = SafeRoute("r-2", "Science Block West Corridor to Area B", "p-2", listOf(), 240, 4)
    val sampleBlocked = BlockedPath("b-1", "Central Courtyard Stairwell", CorsCoordinate(28.6132, 77.2086, source = PositionSource.SIMULATED), DisasterType.FLOOD, "Water accumulation.", "10:15 AM")
    val samplePlan = EvacuationPlan("plan-1", "school-01", DisasterType.FLOOD, "Flash Flood Plan Alpha", "p-2", "r-2", blockedPathIds = listOf("b-1"), isActive = true)

    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationA(sampleUser, listOf(sampleAlert), listOf(samplePlan), listOf(samplePoint), listOf(sampleRoute), listOf(sampleBlocked))
    }
}

@Preview(name = "Variation A - Normal State")
@Composable
fun PreviewVariationANormal() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationA(sampleUser, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    }
}

@Preview(name = "Variation B - Emergency State")
@Composable
fun PreviewVariationBEmergency() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    val sampleAlert = DisasterAlert("a-1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Water levels rising.", listOf(), "11:40 AM", 0.4)
    val samplePoint = AssemblyPoint("p-2", "South Auditorium Area B", CorsCoordinate(28.6128, 77.2082, source = PositionSource.SIMULATED), 250, 88, listOf(), "Ms. Kapoor", "+91 98000 00000")
    val sampleRoute = SafeRoute("r-2", "Science Block West Corridor to Area B", "p-2", listOf(), 240, 4)
    val samplePlan = EvacuationPlan("plan-1", "school-01", DisasterType.FLOOD, "Flash Flood Plan Alpha", "p-2", "r-2", isActive = true)

    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationB(sampleUser, listOf(sampleAlert), listOf(samplePlan), listOf(samplePoint), listOf(sampleRoute), emptyList())
    }
}

@Preview(name = "Variation B - Normal State")
@Composable
fun PreviewVariationBNormal() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationB(sampleUser, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    }
}

@Preview(name = "Variation C - Emergency State")
@Composable
fun PreviewVariationCEmergency() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    val sampleAlert = DisasterAlert("a-1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Water levels rising.", listOf(), "11:40 AM", 0.4)
    val samplePoint = AssemblyPoint("p-2", "South Auditorium Area B", CorsCoordinate(28.6128, 77.2082, source = PositionSource.SIMULATED), 250, 88, listOf(), "Ms. Kapoor", "+91 98000 00000")
    val sampleRoute = SafeRoute("r-2", "Science Block West Corridor to Area B", "p-2", listOf(), 240, 4)
    val samplePlan = EvacuationPlan("plan-1", "school-01", DisasterType.FLOOD, "Flash Flood Plan Alpha", "p-2", "r-2", isActive = true)

    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationC(sampleUser, listOf(sampleAlert), listOf(samplePlan), listOf(samplePoint), listOf(sampleRoute), emptyList())
    }
}

@Preview(name = "Variation C - Normal State")
@Composable
fun PreviewVariationCNormal() {
    val sampleUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreenVariationC(sampleUser, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
    }
}
