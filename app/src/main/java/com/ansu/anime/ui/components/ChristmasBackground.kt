package com.ansu.anime.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.sin

private val Red = Color(0xFFD63447)
private val Green = Color(0xFF2E9E5B)
private val Gold = Color(0xFFFFD54A)
private val Skin = Color(0xFFF6C7A1)
private val Fur = Color(0xFF9B6A43)

private fun tri(vararg p: Float) = Path().apply {
    moveTo(p[0], p[1])
    for (i in 2 until p.size step 2) lineTo(p[i], p[i + 1])
    close()
}

/** Everything below is drawn around (0, 0) with radius [r]. Kinds: 2 gift, 3 cherries, 4 star, 6 elf. */
fun DrawScope.drawChristmasItem(kind: Int, r: Float, a: Float) {
    fun o(x: Float, y: Float) = Offset(x * r, y * r)
    fun box(c: Color, x: Float, y: Float, w: Float, h: Float) =
        drawRoundRect(c.copy(alpha = a), o(x, y), Size(w * r, h * r), CornerRadius(r * 0.1f))
    fun dot(c: Color, rad: Float, x: Float, y: Float) = drawCircle(c.copy(alpha = a), rad * r, o(x, y))
    fun shape(c: Color, vararg p: Float) = drawPath(tri(*FloatArray(p.size) { p[it] * r }), c.copy(alpha = a))
    fun line(c: Color, x1: Float, y1: Float, x2: Float, y2: Float, w: Float) =
        drawLine(c.copy(alpha = a), o(x1, y1), o(x2, y2), w * r, StrokeCap.Round)
    when (kind) {
        2 -> {
            box(Red, -0.75f, -0.35f, 1.5f, 1.25f)
            box(Color(0xFFE8556A), -0.85f, -0.55f, 1.7f, 0.35f)
            box(Gold, -0.15f, -0.55f, 0.3f, 1.45f)
            shape(Gold, 0f, -0.55f, -0.55f, -1f, -0.5f, -0.55f)
            shape(Gold, 0f, -0.55f, 0.55f, -1f, 0.5f, -0.55f)
        }
        3 -> {
            line(Green, -0.45f, 0.35f, 0.05f, -0.8f, 0.1f)
            line(Green, 0.5f, 0.25f, 0.05f, -0.8f, 0.1f)
            shape(Green, 0.05f, -0.8f, 0.55f, -1f, 0.95f, -0.65f, 0.5f, -0.5f)
            dot(Red, 0.4f, -0.45f, 0.55f)
            dot(Red, 0.4f, 0.5f, 0.45f)
            dot(Color.White, 0.08f, -0.58f, 0.42f)
            dot(Color.White, 0.08f, 0.37f, 0.32f)
        }
        4 -> shape(
            Gold, 0f, -1f, 0.24f, -0.32f, 0.95f, -0.31f, 0.39f, 0.13f, 0.59f, 0.81f,
            0f, 0.4f, -0.59f, 0.81f, -0.39f, 0.13f, -0.95f, -0.31f, -0.24f, -0.32f,
        )
        6 -> {
            box(Green, -0.35f, 0.05f, 0.7f, 0.6f)
            line(Green, -0.3f, 0.15f, -0.75f, -0.15f, 0.16f)
            line(Green, 0.3f, 0.15f, 0.7f, 0.4f, 0.16f)
            line(Red, -0.18f, 0.65f, -0.3f, 0.95f, 0.18f)
            line(Red, 0.18f, 0.65f, 0.3f, 0.95f, 0.18f)
            box(Gold, -0.35f, 0.45f, 0.7f, 0.1f)
            shape(Skin, -0.35f, -0.3f, -0.72f, -0.5f, -0.3f, -0.1f)
            shape(Skin, 0.35f, -0.3f, 0.72f, -0.5f, 0.3f, -0.1f)
            dot(Skin, 0.36f, 0f, -0.25f)
            dot(Color(0xFF3A241B), 0.045f, -0.13f, -0.26f)
            dot(Color(0xFF3A241B), 0.045f, 0.13f, -0.26f)
            shape(Green, -0.42f, -0.45f, 0.05f, -1.05f, 0.62f, -0.8f, 0.42f, -0.45f)
            dot(Red, 0.11f, 0.64f, -0.78f)
        }
    }
}

/** Santa in his sleigh behind two reindeer, flying left to right. About 170 x 60 units around (0, 0). */
fun DrawScope.drawSleigh(u: Float, t: Float, a: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, y * u)
    fun c(color: Color) = color.copy(alpha = a)
    fun dot(color: Color, r: Float, x: Float, y: Float) = drawCircle(c(color), r * u, o(x, y))
    fun line(color: Color, x1: Float, y1: Float, x2: Float, y2: Float, w: Float) =
        drawLine(c(color), o(x1, y1), o(x2, y2), w * u, StrokeCap.Round)

    // Reins.
    line(Gold, -35f, 0f, 62f, -4f, 0.8f)
    // Sleigh, sack and runner.
    dot(Color(0xFF7A4A2B), 11f, -68f, -5f)
    drawPath(tri(-80f * u, -2f * u, -38f * u, -2f * u, -33f * u, -9f * u, -36f * u, 14f * u, -72f * u, 14f * u), c(Red))
    line(Gold, -80f, 20f, -34f, 20f, 2.5f)
    line(Gold, -34f, 20f, -28f, 13f, 2.5f)
    line(Gold, -68f, 14f, -68f, 20f, 2f)
    line(Gold, -46f, 14f, -46f, 20f, 2f)
    // Santa: coat, face, beard, hat.
    dot(Red, 10f, -49f, -5f)
    dot(Skin, 6f, -48f, -17f)
    dot(Color.White, 5f, -46f, -12f)
    drawPath(tri(-55f * u, -20f * u, -43f * u, -22f * u, -58f * u, -31f * u), c(Red))
    line(Color.White, -55f, -20f, -42f, -22f, 3f)
    dot(Color.White, 2.5f, -58f, -31f)
    // Two reindeer, galloping out of step.
    for ((i, x) in listOf(2f, 48f).withIndex()) {
        val leg = sin(t * 7f + i * 2f) * 6f
        val y = sin(t * 3.5f + i * 2f) * 2.5f
        drawOval(c(Fur), o(x - 14f, y - 6f), Size(28f * u, 13f * u))
        line(Fur, x + 9f, y, x + 16f, y - 11f, 6f)
        dot(Fur, 5.5f, x + 18f, y - 13f)
        dot(Color(0xFF3A241B), 2f, x + 23f, y - 12f)
        line(Color(0xFFE5C9A0), x + 16f, y - 17f, x + 11f, y - 27f, 1.6f)
        line(Color(0xFFE5C9A0), x + 13f, y - 22f, x + 18f, y - 26f, 1.6f)
        line(Fur, x - 9f, y + 4f, x - 14f - leg, y + 17f, 2.6f)
        line(Fur, x + 9f, y + 4f, x + 14f + leg, y + 17f, 2.6f)
        line(Green, x + 11f, y - 3f, x + 15f, y - 7f, 3f)
    }
}
