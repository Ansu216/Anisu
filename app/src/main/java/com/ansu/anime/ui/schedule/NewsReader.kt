package com.ansu.anime.ui.schedule

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCompositionContext
import androidx.compose.runtime.rememberUpdatedState
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.view.animation.DecelerateInterpolator
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import com.ansu.anime.ui.components.ListSkeleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.ansu.anime.R
import com.ansu.anime.ui.theme.AnsuColors
import java.io.ByteArrayInputStream

/** Full-screen in-app reader for a news article, drawn over the whole app (navigation bar included). */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NewsReader(url: String, onClose: () -> Unit) {
    val startUrl = remember(url) { url.replaceFirst("http://", "https://") }
    var progress by remember { mutableIntStateOf(0) }
    // Read here, on the main screen, and handed to the overlay: the overlay's own view can be told there are no
    // system bars (the main view has already used them up), which put the floating bar under the navigation buttons.
    val screenInsets = WindowInsets.safeDrawing
    var currentUrl by remember { mutableStateOf(startUrl) }
    var web by remember { mutableStateOf<WebView?>(null) }

    var reader by remember { mutableStateOf(true) }
    var ready by remember { mutableStateOf(false) }
    var zoom by remember { mutableIntStateOf(100) }
    var read by remember { mutableFloatStateOf(0f) }
    val script = remember { readerScript(AnsuColors.Accent.toArgb()) }
    val enter = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // The WebView is created after the slide-in, so its start-up cost never drops frames of the animation.
    var settled by remember { mutableStateOf(false) }
    var barShown by remember { mutableStateOf(true) }
    val scrolledFar by remember { derivedStateOf { read > 0.2f } }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, spring(dampingRatio = 1f, stiffness = 300f))
        settled = true
    }
    val close: () -> Unit = {
        scope.launch {
            enter.animateTo(0f, tween(220))
            onClose()
        }
    }
    // Restyles the page as soon as its HTML is parsed, without waiting for ads and trackers to finish.
    LaunchedEffect(web, currentUrl, reader) {
        val view = web ?: return@LaunchedEffect
        ready = !reader
        var tries = 0
        while (!ready && tries++ < 40) {
            delay(250)
            view.evaluateJavascript(script) { if (it == "true") ready = true }
        }
        ready = true // Not an article, or too slow: show the page as it is.
    }

    FullScreenOverlay {
        // Back walks the page history first, then closes the reader.
        BackHandler {
            val view = web
            if (view != null && view.canGoBack()) view.goBack() else close()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = (1f - enter.value) * size.height * 0.35f
                    alpha = enter.value.coerceIn(0f, 1f)
                }
                .background(Color.Black)
                // Keeps the floating bar above the navigation bar and the page below the status bar.
                // Takes every touch, so nothing reaches the screen underneath.
                .pointerInput(Unit) {}
                .windowInsetsPadding(screenInsets),
        ) {
            // Fills as the article is read (page loading is covered by the skeleton).
            LinearProgressIndicator(
                progress = { read },
                color = AnsuColors.Accent,
                trackColor = Color.Transparent,
                modifier = Modifier.fillMaxWidth().height(3.dp),
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (settled) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                        setBackgroundColor(Color.Black.toArgb())
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        // Distance scrolled in one direction: the bar reacts to a real swipe, not to every small wobble.
                        var travel = 0
                        setOnScrollChangeListener { _, _, y, _, oldY ->
                            val step = y - oldY
                            travel = if ((step > 0) == (travel > 0)) travel + step else step
                            val slop = 24 * resources.displayMetrics.density
                            if (y <= 0 || travel < -slop) barShown = true else if (travel > slop) barShown = false
                            // The page's real zoom, so progress is right on the original page as well as in reader view.
                            @Suppress("DEPRECATION")
                            val range = contentHeight * scale - height
                            read = if (range > 0f) (y / range).coerceIn(0f, 1f) else 0f
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                val target = request.url
                                if (target.scheme == "http" || target.scheme == "https") return false
                                // Mail and similar links leave the app only when the reader tapped them.
                                if (request.hasGesture() && target.scheme == "mailto") openOutside(view.context, target)
                                return true
                            }

                            // Ads and trackers are answered with nothing, so the article arrives sooner and uses less data.
                            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                                val host = request.url.host.orEmpty()
                                if (AD_HOSTS.none { host == it || host.endsWith(".$it") }) return null
                                return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                            }

                            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                                if (url != currentUrl) {
                                    barShown = true
                                    read = 0f
                                }
                                currentUrl = url
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView, newProgress: Int) {
                                progress = newProgress
                            }
                        }
                        web = this
                        loadUrl(startUrl)
                    }
                },
                update = { it.settings.textZoom = zoom },
                onRelease = {
                    web = null
                    it.stopLoading()
                    it.destroy()
                },
            )
            }
                // Hides the raw page until it has been restyled.
                androidx.compose.animation.AnimatedVisibility(visible = !ready, exit = fadeOut(tween(350))) {
                    ListSkeleton(Modifier.fillMaxSize().background(Color.Black), rows = 7)
                }
                // One glass surface that morphs: the full pill while scrolling up, a small circle while reading on.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp)
                        .clip(CircleShape)
                        .background(Color(0xE61C1C1E))
                        .border(1.dp, AnsuColors.StrokeGlass, CircleShape),
                ) {
                AnimatedContent(
                    targetState = barShown,
                    transitionSpec = {
                        (fadeIn(tween(200, delayMillis = 60)) + scaleIn(tween(260, delayMillis = 40), initialScale = 0.6f))
                            .togetherWith(fadeOut(tween(90)))
                            .using(SizeTransform(clip = true) { _, _ -> spring(dampingRatio = 1f, stiffness = 380f) })
                    },
                    contentAlignment = Alignment.Center,
                    label = "readerBar",
                ) { open ->
                if (!open) {
                    // The circle keeps showing how far the article has been read; a tap opens the pill again.
                    Box(
                        modifier = Modifier.size(52.dp).clickable { barShown = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            progress = { read },
                            color = AnsuColors.Accent,
                            trackColor = Color.Transparent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(44.dp),
                        )
                        Icon(
                            Icons.Filled.MoreHoriz,
                            contentDescription = stringResource(R.string.news_reader_controls),
                            tint = AnsuColors.TextPrimary,
                        )
                    }
                } else {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) {
                    PillButton(Icons.Filled.Close, R.string.news_reader_close, close)
                    PillButton(Icons.Filled.FormatSize, R.string.news_reader_text_size) {
                        zoom = if (zoom >= 130) 100 else zoom + 15
                    }
                    PillButton(
                        if (reader) Icons.Filled.Public else Icons.AutoMirrored.Filled.Article,
                        if (reader) R.string.news_reader_original else R.string.news_reader_view,
                    ) {
                        reader = !reader
                        ready = false
                        web?.reload()
                    }
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                    PillButton(Icons.Filled.Share, R.string.news_reader_share) {
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, currentUrl)
                        web?.context?.startActivity(Intent.createChooser(send, null))
                    }
                    }
                    if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                    PillButton(Icons.AutoMirrored.Filled.OpenInNew, R.string.news_reader_open_browser) {
                        web?.context?.let { openOutside(it, Uri.parse(currentUrl)) }
                    }
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = scrolledFar,
                        enter = expandHorizontally() + fadeIn(),
                        exit = shrinkHorizontally() + fadeOut(),
                    ) {
                        PillButton(Icons.Filled.KeyboardArrowUp, R.string.news_reader_top) {
                            web?.let {
                                ObjectAnimator.ofInt(it, "scrollY", it.scrollY, 0).apply {
                                    duration = 450
                                    interpolator = DecelerateInterpolator(1.8f)
                                }.start()
                            }
                        }
                    }
                }
                }
                }
                }
            }
        }
    }
}

