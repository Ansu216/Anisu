package com.ansu.anime.ui.details

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.ansu.anime.data.repository.ListStatus
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.components.backdropBlurSupported
import com.ansu.anime.ui.components.pressBounce
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/*
 * The save button on the details page, with a press-and-hold list picker.
 *
 * Hold the button and the page frosts over, the button turns into a slowly turning four-sided Material cookie and
 * little droplets pour out of it along an arc, growing as they travel until each sits in its spot with its icon in
 * the middle. Slide the finger over a droplet and it becomes a cookie too (and its name fades in beside it); lift
 * the finger on one to choose it. Lifting anywhere else leaves the picker open so a droplet can be tapped, and a tap
 * outside the droplets (or Back) closes it. A plain tap on the button opens the same picker without the hold.
 *
 * Every moving part is an Animatable read inside a graphics-layer or draw lambda, so nothing recomposes per frame.
 */

/** How far the cookie's four lobes bulge: radius = 1 + AMP * cos(4 * angle). */
private const val COOKIE_AMP = 0.16f

private val DropSize = 46.dp
private val ButtonRadius = 25.dp
private val CookieButtonRadius = 29.dp
private val HitRadius = 34.dp

/** Radius of the half circle the droplets sit on; the same in every layout. */
private val ArcRadius = 112.dp
private val RemoveRed = Color(0xFFFF6B6B)

/** Owns the picker's state so the button (which receives the finger) and the overlay (which draws) can talk. */
internal class ListPickerController {
    /** Composed while the picker is on screen, including its closing animation. */
    var shown by mutableStateOf(false)
        private set

    /** True until the picker starts closing: the page behind blurs while this is true. */
    var active by mutableStateOf(false)
        private set

    /** The finger is still down from the press that opened the picker. */
    var holding by mutableStateOf(false)
        private set

    /** The save button's centre in window pixels. */
    var buttonCenter by mutableStateOf(Offset.Zero)
        private set

    /** The held finger, in window pixels. */
    var finger by mutableStateOf<Offset?>(null)
        private set

    /** Where the finger lifted, and a counter that changes each lift so the overlay notices it. */
    var releasedAt by mutableStateOf<Offset?>(null)
        private set
    var releaseTick by mutableIntStateOf(0)
        private set

    /** 0 = the ordinary round button, 1 = the cookie. The real button fades out as this rises. */
    var morph by mutableFloatStateOf(0f)

    fun open(center: Offset, hold: Boolean, at: Offset?) {
        buttonCenter = center
        finger = at
        holding = hold
        releasedAt = null
        shown = true
        active = true
    }

    fun moveFinger(at: Offset) {
        finger = at
    }

    fun release(at: Offset?) {
        releasedAt = at
        releaseTick += 1
        holding = false
    }

    fun cancelHold() {
        holding = false
    }

    fun clearFinger() {
        finger = null
    }

    fun startClosing() {
        active = false
    }

    fun finished() {
        shown = false
        active = false
        holding = false
        finger = null
        morph = 0f
    }
}

private enum class PressOutcome { Tapped, Cancelled }

