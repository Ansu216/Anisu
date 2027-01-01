package com.ansu.anime.ui.components

import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import com.ansu.anime.ui.tv.isTv
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ansu.anime.AnsuApp
import com.ansu.anime.R
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.navigation.TAB_TRANSITION_MILLIS
import com.ansu.anime.ui.navigation.bottomNavDestinations
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private data class RailItem(
    val route: String,
    @androidx.annotation.StringRes val label: Int,
    val icon: ImageVector,
    val outlined: ImageVector,
    val motion: IconMotion,
)

private val railItems = listOf(
    RailItem(Dest.HOME, com.ansu.anime.R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, IconMotion.Hop),
    RailItem(Dest.SEARCH, com.ansu.anime.R.string.nav_search, Icons.Filled.Search, Icons.Outlined.Search, IconMotion.Tilt),
    RailItem(Dest.SCHEDULE, com.ansu.anime.R.string.nav_schedule, Icons.Filled.Today, Icons.Outlined.Today, IconMotion.Flip),
    RailItem(Dest.NEWS, com.ansu.anime.R.string.nav_news, Icons.AutoMirrored.Filled.Article, Icons.AutoMirrored.Outlined.Article, IconMotion.Shake),
    RailItem(Dest.MY_SPACE, com.ansu.anime.R.string.nav_my_space, Icons.Filled.Person, Icons.Outlined.Person, IconMotion.Sway),
)

/** A release faster than this (towards the edge the rail sits on) switches sides even from a short drag. */
private val SWITCH_VELOCITY = 600.dp

/** A drag past this share of the rail's width switches sides even when it is let go slowly. */
private const val SWITCH_DRAG_FRACTION = 0.4f

