package com.gameboost.service

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.gameboost.MainActivity
import com.gameboost.engine.CoolingEngine
import kotlinx.coroutines.*

class CoolingService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        startForeground(1001, buildNotification("AI Cooling active"))
        CoolingEngine.start(this, scope)

        scope.launch {
            while (isActive) {
                val temp = CoolingEngine.currentTemp
                val th = CoolingEngine.isThrottling
                val text = "Temp ${"%.1f".format(temp)}°C · ${if (th) "Throttled" else "Normal"}"
                getSystemService(NotificationManager::class.java)
                    .notify(1001, buildNotification(text))
                delay(3000L)
            }
        }
    }

    private fun buildNotification(text: String): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, "gameboost_cooling")
            .setContentTitle("GameBoost Cooling")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        CoolingEngine.stop()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