/** The round glass save button: tap or hold it to open the list picker. */
@Composable
internal fun SaveListButton(
    controller: ListPickerController,
    listStatus: String?,
    modifier: Modifier = Modifier,
) {
    var coords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val label = ListStatus.label(listStatus)

    fun centerOf(c: LayoutCoordinates): Offset =
        c.positionInRoot() + Offset(c.size.width / 2f, c.size.height / 2f)

    HeavyGlassCard(
        modifier = modifier.graphicsLayer { alpha = 1f - controller.morph },
        shape = CircleShape,
        tintAlpha = 0.5f,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pressBounce()
                .onGloballyPositioned { coords = it }
                .semantics(mergeDescendants = true) {
                    contentDescription = label
                    role = Role.Button
                    onClick(label = tx(R.string.ui_b_323)) {
                        coords?.let { controller.open(centerOf(it), hold = false, at = null) }
                        true
                    }
                }
                .pointerInput(controller) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val outcome = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                            var result: PressOutcome? = null
                            while (result == null) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                result = when {
                                    change == null || change.isConsumed -> PressOutcome.Cancelled
                                    !change.pressed -> PressOutcome.Tapped
                                    (change.position - down.position).getDistance() > viewConfiguration.touchSlop ->
                                        PressOutcome.Cancelled
                                    else -> null
                                }
                            }
                            result
                        }
                        val c = coords ?: return@awaitEachGesture
                        when (outcome) {
                            PressOutcome.Cancelled -> return@awaitEachGesture
                            PressOutcome.Tapped -> {
                                controller.open(centerOf(c), hold = false, at = null)
                                return@awaitEachGesture
                            }
                            null -> Unit // the timeout ran out with the finger still down: a hold
                        }
                        controller.open(centerOf(c), hold = true, at = c.localToRoot(down.position))
                        try {
                            var tracking = true
                            while (tracking) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    change?.consume()
                                    controller.release(change?.let { c.localToRoot(it.position) } ?: controller.finger)
                                    tracking = false
                                } else {
                                    controller.moveFinger(c.localToRoot(change.position))
                                    change.consume()
                                }
                            }
                        } finally {
                            if (controller.holding) controller.cancelHold()
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (listStatus != null) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = if (listStatus != null) AnsuColors.Accent else AnsuColors.TextPrimary,
            )
        }
    }
}

private class PickerOption(
    val status: String?,
    val label: String,
    val icon: ImageVector,
    val remove: Boolean = false,
)

private fun optionsFor(current: String?): List<PickerOption> {
    val all = listOf(
        PickerOption(ListStatus.CURRENT, ListStatus.label(ListStatus.CURRENT), Icons.Outlined.PlayCircle),
        PickerOption(ListStatus.PLANNING, ListStatus.label(ListStatus.PLANNING), Icons.Outlined.Schedule),
        PickerOption(ListStatus.COMPLETED, ListStatus.label(ListStatus.COMPLETED), Icons.Outlined.CheckCircle),
        PickerOption(ListStatus.PAUSED, ListStatus.label(ListStatus.PAUSED), Icons.Outlined.PauseCircle),
        PickerOption(ListStatus.DROPPED, ListStatus.label(ListStatus.DROPPED), DroppedIcon),
        PickerOption(ListStatus.REPEATING, ListStatus.label(ListStatus.REPEATING), Icons.Outlined.Repeat),
    )
    // The bin is the "remove from list" droplet, so Dropped needs an icon of its own: a ring with a falling arrow.
    return if (current != null) all + PickerOption(null, tx(R.string.ui_b_324), Icons.Outlined.Delete, remove = true) else all
}

/** Dropped: an outlined ring with an arrow falling out of it, in the same family as the play, check and pause rings. */
private val DroppedIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Dropped",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ) {
        moveTo(12f, 3f)
        arcToRelative(9f, 9f, 0f, true, true, 0f, 18f)
        arcToRelative(9f, 9f, 0f, true, true, 0f, -18f)
        close()
        moveTo(12f, 7.5f)
        verticalLineTo(15.5f)
        moveTo(8.6f, 12.4f)
        lineTo(12f, 15.8f)
        lineTo(15.4f, 12.4f)
    }.build()
}

/**
 * Where the droplets sit: a half circle around the save button, bulging toward the middle of the screen, with the
 * first droplet straight above the button and the last straight below it (as drawn in the sketch). The button is the
 * centre of the half circle where the screen has room; near the top or bottom edge the half circle slides along the
 * edge so every droplet stays on screen. Droplets burst outward from the button in straight lines.
 */
