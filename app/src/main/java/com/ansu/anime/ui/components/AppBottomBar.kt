package com.ansu.anime.ui.components

import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Today
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.math.abs
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import com.ansu.anime.data.prefs.AppearancePrefs
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.roundToInt

private data class BarItem(
    val route: String,
    @androidx.annotation.StringRes val label: Int,
    val icon: ImageVector,
    val outlined: ImageVector,
    val motion: IconMotion,
)

private val barItems = listOf(
    BarItem(Dest.HOME, com.ansu.anime.R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, IconMotion.Hop),
    BarItem(Dest.SEARCH, com.ansu.anime.R.string.nav_search, Icons.Filled.Search, Icons.Outlined.Search, IconMotion.Tilt),
    BarItem(Dest.SCHEDULE, com.ansu.anime.R.string.nav_schedule, Icons.Filled.Today, Icons.Outlined.Today, IconMotion.Flip),
    BarItem(Dest.MY_SPACE, com.ansu.anime.R.string.nav_my_space, Icons.Filled.Person, Icons.Outlined.Person, IconMotion.Sway),
)

/**
 * Current nav bar roundness (0f square … 1f pill). Provided once in AnsuNavGraph
 * from [AppearancePrefs], so every screen's AppBottomBar picks up changes live
 * without each call site having to pass it in.
 */
val LocalNavBarRoundness = compositionLocalOf { AppearancePrefs.DEFAULT_NAV_ROUNDNESS }

/**
 * Current nav bar frostiness / opacity (0f clear … 1f fully opaque), provided next to
 * [LocalNavBarRoundness] so the real bar follows the setting live.
 */
val LocalNavBarFrostiness = compositionLocalOf { AppearancePrefs.DEFAULT_NAV_FROSTINESS }

/**
 * Whether the bar blurs the content scrolling behind it (the "Frosted blur" toggle in Appearance), provided next
 * to the other two so the real bar follows the setting live. Real blur needs Android 12+; below that the bar
 * keeps its plain frosted glass.
 */
val LocalNavBarBackdropBlur = compositionLocalOf { AppearancePrefs.DEFAULT_NAV_BACKDROP_BLUR }

/**
 * How far the navigation bar has slid away while the page is dragged up: 0 = shown, 1 = fully hidden. Anything that
 * floats with the bar (the Schedule / News pill) reads it so it goes down and comes back together with the bar.
 */
val LocalNavBarHide = compositionLocalOf<androidx.compose.runtime.State<Float>?> { null }

/** The distance the bar (and whatever floats with it) travels when hidden. */
val NavBarHideDistance = 220.dp

/** Maps frostiness/opacity 0..1 to the background tint opacity: 0.05 (nearly see-through) … 1.0 (solid). */
fun navBarTintAlpha(frostiness: Float): Float = 0.05f + frostiness.coerceIn(0f, 1f) * 0.95f

/** Maps roundness 0..1 to a corner radius that scales with the bar's own height (50% = full pill). */
fun navBarShape(roundness: Float): RoundedCornerShape =
    // Capped at 49%, never the full 50%: at exactly 50% the corner radius is half the bar's height, so the straight
    // part between the two caps has zero height. The GPU's rounded-rect drawing leaves a hairline seam through the
    // middle of such a perfect stadium (the thin white line seen on the bar and its pill at full roundness). 49% looks
    // the same but keeps a straight band for the caps to meet on.
    RoundedCornerShape(percent = (roundness.coerceIn(0f, 1f) * 50f).roundToInt().coerceAtMost(49))

/**
 * Corner radius of a selection pill of [width] x [height] at the given nav-bar [roundness]. It stops [clearancePx]
 * short of half the pill's short side, for the same reason as [navBarShape]: a radius of exactly half the height makes
 * a stadium with no straight band, and that is where the hairline seam appears. The nav pill, the Extensions pill and
 * the Schedule / News pill all use this, so none of them can reach that shape.
 */
