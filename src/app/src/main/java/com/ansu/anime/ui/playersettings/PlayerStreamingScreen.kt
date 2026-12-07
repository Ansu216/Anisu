@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.playersettings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.ansu.anime.ui.components.BouncyIconButton
import androidx.compose.foundation.layout.Arrangement
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineStart
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.withoutTop
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.PlayerPrefs
import com.ansu.anime.di.AppContainer
import androidx.compose.foundation.clickable
import com.ansu.anime.ui.components.GlassContentRow
import com.ansu.anime.ui.components.GlassModalBottomSheet
import com.ansu.anime.ui.components.GlassRowValue
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.GlassGroupLabel
import com.ansu.anime.ui.components.GlassRow
import com.ansu.anime.ui.components.GlassSliderRow
import com.ansu.anime.ui.components.GlassToggleRow
import com.ansu.anime.ui.theme.AnsuColors
import com.ansu.anime.extension.BUILT_IN_SOURCE_ID

@Composable
fun PlayerStreamingScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.playerPrefs
    // Chips are Anisu black glass too: a tinted accent when chosen, the dark page when not.
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = AnsuColors.BackgroundElevated,
        labelColor = AnsuColors.TextSecondary,
        selectedContainerColor = AnsuColors.AccentSoft,
        selectedLabelColor = AnsuColors.Accent,
    )
    val doubleTap by prefs.doubleTapSeek.collectAsStateWithLifecycle()
    val swipeSeek by prefs.swipeSeek.collectAsStateWithLifecycle()
    val holdSpeed by prefs.holdSpeed.collectAsStateWithLifecycle()
    val incognito by prefs.incognito.collectAsStateWithLifecycle()
    val brightness by prefs.brightnessGesture.collectAsStateWithLifecycle()
    val volume by prefs.volumeGesture.collectAsStateWithLifecycle()
    val pip by prefs.pipEnabled.collectAsStateWithLifecycle()
    val autoSourcePick by prefs.autoSourcePick.collectAsStateWithLifecycle()
    val preferredQuality by prefs.preferredQuality.collectAsStateWithLifecycle()
    val preferredLanguage by prefs.preferredLanguage.collectAsStateWithLifecycle()
    val raceSources by prefs.raceSources.collectAsStateWithLifecycle()
    val downloadWifiOnly by prefs.downloadWifiOnly.collectAsStateWithLifecycle()
    val downloadParallel by prefs.downloadParallel.collectAsStateWithLifecycle()
    val downloadQuality by prefs.downloadQuality.collectAsStateWithLifecycle()

    // The page scrolls; the source list asks it to scroll further while a row is dragged to its edge.
    val scrollState = rememberScrollState()
    val autoScroll = remember { DragAutoScroll() }

    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text("Playback") },
                navigationIcon = {
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding.withoutTop())
                .backdropSource(topBackdrop)
                .onGloballyPositioned { autoScroll.viewport = it }
                .verticalScroll(scrollState)
                .padding(top = padding.calculateTopPadding())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            // Every block below is the same shape: the heading outside, a box, and a line between its rows.
            GlassGroupLabel("Gestures")
            GlassGroup {
                GlassToggleRow(
                    title = "Double Tap To Seek",
                    description = "Left side rewinds, right side forwards",
                    checked = doubleTap,
                    onCheckedChange = prefs::setDoubleTapSeek,
                    showDivider = false,
                )
                GlassToggleRow(
                    title = "Swipe To Seek",
                    description = "Swipe right across the video to go ahead, left to go back",
                    checked = swipeSeek,
                    onCheckedChange = prefs::setSwipeSeek,
                )
                GlassToggleRow(
                    title = "Hold To Speed",
                    description = "Press and hold the video to play at 2x, release to go back to normal",
                    checked = holdSpeed,
                    onCheckedChange = prefs::setHoldSpeed,
                )
                GlassToggleRow(
                    title = "Swipe Controls",
                    description = "Swipe left half for brightness, right half for volume",
                    checked = brightness && volume,
                    onCheckedChange = { on ->
                        prefs.setBrightnessGesture(on)
                        prefs.setVolumeGesture(on)
                    },
                )
            }

            GlassGroupLabel("Privacy")
            GlassGroup {
                GlassToggleRow(
                    title = "Incognito Mode",
                    description = "What you watch is not saved or synced: no Continue Watching, no AniList progress, no local list entry",
                    checked = incognito,
                    onCheckedChange = prefs::setIncognito,
                    showDivider = false,
                )
            }

            GlassGroupLabel("Preferred stream")
            GlassGroup {
                GlassToggleRow(
                    title = "Auto Source",
                    description = "Skip the source list when you tap an episode and start playing on its own, using the quality, language and source priority below",
                    checked = autoSourcePick,
                    onCheckedChange = { prefs.setAutoSourcePick(it) },
                )
                GlassToggleRow(
                    title = "Faster Start",
                    description = "When a stream is picked for you, the best few sources are opened at once and whichever answers first plays. Slower or broken ones are dropped",
                    checked = raceSources,
                    onCheckedChange = prefs::setRaceSources,
                )
                GlassContentRow(
                    title = "Preferred Quality",
                    description = "Playback starts on the closest stream to this resolution. Any starts the first stream that answers, in your language, so it begins sooner",
                ) {
                    // FlowRow, and labels that never wrap: five chips in one Row squeezed "360p" into a narrow
                    // column that broke it into "3 / 6 / 0p". When they do not all fit, the last one drops to a new line.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        PlayerPrefs.QUALITY_OPTIONS.forEach { height ->
                            FilterChip(
                                selected = preferredQuality == height,
                                onClick = { prefs.setPreferredQuality(height) },
                                colors = chipColors,
                                label = { Text(if (height == PlayerPrefs.QUALITY_ANY) "Any" else "${height}p", maxLines = 1, softWrap = false) },
                            )
                        }
                    }
                }
                GlassContentRow(
                    title = "Preferred Language",
                    description = "Sub or dub. Falls back to the other when a show has no match",
                    showDivider = false,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(PlayerPrefs.LANGUAGE_SUB to "Sub", PlayerPrefs.LANGUAGE_DUB to "Dub").forEach { (value, label) ->
                            FilterChip(
                                selected = preferredLanguage == value,
                                onClick = { prefs.setPreferredLanguage(value) },
                                colors = chipColors,
                                label = { Text(label, maxLines = 1, softWrap = false) },
                            )
                        }
                    }
                }
            }

            GlassGroupLabel("Picture in picture")
            GlassGroup {
                GlassToggleRow(
                    title = "Picture In Picture",
                    description = "Keep playing in a floating window when you leave the app",
                    checked = pip,
                    onCheckedChange = prefs::setPipEnabled,
                    showDivider = false,
                )
            }

            GlassGroupLabel("Downloads")
            GlassGroup {
                GlassToggleRow(
                    title = "Wi-Fi Only",
                    description = "Downloads wait for Wi-Fi and never use mobile data",
                    checked = downloadWifiOnly,
                    onCheckedChange = prefs::setDownloadWifiOnly,
                )
                GlassContentRow(
                    title = "Downloads At Once",
                    description = "How many episodes download at the same time. Each one also fetches several parts of itself in parallel",
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PlayerPrefs.DOWNLOAD_PARALLEL_RANGE.forEach { count ->
                            FilterChip(
                                selected = downloadParallel == count,
                                onClick = { prefs.setDownloadParallel(count) },
                                colors = chipColors,
                                label = { Text("$count", maxLines = 1, softWrap = false) },
                            )
                        }
                    }
                }
                GlassContentRow(
                    title = "Download Quality",
                    description = "Ask lets you choose for every download. A lower quality is a smaller, faster download",
                    showDivider = false,
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        PlayerPrefs.DOWNLOAD_QUALITY_OPTIONS.forEach { option ->
                            FilterChip(
                                selected = downloadQuality == option,
                                onClick = { prefs.setDownloadQuality(option) },
                                colors = chipColors,
                                label = {
                                    Text(
                                        when (option) {
                                            PlayerPrefs.DOWNLOAD_QUALITY_ASK -> "Ask"
                                            PlayerPrefs.DOWNLOAD_QUALITY_SAME -> "Same as streaming"
                                            else -> "${option}p"
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            GlassGroupLabel("Source Priority")
            GlassGroup {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Hint(
                        "Drag to rank sources. The highest-ranked one with the episode plays first.",
                    )
                    SourcePriorityList(container, scrollState, autoScroll)
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AnsuColors.TextSecondary)
}

private data class RankedSource(val id: Long, val label: String, val enabled: Boolean)

/**
 * Where the scrolling page and the source list are on screen. Plain (non-state) fields: layout coordinates
 * change every frame while the page scrolls and must not recompose anything; they are read live by the
 * drag's auto-scroll loop.
 */
private class DragAutoScroll {
    var viewport: LayoutCoordinates? = null
    var list: LayoutCoordinates? = null
}

/** A dragged row within this distance of the page's top or bottom edge scrolls the page. */
private val AutoScrollEdge = 88.dp

/** Page scroll speed at the very edge, in dp per second; it ramps up from zero over [AutoScrollEdge]. */
private const val AutoScrollMaxDpPerSecond = 720f

private val RowHeight = 56.dp

/** Reorderable list of installed sources; the order is saved the moment a drag ends. */
@Composable
private fun SourcePriorityList(container: AppContainer, scrollState: ScrollState, autoScroll: DragAutoScroll) {
    val prefs = container.playerPrefs
    val extensions by container.extensionManager.extensions.collectAsStateWithLifecycle()
    val disabled by container.extensionManager.disabledSourceIds.collectAsStateWithLifecycle()
    val saved by prefs.sourcePriority.collectAsStateWithLifecycle()

    val installed = remember(extensions, disabled) {
        container.extensionManager.allSourcesIncludingDisabled()
            .filter { it.id != BUILT_IN_SOURCE_ID }
            .map { RankedSource(it.id, "${it.name} (${it.lang})", it.id !in disabled) }
    }
    if (installed.isEmpty()) {
        Hint("No sources installed yet. Install an extension and it will show up here.")
        return
    }

    // Ranked sources first in the saved order, then any the person has not ranked yet.
    val order = remember { mutableStateListOf<RankedSource>() }
    LaunchedEffect(installed, saved) {
        val byId = installed.associateBy { it.id }
        val next = saved.mapNotNull { byId[it] } + installed.filter { it.id !in saved }
        if (next != order.toList()) {
            order.clear()
            order.addAll(next)
        }
    }

    val density = LocalDensity.current
    val rowPx = with(density) { RowHeight.toPx() }
    var draggingId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    // Swaps the dragged row with its neighbour once it has moved over half a row, keeping the leftover offset.
    fun reorder(id: Long) {
        val current = order.indexOfFirst { it.id == id }
        if (current < 0) return
        val target = (current + (dragOffset / rowPx).roundToInt()).coerceIn(0, order.lastIndex)
        if (target != current) {
            val item = order.removeAt(current)
            order.add(target, item)
            dragOffset -= (target - current) * rowPx
        }
    }

    // Auto-scroll: while a row is held near the top or bottom edge of the page, the page scrolls under it, faster
    // the closer to the edge. The scrolled distance is added to the drag offset so the row stays under the finger,
    // and the order is re-checked every frame because a held finger sends no move events of its own.
    val edgePx = with(density) { AutoScrollEdge.toPx() }
    val maxSpeedPx = with(density) { AutoScrollMaxDpPerSecond.dp.toPx() }
    LaunchedEffect(draggingId) {
        val id = draggingId ?: return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val seconds = (now - last) / 1_000_000_000f
            last = now
            val viewport = autoScroll.viewport?.takeIf { it.isAttached }?.boundsInRoot() ?: continue
            val listTop = autoScroll.list?.takeIf { it.isAttached }?.positionInRoot()?.y ?: continue
            val index = order.indexOfFirst { it.id == id }
            if (index < 0) continue
            val centre = listTop + index * rowPx + dragOffset + rowPx / 2f
            val topLine = viewport.top + edgePx
            val bottomLine = viewport.bottom - edgePx
            // -1..0 near the top edge, 0..1 near the bottom edge, 0 in between.
            val push = when {
                centre < topLine -> -((topLine - centre) / edgePx).coerceIn(0f, 1f)
                centre > bottomLine -> ((centre - bottomLine) / edgePx).coerceIn(0f, 1f)
                else -> 0f
            }
            if (push != 0f) {
                val moved = scrollState.scrollBy(push * maxSpeedPx * seconds)
                if (moved != 0f) {
                    dragOffset += moved
                    reorder(id)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth().onGloballyPositioned { autoScroll.list = it }) {
        order.forEachIndexed { index, source ->
            // Keyed by id so a row keeps its composition (and its running drag gesture) when it changes
            // position; without the key the gesture restarted on every swap, which made dragging stutter.
            key(source.id) {
                val dragging = draggingId == source.id
                val rowScope = rememberCoroutineScope()
                // Slides a row from its old slot to its new one whenever the order changes under it.
                val slide = remember { Animatable(0f) }
                var lastIndex by remember { mutableIntStateOf(index) }
                LaunchedEffect(index) {
                    if (lastIndex != index) {
                        if (!dragging) {
                            slide.snapTo((lastIndex - index) * rowPx)
                            slide.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 600f))
                        }
                        lastIndex = index
                    }
                }
                val release: (Boolean) -> Unit = { save ->
                    val residual = dragOffset
                    // Hand the leftover finger offset to the slide so the row settles into its slot instead of jumping.
                    rowScope.launch(start = CoroutineStart.UNDISPATCHED) {
                        slide.snapTo(residual)
                        draggingId = null
                        dragOffset = 0f
                        slide.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 600f))
                    }
                    if (save) prefs.setSourcePriority(order.map { it.id })
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RowHeight)
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer {
                            // Read only while drawing, so following the finger never recomposes the list.
                            translationY = if (dragging) dragOffset else slide.value
                            val lift = if (dragging) 1.02f else 1f
                            scaleX = lift
                            scaleY = lift
                            shadowElevation = if (dragging) 8.dp.toPx() else 0f
                            shape = RoundedCornerShape(12.dp)
                            clip = false
                        }
                        .background(if (dragging) AnsuColors.AccentSoft else Color.Transparent, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        color = AnsuColors.TextTertiary,
                        modifier = Modifier.width(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(source.label, style = MaterialTheme.typography.titleSmall, color = AnsuColors.TextPrimary, maxLines = 1)
                        if (!source.enabled) {
                            Text("Switched off in Extensions", style = MaterialTheme.typography.labelSmall, color = AnsuColors.TextTertiary)
                        }
                    }
                    Icon(
                        Icons.Filled.DragHandle,
                        contentDescription = "Drag to reorder ${source.label}",
                        tint = AnsuColors.TextSecondary,
                        modifier = Modifier
                            .size(40.dp)
                            .padding(8.dp)
                            .pointerInput(source.id) {
                                detectDragGestures(
                                    onDragStart = { draggingId = source.id; dragOffset = 0f },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount.y
                                        reorder(source.id)
                                    },
                                    onDragEnd = { release(true) },
                                    onDragCancel = { release(false) },
                                )
                            },
                    )
                }
            }
        }
        if (saved.isNotEmpty()) {
            TextButton(onClick = { prefs.setSourcePriority(emptyList()) }) { Text("Reset order") }
        }
    }
}
