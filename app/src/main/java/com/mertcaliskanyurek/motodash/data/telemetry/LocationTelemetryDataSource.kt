package com.mertcaliskanyurek.motodash.data.telemetry

import android.annotation.SuppressLint
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.mertcaliskanyurek.motodash.core.permissions.PermissionStatusProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

data class LocationSample(
    val speedMetersPerSec: Float? = null,
    val altitudeMeters: Double? = null,
    val bearingDegrees: Float? = null,
    val hasGpsFix: Boolean = false
)

@Singleton
class LocationTelemetryDataSource @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient,
    private val permissionStatusProvider: PermissionStatusProvider
) {
    @SuppressLint("MissingPermission")
    fun locationUpdates(): Flow<LocationSample> = callbackFlow {
        if (!permissionStatusProvider.hasLocationPermission()) {
            trySend(LocationSample(hasGpsFix = false))
            awaitClose {}
            return@callbackFlow
        }

        val request = LocationRequest
            .Builder(Priority.PRIORITY_HIGH_ACCURACY, UPDATE_INTERVAL_MS)
            .setMinUpdateIntervalMillis(MIN_UPDATE_INTERVAL_MS)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                trySend(
                    LocationSample(
                        speedMetersPerSec = if (location.hasSpeed()) location.speed else 0f,
                        altitudeMeters = if (location.hasAltitude()) location.altitude else null,
                        bearingDegrees = if (location.hasBearing()) location.bearing else null,
                        hasGpsFix = true
                    )
                )
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            trySend(LocationSample(hasGpsFix = false))
        }

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }

    private companion object {
        const val UPDATE_INTERVAL_MS = 500L
        const val MIN_UPDATE_INTERVAL_MS = 250L
    }
}
