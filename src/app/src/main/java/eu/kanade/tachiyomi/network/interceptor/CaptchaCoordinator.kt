package eu.kanade.tachiyomi.network.interceptor

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/**
 * The hand-off between a request that Cloudflare blocked and the person who can solve its captcha.
 *
 * When the hidden WebView of [CloudflareInterceptor] cannot get past a challenge (a real "verify you are human"
 * box), the request thread calls [awaitManual], which publishes a [Request] on [pending] and waits. The app's
 * captcha overlay shows it, the person solves the page in a visible WebView, and [finish] wakes the request up so
 * it is repeated with the fresh cookie (the cookie store is shared with the WebView).
 *
 * One request per site is shown at a time, however many calls are waiting on it. A site the person turned away
 * is left alone for [COOLDOWN_MS], so a source that fires ten requests does not ask ten times.
 */
object CaptchaCoordinator {

    /** [direct] is true when the person asked for it (Extensions > Verify in browser): no card, straight to the page. */
    data class Request(val id: Long, val url: String, val host: String, val userAgent: String, val direct: Boolean)

    private class Entry(val request: Request, val result: CompletableFuture<Boolean>)

    private const val COOLDOWN_MS = 60_000L

    private val lock = Any()
    private val entries = LinkedHashMap<String, Entry>()
    private val cooldown = HashMap<String, Long>()
    private var nextId = 1L
    private val _pending = MutableStateFlow<Request?>(null)

    /** The request the overlay should show now, or null. */
    val pending: StateFlow<Request?> = _pending

    private val _solved = MutableStateFlow(0)

    /** Goes up by one every time a captcha is solved, so screens that show a "needs verification" state can look again. */
    val solved: StateFlow<Int> = _solved

    private fun publish() {
        _pending.value = entries.values.firstOrNull()?.request
    }

    /** Blocks the calling (network) thread until the captcha is solved, turned away, or [timeoutSeconds] pass. */
    fun awaitManual(url: HttpUrl, userAgent: String, timeoutSeconds: Long = 85): Boolean {
        val host = url.host
        val entry = synchronized(lock) {
            val until = cooldown[host]
            if (until != null && System.currentTimeMillis() < until) return false
            val existing = entries[host]
            if (existing != null) {
                existing
            } else {
                Entry(Request(nextId++, url.toString(), host, userAgent, direct = false), CompletableFuture()).also {
                    entries[host] = it
                    publish()
                }
            }
        }
        val solved = try {
            entry.result.get(timeoutSeconds, TimeUnit.SECONDS)
        } catch (_: TimeoutException) {
            false
        } catch (_: InterruptedException) {
            false
        } catch (_: ExecutionException) {
            false
        }
        synchronized(lock) {
            if (entries[host] === entry) {
                entries.remove(host)
                publish()
            }
            if (!solved) cooldown[host] = System.currentTimeMillis() + COOLDOWN_MS
        }
        return solved
    }

    /** Opens the verification page for [url] on the person's request (nothing is waiting on it). */
    fun openManual(url: String, userAgent: String) {
        val parsed = url.toHttpUrlOrNull() ?: return
        synchronized(lock) {
            cooldown.remove(parsed.host)
            if (entries.containsKey(parsed.host)) return
            entries[parsed.host] = Entry(
                Request(nextId++, parsed.toString(), parsed.host, userAgent, direct = true),
                CompletableFuture(),
            )
            publish()
        }
    }

    /** The overlay is done with [id]: [solved] true wakes the waiting request up to retry, false makes it give up. */
    fun finish(id: Long, solved: Boolean) {
        synchronized(lock) {
            val entry = entries.values.firstOrNull { it.request.id == id } ?: return
            entries.remove(entry.request.host)
            entry.result.complete(solved)
            if (solved) _solved.value = _solved.value + 1
            publish()
        }
    }
}