/**
 * Draws [content] over the whole app inside the activity's own window. A Dialog gets a second window whose size
 * can run past the bottom of the screen, which cut off the floating bar.
 */
@Composable
private fun FullScreenOverlay(content: @Composable () -> Unit) {
    var context = LocalContext.current
    while (context !is Activity && context is ContextWrapper) context = context.baseContext
    val activity = context as? Activity ?: return
    val parent = rememberCompositionContext()
    val latest by rememberUpdatedState(content)
    DisposableEffect(activity) {
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val view = ComposeView(activity).apply {
            setParentCompositionContext(parent)
            setContent { latest() }
        }
        root.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        onDispose {
            view.disposeComposition()
            root.removeView(view)
        }
    }
}

@Composable
private fun PillButton(icon: ImageVector, label: Int, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.78f else 1f, spring(dampingRatio = 1f, stiffness = 600f), label = "press")
    IconButton(onClick = onClick, interactionSource = source) {
        Icon(
            icon,
            contentDescription = stringResource(label),
            tint = AnsuColors.TextPrimary,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            },
        )
    }
}

/** Rebuilds an article page as hero image, title and body. Returns false until that is possible. */
private fun readerScript(accent: Int): String {
    val color = "#%06X".format(accent and 0xFFFFFF)
    return """
    (function(){
      if (document.readyState === 'loading' || !document.body) return false;
      if (document.getElementById('anisu')) return true;
      var box = document.querySelector('.KonaBody, #content-zone .meat, .news-container .content');
      if (!box) {
        var best = 0;
        document.querySelectorAll('article, main, section, div').forEach(function(e){
          var n = 0;
          for (var c of e.children) if (c.tagName === 'P') n += c.textContent.length;
          if (n > best) { best = n; box = e; }
        });
        if (best < 400) return false;
      }
      function meta(p){ var m = document.querySelector('meta[property="' + p + '"]'); return m ? m.content : ''; }
      function make(t, text){ var e = document.createElement(t); if (text) e.textContent = text; return e; }
      var body = box.cloneNode(true);
      body.querySelectorAll('script,style,iframe,form,button,input,ins,aside,nav,[class*="ad-"],[class*="share"],instaread-player,[class*="instaread"],[id*="instaread"]').forEach(function(e){ e.remove(); });
      body.querySelectorAll('*').forEach(function(e){
        var lazy = e.getAttribute('data-src');
        if (e.tagName === 'IMG' && lazy) e.src = lazy;
        ['style','width','height','class','id','align','bgcolor'].forEach(function(a){ e.removeAttribute(a); });
      });
      var root = make('div'); root.id = 'anisu';
      var src = meta('og:image');
      if (src) { var hero = make('img'); hero.src = src; hero.className = 'hero'; root.appendChild(hero); }
      var mins = Math.max(1, Math.round(body.textContent.split(/\s+/).length / 220));
      var chip = make('span', mins + ' min'); chip.className = 'chip';
      root.appendChild(chip);
      root.appendChild(make('h1', meta('og:title') || document.title));
      root.appendChild(body);
      document.querySelectorAll('style,link[rel="stylesheet"]').forEach(function(e){ e.remove(); });
      var css = make('style', 'html,body{background:#000!important;color:#d8d8dc;margin:0;padding:0;font:17px/1.7 sans-serif;overflow-x:hidden}'
        + '#anisu{padding:0 20px 110px;overflow-wrap:break-word;animation:up .5s ease-out}'
        + '@keyframes up{from{opacity:0;transform:translateY(24px)}to{opacity:1;transform:none}}'
        + 'img,video,table{max-width:100%;height:auto;border-radius:14px}'
        + '.hero{display:block;width:calc(100% + 40px);max-width:none;margin:0 -20px;max-height:62vw;object-fit:cover;border-radius:0;'
        + '-webkit-mask-image:linear-gradient(#000 60%,transparent)}'
        + '.chip{display:inline-block;margin-top:14px;padding:2px 12px;border-radius:99px;border:1px solid $color;color:$color;font-size:12px}'
        + 'h1{color:#fff;font-size:28px;line-height:1.25;margin:12px 0 20px;padding-left:12px;border-left:4px solid $color}'
        + 'a{color:$color;text-decoration:none}');
      document.head.appendChild(css);
      var v = make('meta'); v.name = 'viewport'; v.content = 'width=device-width,initial-scale=1';
      document.head.appendChild(v);
      document.body.replaceChildren(root);
      window.scrollTo(0, 0);
      return true;
    })()
    """
}

private val AD_HOSTS = listOf(
    "instaread.co", "doubleclick.net", "googlesyndication.com", "googleadservices.com", "google-analytics.com", "googletagmanager.com",
    "googletagservices.com", "adnxs.com", "amazon-adsystem.com", "taboola.com", "outbrain.com", "criteo.com",
    "scorecardresearch.com", "quantserve.com", "pubmatic.com", "rubiconproject.com",
)

private fun openOutside(context: Context, uri: Uri) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}
