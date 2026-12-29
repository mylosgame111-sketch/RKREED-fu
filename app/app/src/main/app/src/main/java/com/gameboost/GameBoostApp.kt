package com.gameboost

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class GameBoostApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        val cooling = NotificationChannel(
            "gameboost_cooling", "AI Cooling",
            NotificationManager.IMPORTANCE_LOW
        )
        val sidebar = NotificationChannel(
            "gameboost_sidebar", "Sidebar",
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(cooling)
        nm.createNotificationChannel(sidebar)
    }
}
