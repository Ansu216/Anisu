package com.ansu.anime.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** The loading indicator: five sakura petals turning, lighting up one after another. */
@Composable
fun SakuraSpinner(modifier: Modifier = Modifier, color: Color) {
    val clock = rememberInfiniteTransition(label = "sakura")
    val turn by clock.animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "turn",
    )
    Box(modifier.progressSemantics().size(40.dp).drawWithCache {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        // One petal pointing up, with the little notch at its tip.
        val petal = Path().apply {
            moveTo(c.x, c.y - r * 0.14f)
            cubicTo(c.x - r * 0.52f, c.y - r * 0.42f, c.x - r * 0.40f, c.y - r * 0.98f, c.x - r * 0.12f, c.y - r)
            lineTo(c.x, c.y - r * 0.82f)
            lineTo(c.x + r * 0.12f, c.y - r)
            cubicTo(c.x + r * 0.40f, c.y - r * 0.98f, c.x + r * 0.52f, c.y - r * 0.42f, c.x, c.y - r * 0.14f)
            close()
        }
        onDrawBehind {
            rotate(turn * 360f, c) {
                repeat(5) { i ->
                    val wave = (turn * 2f + i / 5f) % 1f
                    rotate(i * 72f, c) { drawPath(petal, color.copy(alpha = 0.3f + 0.7f * wave)) }
                }
            }
        }
    })
}

/** A poster rises and fades in the first time it is shown, and stays put when scrolled back to. */
@Composable
fun Modifier.aniEntrance(): Modifier {
    // TV: cards just appear; fading each one in while scrolling dropped frames.
    if (com.ansu.anime.ui.tv.rememberIsTv()) return this
    var shown by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (shown) 1f else 0f) }
    LaunchedEffect(Unit) {
        // Already shown: nothing to animate, so scrolling back costs no frames.
        if (progress.value == 1f) return@LaunchedEffect
        shown = true
        progress.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    }
    return graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 18.dp.toPx()
        scaleX = 0.94f + 0.06f * p
        scaleY = scaleX
    }
}
