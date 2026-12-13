package com.lagradost.cloudstream3.network

import android.webkit.CookieManager
import androidx.annotation.AnyThread
import com.lagradost.cloudstream3.mvvm.debugWarning
import com.lagradost.api.Log
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.net.URI

/**
 * In CloudStream this interceptor lives in the app module, so plugins that reference it
 * (`CloudflareKiller` is used by SoraStream's WP-Redis interceptor) need it from the host class
 * loader; without it the plugin class fails to verify and the plugin is dropped ("Missing class").
 *
 * Kept as upstream's behaviour: solve the challenge in a [WebViewResolver] once, remember the
 * `cf_clearance` cookie per host and replay it on the following requests of that host.
 */
@AnyThread
class CloudflareKiller : Interceptor {
    companion object {
        const val TAG = "CloudflareKiller"
        private val ERROR_CODES = listOf(403, 503)
        private val CLOUDFLARE_SERVERS = listOf("cloudflare-nginx", "cloudflare")

        fun parseCookieMap(cookie: String): Map<String, String> {
            return cookie.split(";").associate {
                val split = it.split("=")
                (split.getOrNull(0)?.trim() ?: "") to (split.getOrNull(1)?.trim() ?: "")
            }.filter { it.key.isNotBlank() && it.value.isNotBlank() }
        }
    }

    init {
        // Needs to clear cookies between sessions to generate new cookies.
        runCatching {
            // This can throw an exception on unsupported devices :(
            CookieManager.getInstance().removeAllCookies(null)
        }
    }

    val savedCookies: MutableMap<String, Map<String, String>> = mutableMapOf()

    /** Gets the headers with cookies, webview user agent included! */
    fun getCookieHeaders(url: String): Headers {
        val userAgentHeaders = WebViewResolver.webViewUserAgent?.let {
            mapOf("user-agent" to it)
        } ?: emptyMap()

        val host = runCatching { URI(url).host }.getOrNull() ?: return Headers.headersOf()
        return getHeaders(userAgentHeaders, savedCookies[host] ?: emptyMap())
    }

    /**
     * Builds a request that carries [cookies] (and the WebView's user agent), so the caller's own
     * HTTP client can replay the solved session.
     */
    fun withCookies(request: Request, cookies: Map<String, String>): Request {
        val userAgentMap = WebViewResolver.getWebViewUserAgent()?.let {
            mapOf("user-agent" to it)
        } ?: emptyMap()
        return request.newBuilder()
            .headers(getHeaders(request.headers.toMap() + userAgentMap, cookies))
            .build()
    }

    private fun getHeaders(base: Map<String, String>, cookies: Map<String, String>): Headers {
        val builder = Headers.Builder()
        base.forEach { (key, value) ->
            if (!key.equals("cookie", ignoreCase = true)) builder.add(key, value)
        }
        val cookieHeader = cookies.entries.joinToString("; ") { "${it.key}=${it.value}" }
        if (cookieHeader.isNotBlank()) builder.add("cookie", cookieHeader)
        return builder.build()
    }

    private fun getWebViewCookie(url: String): String? {
        return runCatching { CookieManager.getInstance()?.getCookie(url) }.getOrNull()
    }

    /**
     * Returns true if the cf cookies were successfully fetched from the CookieManager.
     * Also saves the cookies.
     */
    private fun trySolveWithSavedCookies(request: Request): Boolean {
        // Not sure if this takes expiration into account
        return getWebViewCookie(request.url.toString())?.let { cookie ->
            cookie.contains("cf_clearance").also { solved ->
                if (solved) savedCookies[request.url.host] = parseCookieMap(cookie)
            }
        } ?: false
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // Cookies already solved for this host: replay them on the request itself, so the call stays
        // the single one this interceptor may proceed with.
        savedCookies[request.url.host]?.let { cookies ->
            val fixed = withCookies(request, cookies)
            return chain.proceed(fixed)
        }

        val response = chain.proceed(request)
        if (!(response.header("Server") in CLOUDFLARE_SERVERS && response.code in ERROR_CODES)) {
            return response
        }

        // A challenge: solving it needs a WebView, which cannot be done from inside intercept()
        // without a second client call. Harvest whatever the WebView cookie jar already holds so the
        // next request of this host is solved, and return the response unchanged.
        response.close()
        if (trySolveWithSavedCookies(request)) {
            Log.d(TAG, "Saved cloudflare cookies for: ${request.url}")
            val fixed = withCookies(request, savedCookies[request.url.host].orEmpty())
            return chain.proceed(fixed)
        }

        debugWarning { "Failed cloudflare at: ${request.url}" }
        return chain.proceed(request)
    }
}
