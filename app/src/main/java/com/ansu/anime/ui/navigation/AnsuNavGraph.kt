package com.ansu.anime.ui.navigation

import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import com.ansu.anime.data.repository.toSAnime
import com.ansu.anime.ui.tv.tvAutoFocus
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import com.ansu.anime.ui.components.LocalTabletMode
import com.ansu.anime.ui.components.TabletCentered
import com.ansu.anime.ui.components.TabletNavRail
import com.ansu.anime.ui.components.tabletRailPadding
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ansu.anime.ui.components.recordGlassBackground
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.ui.about.AboutScreen
import com.ansu.anime.ui.about.UpdateScreen
import com.ansu.anime.ui.about.UpdatesScreen
import com.ansu.anime.ui.appearance.AppearanceScreen
import com.ansu.anime.ui.components.AppBottomBar
import com.ansu.anime.ui.components.LocalNavBarBackdropBlur
import com.ansu.anime.ui.components.LocalNavBarRoundness
import com.ansu.anime.ui.components.PosterExpandContainer
import com.ansu.anime.ui.components.PosterTransition
import com.ansu.anime.ui.components.posterBlurBehind
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.contributors.ContributorsScreen
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.auth.AniListLoginScreen
import com.ansu.anime.ui.backup.BackupScreen
import com.ansu.anime.ui.details.DetailsScreen
import com.ansu.anime.ui.extensions.ExtensionsScreen
import com.ansu.anime.ui.home.HomeScreen
import com.ansu.anime.ui.myspace.MySpaceScreen
import com.ansu.anime.ui.player.PlayerScreen
import com.ansu.anime.ui.schedule.ScheduleScreen
import com.ansu.anime.ui.search.SearchScreen
import com.ansu.anime.ui.settings.SettingsScreen
import com.ansu.anime.ui.system.SystemScreen

object Dest {
    const val HOME = "home"
    const val SEARCH = "search"
    const val SCHEDULE = "schedule"
    const val PICKER = "picker"
    /** Tablet mode only: News as its own rail tab (on a phone it is a tab inside Schedule). */
    const val NEWS = "news"
    const val SETTINGS = "settings"
    const val APPEARANCE = "appearance"
    const val LANGUAGE = "language"
    const val APPEARANCE_THEME = "appearance_theme"
    const val APPEARANCE_SUBTITLES = "appearance_subtitles"
    const val APPEARANCE_NAV_BAR = "appearance_nav_bar"
    const val APPEARANCE_FROSTED = "appearance_frosted"
    const val APPEARANCE_PLAYER = "appearance_player"
    const val APPEARANCE_LAYOUT = "appearance_layout"
    const val APPEARANCE_LANGUAGE = "appearance_language"
    const val APPEARANCE_ICON = "appearance_icon"
    const val APPEARANCE_FRAMES = "appearance_frames"
    const val HOME_LAYOUT = "home_layout"
    const val PLAYER_STREAMING = "player_streaming"
    const val ABOUT = "about"
    const val DEVELOPER_OPTIONS = "developer-options"
    const val LICENSES = "licenses"
    const val UPDATES = "updates"
    const val UPDATE = "update"
    /** Notification settings subscreen, mirroring vivi-music's notification permission screen. */
    const val UPDATE_NOTIFICATIONS = "update_notifications"
    /** Commit history subscreen, mirroring vivi-music's commits screen. */
    const val UPDATE_COMMITS = "update_commits"
    const val CONTRIBUTORS = "contributors"
    const val CHANGELOG = "changelog"
    const val LICENSE = "license"
    const val SYSTEM = "system"
    const val BACKUP = "backup"
    const val MY_SPACE = "my_space"
    const val DOWNLOADS = "downloads"
    const val DETAILS = "details"
    /** Character or staff page: `person/{kind}/{id}` (see [personRoute]). */
    const val PERSON = "person/{kind}/{id}"
    /** The vertical "see all" page of a home row: `feed/{name}` (see [feedRoute]). */
    const val FEED = "feed/{name}"
    const val SOURCES = "sources"
    const val PLAYER = "player"
    const val EXTENSIONS = "extensions"
    const val ANILIST_LOGIN = "anilist_login"
}

