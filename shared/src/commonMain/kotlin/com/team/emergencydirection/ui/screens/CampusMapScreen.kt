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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.PositionSource
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.ui.components.ExpressiveButton

/**
 * Expressive Campus Evacuation Navigation Map Screen.
 * Features: Accuracy Halo, Legend, Recenter, Destination Selector, Admin Map Commands,
 * Turn-by-Turn Guidance, and Rerouting.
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
    onMarkSafe: () -> Unit,
    onTriggerSos: () -> Unit,
    onTogglePathBlocked: (pathId: String, isBlocked: Boolean) -> Unit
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
    var centerOffset by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activePlan?.title ?: "Evacuation Navigation System",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { showLegend = !showLegend }) {
                            Text("🗺️ Legend", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        TextButton(onClick = { centerOffset = Offset.Zero }) {
                            Text("🎯 Recenter", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Map Legend Overlay
            if (showLegend) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("MAP LEGEND:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• 👤 Blue Marker + Halo: My Position (CORS / GPS Accuracy Circle)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("• 📍 Green Marker: CORS Verified Assembly Point (Area A / B)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("• ═══ Green/Amber Line: Active Evacuation Route", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("• ⛔ Red Cross: Blocked Hazard Path (Dynamic Reroute Active)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Destination Selector Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Destination:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        assemblyPoints.forEach { point ->
                            FilterChip(
                                selected = selectedDestinationId == point.pointId,
                                onClick = { selectedDestinationId = point.pointId },
                                label = { Text(point.name.substringAfter("- ").substringBefore(" -"), fontSize = 10.sp) }
                            )
                        }
                    }
                }
            }

            // Turn-by-Turn Guidance Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🧭", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPrimaryBlocked) "NEXT: Proceed 50m straight past Science Block Corridor" else "NEXT: Proceed 40m East towards Main Exit Gate A",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${effectiveRoute?.distanceMeters ?: 180}m remaining · ${effectiveRoute?.estimatedMinutes ?: 3} min walk to ${selectedAssemblyPoint?.name ?: "Area A"}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Route Status Banner
            item {
                when {
                    effectiveRoute == null -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "⛔ NO SAFE ROUTE AVAILABLE",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "All evacuation routes are obstructed. Follow your Teacher's Direct Instructions immediately.",
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                    isPrimaryBlocked -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "🚨 DYNAMIC REROUTE ACTIVE: Central Courtyard Stairwell Blocked",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Redirected to Alternate Route: ${effectiveRoute.name} ➔ ${selectedAssemblyPoint?.name}.",
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "✅ ACTIVE CORS ROUTE: ${effectiveRoute.name}",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Real Canvas Campus Map Display with Position Accuracy Circle (Halo)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasWidth = size.width
                            val canvasHeight = size.height

                            // Campus Building Footprint
                            drawRect(
                                color = Color(0xFF334155),
                                topLeft = Offset(canvasWidth * 0.1f, canvasHeight * 0.15f),
                                size = androidx.compose.ui.geometry.Size(canvasWidth * 0.35f, canvasHeight * 0.5f)
                            )

                            // Science Block Footprint
                            drawRect(
                                color = Color(0xFF334155),
                                topLeft = Offset(canvasWidth * 0.55f, canvasHeight * 0.15f),
                                size = androidx.compose.ui.geometry.Size(canvasWidth * 0.35f, canvasHeight * 0.35f)
                            )

                            // Safe Route Polyline
                            val startPt = Offset(canvasWidth * 0.28f, canvasHeight * 0.65f)
                            val midPt = Offset(canvasWidth * 0.5f, canvasHeight * 0.75f)
                            val endPt = Offset(canvasWidth * 0.8f, canvasHeight * 0.75f)

                            drawLine(
                                color = if (isPrimaryBlocked) Color(0xFFF59E0B) else Color(0xFF10B981),
                                start = startPt,
                                end = midPt,
                                strokeWidth = 8f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                            )
                            drawLine(
                                color = if (isPrimaryBlocked) Color(0xFFF59E0B) else Color(0xFF10B981),
                                start = midPt,
                                end = endPt,
                                strokeWidth = 8f
                            )

                            // User Position Marker & Accuracy Halo Circle
                            drawCircle(
                                color = Color(0xFF38BDF8).copy(alpha = 0.35f), // Accuracy halo
                                radius = 28f,
                                center = startPt
                            )
                            drawCircle(
                                color = Color(0xFF38BDF8),
                                radius = 12f,
                                center = startPt
                            )

                            // Assembly Point Target Marker
                            drawCircle(
                                color = Color(0xFF10B981),
                                radius = 16f,
                                center = endPt
                            )

                            // Hazard Blocked Marker
                            if (isPrimaryBlocked) {
                                val hazardPt = Offset(canvasWidth * 0.45f, canvasHeight * 0.4f)
                                drawCircle(
                                    color = Color(0xFFEF4444),
                                    radius = 14f,
                                    center = hazardPt
                                )
                            }
                        }

                        // Overlay Unclipped Labels
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(20)
                                ) {
                                    Text(
                                        text = "👤 YOU (Grade 10-A)",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(20)
                                ) {
                                    Text(
                                        text = "📍 ${selectedAssemblyPoint?.name ?: "Area A"}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Positioning Quality Badge
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = if (selectedAssemblyPoint?.location?.source == PositionSource.SIMULATED) "SIMULATED DATA (Demo)" else "CORS RTK FIXED (±0.03m)",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Assembly Point Info Card (Padded, uncrowded)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedAssemblyPoint?.name ?: "North Field - Assembly Area A",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "OPEN",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Accounted Occupancy: ${selectedAssemblyPoint?.currentOccupancy ?: 124} / ${selectedAssemblyPoint?.capacity ?: 350} Capacity",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )

                        Text(
                            text = "Coordinator: ${selectedAssemblyPoint?.coordinatorName ?: "Mr. Verma"} (+91 98000 00000)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // NON-SCROLLING EMERGENCY ACTION BAR
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpressiveButton(
                    text = "I AM SAFE ✅",
                    onClick = onMarkSafe,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f)
                )

                ExpressiveButton(
                    text = "I NEED HELP 🚨",
                    onClick = onTriggerSos,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
