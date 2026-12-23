package com.ansu.anime.ui.myspace

import com.ansu.anime.ui.components.ListSkeleton
import com.ansu.anime.ui.components.ChristmasProgress
import com.ansu.anime.ui.components.christmasCard
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import com.ansu.anime.anilist.AniListMedia
import com.ansu.anime.R
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.data.repository.ListStatus
import com.ansu.anime.data.repository.toSAnime
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.shapedClickable
import com.ansu.anime.ui.components.pressBounce
import com.ansu.anime.ui.components.AppBottomBarReserve
import com.ansu.anime.ui.components.BackdropState
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.components.PosterOriginHandle
import com.ansu.anime.ui.components.posterTransitionAnchor
import com.ansu.anime.ui.components.posterTransitionTrigger
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors

private enum class ListTab(val label: String) {
    Liked("Favourites"),
    Watching("Watching"),
    Planning("Planning"),
    Dropped("Dropped"),
    Completed("Completed"),
    Paused("Paused"),
    Repeating("Repeating"),
}

/**
 * The lists My Space showed last time, kept in memory. The tab is rebuilt every time it is opened, so without this
 * it opened empty behind its fade-in and the lists popped in a moment later; now it opens with what it had and
 * refreshes quietly. [owner] is the signed-in viewer's id, so a different account never sees the previous one's lists.
 */
private object MySpaceCache {
    var owner: Any? = null
    var liked: List<AniListMedia> = emptyList()
    var watching: List<AniListMedia> = emptyList()
    var planning: List<AniListMedia> = emptyList()
    var completed: List<AniListMedia> = emptyList()
    var paused: List<AniListMedia> = emptyList()
    var dropped: List<AniListMedia> = emptyList()
    var repeating: List<AniListMedia> = emptyList()
}

