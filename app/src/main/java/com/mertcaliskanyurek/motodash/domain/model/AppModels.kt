package com.mertcaliskanyurek.motodash.domain.model

data class MediaPlaybackState(
    val hasPermission: Boolean = false,
    val hasActiveSession: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val packageName: String? = null,
    val artworkKey: String? = null
)

data class InstalledApp(
    val packageName: String,
    val label: String
)

data class PermissionSnapshot(
    val hasLocationPermission: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val isDefaultHomeApp: Boolean = false
) {
    val allCoreGranted: Boolean
        get() = hasLocationPermission && hasNotificationAccess && hasOverlayPermission
}
