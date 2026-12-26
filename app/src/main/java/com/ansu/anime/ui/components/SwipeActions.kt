package com.ansu.anime.ui.components

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Swipe right to mark watched, Telegram style. A full-height panel is uncovered by the row and
 * nothing in it draws outside the uncovered strip. Past the threshold, colour spreads in a circle
 * from the tick, the tick redraws with a pop and a haptic fires. Letting go there runs the action.
 */
@Composable
fun SwipeActions(onWatched: () -> Unit, content: @Composable () -> Unit) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = rememberSoftHaptics()
    val density = LocalDensity.current
    val trigger = with(density) { 96.dp.toPx() }
    val maxDrag = with(density) { 220.dp.toPx() }
    val armed by remember(trigger) { derivedStateOf { offset.value >= trigger } }
    val open by remember { derivedStateOf { offset.value > 0.5f } }
    // Holds the green while the row closes after a successful swipe.
    var committed by remember { mutableStateOf(false) }
    val active = armed || committed
    val fill = animateFloatAsState(if (active) 1f else 0f, tween(260, easing = FastOutSlowInEasing), label = "swipeFill")
    val tick = remember { Animatable(1f) }
    LaunchedEffect(armed) {
        if (armed) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            tick.snapTo(0f)
            tick.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 300f))
        }
    }
    val drag = rememberDraggableState { delta ->
        // Resistance only once past the threshold.
        val resisted = if (offset.value > trigger) delta * 0.5f else delta
        scope.launch { offset.snapTo((offset.value + resisted).coerceIn(0f, maxDrag)) }
    }
    Box {
        if (open) {
            Box(
                Modifier
                    .matchParentSize()
                    // Clips the colour, tick and label to the strip the row has uncovered.
                    .drawWithContent {
                        clipRect(right = offset.value.roundToInt().toFloat()) { this@drawWithContent.drawContent() }
                    },
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawRect(Color(0xFF3A3F47))
                    val centre = Offset(40.dp.toPx(), size.height / 2f - 8.dp.toPx())
                    val far = hypot(size.width - centre.x, size.height)
                    if (fill.value > 0f) drawCircle(Color(0xFF2E9E5B), radius = far * fill.value, center = centre)
                }
                Column(
                    Modifier.align(Alignment.CenterStart).width(80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(Modifier.size(24.dp)) {
                        val t = tick.value
                        val unit = size.width / 24f
                        fun point(x: Float, y: Float) = Offset(x * unit, y * unit)
                        val start = point(4f, 12.5f)
                        val corner = point(9.5f, 18f)
                        val end = point(20f, 6.5f)
                        val first = (t / 0.4f).coerceIn(0f, 1f)
                        val second = ((t - 0.4f) / 0.6f).coerceIn(0f, 1f)
                        scale(1f + (t - 1f).coerceAtLeast(0f) * 2f) {
                            val width = 2.5.dp.toPx()
                            if (first > 0f) drawLine(Color.White, start, lerp(start, corner, first), width, StrokeCap.Round)
                            if (second > 0f) drawLine(Color.White, corner, lerp(corner, end, second), width, StrokeCap.Round)
                        }
                    }
                    Text(tx(R.string.ui_b_214), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
        }
        Box(
            Modifier.offset { IntOffset(offset.value.roundToInt(), 0) }.draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    if (offset.value >= trigger) {
                        committed = true
                        onWatched()
                    }
                    try {
                        offset.animateTo(0f, spring(dampingRatio = 1f, stiffness = 400f))
                    } finally {
                        committed = false
                    }
                },
            ),
        ) { content() }
    }
}
