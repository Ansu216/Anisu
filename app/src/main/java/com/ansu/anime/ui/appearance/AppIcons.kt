package com.ansu.anime.ui.appearance

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.ansu.anime.R

/**
 * The launcher icons the app can wear. Each one is an `activity-alias` in the manifest; exactly one alias is
 * enabled at a time, and enabling another swaps the icon on the home screen.
 */
enum class AppIcon(val label: String, val alias: String, @DrawableRes val art: Int) {
    DEFAULT("Classic", "LauncherDefault", R.drawable.ic_launcher_foreground),
    SAKURA("Sakura", "LauncherSakura", R.drawable.ic_launcher_art_sakura),
    KITTY("Kitty", "LauncherKitty", R.drawable.ic_launcher_art_kitty),
    CANDY("Candy", "LauncherCandy", R.drawable.ic_launcher_art_candy),
    LAVENDER("Lavender", "LauncherLavender", R.drawable.ic_launcher_art_lavender),
    PEACH("Peach", "LauncherPeach", R.drawable.ic_launcher_art_peach),
    MIDNIGHT("Midnight", "LauncherMidnight", R.drawable.ic_launcher_art_midnight),
    BREAD("Bread", "LauncherBread", R.drawable.ic_launcher_art_bread);

    internal fun component(context: Context) = ComponentName(context.packageName, "com.ansu.anime.$alias")
}

object AppIcons {
    /** Moves anyone still on the removed Christmas icon back to Classic. Its manifest alias stays so they can be moved. */
    fun retireChristmas(context: Context) {
        val old = ComponentName(context.packageName, "com.ansu.anime.LauncherChristmas")
        val pm = context.packageManager
        if (pm.getComponentEnabledSetting(old) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return
        apply(context, AppIcon.DEFAULT)
        pm.setComponentEnabledSetting(old, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
    }

    /** The icon that is on the home screen now. A fresh install has no explicit setting, which means Classic. */
    fun current(context: Context): AppIcon {
        val pm = context.packageManager
        return AppIcon.entries.firstOrNull { pm.getComponentEnabledSetting(it.component(context)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED }
            ?: AppIcon.DEFAULT
    }

    /**
     * Turns [icon] on and every other one off. The new one is enabled first so there is never a moment without a
     * launcher entry. Some launchers close the app or take a few seconds to redraw when the icon changes.
     */
    fun apply(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        pm.setComponentEnabledSetting(icon.component(context), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        AppIcon.entries.filter { it != icon }.forEach {
            pm.setComponentEnabledSetting(it.component(context), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
    }
}
