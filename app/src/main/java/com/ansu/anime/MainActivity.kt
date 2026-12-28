package com.ansu.anime

import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import androidx.compose.ui.platform.compositionContext
import android.Manifest
import com.ansu.anime.cast.CastBootstrap
import android.content.Intent
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.graphics.drawable.Icon
import android.content.pm.PackageManager
import android.util.Rational
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.data.update.UpdateCheckResult
import com.ansu.anime.ui.components.ApiOutageOverlay
import com.ansu.anime.ui.components.UpdateBanner
import com.ansu.anime.ui.navigation.AnsuNavGraph
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.tv.ProvideTvFocus
import com.ansu.anime.ui.tv.isTv
import com.ansu.anime.ui.tv.tvBlockFocus
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private val container get() = (application as AnsuApp).container

    /**
     * Android 13+ asks for this once. The startup check runs at the same moment, so it usually
     * finishes while the permission is still unanswered and cannot post anything; checking again the
     * instant it is granted is what makes the "update available" notification appear on first launch
     * instead of waiting for the next app start.
     */
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) container.updateManager.checkIfEnabled()
        }

    /** Android 13+: finding a TV on the Wi-Fi counts as "nearby devices"; without it Cast can see no TVs. */
    private val nearbyPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private fun requestNearbyDevicesPermissionIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT < 33) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.NEARBY_WIFI_DEVICES) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!granted) nearbyPermission.launch(Manifest.permission.NEARBY_WIFI_DEVICES)
    }

    /** Set by a tap on the update notification, then consumed once the nav graph is ready. */
    private val openUpdatesRequest = mutableStateOf(false)

    /** Set by a tap on a release / new-episode notification: the AniList id and title to open, until consumed. */
    private val openAnimeRequest = mutableStateOf<Pair<Int, String>?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(com.ansu.anime.data.prefs.LanguagePrefs.wrap(newBase))
        com.ansu.anime.core.util.AppStrings.res = baseContext.resources
    }

    @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Cast framework must start with the Activity (before the player opens), or it never sees the app come
        // to the foreground and its device discovery stays idle. Cloudstream does the same in MainActivity.onCreate.
        CastBootstrap.start(this)
        val tv = isTv()
        // A TV uses the tablet layout (side rail, wide banner, two-pane details).
        if (tv) container.appearancePrefs.setTabletMode(true)
        if (!tv) requestNearbyDevicesPermissionIfNeeded()
        enableEdgeToEdge()
        handleIntent(intent)
        if (!tv) requestNotificationPermissionIfNeeded()

        // Automatic update check; a no-op when the user turned it off in Updates/About.
        container.updateManager.checkIfEnabled()

        // Keep the signed-in lists (Watching, Planning, ..., favourites) cached while the app is on screen, so
        // My Space and the home banner's hearts open instantly. Stops when the app goes to the background.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { container.aniListRepository.keepListsWarm() }
        }

        // Our own recomposer, so the "Animations" switch can set the speed for the whole app.
        com.ansu.anime.ui.components.AppMotion.off = container.appearancePrefs.animationsOff.value
        com.ansu.anime.ui.components.AppMotion.system = android.provider.Settings.Global.getFloat(
            contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
        )
        window.decorView.compositionContext =
            window.decorView.createLifecycleAwareWindowRecomposer(com.ansu.anime.ui.components.AppMotion, lifecycle)

        setContent {
            com.ansu.anime.ui.components.ProvideSoftHaptics {
            com.ansu.anime.ui.components.ChristmasAnsuTheme(container) {
                val navController = rememberNavController()
                val snackbarHostState = com.ansu.anime.ui.components.AppSnackbar.host
                val updateState by container.updateManager.state.collectAsStateWithLifecycle()
                val update = (updateState.result as? UpdateCheckResult.Available)?.update
                // Dismissing the in-app banner only hides this build, so the next one still shows; the
                // build is identified by its commit on the nightly channel, where the version name is
                // the same on every nightly and would keep the banner hidden for good.
                var dismissedBuild by rememberSaveable { mutableStateOf<String?>(null) }
                val showUpdateBanner = update != null && update.buildId != dismissedBuild
                // The start-up animation plays once per launch and can be turned off in Developer options;
                // turning the phone does not replay it either way.
                var showStartup by rememberSaveable {
                    mutableStateOf(container.appearancePrefs.startupAnimation.value)
                }
                // The welcome card shows once, on the first launch, after the start-up animation has finished.
                var welcomePending by rememberSaveable { mutableStateOf(!container.welcomePrefs.hasSeenWelcome()) }
                val welcomeVisible = welcomePending && !showStartup
                // The Christmas card shows once per Christmas season (1 December to 6 January), after the welcome
                // card if that is due as well.
                val season = remember { container.appearancePrefs.seasonalTheme.value }
                var christmasPending by rememberSaveable {
                    mutableStateOf(
                        season == com.ansu.anime.data.prefs.SeasonalTheme.CHRISTMAS &&
                            !container.welcomePrefs.hasSeenChristmas(),
                    )
                }
                val christmasVisible = christmasPending && !showStartup && !welcomeVisible

                // The in-app banner is a heads-up: it hides itself after four seconds so it never
                // stays pinned over the screen. Dismissing it by hand does the same thing earlier.
                LaunchedEffect(showUpdateBanner) {
                    if (showUpdateBanner) {
                        delay(BANNER_AUTO_DISMISS_MS)
                        dismissedBuild = update?.buildId
                    }
                }

                LaunchedEffect(openUpdatesRequest.value) {
                    if (openUpdatesRequest.value) {
                        openUpdatesRequest.value = false
                        navController.navigate(Dest.UPDATES) { launchSingleTop = true }
                    }
                }

                LaunchedEffect(openAnimeRequest.value) {
                    openAnimeRequest.value?.let { (anilistId, title) ->
                        openAnimeRequest.value = null
                        container.selectionHolder.selectAnime(
                            com.ansu.anime.core.model.SAnime(
                                id = anilistId.toString(),
                                title = title,
                                anilistId = anilistId,
                                origin = com.ansu.anime.core.model.MediaOrigin.Extension(
                                    sourceId = 1L,
                                    urlPath = anilistId.toString(),
                                ),
                            ),
                        )
                        navController.navigate(Dest.DETAILS)
                    }
                }

                // While AniList looks down the outage card says so; a snackbar for the same thing would repeat it.
                val outage by container.apiErrorHandler.outage.collectAsStateWithLifecycle()
                var outageShowing by remember { mutableStateOf(false) }
                LaunchedEffect(outage != null) {
                    if (outage != null) snackbarHostState.currentSnackbarData?.dismiss()
                }

                // API failures reported by ApiErrorHandler surface here, above whichever screen is open.
                LaunchedEffect(Unit) {
                    container.apiErrorHandler.events.collect { error ->
                        if (container.apiErrorHandler.outage.value != null) return@collect
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(error.userMessage)
                    }
                }

                ProvideTvFocus {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // The whole app blurs behind the outage card (Android 12+; older versions just dim it).
                        val outageBlur by animateDpAsState(
                            targetValue = if ((outageShowing || welcomeVisible || christmasVisible) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 22.dp else 0.dp,
                            animationSpec = tween(280),
                            label = "outageBlur",
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (outageBlur.value > 0f) Modifier.blur(outageBlur) else Modifier)
                                .tvBlockFocus(welcomeVisible || christmasVisible),
                        ) {
                            AnsuNavGraph(container = container, navController = navController)
                        }

                        // The content on screen came from the disk cache: say so until a request works again.
                        val savedDataAt by container.aniListApi.savedDataAt.collectAsStateWithLifecycle()
                        // It used to stay until an AniList request worked, so someone offline (watching downloads)
                        // never lost it, and it sat over the video. It now goes by itself after a few seconds.
                        LaunchedEffect(savedDataAt) {
                            if (savedDataAt != null) {
                                delay(6_000L)
                                container.aniListApi.dismissSavedNotice()
                            }
                        }
                        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                        if (savedDataAt != null && currentRoute != Dest.PLAYER) {
                            com.ansu.anime.ui.components.SavedDataNotice(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(start = 12.dp, end = 12.dp, top = if (showUpdateBanner) 84.dp else 8.dp),
                            )
                        }

                        if (showUpdateBanner) {
                            UpdateBanner(
                                state = updateState,
                                dismissAfterMs = BANNER_AUTO_DISMISS_MS,
                                onOpen = {
                                    container.diagnostics.log(LogCategory.CLICK, "Update banner opened")
                                    navController.navigate(Dest.UPDATES) { launchSingleTop = true }
                                },
                                onDismiss = {
                                    dismissedBuild = update?.buildId
                                    container.diagnostics.log(LogCategory.CLICK, "Update banner dismissed")
                                },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(start = 12.dp, end = 12.dp, top = 8.dp),
                            )
                        }

                        ApiOutageOverlay(
                            outage = outage,
                            onRetry = { container.aniListRepository.checkReachable() },
                            modifier = Modifier.fillMaxSize(),
                            onShowingChange = { outageShowing = it },
                        )

                        // A source blocked by a captcha: the card, then the page to solve it on.
                        com.ansu.anime.ui.components.CaptchaOverlay(modifier = Modifier.fillMaxSize())

                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = if (showUpdateBanner) 84.dp else 8.dp),
                        )

                        // Last, so it sits above everything: the notifications panel covers the whole window.
                        com.ansu.anime.ui.components.NotificationInboxOverlay()

                        // One-time welcome card; the app behind it is blurred above.
                        com.ansu.anime.ui.components.WelcomeOverlay(
                            visible = welcomeVisible,
                            onDismiss = {
                                container.welcomePrefs.markWelcomeSeen()
                                welcomePending = false
                                container.diagnostics.log(LogCategory.CLICK, "Welcome card closed")
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        // The Christmas card, same look as the welcome card.
                        com.ansu.anime.ui.components.WelcomeOverlay(
                            visible = christmasVisible,
                            christmas = true,
                            onDismiss = {
                                container.welcomePrefs.markChristmasSeen()
                                christmasPending = false
                                container.diagnostics.log(LogCategory.CLICK, "Christmas card closed")
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Above everything, the app loads underneath it.
                        if (showStartup) {
                            if (com.ansu.anime.ui.components.AppMotion.off) {
                                androidx.compose.runtime.LaunchedEffect(Unit) { showStartup = false }
                            } else {
                                com.ansu.anime.ui.components.StartupAnimation(onFinished = { showStartup = false }, season = season)
                            }
                        }
                    }
                }
                }
            }
            }
        }
    }

    /** True while the player is on screen, playing, and picture-in-picture is switched on in Settings. */
    @Volatile
    private var pipEligible = false
    private var pipPlaying = false

    /** Set by the player screen: what the floating window's play/pause button does. */
    var pipToggle: (() -> Unit)? = null

    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_PIP_TOGGLE) pipToggle?.invoke()
        }
    }

    fun setPipState(eligible: Boolean, playing: Boolean) {
        pipEligible = eligible
        pipPlaying = playing
        // Keeps the window's play/pause icon right, and (Android 12+) lets Home enter it by itself.
        runCatching { setPictureInPictureParams(pipParams(autoEnter = eligible)) }
    }

    private fun pipParams(autoEnter: Boolean): PictureInPictureParams {
        val toggle = RemoteAction(
            Icon.createWithResource(
                this,
                if (pipPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            ),
            if (pipPlaying) "Pause" else "Play",
            if (pipPlaying) "Pause" else "Play",
            PendingIntent.getBroadcast(
                this,
                0,
                Intent(ACTION_PIP_TOGGLE).setPackage(packageName),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ),
        )
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(listOf(toggle))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(autoEnter).setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(this, pipReceiver, IntentFilter(ACTION_PIP_TOGGLE), ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStop() {
        runCatching { unregisterReceiver(pipReceiver) }
        super.onStop()
    }

    // Android 8-11 have no auto-enter, so pressing Home enters picture-in-picture from here.
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (pipEligible && Build.VERSION.SDK_INT < Build.VERSION_CODES.S && !isInPictureInPictureMode) {
            runCatching { enterPictureInPictureMode(pipParams(autoEnter = false)) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        // A tap on the "update available" notification opens the app on the Updates screen.
        if (intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false)) {
            openUpdatesRequest.value = true
            intent.removeExtra(EXTRA_OPEN_UPDATES)
        }

        // A tap on a release / new-episode notification opens that show's details page.
        val animeId = intent.getIntExtra(EXTRA_OPEN_ANIME_ID, -1)
        if (animeId > 0) {
            openAnimeRequest.value = animeId to intent.getStringExtra(EXTRA_OPEN_ANIME_TITLE).orEmpty()
            intent.removeExtra(EXTRA_OPEN_ANIME_ID)
            intent.removeExtra(EXTRA_OPEN_ANIME_TITLE)
        }

        val uri = intent.data ?: return
        if (container.aniListAuthManager.handleRedirect(uri)) {
            MainScope().launch { container.aniListRepository.refreshViewer() }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    companion object {
        private const val ACTION_PIP_TOGGLE = "com.ansu.anime.action.PIP_TOGGLE"

        /** Intent extra set by [com.ansu.anime.data.update.UpdateNotifier] when its notification is tapped. */
        const val EXTRA_OPEN_UPDATES = "com.ansu.anime.extra.OPEN_UPDATES"

        /** Intent extras set by [com.ansu.anime.data.notify.ReleaseNotifier] when one of its notifications is tapped. */
        const val EXTRA_OPEN_ANIME_ID = "com.ansu.anime.extra.OPEN_ANIME_ID"
        const val EXTRA_OPEN_ANIME_TITLE = "com.ansu.anime.extra.OPEN_ANIME_TITLE"

        /** How long the in-app update banner stays before it hides itself (4 seconds). */
        private const val BANNER_AUTO_DISMISS_MS = 4_000L
    }
}
