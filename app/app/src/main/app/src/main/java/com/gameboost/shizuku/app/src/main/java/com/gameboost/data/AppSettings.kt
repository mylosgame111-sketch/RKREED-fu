package com.gameboost.data

import android.content.Context

object AppSettings {
    private const val PREFS = "gameboost_settings"
    private fun p(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isCooling(ctx: Context): Boolean = p(ctx).getBoolean("cooling", false)
    fun setCooling(ctx: Context, v: Boolean) { p(ctx).edit().putBoolean("cooling", v).apply() }

    fun isBypass(ctx: Context): Boolean = p(ctx).getBoolean("bypass", false)
    fun setBypass(ctx: Context, v: Boolean) { p(ctx).edit().putBoolean("bypass", v).apply() }

    fun isDnsFast(ctx: Context): Boolean = p(ctx).getBoolean("dns_fast", false)
    fun setDnsFast(ctx: Context, v: Boolean) { p(ctx).edit().putBoolean("dns_fast", v).apply() }

    fun getCoolingThreshold(ctx: Context): Float = p(ctx).getFloat("cooling_temp", 42f)
    fun setCoolingThreshold(ctx: Context, v: Float) { p(ctx).edit().putFloat("cooling_temp", v).apply() }
}
