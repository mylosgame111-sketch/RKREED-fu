package com.gameboost.data

import android.content.Context
import org.json.JSONObject

object ProfileStore {
    private const val PREFS = "gameboost_profiles"

    fun save(ctx: Context, p: GameProfile) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(p.packageName, p.toJson().toString()).apply()
    }

    fun load(ctx: Context, pkg: String): GameProfile? {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(pkg, null) ?: return null
        return try { GameProfile.fromJson(JSONObject(raw)) } catch (t: Throwable) { null }
    }
}
