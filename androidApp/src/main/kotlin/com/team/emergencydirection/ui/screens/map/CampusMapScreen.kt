package com.team.emergencydirection.ui.screens

import android.location.Location
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.team.emergencydirection.location.EmergencyLocationService
import com.team.emergencydirection.location.GpsStatus
import com.team.emergencydirection.location.LiveLocationTracker
import com.team.emergencydirection.model.AssemblyPoint
import com.team.emergencydirection.model.BlockedPath
import com.team.emergencydirection.model.DisasterAlert
import com.team.emergencydirection.model.EvacuationPlan
import com.team.emergencydirection.model.EvacuationStateResolver
import com.team.emergencydirection.model.SafeRoute
import com.team.emergencydirection.platform.CompassHeadingTracker
import com.team.emergencydirection.platform.EvacuationBearingCalculator
import com.team.emergencydirection.ui.components.SpringWayfindingButton
import com.team.emergencydirection.ui.theme.*

/**
 * Android 16 Material 3 Expressive Edge-to-Edge Campus Map Screen.
 * Features:
 * - Real-time exact GPS tracking and smooth True-North Compass rotation.
 * - Live GPS status pill & Turn-by-Turn Navigation banner at top.
 * - Compass Heading-Up auto-follow mode toggle.
 * - Full-bleed Google Maps interactive layout with LatLng markers.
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
    val context = LocalContext.current

    // Live Location Engine
    val locationTracker = remember { LiveLocationTracker(context) }
    val locationState by locationTracker.locationState.collectAsState()

    // Live Compass Tracker
    val compassTracker = remember { CompassHeadingTracker(context) }
    val compassState by compassTracker.compassState.collectAsState()

    DisposableEffect(Unit) {
        locationTracker.startTracking()
        compassTracker.startTracking()
        EmergencyLocationService.start(context)
        onDispose {
            locationTracker.stopTracking()
            compassTracker.stopTracking()
        }
    }

    LaunchedEffect(locationState.latitude, locationState.longitude) {
        compassTracker.updateGpsCoordinates(locationState.latitude, locationState.longitude)
    }

    val activeState = remember(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths) {
        EvacuationStateResolver.resolve(activeAlerts, evacuationPlans, assemblyPoints, safeRoutes, blockedPaths)
    }

    val effectiveRoute = activeState.effectiveRoute
    val isPrimaryBlocked = activeState.isPrimaryBlocked
    val selectedDestinationId by remember { mutableStateOf(activeState.effectiveAssemblyPoint?.pointId ?: "point-north-ground") }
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

    // Dynamic Live Navigation Calculation
    val navInfo = remember(locationState.latitude, locationState.longitude, compassState.azimuthDegrees) {
        EvacuationBearingCalculator.calculate(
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
        if (isGoogleMapEnabled && !androidx.compose.ui.platform.LocalInspectionMode.current) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = mapProperties,
                uiSettings = uiSettings
            ) {
                Marker(
                    state = MarkerState(position = scienceBlock),
                    title = "Science Block",
                    snippet = "Building 3"
                )

                Marker(
                    state = MarkerState(position = mainExitGateA),
                    title = "Main Exit Gate A",
                    snippet = "Primary Campus Exit"
                )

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

                Marker(
                    state = MarkerState(position = userPosition),
                    title = "You Are Here (Live GPS)",
                    snippet = "Accuracy ±${locationState.accuracyMeters.toInt()}m",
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

                    drawRect(Color(0xFF1E293B), topLeft = Offset(w * 0.12f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.35f, h * 0.25f))
                    drawRect(Color(0xFF1E293B), topLeft = Offset(w * 0.58f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.2f))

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

                    drawCircle(Color(0x3310B981), radius = 60f, center = endPt)
                    drawCircle(Color(0xFF10B981), radius = 20f, center = endPt)

                    drawCircle(Color(0x443B82F6), radius = 40f, center = startPt)
                    drawCircle(Color(0xFF3B82F6), radius = 16f, center = startPt)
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
                    val arrowRotation by animateFloatAsState(
                        targetValue = navInfo.relativeArrowRotationDegrees,
                        animationSpec = tween(300),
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
                                    .rotate(arrowRotation)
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
                icon = Icons.Rounded.Explore,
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

@Preview(name = "1. Active Evacuation - Light", showSystemUi = true)
@Composable
fun CampusMapScreenPreviewLight() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.LIGHT) {
        Surface {
            CampusMapScreen(
                activeAlerts = listOf(com.team.emergencydirection.ui.preview.PreviewData.MockCriticalAlert),
                evacuationPlans = com.team.emergencydirection.ui.preview.PreviewData.MockEvacuationPlansActive,
                assemblyPoints = com.team.emergencydirection.ui.preview.PreviewData.MockAssemblyPoints,
                safeRoutes = com.team.emergencydirection.ui.preview.PreviewData.MockSafeRoutes,
                blockedPaths = listOf()
            )
        }
    }
}

@Preview(name = "2. All Clear - Dark", showSystemUi = true)
@Composable
fun CampusMapScreenPreviewDark() {
    MaterialExpressiveTheme(themeMode = AppThemeMode.DARK) {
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
