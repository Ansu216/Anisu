package com.ansu.anime.data.prefs

import android.content.Context

/**
 * Remembers whether the one-time welcome card has been shown. It is stored as a plain flag in
 * SharedPreferences (nothing sensitive), so the card appears on the first launch of this version
 * and never again, including after the app is restarted.
 */
class WelcomePrefs(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ansu_welcome", Context.MODE_PRIVATE)

    /** True once the person has closed the welcome card. */
    fun hasSeenWelcome(): Boolean = prefs.getBoolean(KEY_SEEN, false)

    fun markWelcomeSeen() {
        prefs.edit().putBoolean(KEY_SEEN, true).apply()
    }

    /**
     * True once the person has closed this year's Christmas card. The key carries the season's year
     * (the season runs 1 December to 6 January, so early January still belongs to the year before),
     * which brings the card back once every Christmas.
     */
    fun hasSeenChristmas(): Boolean = prefs.getBoolean(christmasKey(), false)

    fun markChristmasSeen() {
        prefs.edit().putBoolean(christmasKey(), true).apply()
    }

    private fun christmasKey(): String {
        val today = java.time.LocalDate.now()
        val year = if (today.monthValue == 1) today.year - 1 else today.year
        return "christmas_seen_${year}_v2"
    }

    private companion object {
        const val KEY_SEEN = "welcome_seen"
    }
}
