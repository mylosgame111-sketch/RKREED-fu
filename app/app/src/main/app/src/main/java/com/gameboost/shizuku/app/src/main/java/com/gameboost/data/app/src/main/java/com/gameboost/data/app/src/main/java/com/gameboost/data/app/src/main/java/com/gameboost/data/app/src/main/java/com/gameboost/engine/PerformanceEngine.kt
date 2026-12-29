package com.gameboost.engine

import com.gameboost.data.GameProfile
import com.gameboost.shizuku.ShizukuManager

object PerformanceEngine {

    fun applyProfile(profile: GameProfile): List<String> {
        val pkg = profile.packageName
        val logs = mutableListOf<String>()

        logs += ShizukuManager.run("cmd game set --mode ${profile.mode.adbValue} $pkg")

        if (profile.fpsCap > 0)
            logs += ShizukuManager.run("cmd game set --fps ${profile.fpsCap} $pkg")

        if (profile.downscale < 1.0f)
            logs += ShizukuManager.run("cmd game set --downscale ${profile.downscale} $pkg")

        if (profile.refreshRate > 0) {
            logs += ShizukuManager.run("settings put system peak_refresh_rate ${profile.refreshRate}.0")
            logs += ShizukuManager.run("settings put system min_refresh_rate ${profile.refreshRate}.0")
        }

        logs += ShizukuManager.run("monkey -p $pkg -c android.intent.category.LAUNCHER 1")
        return logs
    }

    fun resetAll(): List<String> {
        val logs = mutableListOf<String>()
        logs += ShizukuManager.run("settings delete system peak_refresh_rate")
        logs += ShizukuManager.run("settings delete system min_refresh_rate")
        return logs
    }
}