/**
 * Tablet mode's navigation: a slim rail down one edge (app logo on top, the tabs in a rounded pill, Settings at the
 * bottom) in place of the floating bottom bar, which stays untouched for phones. Tabs move one at a time, the same
 * way the bar does: a tap only queues the tab, and the next move waits until the previous one has finished.
 *
 * Flinging the rail towards the edge it sits on sends it to the other side. It follows the finger while dragged;
 * once it is let go past the middle (or flicked fast) it leaves through that edge while the screen stretches after
 * it, then comes in from the opposite edge and pushes the screen along as it settles. The side is saved, and the
 * layout mirrors with it. A short or slow drag springs back.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun TabletNavRail(
    navController: NavHostController,
    currentRoute: String?,
    modifier: Modifier = Modifier,
    /** TV: the page beside the rail, where the remote goes when the rail is closed. */
    pageFocus: androidx.compose.ui.focus.FocusRequester? = null,
) {
    val pendingRoute = remember { mutableStateOf<String?>(null) }
    LaunchedEffect(navController) {
        snapshotFlow { pendingRoute.value }
            .filterNotNull()
            .collect { route ->
                pendingRoute.value = null
                if (route != navController.currentBackStackEntry?.destination?.route) {
                    navController.navigate(route) {
                        popUpTo(Dest.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                    withTimeoutOrNull(5000L) {
                        navController.visibleEntries.first { entries ->
                            entries.count { it.destination.route in bottomNavDestinations } <= 1
                        }
                    }
                }
                delay(TAB_TRANSITION_MILLIS.toLong())
            }
    }

    val context = LocalContext.current
    val appearancePrefs = remember { (context.applicationContext as AnsuApp).container.appearancePrefs }
    val right = LocalTabletRailRight.current
    val rightNow by rememberUpdatedState(right)
    val density = LocalDensity.current
    val railPx = with(density) { TabletRailWidth.toPx() }
    val switchVelocityPx = with(density) { SWITCH_VELOCITY.toPx() }
    val haptics = rememberSoftHaptics()
    val scope = rememberCoroutineScope()
    val motion = TabletRailMotion.exit
    // +1 when "off screen" is to the right of the rail, -1 when it is to the left.
    val outwardSign = if (right) 1f else -1f
    var switching by remember { mutableStateOf(false) }

    // A fresh rail always starts on screen (an earlier switch may have been cut short by leaving the tab screens).
    LaunchedEffect(Unit) { motion.snapTo(0f) }

    fun switchSides() {
        switching = true
        scope.launch {
            val target = !rightNow
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            // 1. Out through the edge it sits on; the screen stretches into the room it leaves.
            motion.animateTo(1f, tween(durationMillis = 230, easing = FastOutLinearInEasing))
            // 2. Change sides while it is out of sight, and wait until the screens have laid out on the new side.
            appearancePrefs.setTabletRailRight(target)
            withTimeoutOrNull(600L) { snapshotFlow { rightNow }.first { it == target } }
            withFrameNanos { }
            // 3. In from the opposite edge, pushing the screen along; a small settle at the end.
            motion.animateTo(0f, spring(dampingRatio = 1f, stiffness = Spring.StiffnessLow))
            switching = false
        }
    }

    val dragState = rememberDraggableState { delta ->
        if (!switching) {
            // Only towards the edge the rail sits on; dragging the other way does nothing.
            val next = (motion.value + delta * outwardSign / railPx).coerceIn(0f, 1f)
            scope.launch(start = CoroutineStart.UNDISPATCHED) { motion.snapTo(next) }
        }
    }

    // TV: the rail opens to show labels while the remote is inside it, floating over the page.
    val tv = remember { context.isTv() }
    var expanded by remember { mutableStateOf(false) }
    val railWidth by animateDpAsState(
        targetValue = if (expanded) 260.dp else TabletRailWidth,
        animationSpec = spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow),
        label = "railWidth",
    )
    val page = AnsuColors.Background
    // Solid at the screen edge, melting into the page, like the header's fade.
    val fade = arrayOf(
        0f to page.copy(alpha = 0.95f),
        0.45f to page.copy(alpha = 0.80f),
        0.75f to page.copy(alpha = 0.40f),
        1f to page.copy(alpha = 0f),
    )

    // TV: the key pointing back at the page (Right, or Left with the rail on the right) closes the rail.
    val closeKey = if (right) android.view.KeyEvent.KEYCODE_DPAD_LEFT else android.view.KeyEvent.KEYCODE_DPAD_RIGHT
    val towardsRail = if (right) androidx.compose.ui.focus.FocusDirection.Right else androidx.compose.ui.focus.FocusDirection.Left

    Column(
        modifier = modifier
            .onPreviewKeyEvent { event ->
                if (!tv || event.nativeKeyEvent.keyCode != closeKey) return@onPreviewKeyEvent false
                if (event.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN) {
                    // Straight to the page. Clearing focus instead let Android hand it back to the rail.
                    runCatching { pageFocus?.requestFocus() }
                }
                true
            }
            .fillMaxHeight()
            .width(railWidth)
            .onFocusChanged { expanded = tv && it.hasFocus }
            // Only a press towards the rail may open it, never focus falling back when a page changes.
            .then(
                if (tv) {
                    Modifier
                        .focusProperties {
                            enter = { if (it == towardsRail) androidx.compose.ui.focus.FocusRequester.Default else androidx.compose.ui.focus.FocusRequester.Cancel }
                        }
                        .focusGroup()
                } else {
                    Modifier
                },
            )
            // The drag sits outside the moving layer: a drag on a node that moves with the finger would stutter.
            .draggable(
                state = dragState,
                orientation = Orientation.Horizontal,
                enabled = !tv,
                onDragStopped = { velocity ->
                    if (!switching) {
                        val outward = velocity * outwardSign
                        if (motion.value > SWITCH_DRAG_FRACTION || outward > switchVelocityPx) {
                            switchSides()
                        } else {
                            scope.launch {
                                motion.animateTo(0f, spring(dampingRatio = 1f, stiffness = Spring.StiffnessMedium))
                            }
                        }
                    }
                },
            )
            .graphicsLayer { translationX = outwardSign * railPx * motion.value }
            .background(
                Brush.horizontalGradient(
                    colorStops = if (right) fade.map { (1f - it.first) to it.second }.reversed().toTypedArray() else fade,
                ),
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 16.dp),
        // Keeps the icons in the same spot near the screen edge while the rail widens.
        horizontalAlignment = if (right) Alignment.End else Alignment.Start,
    ) {
        // App logo on top, in its own rounded box.
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, AnsuColors.StrokeGlass, RoundedCornerShape(14.dp))
                .background(AnsuColors.BackgroundElevated),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = "Anisu",
                modifier = Modifier.size(44.dp),
            )
        }

        val snowy = christmasFxOn("tabbar")

        // The tabs, in one rounded pill; the open one is filled.
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .border(1.dp, AnsuColors.StrokeGlass, RoundedCornerShape(28.dp))
                    .background(AnsuColors.BackgroundElevated.copy(alpha = 0.6f))
                    .let { if (snowy && !tv) it.navBarIcicles(1f) else it }
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                railItems.forEachIndexed { index, item ->
                    RailButton(
                        // There is no Christmas sketch for News, and My Space is the fourth sketch.
                        christmasIndex = if (!snowy || item.route == Dest.NEWS) null else if (item.route == Dest.MY_SPACE) 3 else index,
                        icon = item.icon,
                        outlined = item.outlined,
                        motion = item.motion,
                        label = androidx.compose.ui.res.stringResource(item.label),
                        selected = currentRoute == item.route,
                        expanded = expanded,
                        onClick = { pendingRoute.value = item.route },
                    )
                }
            }
        }

        // Settings at the bottom.
        RailButton(
            modifier = Modifier.padding(horizontal = 20.dp),
            expanded = expanded,
            icon = Icons.Filled.Settings,
            outlined = Icons.Outlined.Settings,
            motion = IconMotion.Spin,
            label = androidx.compose.ui.res.stringResource(com.ansu.anime.R.string.settings),
            selected = false,
            onClick = { navController.navigate(Dest.SETTINGS) { launchSingleTop = true } },
        )
    }
}