internal fun pillCornerRadius(width: Float, height: Float, roundness: Float, clearancePx: Float): CornerRadius {
    val shortSide = minOf(width, height)
    val radius = (shortSide * roundness.coerceIn(0f, 1f) / 2f)
        .coerceAtMost(shortSide / 2f - clearancePx)
        .coerceAtLeast(0f)
    return CornerRadius(radius)
}

/** Frosted-glass bottom nav bar: a compact, icon-only floating pill. */
@Composable
fun AppBottomBar(
    navController: NavHostController,
    currentRoute: String?,
    backdrop: BackdropState? = null,
    modifier: Modifier = Modifier,
    showPicker: Boolean = false,
) {
    // One tab move at a time. A tab tapped while the previous move is still sliding only replaces this
    // pending destination, and it is applied the moment that slide ends: asking the NavHost for a second
    // tab move while the first one was still running is what left the earlier screen composed on top of
    // the new one - the "last tab gets stuck" the bar was reported for. `snapshotFlow` conflates, so a
    // burst of taps collapses to the tab that was really tapped last instead of playing every step.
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
                    // Hold the next move until the NavHost itself says this one is over: an entry stays in
                    // `visibleEntries` until its screen has really finished leaving, however late a slow screen
                    // (My Space while it loads) started animating. The old gate used timeouts, so a second tap
                    // could still land on a running move and leave the previous tab drawn over the new one.
                    kotlinx.coroutines.withTimeoutOrNull(5000L) {
                        navController.visibleEntries.first { entries ->
                            entries.count { it.destination.route in com.ansu.anime.ui.navigation.bottomNavDestinations } <= 1
                        }
                    }
                }
                delay(TAB_SETTLE_MILLIS)
            }
    }

    // The bar is drawn once, in the navigation shell, so it stays still during a tab change. It is a
    // floating card with no background behind it, so the screen content shows around it.
    Box(
        modifier = modifier
            .fillMaxWidth()
            // The app draws edge to edge and the bar sits flush against the window, so a custom
            // (non-Material) bar has to keep clear of the system navigation bar itself.
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Centred as a pair: as the picker dot grows in, the bar glides left to make room for it.
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            NavBarSurface(
                currentRoute = currentRoute,
                roundness = LocalNavBarRoundness.current,
                frostiness = LocalNavBarFrostiness.current,
                backdropBlur = LocalNavBarBackdropBlur.current,
                backdrop = backdrop,
                // Tapping only queues the tab; the single mover above performs the move and spaces them out.
                onItemClick = { route -> pendingRoute.value = route },
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = showPicker && currentRoute == Dest.SEARCH,
                enter = androidx.compose.animation.expandHorizontally(spring(dampingRatio = 0.75f, stiffness = 400f), expandFrom = Alignment.Start, clip = false) +
                    androidx.compose.animation.scaleIn() + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.shrinkHorizontally(shrinkTowards = Alignment.Start, clip = false) +
                    androidx.compose.animation.scaleOut() + androidx.compose.animation.fadeOut(),
            ) {
                androidx.compose.material3.Surface(
                    onClick = { navController.navigate(Dest.PICKER) { launchSingleTop = true } },
                    modifier = Modifier.padding(start = 8.dp).size(NavSlotHeight + 10.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = com.ansu.anime.ui.theme.AnsuColors.BackgroundElevated.copy(alpha = 0.92f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.14f)),
                ) {
                    Box(contentAlignment = Alignment.Center) { androidx.compose.material3.Text("🎲", fontSize = androidx.compose.ui.unit.TextUnit(20f, androidx.compose.ui.unit.TextUnitType.Sp)) }
                }
            }
        }
    }
}

/**
 * Empty stand-in that the four tab screens put in their Scaffold's bottomBar slot. The bar itself is
 * drawn once, in the navigation shell, so it stays still during a tab change; the screens only reserve
 * its height here, so their content still scrolls clear of it.
 */
@Composable
fun AppBottomBarReserve(modifier: Modifier = Modifier) {
    // Tablet mode has a side rail instead of the bottom bar, so there is no bar height to keep clear of.
    if (LocalTabletMode.current) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Spacer(Modifier.size(width = NavSlotWidth * barItems.size + 10.dp, height = NavSlotHeight + 10.dp))
    }
}

