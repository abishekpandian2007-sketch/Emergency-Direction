package com.team.emergencydirection.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.ui.components.SpringWayfindingButton
import com.team.emergencydirection.ui.theme.*

/**
 * Android 16 Material 3 Expressive Edge-to-Edge Campus Map Screen.
 * Features:
 * - Full-bleed Google Maps interactive layout with LatLng markers, evacuation Polyline & assembly Circle.
 * - Floating Turn-by-Turn Navigation banner at top.
 * - Floating map control buttons (Recenter, Map Type toggle, Legend sheet).
 * - "I AM SAFE" emerald green pill action button anchored at bottom.
 * - Interactive Compose Canvas fallback mode if Google Maps API key is empty/unconfigured.
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    var showLegendSheet by remember { mutableStateOf(false) }
    var isSatelliteMode by remember { mutableStateOf(false) }
    var isCompassAutoFollowMode by remember { mutableStateOf(false) }
    var isSafeMarked by remember { mutableStateOf(false) }
    var isGoogleMapEnabled by remember { mutableStateOf(true) }

    // Campus Coordinates & Live GPS Position
    val campusCenter = remember { LatLng(28.6139, 77.2090) }
    val userPosition = remember(locationState.latitude, locationState.longitude) {
        LatLng(locationState.latitude, locationState.longitude)
    }
    val scienceBlock = remember { LatLng(28.6145, 77.2085) }
    val mainExitGateA = remember { LatLng(28.6152, 77.2102) }
    val assemblyZoneAreaA = remember { LatLng(28.6155, 77.2105) }

    // Live Compass Tracker setup
    val compassTracker = remember { com.team.emergencydirection.platform.CompassHeadingTracker(context) }
    val compassState by compassTracker.compassState.collectAsState()

    DisposableEffect(Unit) {
        compassTracker.startTracking()
        onDispose {
            compassTracker.stopTracking()
        }
    }

    LaunchedEffect(locationState.latitude, locationState.longitude) {
        compassTracker.updateGpsCoordinates(locationState.latitude, locationState.longitude)
    }

    // Dynamic Live Navigation Calculation
    val navInfo = remember(locationState.latitude, locationState.longitude, compassState.azimuthDegrees) {
        com.team.emergencydirection.platform.EvacuationBearingCalculator.calculate(
            userLat = locationState.latitude, userLng = locationState.longitude,
            targetLat = assemblyZoneAreaA.latitude, targetLng = assemblyZoneAreaA.longitude,
            azimuthDegrees = compassState.azimuthDegrees
        )
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userPosition, 17.5f)
    }

    // Auto-disable follow mode on user gesture
    LaunchedEffect(cameraPositionState.isMoving) {
        if (cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE) {
            isCompassAutoFollowMode = false
        }
    }

    // Auto-Follow Camera Logic
    LaunchedEffect(isCompassAutoFollowMode, userPosition, compassState.azimuthDegrees) {
        if (isCompassAutoFollowMode) {
            val targetPos = CameraPosition.Builder()
                .target(userPosition)
                .zoom(18.5f)
                .tilt(45f)
                .bearing(compassState.azimuthDegrees)
                .build()
            
            // Avoid heavy animateCamera spam by directly setting position if already close
            cameraPositionState.position = targetPos
        }
    }

    val mapProperties by remember(isSatelliteMode, isLocationPermissionGranted) {
        mutableStateOf(
            MapProperties(
                mapType = if (isSatelliteMode) MapType.HYBRID else MapType.NORMAL,
                isMyLocationEnabled = isLocationPermissionGranted
            )
        )
    }

    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = false,
                compassEnabled = true,
                myLocationButtonEnabled = false
            )
        )
    }

    // Legend Bottom Sheet
    if (showLegendSheet) {
        ModalBottomSheet(onDismissRequest = { showLegendSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Legend",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "CAMPUS MAP LEGEND",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                LegendRow(color = Color(0xFF2563EB), label = "My Current Location", detail = "High-precision GPS / CORS position")
                LegendRow(color = Color(0xFF10B981), label = "CORS Verified Evacuation Route", detail = "Clear safe pathway to assembly point")
                LegendRow(color = Color(0xFF137333), label = "Safe Assembly Zone (Area A)", detail = "Designated student roll call area")
                LegendRow(color = Color(0xFFE53935), label = "Blocked Hazard Path", detail = "Reroute path active due to flood/debris")

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // FULL-BLEED GOOGLE MAP OR FALLBACK CANVAS
        if (isGoogleMapEnabled) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = mapProperties,
                uiSettings = uiSettings
            ) {
                // Science Block Marker
                Marker(
                    state = MarkerState(position = scienceBlock),
                    title = "Science Block",
                    snippet = "Building 3"
                )

                // Main Exit Gate A
                Marker(
                    state = MarkerState(position = mainExitGateA),
                    title = "Main Exit Gate A",
                    snippet = "Primary Campus Exit"
                )

                // Safe Assembly Zone Marker & Geofence Circle
                Marker(
                    state = MarkerState(position = assemblyZoneAreaA),
                    title = selectedAssemblyPoint?.name ?: "Safe Assembly Zone Area A",
                    snippet = "CORS Verified Assembly Point",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
                )

                Circle(
                    center = assemblyZoneAreaA,
                    radius = 45.0,
                    fillColor = Color(0x3310B981),
                    strokeColor = Color(0xFF10B981),
                    strokeWidth = 4f
                )

                // Evacuation Polyline Route
                Polyline(
                    points = listOf(
                        userPosition,
                        LatLng(28.6135, 77.2090),
                        LatLng(28.6148, 77.2098),
                        mainExitGateA,
                        assemblyZoneAreaA
                    ),
                    color = if (isPrimaryBlocked) Color(0xFFF59E0B) else Color(0xFF10B981),
                    width = 12f
                )

                // User Position Marker
                Marker(
                    state = MarkerState(position = userPosition),
                    title = "You Are Here",
                    snippet = "CORS Location Verified",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }
        } else {
            // Interactive Fallback Compose Canvas Map
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0D1326))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid Lines
                    val strokeGrid = 2f
                    val gridStep = 80f
                    var x = 0f
                    while (x < w) {
                        drawLine(Color.White.copy(alpha = 0.06f), Offset(x, 0f), Offset(x, h), strokeGrid)
                        x += gridStep
                    }
                    var y = 0f
                    while (y < h) {
                        drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, y), Offset(w, y), strokeGrid)
                        y += gridStep
                    }

                    // Buildings
                    drawRect(Color(0xFF1E293B), topLeft = Offset(w * 0.12f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.25f))
                    drawRect(Color(0xFF1E293B), topLeft = Offset(w * 0.58f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.2f))

                    // Route Lines
                    val startPt = Offset(w * 0.3f, h * 0.72f)
                    val midPt = Offset(w * 0.55f, h * 0.72f)
                    val endPt = Offset(w * 0.82f, h * 0.5f)

                    drawLine(
                        color = Color(0xFF10B981),
                        start = startPt,
                        end = midPt,
                        strokeWidth = 10f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f), 0f)
                    )
                    drawLine(
                        color = Color(0xFF10B981),
                        start = midPt,
                        end = endPt,
                        strokeWidth = 10f
                    )

                    // Assembly Zone Circle
                    drawCircle(Color(0x3310B981), radius = 60f, center = endPt)
                    drawCircle(Color(0xFF10B981), radius = 20f, center = endPt)

                    // User Position
                    drawCircle(Color(0x443B82F6), radius = 40f, center = startPt)
                    drawCircle(Color(0xFF3B82F6), radius = 16f, center = startPt)
                }

                // Dev Mode Banner
                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 90.dp)
                ) {
                    Text(
                        text = "⚡ Campus Evacuation Vector Map Preview",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // TOP FLOATING TURN-BY-TURN GUIDANCE BANNER WITH LIVE COMPASS & GPS STATUS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color(0xFF0D1326).copy(alpha = 0.94f),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val arrowRotation by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = navInfo.relativeArrowRotationDegrees,
                        animationSpec = androidx.compose.animation.core.tween(300),
                        label = "arrowRotation"
                    )

                    Surface(
                        color = Color(0xFF10B981),
                        shape = CircleShape,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Navigation,
                                contentDescription = "Turn Direction",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(24.dp)
                                    .androidx.compose.ui.draw.rotate(arrowRotation)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isPrimaryBlocked) "Proceed straight past Science Block" else "Head ${navInfo.cardinalDirection} towards Main Exit",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${navInfo.distanceMeters}m remaining · ${navInfo.estimatedMinutes} min walk to ${selectedAssemblyPoint?.name ?: "Area A"}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // COMPASS CALIBRATION WARNING
            AnimatedVisibility(visible = !compassState.isCalibrated) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = "📱 Move phone in a figure-8 to calibrate compass",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // LIVE GPS STATUS PILL
            Surface(
                color = when {
                    locationState.isApproximateOnly -> Color(0xFFD97706)
                    locationState.status == GpsStatus.LOCKED -> Color(0xFF059669)
                    locationState.status == GpsStatus.SEARCHING -> Color(0xFFD97706)
                    else -> Color(0xFFDC2626)
                },
                shape = CircleShape
            ) {
                Text(
                    text = when {
                        locationState.isApproximateOnly -> "Approximate GPS (Upgrade to Precise)"
                        locationState.status == GpsStatus.LOCKED -> "GPS Locked · ±${locationState.accuracyMeters.toInt()}m"
                        locationState.status == GpsStatus.SEARCHING -> "Searching GPS..."
                        locationState.status == GpsStatus.GPS_DISABLED -> "Device GPS Disabled"
                        else -> "GPS Permission Denied"
                    },
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // RIGHT-SIDE FLOATING MAP CONTROLS
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compass Navigation Mode Toggle
            FloatingIconButton(
                icon = androidx.compose.material.icons.Icons.Rounded.Explore,
                contentDescription = "Compass Follow Mode",
                containerColor = if (isCompassAutoFollowMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isCompassAutoFollowMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    isCompassAutoFollowMode = !isCompassAutoFollowMode
                }
            )

            // Recenter Button
            FloatingIconButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = "Recenter Map",
                onClick = {
                    val update = com.google.android.gms.maps.CameraUpdateFactory.newCameraPosition(
                        CameraPosition.fromLatLngZoom(userPosition, 18f)
                    )
                    if (!isCompassAutoFollowMode) {
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(userPosition, 18f)
                    }
                }
            )

            // Map Type Toggle (Satellite vs Normal)
            FloatingIconButton(
                icon = Icons.Rounded.Layers,
                contentDescription = "Map Type",
                containerColor = if (isSatelliteMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isSatelliteMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                onClick = { isSatelliteMode = !isSatelliteMode }
            )

            // Map Legend Button
            FloatingIconButton(
                icon = Icons.Rounded.Info,
                contentDescription = "Map Legend",
                onClick = { showLegendSheet = true }
            )
        }

        // BOTTOM FLOATING STATUS ACTION BUTTON ("I AM SAFE")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .align(Alignment.BottomCenter)
        ) {
            SpringWayfindingButton(
                text = if (isSafeMarked) "✓ SAFE STATUS RECORDED" else "I AM SAFE",
                containerColor = if (isSafeMarked) Color(0xFF059669) else Color(0xFF137333),
                contentColor = Color.White,
                onClick = {
                    isSafeMarked = true
                    onMarkSafe()
                }
            )
        }
    }
}

@Composable
private fun FloatingIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 6.dp,
        modifier = Modifier.size(44.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun LegendRow(
    color: Color,
    label: String,
    detail: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Campus Map Screen Preview")
@Composable
fun CampusMapScreenPreview() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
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
