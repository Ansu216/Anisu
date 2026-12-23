package com.ansu.anime.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.ansu.anime.ui.appearance.AppIcon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * The two colours a launcher icon's opening animation fades between, top to bottom. They are deep, dark tints of the
 * icon's own colours: the pastel of the icon itself would light up a dark screen when the app opens.
 */
internal fun iconBackdropColors(icon: AppIcon): Pair<Color, Color>? = when (icon) {
    AppIcon.DEFAULT -> null
    AppIcon.SAKURA -> Color(0xFF1A0E14) to Color(0xFF2E1322)
    AppIcon.KITTY -> Color(0xFF0D0E13) to Color(0xFF1A1B25)
    AppIcon.CANDY -> Color(0xFF07191A) to Color(0xFF0D332E)
    AppIcon.LAVENDER -> Color(0xFF130E24) to Color(0xFF2A1640)
    AppIcon.PEACH -> Color(0xFF1F120F) to Color(0xFF361A17)
    AppIcon.MIDNIGHT -> Color(0xFF1B2250) to Color(0xFF3B2A6B)
    AppIcon.BREAD -> Color(0xFF1C120B) to Color(0xFF3A2212)
    AppIcon.CHRISTMAS -> Color(0xFF1F060C) to Color(0xFF4A0F1F)
    AppIcon.GOLD -> Color(0xFF1C1505) to Color(0xFF3D2E08)
}

/** The soft light behind the logo: the icon's main colour, kept dim. Midnight already has its own sky. */
private fun glowColor(icon: AppIcon): Color? = when (icon) {
    AppIcon.SAKURA -> Color(0xFFF27AA6)
    AppIcon.KITTY -> Color(0xFFFF96B4)
    AppIcon.CANDY -> Color(0xFF43C6AC)
    AppIcon.LAVENDER -> Color(0xFFB48CFF)
    AppIcon.PEACH -> Color(0xFFFF8F6B)
    AppIcon.BREAD -> Color(0xFFF2A85A)
    AppIcon.CHRISTMAS -> Color(0xFFE02F4A)
    AppIcon.GOLD -> Color(0xFFF4C542)
    else -> null
}

/** What the drifting petals, hearts and sparkles are drawn in: the icon's colours, not white. */
private fun particleColor(icon: AppIcon): Color = when (icon) {
    AppIcon.SAKURA -> Color(0xFFFFB3CB)
    AppIcon.KITTY -> Color(0xFFFF96B4)
    AppIcon.CANDY -> Color(0xFF8DEBD0)
    AppIcon.LAVENDER -> Color(0xFFD9B8FF)
    AppIcon.PEACH -> Color(0xFFFFC48A)
    AppIcon.BREAD -> Color(0xFFFFD9A0)
    AppIcon.GOLD -> Color(0xFFFFE28C)
    else -> Color.White
}

/** Midnight uses gold for its name; every other icon keeps the name white. */
internal val MidnightGold = Color(0xFFFFE28C)

private class Speck(val x: Float, val y: Float, val size: Float, val phase: Float, val fast: Boolean)

/**
 * The moving part of an icon's opening animation, drawn over its gradient: petals for Sakura, hearts for Kitty and
 * Lavender, twinkling sparkles for Candy and Peach, and stars, a moon and a shooting star for Midnight. Everything
 * loops on one clock, and every speed is a whole number of laps so the loop never jumps.
 */
