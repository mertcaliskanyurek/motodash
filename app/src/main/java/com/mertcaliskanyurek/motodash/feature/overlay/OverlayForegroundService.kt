package com.mertcaliskanyurek.motodash.feature.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.mertcaliskanyurek.motodash.MainActivity
import com.mertcaliskanyurek.motodash.R
import com.mertcaliskanyurek.motodash.core.haptics.HapticFeedbackManager
import com.mertcaliskanyurek.motodash.domain.model.MediaPlaybackState
import com.mertcaliskanyurek.motodash.domain.model.OverlayPosition
import com.mertcaliskanyurek.motodash.domain.model.TelemetrySnapshot
import com.mertcaliskanyurek.motodash.domain.model.UserSettings
import com.mertcaliskanyurek.motodash.domain.repository.MediaRepository
import com.mertcaliskanyurek.motodash.domain.repository.SettingsRepository
import com.mertcaliskanyurek.motodash.domain.repository.TelemetryRepository
import com.mertcaliskanyurek.motodash.domain.telemetry.TelemetryMath
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@AndroidEntryPoint
class OverlayForegroundService : Service() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var telemetryRepository: TelemetryRepository

    @Inject
    lateinit var mediaRepository: MediaRepository

    @Inject
    lateinit var hapticFeedbackManager: HapticFeedbackManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val lifecycleOwner = ServiceLifecycleOwner()
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var currentPosition: OverlayPosition? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        lifecycleOwner.onCreate()
        createNotificationChannel()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification()
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)

        if (overlayView == null) {
            showOverlay()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        removeOverlay()
        lifecycleOwner.onDestroy()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun showOverlay() {
        val wm = windowManager ?: return
        lifecycleOwner.onStart()

        val params = createLayoutParams(OverlayPosition.TOP)
        layoutParams = params

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setContent {
                val settings by settingsRepository.settings.collectAsState(initial = UserSettings())
                val telemetry by telemetryRepository.telemetry.collectAsState(initial = TelemetrySnapshot())
                val media by mediaRepository.playbackState.collectAsState(initial = MediaPlaybackState())

                val displayedSpeed = telemetry.speedMetersPerSec?.let {
                    TelemetryMath.convertSpeed(it, settings.speedUnit)
                }
                val isSpeedWarning = displayedSpeed != null &&
                    TelemetryMath.isSpeedWarning(displayedSpeed, settings.speedWarningLimit)

                FloatingRideBar(
                    config = settings.overlayConfig,
                    brandAccent = settings.brandAccent,
                    speedText = displayedSpeed?.toString() ?: "--",
                    unitLabel = settings.speedUnit.label,
                    isSpeedWarning = isSpeedWarning,
                    isPlaying = media.isPlaying,
                    onReturnToDashboard = {
                        hapticFeedbackManager.triggerClick(settings.hapticFeedbackEnabled)
                        returnToMotoDash()
                    },
                    onPrevious = {
                        hapticFeedbackManager.triggerClick(settings.hapticFeedbackEnabled)
                        mediaRepository.skipPrevious()
                    },
                    onPlayPause = {
                        hapticFeedbackManager.triggerClick(settings.hapticFeedbackEnabled)
                        mediaRepository.togglePlayPause()
                    },
                    onNext = {
                        hapticFeedbackManager.triggerClick(settings.hapticFeedbackEnabled)
                        mediaRepository.skipNext()
                    },
                    onDrag = { dx, dy -> updateDragPosition(dx, dy) }
                )
            }
        }

        overlayView = composeView
        wm.addView(composeView, params)

        serviceScope.launch {
            settingsRepository.settings.collectLatest { settings ->
                if (!settings.overlayConfig.enabled) {
                    stopSelf()
                    return@collectLatest
                }
                if (currentPosition != settings.overlayConfig.position) {
                    currentPosition = settings.overlayConfig.position
                    val updated = createLayoutParams(settings.overlayConfig.position)
                    layoutParams = updated
                    overlayView?.let { wm.updateViewLayout(it, updated) }
                }
            }
        }
    }

    private fun updateDragPosition(dx: Float, dy: Float) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = layoutParams ?: return
        val xSign = if (params.gravity and Gravity.END == Gravity.END) -1 else 1
        val ySign = if (params.gravity and Gravity.BOTTOM == Gravity.BOTTOM) -1 else 1
        params.x += (dx * xSign).roundToInt()
        params.y += (dy * ySign).roundToInt()
        wm.updateViewLayout(view, params)
    }

    private fun returnToMotoDash() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        stopSelf()
    }

    private fun removeOverlay() {
        val view = overlayView ?: return
        overlayView = null
        try {
            windowManager?.removeView(view)
        } catch (_: IllegalArgumentException) {
            // View already detached from WindowManager.
        }
    }

    private fun createLayoutParams(position: OverlayPosition): WindowManager.LayoutParams {
        val gravity = when (position) {
            OverlayPosition.TOP -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            OverlayPosition.BOTTOM -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            OverlayPosition.LEFT_EDGE -> Gravity.START or Gravity.CENTER_VERTICAL
            OverlayPosition.RIGHT_EDGE -> Gravity.END or Gravity.CENTER_VERTICAL
        }
        return WindowManager
            .LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                this.gravity = gravity
                this.x = INITIAL_MARGIN_PX
                this.y = INITIAL_MARGIN_PX
            }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.overlay_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.overlay_channel_description)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val returnIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            returnIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat
            .Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "motodash_overlay"
        private const val NOTIFICATION_ID = 1001
        private const val INITIAL_MARGIN_PX = 24

        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, OverlayForegroundService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayForegroundService::class.java))
        }
    }
}
