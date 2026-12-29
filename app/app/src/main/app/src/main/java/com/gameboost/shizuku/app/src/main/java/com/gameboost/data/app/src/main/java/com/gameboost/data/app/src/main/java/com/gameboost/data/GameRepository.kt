package com.gameboost.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo

object GameRepository {
    fun scanGames(ctx: Context): List<GameProfile> {
        val pm = ctx.packageManager
        val result = mutableListOf<GameProfile>()
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val resolved = pm.queryIntentActivities(launcher, 0)
        for (ri in resolved) {
            val appInfo = ri.activityInfo.applicationInfo
            val isGame = try {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(appInfo.packageName, 0)
                    .category == ApplicationInfo.CATEGORY_GAME
            } catch (t: Throwable) { false }
            if (isGame) {
                result.add(GameProfile(
                    appInfo.packageName,
                    pm.getApplicationLabel(appInfo).toString()
                ))
            }
        }
        return result.distinctBy { it.packageName }.sortedBy { it.label }
    }
}
