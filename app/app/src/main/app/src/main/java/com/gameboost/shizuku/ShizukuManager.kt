package com.gameboost.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {

    fun isBinderAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (t: Throwable) { false }

    fun isPermissionGranted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (t: Throwable) { false }

    fun isReady(): Boolean = isBinderAlive() && isPermissionGranted()

    fun requestPermission(code: Int = 1001) {
        if (isBinderAlive() && !isPermissionGranted()) {
            Shizuku.requestPermission(code)
        }
    }

    fun run(command: String): String {
        if (!isReady()) return "ERR: Shizuku not ready"
        return try {
            val p = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val out = p.inputStream.bufferedReader().readText().trim()
            val err = p.errorStream.bufferedReader().readText().trim()
            p.waitFor()
            if (out.isNotEmpty()) out else err
        } catch (t: Throwable) {
            "ERR: ${t.message}"
        }
    }
}
