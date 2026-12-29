package com.gameboost.engine

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.gameboost.data.AppSettings
import com.gameboost.shizuku.ShizukuManager
import kotlinx.coroutines.*

object CoolingEngine {
    private var job: Job? = null
    private var lastTemp = 30f
    private var tempTrend = 0f
    var currentTemp = 30f; private set
    var isThrottling = false; private set

    fun getBatteryTemp(ctx: Context): Float {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return 30f
        return i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) / 10f
    }

    fun start(ctx: Context, scope: CoroutineScope) {
        if (job?.isActive == true) return
        job = scope.launch(Dispatchers.IO) {
            while (isActive) {
                val temp = getBatteryTemp(ctx)
                currentTemp = temp
                tempTrend = temp - lastTemp
                lastTemp = temp

                val threshold = AppSettings.getCoolingThreshold(ctx)
                val shouldThrottle = temp > threshold

                if (shouldThrottle != isThrottling) {
                    isThrottling = shouldThrottle
                    if (shouldThrottle) applyThrottle(temp)
                    else restorePerformance()
                }

                if (tempTrend > 0.5f && temp > threshold - 2f) {
                    ShizukuManager.run("cmd game set --fps 45")
                }

                delay(3000L)
            }
        }
    }

    private fun applyThrottle(temp: Float) {
        val targetFps = when {
            temp > 46f -> 30
            temp > 44f -> 45
            else -> 60
        }
        ShizukuManager.run("cmd game set --fps $targetFps")
    }

    private fun restorePerformance() {
        ShizukuManager.run("cmd game set --fps 0")
    }

    fun stop() {
        job?.cancel()
        job = null
        isThrottling = false
    }
}
