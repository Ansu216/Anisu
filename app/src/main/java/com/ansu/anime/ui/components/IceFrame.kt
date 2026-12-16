package com.ansu.anime.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import kotlin.math.PI
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.composed
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ansu.anime.data.prefs.PosterFrameStyle

/**
 * The winter frame for vertical posters: a thin uneven ice border all round, a thicker crystal patch with a
 * snowflake in the top-left corner, and a small gift in the bottom-left corner. It draws on top of the poster
 * (so put it before `.clip(...)` is fine, it follows the poster's own rounded corners) and does nothing when
 * the poster frame is Off. Everything is measured against a 200 x 300 poster, so it scales to any size.
 */
fun Modifier.iceFrame(corner: Dp = 12.dp): Modifier = composed {
    // The chosen Christmas poster frame (Developer options > Poster frame); nothing when it is Off.
    when (LocalPosterFrame.current) {
        PosterFrameStyle.Off -> Modifier
        PosterFrameStyle.Candy -> Modifier.candyFrame(corner)
        PosterFrameStyle.Glass -> Modifier.glassFrame(corner)
        PosterFrameStyle.Ice -> Modifier.classicIceFrame(corner)
    }
}

private fun Modifier.classicIceFrame(corner: Dp): Modifier = composed {
    // "Cracking ice": a long press on the poster cracks the ice. The press is only watched, never consumed.
    val crackOn = christmasFxOn("crack")
    val crack = remember { Animatable(0f) }
    val crackFade = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val watch = if (crackOn) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (awaitLongPressOrCancellation(down.id) != null) {
                    scope.launch {
                        crackFade.snapTo(0f)
                        crack.snapTo(0f)
                        crack.animateTo(1f, tween(650))
                        crackFade.animateTo(1f, tween(1100))
                    }
                }
            }
        }
    } else Modifier
    watch.drawWithCache {
        val s = size.width / 200f
        val w = size.width
        val h = size.height
        fun p(x: Float, y: Float) = Offset(x * s, y * s)

        // Thin ice ring: the poster's rounded outline minus a wobbly inner edge.
        val ring = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(corner.toPx())))
            var seed = (w * 31f + h * 17f).toInt().coerceAtLeast(1)
            fun r(): Float { seed = (seed * 9301 + 49297) % 233280; return seed / 233280f }
            fun off() = (5f + r() * 2.6f) * s
            val pts = ArrayList<Offset>()
            val step = 7f * s
            var x = 14f * s
            while (x <= w - 14f * s) { pts += Offset(x, off()); x += step }
            var y = 14f * s
            while (y <= h - 14f * s) { pts += Offset(w - off(), y); y += step }
            x = w - 14f * s
            while (x >= 14f * s) { pts += Offset(x, h - off()); x -= step }
            y = h - 14f * s
            while (y >= 14f * s) { pts += Offset(off(), y); y -= step }
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
            close()
        }
        val iceBrush = Brush.linearGradient(
            listOf(Color.White, Color(0xFFCFEAFF), Color(0xFF8FC8F5), Color(0xFFE8F6FF)),
            start = Offset.Zero, end = Offset(w, h),
        )
        val thickBrush = Brush.linearGradient(
            listOf(Color.White, Color(0xFFB9E0FF), Color(0xFF6FB2EA)),
            start = Offset.Zero, end = p(90f, 90f),
        )
        // Thicker crystal patch in the top-left corner, jagged on its inner side.
        val patch = Path().apply {
            moveTo(0f, 6f * s)
            quadraticBezierTo(0f, 0f, 8f * s, 0f)
            val pts = listOf(
                70f to 0f, 58f to 7f, 62f to 12f, 46f to 16f, 47f to 24f, 34f to 28f,
                30f to 38f, 20f to 41f, 21f to 52f, 10f to 58f, 11f to 70f, 0f to 86f,
            )
            pts.forEach { (x, y) -> lineTo(x * s, y * s) }
            close()
        }
        val facets = listOf(46f to 16f, 34f to 28f, 20f to 41f, 11f to 70f)

        // Crack lines: seven jagged branches out of the middle, drawn a little further as the crack grows.
        val cracks = List(7) { k ->
            var seed = k * 977 + 13
            fun r(): Float { seed = (seed * 9301 + 49297) % 233280; return seed / 233280f - 0.5f }
            val ang = (k * 51f + r() * 30f) * (PI.toFloat() / 180f)
            val reach = maxOf(w, h) * 0.75f
            val cx = w / 2f
            val cy = h / 2f
            List(9) { j ->
                val f = j / 8f
                val jitter = r() * 14f * s * (if (j == 0) 0f else 1f)
                Offset(
                    cx + kotlin.math.cos(ang) * reach * f - kotlin.math.sin(ang) * jitter,
                    cy + kotlin.math.sin(ang) * reach * f + kotlin.math.cos(ang) * jitter,
                )
            }
        }

        onDrawWithContent {
            drawContent()
            drawPath(ring, iceBrush, alpha = 0.92f)
            drawRoundRect(
                Color.White.copy(alpha = 0.7f), Offset.Zero, Size(w, h), CornerRadius(corner.toPx()),
                style = Stroke(width = 0.8f * s),
            )
            drawPath(patch, thickBrush)
            facets.forEach { (x, y) -> drawLine(Color.White.copy(alpha = 0.7f), Offset.Zero, p(x, y), 0.9f * s) }
            drawPath(patch, Color.White.copy(alpha = 0.9f), style = Stroke(width = 1f * s))

            // Snowflake on the corner: six arms with two pairs of branches.
            val c = p(6f, 6f)
            for (k in 0 until 6) {
                rotate(60f * k, pivot = c) {
                    val sw = 1.6f * s
                    drawLine(Color.White, c, c + Offset(0f, -15f * s), sw, StrokeCap.Round)
                    drawLine(Color.White, c + Offset(0f, -9f * s), c + Offset(-4f * s, -13f * s), sw, StrokeCap.Round)
                    drawLine(Color.White, c + Offset(0f, -9f * s), c + Offset(4f * s, -13f * s), sw, StrokeCap.Round)
                    drawLine(Color.White, c + Offset(0f, -5f * s), c + Offset(-3f * s, -8f * s), sw, StrokeCap.Round)
                    drawLine(Color.White, c + Offset(0f, -5f * s), c + Offset(3f * s, -8f * s), sw, StrokeCap.Round)
                }
            }
            drawCircle(Color.White, 2.2f * s, c)

            // Gift in the bottom-left corner.
            val gold = Color(0xFFFFE9A8)
            drawRoundRect(Color(0xFFE0344B), p(10f, 273f), Size(30f * s, 25f * s), CornerRadius(3f * s))
            drawRoundRect(Color(0xFFF25A6E), p(10f, 273f), Size(30f * s, 7f * s), CornerRadius(2f * s))
            drawRect(gold, p(22f, 273f), Size(6f * s, 25f * s))
            drawRect(gold.copy(alpha = 0.9f), p(10f, 283f), Size(30f * s, 5f * s))
            val bow = Path().apply {
                moveTo(25f * s, 273f * s)
                cubicTo(16f * s, 262f * s, 11f * s, 271f * s, 25f * s, 273f * s)
                moveTo(25f * s, 273f * s)
                cubicTo(34f * s, 262f * s, 39f * s, 271f * s, 25f * s, 273f * s)
            }
            drawPath(bow, gold)
            drawPath(bow, Color(0xFFE0B94C), style = Stroke(width = 0.8f * s))
            drawCircle(Color(0xFFF4C542), 2.4f * s, p(25f, 273f))

            val grow = crack.value
            val vis = 1f - crackFade.value
            if (grow > 0f && vis > 0f) {
                cracks.forEach { line ->
                    val upTo = grow * (line.size - 1)
                    for (j in 0 until line.size - 1) {
                        if (j >= upTo) break
                        val part = (upTo - j).coerceAtMost(1f)
                        val a = line[j]
                        val b = line[j + 1]
                        val end = Offset(a.x + (b.x - a.x) * part, a.y + (b.y - a.y) * part)
                        drawLine(Color(0xFF3B6FA0).copy(alpha = 0.55f * vis), a, end, 2.2f * s, StrokeCap.Round)
                        drawLine(Color.White.copy(alpha = 0.95f * vis), a, end, 1.1f * s, StrokeCap.Round)
                    }
                }
            }
        }
    }
}
