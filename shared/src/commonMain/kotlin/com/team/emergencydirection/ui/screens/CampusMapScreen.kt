package com.team.emergencydirection.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.ui.components.ExpressiveButton

/**
 * Expressive Campus Evacuation Navigation Map Screen.
 * UX Rule: In an emergency, main action buttons ("I AM SAFE", "I NEED HELP")
 * are locked in a non-scrolling bottom action bar visible without scrolling.
 */
@Composable
fun CampusMapScreen(
    activeAlerts: List<DisasterAlert>,
    evacuationPlans: List<EvacuationPlan>,
    assemblyPoints: List<AssemblyPoint>,
    safeRoutes: List<SafeRoute>,
    blockedPaths: List<BlockedPath>,
    isLocationPermissionGranted: Boolean = true,
    isRtkConnected: Boolean = true,
    onMarkSafe: () -> Unit,
    onTriggerSos: () -> Unit,
    onTogglePathBlocked: (pathId: String, isBlocked: Boolean) -> Unit
) {
    val activeAlert = activeAlerts.firstOrNull { it.isActive }
    val activePlan = evacuationPlans.firstOrNull { it.isActive || (activeAlert != null && it.disasterType == activeAlert.disasterType) }

    val primaryRoute = safeRoutes.firstOrNull { it.routeId == activePlan?.primaryRouteId } ?: safeRoutes.firstOrNull()
    val alternateRoute = safeRoutes.firstOrNull { it.routeId == activePlan?.alternateRouteId } ?: safeRoutes.getOrNull(1)

    val isPrimaryBlocked = blockedPaths.isNotEmpty() || (primaryRoute?.isBlocked == true)
    val isAlternateBlocked = alternateRoute?.isBlocked == true

    val effectiveRoute = when {
        !isPrimaryBlocked -> primaryRoute
        !isAlternateBlocked && alternateRoute != null -> alternateRoute
        else -> null
    }

    val assignedAssemblyPoint = assemblyPoints.firstOrNull { it.pointId == effectiveRoute?.targetAssemblyPointId } ?: assemblyPoints.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Scrollable Campus Evacuation Content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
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

            // Permission / Hardware Warning Banners
            if (!isLocationPermissionGranted) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ Location Permission Denied — Defaulting to Campus Base Coordinates",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            if (!isRtkConnected) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📡 RTK Receiver Disconnected — Position accuracy degraded to Phone GPS (±8.5m)",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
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
                                    text = "All evacuation routes are currently obstructed by hazards. Stand by at your current position for Admin Emergency Instructions.",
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
                                    text = "🚨 DYNAMIC REROUTE ACTIVE: PRIMARY PATH BLOCKED",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Hazard detected on ${primaryRoute?.name ?: "Primary Route"}. Redirected to Alternate Route: ${effectiveRoute.name}.",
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

            // Interactive Map Representation Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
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
                                        text = "👤 YOU (Class 10-A)",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(20)
                                ) {
                                    Text(
                                        text = "📍 ${assignedAssemblyPoint?.name ?: "Assembly Area A"}",
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = if (effectiveRoute == null) MaterialTheme.colorScheme.error else if (isPrimaryBlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (effectiveRoute != null) "═══ CORS Waypoint Route (${effectiveRoute.distanceMeters}m · ${effectiveRoute.estimatedMinutes} min walk) ═══" else "❌ NO CLEAR EVACUATION ROUTE",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = if (isRtkConnected && isLocationPermissionGranted) "Waypoint Fix: CORS RTK FIXED (±0.03m Accuracy)" else "Positioning: Phone GPS / Base Fallback (±8.5m)",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            if (blockedPaths.isNotEmpty()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "⛔ Hazard Block: ${blockedPaths.first().name} (${blockedPaths.first().description})",
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Assembly Point Info Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = assignedAssemblyPoint?.name ?: "North Field - Assembly Area A",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (isRtkConnected) (assignedAssemblyPoint?.location?.qualityLabel ?: "CORS RTK FIXED (±0.03m)") else "UNVERIFIED GPS (±8.5m)",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "In Charge: ${assignedAssemblyPoint?.coordinatorName ?: "Mr. Verma"} (${assignedAssemblyPoint?.coordinatorPhone ?: "+91 98765 43210"})",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // NON-SCROLLING EMERGENCY ACTION BAR (Always visible at bottom without scrolling)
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
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.weight(1f)
                )

                ExpressiveButton(
                    text = "I NEED HELP 🚨",
                    onClick = onTriggerSos,
                    containerColor = MaterialTheme.colorScheme.error, // STRICTLY RESERVED FOR SOS DANGER
                    contentColor = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