/** The route of one character's or staff member's page. */
fun personRoute(kind: com.ansu.anime.core.util.PersonKind, id: Int): String = "person/${kind.name}/$id"

/** The route of the vertical "see all" page of one home row. */
fun feedRoute(feed: com.ansu.anime.anilist.AniListFeed): String = "feed/${feed.name}"

/** Bottom bar destinations, in display order. */
val bottomNavDestinations = listOf(Dest.HOME, Dest.SEARCH, Dest.SCHEDULE, Dest.NEWS, Dest.MY_SPACE)

/**
 * How long a tab change fades for. The bar waits exactly this long before it applies a tab that was
 * tapped while the previous move was still running, so two tab changes never overlap.
 */
const val TAB_TRANSITION_MILLIS = 230

/**
 * The page being left fades out in this first part of a tab move, and the page being opened fades in during the
 * rest. They never overlap, so a full-bleed page such as Home does not show through the page opening over it.
 */
private const val TAB_FADE_OUT_MILLIS = 90

/**
 * Counts the tab screens whose enter or exit animation is running right now, as reported by the NavHost itself
 * (see [TrackTabTransition]). The bottom bar waits for it to reach zero before it starts the next tab move.
 * A fixed wait could end while the previous move was still under way, for instance when the screen being
 * opened was slow to appear, and a second move started over a running one leaves the earlier screen drawn on
 * top of the new one.
 */
object TabTransitionGate {
    private val count = androidx.compose.runtime.mutableIntStateOf(0)

    /** True while any tab screen is animating in or out. Backed by state, so it can be observed. */
    val isRunning: Boolean get() = count.intValue > 0

    internal fun begin() {
        count.intValue += 1
    }

    internal fun end() {
        count.intValue = (count.intValue - 1).coerceAtLeast(0)
    }
}

/**
 * Called first thing by each tab screen's `composable` block: reports to [TabTransitionGate] for as long as
 * this screen is animating in or out. It ends when the animation ends or the screen leaves the composition,
 * whichever comes first, so it can never be left counted.
 */
@androidx.compose.runtime.Composable
fun androidx.compose.animation.AnimatedContentScope.TrackTabTransition() {
    val moving = transition.currentState != transition.targetState || transition.isRunning
    androidx.compose.runtime.DisposableEffect(moving) {
        if (moving) TabTransitionGate.begin()
        onDispose { if (moving) TabTransitionGate.end() }
    }
}

/**
 * +1 when a change goes to a later bottom-bar tab, -1 to an earlier one and 0 when the change is not
 * between two tabs. A tab change is a soft cross-fade: the old page fades out while the new one fades
 * in, with no sideways travel, so the direction only tells a tab change apart from any other move.
 */
private fun tabSlideDirection(fromRoute: String?, toRoute: String?): Int {
    val from = bottomNavDestinations.indexOf(fromRoute)
    val to = bottomNavDestinations.indexOf(toRoute)
    if (from < 0 || to < 0 || from == to) return 0
    return if (to > from) 1 else -1
}

