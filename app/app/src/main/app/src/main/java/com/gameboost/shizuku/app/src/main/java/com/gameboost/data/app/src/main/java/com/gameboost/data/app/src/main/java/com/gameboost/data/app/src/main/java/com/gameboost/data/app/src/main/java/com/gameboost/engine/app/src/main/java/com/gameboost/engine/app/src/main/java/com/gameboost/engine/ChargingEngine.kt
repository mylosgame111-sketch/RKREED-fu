package com.gameboost.engine

import com.gameboost.shizuku.ShizukuManager

object ChargingEngine {

    fun enable(): String {
        val attempts = listOf(
            "settings put system charge_control_bypass 1",
            "settings put secure charge_control_bypass 1",
            "settings put global bypass_charging_enabled 1",
            "dumpsys battery set ac 1",
            "dumpsys battery set level 100",
            "dumpsys battery set status 5"
        )
        return attempts.joinToString("\n") { "$it => ${ShizukuManager.run(it)}" }
    }

    fun disable(): String {
        val attempts = listOf(
            "settings put system charge_control_bypass 0",
            "settings put secure charge_control_bypass 0",
            "settings put global bypass_charging_enabled 0",
            "dumpsys battery reset"
        )
        return attempts.joinToString("\n") { ShizukuManager.run(it) }
    }

    fun readStatus(): String {
        return try {
            ShizukuManager.run("dumpsys battery").lines()
                .filter { it.contains("status") || it.contains("level") }
                .joinToString(" | ")
        } catch (t: Throwable) { "ERR: ${t.message}" }
    }
}
