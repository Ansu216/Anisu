package com.ansu.anime.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** The four sketched Christmas tab icons, in bar order: Home, Search, Schedule, My Space. */
@Composable
fun ChristmasNavIcon(index: Int, tint: Color, label: String, modifier: Modifier = Modifier) {
    Canvas(modifier.semantics { contentDescription = label }) {
        val u = size.minDimension / 24f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        val line = Stroke(1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun path(vararg p: Float, close: Boolean = false) = Path().apply {
            moveTo(p[0] * u, p[1] * u)
            for (i in 2 until p.size step 2) lineTo(p[i] * u, p[i + 1] * u)
            if (close) close()
        }
        fun stroke(vararg p: Float, close: Boolean = false) = drawPath(path(*p, close = close), tint, style = line)
        fun fill(vararg p: Float) = drawPath(path(*p, close = true), tint)
        when (index) {
            0 -> { // house with a snowy roof and icicles, chimney on the right
                stroke(4f, 12f, 4f, 22f, 9.5f, 22f, 9.5f, 16f, 14.5f, 16f, 14.5f, 22f, 20f, 22f, 20f, 12f)
                stroke(17f, 6.5f, 17f, 3.5f, 20f, 3.5f, 20f, 9f)
                stroke(1.5f, 11f, 12f, 2.5f, 22.5f, 11f, 21f, 13f, 12f, 6f, 3f, 13f, close = true)
                fill(5f, 11.5f, 6.8f, 10f, 5.8f, 15f)
                fill(15.5f, 8.7f, 17.3f, 10f, 16.4f, 13f)
                fill(18f, 10.6f, 19.6f, 11.9f, 18.8f, 16f)
            }
            1 -> { // magnifier with a holly sprig
                drawCircle(tint, 7f * u, o(9f, 9f), style = line)
                stroke(14f, 14f, 17.5f, 17.5f)
                fill(18f, 17f, 19f, 13.5f, 20.3f, 14.8f, 22.5f, 13.5f, 21.5f, 16.5f)
                fill(18.5f, 18.5f, 21f, 17.8f, 21.8f, 19.3f, 24f, 20f, 21f, 21.3f)
                drawCircle(tint, 1.4f * u, o(15.8f, 20f))
                drawCircle(tint, 1.4f * u, o(18.5f, 21.3f))
            }
            2 -> { // calendar with a star on top and a tree inside
                stroke(3f, 7f, 21f, 7f, 21f, 23f, 3f, 23f, close = true)
                stroke(3f, 10f, 21f, 10f)
                val star = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 4.2f else 1.9f
                    val a = Math.toRadians(-90.0 + i * 36).toFloat()
                    val x = (12f + r * cos(a)) * u
                    val y = (4.5f + r * sin(a)) * u
                    if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                }
                star.close()
                drawPath(star, tint, style = Stroke(1.2f * u, join = StrokeJoin.Round))
                fill(12f, 11.5f, 15f, 15.5f, 13.5f, 15.5f, 16.5f, 19.5f, 7.5f, 19.5f, 10.5f, 15.5f, 9f, 15.5f)
                fill(11f, 19f, 13f, 19f, 13f, 21.5f, 11f, 21.5f)
            }
            else -> { // person in a Santa hat
                drawCircle(tint, 4.2f * u, o(10.5f, 11f), style = line)
                drawPath(
                    Path().apply {
                        moveTo(3f * u, 22f * u)
                        cubicTo(4f * u, 15.5f * u, 20f * u, 15.5f * u, 21f * u, 22f * u)
                        close()
                    },
                    tint,
                    style = line,
                )
                fill(6f, 7.5f, 9f, 2.5f, 14f, 1.5f, 18.5f, 6f, 19.5f, 10f, 15.5f, 8f)
                stroke(5.5f, 8f, 15f, 8f)
                drawCircle(tint, 2f * u, o(19.3f, 10.5f))
            }
        }
    }
}

/**
 * Icicle clusters under the nav bar at the three spots marked on the sketch: the left end, just right of
 * Search, and the right end. Each icicle starts on the bar's real bottom edge, following the rounded ends.
 */
fun Modifier.navBarIcicles(roundness: Float): Modifier = drawWithContent {
    drawContent()
    val radius = size.height * (roundness.coerceIn(0f, 1f) / 2f).coerceAtMost(0.49f)
    cluster(0.06f, radius)
    cluster(0.44f, radius)
    cluster(0.94f, radius)
}

private fun DrawScope.cluster(at: Float, radius: Float) {
    val d = density
    // offset from the cluster's centre, width, length (dp)
    val icicles = listOf(Triple(-9f, 5f, 8f), Triple(-3f, 7f, 14f), Triple(4f, 5f, 10f), Triple(9f, 4f, 6f))
    fun edge(x: Float): Float {
        val inset = minOf(x, size.width - x)
        if (inset >= radius) return size.height
        val dx = radius - inset.coerceAtLeast(0f)
        return size.height - radius + sqrt((radius * radius - dx * dx).coerceAtLeast(0f))
    }
    icicles.forEach { (dx, w, len) ->
        val left = size.width * at + (dx - w / 2f) * d
        val right = left + w * d
        val tipX = (left + right) / 2f
        val tipY = edge(tipX) + len * d
        val p = Path().apply {
            moveTo(left, edge(left) - d)
            lineTo(right, edge(right) - d)
            quadraticTo(tipX + d, edge(tipX) + len * d * 0.35f, tipX, tipY)
            quadraticTo(tipX - d, edge(tipX) + len * d * 0.35f, left, edge(left) - d)
            close()
        }
        drawPath(p, Brush.verticalGradient(listOf(Color.White, Color(0xFF9FD0F5)), edge(tipX), tipY))
    }
}
