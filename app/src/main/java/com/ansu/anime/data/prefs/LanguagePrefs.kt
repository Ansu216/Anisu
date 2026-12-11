package com.ansu.anime.data.prefs

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** One language the app can be shown in. [tag] is a BCP-47 tag; an empty tag means "follow the phone". */
data class AppLanguage(val tag: String, val nativeName: String)

/**
 * The app language. It lives in plain SharedPreferences (not DataStore) because it has to be known synchronously, before
 * any screen exists: [wrap] is called from attachBaseContext and puts the chosen locale on the Context, so every
 * string resource, date format and the layout direction (right-to-left for Arabic) follow it.
 */
object LanguagePrefs {
    private const val FILE = "anisu_language"
    private const val KEY = "tag"

    val languages = listOf(
        AppLanguage("", ""),
        AppLanguage("en", "English"),
        AppLanguage("es", "Español"),
        AppLanguage("pt-BR", "Português (Brasil)"),
        AppLanguage("fr", "Français"),
        AppLanguage("de", "Deutsch"),
        AppLanguage("it", "Italiano"),
        AppLanguage("ru", "Русский"),
        AppLanguage("tr", "Türkçe"),
        AppLanguage("ar", "العربية"),
        AppLanguage("hi", "हिन्दी"),
        AppLanguage("bn", "বাংলা"),
        AppLanguage("id", "Bahasa Indonesia"),
        AppLanguage("ja", "日本語"),
        AppLanguage("ko", "한국어"),
        AppLanguage("zh-CN", "简体中文"),
    )

    fun saved(context: Context): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()

    fun save(context: Context, tag: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, tag).apply()
    }

    /** [base] with the saved language applied, or [base] itself when the app follows the phone. */
    fun wrap(base: Context): Context {
        val tag = saved(base)
        if (tag.isEmpty()) return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        // Override only the language. Copying the whole current configuration would pin the screen size and orientation
        // as they were at launch, and screens would be laid out for the wrong size after a rotation.
        val config = Configuration().apply { fontScale = 0f }
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
