package eu.kanade.tachiyomi.network.interceptor

import android.content.Context
import android.content.SharedPreferences
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Cloudflare ties its clearance cookie to the browser string that solved the check, so every later request to that
 * site has to send the same one, whatever string the extension asked for.
 */
object VerifiedAgents {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("verified_agents", Context.MODE_PRIVATE)
    }

    fun remember(url: String, userAgent: String) {
        val host = url.toHttpUrlOrNull()?.host ?: return
        prefs?.edit()?.putString(host, userAgent)?.apply()
    }

    fun forHost(host: String): String? = prefs?.getString(host, null)
}
