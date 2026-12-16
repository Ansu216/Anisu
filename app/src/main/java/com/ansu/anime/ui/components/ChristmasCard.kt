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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** True while the "Christmas list cards" developer option is on. Provided once, at the root of the nav graph. */
val LocalChristmasCards = staticCompositionLocalOf { false }

private val BulbColors = listOf(Color(0xFFFF4D4D), Color(0xFF4DDB7A), Color(0xFFFFD54A), Color(0xFF5AB8FF))

/**
 * The Christmas look for a list-view card: a string of twinkling fairy lights along the top edge and a snow drift
 * that rises toward the right-hand corner with a pine and two candy canes standing on it (the falling snow was taken out as too busy).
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

        // A pine on the drift's high end: ragged, drooping boughs, built once per size.
        val treeX = w - 24f * d
        val treeBase = driftTop(treeX) + 1f * d
        val treeH = 40f * d
        val treeTop = treeBase - treeH
        val tiers = 5
        val boughs = (0 until tiers).map { k ->
            val top = treeTop + treeH * 0.15f * k
            val bottom = treeTop + treeH * (0.30f + 0.145f * k)
            val half = (4.5f + 2.4f * k) * d
            Path().apply {
                moveTo(treeX, top)
                quadraticBezierTo(treeX + half * 0.35f, bottom - 4f * d, treeX + half, bottom)
                // Jagged needle tips along the underside, right to left.
                val teeth = 4 + k * 2
                for (i in 1..teeth) {
                    val x = treeX + half - 2f * half * i / teeth
                    lineTo(x + half / teeth, bottom - (2.6f + i % 2) * d)
                    lineTo(x, bottom + (if (i % 2 == 0) 1.2f else -0.2f) * d)
                }
                quadraticBezierTo(treeX - half * 0.35f, bottom - 4f * d, treeX, top)
                close()
            }
        }
        val needleBrush = Brush.horizontalGradient(
            listOf(Color(0xFF2F6B45), Color(0xFF1D4D33), Color(0xFF0F3022)),
            startX = treeX - 14f * d, endX = treeX + 14f * d,
        )

        // Candy canes standing in the snow: white hooked stick with red stripes. [dir] is the way the hook turns.
        fun cane(x: Float, height: Float, dir: Float): Pair<Path, Path> {
            val base = driftTop(x) + 3f * d
            val r = 4f * d
            val stick = Path().apply {
                moveTo(x, base)
                lineTo(x, base - height + r)
                cubicTo(x, base - height - r * 0.35f, x + dir * r * 2f, base - height - r * 0.35f, x + dir * r * 2f, base - height + r * 1.3f)
            }
            val measure = PathMeasure().apply { setPath(stick, false) }
            val stripes = Path()
            var at = 2f * d
            while (at < measure.length) {
                measure.getSegment(at, (at + 2.6f * d).coerceAtMost(measure.length), stripes, true)
                at += 5.4f * d
            }
            return stick to stripes
        }
        val canes = listOf(cane(w - 52f * d, 22f * d, -1f), cane(w - 43f * d, 15f * d, 1f))

        onDrawWithContent {
            drawContent()

            drawPath(driftPath, driftBrush)
            drawPath(
                Path().apply {
                    var x = w * 0.28f
                    moveTo(x, h)
                    while (x <= w) { lineTo(x, driftTop(x)); x += 4f * d }
                },
                Color.White.copy(alpha = 0.9f), style = Stroke(width = 1.2f * d),
            )

            // Candy canes, then the pine.
            canes.forEach { (stick, stripes) ->
                drawPath(stick, Color(0xFFF4F4F4), style = Stroke(width = 3f * d, cap = StrokeCap.Round))
                drawPath(stripes, Color(0xFFC62836), style = Stroke(width = 3f * d))
            }
            drawRect(Color(0xFF5A3A26), Offset(treeX - 2f * d, treeBase - 6f * d), Size(4f * d, 7f * d))
            // Bottom bough first, so each one above overlaps it.
            for (k in boughs.indices.reversed()) {
                drawPath(boughs[k], needleBrush)
                val y = treeTop + treeH * (0.30f + 0.145f * k)
                val half = (4.5f + 2.4f * k) * d
                // A little settled snow on the outer tips.
                val frost = Color.White.copy(alpha = 0.75f)
                drawLine(frost, Offset(treeX - half + d, y - d), Offset(treeX - half * 0.55f, y - 3.5f * d), 1.1f * d, StrokeCap.Round)
                drawLine(frost, Offset(treeX + half - d, y - d), Offset(treeX + half * 0.55f, y - 3.5f * d), 1.1f * d, StrokeCap.Round)
            }
            // Small warm lights and a slim star.
            listOf(-1f to 0.34f, 3f to 0.47f, -5f to 0.62f, 2f to 0.68f, 8f to 0.78f, -2f to 0.82f).forEach { (dx, dy) ->
                val c = Offset(treeX + dx * d, treeTop + treeH * dy)
                drawCircle(Color(0xFFFFC866).copy(alpha = 0.3f), 2.4f * d, c)
                drawCircle(Color(0xFFFFE2A8), 0.9f * d, c)
            }
            drawLine(Color(0xFFFFD873), Offset(treeX, treeTop - 4f * d), Offset(treeX, treeTop + 2f * d), 1.2f * d, StrokeCap.Round)
            drawLine(Color(0xFFFFD873), Offset(treeX - 2.8f * d, treeTop - 1f * d), Offset(treeX + 2.8f * d, treeTop - 1f * d), 1.2f * d, StrokeCap.Round)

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
