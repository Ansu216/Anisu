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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

fun Context.isTv(): Boolean {
    val uiMode = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    return uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
}

/** On a TV, draws a ring around whatever the remote has focused. Phones are left exactly as they were. */
@OptIn(ExperimentalMaterial3Api::class)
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
                val target = if (focused) 1f else if (hovered) 0.55f else 0f
                // A new animation cancels the running one, so fast D-pad presses never queue up.
                launch {
                    level.animateTo(target, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium))
                }
            }
        }
    }

    // Reading level here redraws every animation frame without recomposing anything.
    override fun ContentDrawScope.draw() {
        drawContent()
        val p = level.value.coerceAtLeast(0f)
        if (p <= 0.01f) return
        val alpha = p.coerceAtMost(1f)
        val stroke = 3.dp.toPx()
        // The ring starts slightly inside and settles onto the edge.
        val inset = stroke / 2 + 5.dp.toPx() * (1f - alpha)
        val corner = CornerRadius(12.dp.toPx())
        drawRoundRect(color.copy(alpha = 0.14f * alpha), cornerRadius = corner)
        // Soft glow just inside the ring.
        drawRoundRect(
            color = color.copy(alpha = 0.28f * alpha),
            topLeft = Offset(inset + stroke, inset + stroke),
            size = Size(size.width - 2 * (inset + stroke), size.height - 2 * (inset + stroke)),
            cornerRadius = corner,
            style = Stroke(stroke),
        )
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = Size(size.width - 2 * inset, size.height - 2 * inset),
            cornerRadius = corner,
            style = Stroke(stroke),
        )
    }
}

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
    val key = "${currentCompositeKeyHash}:$id"
    val screen = LocalLifecycleOwner.current
    val requester = remember { FocusRequester() }
    LaunchedEffect(key) {
        if (lastFocused[screen] == key) {
            delay(250)
            runCatching { requester.requestFocus() }
        }
    }
    return this
        .focusRequester(requester)
        .onFocusChanged { if (it.isFocused) lastFocused[screen] = key }
}