private class ArcLayout(
    val center: Offset,
    val dirX: Float,
    val radius: Float,
    arcCenterY: Float,
    count: Int,
) {
    val slots: List<Offset> = List(count) { k ->
        val phi = -PI.toFloat() / 2f + k * PI.toFloat() / (count - 1).coerceAtLeast(1)
        Offset(center.x + dirX * radius * cos(phi), arcCenterY + radius * sin(phi))
    }

    /** The direction a droplet travels out of the button, in degrees, for stretching it along its path. */
    fun angleTo(index: Int): Float {
        val slot = slots[index]
        return Math.toDegrees(atan2((slot.y - center.y).toDouble(), (slot.x - center.x).toDouble())).toFloat()
    }
}

private fun arcLayout(
    count: Int,
    center: Offset,
    width: Float,
    height: Float,
    topInset: Float,
    bottomInset: Float,
    d: Float,
): ArcLayout {
    val drop = DropSize.value * d
    val dirX = if (center.x > width / 2f) -1f else 1f
    // The first and last droplets carry their names above and below them, so keep that room on screen too.
    val nameRoom = 38f * d
    val minY = topInset + drop / 2f + 8f * d + nameRoom
    val maxY = height - bottomInset - drop / 2f - 8f * d - nameRoom
    // One fixed radius, so the droplets sit equally close whichever side of the screen the button is on (the
    // Streaming layout's button sits near the middle, the Classic layout's at the right edge). Neighbours need
    // about 56 dp between them, which a half circle of 7 droplets gives from a radius of ~112 dp.
    val radius = ArcRadius.value * d
    val arcCenterY = center.y.coerceIn(minY + radius, max(minY + radius, maxY - radius))
    return ArcLayout(center, dirX, radius, arcCenterY, count)
}

