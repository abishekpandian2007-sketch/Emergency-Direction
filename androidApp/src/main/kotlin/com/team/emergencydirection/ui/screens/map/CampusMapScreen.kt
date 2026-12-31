package com.team.emergencydirection.ui.screens

import android.location.Location
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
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
 * Powered by OpenFreeMap vector tiles via MapLibre Android SDK (100% free, zero API key required).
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

    // Initialize MapLibre safely
    remember(context) {
        try {
            MapLibre.getInstance(context)
        } catch (_: Exception) {}
        true
    }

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

    val isPrimaryBlocked = activeState.isPrimaryBlocked
    val selectedDestinationId by remember { mutableStateOf(activeState.effectiveAssemblyPoint?.pointId ?: "point-north-ground") }
    val selectedAssemblyPoint = assemblyPoints.firstOrNull { it.pointId == selectedDestinationId } ?: activeState.effectiveAssemblyPoint

    var showLegendSheet by remember { mutableStateOf(false) }
    var isDarkStyle by remember { mutableStateOf(false) }
    var isCompassAutoFollowMode by remember { mutableStateOf(false) }
    var isSafeMarked by remember { mutableStateOf(false) }

    val userLat = locationState.latitude
    val userLng = locationState.longitude
    val assemblyLat = 28.6155
    val assemblyLng = 77.2105

    val navInfo = remember(userLat, userLng, compassState.azimuthDegrees) {
        EvacuationBearingCalculator.calculate(
            userLat = userLat, userLng = userLng,
            targetLat = assemblyLat, targetLng = assemblyLng,
            azimuthDegrees = compassState.azimuthDegrees
        )
    }

    var mapController by remember { mutableStateOf<MapLibreMap?>(null) }

    // Auto-Follow Camera Logic
    LaunchedEffect(isCompassAutoFollowMode, userLat, userLng, compassState.azimuthDegrees) {
        mapController?.let { map ->
            if (isCompassAutoFollowMode) {
                val cameraPosition = CameraPosition.Builder()
                    .target(LatLng(userLat, userLng))
                    .zoom(18.0)
                    .tilt(45.0)
                    .bearing(compassState.azimuthDegrees.toDouble())
                    .build()
                map.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition), 800)
            }
        }
    }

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
                        text = "OPENFREEMAP LEGEND",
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
        // MapLibre Android MapView (100% Free OpenFreeMap Vector Tiles)
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    onCreate(null)
                    getMapAsync { map ->
                        mapController = map
                        val styleUrl = if (isDarkStyle) "https://tiles.openfreemap.org/styles/dark" else "https://tiles.openfreemap.org/styles/liberty"
                        map.setStyle(Style.Builder().fromUri(styleUrl)) { _ ->
                            map.cameraPosition = CameraPosition.Builder()
                                .target(LatLng(userLat, userLng))
                                .zoom(17.2)
                                .build()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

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
            FloatingIconButton(
                icon = Icons.Rounded.Explore,
                contentDescription = "Compass Follow Mode",
                containerColor = if (isCompassAutoFollowMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isCompassAutoFollowMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    isCompassAutoFollowMode = !isCompassAutoFollowMode
                }
            )

            FloatingIconButton(
                icon = Icons.Rounded.MyLocation,
                contentDescription = "Recenter Map",
                onClick = {
                    isCompassAutoFollowMode = false
                    mapController?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(userLat, userLng), 18.0), 800)
                }
            )

            FloatingIconButton(
                icon = Icons.Rounded.Layers,
                contentDescription = "Map Style",
                containerColor = if (isDarkStyle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = if (isDarkStyle) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    isDarkStyle = !isDarkStyle
                    val styleUrl = if (isDarkStyle) "https://tiles.openfreemap.org/styles/dark" else "https://tiles.openfreemap.org/styles/liberty"
                    mapController?.setStyle(Style.Builder().fromUri(styleUrl))
                }
            )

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
