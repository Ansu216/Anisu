package com.ansu.anime.ui.tv

import androidx.lifecycle.LifecycleOwner
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.runtime.currentCompositeKeyHash
import kotlinx.coroutines.delay
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.focusRestorer
import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Asked by every card as it scrolls in, and the answer cannot change while the app runs.
@Volatile private var tvDevice: Boolean? = null

fun Context.isTv(): Boolean = tvDevice ?: detectTv().also { tvDevice = it }

private fun Context.detectTv(): Boolean {
    val uiMode = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    return uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
}

/** True on a television; used to leave out options that only make sense on a phone. */
@Composable
fun rememberIsTv(): Boolean {
    val context = LocalContext.current
    return remember { context.isTv() }
}

/** On a TV, draws a ring around whatever the remote has focused. Phones are left exactly as they were. */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ProvideTvFocus(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val tv = remember { context.isTv() }
    if (!tv) {
        content()
        return
    }
    val accent = MaterialTheme.colorScheme.primary
    CompositionLocalProvider(
        LocalIndication provides remember(accent) { FocusRing(accent) },
        androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides TvGlide,
        // Material buttons bring their own ripple, so make its focus tint strong enough to see from a sofa.
        LocalRippleConfiguration provides RippleConfiguration(
            rippleAlpha = RippleAlpha(draggedAlpha = 0.16f, focusedAlpha = 0.4f, hoveredAlpha = 0.08f, pressedAlpha = 0.2f),
        ),
        content = content,
    )
}

private data class FocusRing(private val color: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = FocusRingNode(interactionSource, color)
}

private class FocusRingNode(
    private val source: InteractionSource,
    private val color: Color,
) : Modifier.Node(), DrawModifierNode {
    // 0 = nothing, 1 = fully focused; a mouse or air-remote pointer hovering gets a softer version.
    private val level = Animatable(0f)
    // One sweep of light across a poster each time it takes focus.
    private val shine = Animatable(1f)
    // Built once per size and slid across, instead of a new gradient on every frame.
    private var shineBrush: androidx.compose.ui.graphics.Brush? = null
    private var shineSize = Size.Zero

    override fun onAttach() {
        coroutineScope.launch {
            var focused = false
            var hovered = false
            source.interactions.collect {
                when (it) {
                    is FocusInteraction.Focus -> focused = true
                    is FocusInteraction.Unfocus -> focused = false
                    is HoverInteraction.Enter -> hovered = true
                    is HoverInteraction.Exit -> hovered = false
                    else -> return@collect
                }
                if (it is FocusInteraction.Focus) {
                }
                val target = if (focused) 1f else if (hovered) 0.55f else 0f
                // A new animation cancels the running one, so fast D-pad presses never queue up.
                launch {
                    level.animateTo(target, spring(dampingRatio = 1f, stiffness = Spring.StiffnessMedium))
                }
            }
        }
    }

    // Reading level here redraws every animation frame without recomposing anything.
    override fun ContentDrawScope.draw() {
        val p = level.value.coerceAtLeast(0f)
        if (p <= 0.01f) {
            drawContent()
            return
        }
        // Posters (tall items) lift; wide rows and buttons stay their size.
        val poster = size.height > size.width * 1.2f
        scale(if (poster) 1f + 0.06f * p else 1f) {
            this@draw.drawContent()
            if (false && poster && shine.value < 1f) { // light sweep off: costs frames
                val full = size
                val brush = shineBrush.takeIf { shineSize == full }
                    ?: androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                        start = Offset.Zero,
                        end = Offset(full.width * 0.5f, full.height * 0.35f),
                    ).also { shineBrush = it; shineSize = full }
                val x = full.width * (shine.value * 2.4f - 0.7f)
                translate(left = x) { drawRect(brush, topLeft = Offset(-x, 0f), size = full) }
            }
            this@draw.ring(p)
        }
    }

    private fun ContentDrawScope.ring(p: Float) {
        val alpha = p.coerceAtMost(1f)
        val stroke = 3.dp.toPx()
        // The ring starts slightly inside and settles onto the edge.
        val inset = stroke / 2 + 5.dp.toPx() * (1f - alpha)
        // Short items (rail entries, chips) are pills, so their ring is too; cards keep the poster corner.
        val corner = CornerRadius(if (size.height <= 52.dp.toPx()) size.height / 2 else 12.dp.toPx())
        drawRoundRect(color.copy(alpha = 0.14f * alpha), cornerRadius = corner)
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = Size(size.width - 2 * inset, size.height - 2 * inset),
            cornerRadius = corner,
            style = Stroke(stroke),
        )
    }
}

/** Keeps the remote inside a card that sits over the app, until the card is closed. */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.tvTrapFocus(): Modifier = focusProperties { exit = { FocusRequester.Cancel } }.focusGroup()

/** Stops the remote reaching what is behind such a card. */
@OptIn(ExperimentalComposeUiApi::class)
fun Modifier.tvBlockFocus(blocked: Boolean): Modifier =
    if (blocked) focusProperties { enter = { FocusRequester.Cancel } }.focusGroup() else this

/**
 * On a TV, moves the remote's focus into this element (or its first focusable child) when it appears. Content often
 * loads a moment later, so it keeps trying for a few seconds and stops as soon as something inside has focus.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun Modifier.tvAutoFocus(trap: Boolean = false): Modifier {
    val context = LocalContext.current
    if (!remember { context.isTv() }) return this
    val requester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }
    val screen = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        // Coming back to a screen: give the item that was left a head start before falling back to the first one.
        if (lastFocused.containsKey(screen)) delay(900)
        repeat(20) {
            delay(150)
            if (hasFocus) return@LaunchedEffect
            runCatching { requester.requestFocus() }
        }
    }
    return this
        .focusRequester(requester)
        .onFocusChanged { hasFocus = it.hasFocus }
        // A side panel keeps the remote inside until it is closed.
        .then(if (trap) Modifier.focusProperties { exit = { FocusRequester.Cancel } } else Modifier)
        .focusGroup()
}

/** The item last focused on each screen. Weak keys, so a screen that leaves the back stack is forgotten. */
private val lastFocused = java.util.WeakHashMap<LifecycleOwner, String>()

/** On a TV, puts focus back on this card or row when the user returns to the screen it was opened from. */
@Composable
fun Modifier.tvReturnFocus(id: Any?): Modifier {
    val context = LocalContext.current
    if (!remember { context.isTv() }) return this
    // The position in the UI is part of the key: the same show can sit in two rows.
    val hash = currentCompositeKeyHash
    val key = remember(hash, id) { "$hash:$id" }
    val screen = LocalLifecycleOwner.current
    val requester = remember { FocusRequester() }
    // Only the card being returned to starts a coroutine.
    if (remember(key) { lastFocused[screen] == key }) {
        LaunchedEffect(key) {
            delay(250)
            runCatching { requester.requestFocus() }
        }
    }
    return this
        .focusRequester(requester)
        .onFocusChanged { if (it.isFocused) lastFocused[screen] = key }
}

/** On a TV, coming back to a row with Up or Down lands on the card that was left, not whichever is nearest. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun Modifier.tvRememberRow(): Modifier {
    val context = LocalContext.current
    if (!remember { context.isTv() }) return this
    return focusRestorer().focusGroup()
}