/** The frosted picker. Composed by the details page while [ListPickerController.shown]. */
@Composable
internal fun ListStatusPickerOverlay(
    controller: ListPickerController,
    currentStatus: String?,
    onPick: (String?) -> Unit,
) {
    val options = remember { optionsFor(currentStatus) }
    val density = LocalDensity.current
    val d = density.density
    val scope = rememberCoroutineScope()

    // With animations turned off, a plain list replaces the droplets.
    if (com.ansu.anime.ui.components.AppMotion.off) {
        StatusListDialog(options, currentStatus, onPick) {
            controller.startClosing()
            controller.finished()
        }
        return
    }

    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var stickyPress by remember { mutableStateOf<Offset?>(null) }
    var closing by remember { mutableStateOf(false) }

    val bg = remember { Animatable(0f) }
    val buttonAmp = remember { Animatable(0f) }
    val drops = remember(options.size) { List(options.size) { Animatable(0f) } }

    val infinite = rememberInfiniteTransition(label = "pickerSpin")
    val spin = infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeat(),
        label = "spin",
    )

    // The real button fades out as the cookie grows, so the swap is invisible.
    LaunchedEffect(Unit) {
        snapshotFlow { buttonAmp.value / COOKIE_AMP }.collect { controller.morph = it.coerceIn(0f, 1f) }
    }

    LaunchedEffect(Unit) {
        launch { bg.animateTo(1f, tween(170, easing = FastOutSlowInEasing)) }
        launch { buttonAmp.animateTo(COOKIE_AMP, spring(dampingRatio = 1f, stiffness = 800f)) }
        // The droplet nearest the button comes out first, whichever way the curve runs.
        drops.forEachIndexed { i, drop ->
            launch {
                delay(10L + i * 22L)
                drop.animateTo(1f, spring(dampingRatio = 1f, stiffness = 460f))
            }
        }
    }

    fun beginClose() {
        if (closing) return
        closing = true
        controller.startClosing()
        scope.launch {
            coroutineScope {
                launch { bg.animateTo(0f, tween(160, easing = FastOutSlowInEasing)) }
                launch { buttonAmp.animateTo(0f, tween(150, easing = FastOutSlowInEasing)) }
                drops.asReversed().forEachIndexed { i, drop ->
                    launch {
                        delay(i * 10L)
                        drop.animateTo(0f, tween(160, easing = FastOutSlowInEasing))
                    }
                }
            }
            controller.finished()
        }
    }

    BackHandler(enabled = true) { beginClose() }

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() },
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val topInset = WindowInsets.statusBars.getTop(density).toFloat()
        val bottomInset = WindowInsets.navigationBars.getBottom(density).toFloat()
        val center = controller.buttonCenter - rootOrigin
        val arc = remember(options.size, center, widthPx, heightPx, topInset, bottomInset, d) {
            arcLayout(options.size, center, widthPx, heightPx, topInset, bottomInset, d)
        }
        val hitRadius = HitRadius.value * d
        val dropPx = DropSize.value * d

        val hitTest: (Offset) -> Int = { at ->
            var best = -1
            var bestDistance = hitRadius
            arc.slots.forEachIndexed { i, slot ->
                val distance = (slot - at).getDistance()
                if (distance <= bestDistance) {
                    best = i
                    bestDistance = distance
                }
            }
            best
        }
        val latestHit by rememberUpdatedState(hitTest)

        fun choose(index: Int) {
            if (closing) return
            onPick(options[index].status)
            beginClose()
        }

        // Lifting a held finger on a droplet chooses it; lifting anywhere else leaves the picker open to tap.
        LaunchedEffect(controller.releaseTick) {
            if (controller.releaseTick == 0) return@LaunchedEffect
            val at = controller.releasedAt
            controller.clearFinger()
            if (at != null) {
                val hit = latestHit(at - rootOrigin)
                if (hit >= 0) choose(hit)
            }
        }

        val hoverIndex by remember {
            derivedStateOf {
                if (closing) {
                    -1
                } else {
                    val pointer = if (controller.holding) controller.finger?.minus(rootOrigin) else stickyPress
                    if (pointer == null) -1 else latestHit(pointer)
                }
            }
        }

        // Frosted scrim over the page (the page itself is blurred by the details screen while the picker is active).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = bg.value.coerceIn(0f, 1f) }
                .background(Color.Black.copy(alpha = if (backdropBlurSupported) 0.40f else 0.78f))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { at ->
                            stickyPress = at
                            tryAwaitRelease()
                            stickyPress = null
                        },
                        onTap = { at ->
                            val hit = latestHit(at)
                            if (hit >= 0) choose(hit) else beginClose()
                        },
                    )
                },
        )

        // The save button, now a turning four-sided cookie.
        CookieButton(
            center = center,
            hasStatus = currentStatus != null,
            amp = buttonAmp,
            spin = spin,
        )

        // The droplets. The one the title is saved under, and the one under the finger, are white four-sided cookies.
        options.forEachIndexed { i, option ->
            val hovered = hoverIndex == i
            val selected = option.status != null && option.status == currentStatus
            val hover by animateFloatAsState(
                targetValue = if (hovered || selected) COOKIE_AMP else 0f,
                animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
                label = "hoverAmp$i",
            )
            StatusDroplet(
                option = option,
                slot = arc.slots[i],
                origin = arc.center,
                angleDeg = arc.angleTo(i),
                progress = drops[i],
                hover = { hover },
                spin = spin,
                dropPx = dropPx,
            )
        }

        // Every name is always showing beside its droplet; the one under the finger lights up white.
        options.forEachIndexed { i, option ->
            DropletLabel(
                text = option.label,
                slot = arc.slots[i],
                dropPx = dropPx,
                marginPx = 10f * d,
                hovered = hoverIndex == i,
                remove = option.remove,
                preferLeft = arc.dirX < 0f,
                placement = when (i) {
                    0 -> LabelPlacement.Above
                    options.lastIndex -> LabelPlacement.Below
                    else -> LabelPlacement.Beside
                },
                alpha = { ((drops[i].value - 0.6f) / 0.4f).coerceIn(0f, 1f) },
            )
        }
    }
}