@Composable
internal fun IconBackdrop(icon: AppIcon, modifier: Modifier = Modifier) {
    val colors = iconBackdropColors(icon) ?: return
    val t by rememberInfiniteTransition(label = "iconBackdrop").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "iconBackdropClock",
    )
    val specks = remember(icon) {
        val r = Random(icon.ordinal * 31 + 7)
        List(if (icon == AppIcon.MIDNIGHT) 34 else 18) { Speck(r.nextFloat(), r.nextFloat(), 0.55f + r.nextFloat() * 0.9f, r.nextFloat(), r.nextBoolean()) }
    }
    // Eases in from black instead of switching on, so opening the app in the dark is never a flash.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val fadeIn by animateFloatAsState(if (shown) 1f else 0f, tween(650), label = "iconBackdropFade")
    val particle = particleColor(icon)
    val glow = glowColor(icon)
    Canvas(modifier.graphicsLayer { alpha = fadeIn }) {
        drawRect(Brush.verticalGradient(listOf(colors.first, colors.second)))
        if (glow != null) {
            val centre = Offset(size.width / 2f, size.height * 0.52f)
            val radius = maxOf(size.width, size.height) * 0.62f
            drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.20f), Color.Transparent), center = centre, radius = radius), radius, centre)
        }
        when (icon) {
            AppIcon.SAKURA -> specks.forEach { falling(it, t, particle) }
            AppIcon.KITTY -> specks.forEach { rising(it, t, particle, 0.75f) }
            AppIcon.LAVENDER -> specks.forEach { rising(it, t, particle, 0.8f) }
            AppIcon.CANDY, AppIcon.PEACH, AppIcon.CHRISTMAS, AppIcon.GOLD -> specks.forEach { twinkle(it, t, particle) }
            AppIcon.MIDNIGHT -> {
                specks.forEach { twinkle(it, t, MidnightGold, small = true) }
                moon()
                shootingStar(t)
            }
            AppIcon.BREAD -> {
                specks.forEach { breadDrift(it, t, particle) }
                specks.take(5).forEach { steam(it, t, particle) }
            }
            AppIcon.DEFAULT -> Unit
        }
    }
}

/** Petals drifting down and turning over as they go. */
private fun DrawScope.falling(s: Speck, t: Float, color: Color) {
    val laps = if (s.fast) 2 else 1
    val p = (t * laps + s.phase) % 1f
    val d = density
    val x = s.x * size.width + sin((p + s.phase) * 2f * PI.toFloat()) * 22f * d
    val y = p * (size.height + 60f * d) - 30f * d
    val w = 9f * d * s.size
    val h = 14f * d * s.size
    rotate(p * 360f * laps, Offset(x, y)) {
        drawOval(color.copy(alpha = 0.7f), Offset(x - w / 2, y - h / 2), Size(w, h))
    }
}

/** Hearts floating up, fading in near the bottom and out near the top. */
private fun DrawScope.rising(s: Speck, t: Float, color: Color, strength: Float) {
    val laps = if (s.fast) 2 else 1
    val p = (t * laps + s.phase) % 1f
    val d = density
    val x = s.x * size.width + sin((p * 2f + s.phase) * 2f * PI.toFloat()) * 14f * d
    val y = size.height - p * (size.height + 60f * d) + 30f * d
    val edge = minOf(p, 1f - p) * 5f
    drawPath(heartPath(x, y, 9f * d * s.size), color.copy(alpha = (edge.coerceIn(0f, 1f) * 0.85f * strength)))
}

/**
 * Bread: tiny toast slices, buns and crumbs drifting slowly up and turning a little, each fading in near the bottom and
 * out near the top. The shape follows the speck: most are crumbs, a third are slices, a third are buns.
 */
private fun DrawScope.breadDrift(s: Speck, t: Float, color: Color) {
    val laps = if (s.fast) 2 else 1
    val p = (t * laps + s.phase) % 1f
    val d = density
    val x = s.x * size.width + sin((p * 2f + s.phase) * 2f * PI.toFloat()) * 12f * d
    val y = size.height - p * (size.height + 60f * d) + 30f * d
    val edge = (minOf(p, 1f - p) * 5f).coerceIn(0f, 1f)
    val r = 9f * d * s.size
    val tilt = sin((p + s.phase) * 2f * PI.toFloat()) * 18f
    val kind = (s.phase * 3f).toInt()
    rotate(tilt, Offset(x, y)) {
        when (kind) {
            0 -> drawCircle(color.copy(alpha = 0.55f * edge), radius = r * 0.32f, center = Offset(x, y))
            1 -> {
                // a slice of toast: a rounded body with puffy shoulders
                drawRoundRect(color.copy(alpha = 0.22f * edge), Offset(x - r * 0.9f, y - r * 0.2f), Size(r * 1.8f, r * 1.4f), androidx.compose.ui.geometry.CornerRadius(r * 0.35f))
                drawOval(color.copy(alpha = 0.22f * edge), Offset(x - r, y - r * 0.9f), Size(r * 2f, r * 1.4f))
            }
            else -> drawOval(color.copy(alpha = 0.22f * edge), Offset(x - r, y - r * 0.8f), Size(r * 2f, r * 1.6f))
        }
    }
}

