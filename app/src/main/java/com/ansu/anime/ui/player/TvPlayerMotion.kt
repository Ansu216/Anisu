package com.ansu.anime.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/** The episode picture grows from the middle to fill the screen, then dissolves into what is underneath. */
@Composable
internal fun TvPlayTransition(image: String?) {
    if (image == null) return
    val grow = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    var done by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        grow.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        delay(150)
        fade.animateTo(0f, tween(400))
        done = true
    }
    if (done) return
    AsyncImage(
        image,
        null,
        Modifier.fillMaxSize().graphicsLayer {
            val scale = 0.3f + 0.7f * grow.value
            scaleX = scale
            scaleY = scale
            alpha = fade.value
            // One picture, nothing overlapping: fade it without a full-screen offscreen buffer.
            compositingStrategy = CompositingStrategy.ModulateAlpha
            val round = 1f - grow.value
            clip = round > 0f
            if (clip) shape = RoundedCornerShape((round * 40).dp)
        },
        contentScale = ContentScale.Crop,
    )
}

/** One seek from the remote: [count] changes on every step so the animation restarts. */
internal data class SeekPulse(val count: Int, val forward: Boolean, val step: Long)

/** Time bubble over a bar, with ripples on the side being sought towards. Faster steps ripple wider. */
@Composable
internal fun TvSeekPreview(pulse: SeekPulse, positionMs: Long, durationMs: Long) {
    var visible by remember { mutableStateOf(false) }
    val ripple = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(pulse.count) {
        visible = true
        pop.snapTo(1.25f)
        pop.animateTo(1f, spring(dampingRatio = 0.5f))
        delay(900)
        visible = false
    }
    LaunchedEffect(pulse.count) {
        ripple.snapTo(0f)
        ripple.animateTo(1f, tween(500))
    }
    if (!visible || durationMs <= 0L) return
    val seconds = positionMs / 1000
    val time = "%d:%02d".format(seconds / 60, seconds % 60)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val centre = Offset(size.width * if (pulse.forward) 0.82f else 0.18f, size.height / 2)
                val reach = 90.dp.toPx() * (1f + pulse.step / 60_000f)
                val line = Stroke(3.dp.toPx())
                fun DrawScope.ring(lag: Float) {
                    val t = (ripple.value - lag).coerceIn(0f, 1f)
                    if (t > 0f && t < 1f) drawCircle(Color.White, reach * t, centre, alpha = 0.5f * (1f - t), style = line)
                }
                onDrawBehind {
                    ring(0f)
                    ring(0.25f)
                }
            },
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 48.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                (if (pulse.forward) "+" else "-") + "${pulse.step / 1000}s   " + time,
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            )
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.25f))) {
                Box(Modifier.fillMaxWidth((positionMs.toFloat() / durationMs).coerceIn(0f, 1f)).height(6.dp).background(Color.White))
            }
        }
    }
}
