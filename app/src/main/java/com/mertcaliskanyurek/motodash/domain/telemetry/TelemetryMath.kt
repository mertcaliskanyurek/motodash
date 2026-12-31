package com.mertcaliskanyurek.motodash.domain.telemetry

import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

object TelemetryMath {
    private const val MPS_TO_KMH = 3.6f
    private const val MPS_TO_MPH = 2.2369363f
    private const val METERS_TO_FEET = 3.28084
    private const val MAX_LEAN_ANGLE_DEG = 65f
    private const val FULL_CIRCLE_DEG = 360f
    private const val SECTOR_SIZE_DEG = 45f
    private const val SECTOR_HALF_DEG = 22.5f
    const val DEFAULT_LOW_PASS_ALPHA = 0.15f
    const val MIN_GPS_BEARING_SPEED_MPS = 1.5f

    private val CARDINALS = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

    fun convertSpeed(metersPerSecond: Float, unit: SpeedUnit): Int {
        val safeMps = metersPerSecond.coerceAtLeast(0f)
        val factor = when (unit) {
            SpeedUnit.KMH -> MPS_TO_KMH
            SpeedUnit.MPH -> MPS_TO_MPH
        }
        return (safeMps * factor).roundToInt()
    }

    fun isSpeedWarning(displayedSpeed: Int, limit: Int): Boolean =
        limit > 0 && displayedSpeed >= limit

    fun lowPassFilter(
        previous: Float,
        current: Float,
        alpha: Float = DEFAULT_LOW_PASS_ALPHA
    ): Float {
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        return previous + clampedAlpha * (current - previous)
    }

    /**
     * Computes gimbal-lock-free bank/lean angle in degrees from gravity vector
     * components expressed in screen-remapped coordinates.
     */
    fun calculateLeanAngleDegrees(
        gxScreen: Float,
        gyScreen: Float,
        gzScreen: Float
    ): Float {
        val orthogonal = hypot(gyScreen.toDouble(), gzScreen.toDouble())
        if (orthogonal == 0.0 && gxScreen == 0f) return 0f
        return Math.toDegrees(atan2(gxScreen.toDouble(), orthogonal)).toFloat()
    }

    fun applyLeanCalibration(rawDegrees: Float, offsetDegrees: Float): Float =
        (rawDegrees - offsetDegrees).coerceIn(-MAX_LEAN_ANGLE_DEG, MAX_LEAN_ANGLE_DEG)

    fun normalizeAzimuth(degrees: Float): Int {
        val normalized = ((degrees % FULL_CIRCLE_DEG) + FULL_CIRCLE_DEG) % FULL_CIRCLE_DEG
        return normalized.roundToInt() % FULL_CIRCLE_DEG.toInt()
    }

    fun azimuthToCardinal(degrees: Int): String {
        val normalized = normalizeAzimuth(degrees.toFloat())
        val index = (((normalized + SECTOR_HALF_DEG) / SECTOR_SIZE_DEG).toInt()) % CARDINALS.size
        return CARDINALS[index]
    }

    fun formatAltitude(meters: Double, unit: SpeedUnit): Pair<Int, String> = when (unit) {
        SpeedUnit.KMH -> meters.roundToInt() to unit.altitudeLabel
        SpeedUnit.MPH -> (meters * METERS_TO_FEET).roundToInt() to unit.altitudeLabel
    }

    fun isBatteryOverheating(tempCelsius: Float, thresholdCelsius: Int): Boolean =
        tempCelsius >= thresholdCelsius
}
