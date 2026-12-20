package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class QiblaCompassSensor(context: Context) : SensorEventListener {

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _azimuth = MutableStateFlow(0f)
    val azimuth: StateFlow<Float> = _azimuth.asStateFlow()

    private val _accuracy = MutableStateFlow(SensorManager.SENSOR_STATUS_ACCURACY_HIGH)
    val accuracy: StateFlow<Int> = _accuracy.asStateFlow()

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false
    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private var currentAzimuth = 0f
    private val alpha = 0.15f

    fun startListening() {
        val sm = sensorManager ?: return
        try {
            if (rotationSensor != null) {
                sm.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                accelerometer?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
                magnetometer?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            }
        } catch (_: Throwable) {}
    }

    fun stopListening() {
        try {
            sensorManager?.unregisterListener(this)
        } catch (_: Throwable) {}
        hasGravity = false
        hasGeomagnetic = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_X, SensorManager.AXIS_Y, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientationAngles)
                val rawAzimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                if (!rawAzimuth.isNaN()) {
                    val normalizedAzimuth = (rawAzimuth + 360f) % 360f
                    smoothAndEmit(normalizedAzimuth)
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val len = minOf(event.values.size, gravity.size)
                System.arraycopy(event.values, 0, gravity, 0, len)
                hasGravity = true
                if (hasGeomagnetic) calculateOrientation()
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val len = minOf(event.values.size, geomagnetic.size)
                System.arraycopy(event.values, 0, geomagnetic, 0, len)
                hasGeomagnetic = true
                if (hasGravity) calculateOrientation()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        _accuracy.value = accuracy
    }

    private fun calculateOrientation() {
        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
            SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_X, SensorManager.AXIS_Y, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientationAngles)
            val rawAzimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
            if (!rawAzimuth.isNaN()) {
                val normalizedAzimuth = (rawAzimuth + 360f) % 360f
                smoothAndEmit(normalizedAzimuth)
            }
        }
    }

    private fun smoothAndEmit(newAzimuth: Float) {
        var diff = newAzimuth - currentAzimuth
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f

        currentAzimuth = (currentAzimuth + alpha * diff + 360f) % 360f
        if (abs(currentAzimuth - _azimuth.value) >= 0.25f) {
            _azimuth.value = currentAzimuth
        }
    }
}
