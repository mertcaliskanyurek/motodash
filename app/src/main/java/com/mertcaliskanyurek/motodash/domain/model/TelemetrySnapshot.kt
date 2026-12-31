package com.mertcaliskanyurek.motodash.domain.model

data class TelemetrySnapshot(
    val speedMetersPerSec: Float? = null,
    val altitudeMeters: Double? = null,
    val gpsBearingDegrees: Float? = null,
    val hasGpsFix: Boolean = false,
    val rawLeanDegrees: Float = 0f,
    val calibratedLeanDegrees: Float = 0f,
    val headingDegrees: Float? = null,
    val batteryPercent: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val isCharging: Boolean = false,
    val ambientLux: Float? = null
)
