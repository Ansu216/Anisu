package com.ansu.anime.ui.components

import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import androidx.compose.ui.graphics.StrokeJoin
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
    fun c(color: Color) = color.copy(alpha = a)
    fun path(color: Color, build: Path.() -> Unit) = drawPath(Path().apply(build), c(color))
    fun curve(color: Color, w: Float, build: Path.() -> Unit) =
        drawPath(Path().apply(build), c(color), style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
    fun dot(color: Color, r: Float, x: Float, y: Float) = drawCircle(c(color), r, Offset(x, y))
    val flap = sin(t * 7f - 2f) * 3.5f
    scale(u, u, Offset.Zero) {
        curve(Gold, 0.9f) { moveTo(-37f, -9f); quadraticTo(10f, 8f + flap, 63f, -8f) }
        // Sack, then Santa leaning forward with a hat that flaps behind.
        path(Color(0xFF7A4A2B)) { moveTo(-70f, -6f); cubicTo(-86f, -16f, -76f, -30f, -66f, -24f); cubicTo(-56f, -30f, -48f, -14f, -58f, -5f); close() }
        path(Red) { moveTo(-55f, -4f); cubicTo(-58f, -20f, -42f, -22f, -41f, -4f); close() }
        dot(Skin, 5.5f, -47f, -19f)
        path(Color.White) { moveTo(-52f, -18f); quadraticTo(-47f, -5f, -41f, -18f); quadraticTo(-47f, -14f, -52f, -18f); close() }
        path(Red) { moveTo(-52f, -22f); quadraticTo(-48f, -33f, -42f, -22f); close() }
        curve(Red, 4f) { moveTo(-47f, -28f); quadraticTo(-55f, -31f, -60f, -24f + flap) }
        dot(Color.White, 2.6f, -61f, -23f + flap)
        curve(Color.White, 3f) { moveTo(-52f, -22f); lineTo(-42f, -22f) }
        curve(Red, 4f) { moveTo(-46f, -10f); lineTo(-37f, -9f) }
        // Sleigh with a curled front, trim and runner.
        path(Red) { moveTo(-76f, -12f); cubicTo(-64f, 2f, -46f, 2f, -34f, -8f); cubicTo(-22f, -18f, -20f, -2f, -30f, -1f); cubicTo(-28f, 18f, -76f, 20f, -76f, -12f); close() }
        curve(Gold, 1.8f) { moveTo(-76f, -12f); cubicTo(-64f, 2f, -46f, 2f, -34f, -8f); cubicTo(-22f, -18f, -20f, -2f, -30f, -1f) }
        curve(Gold, 2.4f) { moveTo(-80f, 17f); lineTo(-30f, 17f); cubicTo(-16f, 17f, -16f, 4f, -24f, 7f) }
        curve(Gold, 1.6f) { moveTo(-66f, 10f); lineTo(-68f, 17f); moveTo(-42f, 11f); lineTo(-40f, 17f) }
        // Two reindeer with jointed legs, galloping out of step.
        for ((i, x) in listOf(4f, 50f).withIndex()) {
            // The second reindeer runs a beat behind the leader.
            val phase = t * 9f - i * 1.5f
            translate(x, sin(phase) * 3f) {
                rotate(cos(phase) * 4f, Offset.Zero) {
                for ((hip, offset) in listOf(-6f to 3.3f, 10f to 0.7f, -9f to 2.6f, 7f to 0f)) {
                    val swing = sin(phase + offset)
                    val lift = maxOf(0f, cos(phase + offset))
                    curve(Fur, 2.6f) {
                        moveTo(hip, 2f)
                        quadraticTo(hip + swing * 5f + (if (hip > 0f) 4f else -4f) * lift, 11f - lift * 3f, hip + swing * 13f, 17f - lift * 8f)
                    }
                }
                path(Fur) { moveTo(-14f, -2f); cubicTo(-12f, -10f, 2f, -5f, 9f, -8f); lineTo(14f, -17f); cubicTo(20f, -21f, 23f, -14f, 27f, -12f); cubicTo(28f, -7f, 20f, -8f, 18f, -8f); cubicTo(17f, 9f, -12f, 10f, -14f, -2f); close() }
                curve(Color(0xFFE5C9A0), 1.3f) { moveTo(16f, -18f); quadraticTo(8f, -23f, 12f, -31f); moveTo(12f, -23f); lineTo(7f, -28f); moveTo(16f, -18f); quadraticTo(20f, -24f, 18f, -30f); moveTo(19f, -24f); lineTo(23f, -27f) }
                curve(Fur, 2.5f) { moveTo(14f, -17f); lineTo(10f, -19f) }
                curve(Green, 2.6f) { moveTo(9f, -8f); lineTo(17f, -4f) }
                dot(Color(0xFF1E120C), 1.2f, 19f, -15f)
                dot(if (i == 1) Red else Color(0xFF3A241B), 2.2f, 27f, -11f)
                dot(Gold, 1.6f, 13f, -4f + sin(phase - 2f))
                }
            }
        }
    }
}
