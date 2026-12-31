package com.mertcaliskanyurek.motodash.data.telemetry

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

data class BatterySample(
    val percent: Int = 0,
    val tempCelsius: Float = 0f,
    val isCharging: Boolean = false
)

@Singleton
class BatteryTelemetryDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun batteryUpdates(): Flow<BatterySample> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                intent ?: return
                trySend(intent.toBatterySample())
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val initial = context.registerReceiver(receiver, filter)
        initial?.let { trySend(it.toBatterySample()) }

        awaitClose { context.unregisterReceiver(receiver) }
    }

    private fun Intent.toBatterySample(): BatterySample {
        val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * PERCENT_MAX) / scale else 0
        val rawTempTenths = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        return BatterySample(
            percent = percent.coerceIn(0, PERCENT_MAX),
            tempCelsius = rawTempTenths / TENTHS_DIVISOR,
            isCharging = isCharging
        )
    }

    private companion object {
        const val PERCENT_MAX = 100
        const val TENTHS_DIVISOR = 10f
    }
}