@Composable
fun MySpaceScreen(
    container: AppContainer,
    navController: NavHostController,
    onAnimeSelected: (SAnime) -> Unit,
    backdrop: BackdropState,
) {
    val viewer by container.aniListRepository.viewer.collectAsStateWithLifecycle()
    val isLoggedIn by container.aniListRepository.isLoggedIn.collectAsStateWithLifecycle()
    val titleLanguage by container.appearancePrefs.titleLanguage.collectAsStateWithLifecycle()

    val savedTab by container.appearancePrefs.mySpaceTab.collectAsStateWithLifecycle()
    val selected = ListTab.entries.firstOrNull { it.name == savedTab } ?: ListTab.Watching
    // Opens with the lists from last time when they belong to this account (see MySpaceCache).
    val cacheHit = remember { isLoggedIn && viewer?.id != null && MySpaceCache.owner == viewer?.id }
    var liked by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.liked else emptyList()) }
    var watching by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.watching else emptyList()) }
    var planning by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.planning else emptyList()) }
    var completed by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.completed else emptyList()) }
    var paused by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.paused else emptyList()) }
    var dropped by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.dropped else emptyList()) }
    var repeating by remember { mutableStateOf<List<AniListMedia>>(if (cacheHit) MySpaceCache.repeating else emptyList()) }
    // Starts true when signed in and there is nothing to show yet, so the first frame shows the spinner instead of a
    // flash of "Nothing in ... yet".
    var isLoading by remember { mutableStateOf(isLoggedIn && !cacheHit) }
    var isSyncing by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Signed out: the lists are the ones saved on this device, kept live.
    val localLiked by container.localListRepository.favourites.collectAsStateWithLifecycle(initialValue = emptyList())
    val localWatching by remember { container.localListRepository.withStatus(ListStatus.CURRENT) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val localPlanning by remember { container.localListRepository.withStatus(ListStatus.PLANNING) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val localCompleted by remember { container.localListRepository.withStatus(ListStatus.COMPLETED) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val localPaused by remember { container.localListRepository.withStatus(ListStatus.PAUSED) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val localDropped by remember { container.localListRepository.withStatus(ListStatus.DROPPED) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val localRepeating by remember { container.localListRepository.withStatus(ListStatus.REPEATING) }.collectAsStateWithLifecycle(initialValue = emptyList())

    // viewer is loaded asynchronously by the repository, so key on it as well as login state.
    LaunchedEffect(isLoggedIn, viewer?.id, reloadKey, titleLanguage) {
        if (isLoggedIn && viewer != null) {
            // Only show the spinner when there is nothing on screen yet; otherwise refresh behind what is shown.
            if (MySpaceCache.owner != viewer?.id) isLoading = true
            // The seven lists are asked for together, not one after another.
            kotlinx.coroutines.coroutineScope {
                val likedJob = async { container.aniListRepository.getLiked() }
                val watchingJob = async { container.aniListRepository.getCurrentlyWatching().map { it.media.copy(progress = it.progress) } }
                val planningJob = async { container.aniListRepository.getPlanning().map { it.media.copy(progress = it.progress) } }
                val completedJob = async { container.aniListRepository.getCompleted().map { it.media.copy(progress = it.progress) } }
                val pausedJob = async { container.aniListRepository.getPaused().map { it.media.copy(progress = it.progress) } }
                val droppedJob = async { container.aniListRepository.getDropped().map { it.media.copy(progress = it.progress) } }
                val repeatingJob = async { container.aniListRepository.getRepeating().map { it.media.copy(progress = it.progress) } }
                liked = likedJob.await()
                watching = watchingJob.await()
                planning = planningJob.await()
                completed = completedJob.await()
                paused = pausedJob.await()
                dropped = droppedJob.await()
                repeating = repeatingJob.await()
            }
            MySpaceCache.owner = viewer?.id
            MySpaceCache.liked = liked; MySpaceCache.watching = watching; MySpaceCache.planning = planning
            MySpaceCache.completed = completed; MySpaceCache.paused = paused; MySpaceCache.dropped = dropped
            MySpaceCache.repeating = repeating
            isLoading = false
        } else {
            MySpaceCache.owner = null
            liked = emptyList(); watching = emptyList(); planning = emptyList(); completed = emptyList()
            paused = emptyList(); dropped = emptyList(); repeating = emptyList()
            isLoading = false
        }
    }

    // The Liked list comes without list progress, so borrow it from whichever list the show also sits in.
    val progressById = remember(watching, planning, completed, paused, dropped, repeating) {
        (watching + planning + completed + paused + dropped + repeating).associate { it.id to it.progress }
    }
    val planList = if (isLoggedIn) planning else localPlanning
    val latestPlan by androidx.compose.runtime.rememberUpdatedState(planList)
    val latestOpen by androidx.compose.runtime.rememberUpdatedState(onAnimeSelected)
    val shakeContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(planList.size) {
        com.ansu.anime.ui.components.EasterEggs.onPlanningSize(shakeContext, planList.size)
    }
    // Shake the phone to open a random title from Planning.
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        val sensors = shakeContext.getSystemService(android.content.Context.SENSOR_SERVICE) as android.hardware.SensorManager
        var last = 0L
        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent) {
                val (x, y, z) = event.values
                val now = android.os.SystemClock.elapsedRealtime()
                if (y < -8.5f && now - last > 3000L) {
                    last = now
                    com.ansu.anime.ui.components.EasterEggs.events.tryEmit(com.ansu.anime.ui.components.Egg.DIZZY)
                }
                if (x * x + y * y + z * z > 600f && now - last > 3000L) {
                    latestPlan.randomOrNull()?.let {
                        last = now
                        latestOpen(it.toSAnime())
                    }
                }
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) = Unit
        }
        sensors.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER)?.let {
            sensors.registerListener(listener, it, android.hardware.SensorManager.SENSOR_DELAY_UI)
        }
        onPauseOrDispose { sensors.unregisterListener(listener) }
    }
    val shown = when (selected) {
        ListTab.Liked -> if (isLoggedIn) liked.map { it.copy(progress = progressById[it.id] ?: 0) } else localLiked
        ListTab.Watching -> if (isLoggedIn) watching else localWatching
        ListTab.Planning -> if (isLoggedIn) planning else localPlanning
        ListTab.Completed -> if (isLoggedIn) completed else localCompleted
        ListTab.Paused -> if (isLoggedIn) paused else localPaused
        ListTab.Dropped -> if (isLoggedIn) dropped else localDropped
        ListTab.Repeating -> if (isLoggedIn) repeating else localRepeating
    }

    val onSync: () -> Unit = {
        if (!isSyncing) {
            isSyncing = true
            scope.launch {
                val result = container.librarySyncRepository.syncToAniList()
                isSyncing = false
                val message = when {
                    result == null -> "Sign in to AniList to sync"
                    result.checked == 0 -> "Nothing saved on this device to sync"
                    result.failed > 0 -> "Synced ${result.changed} item(s), ${result.failed} failed"
                    result.changed == 0 -> "Already up to date with AniList"
                    else -> "Synced ${result.changed} item(s) to AniList"
                }
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                if (result != null && result.changed > 0) reloadKey++
            }
        }
    }
    val header: @Composable () -> Unit = {
        MySpaceHeader(
            name = viewer?.name,
            avatarUrl = viewer?.avatarUrl,
            bannerUrl = viewer?.bannerUrl,
            isLoggedIn = isLoggedIn,
            isSyncing = isSyncing,
            selected = selected,
            onConnect = { navController.navigate(Dest.ANILIST_LOGIN) },
            onSettings = { navController.navigate(Dest.SETTINGS) },
            onDownloads = { navController.navigate(Dest.DOWNLOADS) },
            onSync = onSync,
            onTab = { container.appearancePrefs.setMySpaceTab(it.name) },
        )
    }
    val loadingNow = isLoggedIn && isLoading
    val tablet = com.ansu.anime.ui.components.LocalTabletMode.current
    val listColumns = if (com.ansu.anime.ui.components.isTabletPortrait()) 2 else 3

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        bottomBar = { AppBottomBarReserve() },
    ) { padding ->
        val bottom = 4.dp + padding.calculateBottomPadding()
        // The whole page is ONE scrolling list: the banner, shortcuts and tabs are its first item and scroll away
        // with the shows, instead of staying put and leaving the list a strip at the bottom of the screen.
        // The background sits inside the recorded layer: without it the layer is transparent wherever no card is
        // drawn, so the nav bar had nothing opaque to blur on this screen.
        if (tablet && !loadingNow && shown.isNotEmpty()) {
            // Tablet mode: the list cards sit in two columns instead of one stretched row each.
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(listColumns),
                modifier = Modifier.fillMaxSize().backdropSource(backdrop),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottom),
            ) {
                item(
                    span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) },
                    key = "header",
                    contentType = "header",
                ) { header() }
                gridItems(shown, key = { it.id }, contentType = { "media" }) { media ->
                    androidx.compose.foundation.layout.Column(Modifier.animateItem()) {
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            ListItemRow(media = media, onDetails = { onAnimeSelected(media.toSAnime()) })
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().backdropSource(backdrop),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = bottom),
            ) {
                item(key = "header", contentType = "header") { header() }
                when {
                    loadingNow -> item(key = "loading", contentType = "message") {
                        ListSkeleton(rows = 4)
                    }
                    shown.isEmpty() -> item(key = "empty", contentType = "message") {
                        CenteredMessage(
                            if (isLoggedIn) "Nothing in ${selected.label} yet."
                            else "Nothing in ${selected.label} yet. Open any anime and use the heart or bookmark button to save it on this device.",
                        )
                    }
                    else -> items(shown, key = { it.id }, contentType = { "media" }) { media ->
                        androidx.compose.foundation.layout.Column(Modifier.animateItem()) {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                ListItemRow(media = media, onDetails = { onAnimeSelected(media.toSAnime()) })
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Everything above the shows: the profile banner, the two shortcuts, the "My List" title with Sync, and the list tabs. */
@Composable
private fun MySpaceHeader(
    name: String?,
    avatarUrl: String?,
    bannerUrl: String?,
    isLoggedIn: Boolean,
    isSyncing: Boolean,
    selected: ListTab,
    onConnect: () -> Unit,
    onSettings: () -> Unit,
    onDownloads: () -> Unit,
    onSync: () -> Unit,
    onTab: (ListTab) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ProfileBanner(name = name, avatarUrl = avatarUrl, bannerUrl = bannerUrl, isLoggedIn = isLoggedIn, onConnect = onConnect)

        // The two shortcuts from the sketch: side by side on a landscape tablet, stacked otherwise.
        val sideBySide = com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()
        val shortcuts = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp)
        if (sideBySide) {
            Row(modifier = shortcuts, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.weight(1f)) { ShortcutBox(icon = Icons.Filled.Settings, label = "Settings", onClick = onSettings) }
                Box(Modifier.weight(1f)) { ShortcutBox(icon = Icons.Filled.Download, label = "Your downloads", onClick = onDownloads) }
            }
        } else {
            Column(modifier = shortcuts, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShortcutBox(icon = Icons.Filled.Settings, label = "Settings", onClick = onSettings)
                ShortcutBox(icon = Icons.Filled.Download, label = "Your downloads", onClick = onDownloads)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // "My [AniList logo] List", as in the sketch.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "My", style = MaterialTheme.typography.titleMedium, color = AnsuColors.TextPrimary)
                Image(
                    painter = painterResource(R.drawable.ic_anilist),
                    contentDescription = "AniList",
                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)),
                )
                Text(text = "List", style = MaterialTheme.typography.titleMedium, color = AnsuColors.TextPrimary)
            }
            // Only meaningful with an account: uploads what is saved on this device to AniList.
            if (isLoggedIn) {
                SyncButton(syncing = isSyncing, onClick = onSync)
            }
        }

        // Scrolls sideways instead of squeezing the chips, so a long label like "Completed" never wraps.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ListTab.entries.forEach { tab ->
                ListChip(text = tab.label, selected = tab == selected, onClick = { onTab(tab) })
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

/**
 * The profile strip at the top: the AniList banner of the account behind the picture and the name. An account
 * with no banner (or no account) gets a slowly colour-changing gradient instead, so the strip is never empty.
 */
@Composable
private fun ProfileBanner(name: String?, avatarUrl: String?, bannerUrl: String?, isLoggedIn: Boolean, onConnect: () -> Unit) {
    // The banner runs under the status bar (edge to edge), so it grows by the bar's height instead of leaving a black strip.
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier = Modifier.fillMaxWidth().height(150.dp + statusBarHeight)) {
        if (bannerUrl != null) {
            AsyncImage(model = bannerUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            ShiftingGradient(modifier = Modifier.fillMaxSize())
        }
        // Darkens the lower part so the name stays readable on any banner, and melts into the page below.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, AnsuColors.Background.copy(alpha = 0.55f), AnsuColors.Background)),
            ),
        )
        Row(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val eggContext = androidx.compose.ui.platform.LocalContext.current
            Box(
                modifier = Modifier.size(76.dp).clip(CircleShape).background(AnsuColors.SurfaceGlassBase)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { com.ansu.anime.ui.components.EasterEggs.onAvatarTap() }, onLongPress = {
                            android.widget.Toast.makeText(eggContext, com.ansu.anime.ui.components.EasterEggs.powerLevel(eggContext), android.widget.Toast.LENGTH_LONG).show()
                        })
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (avatarUrl != null) {
                    AsyncImage(model = avatarUrl, contentDescription = "Profile picture", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Filled.Person, contentDescription = "Profile", tint = AnsuColors.TextTertiary, modifier = Modifier.size(44.dp))
                }
            }
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    text = (name ?: "Guest") + if (com.ansu.anime.ui.components.EasterEggs.hasBadge(eggContext)) " 🏅" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = AnsuColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // AniList's public API does not expose the account email, so show connection state instead.
                Text(
                    text = if (isLoggedIn) "AniList connected" else "Saved on this device",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AnsuColors.TextSecondary,
                )
            }
            if (!isLoggedIn) {
                Button(
                    onClick = onConnect,
                    colors = ButtonDefaults.buttonColors(containerColor = AnsuColors.Accent, contentColor = AnsuColors.OnAccent),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.pressBounce(),
                ) { Text("Connect", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

/**
 * A soft two-colour gradient whose hue drifts all the way round the colour wheel every half minute.
 *
 * The animated hue is read inside the draw block, never while composing: reading it here used to rebuild this
 * composable on every frame of a 30-second loop - thousands of recompositions of the profile banner for a slow
 * colour drift. Drawing it costs a repaint instead, and nothing above it is touched.
 */
@Composable
private fun ShiftingGradient(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "bannerGradient")
    val hue = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 30_000, easing = LinearEasing), RepeatMode.Restart),
        label = "bannerHue",
    )
    Box(
        modifier = modifier.drawBehind {
            val h = hue.value
            drawRect(
                Brush.linearGradient(
                    listOf(
                        Color.hsv(h % 360f, 0.55f, 0.65f),
                        Color.hsv((h + 70f) % 360f, 0.60f, 0.55f),
                        Color.hsv((h + 140f) % 360f, 0.55f, 0.50f),
                    ),
                ),
            )
        },
    )
}

