package com.mertcaliskanyurek.motodash.data.telemetry

import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import com.mertcaliskanyurek.motodash.domain.telemetry.TelemetryMath
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class DefaultTelemetryRepository @Inject constructor(
    private val locationDataSource: LocationTelemetryDataSource,
    private val motionDataSource: MotionSensorDataSource,
    private val batteryDataSource: BatteryTelemetryDataSource,
    private val settingsRepository: SettingsRepository
) : TelemetryRepository {

    private val permissionRefreshTrigger = MutableStateFlow(0)

    private val locationFlow: Flow<LocationSample> = permissionRefreshTrigger
        .flatMapLatest { locationDataSource.locationUpdates() }
        .onStart { emit(LocationSample()) }

    private val leanOffsetFlow: Flow<Float> = settingsRepository.settings
        .map { it.leanCalibrationOffsetDeg }

    override val telemetry: Flow<TelemetrySnapshot> = combine(
        locationFlow,
        motionDataSource.motionUpdates().onStart { emit(MotionSample()) },
        batteryDataSource.batteryUpdates().onStart { emit(BatterySample()) },
        motionDataSource.ambientLuxUpdates().onStart { emit(null) },
        leanOffsetFlow
    ) { location, motion, battery, lux, leanOffset ->
        val speedMps = location.speedMetersPerSec
        val heading = if (
            location.bearingDegrees != null &&
            speedMps != null &&
            speedMps >= TelemetryMath.MIN_GPS_BEARING_SPEED_MPS
        ) {
            location.bearingDegrees
        } else {
            motion.azimuthDegrees
        }

        TelemetrySnapshot(
            speedMetersPerSec = speedMps,
            altitudeMeters = location.altitudeMeters,
            gpsBearingDegrees = location.bearingDegrees,
            hasGpsFix = location.hasGpsFix,
            rawLeanDegrees = motion.rawLeanDegrees,
            calibratedLeanDegrees = TelemetryMath.applyLeanCalibration(motion.rawLeanDegrees, leanOffset),
            headingDegrees = heading,
            batteryPercent = battery.percent,
            batteryTempCelsius = battery.tempCelsius,
            isCharging = battery.isCharging,
            ambientLux = lux
        )
    }

    override fun refreshPermissions() {
        permissionRefreshTrigger.value += 1
    }
}
