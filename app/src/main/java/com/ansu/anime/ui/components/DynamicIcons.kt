package com.ansu.anime.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Dynamic icons: every icon can play a short one-shot motion (a hop, a wiggle, a flip...) when it is selected or
 * tapped. A motion is just a progress value running 0..1; it is only read inside a graphics-layer lambda, so playing
 * one never recomposes anything.
 */

/** The little animations an icon can play. */
enum class IconMotion(val millis: Int) {
    /** Jumps up and lands with a squash: Home. */
    Hop(520),

    /** Wobbles like a magnifier being picked up: Search. */
    Tilt(560),

    /** Flips over its horizontal axis like a calendar page: Schedule. */
    Flip(560),

    /** Sways side to side with a small bob: My Space. */
    Sway(600),

    /** One full turn that slows to a stop: Settings, gears. */
    Spin(600),

    /** A quick rattle, like a ringing bell: Lock, News. */
    Shake(480),

    /** Pushes left and comes back: Back arrow, previous. */
    NudgeLeft(320),

    /** Pushes right and comes back: next. */
    NudgeRight(320),

    /** Tips a quarter turn and returns: rotate screen. */
    Quarter(460),

    /** Swells and settles: Cast. */
    Pulse(380),

    /** Springs in from small with a little turn, for glyphs that swap (play / pause). */
    Pop(420),

    /** One clockwise turn: seek forward. */
    TurnCw(440),

    /** One counter-clockwise turn: seek back. */
    TurnCcw(440),
}

private fun easeOut(p: Float): Float = 1f - (1f - p) * (1f - p) * (1f - p)

private const val TWO_PI = (2.0 * PI).toFloat()

/** Applies [motion] at progress [p] (0 = start, 1 = finished, where it leaves the layer untouched). */
internal fun GraphicsLayerScope.applyIconMotion(motion: IconMotion, p: Float) {
    if (p >= 1f) return
    val damp = 1f - p
    val d = density
    when (motion) {
        IconMotion.Hop -> {
            val s = sin(PI.toFloat() * p)
            translationY = -7f * d * s
            scaleX = 1f - 0.08f * s
            scaleY = 1f + 0.12f * s
        }
        IconMotion.Tilt -> rotationZ = 24f * sin(TWO_PI * 1.5f * p) * damp
        IconMotion.Flip -> {
            cameraDistance = 14f * d
            rotationX = 360f * easeOut(p)
        }
        IconMotion.Sway -> {
            rotationZ = 16f * sin(TWO_PI * 2f * p) * damp
            translationY = -3f * d * sin(PI.toFloat() * p)
        }
        IconMotion.Spin -> rotationZ = 360f * easeOut(p)
        IconMotion.Shake -> rotationZ = 18f * sin(TWO_PI * 3f * p) * damp
        IconMotion.NudgeLeft -> translationX = -9f * d * sin(PI.toFloat() * p)
        IconMotion.NudgeRight -> translationX = 9f * d * sin(PI.toFloat() * p)
        IconMotion.Quarter -> rotationZ = 90f * sin(PI.toFloat() * p)
        IconMotion.Pulse -> {
            val s = 1f + 0.25f * sin(PI.toFloat() * p)
            scaleX = s
            scaleY = s
        }
        IconMotion.Pop -> {
            val s = 1f - 0.35f * damp * cos(TWO_PI * 1.5f * p)
            scaleX = s
            scaleY = s
            rotationZ = 70f * damp
        }
        IconMotion.TurnCw -> rotationZ = 360f * easeOut(p)
        IconMotion.TurnCcw -> rotationZ = -360f * easeOut(p)
    }
}

/** Holds one icon's motion progress. Replay it with [play]. */
@Stable
class IconMotionState(val motion: IconMotion) {
    internal val progress = Animatable(1f)

    suspend fun play() {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(motion.millis, easing = LinearEasing))
    }
}

@Composable
fun rememberIconMotion(motion: IconMotion): IconMotionState = remember(motion) { IconMotionState(motion) }

/** Draws the element with the motion of [state] applied; read per frame in the graphics layer, never recomposed. */
fun Modifier.iconMotion(state: IconMotionState): Modifier =
    graphicsLayer { applyIconMotion(state.motion, state.progress.value) }

/** A [BouncyIconButton] whose icon also plays [motion] on every tap. */
@Composable
fun MotionIconButton(
    motion: IconMotion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val state = rememberIconMotion(motion)
    val scope = rememberCoroutineScope()
    BouncyIconButton(
        onClick = {
            scope.launch { state.play() }
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
    ) {
        Box(modifier = Modifier.iconMotion(state), contentAlignment = Alignment.Center) { content() }
    }
}

/**
 * A navigation icon: outlined while idle, filled once selected (cross-fading between the two), and it plays [motion]
 * each time it becomes the selected one.
 */
@Composable
fun DynamicNavIcon(
    filled: ImageVector,
    outlined: ImageVector,
    contentDescription: String?,
    selected: Boolean,
    motion: IconMotion,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val state = rememberIconMotion(motion)
    var first by remember { mutableStateOf(true) }
    LaunchedEffect(selected) {
        // The icon that is already selected when the bar first appears stays still.
        if (first) {
            first = false
            return@LaunchedEffect
        }
        if (selected) state.play()
    }
    Box(modifier = modifier.iconMotion(state), contentAlignment = Alignment.Center) {
        Crossfade(targetState = selected, label = "navIconFill") { on ->
            Icon(
                imageVector = if (on) filled else outlined,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
