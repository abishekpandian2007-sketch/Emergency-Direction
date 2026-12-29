package com.team.emergencydirection.platform

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

data class CompassState(
    val azimuthDegrees: Float = 0f,
    val isCalibrated: Boolean = true,
    val hasCompassSensor: Boolean = true
)

/**
 * Lifecycle-aware, battery-safe compass tracker with True North correction
 * and shortest-arc wrap-safe low-pass smoothing.
 */
class CompassHeadingTracker(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val rotationVectorSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometerSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _compassState = MutableStateFlow(
        CompassState(hasCompassSensor = rotationVectorSensor != null || (accelerometerSensor != null && magnetometerSensor != null))
    )
    val compassState: StateFlow<CompassState> = _compassState.asStateFlow()

    private var isTracking = false
    private var lastAzimuth = 0f

    // Fallback variables
    private var gravity: FloatArray? = null
    private var geomagnetic: FloatArray? = null

    // For True North offset
    private var currentDeclination: Float = 0f

    fun updateGpsCoordinates(lat: Double, lon: Double, altitude: Double = 0.0) {
        val geoField = GeomagneticField(
            lat.toFloat(),
            lon.toFloat(),
            altitude.toFloat(),
            System.currentTimeMillis()
        )
        currentDeclination = geoField.declination
    }

    fun startTracking() {
        if (isTracking) return
        isTracking = true

        if (rotationVectorSensor != null) {
            sensorManager.registerListener(this, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelerometerSensor != null && magnetometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, magnetometerSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            _compassState.value = _compassState.value.copy(hasCompassSensor = false)
        }
    }

    fun stopTracking() {
        if (!isTracking) return
        isTracking = false
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        var rawAzimuth: Float? = null
        var isCalibrated = true

        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)
            rawAzimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()

            if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || event.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                isCalibrated = false
            }
        } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            gravity = event.values.clone()
        } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            geomagnetic = event.values.clone()
            if (event.accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || event.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                isCalibrated = false
            }
        }

        if (rawAzimuth == null && gravity != null && geomagnetic != null) {
            val r = FloatArray(9)
            val i = FloatArray(9)
            val success = SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)
            if (success) {
                val orientation = FloatArray(3)
                SensorManager.getOrientation(r, orientation)
                rawAzimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
            }
        }

        if (rawAzimuth != null) {
            // Apply true north declination offset
            var trueAzimuth = (rawAzimuth + currentDeclination + 360f) % 360f

            // Shortest-arc wrap-safe low-pass filter (Alpha ~0.15f for smooth UI)
            val alpha = 0.15f
            var delta = ((trueAzimuth - lastAzimuth + 540f) % 360f) - 180f
            
            // Fast snap if delta is very large (first lock)
            if (abs(delta) > 90f) {
                lastAzimuth = trueAzimuth
            } else {
                lastAzimuth = (lastAzimuth + alpha * delta + 360f) % 360f
            }

            _compassState.value = _compassState.value.copy(
                azimuthDegrees = lastAzimuth,
                isCalibrated = isCalibrated,
                hasCompassSensor = true
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
            _compassState.value = _compassState.value.copy(
                isCalibrated = (accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE && accuracy != SensorManager.SENSOR_STATUS_ACCURACY_LOW)
            )
        }
    }
}
