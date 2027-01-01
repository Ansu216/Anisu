@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.settings

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.ansu.anime.data.prefs.HomeLayoutPrefs
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.GlassGroup
import com.ansu.anime.ui.components.SettingsTitleStyle
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Where the scrolling page and the list are on screen; plain fields so layout changes never recompose. */
private class DragAutoScroll {
    var viewport: LayoutCoordinates? = null
    var list: LayoutCoordinates? = null
}

private val AutoScrollEdge = 88.dp
private const val AutoScrollMaxDpPerSecond = 720f
private val RowHeight = 56.dp

/**
 * Settings > Home layout: the home screen's sections in their current order. Drag a row by its handle to
 * move it (the page scrolls when a row is held near the top or bottom edge); the switch shows or hides it.
 * The order is saved the moment a drag ends and applies the next time Home is opened.
 */
@Composable
fun HomeLayoutScreen(container: AppContainer, navController: NavHostController) {
    val prefs = container.homeLayoutPrefs
    val saved by prefs.order.collectAsStateWithLifecycle()
    val hidden by prefs.hidden.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    val autoScroll = remember { DragAutoScroll() }

    val topBackdrop = rememberBackdropState()
    Scaffold(
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = { Text(tx(R.string.ui_set_6a3e87b9)) },
                navigationIcon = { if (!com.ansu.anime.ui.components.LocalHideBack.current)
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_set_0557fa92))
                    }
                },
                actions = {
                    val askReset = com.ansu.anime.ui.components.rememberResetConfirm(tx(R.string.ui_set_6694cc4c), tx(R.string.ui_set_68554e9e)) { prefs.reset() }
                    TextButton(onClick = askReset) { Text(tx(R.string.ui_set_526d688f)) }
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
            Text(
                text = tx(R.string.ui_set_3db3fef0),
                style = MaterialTheme.typography.bodyMedium,
                color = AnsuColors.TextSecondary,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 10.dp),
            )
            GlassGroup {
                Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    HomeSectionList(
                        saved = saved,
                        hidden = hidden,
                        onSetHidden = prefs::setHidden,
                        onSaveOrder = prefs::setOrder,
                        scrollState = scrollState,
                        autoScroll = autoScroll,
                    )
                }
            }
        }
    }
}

/** Reorderable list of home sections, built the same way as the Playback source priority list. */
@Composable
private fun HomeSectionList(
    saved: List<String>,
    hidden: Set<String>,
    onSetHidden: (String, Boolean) -> Unit,
    onSaveOrder: (List<String>) -> Unit,
    scrollState: ScrollState,
    autoScroll: DragAutoScroll,
) {
    val order = remember { mutableStateListOf<String>() }
    // Follows the saved order (also after Reset), but never while a row is being dragged.
    var draggingKey by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(saved) {
        if (draggingKey == null && order.toList() != saved) {
            order.clear()
            order.addAll(saved)
        }
    }

    val density = LocalDensity.current
    val rowPx = with(density) { RowHeight.toPx() }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    fun reorder(id: String) {
        val current = order.indexOf(id)
        if (current < 0) return
        val target = (current + (dragOffset / rowPx).roundToInt()).coerceIn(0, order.lastIndex)
        if (target != current) {
            val item = order.removeAt(current)
            order.add(target, item)
            dragOffset -= (target - current) * rowPx
        }
    }

    // Auto-scroll while a row is held near the top or bottom edge, faster the closer it is to the edge.
    val edgePx = with(density) { AutoScrollEdge.toPx() }
    val maxSpeedPx = with(density) { AutoScrollMaxDpPerSecond.dp.toPx() }
    LaunchedEffect(draggingKey) {
        val id = draggingKey ?: return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val seconds = (now - last) / 1_000_000_000f
            last = now
            val viewport = autoScroll.viewport?.takeIf { it.isAttached }?.boundsInRoot() ?: continue
            val listTop = autoScroll.list?.takeIf { it.isAttached }?.positionInRoot()?.y ?: continue
            val index = order.indexOf(id)
            if (index < 0) continue
            val centre = listTop + index * rowPx + dragOffset + rowPx / 2f
            val topLine = viewport.top + edgePx
            val bottomLine = viewport.bottom - edgePx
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
        order.forEachIndexed { index, sectionKey ->
            key(sectionKey) {
                val dragging = draggingKey == sectionKey
                val rowScope = rememberCoroutineScope()
                val slide = remember { Animatable(0f) }
                var lastIndex by remember { mutableIntStateOf(index) }
                LaunchedEffect(index) {
                    if (lastIndex != index) {
                        if (!dragging) {
                            slide.snapTo((lastIndex - index) * rowPx)
                            slide.animateTo(0f, spring(dampingRatio = 1f, stiffness = 600f))
                        }
                        lastIndex = index
                    }
                }
                val release: (Boolean) -> Unit = { commit ->
                    val residual = dragOffset
                    rowScope.launch(start = CoroutineStart.UNDISPATCHED) {
                        slide.snapTo(residual)
                        draggingKey = null
                        dragOffset = 0f
                        slide.animateTo(0f, spring(dampingRatio = 1f, stiffness = 600f))
                    }
                    if (commit) onSaveOrder(order.toList()) else {
                        order.clear()
                        order.addAll(saved)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(RowHeight)
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer {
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
                        com.ansu.anime.ui.components.decodingNumbers("${index + 1}"),
                        style = MaterialTheme.typography.titleSmall,
                        color = AnsuColors.TextTertiary,
                        modifier = Modifier.width(28.dp),
                    )
                    Text(
                        HomeLayoutPrefs.titleFor(sectionKey),
                        style = SettingsTitleStyle,
                        color = if (sectionKey in hidden) AnsuColors.TextTertiary else AnsuColors.TextPrimary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = sectionKey !in hidden,
                        onCheckedChange = { onSetHidden(sectionKey, !it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = AnsuColors.Accent),
                    )
                    if (com.ansu.anime.ui.tv.rememberIsTv()) {
                        // A remote can't drag, so TV gets move buttons.
                        TextButton(onClick = { order.add(index + (-1), order.removeAt(index)); onSaveOrder(order.toList()) }, enabled = index > 0) { Text("\u25B2") }
                        TextButton(onClick = { order.add(index + (1), order.removeAt(index)); onSaveOrder(order.toList()) }, enabled = index < order.lastIndex) { Text("\u25BC") }
                    } else {
                    Icon(
                        Icons.Filled.DragHandle,
                        contentDescription = tx(R.string.ui_set_14cdf4d8, HomeLayoutPrefs.titleFor(sectionKey)),
                        tint = AnsuColors.TextSecondary,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(40.dp)
                            .padding(8.dp)
                            .pointerInput(sectionKey) {
                                detectDragGestures(
                                    onDragStart = { draggingKey = sectionKey; dragOffset = 0f },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount.y
                                        reorder(sectionKey)
                                    },
                                    onDragEnd = { release(true) },
                                    onDragCancel = { release(false) },
                                )
                            },
                    )
                    }
                }
            }
        }
    }
}
