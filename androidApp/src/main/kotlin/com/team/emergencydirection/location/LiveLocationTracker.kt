package com.team.emergencydirection.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GpsStatus {
    SEARCHING,
    LOCKED,
    GPS_DISABLED,
    PERMISSION_DENIED
}

data class LiveLocationState(
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val accuracyMeters: Float = 0f,
    val bearing: Float = 0f,
    val speedMps: Float = 0f,
    val timestamp: Long = System.currentTimeMillis(),
    val status: GpsStatus = GpsStatus.SEARCHING,
    val isApproximateOnly: Boolean = false
)

class LiveLocationTracker(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _locationState = MutableStateFlow(LiveLocationState())
    val locationState: StateFlow<LiveLocationState> = _locationState.asStateFlow()

    private var isTracking = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val lastLocation = result.lastLocation ?: return
            updateLocationState(lastLocation, GpsStatus.LOCKED)
        }

        override fun onLocationAvailability(availability: LocationAvailability) {
            if (!availability.isLocationAvailable) {
                if (_locationState.value.status != GpsStatus.PERMISSION_DENIED) {
                    _locationState.value = _locationState.value.copy(status = GpsStatus.GPS_DISABLED)
                }
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineGranted || coarseGranted
    }

    private fun isApproximateOnly(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return coarseGranted && !fineGranted
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (!hasLocationPermission()) {
            _locationState.value = _locationState.value.copy(status = GpsStatus.PERMISSION_DENIED)
            return
        }

        if (isTracking) return
        isTracking = true

        _locationState.value = _locationState.value.copy(
            status = GpsStatus.SEARCHING,
            isApproximateOnly = isApproximateOnly()
        )

        // Instant camera lock fallback using last known location
        fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null && _locationState.value.status == GpsStatus.SEARCHING) {
                updateLocationState(loc, GpsStatus.LOCKED)
            }
        }

        // Configure High-Accuracy Location Request (Priority 2000ms update, 1000ms min, 1m min distance)
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateIntervalMillis(1000L)
            .setMinUpdateDistanceMeters(1f)
            .setWaitForAccurateLocation(true)
            .build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    fun stopTracking() {
        if (!isTracking) return
        isTracking = false
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun updateLocationState(location: Location, status: GpsStatus) {
        _locationState.value = LiveLocationState(
            latitude = location.latitude,
            longitude = location.longitude,
            accuracyMeters = location.accuracy,
            bearing = location.bearing,
            speedMps = location.speed,
            timestamp = location.time,
            status = status,
            isApproximateOnly = isApproximateOnly()
        )
    }
}
