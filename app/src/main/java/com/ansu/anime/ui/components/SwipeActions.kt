package com.ansu.anime.ui.components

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Swipe right to mark watched. The row slides over a coloured panel with a rounded
 * inner edge; past the threshold a darker circle grows from the icon to fill the panel and a tick is
 * felt. Letting go there runs the action, letting go short of it springs back.
 */
@Composable
fun SwipeActions(onWatched: () -> Unit, content: @Composable () -> Unit) {
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val trigger = with(density) { 96.dp.toPx() }
    val maxDrag = with(density) { 220.dp.toPx() }
    val armed = abs(offset.value) >= trigger
    val fill = animateFloatAsState(if (armed) 1f else 0f, tween(260, easing = FastOutSlowInEasing), label = "swipeFill")
    val lastArmed = remember { androidx.compose.runtime.mutableStateOf(false) }
    if (armed != lastArmed.value) {
        lastArmed.value = armed
        if (armed) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    val drag = rememberDraggableState { delta ->
        // Resistance grows the further you pull.
        val resisted = if (abs(offset.value) > trigger) delta * 0.5f else delta
        scope.launch { offset.snapTo((offset.value + resisted).coerceIn(0f, maxDrag)) }
    }
    val toRight = offset.value > 0f
    val width = abs(offset.value)
    // Green for Watched, the app accent for Download.
    val panelColor = if (toRight) Color(0xFF2E9E5B) else AnsuColors.Accent
    val armedColor = lerp(panelColor, Color.Black, 0.55f)
    val cornerPx = with(density) { 16.dp.toPx() }
    val iconInset = with(density) { 40.dp.toPx() }
    Box {
        if (width > 0f) {
            Canvas(Modifier.matchParentSize()) {
                val left = if (toRight) 0f else size.width - width
                val round = CornerRadius(cornerPx)
                val none = CornerRadius.Zero
                val path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = left, top = 0f, right = left + width, bottom = size.height,
                            topLeftCornerRadius = if (toRight) none else round,
                            bottomLeftCornerRadius = if (toRight) none else round,
                            topRightCornerRadius = if (toRight) round else none,
                            bottomRightCornerRadius = if (toRight) round else none,
                        ),
                    )
                }
                // The icon stays at the outer edge of the screen while the panel grows.
                val centre = Offset(if (toRight) iconInset else size.width - iconInset, size.height / 2f)
                val far = hypot(maxOf(centre.x, size.width - centre.x), maxOf(centre.y, size.height - centre.y))
                clipPath(path) {
                    drawRect(panelColor, topLeft = Offset(left, 0f), size = Size(width, size.height))
                    if (fill.value > 0f) drawCircle(armedColor, radius = far * fill.value, center = centre)
                }
            }
            Column(
                Modifier
                    .align(if (toRight) Alignment.CenterStart else Alignment.CenterEnd)
                    .width(80.dp)
                    .padding(horizontal = 0.dp)
                    .graphicsLayer { alpha = (width / (trigger * 0.6f)).coerceIn(0f, 1f) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(if (toRight) Icons.Filled.Check else Icons.Filled.Download, null, tint = Color.White, modifier = Modifier.size(24.dp))
                Text(if (toRight) "Watched" else "Download", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }
        Box(
            Modifier.offset { IntOffset(offset.value.roundToInt(), 0) }.draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    val v = offset.value
                    if (v >= trigger) onWatched()
                    offset.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                },
            ),
        ) { content() }
    }
}
