package com.ansu.anime.ui.components

import androidx.compose.ui.focus.focusProperties
import com.ansu.anime.ui.tv.tvTrapFocus
import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.ansu.anime.ui.theme.AnsuColors
import eu.kanade.tachiyomi.network.interceptor.CaptchaCoordinator
import kotlinx.coroutines.delay

/**
 * Asks the person to solve a captcha that blocked a source. A request that Cloudflare stopped (and that the hidden
 * page could not get past) shows a card first; "Open verification" then shows the site in a full-screen page.
 * Once Cloudflare hands out its `cf_clearance` cookie the page closes by itself and the blocked request is
 * repeated. A request the person started from Extensions skips the card.
 *
 * Give it the full screen as [modifier]; it draws nothing while there is nothing to solve.
 */
@Composable
fun CaptchaOverlay(modifier: Modifier = Modifier) {
    val request by CaptchaCoordinator.pending.collectAsState()
    val current = request ?: return
    key(current.id) {
        var opened by remember { mutableStateOf(current.direct) }
        Box(modifier = modifier) {
            if (opened) {
                CaptchaWebScreen(current) { solved ->
                    if (solved) eu.kanade.tachiyomi.network.interceptor.VerifiedAgents.remember(current.url, current.userAgent)
                    CaptchaCoordinator.finish(current.id, solved)
                }
            } else {
                BackHandler { CaptchaCoordinator.finish(current.id, false) }
                Box(
                    modifier = Modifier
                        .tvTrapFocus()
                    .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .focusProperties { canFocus = false }.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            CaptchaCoordinator.finish(current.id, false)
                        }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorGlassCard(
                        // Swallows taps on the card itself so only the dimmed area around it turns the request away.
                        modifier = Modifier.focusProperties { canFocus = false }.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                        title = tx(R.string.ui_b_139),
                        message = "${current.host} wants to check that you are human before this source works. Solve it once and the source carries on by itself.",
                        retryLabel = tx(R.string.ui_b_140),
                        onRetry = { opened = true },
                        onDismiss = { CaptchaCoordinator.finish(current.id, false) },
                    )
                }
            }
        }
    }
}

/** The site's own cf_clearance cookie right now, or null. */
private fun clearanceCookie(url: String): String? = runCatching {
    CookieManager.getInstance().getCookie(url)
        ?.split(";")
        ?.map { it.trim() }
        ?.firstOrNull { it.startsWith("cf_clearance=") }
}.getOrNull()

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun CaptchaWebScreen(request: CaptchaCoordinator.Request, onDone: (solved: Boolean) -> Unit) {
    val before = remember(request.id) { clearanceCookie(request.url) }
    val holder = remember(request.id) { arrayOfNulls<WebView>(1) }

    BackHandler {
        val web = holder[0]
        if (web != null && web.canGoBack()) web.goBack() else onDone(false)
    }
    // Cloudflare writes the cookie as soon as the check passes; give the page a moment to settle, then close.
    LaunchedEffect(request.id) {
        while (true) {
            delay(800)
            val now = clearanceCookie(request.url)
            if (now != null && now != before) {
                delay(500)
                onDone(true)
                break
            }
        }
    }
    DisposableEffect(request.id) {
        onDispose {
            holder[0]?.run {
                stopLoading()
                destroy()
            }
            holder[0] = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onDone(false) }) {
                Icon(Icons.Filled.Close, contentDescription = tx(R.string.ui_b_141), tint = AnsuColors.TextPrimary)
            }
            Text(
                text = request.host,
                color = AnsuColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            Spacer(Modifier.padding(horizontal = 2.dp))
            TextButton(onClick = { onDone(true) }) { Text(tx(R.string.ui_b_142), color = AnsuColors.Accent, fontWeight = FontWeight.SemiBold) }
        }
        AndroidView(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // Cloudflare ties the cookie to the browser string, so the page must use the one the requests use.
                    settings.userAgentString = request.userAgent
                    runCatching { CookieManager.getInstance().setAcceptThirdPartyCookies(this, true) }
                    webViewClient = WebViewClient()
                    holder[0] = this
                    loadUrl(request.url)
                }
            },
        )
    }
}
