package eu.kanade.tachiyomi.network.interceptor

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import eu.kanade.tachiyomi.network.AndroidCookieJar
import okhttp3.Cookie
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Solves Cloudflare's anti-bot challenge the way Aniyomi does: when a response is a 403/503 served by
 * Cloudflare, the page is opened in a hidden WebView until it earns a fresh `cf_clearance` cookie (the
 * cookie jar is shared with the WebView), then the original request is repeated. When the hidden page cannot get
 * through (a real captcha), [CaptchaCoordinator] asks the person to solve it in a visible page first.
 */
class CloudflareInterceptor(
    context: Context,
    private val cookieJar: AndroidCookieJar,
    private val defaultUserAgentProvider: () -> String,
) : Interceptor {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    init { VerifiedAgents.init(appContext) }

    private fun withVerifiedAgent(request: Request): Request {
        val agent = VerifiedAgents.forHost(request.url.host) ?: return request
        if (cookieJar.get(request.url).none { it.name == CLEARANCE }) return request
        return request.newBuilder().header("User-Agent", agent).build()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = withVerifiedAgent(chain.request())
        val response = chain.proceed(request)
        if (response.code !in ERROR_CODES || response.header("Server") !in SERVER_CHECK) return response
        // Only a real challenge page is worth solving. Cloudflare also serves plain 403s (a blocked path, hotlink
        // protection) and 503s (the site is down) that no captcha can fix; those go straight back to the source, and a
        // valid cf_clearance cookie is left alone instead of being thrown away and asked for again.
        if (!isChallenge(response)) return response

        // Already on the main thread (nothing in Ansu does network I/O there): blocking it would deadlock.
        if (Looper.myLooper() == Looper.getMainLooper()) return response

        return try {
            response.close()
            cookieJar.remove(request.url, COOKIE_NAMES, 0)
            val oldCookie = cookieJar.get(request.url).firstOrNull { it.name == CLEARANCE }
            try {
                resolveWithWebView(request, oldCookie)
                VerifiedAgents.remember(request.url.toString(), request.header("User-Agent") ?: defaultUserAgentProvider())
            } catch (e: CloudflareBypassException) {
                // The hidden page could not get through, so there is a real captcha. No popup: the person gets a
                // notification and solves it from Extensions > Verify, so this request fails now.
                val agent = request.header("User-Agent") ?: defaultUserAgentProvider()
                if (!CaptchaCoordinator.awaitManual(request.url, agent)) throw e
            }
            chain.proceed(withVerifiedAgent(chain.request()))
        } catch (e: CloudflareBypassException) {
            throw IOException("This source needs verification. Open Extensions > Installed and tap Verify (a notification was sent), then retry", e)
        } catch (e: IOException) {
            throw e
        } catch (e: Exception) {
            throw IOException(e)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun resolveWithWebView(originalRequest: Request, oldCookie: Cookie?) {
        val latch = CountDownLatch(1)
        var webView: WebView? = null
        var challengeFound = false
        var bypassed = false
        val origUrl = originalRequest.url.toString()
        val headers = safeHeaders(originalRequest.headers)

        mainHandler.post {
            try {
                webView = WebView(appContext).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    settings.userAgentString = originalRequest.header("User-Agent") ?: defaultUserAgentProvider()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            val cleared = cookieJar.get(originalRequest.url)
                                .firstOrNull { it.name == CLEARANCE }
                                .let { it != null && it != oldCookie }
                            if (cleared) {
                                bypassed = true
                                latch.countDown()
                            }
                            // The first load did not hit a challenge at all: nothing to solve, so the request just goes again.
                            if (url == origUrl && !challengeFound) {
                                bypassed = true
                                latch.countDown()
                            }
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError,
                        ) {
                            if (request.isForMainFrame) {
                                if (error.errorCode in ERROR_CODES) challengeFound = true else latch.countDown()
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView,
                            request: WebResourceRequest,
                            errorResponse: android.webkit.WebResourceResponse,
                        ) {
                            if (request.isForMainFrame && errorResponse.statusCode in ERROR_CODES) challengeFound = true
                        }
                    }
                    loadUrl(origUrl, headers)
                }
            } catch (e: Throwable) {
                // No usable WebView (being updated, missing): give up instead of hanging for 30 seconds.
                latch.countDown()
            }
        }

        latch.await(20, TimeUnit.SECONDS)
        mainHandler.post {
            webView?.run {
                stopLoading()
                destroy()
            }
        }

        if (!bypassed) throw CloudflareBypassException()
    }

    /**
     * True when [response] is Cloudflare's "verify you are human" page: its `cf-mitigated: challenge` header, or the
     * page's own wording. A 403 or 503 without either is an ordinary error.
     */
    private fun isChallenge(response: Response): Boolean {
        if (response.header("cf-mitigated").equals("challenge", ignoreCase = true)) return true
        val body = runCatching { response.peekBody(256L * 1024).string() }.getOrDefault("")
        return CHALLENGE_MARKERS.any { body.contains(it, ignoreCase = true) }
    }

    /** Headers the WebView accepts; an unsafe one makes it fail with ERR_INVALID_ARGUMENT. */
    private fun safeHeaders(headers: Headers): Map<String, String> = headers
        .filter { (name, value) -> isSafe(name, value) }
        .groupBy(keySelector = { (name, _) -> name }) { (_, value) -> value }
        .mapValues { it.value.firstOrNull().orEmpty() }

    private fun isSafe(rawName: String, rawValue: String): Boolean {
        val name = rawName.lowercase(Locale.ENGLISH)
        val value = rawValue.lowercase(Locale.ENGLISH)
        if (name in UNSAFE_HEADERS || name.startsWith("proxy-")) return false
        if (name == "connection" && value == "upgrade") return false
        return true
    }

    private class CloudflareBypassException : Exception()

    private companion object {
        const val CLEARANCE = "cf_clearance"
        val ERROR_CODES = listOf(403, 503)
        val SERVER_CHECK = arrayOf("cloudflare-nginx", "cloudflare")
        val COOKIE_NAMES = listOf(CLEARANCE)
        val CHALLENGE_MARKERS = listOf("Just a moment", "challenge-platform", "cf-chl", "Checking your browser", "cf-browser-verification")
        val UNSAFE_HEADERS = listOf(
            "content-length", "host", "trailer", "te", "upgrade", "cookie2", "keep-alive", "transfer-encoding",
            "set-cookie",
        )
    }
}