/** A wisp of steam: a slow S-curve rising from under the logo, fading as it climbs. */
private fun DrawScope.steam(s: Speck, t: Float, color: Color) {
    val p = (t + s.phase) % 1f
    val d = density
    val baseX = size.width * (0.3f + 0.4f * s.x)
    val baseY = size.height * 0.62f
    val top = baseY - p * size.height * 0.34f
    val alpha = (sin(p * PI.toFloat()) * 0.22f).coerceIn(0f, 1f)
    val sway = sin((p * 2f + s.phase) * 2f * PI.toFloat()) * 10f * d
    val path = Path().apply {
        moveTo(baseX, top + 46f * d)
        cubicTo(baseX + 12f * d + sway, top + 30f * d, baseX - 12f * d + sway, top + 16f * d, baseX + sway, top)
    }
    drawPath(path, color.copy(alpha = alpha), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f * d, cap = androidx.compose.ui.graphics.StrokeCap.Round))
}

/** Sparkles (or tiny stars) that pulse in place. */
private fun DrawScope.twinkle(s: Speck, t: Float, color: Color, small: Boolean = false) {
    val laps = if (s.fast) 2 else 1
    val pulse = 0.5f + 0.5f * sin((t * laps + s.phase) * 2f * PI.toFloat())
    val d = density
    val r = (if (small) 3.5f else 10f) * d * s.size * (0.55f + 0.45f * pulse)
    drawPath(sparklePath(s.x * size.width, s.y * size.height, r), color.copy(alpha = 0.25f + 0.75f * pulse))
}

/** A gold crescent in the top corner. */
private fun DrawScope.moon() {
    val d = density
    val c = Offset(size.width * 0.82f, size.height * 0.14f)
    val r = 26f * d
    val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(c, r)) }
    val bite = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(c.x + r * 0.5f, c.y - r * 0.15f), r * 0.9f)) }
    drawPath(Path.combine(PathOperation.Difference, disc, bite), MidnightGold)
}

/** One streak across the sky each lap, in the first third of it. */
private fun DrawScope.shootingStar(t: Float) {
    val lap = (t * 2f) % 1f
    if (lap > 0.35f) return
    val p = lap / 0.35f
    val d = density
    val head = Offset(size.width * (0.95f - 0.5f * p), size.height * (0.12f + 0.3f * p))
    val tail = Offset(head.x + 70f * d, head.y - 28f * d)
    val fade = (1f - p).coerceIn(0f, 1f)
    drawLine(Brush.linearGradient(listOf(Color.White.copy(alpha = 0f), Color.White.copy(alpha = fade)), start = tail, end = head), tail, head, strokeWidth = 2.5f * d)
}

internal fun heartPath(cx: Float, cy: Float, s: Float): Path {
    val path = Path()
    for (i in 0..60) {
        val a = i / 60f * 2f * PI.toFloat()
        val x = 16f * sin(a).let { it * it * it }
        val y = 13f * cos(a) - 5f * cos(2 * a) - 2f * cos(3 * a) - cos(4 * a)
        val px = cx + x * s / 16f
        val py = cy - y * s / 16f
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}

internal fun sparklePath(cx: Float, cy: Float, r: Float): Path {
    val path = Path()
    for (i in 0 until 8) {
        val rad = if (i % 2 == 0) r else r * 0.28f
        val a = (PI.toFloat() / 4f) * i - PI.toFloat() / 2f
        val px = cx + rad * cos(a)
        val py = cy + rad * sin(a)
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}
