package com.gameboost.data

import org.json.JSONObject

enum class GameMode(val adbValue: Int) {
    STANDARD(0), PERFORMANCE(1), BATTERY(2)
}

data class GameProfile(
    val packageName: String,
    val label: String,
    val mode: GameMode = GameMode.PERFORMANCE,
    val fpsCap: Int = 0,
    val downscale: Float = 1.0f,
    val refreshRate: Int = 0
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("pkg", packageName)
        put("label", label)
        put("mode", mode.ordinal)
        put("fps", fpsCap)
        put("downscale", downscale.toDouble())
        put("hz", refreshRate)
    }

    companion object {
        fun fromJson(o: JSONObject) = GameProfile(
            packageName = o.getString("pkg"),
            label = o.optString("label"),
            mode = GameMode.values()[o.optInt("mode", 1)],
            fpsCap = o.optInt("fps", 0),
            downscale = o.optDouble("downscale", 1.0).toFloat(),
            refreshRate = o.optInt("hz", 0)
        )
    }
}
