package com.mertcaliskanyurek.motodash.data.telemetry

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.mertcaliskanyurek.motodash.domain.telemetry.TelemetryMath
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

data class MotionSample(
    val rawLeanDegrees: Float = 0f,
    val azimuthDegrees: Float? = null
)

@Singleton
class MotionSensorDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sensorManager: SensorManager?
) {
    fun motionUpdates(): Flow<MotionSample> = callbackFlow {
        val manager = sensorManager
        if (manager == null) {
            trySend(MotionSample())
            awaitClose {}
            return@callbackFlow
        }

        val rotationVector = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        var smoothedLean = 0f
        var smoothedAzimuth: Float? = null
        val rotationMatrix = FloatArray(MATRIX_SIZE)
        val remappedMatrix = FloatArray(MATRIX_SIZE)
        val orientation = FloatArray(ORIENTATION_SIZE)
        val gravity = FloatArray(VECTOR_SIZE)
        val geomagnetic = FloatArray(VECTOR_SIZE)
        var hasGravity = false
        var hasGeomagnetic = false

        fun emitFromRotationMatrix() {
            val (axisX, axisY) = getRemapAxes()
            SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
            val rawLean = TelemetryMath.calculateLeanAngleDegrees(
                gxScreen = remappedMatrix[INDEX_GX],
                gyScreen = remappedMatrix[INDEX_GY],
                gzScreen = remappedMatrix[INDEX_GZ]
            )
            smoothedLean = TelemetryMath.lowPassFilter(smoothedLean, rawLean)

            SensorManager.getOrientation(remappedMatrix, orientation)
            val azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
            val prevAzimuth = smoothedAzimuth
            smoothedAzimuth = if (prevAzimuth == null) {
                azimuthDeg
            } else {
                smoothAngle(prevAzimuth, azimuthDeg, TelemetryMath.DEFAULT_LOW_PASS_ALPHA)
            }
            trySend(MotionSample(rawLeanDegrees = smoothedLean, azimuthDegrees = smoothedAzimuth))
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        emitFromRotationMatrix()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        event.values.copyInto(gravity, endIndex = VECTOR_SIZE)
                        hasGravity = true
                        if (hasGeomagnetic &&
                            SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                        ) {
                            emitFromRotationMatrix()
                        } else {
                            val rawLean = TelemetryMath.calculateLeanAngleDegrees(
                                gxScreen = gravity[1],
                                gyScreen = gravity[0],
                                gzScreen = gravity[2]
                            )
                            smoothedLean = TelemetryMath.lowPassFilter(smoothedLean, rawLean)
                            trySend(MotionSample(rawLeanDegrees = smoothedLean, azimuthDegrees = smoothedAzimuth))
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        event.values.copyInto(geomagnetic, endIndex = VECTOR_SIZE)
                        hasGeomagnetic = true
                        if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            emitFromRotationMatrix()
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationVector != null) {
            manager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (accelerometer != null) {
                manager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            }
            if (magnetometer != null) {
                manager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }
        }

        awaitClose { manager.unregisterListener(listener) }
    }

    fun ambientLuxUpdates(): Flow<Float?> = callbackFlow {
        val manager = sensorManager
        val lightSensor = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (manager == null || lightSensor == null) {
            trySend(null)
            awaitClose {}
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                event.values.firstOrNull()?.let { trySend(it) }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        manager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        awaitClose { manager.unregisterListener(listener) }
    }

    private fun getRemapAxes(): Pair<Int, Int> {
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_90

        return when (rotation) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
    }

    private fun smoothAngle(previous: Float, current: Float, alpha: Float): Float {
        var delta = (current - previous) % FULL_CIRCLE
        if (delta > HALF_CIRCLE) delta -= FULL_CIRCLE
        if (delta < -HALF_CIRCLE) delta += FULL_CIRCLE
        return previous + alpha * delta
    }

    private companion object {
        const val MATRIX_SIZE = 9
        const val ORIENTATION_SIZE = 3
        const val VECTOR_SIZE = 3
        const val INDEX_GX = 6
        const val INDEX_GY = 7
        const val INDEX_GZ = 8
        const val FULL_CIRCLE = 360f
        const val HALF_CIRCLE = 180f
    }
}