/** Extra time after a tab slide before the next queued tab may start, so frames of the old slide have finished. */
private const val TAB_SETTLE_MILLIS = 90L

private val NavSlotWidth = 70.dp
private val NavSlotHeight = 40.dp

/** How far (at most) the whole bar slides toward the pill while it is held and dragged. */
private val NavBarDragShift = 10.dp

/**
 * The selection pill as two edges that move on their own springs. The edge facing the destination is pushed
 * out quickly and overshoots a little, the trailing edge is pulled along more slowly, so the pill stretches
 * toward the new tab mid-flight and then squeezes back to a single slot, like a drop of glass being dragged.
 */
internal class PillMotion(initialLeft: Float, private val slotPx: Float) {
    private val leftEdge = Animatable(initialLeft)
    private val rightEdge = Animatable(initialLeft + slotPx)

    val left: Float get() = leftEdge.value
    val right: Float get() = rightEdge.value

    suspend fun snapTo(left: Float) {
        leftEdge.snapTo(left)
        rightEdge.snapTo(left + slotPx)
    }

    suspend fun animateTo(targetLeft: Float) {
        val movingRight = targetLeft + slotPx >= rightEdge.value
        val leading = spring<Float>(dampingRatio = 0.64f, stiffness = 520f)
        val trailing = spring<Float>(dampingRatio = 0.82f, stiffness = 170f)
        coroutineScope {
            launch { leftEdge.animateTo(targetLeft, if (movingRight) trailing else leading) }
            launch { rightEdge.animateTo(targetLeft + slotPx, if (movingRight) leading else trailing) }
        }
    }
}

/**
 * The bar itself, decoupled from navigation so Settings can render an
 * identical, non-navigating copy as a live preview. It wraps its content
 * (four 70dp x 40dp slots) instead of spanning the screen.
 *
 * The selection pill slides to the tapped tab with a soft spring. Pressing and holding makes the pill
 * grow and brighten, and while it is held the pill can be dragged across the bar; releasing it selects
 * the tab it is over.
 */
