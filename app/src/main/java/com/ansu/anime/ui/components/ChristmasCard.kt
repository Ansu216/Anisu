package com.ansu.anime.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** True while the "Christmas list cards" developer option is on. Provided once, at the root of the nav graph. */
val LocalChristmasCards = staticCompositionLocalOf { false }

private val BulbColors = listOf(Color(0xFFFF4D4D), Color(0xFF4DDB7A), Color(0xFFFFD54A), Color(0xFF5AB8FF))
private const val FlakeCount = 16

/**
 * The Christmas look for a list-view card: a string of twinkling fairy lights along the top edge, snow falling
 * inside the card, a snow drift that rises toward the right-hand corner with a tiny tree standing on it.
 * It draws on top of the card's content and does nothing when [LocalChristmasCards] is off. Put it after the
 * card's own `.clip(...)` so the snow stays inside the rounded corners.
 *
 * One looping clock drives everything and is only read while drawing, so a list of these cards never
 * recomposes for the animation. Every motion is a whole number of cycles per loop, so it never jumps.
 */
fun Modifier.christmasCard(cornerRadius: Dp = 16.dp): Modifier = composed {
    if (!LocalChristmasCards.current) return@composed Modifier
    val clock = rememberInfiniteTransition(label = "christmasCard")
    val t by clock.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    Modifier.drawWithCache {
        val w = size.width
        val h = size.height
        val d = density
        val drift = (h * 0.26f).coerceAtMost(46f * d)

        // Snow drift: low on the left of the card, rising toward the right (as sketched), a little lumpy.
        fun driftTop(x: Float): Float {
            val u = ((x - w * 0.28f) / (w * 0.72f)).coerceIn(0f, 1f)
            val rise = u * u * (3f - 2f * u)
            val lumps = sin(x / (11f * d)) * 1.6f * d + sin(x / (5.3f * d)) * 0.9f * d
            return h - rise * drift - 2f * d * (if (u > 0f) 1f else 0f) + (if (u > 0f) lumps else 0f)
        }
        val driftPath = Path().apply {
            moveTo(w * 0.28f, h)
            var x = w * 0.28f
            while (x <= w) { lineTo(x, driftTop(x)); x += 4f * d }
            lineTo(w, driftTop(w))
            lineTo(w, h)
            close()
        }
        val driftBrush = Brush.verticalGradient(
            listOf(Color.White, Color(0xFFDCEBFA)),
            startY = h - drift, endY = h,
        )

        // Fairy lights: a sagging wire along the top edge with a bulb under each dip.
        val bulbs = 9
        val sag = 5f * d
        val wire = Path().apply {
            moveTo(0f, 1f * d)
            for (i in 0 until bulbs) {
                val x0 = w * i / bulbs
                val x1 = w * (i + 1) / bulbs
                quadraticBezierTo((x0 + x1) / 2f, 1f * d + sag * 2f, x1, 1f * d)
            }
        }

        // A tiny tree on the drift's high end.
        val treeX = w - 20f * d
        val treeBase = driftTop(treeX) + 1f * d
        val treeH = 22f * d
        val tree = Path().apply {
            val tiers = 3
            for (k in 0 until tiers) {
                val top = treeBase - treeH + treeH * 0.62f * k / tiers
                val bottom = treeBase - treeH * 0.2f + treeH * 0.2f * k / tiers - treeH * 0.1f * (tiers - 1 - k) / tiers
                val half = (5f + 3.2f * k) * d
                moveTo(treeX, top)
                lineTo(treeX + half, bottom + 2f * d)
                lineTo(treeX - half, bottom + 2f * d)
                close()
            }
        }

        // Falling flakes: fixed seeds, so every card has the same snowfall but the clock keeps it moving.
        val seeds = List(FlakeCount) { i ->
            val a = ((i * 7919) % 97) / 97f
            val b = ((i * 104729) % 89) / 89f
            floatArrayOf(a, b, 1f + (i % 3), 1.2f + (i % 4) * 0.7f)
        }

        onDrawWithContent {
            drawContent()

            // Falling snow, drawn under the drift so it lands in it.
            seeds.forEach { s ->
                val k = s[2]
                val y = (((t * k + s[1]) % 1f) * (h + 10f * d)) - 5f * d
                val x = s[0] * w + sin(((t * k + s[1]) * 2f * PI).toFloat()) * 5f * d
                drawCircle(Color.White.copy(alpha = 0.85f), s[3] * d, Offset(x, y))
            }

            drawPath(driftPath, driftBrush)
            drawPath(
                Path().apply {
                    var x = w * 0.28f
                    moveTo(x, h)
                    while (x <= w) { lineTo(x, driftTop(x)); x += 4f * d }
                },
                Color.White.copy(alpha = 0.9f), style = Stroke(width = 1.2f * d),
            )

            // Tree: green tiers, a gold star and a couple of baubles.
            drawPath(tree, Color(0xFF2E9E5B))
            drawCircle(Color(0xFFFFD54A), 2.2f * d, Offset(treeX, treeBase - treeH - 1f * d))
            drawCircle(Color(0xFFFF4D4D), 1.2f * d, Offset(treeX - 2.5f * d, treeBase - treeH * 0.45f))
            drawCircle(Color(0xFF5AB8FF), 1.2f * d, Offset(treeX + 3f * d, treeBase - treeH * 0.25f))

            // Lights last, so they sit on top of the banner.
            drawPath(wire, Color.Black.copy(alpha = 0.55f), style = Stroke(width = 1f * d))
            for (i in 0 until bulbs) {
                val cx = w * (i + 0.5f) / bulbs
                val cy = 1f * d + sag
                val glow = (0.55f + 0.45f * sin(((t * 4f + i.toFloat() / bulbs) * 2f * PI).toFloat())).coerceIn(0.2f, 1f)
                val c = BulbColors[i % BulbColors.size]
                drawCircle(c.copy(alpha = 0.25f * glow), 6f * d, Offset(cx, cy + 3f * d))
                drawCircle(c.copy(alpha = glow), 2.6f * d, Offset(cx, cy + 3f * d))
            }
        }
    }
}
