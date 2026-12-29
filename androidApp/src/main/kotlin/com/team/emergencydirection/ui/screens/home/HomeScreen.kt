package com.team.emergencydirection.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import com.team.emergencydirection.ui.components.SpringWayfindingButton
import com.team.emergencydirection.ui.theme.*

/**
 * Modern Android 16 Material 3 Expressive Student Home Screen.
 * Features:
 * - Hero Status Card (28.dp rounded container, pulsing live status indicator dot, emergency status badge).
 * - Interactive Lite-Mode Map Preview Card with "Open Full Map" chip overlay.
 * - Vertical Connected Timeline Stepper for Step-by-Step Evacuation Guidance.
 * - Balanced Quick Action Grid for Emergency Kit & First Aid with vector icons & chevrons.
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

    // Pulse animation for status dot
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Offline Cache Info Banner
            if (isOffline) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📡 Offline Mode Active — Showing Cached Data (Synced: ${lastCacheTime ?: "Recently"})",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Hero Status Card (28.dp rounded corners)
            item {
                Surface(
                    color = if (isEmergency) Color(0xFFE53935) else Color(0xFF0D1326),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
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
                                color = if (isEmergency) Color.White.copy(alpha = 0.2f) else Color(0xFF10B981).copy(alpha = 0.25f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    // Animated Pulsing Status Indicator Dot
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .scale(pulseScale)
                                            .clip(CircleShape)
                                            .background(if (isEmergency) Color.White else Color(0xFF10B981))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isEmergency) "EVACUATION IN PROGRESS" else "CAMPUS ALL CLEAR",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            Text(
                                text = "${user.role.label} · ${user.classId ?: "Grade 10-A"}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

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
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowForward,
                                    contentDescription = "Navigate",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "${effectiveRoute?.distanceMeters ?: 240} meters · ${effectiveRoute?.estimatedMinutes ?: 4} min walk",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (isPrimaryBlocked) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = Color(0xFFF59E0B),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Rerouted via ${effectiveRoute?.name ?: "Science Block West Corridor"} due to hazard.",
                                        color = Color(0xFF0D1326),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            SpringWayfindingButton(
                                text = "START EVACUATION ➔",
                                containerColor = Color.White,
                                contentColor = Color(0xFFE53935),
                                onClick = onStartEvacuation
                            )
                        } else {
                            Text(
                                text = "Springfield Academy Campus",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "All systems operational · No active hazards reported",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "📅 Next Drill: Flash Flood Evacuation Alpha — Thursday 02:30 PM",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Map Preview Card
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "EVACUATION MAP PREVIEW",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )

                        Surface(
                            onClick = onStartEvacuation,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Open Full Map",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.OpenInNew,
                                    contentDescription = "Open Map",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        onClick = onStartEvacuation,
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            var isLiteMapEnabled by remember { mutableStateOf(true) }

                            if (isLiteMapEnabled) {
                                val campusCenter = remember { LatLng(28.6139, 77.2090) }
                                val cameraState = rememberCameraPositionState {
                                    position = CameraPosition.fromLatLngZoom(campusCenter, 16.5f)
                                }

                                GoogleMap(
                                    modifier = Modifier.fillMaxSize(),
                                    cameraPositionState = cameraState,
                                    googleMapOptionsFactory = { GoogleMapOptions().liteMode(true) },
                                    uiSettings = MapUiSettings(zoomControlsEnabled = false)
                                ) {
                                    Polyline(
                                        points = listOf(
                                            LatLng(28.6128, 77.2082),
                                            LatLng(28.6135, 77.2090),
                                            LatLng(28.6152, 77.2102)
                                        ),
                                        color = if (isEmergency) Color(0xFFE53935) else Color(0xFF10B981),
                                        width = 10f
                                    )
                                }
                            } else {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    drawRect(Color(0xFFCBD5E1), topLeft = Offset(w * 0.12f, h * 0.2f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.5f))
                                    drawLine(
                                        color = if (isEmergency) Color(0xFFE53935) else Color(0xFF10B981),
                                        start = Offset(w * 0.25f, h * 0.7f),
                                        end = Offset(w * 0.8f, h * 0.7f),
                                        strokeWidth = 8f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                                    )
                                    drawCircle(Color(0xFF0D1326), radius = 12f, center = Offset(w * 0.25f, h * 0.7f))
                                    drawCircle(if (isEmergency) Color(0xFFE53935) else Color(0xFF10B981), radius = 14f, center = Offset(w * 0.8f, h * 0.7f))
                                }
                            }
                        }
                    }
                }
            }

            // Step-by-Step Connected Timeline Stepper
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "STEP-BY-STEP EVACUATION GUIDANCE",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val steps = listOf(
                                Pair("Check Evacuation Route", "Proceed via ${effectiveRoute?.name ?: "Science Block Corridor"}."),
                                Pair("Head to Exit Gate A", "Follow green CORS markers to Main Exit Gate A."),
                                Pair("Roll Call Check-in", "Report to coordinator at ${assignedPoint?.name ?: "South Auditorium Area B"}.")
                            )

                            steps.forEachIndexed { idx, item ->
                                val (title, desc) = item
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        if (idx < steps.size - 1) {
                                            Box(
                                                modifier = Modifier
                                                    .width(2.dp)
                                                    .height(32.dp)
                                                    .background(MaterialTheme.colorScheme.outlineVariant)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.padding(bottom = if (idx < steps.size - 1) 12.dp else 0.dp)) {
                                        Text(
                                            text = title,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = desc,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Action Grid (Emergency Kit & First Aid)
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        onClick = onNavigateToKit,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Backpack,
                                        contentDescription = "Kit",
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Emergency Kit",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "7-Item Checklist",
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                                    fontSize = 10.sp
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Go",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Card(
                        onClick = onNavigateToFirstAid,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MedicalServices,
                                        contentDescription = "First Aid",
                                        tint = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "First Aid",
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Offline Guide",
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f),
                                    fontSize = 10.sp
                                )
                            }

                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Go",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "1. Light Theme", showSystemUi = true)
@Composable
fun HomeScreenPreviewLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        HomeScreen(
            user = com.team.emergencydirection.ui.preview.PreviewData.MockStudentUser,
            activeAlerts = listOf(com.team.emergencydirection.ui.preview.PreviewData.MockCriticalAlert),
            evacuationPlans = com.team.emergencydirection.ui.preview.PreviewData.MockEvacuationPlansActive,
            assemblyPoints = com.team.emergencydirection.ui.preview.PreviewData.MockAssemblyPoints,
            safeRoutes = com.team.emergencydirection.ui.preview.PreviewData.MockSafeRoutes
        )
    }
}

@Preview(name = "2. Dark Theme", showSystemUi = true)
@Composable
fun HomeScreenPreviewDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
        HomeScreen(
            user = com.team.emergencydirection.ui.preview.PreviewData.MockStudentUser,
            activeAlerts = emptyList(),
            evacuationPlans = emptyList(),
            assemblyPoints = emptyList(),
            safeRoutes = emptyList()
        )
    }
}