/** A full-width frosted box with an icon, a label and an arrow; a tap opens [label]'s screen. */
@Composable
private fun ShortcutBox(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    HeavyGlassCard(
        modifier = Modifier.fillMaxWidth().shapedClickable(RoundedCornerShape(16.dp), onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        tintAlpha = 0.4f,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(icon, contentDescription = null, tint = AnsuColors.TextPrimary, modifier = Modifier.size(22.dp))
            Text(label, color = AnsuColors.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = AnsuColors.TextTertiary)
        }
    }
}

/** Small frosted pill with a sync icon; shows a spinner while a sync is running. */
@Composable
private fun SyncButton(syncing: Boolean, onClick: () -> Unit) {
    HeavyGlassCard(modifier = Modifier.shapedClickable(RoundedCornerShape(20.dp), onClick = onClick), shape = RoundedCornerShape(20.dp), tintAlpha = 0.45f) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (syncing) {
                ChristmasProgress(color = AnsuColors.Accent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Icon(Icons.Filled.Sync, contentDescription = null, tint = AnsuColors.TextPrimary, modifier = Modifier.size(16.dp))
            }
            Text(if (syncing) "Syncing" else "Sync", color = AnsuColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

/** Pill chip: white fill when selected, frosted glass otherwise — same language as the hero buttons. */
@Composable
private fun ListChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    if (selected) {
        Box(
            modifier = Modifier.shapedClickable(shape, onClick = onClick).background(AnsuColors.AccentBrush).padding(horizontal = 18.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) { Text(text, color = AnsuColors.OnAccent, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
    } else {
        HeavyGlassCard(modifier = Modifier.shapedClickable(shape, onClick = onClick), shape = shape, tintAlpha = 0.45f) {
            Text(
                text,
                color = AnsuColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            )
        }
    }
}

@Composable
private fun ListItemRow(media: AniListMedia, onDetails: () -> Unit) {
    // A tap anywhere on the card opens the page out of its poster, not only a tap on the poster itself.
    val originHandle = remember { PosterOriginHandle() }
    HeavyGlassCard(
        modifier = Modifier.fillMaxWidth().posterTransitionTrigger(originHandle, media.posterUrl, 10.dp).shapedClickable(RoundedCornerShape(16.dp), bounce = false, onClick = onDetails),
        shape = RoundedCornerShape(16.dp),
        tintAlpha = 0.4f,
    ) {
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).christmasCard(16.dp)) {
        // The same dimmed banner as the Search list, sized by the row so it never changes the card's height.
        media.bannerUrl?.takeIf { it.isNotBlank() }?.let { banner ->
            AsyncImage(
                model = banner,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.22f,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier.matchParentSize().background(
                    Brush.horizontalGradient(
                        listOf(AnsuColors.BackgroundElevated, AnsuColors.BackgroundElevated.copy(alpha = 0.2f)),
                    ),
                ),
            )
        }
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = media.posterUrl,
                contentDescription = media.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(72.dp)
                    .height(104.dp)
                    .posterTransitionAnchor(originHandle)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AnsuColors.BackgroundElevated),
            )
            Column(
                modifier = Modifier.padding(start = 14.dp).weight(1f).heightIn(min = 104.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                    text = media.title,
                    color = AnsuColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                // Episodes, type and year, as in the Search list.
                val details = listOfNotNull(
                    media.episodes?.takeIf { it > 0 }?.let { if (it == 1) "1 episode" else "$it episodes" },
                    formatLabel(media.format),
                    media.year?.toString(),
                ).joinToString(" • ")
                if (details.isNotEmpty()) {
                    Text(details, color = AnsuColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp))
                }
              }
                WatchProgress(watched = media.progress, total = media.episodes, airedSoFar = media.airedEpisodes)
            }
        }
        }
    }
}

