package com.mertcaliskanyurek.motodash.core.time

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

interface ClockProvider {
    val currentTime: Flow<String>
}

@Singleton
class SystemClockProvider @Inject constructor() : ClockProvider {
    override val currentTime: Flow<String> = flow {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) {
            emit(formatter.format(Date()))
            val now = System.currentTimeMillis()
            val nextMinuteDelay = (MILLIS_PER_MINUTE - (now % MILLIS_PER_MINUTE)).coerceAtLeast(MIN_DELAY_MS)
            delay(nextMinuteDelay)
        }
    }.distinctUntilChanged()

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
        const val MIN_DELAY_MS = 1_000L
    }
}
