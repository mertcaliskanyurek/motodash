package com.mertcaliskanyurek.motodash.data.media

import android.service.notification.NotificationListenerService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class MotoNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _connectionEvents.tryEmit(Unit)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _connectionEvents.tryEmit(Unit)
    }

    companion object {
        private val _connectionEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
        val connectionEvents: SharedFlow<Unit> = _connectionEvents.asSharedFlow()
    }
}