@Composable
fun NavBarSurface(
    currentRoute: String?,
    roundness: Float,
    frostiness: Float,
    modifier: Modifier = Modifier,
    backdropBlur: Boolean = AppearancePrefs.DEFAULT_NAV_BACKDROP_BLUR,
    backdrop: BackdropState? = null,
    onItemClick: ((String) -> Unit)? = null,
) {
    val shape = navBarShape(roundness)
    val snowyBar = com.ansu.anime.ui.components.christmasFxOn("tabbar")
    val slotPx = with(LocalDensity.current) { NavSlotWidth.toPx() }
    val maxLeft = slotPx * (barItems.size - 1)
    // While a full-screen route (Settings, Downloads, details...) is opening over a tab, the bar is still drawn for a
    // moment but the route is no longer a tab. The pill must stay on the tab it was on instead of falling back to Home.
    val routeIndex = barItems.indexOfFirst { it.route == currentRoute }
    val lastTabIndex = remember { intArrayOf(routeIndex.coerceAtLeast(0)) }
    if (routeIndex >= 0) lastTabIndex[0] = routeIndex
    val targetIndex = if (routeIndex >= 0) routeIndex else lastTabIndex[0]
    val scope = rememberCoroutineScope()

    val pill = remember { PillMotion(targetIndex * slotPx, slotPx) }
    var held by remember { mutableStateOf(false) }
    // The slot under the finger while the bar is pressed; null otherwise. The pill itself always stays in charge of
    // its own position ([pill]): a press sends it to that slot with the same stretchy spring as a tab change, and a
    // drag only moves its target, so it never jumps to the finger.
    var pressIndex by remember { mutableStateOf<Int?>(null) }
    // The pill's spring values change every frame, so they are never read while composing: reading them
    // here used to recompose the whole bar on each frame, which is what made the move stutter. They are
    // read only in the offset/draw/graphics-layer lambdas below, so a tab change just updates those.
    val holdAmount = animateFloatAsState(
        targetValue = if (held) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "navPillHold",
    )
    // The index whose icon is highlighted: the finger's slot while pressed, the target tab otherwise.
    val activeIndex = pressIndex ?: targetIndex

    LaunchedEffect(targetIndex) {
        // Only travel when the pill is not already parked on the target. Animating unconditionally re-ran
        // the same run whenever this value and the pill already agreed, which made the pill replay its move.
        if (abs(pill.left - targetIndex * slotPx) > 0.5f) pill.animateTo(targetIndex * slotPx)
    }

    val shiftPx = with(LocalDensity.current) { NavBarDragShift.toPx() }
    // With a backdrop to blur, the glass tint is thinner so the blurred content actually shows through it.
    val blurActive = backdrop != null && backdropBlur && backdropBlurSupported
    val tintAlpha = navBarTintAlpha(frostiness) * (if (blurActive) 0.6f else 1f)
    // The bar's glass is clipped to its shape, but the held pill has to swell past the bar's edges, so the pill and
    // the icons are drawn on top of the glass instead of inside it.
    Box(
        // While the pill is held the whole bar leans a little toward it and swells slightly, and eases
        // back when it is released. Everything scales with holdAmount, so a resting bar is untouched.
        modifier = modifier.graphicsLayer {
            val left = pill.left
            val right = pill.right
            val lean = (((left + right) / 2f - slotPx / 2f) / maxLeft - 0.5f) * 2f
            val hold = holdAmount.value
            translationX = lean * shiftPx * hold
            scaleX = 1f + 0.04f * hold
            scaleY = 1f + 0.06f * hold
        }.let { if (snowyBar) it.navBarIcicles(roundness) else it },
    ) {
        FrostedGlassCard(
            modifier = Modifier.frostedBackdrop(backdrop, backdropBlur, shape),
            shape = shape,
            tintAlpha = tintAlpha,
            sampleBackground = !blurActive,
        ) {
            Spacer(Modifier.size(width = NavSlotWidth * barItems.size + 10.dp, height = NavSlotHeight + 10.dp))
        }
        Box(
            modifier = Modifier
                .padding(5.dp)
                .pointerInput(onItemClick, currentRoute) {
                    if (onItemClick == null) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        held = true
                        val maxIndex = barItems.size - 1
                        var moved = false
                        var lastX = down.position.x
                        // A press on a slot sends the pill there straight away; waiting for a drag first is what
                        // made it look like it teleported once the finger moved a little.
                        val pressed = (lastX / slotPx).toInt().coerceIn(0, maxIndex)
                        pressIndex = pressed
                        scope.launch { pill.animateTo(pressed * slotPx) }
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            lastX = change.position.x
                            if (!change.pressed) break
                            if (!moved && abs(lastX - down.position.x) > viewConfiguration.touchSlop) moved = true
                            if (moved) {
                                val over = (lastX / slotPx).toInt().coerceIn(0, maxIndex)
                                pressIndex = over
                                // Only the pill's target follows the finger; its springs carry it there, so the
                                // hand-over from the press position is smooth.
                                val target = (lastX - slotPx / 2).coerceIn(0f, maxLeft)
                                scope.launch { pill.animateTo(target) }
                                change.consume()
                            }
                        }
                        held = false
                        pressIndex = null
                        val index = (lastX / slotPx).toInt().coerceIn(0, maxIndex)
                        val route = barItems[index].route
                        // Settle on the released slot at once: a queued tab move can start late, and the pill must not
                        // hang between two slots meanwhile. The shared `targetIndex` effect skips its own move when
                        // the pill is already parked there, so the pill does not travel twice.
                        scope.launch { pill.animateTo(index * slotPx) }
                        if (route != currentRoute) onItemClick(route)
                    }
                },
        ) {
            // Translucent "glass" pill marking the current tab. Held, it swells wider and taller than the bar
            // itself (drawn, not clipped), brightens like a lens, and follows the finger. Moving between tabs it
            // stretches toward the destination and bulges, then settles back into one slot.
            Box(
                modifier = Modifier
                    .offset {
                        val left = pill.left
                        IntOffset(left.roundToInt(), 0)
                    }
                    .size(width = NavSlotWidth, height = NavSlotHeight)
                    .drawBehind {
                        val left = pill.left
                        val right = pill.right
                        val stretch = ((right - left) / slotPx - 1f).coerceIn(0f, 1.2f)
                        val h = holdAmount.value
                        val extraW = 28.dp.toPx() * h
                        val extraH = 26.dp.toPx() * h + 14.dp.toPx() * (stretch / 1.2f)
                        val w = (right - left) + extraW
                        val ht = size.height + extraH
                        val topLeft = Offset(-extraW / 2f, -extraH / 2f)
                        val glow = (h + stretch).coerceAtMost(1.2f)
                        val strokeW = 1.dp.toPx()
                        val radius = pillCornerRadius(w, ht, roundness, strokeW)
                        // ONE fill, not three stacked translucent ones. The accent gradient, the white sheen and the
                        // glass colours are blended here into the two stop colours, so the GPU rasterises a single
                        // layer. Stacking three translucent fills on the same rounded shape let the faint seam that
                        // runs through the middle of a stadium shape (between its top and bottom halves, from the
                        // rounded tip inwards) add up three times while the pill stretched, which drew the thin white
                        // line through the pill.
                        val sheen = Color.White.copy(alpha = (0.12f * glow).coerceAtMost(0.2f))
                        val topColor = sheen.compositeOver(
                            AnsuColors.Accent.copy(alpha = (0.16f + 0.14f * glow).coerceAtMost(0.5f)),
                        )
                        val bottomColor = sheen.compositeOver(
                            AnsuColors.Accent.copy(alpha = (0.10f + 0.08f * glow).coerceAtMost(0.4f)),
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(topColor, bottomColor),
                                startY = topLeft.y,
                                endY = topLeft.y + ht,
                            ),
                            topLeft = topLeft,
                            size = Size(w, ht),
                            cornerRadius = radius,
                        )
                        // The outline is inset by half its width so it sits fully inside the fill's edge instead of
                        // straddling it.
                        drawRoundRect(
                            color = Color.White.copy(alpha = (0.10f + 0.22f * glow).coerceAtMost(0.34f)),
                            topLeft = Offset(topLeft.x + strokeW / 2f, topLeft.y + strokeW / 2f),
                            size = Size(w - strokeW, ht - strokeW),
                            cornerRadius = CornerRadius(
                                (radius.x - strokeW / 2f).coerceAtLeast(0f),
                                (radius.y - strokeW / 2f).coerceAtLeast(0f),
                            ),
                            style = Stroke(width = strokeW),
                        )
                    },
            )
            Row {
                barItems.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .size(width = NavSlotWidth, height = NavSlotHeight)
                            .semantics(mergeDescendants = true) {
                                onClick {
                                    onItemClick?.invoke(item.route)
                                    onItemClick != null
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val iconModifier = Modifier
                                .graphicsLayer {
                                    // The icon under the pill is magnified, like the lens is enlarging it.
                                    val left = pill.left
                                    val right = pill.right
                                    val stretch = ((right - left) / slotPx - 1f).coerceIn(0f, 1.2f)
                                    val scale = if (index == activeIndex) 1f + 0.3f * holdAmount.value + 0.18f * stretch else 1f
                                    scaleX = scale
                                    scaleY = scale
                                }
                        val iconTint = if (index == activeIndex) AnsuColors.Accent else AnsuColors.TextTertiary
                        val label = androidx.compose.ui.res.stringResource(item.label)
                        if (snowyBar) {
                            ChristmasNavIcon(index, iconTint, label, iconModifier.popOnSelect(index == activeIndex).size(28.dp))
                        } else {
                            DynamicNavIcon(
                                filled = item.icon,
                                outlined = item.outlined,
                                motion = item.motion,
                                selected = index == activeIndex,
                                contentDescription = label,
                                tint = iconTint,
                                modifier = iconModifier.size(24.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