@Composable
private fun RailButton(
    icon: ImageVector,
    outlined: ImageVector,
    motion: IconMotion,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    christmasIndex: Int? = null,
    expanded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusIndication = if (remember { context.isTv() }) LocalIndication.current else null
    val tapMotion = rememberIconMotion(motion)
    val tapScope = rememberCoroutineScope()
    val container by animateColorAsState(
        targetValue = if (selected) AnsuColors.Accent else androidx.compose.ui.graphics.Color.Transparent,
        label = "railSelected",
    )
    val tint = if (selected) AnsuColors.OnAccent else AnsuColors.TextSecondary
    Row(
        modifier = modifier
            .height(48.dp)
            .widthIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(container)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = focusIndication,
                role = Role.Tab,
                onClick = {
                    // Settings (never "selected") plays its turn on tap; the tabs play theirs on becoming selected.
                    if (motion == IconMotion.Spin) tapScope.launch { tapMotion.play() }
                    onClick()
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        if (christmasIndex != null) {
            ChristmasNavIcon(christmasIndex, tint, label, Modifier.size(28.dp).iconMotion(tapMotion))
        } else DynamicNavIcon(
            filled = icon,
            outlined = outlined,
            contentDescription = label,
            selected = selected,
            motion = motion,
            tint = tint,
            modifier = Modifier.size(24.dp).iconMotion(tapMotion),
        )
            }
        // On TV the labels unfold one after another.
        val wait = if (focusIndication != null) motion.ordinal * 45 else 0
        AnimatedVisibility(
            visible = expanded,
            enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220, wait)) +
                androidx.compose.animation.expandHorizontally(androidx.compose.animation.core.tween(220, wait)),
        ) {
            Text(
                text = label,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.width(148.dp).padding(start = 6.dp),
            )
        }
    }
}
