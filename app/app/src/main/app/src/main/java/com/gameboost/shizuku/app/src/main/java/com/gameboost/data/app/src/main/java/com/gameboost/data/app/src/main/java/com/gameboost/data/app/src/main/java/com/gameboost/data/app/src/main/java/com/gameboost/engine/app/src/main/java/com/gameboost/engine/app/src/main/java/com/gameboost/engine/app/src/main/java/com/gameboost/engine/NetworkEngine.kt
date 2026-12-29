package com.gameboost.engine

import com.gameboost.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object NetworkEngine {

    suspend fun pingShell(host: String = "8.8.8.8"): Int = withContext(Dispatchers.IO) {
        try {
            val out = ShizukuManager.run("ping -c 1 -W 2 $host")
            Regex("time=([0-9.]+)").find(out)?.groupValues?.get(1)
                ?.toDoubleOrNull()?.toInt() ?: -1
        } catch (t: Throwable) { -1 }
    }

    fun enableFastDns(): String {
        val r1 = ShizukuManager.run("settings put global private_dns_mode hostname")
        val r2 = ShizukuManager.run("settings put global private_dns_specifier one.one.one.one")
        return "$r1 | $r2"
    }

    fun disableFastDns(): String {
        val r1 = ShizukuManager.run("settings put global private_dns_mode off")
        val r2 = ShizukuManager.run("settings delete global private_dns_specifier")
        return "$r1 | $r2"
    }

    fun reset(): String {
        val cmds = listOf(
            "settings delete global tcp_default_init_rwnd",
            "settings delete global network_avoid_bad_wifi"
        )
        return cmds.joinToString("\n") { ShizukuManager.run(it) }
    }
}