/** AniList's format enum as it is read: "TV_SHORT" is "TV Short", "MOVIE" is "Movie". */
private fun formatLabel(format: String?): String? = when (format) {
    null -> null
    "TV", "OVA", "ONA" -> format
    else -> format.split('_').joinToString(" ") { word ->
        if (word == "TV") word else word.lowercase().replaceFirstChar { it.uppercase() }
    }
}

/**
 * How far through the show the user is, as in the sketch: a play marker and a thin bar, "26/52" above the end of
 * the bar and the percentage under it.
 *
 * A show still airing with no announced total (One Piece) has no "52": its bar is measured against the episodes
 * aired so far ([airedSoFar]), the label stays "Ep N" and no percentage is shown. When even that is unknown the
 * bar is still drawn, as a dimmed full track, so every started title has one and the card keeps its shape.
 */
@Composable
private fun WatchProgress(watched: Int, total: Int?, airedSoFar: Int?) {
    val known = total?.takeIf { it > 0 }
    if (known == null && watched <= 0) return
    val denominator = known ?: airedSoFar?.takeIf { it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = if (known != null) "$watched/$known" else "Ep $watched",
            color = AnsuColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = AnsuColors.Accent, modifier = Modifier.size(14.dp))
            Box(modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape).background(AnsuColors.AccentSoft)) {
                if (denominator != null) {
                    val fraction = (watched.toFloat() / denominator).coerceIn(0f, 1f)
                    Box(modifier = Modifier.fillMaxWidth(fraction).height(4.dp).clip(CircleShape).background(AnsuColors.AccentBrush))
                } else {
                    Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(AnsuColors.Accent.copy(alpha = 0.35f)))
                }
            }
        }
        if (known != null) {
            Text(
                text = "${(watched.toFloat() / known * 100f).toInt().coerceIn(0, 100)}%",
                color = AnsuColors.TextTertiary,
                fontSize = 11.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CenteredMessage(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp), contentAlignment = Alignment.TopCenter) {
        Text(message, color = AnsuColors.TextSecondary, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
    }
}