/** The same choices as the droplets, as an ordinary list. */
@Composable
private fun StatusListDialog(
    options: List<PickerOption>,
    current: String?,
    onPick: (String?) -> Unit,
    onClose: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onClose) {
        androidx.compose.foundation.layout.Column(
            Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(AnsuColors.BackgroundElevated)
                .padding(vertical = 8.dp),
        ) {
            options.forEach { option ->
                val selected = option.status != null && option.status == current
                val tint = when {
                    option.remove -> RemoveRed
                    selected -> AnsuColors.Accent
                    else -> AnsuColors.TextPrimary
                }
                androidx.compose.foundation.layout.Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            onPick(option.status)
                            onClose()
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(option.icon, contentDescription = null, tint = tint)
                    Text(option.label, color = tint, fontSize = 15.sp, modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
    }
}

private fun infiniteRepeat() = infiniteRepeatable<Float>(animation = tween(durationMillis = 9000, easing = LinearEasing))

/** Fills [path] with a four-lobed cookie of the given strength, turned by [spin], its farthest point at [radius]. */
private fun cookieInto(path: Path, amp: Float, spin: Float, radius: Float) {
    path.rewind()
    val steps = 96
    val norm = 1f + amp
    for (i in 0 until steps) {
        val a = (i * 2.0 * PI / steps).toFloat()
        val r = (1f + amp * cos(4f * (a - spin))) / norm * radius
        val x = cos(a) * r
        val y = sin(a) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}

@Composable
private fun CookieButton(center: Offset, hasStatus: Boolean, amp: Animatable<Float, *>, spin: State<Float>) {
    val sizeDp = CookieButtonRadius * 2 + 8.dp
    val sizePx = with(LocalDensity.current) { sizeDp.toPx() }
    val path = remember { Path() }
    val t by remember { derivedStateOf { (amp.value / COOKIE_AMP).coerceIn(0f, 1f) } }
    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - sizePx / 2f).roundToInt(), (center.y - sizePx / 2f).roundToInt()) }
            .size(sizeDp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val k = (amp.value / COOKIE_AMP).coerceIn(0f, 1f)
            val radius = lerp(ButtonRadius.toPx(), CookieButtonRadius.toPx(), k)
            cookieInto(path, amp.value.coerceAtLeast(0f), spin.value, radius)
            val c = this.center
            translate(c.x, c.y) {
                drawPath(path, AnsuColors.Accent.copy(alpha = 0.96f * k))
            }
        }
        Icon(
            imageVector = if (hasStatus) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = null,
            tint = lerp(if (hasStatus) AnsuColors.Accent else AnsuColors.TextPrimary, AnsuColors.OnAccent, t),
        )
    }
}

@Composable
private fun StatusDroplet(
    option: PickerOption,
    slot: Offset,
    origin: Offset,
    angleDeg: Float,
    progress: Animatable<Float, *>,
    hover: () -> Float,
    spin: State<Float>,
    dropPx: Float,
) {
    val path = remember { Path() }
    val hoverFill = if (option.remove) RemoveRed else AnsuColors.TextPrimary
    Box(
        modifier = Modifier
            .offset { IntOffset((slot.x - dropPx / 2f).roundToInt(), (slot.y - dropPx / 2f).roundToInt()) }
            .size(DropSize)
            .graphicsLayer {
                // The droplet bursts out of the button in a straight line and grows as it goes.
                val p = progress.value
                translationX = (origin.x - slot.x) * (1f - p)
                translationY = (origin.y - slot.y) * (1f - p)
                val grow = lerp(0.12f, 1f, p.coerceIn(0f, 1.3f))
                val swell = 1f + 0.16f * (hover() / COOKIE_AMP).coerceIn(0f, 1f)
                scaleX = grow * swell
                scaleY = grow * swell
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value
            val amp = hover().coerceAtLeast(0f)
            val t = (amp / COOKIE_AMP).coerceIn(0f, 1f)
            // Squashed along its path while it travels, round once it has landed.
            val travel = abs(1f - p).coerceAtMost(1f)
            val radius = size.minDimension / 2f * 0.96f
            cookieInto(path, amp, spin.value, radius)
            val c = this.center
            val fill = lerp(Color.White.copy(alpha = 0.15f), hoverFill.copy(alpha = 0.96f), t)
            val border = Color.White.copy(alpha = 0.30f * (1f - t))
            rotate(angleDeg, pivot = c) {
                scale(1f + 0.5f * travel, 1f - 0.2f * travel, pivot = c) {
                    translate(c.x, c.y) {
                        drawPath(path, fill)
                        drawPath(path, border, style = Stroke(width = 1.2.dp.toPx()))
                    }
                }
            }
        }
        val t = (hover() / COOKIE_AMP).coerceIn(0f, 1f)
        val iconTint = when {
            option.remove -> lerp(RemoveRed, Color.White, t)
            else -> lerp(AnsuColors.TextPrimary, AnsuColors.Background, t)
        }
        Icon(
            imageVector = option.icon,
            contentDescription = option.label,
            tint = iconTint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    // The icon appears once the droplet has mostly grown.
                    alpha = ((progress.value - 0.55f) / 0.35f).coerceIn(0f, 1f)
                },
        )
    }
}

