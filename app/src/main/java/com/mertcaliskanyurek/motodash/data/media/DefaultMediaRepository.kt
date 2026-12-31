package com.mertcaliskanyurek.motodash.data.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import com.mertcaliskanyurek.motodash.core.permissions.PermissionStatusProvider
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.repository.MediaRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultMediaRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionStatusProvider: PermissionStatusProvider,
    private val artworkProvider: MediaArtworkProvider
) : MediaRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val listenerComponent = ComponentName(context, MotoNotificationListenerService::class.java)

    private val _playbackState = MutableStateFlow(MediaPlaybackState())
    override val playbackState: Flow<MediaPlaybackState> = _playbackState.asStateFlow()

    private var activeController: MediaController? = null
    private var sessionsListenerRegistered = false

    private val activeSessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindController(selectPreferredController(controllers.orEmpty()))
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentControllerState()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentControllerState()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    init {
        scope.launch {
            MotoNotificationListenerService.connectionEvents.collect {
                refreshSessions()
            }
        }
        refreshSessions()
    }

    override fun togglePlayPause() {
        val controller = activeController ?: run {
            refreshSessions()
            activeController
        } ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    override fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    override fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    override fun refreshSessions() {
        val hasPermission = permissionStatusProvider.hasNotificationAccess()
        if (!hasPermission || sessionManager == null) {
            unregisterSessionsListener()
            bindController(null)
            artworkProvider.updateArtwork(null)
            _playbackState.value = MediaPlaybackState(hasPermission = false)
            return
        }

        try {
            if (!sessionsListenerRegistered) {
                sessionManager.addOnActiveSessionsChangedListener(activeSessionsListener, listenerComponent)
                sessionsListenerRegistered = true
            }
            val controllers = sessionManager.getActiveSessions(listenerComponent)
            bindController(selectPreferredController(controllers))
        } catch (_: SecurityException) {
            sessionsListenerRegistered = false
            bindController(null)
            artworkProvider.updateArtwork(null)
            _playbackState.value = MediaPlaybackState(hasPermission = false)
        }
    }

    private fun unregisterSessionsListener() {
        if (!sessionsListenerRegistered || sessionManager == null) return
        try {
            sessionManager.removeOnActiveSessionsChangedListener(activeSessionsListener)
        } catch (_: SecurityException) {
            // Listener already detached.
        } finally {
            sessionsListenerRegistered = false
        }
    }

    private fun selectPreferredController(controllers: List<MediaController>): MediaController? =
        controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: controllers.firstOrNull()

    private fun bindController(newController: MediaController?) {
        if (activeController?.sessionToken != newController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = newController
            activeController?.registerCallback(controllerCallback)
        }
        publishCurrentControllerState()
    }

    private fun publishCurrentControllerState() {
        val hasPermission = permissionStatusProvider.hasNotificationAccess()
        val controller = activeController
        if (!hasPermission || controller == null) {
            artworkProvider.updateArtwork(null)
            _playbackState.value = MediaPlaybackState(hasPermission = hasPermission)
            return
        }

        val metadata = controller.metadata
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        val bitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        artworkProvider.updateArtwork(bitmap)

        _playbackState.value = MediaPlaybackState(
            hasPermission = true,
            hasActiveSession = true,
            isPlaying = isPlaying,
            title = title,
            artist = artist,
            packageName = controller.packageName,
            artworkKey = if (bitmap != null) "$title|$artist|${bitmap.generationId}" else null
        )
    }
}
