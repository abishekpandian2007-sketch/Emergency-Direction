package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.theme.MaterialExpressiveTheme
import com.team.emergencydirection.theme.WayfindingAmber
import com.team.emergencydirection.theme.WayfindingEmergencyRed
import com.team.emergencydirection.theme.WayfindingNavy
import com.team.emergencydirection.theme.WayfindingSafeGreen
import com.team.emergencydirection.theme.WayfindingWarmOffWhite

/**
 * Expressive Campus Evacuation Navigation Map Screen — Variation A Art Direction.
 * High Contrast Wayfinding palette, bold guidance banner, and non-scrolling action bar.
 */
@Composable
fun CampusMapScreen(
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    isAdmin: Boolean = false,
    isLocationPermissionGranted: Boolean = true,
    isRtkConnected: Boolean = true,
    onMarkSafe: () -> Unit = {},
    onTriggerSos: () -> Unit = {},
    onTogglePathBlocked: (pathId: String, isBlocked: Boolean) -> Unit = { _, _ -> }
) {
    val activeState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    val activePlan = activeState.activePlan
    val effectiveRoute = activeState.effectiveRoute
    val isPrimaryBlocked = activeState.isPrimaryBlocked

    var selectedDestinationId by remember { mutableStateOf(activeState.effectiveAssemblyPoint?.pointId ?: "point-north-ground") }
    val selectedAssemblyPoint = assemblyPoints.firstOrNull { it.pointId == selectedDestinationId } ?: activeState.effectiveAssemblyPoint

    var showLegend by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WayfindingWarmOffWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CAMPUS EVACUATION MAP",
                            color = WayfindingEmergencyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = activePlan?.title ?: "Evacuation Navigation System",
                            color = WayfindingNavy,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    TextButton(onClick = { showLegend = !showLegend }) {
                        Text("Legend", fontSize = 11.sp, color = WayfindingNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Map Legend Overlay
            if (showLegend) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WayfindingNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("MAP LEGEND:", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• Blue Marker + Halo: My Position (CORS / GPS Accuracy Circle)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            Text("• Green Marker: CORS Verified Assembly Point (Area A / B)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            Text("• Dashed Line: Active Evacuation Route", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            Text("• Red Marker: Blocked Hazard Path (Dynamic Reroute Active)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
            }

            // Turn-by-Turn Guidance Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WayfindingNavy),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isPrimaryBlocked) "NEXT: Proceed 50m straight past Science Block Corridor" else "NEXT: Proceed 40m East towards Main Exit Gate A",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${effectiveRoute?.distanceMeters ?: 180}m remaining · ${effectiveRoute?.estimatedMinutes ?: 3} min walk to ${selectedAssemblyPoint?.name ?: "Area A"}",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Real Canvas Campus Map Display
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            drawRect(Color(0xFFCBD5E1), topLeft = Offset(w * 0.1f, h * 0.15f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.5f))
                            drawRect(Color(0xFFCBD5E1), topLeft = Offset(w * 0.55f, h * 0.15f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.35f))

                            val startPt = Offset(w * 0.28f, h * 0.65f)
                            val midPt = Offset(w * 0.5f, h * 0.75f)
                            val endPt = Offset(w * 0.8f, h * 0.75f)

                            drawLine(
                                color = if (isPrimaryBlocked) WayfindingAmber else WayfindingSafeGreen,
                                start = startPt,
                                end = midPt,
                                strokeWidth = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                            drawLine(
                                color = if (isPrimaryBlocked) WayfindingAmber else WayfindingSafeGreen,
                                start = midPt,
                                end = endPt,
                                strokeWidth = 8f
                            )

                            drawCircle(WayfindingNavy.copy(alpha = 0.35f), radius = 28f, center = startPt)
                            drawCircle(WayfindingNavy, radius = 12f, center = startPt)
                            drawCircle(WayfindingSafeGreen, radius = 16f, center = endPt)

                            if (isPrimaryBlocked) {
                                drawCircle(WayfindingEmergencyRed, radius = 14f, center = Offset(w * 0.45f, h * 0.4f))
                            }
                        }
                    }
                }
            }
        }

        // NON-SCROLLING EMERGENCY ACTION BAR
        Surface(
            color = Color.White,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpringWayfindingButton(
                    text = "I AM SAFE",
                    containerColor = WayfindingSafeGreen,
                    contentColor = Color.White,
                    onClick = onMarkSafe
                )
            }
        }
    }
}

@Preview(name = "Campus Map Screen Preview")
@Composable
fun CampusMapScreenPreview() {
    MaterialExpressiveTheme(useDarkTheme = false) {
        Surface {
            CampusMapScreen(
                activeAlerts = listOf(),
                evacuationPlans = listOf(),
                assemblyPoints = listOf(),
                safeRoutes = listOf(),
                blockedPaths = listOf()
            )
        }
    }
}
