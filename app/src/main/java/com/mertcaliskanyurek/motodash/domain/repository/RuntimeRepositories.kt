package com.mertcaliskanyurek.motodash.domain.repository

import com.mertcaliskanyurek.motodash.domain.model.InstalledApp
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    val telemetry: Flow<TelemetrySnapshot>
    fun refreshPermissions()
}

interface MediaRepository {
    val playbackState: Flow<MediaPlaybackState>
    fun togglePlayPause()
    fun skipNext()
    fun skipPrevious()
    fun refreshSessions()
}

interface InstalledAppsRepository {
    val installedApps: Flow<List<InstalledApp>>
    suspend fun refreshApps()
    fun resolveDefaultNavigationPackage(): String?
    fun resolveDefaultDialerPackage(): String?
}
