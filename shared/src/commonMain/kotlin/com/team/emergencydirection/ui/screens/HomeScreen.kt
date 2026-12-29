package com.team.emergencydirection.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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

/**
 * Material 3 Expressive Student Home Screen — Variation A (Industrial Safety Signage).
 * Features: High-contrast Wayfinding palette, full-width edge-to-edge hero,
 * giant destination typography, connected vertical stepper, and asymmetric action tiles.
 */
@Composable
fun HomeScreen(
    user: User,
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath> = emptyList(),
    isOffline: Boolean = false,
    lastCacheTime: String? = "Just Now",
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
            // Offline Cache Info Banner
            if (isOffline) {
                item {
                    Surface(
                        color = WayfindingAmber,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📡 Offline Mode Active — Showing Cached Firebase Data (Last Synced: ${lastCacheTime ?: "Recently"})",
                            color = WayfindingNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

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

                            // Campus Building Footprint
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

            // Vertical Checklist Stepper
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
    }
}

@Preview(name = "Student Home Screen Preview")
@Composable
fun HomeScreenPreview() {
    val previewUser = User("stu-101", "asha@school.edu", "Asha Sharma", UserRole.STUDENT, "school-01")
    val previewAlert = DisasterAlert("a-1", DisasterType.FLOOD, "Flash Flood Evacuation Warning", SeverityLevel.RED, "Water levels rising.", listOf(), "11:40 AM", 0.4)
    val previewPoint = AssemblyPoint("p-2", "South Auditorium Area B", CorsCoordinate(28.6128, 77.2082, source = PositionSource.SIMULATED), 250, 88, listOf(), "Ms. Kapoor", "+91 98000 00000")
    val previewRoute = SafeRoute("r-2", "Science Block West Corridor to Area B", "p-2", listOf(), 240, 4)
    val previewBlocked = BlockedPath("b-1", "Central Courtyard Stairwell", CorsCoordinate(28.6132, 77.2086, source = PositionSource.SIMULATED), DisasterType.FLOOD, "Water accumulation.", "10:15 AM")
    val previewPlan = EvacuationPlan("plan-1", "school-01", DisasterType.FLOOD, "Flash Flood Plan Alpha", "p-2", "r-2", blockedPathIds = listOf("b-1"), isActive = true)

    MaterialExpressiveTheme(useDarkTheme = false) {
        HomeScreen(previewUser, listOf(previewAlert), listOf(previewPlan), listOf(previewPoint), listOf(previewRoute), listOf(previewBlocked))
    }
}
