package com.mertcaliskanyurek.motodash.domain.telemetry

import com.mertcaliskanyurek.motodash.domain.model.SpeedUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class TelemetryMathTest {

    @Test
    fun convertSpeed_kmhAndMphAndNegativeClamp() {
        assertEquals(0, TelemetryMath.convertSpeed(-5f, SpeedUnit.KMH))
        assertEquals(36, TelemetryMath.convertSpeed(10f, SpeedUnit.KMH))
        assertEquals(108, TelemetryMath.convertSpeed(30f, SpeedUnit.KMH))
        assertEquals(22, TelemetryMath.convertSpeed(10f, SpeedUnit.MPH))
        assertEquals(67, TelemetryMath.convertSpeed(30f, SpeedUnit.MPH))
    }

    @Test
    fun isSpeedWarning_respectsBoundaryAndDisabledLimit() {
        assertFalse(TelemetryMath.isSpeedWarning(109, 110))
        assertTrue(TelemetryMath.isSpeedWarning(110, 110))
        assertTrue(TelemetryMath.isSpeedWarning(140, 110))
        assertFalse(TelemetryMath.isSpeedWarning(140, 0))
    }

    @Test
    fun lowPassFilter_convergesTowardTarget() {
        var value = 0f
        repeat(40) {
            value = TelemetryMath.lowPassFilter(value, 30f, alpha = 0.2f)
        }
        assertEquals(30f, value, 0.05f)
    }

    @Test
    fun calculateLeanAngle_handlesUprightAndFlatMountsIdentically() {
        val bankDeg = 35.0
        val bankRad = Math.toRadians(bankDeg)
        val g = 9.81

        // Upright windscreen mount (gravity mostly on Y)
        val gxUpright = (g * sin(bankRad)).toFloat()
        val gyUpright = (g * cos(bankRad)).toFloat()
        assertEquals(35f, TelemetryMath.calculateLeanAngleDegrees(gxUpright, gyUpright, 0f), 0.1f)

        // Flat tank mount (gravity mostly on Z)
        assertEquals(35f, TelemetryMath.calculateLeanAngleDegrees(gxUpright, 0f, gyUpright), 0.1f)

        // 45-degree angled handlebar mount
        val pitchComponent = (g * cos(bankRad) * cos(Math.toRadians(45.0))).toFloat()
        assertEquals(
            -35f,
            TelemetryMath.calculateLeanAngleDegrees(-gxUpright, pitchComponent, pitchComponent),
            0.1f
        )
    }

    @Test
    fun applyLeanCalibration_subtractsOffsetAndClampsToMaxRange() {
        assertEquals(0f, TelemetryMath.applyLeanCalibration(7.5f, 7.5f), 0.01f)
        assertEquals(65f, TelemetryMath.applyLeanCalibration(80f, 0f), 0.01f)
        assertEquals(-65f, TelemetryMath.applyLeanCalibration(-72f, 0f), 0.01f)
    }

    @Test
    fun azimuthNormalizationAndCardinals() {
        assertEquals(0, TelemetryMath.normalizeAzimuth(360f))
        assertEquals(350, TelemetryMath.normalizeAzimuth(-10f))
        assertEquals("N", TelemetryMath.azimuthToCardinal(0))
        assertEquals("N", TelemetryMath.azimuthToCardinal(355))
        assertEquals("NE", TelemetryMath.azimuthToCardinal(45))
        assertEquals("E", TelemetryMath.azimuthToCardinal(90))
        assertEquals("SE", TelemetryMath.azimuthToCardinal(135))
        assertEquals("S", TelemetryMath.azimuthToCardinal(180))
        assertEquals("SW", TelemetryMath.azimuthToCardinal(225))
        assertEquals("W", TelemetryMath.azimuthToCardinal(270))
        assertEquals("NW", TelemetryMath.azimuthToCardinal(315))
    }

    @Test
    fun formatAltitude_convertsMetricAndImperial() {
        assertEquals(1000 to "m", TelemetryMath.formatAltitude(1000.0, SpeedUnit.KMH))
        assertEquals(3281 to "ft", TelemetryMath.formatAltitude(1000.0, SpeedUnit.MPH))
    }

    @Test
    fun isBatteryOverheating_checksThreshold() {
        assertFalse(TelemetryMath.isBatteryOverheating(41.9f, 42))
        assertTrue(TelemetryMath.isBatteryOverheating(42.0f, 42))
        assertTrue(TelemetryMath.isBatteryOverheating(46.5f, 42))
    }
}