/** Where a droplet's name sits: beside it, or (for the first and last droplets) above or below it. */
private enum class LabelPlacement { Beside, Above, Below }

/** The category name in a small pill on whichever side of its droplet has room; white while its droplet is under the finger. */
@Composable
private fun DropletLabel(
    text: String,
    slot: Offset,
    dropPx: Float,
    marginPx: Float,
    hovered: Boolean,
    remove: Boolean,
    preferLeft: Boolean,
    placement: LabelPlacement,
    alpha: () -> Float,
) {
    val fill by animateColorAsState(
        targetValue = when {
            hovered && remove -> RemoveRed
            hovered -> Color.White
            else -> AnsuColors.BackgroundElevated.copy(alpha = 0.94f)
        },
        animationSpec = tween(100),
        label = "labelFill",
    )
    val ink by animateColorAsState(
        targetValue = when {
            hovered && remove -> Color.White
            hovered -> AnsuColors.Background
            remove -> RemoveRed
            else -> AnsuColors.TextPrimary
        },
        animationSpec = tween(100),
        label = "labelInk",
    )
    Layout(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.alpha = alpha()
                compositingStrategy = CompositingStrategy.ModulateAlpha
            },
        content = {
            Text(
                text = text,
                color = ink,
                fontSize = 13.sp,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(fill)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        },
    ) { measurables, constraints ->
        val pill = measurables.first().measure(Constraints())
        layout(constraints.maxWidth, constraints.maxHeight) {
            val leftX = slot.x - dropPx / 2f - marginPx - pill.width
            val rightX = slot.x + dropPx / 2f + marginPx
            val rightFits = rightX + pill.width <= constraints.maxWidth - marginPx
            // Names sit on the outer side of the half circle (the side it bulges toward), flipping if that side is full.
            val sideX = if (preferLeft) { if (leftX >= marginPx) leftX else rightX } else { if (rightFits) rightX else leftX }
            val x = if (placement == LabelPlacement.Beside) {
                sideX
            } else {
                // Above or below: centred on the droplet, kept inside the screen.
                (slot.x - pill.width / 2f).coerceIn(marginPx, max(marginPx, constraints.maxWidth - marginPx - pill.width))
            }
            val rawY = when (placement) {
                LabelPlacement.Beside -> slot.y - pill.height / 2f
                LabelPlacement.Above -> slot.y - dropPx / 2f - marginPx / 2f - pill.height
                LabelPlacement.Below -> slot.y + dropPx / 2f + marginPx / 2f
            }
            val y = rawY.coerceIn(0f, max(0f, constraints.maxHeight - pill.height.toFloat()))
            pill.place(x.roundToInt(), y.roundToInt())
        }
    }
}
