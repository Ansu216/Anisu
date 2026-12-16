package com.ansu.anime.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.sin

private const val TAU = (2.0 * PI).toFloat()

/** Night sky with three slowly waving aurora curtains, twinkling stars and a snowy hill with two candy canes. */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "aurora").animateFloat(
        0f, 1f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart), label = "t",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val d = density
        drawRect(Brush.verticalGradient(listOf(Color(0xFF020611), Color(0xFF07182B), Color(0xFF0B1424))))

        // Each curtain is a row of soft vertical rays whose foot follows a moving wave.
        fun curtain(color: Color, base: Float, tall: Float, phase: Float) {
            val step = 5f * d
            var x = 0f
            while (x <= w) {
                val u = x / w
                val foot = h * base + sin(u * TAU * 1.2f + t * TAU + phase) * h * 0.045f +
                    sin(u * TAU * 2.7f - t * TAU + phase) * h * 0.018f
                val len = h * tall * (0.75f + 0.25f * sin(u * TAU * 5f + t * TAU * 2f + phase))
                drawLine(
                    Brush.verticalGradient(
                        0f to Color.Transparent, 0.8f to color.copy(alpha = 0.3f), 1f to Color.Transparent,
                        startY = foot - len, endY = foot + 14f * d,
                    ),
                    Offset(x, foot - len), Offset(x, foot + 14f * d), strokeWidth = step * 1.6f,
                )
                x += step
            }
        }
        curtain(Color(0xFF8A5CFF), 0.34f, 0.24f, 2.1f)
        curtain(Color(0xFF35F2A0), 0.40f, 0.28f, 0f)
        curtain(Color(0xFF38C8FF), 0.46f, 0.18f, 4.2f)

        for (i in 0 until 60) {
            val p = Offset((i * 0.618034f % 1f) * w, (i * 0.381966f * 1.7f % 1f) * h * 0.75f)
            val a = 0.35f + 0.55f * sin(t * TAU * 3f + i).coerceAtLeast(0f)
            drawCircle(Color.White.copy(alpha = a), (0.6f + (i % 3) * 0.4f) * d, p)
        }

        drawPath(
            Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.28f, h * 0.84f, w * 0.55f, h * 0.95f, w, h * 0.87f)
                lineTo(w, h); lineTo(0f, h); close()
            },
            Brush.verticalGradient(listOf(Color(0xFFEAF4FF), Color(0xFF9FBCDD)), startY = h * 0.86f, endY = h),
        )
        cane(w * 0.12f, h * 0.90f, 54f * d, 1f)
        cane(w * 0.88f, h * 0.91f, 46f * d, -1f)
    }
}

private fun DrawScope.cane(x: Float, base: Float, height: Float, dir: Float) {
    val r = height * 0.18f
    val top = base - height
    val path = Path().apply {
        moveTo(x, base)
        lineTo(x, top + r)
        cubicTo(x, top - r * 0.3f, x + dir * r * 2f, top - r * 0.3f, x + dir * r * 2f, top + r * 1.4f)
    }
    val width = height * 0.13f
    drawPath(path, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width, cap = StrokeCap.Round))
    drawPath(
        path, Color(0xFFD12B3A),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(width, width)),
        ),
    )
}

/** The tree that stands in for the "i": it grows up from the baseline, then its star (the dot) pops on. */
fun DrawScope.drawLetterTree(cx: Float, baseline: Float, height: Float, grow: Float) {
    if (grow <= 0f) return
    val g = grow.coerceAtMost(1.1f)
    val body = height * 0.82f * g
    val half = height * 0.34f * g
    drawRect(Color(0xFF8A5A34), Offset(cx - half * 0.16f, baseline - body * 0.16f), androidx.compose.ui.geometry.Size(half * 0.32f, body * 0.16f))
    for (k in 2 downTo 0) {
        val top = baseline - body + body * 0.24f * k
        val bottom = baseline - body + body * (0.48f + 0.18f * k)
        val wide = half * (0.6f + 0.2f * k)
        drawPath(
            Path().apply {
                moveTo(cx, top)
                lineTo(cx + wide, bottom)
                quadraticBezierTo(cx, bottom - body * 0.07f, cx - wide, bottom)
                close()
            },
            Brush.verticalGradient(listOf(Color(0xFF4FD08A), Color(0xFF146B45)), startY = top, endY = bottom),
        )
    }
    listOf(-0.2f to 0.62f, 0.25f to 0.45f, 0.45f to 0.23f, -0.45f to 0.24f, 0f to 0.33f).forEachIndexed { i, (dx, up) ->
        val c = if (i % 2 == 0) Color(0xFFFF4D5E) else Color(0xFFFFD54A)
        drawCircle(c, height * 0.035f * g, Offset(cx + half * dx, baseline - body * up))
    }
    val pop = ((grow - 0.7f) / 0.3f).coerceIn(0f, 1.2f)
    val star = Offset(cx, baseline - body - height * 0.06f)
    val r = height * 0.14f * pop
    drawCircle(Color(0xFFFFD54A).copy(alpha = 0.3f), r * 1.5f, star)
    drawPath(
        Path().apply {
            moveTo(star.x, star.y - r)
            quadraticBezierTo(star.x, star.y, star.x + r, star.y)
            quadraticBezierTo(star.x, star.y, star.x, star.y + r)
            quadraticBezierTo(star.x, star.y, star.x - r, star.y)
            quadraticBezierTo(star.x, star.y, star.x, star.y - r)
            close()
        },
        Color(0xFFFFE27A),
    )
}