@Composable
fun AnsuNavGraph(container: AppContainer, navController: NavHostController = rememberNavController()) {
    val navBarRoundness by container.appearancePrefs.navBarRoundness.collectAsStateWithLifecycle()
    val posterFrame by container.appearancePrefs.posterFrame.collectAsStateWithLifecycle()
    val bannerFrame by container.appearancePrefs.bannerFrame.collectAsStateWithLifecycle()
    val christmasListCards by container.appearancePrefs.christmasListCards.collectAsStateWithLifecycle()
    val developerUnlocked by container.appearancePrefs.developerUnlocked.collectAsStateWithLifecycle()
    // Frames are off by default. A frame picked in Appearance always wins.
    val posterFrameOn = posterFrame ?: com.ansu.anime.data.prefs.PosterFrameStyle.Off
    val bannerFrameOn = bannerFrame ?: false
    val christmasCardsOn = developerUnlocked && christmasListCards
    val navBarBackdropBlur by container.appearancePrefs.navBarBackdropBlur.collectAsStateWithLifecycle()
    val backgroundStyle by container.appearancePrefs.backgroundStyle.collectAsStateWithLifecycle()
    val tabletSetting by container.appearancePrefs.tabletMode.collectAsStateWithLifecycle()
    // A narrow window (split screen) gets the phone layout even with Tablet mode on.
    val tabletMode = tabletSetting && androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    val animePicker by container.appearancePrefs.animePicker.collectAsStateWithLifecycle()
    val railRightSetting by container.appearancePrefs.tabletRailRight.collectAsStateWithLifecycle()
    // TV: the rail always stays on the left, whatever a copied phone setup says.
    val railRight = railRightSetting && !com.ansu.anime.ui.tv.rememberIsTv()

    // Every route change is written to the diagnostics log, so an exported report shows where the
    // user actually went before a problem happened.
    val backStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(backStackEntry) {
        backStackEntry?.destination?.route?.let { route ->
            container.diagnostics.log(LogCategory.NAVIGATION, "→ $route")
        }
    }

    // The bar is drawn once, in a sibling Box above the NavHost, so a tab change fades only the screen
    // and its content: the bar itself stays still. The four tab screens record their content into this
    // one shared backdrop, which is what the bar blurs.
    val backdrop = rememberBackdropState()

    // The bar slides away while the page is dragged up (reading further down a list) and comes back as soon as it
    // is dragged down. It listens to every scrolling list under it through nested scroll, so no screen needs to
    // know about it, and it is only a translation of the finished bar: the bar's own code is not involved.
    var barHidden by remember { mutableStateOf(false) }
    val barHideConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (available.y < -6f) barHidden = true else if (available.y > 6f) barHidden = false
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(backStackEntry?.destination?.route) { barHidden = false }
    val barHideAnim = remember { androidx.compose.animation.core.Animatable(0f) }
    androidx.compose.runtime.LaunchedEffect(barHidden) {
        kotlinx.coroutines.withContext(com.ansu.anime.ui.components.NavMotion) {
            barHideAnim.animateTo(if (barHidden) 1f else 0f, tween(durationMillis = 220, easing = FastOutSlowInEasing))
        }
    }
    val barHide = barHideAnim.asState()

    // One recorded + blurred copy of the animated background, shared by every frosted card (Pixel OS glass).
    val glassBackground = com.ansu.anime.ui.components.rememberGlassBackground()
    CompositionLocalProvider(
        com.ansu.anime.ui.components.LocalGlassBackground provides glassBackground,
        LocalNavBarRoundness provides navBarRoundness,
        com.ansu.anime.ui.components.LocalPosterFrame provides posterFrameOn,
        com.ansu.anime.ui.components.LocalBannerFrame provides bannerFrameOn,
        com.ansu.anime.ui.components.LocalChristmasCards provides christmasCardsOn,
        LocalNavBarBackdropBlur provides navBarBackdropBlur,
        com.ansu.anime.ui.components.LocalNavBarHide provides barHide,
        LocalTabletMode provides tabletMode,
        com.ansu.anime.ui.components.LocalTabletRailRight provides railRight,
    ) {
    Box(modifier = Modifier.fillMaxSize().background(com.ansu.anime.ui.theme.AnsuColors.Background).nestedScroll(barHideConnection)) {
    // The animated background sits at the very back; the screens above it are see-through where they have no
    // content, while posters, cards and every opaque surface hide it completely.
    // No falling snow behind the Christmas list cards (Search and My Space).
    val cardRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val quietSnow = christmasCardsOn &&
        backgroundStyle == com.ansu.anime.data.prefs.BackgroundStyle.SNOW &&
        (cardRoute == Dest.SEARCH || cardRoute == Dest.MY_SPACE)
    // The player is opaque, so the animation behind it is stopped once the page has faded in.
    var behindPlayer by remember { mutableStateOf(false) }
    LaunchedEffect(cardRoute) {
        if (cardRoute == Dest.PLAYER) kotlinx.coroutines.delay(500)
        behindPlayer = cardRoute == Dest.PLAYER
    }
    com.ansu.anime.ui.components.BackgroundAnimation(
        style = if (quietSnow || behindPlayer) com.ansu.anime.data.prefs.BackgroundStyle.NONE else backgroundStyle,
        modifier = Modifier.recordGlassBackground(glassBackground, com.ansu.anime.ui.theme.AnsuColors.Background),
    )
    // Screen transitions are about half the platform default, which makes the whole app feel snappier.
    // Switching between the four bottom-bar tabs is a cross-fade: the page you leave fades out while the
    // page you open fades in, in place. The same fade is used whether the move pushes or pops (tab
    // changes do both, through `popUpTo`), so the two can never disagree.
    // Beside-each-other settings pages: the screen itself must not slide, only the right panel changes (TabletListDetail).
    val paneRoutes = setOf(Dest.SETTINGS, Dest.APPEARANCE, Dest.APPEARANCE_THEME, Dest.APPEARANCE_SUBTITLES, Dest.APPEARANCE_NAV_BAR, Dest.APPEARANCE_FROSTED, Dest.APPEARANCE_PLAYER, Dest.APPEARANCE_LAYOUT, Dest.APPEARANCE_ICON, Dest.APPEARANCE_FRAMES, Dest.APPEARANCE_LANGUAGE, Dest.HOME_LAYOUT, Dest.PLAYER_STREAMING, Dest.ABOUT, Dest.DEVELOPER_OPTIONS, Dest.LICENSES, Dest.UPDATES, Dest.SYSTEM, Dest.BACKUP, Dest.EXTENSIONS)
    val splitScreen = tabletMode && !com.ansu.anime.ui.components.isTabletPortrait()
    fun paneSwitch(from: String?, to: String?) = splitScreen && from in paneRoutes && to in paneRoutes
    val pageFocus = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    val remoteTv = com.ansu.anime.ui.tv.rememberIsTv()
    val lastMove = androidx.compose.runtime.remember { LongArray(1) }
    NavHost(
        navController = navController,
        startDestination = Dest.HOME,
        modifier = Modifier
            // TV: a held arrow repeats faster than rows can draw and scroll, so moves pile up and stutter.
            // Repeats are spaced out; single presses are never delayed. The player is left alone (it seeks).
            .onPreviewKeyEvent { event ->
                val key = event.nativeKeyEvent
                if (!remoteTv || key.action != android.view.KeyEvent.ACTION_DOWN ||
                    key.keyCode !in android.view.KeyEvent.KEYCODE_DPAD_UP..android.view.KeyEvent.KEYCODE_DPAD_RIGHT ||
                    navController.currentDestination?.route == Dest.PLAYER
                ) {
                    return@onPreviewKeyEvent false
                }
                if (key.repeatCount > 0 && key.eventTime - lastMove[0] < 110L) return@onPreviewKeyEvent true
                lastMove[0] = key.eventTime
                false
            }
            .focusRequester(pageFocus)
            .focusGroup(),
        enterTransition = {
            if (paneSwitch(initialState.destination.route, targetState.destination.route)) {
                EnterTransition.None
            } else {
            if (tabSlideDirection(initialState.destination.route, targetState.destination.route) != 0) {
                fadeIn(animationSpec = tween(durationMillis = TAB_TRANSITION_MILLIS - TAB_FADE_OUT_MILLIS, delayMillis = TAB_FADE_OUT_MILLIS, easing = LinearOutSlowInEasing))
            } else if (targetState.destination.route == Dest.DETAILS || targetState.destination.route == Dest.PLAYER) {
                fadeIn(animationSpec = tween(durationMillis = 175))
            } else {
                // Sub-pages drift in from the right while fading.
                slideInHorizontally(tween(250, easing = FastOutSlowInEasing)) { it / 6 } + fadeIn(tween(200))
            }
            }
        },
        // The page under a details page stays put (only dimmed) while the details page grows out of the
        // tapped poster and shrinks back into it, so the poster has something to grow out of.
        exitTransition = {
            if (paneSwitch(initialState.destination.route, targetState.destination.route)) {
                ExitTransition.None
            } else {
            when {
                targetState.destination.route == Dest.DETAILS ->
                    fadeOut(targetAlpha = 0.55f, animationSpec = tween(durationMillis = PosterTransition.OPEN_MILLIS))
                tabSlideDirection(initialState.destination.route, targetState.destination.route) != 0 ->
                    fadeOut(animationSpec = tween(durationMillis = TAB_FADE_OUT_MILLIS, easing = FastOutLinearInEasing))
                else -> fadeOut(animationSpec = tween(durationMillis = 150))
            }
            }
        },
        popEnterTransition = {
            if (paneSwitch(initialState.destination.route, targetState.destination.route)) {
                EnterTransition.None
            } else {
            when {
                initialState.destination.route == Dest.DETAILS ->
                    fadeIn(initialAlpha = 0.55f, animationSpec = tween(durationMillis = PosterTransition.CLOSE_MILLIS))
                tabSlideDirection(initialState.destination.route, targetState.destination.route) != 0 ->
                    fadeIn(animationSpec = tween(durationMillis = TAB_TRANSITION_MILLIS - TAB_FADE_OUT_MILLIS, delayMillis = TAB_FADE_OUT_MILLIS, easing = LinearOutSlowInEasing))
                else -> fadeIn(animationSpec = tween(durationMillis = 150))
            }
            }
        },
        // A tab move can pop (see `popUpTo` in the bar), so the leaving screen fades the same way
        // the entering one does; everything else keeps the plain quick fade.
        popExitTransition = {
            if (paneSwitch(initialState.destination.route, targetState.destination.route)) {
                ExitTransition.None
            } else {
            if (tabSlideDirection(initialState.destination.route, targetState.destination.route) != 0) {
                fadeOut(animationSpec = tween(durationMillis = TAB_FADE_OUT_MILLIS, easing = FastOutLinearInEasing))
            } else if (initialState.destination.route == Dest.DETAILS || initialState.destination.route == Dest.PLAYER) {
                fadeOut(animationSpec = tween(durationMillis = 150))
            } else {
                slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 } + fadeOut(tween(180))
            }
            }
        },
    ) {
        composable(Dest.HOME) { entry ->
            // The page under a details page softens while the details page opens out of a poster.
            Box(modifier = Modifier.fillMaxSize().posterBlurBehind(entry.id).tvAutoFocus()) {
                TrackTabTransition()
                HomeScreen(
                    container = container,
                    navController = navController,
                    backdrop = backdrop,
                    onAnimeSelected = { anime ->
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
        }
        composable(Dest.SEARCH) { entry ->
            // The page under a details page softens while the details page opens out of a poster.
            Box(modifier = Modifier.fillMaxSize().posterBlurBehind(entry.id).tabletRailPadding().tvAutoFocus()) {
                TrackTabTransition()
                SearchScreen(
                    container = container,
                    navController = navController,
                    backdrop = backdrop,
                    onAnimeSelected = { anime ->
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
                // Phones open the picker from the dot beside the bottom bar; the side rail has no bar.
                if (tabletMode && animePicker) {
                    androidx.compose.material3.ExtendedFloatingActionButton(
                        onClick = { navController.navigate(Dest.PICKER) },
                        modifier = Modifier
                            .align(androidx.compose.ui.Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp, bottom = 24.dp),
                    ) { androidx.compose.material3.Text("🎲 Pick for me") }
                }
            }
        }
        composable(Dest.PICKER) {
            Box(modifier = Modifier.fillMaxSize().tvAutoFocus()) {
                com.ansu.anime.ui.picker.AnimePickerScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpen = { media ->
                        container.selectionHolder.selectAnime(media.toSAnime())
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
        }
        composable(Dest.SCHEDULE) { entry ->
            // The page under a details page softens while the details page opens out of a poster.
            Box(modifier = Modifier.fillMaxSize().posterBlurBehind(entry.id).tabletRailPadding().tvAutoFocus()) {
                TrackTabTransition()
                ScheduleScreen(
                    container = container,
                    navController = navController,
                    backdrop = backdrop,
                    onEntrySelected = { entry ->
                        val anime = com.ansu.anime.core.model.SAnime(
                            id = entry.animeId.toString(),
                            title = entry.animeTitle,
                            posterUrl = entry.imageUrl,
                            anilistId = entry.animeId,
                            // No installed extension has matched this show yet — it only
                            // came from AniList's public schedule — so episodes on the details
                            // page may come back empty until a real source is wired up for it.
                            origin = com.ansu.anime.core.model.MediaOrigin.Extension(sourceId = 1L, urlPath = entry.animeId.toString()),
                        )
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
        }
        composable(Dest.NEWS) { entry ->
            // The page under a details page softens while the details page opens out of a poster.
            Box(modifier = Modifier.fillMaxSize().posterBlurBehind(entry.id).tabletRailPadding().tvAutoFocus()) {
                TrackTabTransition()
                ScheduleScreen(
                    newsOnly = true,
                    container = container,
                    navController = navController,
                    backdrop = backdrop,
                    onEntrySelected = { entry ->
                        val anime = com.ansu.anime.core.model.SAnime(
                            id = entry.animeId.toString(),
                            title = entry.animeTitle,
                            posterUrl = entry.imageUrl,
                            anilistId = entry.animeId,
                            // No installed extension has matched this show yet — it only
                            // came from AniList's public schedule — so episodes on the details
                            // page may come back empty until a real source is wired up for it.
                            origin = com.ansu.anime.core.model.MediaOrigin.Extension(sourceId = 1L, urlPath = entry.animeId.toString()),
                        )
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
        }
        composable(Dest.SETTINGS) {
            if (tabletMode && !com.ansu.anime.ui.components.isTabletPortrait()) {
                com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) {
                    // Appearance is open to begin with, so the right side is never blank.
                    AppearanceScreen(container = container, navController = navController)
                }
            } else {
                TabletCentered(720.dp) { SettingsScreen(container = container, navController = navController) }
            }
        }
        composable(Dest.LANGUAGE) {
            TabletCentered(720.dp) { com.ansu.anime.ui.settings.LanguageScreen(navController = navController) }
        }
        composable(Dest.APPEARANCE) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { AppearanceScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_THEME) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.ThemeSettingsScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_SUBTITLES) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.SubtitleSettingsScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_NAV_BAR) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.NavBarSettingsScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_FROSTED) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.FrostedBlurScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_PLAYER) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.PlayerAppearanceScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_LAYOUT) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.LayoutSettingsScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_ICON) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.AppIconScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_FRAMES) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.FramesScreen(container = container, navController = navController) }
        }
        composable(Dest.APPEARANCE_LANGUAGE) {
            com.ansu.anime.ui.components.TabletListDetail({ AppearanceScreen(container = container, navController = navController) }, deeper = true, onBack = { navController.popBackStack() }) { com.ansu.anime.ui.appearance.LanguageHubScreen(container = container, navController = navController) }
        }
        composable(Dest.HOME_LAYOUT) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { com.ansu.anime.ui.settings.HomeLayoutScreen(container = container, navController = navController) }
        }
        composable(Dest.PLAYER_STREAMING) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { com.ansu.anime.ui.playersettings.PlayerStreamingScreen(container = container, navController = navController) }
        }
        composable(Dest.ABOUT) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { AboutScreen(container = container, navController = navController) }
        }
        composable(Dest.DEVELOPER_OPTIONS) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) {
                com.ansu.anime.ui.about.DeveloperOptionsScreen(container = container, navController = navController)
            }
        }
        composable(Dest.DOWNLOADS) {
            TabletCentered(720.dp) { com.ansu.anime.ui.downloads.DownloadsScreen(container = container, navController = navController) }
        }
        composable(Dest.LICENSES) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { com.ansu.anime.ui.about.LicensesScreen(container = container, navController = navController) }
        }
        composable(Dest.UPDATES) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { UpdatesScreen(container = container, navController = navController) }
        }
        composable(Dest.UPDATE) {
            TabletCentered(720.dp) { UpdateScreen(container = container, navController = navController) }
        }
        composable(Dest.UPDATE_NOTIFICATIONS) {
            TabletCentered(720.dp) {
                com.ansu.anime.ui.about.NotificationsScreen(container = container, navController = navController)
            }
        }
        composable(Dest.UPDATE_COMMITS) {
            TabletCentered(720.dp) {
                com.ansu.anime.ui.about.CommitsScreen(container = container, navController = navController)
            }
        }
        composable(Dest.CONTRIBUTORS) {
            TabletCentered(720.dp) { ContributorsScreen(container = container, navController = navController) }
        }
        composable(Dest.CHANGELOG) {
            TabletCentered(720.dp) {
                com.ansu.anime.ui.docs.ProjectDocScreen(
                    doc = com.ansu.anime.data.docs.ProjectDoc.CHANGELOG,
                    container = container,
                    navController = navController,
                )
            }
        }
        composable(Dest.LICENSE) {
            TabletCentered(720.dp) {
                com.ansu.anime.ui.docs.ProjectDocScreen(
                    doc = com.ansu.anime.data.docs.ProjectDoc.LICENSE,
                    container = container,
                    navController = navController,
                )
            }
        }
        composable(Dest.SYSTEM) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { SystemScreen(container = container, navController = navController) }
        }
        composable(Dest.BACKUP) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { BackupScreen(container = container, navController = navController) }
        }
        composable(Dest.MY_SPACE) { entry ->
            // The page under a details page softens while the details page opens out of a poster.
            Box(modifier = Modifier.fillMaxSize().posterBlurBehind(entry.id).tabletRailPadding().tvAutoFocus()) {
                TrackTabTransition()
                MySpaceScreen(
                    container = container,
                    navController = navController,
                    backdrop = backdrop,
                    onAnimeSelected = { anime ->
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
        }
        composable(Dest.EXTENSIONS) {
            com.ansu.anime.ui.components.TabletListDetail({ SettingsScreen(container = container, navController = navController) }) { ExtensionsScreen(container = container, navController = navController) }
        }
        composable(Dest.ANILIST_LOGIN) {
            TabletCentered(720.dp) { AniListLoginScreen(container = container, navController = navController) }
        }
        // The details page animates itself (PosterExpandContainer): it grows out of the tapped poster and
        // closes back into it. The NavHost's own transitions are switched off for it, and its progress
        // is tied to this destination's enter/exit transition so it stays on screen until it has closed.
        composable(
            Dest.DETAILS,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) { entry ->
            // The page this one opened over, read once when the page first composes (later it is no longer "previous").
            val behindEntryId = remember(entry.id) { entryIdUnder(navController, entry.id) }
            PosterExpandContainer(
                entryId = entry.id,
                isOnBackStack = { navController.currentBackStack.value.any { it.id == entry.id } },
                behindEntryId = behindEntryId,
            ) {
                Box(Modifier.fillMaxSize().tvAutoFocus()) {
                DetailsScreen(
                    container = container,
                    navController = navController,
                    onEpisodeSelected = { episode ->
                        container.selectionHolder.selectEpisode(episode)
                        // Auto Source: the player picks the stream itself. Otherwise every stream of every source is
                        // listed first and the person picks one (or holds one to download it).
                        if (container.playerPrefs.autoSourcePick.value) {
                            navController.navigate(Dest.PLAYER)
                        } else {
                            navController.navigate(Dest.SOURCES)
                        }
                    },
                    onEpisodePlayWith = { episode, auto ->
                        container.selectionHolder.selectEpisode(episode)
                        navController.navigate(if (auto) Dest.PLAYER else Dest.SOURCES)
                    },
                )
                }
            }
        }
        composable(
            Dest.FEED,
            arguments = listOf(androidx.navigation.navArgument("name") { type = androidx.navigation.NavType.StringType }),
        ) { entry ->
            val feed = com.ansu.anime.anilist.AniListFeed.entries.firstOrNull { it.name == entry.arguments?.getString("name") }
                ?: com.ansu.anime.anilist.AniListFeed.TRENDING_NOW
            TabletCentered(1100.dp) {
                com.ansu.anime.ui.home.FeedPageScreen(container = container, navController = navController, feed = feed)
            }
        }
        composable(
            Dest.PERSON,
            arguments = listOf(
                androidx.navigation.navArgument("kind") { type = androidx.navigation.NavType.StringType },
                androidx.navigation.navArgument("id") { type = androidx.navigation.NavType.IntType },
            ),
        ) { entry ->
            val kind = runCatching { com.ansu.anime.core.util.PersonKind.valueOf(entry.arguments?.getString("kind").orEmpty()) }
                .getOrDefault(com.ansu.anime.core.util.PersonKind.CHARACTER)
            val personId = entry.arguments?.getInt("id") ?: 0
            TabletCentered(1100.dp) {
                com.ansu.anime.ui.person.PersonScreen(container = container, navController = navController, kind = kind, id = personId)
            }
        }
        composable(Dest.SOURCES) {
            TabletCentered(840.dp) { com.ansu.anime.ui.sources.SourcePickerScreen(container = container, navController = navController) }
        }
        composable(Dest.PLAYER) {
            PlayerScreen(container = container, navController = navController)
        }
    }

    // The single shared bar: it sits above the NavHost so it never fades with a screen. It is shown
    // only on the four tab destinations and fades out as soon as a full-screen route (details, player,
    // settings, ...) is opened over them.
    val currentRoute = backStackEntry?.destination?.route
    if (currentRoute != null) {
        // The bar is never taken out of the composition: leaving a tab only fades it, and it is not placed once the
        // fade is over (so it draws nothing and takes no touches). Removing it and building it again on every return
        // from a details page rebuilt its frosted-glass layer from scratch, which is what made the close stutter
        // and left the bar drawn black until the glass had sampled the page behind it again.
        val barShown = currentRoute in bottomNavDestinations
        // While hidden the bar keeps pointing at the last tab, so its selection marker does not wander off and
        // slide back in when the tab page returns.
        var lastTabRoute by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(currentRoute) }
        if (barShown && lastTabRoute != currentRoute) lastTabRoute = currentRoute
        val barAlpha by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (barShown) 1f else 0f,
            animationSpec = tween(durationMillis = 150),
            label = "navBarAlpha",
        )
        if (!tabletMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .graphicsLayer {
                        alpha = barAlpha
                        translationY = barHide.value * com.ansu.anime.ui.components.NavBarHideDistance.toPx()
                    }
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        layout(placeable.width, placeable.height) {
                            if (barAlpha > 0.01f || barShown) placeable.place(0, 0)
                        }
                    },
            ) {
                AppBottomBar(
                    navController = navController,
                    currentRoute = if (barShown) currentRoute else lastTabRoute,
                    backdrop = backdrop,
                    showPicker = animePicker,
                )
            }
        }
        // Tablet mode: the side rail replaces the bottom bar on the same four tab screens.
        if (tabletMode) {
            AnimatedVisibility(
                visible = currentRoute in bottomNavDestinations,
                enter = fadeIn(animationSpec = tween(durationMillis = 150)),
                exit = fadeOut(animationSpec = tween(durationMillis = 150)),
                modifier = Modifier.align(if (railRight) Alignment.CenterEnd else Alignment.CenterStart),
            ) {
                TabletNavRail(navController = navController, currentRoute = currentRoute, pageFocus = pageFocus)
            }
        }
    }
    }
    }
}

/**
 * The page directly under [entryId]. Not `previousBackStackEntry`: that is relative to the top of the stack, and
 * during a predictive back from the player this page composes while the player is still on top, so it named itself.
 */
private fun entryIdUnder(navController: androidx.navigation.NavController, entryId: String): String? =
    navController.currentBackStack.value
        .takeWhile { it.id != entryId }
        .lastOrNull { it.destination !is androidx.navigation.NavGraph }
        ?.id
