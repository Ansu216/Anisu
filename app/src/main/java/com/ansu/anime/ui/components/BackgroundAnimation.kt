package com.ansu.anime.ui.components

import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.ansu.anime.data.prefs.BackgroundStyle
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/**
 * Slow shapes that float behind the screens (Appearance > Background animation). They are drawn once, at the
 * very back of the app: screens, posters and cards stay fully opaque and simply sit in front of them, so the
 * shapes only show in the empty space between content. The loop stops whenever the app is not on screen.
 */
@Composable
fun BackgroundAnimation(
    style: BackgroundStyle,
    modifier: Modifier = Modifier,
    /** Shrinks every shape; the picker's small preview tiles use a fraction so the whole look fits in them. */
    sizeScale: Float = 1f,
    /** Plays the motion faster, so a small tile shows movement at a glance. */
    speed: Float = 1f,
    /** Draws only the first few shapes (a tile has little room). */
    maxShapes: Int = Int.MAX_VALUE,
    /**
     * True for a page that sits on top of another one (the details page): it keeps moving once the open animation
     * has finished, instead of staying still for as long as the page under it is held blurred.
     */
    settledOnly: Boolean = false,
) {
    // No background animations on TV (they made it lag).
    if (com.ansu.anime.ui.tv.rememberIsTv() || style == BackgroundStyle.NONE) {
        // Still an (empty) element that carries [modifier]: the glass cards read a recorded, blurred copy of this
        // element, and that copy is only refreshed while the element draws. Returning with nothing left the last frame
        // of the old animation stuck in every blurred card.
        Box(modifier = modifier.fillMaxSize())
        return
    }

    // Frame time in nanoseconds. It is only read inside the draw block, so a new frame redraws the canvas
    // without recomposing anything.
    val frameNanos = remember { mutableLongStateOf(0L) }
    val owner = LocalContext.current as? LifecycleOwner
    val motionOff = AppMotion.off
    LaunchedEffect(style, owner, motionOff) {
        // The shapes are still drawn, they just hold still.
        if (motionOff) return@LaunchedEffect
        // These shapes drift a few pixels a second, so 30 fps looks exactly the same as 60. Publishing the clock
        // only every other frame halves the full-screen redraws the animation costs, which is what it does all
        // the time the app is on screen.
        suspend fun tick() {
            // The last frame that moved the shapes; 0 after a pause, so the pause itself is never added.
            var last = 0L
            while (true) withFrameNanos { frame ->
                // Held still while a details page opens or closes: the drift is a few pixels, and every redraw here
                // would otherwise re-blur the page under that animation on every frame.
                val held = PosterTransition.blurBehindEntryId != null && !(settledOnly && PosterTransition.blurProgress >= 0.999f)
                if (held) {
                    last = 0L
                } else if (last == 0L) {
                    last = frame
                } else if (frame - last >= FRAME_INTERVAL_NANOS) {
                    // Count only the time spent moving: the shapes carry on from where they stopped, and the number
                    // stays small enough to keep its precision as a Float.
                    frameNanos.longValue += (frame - last).coerceAtMost(FRAME_INTERVAL_NANOS * 2)
                    last = frame
                }
            }
        }
        if (owner == null) {
            tick()
        } else {
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                tick()
            }
        }
    }

    val items = remember(style, maxShapes) { makeItems(style).take(maxShapes) }
    val paths = remember(style) { unitPaths(style) }
    val accent = AnsuColors.Accent

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = frameNanos.longValue / 1_000_000_000f * speed
        val density = this.density
        for (item in items) {
            // Falling things (petals, snow, ghosts) also sway side to side as they go.
            val x = wrap(item.x + item.vx * t + item.sway * sin(t * 0.6f + item.phase)) * size.width
            val y = wrap(item.y + item.vy * t) * size.height
            val radius = item.sizeDp * density / 2f
            val angle = item.rot + item.spin * t
            val pulse = 1f + 0.05f * sin(t * 0.35f + item.phase)
            val r = radius * pulse * sizeScale
            translate(x, y) {
                when (style) {
                    BackgroundStyle.CIRCLES -> drawCircle(accent.copy(alpha = item.alpha), radius = r)
                    BackgroundStyle.TRIANGLES -> rotate(angle, Offset.Zero) {
                        drawUnit(paths[0], r, accent, item.alpha, strokeAlpha = item.alpha * 2.6f, density = density)
                    }
                    BackgroundStyle.SHAPES -> rotate(angle, Offset.Zero) {
                        if (item.kind == PILL) {
                            val w = r * 2f
                            val h = r * 1.05f
                            drawRoundRect(
                                accent.copy(alpha = item.alpha),
                                topLeft = Offset(-w / 2f, -h / 2f),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(h / 2f),
                            )
                        } else {
                            drawUnit(paths[item.kind % paths.size], r, accent, item.alpha, strokeAlpha = 0f, density = density)
                        }
                    }
                    BackgroundStyle.SAKURA -> drawPetal(paths[0], r, item, t)
                    BackgroundStyle.SNOW -> drawSnow(r, item, angle, density)
                    BackgroundStyle.BREAD -> drawBread(paths[0], r, item, t)
                    BackgroundStyle.HALLOWEEN -> drawPumpkin(item, t)
                    BackgroundStyle.EASTER -> drawEgg(paths[0], r, item, t)
                    BackgroundStyle.CHRISTMAS -> when (item.kind) {
                        0, 1 -> drawSnow(r, item, angle, density)
                        else -> {
                            // A slow swing, with a quick squash-and-stretch hop every few seconds.
                            val beat = (t * 0.35f + item.phase) % 1f
                            val hop = if (beat < 0.25f) sin(beat * 4f * PI.toFloat()) else 0f
                            translate(0f, -kotlin.math.abs(hop) * r * 0.45f) {
                                rotate(sin(t * 1.4f + item.phase) * 12f, Offset(0f, -r)) {
                                    scale(1f - hop * 0.14f, 1f + hop * 0.14f, Offset(0f, r)) {
                                        drawChristmasItem(item.kind, r, item.alpha)
                                    }
                                }
                            }
                            // Stars throw off a twinkle.
                            if (item.kind == 4) {
                                val shine = maxOf(0f, sin(t * 2.5f + item.phase)) * r * 0.5f
                                val at = Offset(r * 0.9f, -r * 0.8f)
                                val white = Color.White.copy(alpha = item.alpha)
                                drawLine(white, at - Offset(shine, 0f), at + Offset(shine, 0f), r * 0.08f, StrokeCap.Round)
                                drawLine(white, at - Offset(0f, shine), at + Offset(0f, shine), r * 0.08f, StrokeCap.Round)
                            }
                        }
                    }
                    BackgroundStyle.NONE -> Unit
                }
            }
        }
        if (style == BackgroundStyle.CHRISTMAS) {
            // The sleigh crosses on its own path, starting and ending well off screen.
            val across = (t * 0.06f + 0.25f) % 1.8f - 0.4f
            translate(across * size.width, size.height * (0.16f + 0.02f * sin(t * 0.9f))) {
                drawSleigh(density * sizeScale, t, 0.85f)
            }
        }
    }
}

/** One third of a second in nanoseconds: 30 frames a second, which is enough for shapes this slow. */
private const val FRAME_INTERVAL_NANOS = 33_000_000L

private fun DrawScope.drawUnit(path: Path, radius: Float, color: Color, fillAlpha: Float, strokeAlpha: Float, density: Float) {
    scale(radius, radius, Offset.Zero) {
        drawPath(path, color.copy(alpha = fillAlpha))
        if (strokeAlpha > 0f) {
            drawPath(path, color.copy(alpha = strokeAlpha.coerceAtMost(0.4f)), style = Stroke(width = density / radius))
        }
    }
}

/** Keeps a position in [-0.2, 1.2) so a shape leaves one edge fully before it comes back in at the other. */
private fun wrap(v: Float): Float {
    val span = 1.4f
    return v - floor(v / span) * span - 0.2f
}

private class Item(
    val x: Float, val y: Float, val vx: Float, val vy: Float,
    val sizeDp: Float, val rot: Float, val spin: Float, val phase: Float,
    val alpha: Float, val kind: Int,
    /** Side-to-side sway as a fraction of the screen width (0 = none). */
    val sway: Float = 0f,
)

private const val PILL = 99

/** The breads that cycle through the background (kind 2, the sandwich, is placed by hand): toast, bun, croissant, baguette, pretzel, cinnamon roll, pan loaf, melon pan, bagel. */
private val BREAD_KINDS = intArrayOf(0, 1, 3, 4, 5, 6, 7, 8, 9)

private fun makeItems(style: BackgroundStyle): List<Item> {
    val rnd = Random(
        when (style) {
            BackgroundStyle.CIRCLES -> 11
            BackgroundStyle.TRIANGLES -> 23
            BackgroundStyle.SAKURA -> 51
            BackgroundStyle.SNOW -> 67
            BackgroundStyle.BREAD -> 97
            BackgroundStyle.HALLOWEEN -> 131
            BackgroundStyle.EASTER -> 149
            else -> 37
        },
    )
    fun between(a: Float, b: Float) = a + rnd.nextFloat() * (b - a)
    fun sign() = if (rnd.nextBoolean()) 1f else -1f
    return when (style) {
        BackgroundStyle.CIRCLES -> List(9) {
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(0.004f, 0.012f) * sign(), vy = between(0.004f, 0.012f) * sign(),
                sizeDp = between(150f, 380f), rot = 0f, spin = 0f, phase = between(0f, 6.28f),
                alpha = between(0.045f, 0.085f), kind = 0,
            )
        }
        BackgroundStyle.TRIANGLES -> List(16) {
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(0.002f, 0.01f) * sign(), vy = between(-0.03f, -0.008f),
                sizeDp = between(60f, 170f), rot = between(0f, 360f), spin = between(4f, 14f) * sign(),
                phase = between(0f, 6.28f), alpha = between(0.03f, 0.055f), kind = 0,
            )
        }
        BackgroundStyle.SAKURA -> List(22) { i ->
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(0.004f, 0.012f), vy = between(0.018f, 0.04f),
                sizeDp = between(20f, 42f), rot = between(0f, 360f), spin = between(15f, 45f) * sign(),
                phase = between(0f, 6.28f), alpha = between(0.45f, 0.75f), kind = i % 3,
                sway = 0.025f,
            )
        }
        BackgroundStyle.SNOW -> List(34) { i ->
            val flake = i % 4 == 0
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(-0.004f, 0.004f), vy = between(0.02f, 0.05f),
                sizeDp = if (flake) between(16f, 34f) else between(4f, 9f),
                rot = between(0f, 360f), spin = if (flake) between(5f, 18f) * sign() else 0f,
                phase = between(0f, 6.28f), alpha = if (flake) between(0.3f, 0.5f) else between(0.35f, 0.7f),
                kind = if (flake) 1 else 0, sway = 0.02f,
            )
        }
        // Many kinds of bread with sleepy little faces, drifting up and wobbling: toast, buns, croissants, baguettes,
        // pretzels, cinnamon rolls, pan loaves, melon pan and bagels in turn, with two sandwiches among the twenty.
        // The kind numbers are the ones [drawBread] lists; the order here puts a different bread next to each other.
        BackgroundStyle.BREAD -> List(20) { i ->
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(-0.004f, 0.004f), vy = between(-0.014f, -0.005f),
                sizeDp = between(64f, 104f), rot = between(-12f, 12f), spin = 0f,
                phase = between(0f, 6.28f), alpha = 1f,
                kind = if (i == 7 || i == 17) 2 else BREAD_KINDS[i % BREAD_KINDS.size], sway = 0.02f,
            )
        }
        // Pumpkins that bob upward, turning slowly so the carved face catches the light.
        BackgroundStyle.HALLOWEEN -> List(10) { i ->
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(-0.004f, 0.004f), vy = between(-0.012f, -0.004f),
                sizeDp = between(58f, 100f), rot = between(-14f, 14f), spin = 0f,
                phase = between(0f, 6.28f), alpha = between(0.55f, 0.85f), kind = i % 2,
                sway = 0.02f,
            )
        }
        // Pastel eggs drifting down, each painted with a stripe.
        BackgroundStyle.EASTER -> List(16) { i ->
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(-0.004f, 0.004f), vy = between(0.008f, 0.022f),
                sizeDp = between(34f, 62f), rot = between(0f, 360f), spin = between(4f, 12f) * sign(),
                phase = between(0f, 6.28f), alpha = between(0.55f, 0.85f), kind = i % EggColors.size,
                sway = 0.018f,
            )
        }
        // Mostly snow, with gifts, cherries, stars and a few elves drifting between the flakes.
        BackgroundStyle.CHRISTMAS -> List(40) { i ->
            val kind = when {
                i < 3 -> 6
                i < 7 -> 2
                i < 10 -> 3
                i < 15 -> 4
                i < 22 -> 1
                else -> 0
            }
            val flake = kind < 2
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(-0.004f, 0.004f), vy = if (kind == 6) between(-0.012f, -0.006f) else between(0.012f, 0.035f),
                sizeDp = when (kind) { 0 -> between(4f, 9f); 1 -> between(16f, 30f); 4 -> between(14f, 24f); 6 -> between(52f, 70f); else -> between(30f, 44f) },
                rot = between(0f, 360f), spin = if (kind == 1) between(5f, 18f) * sign() else 0f,
                phase = between(0f, 6.28f), alpha = if (flake) between(0.35f, 0.6f) else between(0.7f, 0.9f),
                kind = kind, sway = 0.02f,
            )
        }
        else -> List(14) { i ->
            Item(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                vx = between(0.003f, 0.011f) * sign(), vy = between(0.003f, 0.011f) * sign(),
                sizeDp = between(80f, 190f), rot = between(0f, 360f), spin = between(3f, 11f) * sign(),
                phase = between(0f, 6.28f), alpha = between(0.05f, 0.09f),
                kind = if (i % 7 == 6) PILL else i % 6,
            )
        }
    }
}

/** Outlines at unit radius: one triangle for [BackgroundStyle.TRIANGLES], six rounded Material-style shapes for SHAPES. */
private fun unitPaths(style: BackgroundStyle): List<Path> = when (style) {
    BackgroundStyle.TRIANGLES -> listOf(
        Path().apply {
            for (i in 0 until 3) {
                val a = (-PI / 2 + i * 2 * PI / 3).toFloat()
                if (i == 0) moveTo(cos(a), sin(a)) else lineTo(cos(a), sin(a))
            }
            close()
        },
    )
    BackgroundStyle.SHAPES -> listOf(
        polar { 1f + 0.09f * cos(9f * it) },            // cookie: a circle with soft scallops
        polar { 0.72f + 0.28f * cos(6f * it) },         // flower: six round petals
        polar { 0.62f + 0.38f * cos(4f * it) },         // clover: four leaves
        polar { 0.8f + 0.2f * cos(8f * it) },           // sunny: a rounded eight-point burst
        polar { 0.86f + 0.14f * cos(12f * it) },        // burst: twelve gentle points
        polar { 0.78f + 0.22f * abs(cos(2.5f * it)) },  // pebble: lumpy and organic
    )
    BackgroundStyle.SAKURA -> listOf(
        // A petal with the little notch at its tip.
        Path().apply {
            moveTo(0f, 0.9f)
            cubicTo(-0.55f, 0.55f, -0.95f, -0.2f, -0.55f, -0.8f)
            quadraticTo(-0.25f, -1.0f, 0f, -0.7f)
            quadraticTo(0.25f, -1.0f, 0.55f, -0.8f)
            cubicTo(0.95f, -0.2f, 0.55f, 0.55f, 0f, 0.9f)
            close()
        },
    )
    BackgroundStyle.BREAD -> listOf(
        // 0: a slice of toast with the two puffy shoulders.
        Path().apply {
            moveTo(-0.65f, 0.85f)
            lineTo(0.65f, 0.85f)
            quadraticTo(0.8f, 0.85f, 0.8f, 0.7f)
            lineTo(0.8f, -0.05f)
            cubicTo(1.05f, -0.1f, 1.05f, -0.85f, 0.5f, -0.85f)
            lineTo(-0.5f, -0.85f)
            cubicTo(-1.05f, -0.85f, -1.05f, -0.1f, -0.8f, -0.05f)
            lineTo(-0.8f, 0.7f)
            quadraticTo(-0.8f, 0.85f, -0.65f, 0.85f)
            close()
        },
    )
    BackgroundStyle.HALLOWEEN -> listOf(
        // A ribbed pumpkin: a circle with ten soft lobes.
        polar { 0.92f + 0.08f * abs(cos(5f * it)) },
    )
    BackgroundStyle.EASTER -> listOf(
        // An egg: taller than it is wide.
        Path().apply {
            moveTo(0f, -1f)
            cubicTo(0.44f, -1f, 0.76f, -0.24f, 0.76f, 0.26f)
            cubicTo(0.76f, 0.74f, 0.42f, 1f, 0f, 1f)
            cubicTo(-0.42f, 1f, -0.76f, 0.74f, -0.76f, 0.26f)
            cubicTo(-0.76f, -0.24f, -0.44f, -1f, 0f, -1f)
            close()
        },
    )
    else -> emptyList()
}

// ---- Cherry blossom and snow ----
// These keep their own colours (pink, white) instead of following the accent, because the look is the point.

private val PetalColors = listOf(Color(0xFFF7B9D0), Color(0xFFF2A0BF), Color(0xFFE57BA3))
private val SnowColor = Color(0xFFEAF3FF)

/** A petal that spins and tumbles (its width squeezes and opens like it is turning in the air). */
private fun DrawScope.drawPetal(path: Path, r: Float, item: Item, t: Float) {
    val tumble = 0.25f + 0.75f * abs(cos(t * 0.9f + item.phase))
    rotate(item.rot + item.spin * t, Offset.Zero) {
        scale(r * tumble, r, Offset.Zero) {
            drawPath(path, PetalColors[item.kind % PetalColors.size].copy(alpha = item.alpha))
        }
    }
}

/** Round flakes are plain dots; the bigger ones are six-armed crystals with small side branches. */
private fun DrawScope.drawSnow(r: Float, item: Item, angle: Float, density: Float) {
    if (item.kind == 0) {
        drawCircle(SnowColor.copy(alpha = item.alpha), radius = r)
        return
    }
    val color = SnowColor.copy(alpha = item.alpha)
    val stroke = 1.3f * density
    rotate(angle, Offset.Zero) {
        for (i in 0 until 6) {
            rotate(i * 60f, Offset.Zero) {
                drawLine(color, Offset.Zero, Offset(0f, -r), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(0f, -r * 0.55f), Offset(-r * 0.24f, -r * 0.8f), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(0f, -r * 0.55f), Offset(r * 0.24f, -r * 0.8f), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
    }
}

// Bread is drawn in solid, dim browns (pre-blended against the dark page) so overlaps never add up brighter.
private val BreadCrust = Color(0xFF6A4220)
private val BreadCrumb = Color(0xFF93703F)
private val BreadFace = Color(0xFF3A2410)
private val BreadCheek = Color(0xFFA0555F)
private val SandwichLettuce = Color(0xFF4A7A3A)
private val SandwichCheese = Color(0xFFA88B2A)
private val SandwichTomato = Color(0xFF8E3A33)

/**
 * One bread, with a kawaii face; it wobbles and squishes as it floats. Kinds: 0 toast slice, 1 round bun, 2 sandwich
 * (rare), 3 croissant, 4 baguette, 5 pretzel, 6 cinnamon roll, 7 pan loaf, 8 melon pan, 9 bagel.
 */
private fun DrawScope.drawBread(toast: Path, r: Float, item: Item, t: Float) {
    val wobble = 6f * sin(t * 0.8f + item.phase)
    val squish = 1f + 0.04f * sin(t * 1.6f + item.phase)
    rotate(item.rot + wobble, Offset.Zero) {
        scale(r / squish, r * squish, Offset.Zero) {
            when (item.kind) {
                0 -> {
                    drawPath(toast, BreadCrust)
                    scale(0.8f, 0.8f, Offset(0f, 0.05f)) { drawPath(toast, BreadCrumb) }
                    drawBreadFace(0.05f, item, t)
                }
                1 -> {
                    drawOval(BreadCrust, topLeft = Offset(-0.95f, -0.72f), size = Size(1.9f, 1.55f))
                    drawOval(BreadCrumb, topLeft = Offset(-0.78f, -0.6f), size = Size(1.56f, 1.26f))
                    drawBreadFace(0.0f, item, t)
                }
                2 -> {
                    drawSandwichBody()
                    drawBreadFace(-0.4f, item, t)
                }
                3 -> drawCroissant(item, t)
                4 -> drawBaguette(item, t)
                5 -> drawPretzel(item, t)
                6 -> drawCinnamonRoll(item, t)
                7 -> drawPanLoaf(item, t)
                8 -> drawMelonPan(item, t)
                else -> drawBagel(item, t)
            }
        }
    }
}

/** Eyes (they blink now and then), pink cheeks and a small smile, in unit coordinates, eyes at [eyeY]; [faceScale] shrinks the face around its eyes for narrow breads. */
private fun DrawScope.drawBreadFace(eyeY: Float, item: Item, t: Float, faceScale: Float = 1f) {
    val blink = if (sin(t * 0.9f + item.phase) > 0.96f) 0.15f else 1f
    scale(faceScale, Offset(0f, eyeY)) {
        drawOval(BreadFace, topLeft = Offset(-0.32f, eyeY - 0.08f * blink), size = Size(0.14f, 0.16f * blink))
        drawOval(BreadFace, topLeft = Offset(0.18f, eyeY - 0.08f * blink), size = Size(0.14f, 0.16f * blink))
        drawOval(BreadCheek, topLeft = Offset(-0.58f, eyeY + 0.1f), size = Size(0.22f, 0.13f))
        drawOval(BreadCheek, topLeft = Offset(0.36f, eyeY + 0.1f), size = Size(0.22f, 0.13f))
        val smile = Path().apply {
            moveTo(-0.1f, eyeY + 0.14f)
            quadraticTo(0f, eyeY + 0.3f, 0.1f, eyeY + 0.14f)
        }
        drawPath(smile, BreadFace, style = Stroke(width = 0.05f, cap = StrokeCap.Round))
    }
}

// Extra colours for the other breads, dim like the rest.
private val BreadSalt = Color(0xFFC9B79A)
private val BreadSwirl = Color(0xFF5A3418)
private val BreadIcing = Color(0xFFB8A27E)
private val BreadHatch = Color(0xFF7D582B)

/** A croissant: five overlapping, tilted segments, the fat one in the middle drawn last. */
private fun DrawScope.drawCroissant(item: Item, t: Float) {
    // x, y, half width, half height, tilt: the two tips first, then the middle pair, then the centre.
    val segments = arrayOf(
        floatArrayOf(-0.86f, 0.34f, 0.34f, 0.24f, 42f),
        floatArrayOf(0.86f, 0.34f, 0.34f, 0.24f, -42f),
        floatArrayOf(-0.58f, 0.06f, 0.44f, 0.32f, 24f),
        floatArrayOf(0.58f, 0.06f, 0.44f, 0.32f, -24f),
        floatArrayOf(0f, -0.08f, 0.5f, 0.44f, 0f),
    )
    for (s in segments) {
        rotate(s[4], Offset(s[0], s[1])) {
            drawOval(BreadCrust, topLeft = Offset(s[0] - s[2], s[1] - s[3]), size = Size(s[2] * 2f, s[3] * 2f))
            drawOval(BreadCrumb, topLeft = Offset(s[0] - s[2] * 0.8f, s[1] - s[3] * 0.75f), size = Size(s[2] * 1.6f, s[3] * 1.2f))
        }
    }
    drawBreadFace(-0.04f, item, t, 0.62f)
}

/** A long baguette, tilted, with four slashes in its crust. */
private fun DrawScope.drawBaguette(item: Item, t: Float) {
    rotate(-14f, Offset.Zero) {
        drawRoundRect(BreadCrust, topLeft = Offset(-1.02f, -0.3f), size = Size(2.04f, 0.6f), cornerRadius = CornerRadius(0.3f))
        drawRoundRect(BreadCrumb, topLeft = Offset(-0.94f, -0.23f), size = Size(1.88f, 0.42f), cornerRadius = CornerRadius(0.21f))
        for (sx in floatArrayOf(-0.86f, -0.66f, 0.66f, 0.86f)) {
            drawLine(BreadCrust, Offset(sx - 0.07f, -0.18f), Offset(sx + 0.07f, 0.1f), strokeWidth = 0.07f, cap = StrokeCap.Round)
        }
        drawBreadFace(-0.04f, item, t, 0.6f)
    }
}

/** A pretzel: a ring with two crossing arms, salted, the face where the arms cross. */
private fun DrawScope.drawPretzel(item: Item, t: Float) {
    val ringTopLeft = Offset(-0.7f, -0.78f)
    val ringSize = Size(1.4f, 1.2f)
    // Crust underneath, then the crumb colour on top, so every strand has a darker edge.
    for ((colour, width) in listOf(BreadCrust to 0.34f, BreadCrumb to 0.22f)) {
        drawOval(colour, topLeft = ringTopLeft, size = ringSize, style = Stroke(width = width))
        drawLine(colour, Offset(-0.66f, 0.12f), Offset(0.5f, 0.82f), strokeWidth = width, cap = StrokeCap.Round)
        drawLine(colour, Offset(0.66f, 0.12f), Offset(-0.5f, 0.82f), strokeWidth = width, cap = StrokeCap.Round)
    }
    for (deg in floatArrayOf(205f, 245f, 295f, 335f)) {
        val rad = (deg * PI / 180.0).toFloat()
        drawCircle(BreadSalt, radius = 0.035f, center = Offset(0.7f * cos(rad), -0.18f + 0.6f * sin(rad)))
    }
    drawBreadFace(0.44f, item, t, 0.4f)
}

/** A cinnamon roll: a round bun with a brown spiral and a patch of icing in the middle that carries the face. */
private fun DrawScope.drawCinnamonRoll(item: Item, t: Float) {
    drawCircle(BreadCrust, radius = 0.95f, center = Offset.Zero)
    drawCircle(BreadCrumb, radius = 0.8f, center = Offset.Zero)
    val spiral = Path()
    val steps = 90
    for (i in 0..steps) {
        val f = i / steps.toFloat()
        val angle = f * 5f * PI.toFloat() // two and a half turns
        val radius = 0.16f + 0.6f * f
        if (i == 0) spiral.moveTo(radius * cos(angle), radius * sin(angle)) else spiral.lineTo(radius * cos(angle), radius * sin(angle))
    }
    drawPath(spiral, BreadSwirl, style = Stroke(width = 0.09f, cap = StrokeCap.Round))
    drawOval(BreadIcing, topLeft = Offset(-0.5f, -0.42f), size = Size(1.0f, 0.88f))
    drawBreadFace(0f, item, t, 0.8f)
}

/** A pan loaf: a domed top with three slashes over a straight body. */
private fun DrawScope.drawPanLoaf(item: Item, t: Float) {
    drawRoundRect(BreadCrust, topLeft = Offset(-0.9f, -0.08f), size = Size(1.8f, 0.86f), cornerRadius = CornerRadius(0.18f))
    drawOval(BreadCrust, topLeft = Offset(-0.98f, -0.72f), size = Size(1.96f, 1.0f))
    drawRoundRect(BreadCrumb, topLeft = Offset(-0.82f, -0.02f), size = Size(1.64f, 0.72f), cornerRadius = CornerRadius(0.13f))
    drawOval(BreadCrumb, topLeft = Offset(-0.84f, -0.62f), size = Size(1.68f, 0.8f))
    for (sx in floatArrayOf(-0.5f, 0f, 0.5f)) {
        drawLine(BreadCrust, Offset(sx - 0.1f, -0.5f), Offset(sx + 0.1f, -0.12f), strokeWidth = 0.08f, cap = StrokeCap.Round)
    }
    drawBreadFace(0.3f, item, t, 0.78f)
}

/** The dome of a melon pan, kept as a path so it is built once. */
private val MelonDome: Path by lazy { Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.8f, -0.66f, 0.8f, 0.62f)) } }

/** A melon pan: a round bun with a crisscross cookie crust on its top half. */
private fun DrawScope.drawMelonPan(item: Item, t: Float) {
    drawOval(BreadCrust, topLeft = Offset(-0.95f, -0.78f), size = Size(1.9f, 1.6f))
    drawOval(BreadCrumb, topLeft = Offset(-0.8f, -0.66f), size = Size(1.6f, 1.3f))
    clipPath(MelonDome) {
        for (k in -3..3) {
            val bx = k * 0.3f
            drawLine(BreadHatch, Offset(bx - 0.3f, -0.7f), Offset(bx + 0.3f, -0.1f), strokeWidth = 0.05f, cap = StrokeCap.Round)
            drawLine(BreadHatch, Offset(bx + 0.3f, -0.7f), Offset(bx - 0.3f, -0.1f), strokeWidth = 0.05f, cap = StrokeCap.Round)
        }
    }
    drawBreadFace(0.2f, item, t, 0.8f)
}

/** The bagel's crust ring and the paler crumb ring on it, each with the hole cut out, built once. */
private val BagelRing: Path by lazy {
    val outer = Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.95f, -0.8f, 0.95f, 0.8f)) }
    val hole = Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.27f, -0.5f, 0.27f, -0.12f)) }
    Path.combine(PathOperation.Difference, outer, hole)
}
private val BagelCrumb: Path by lazy {
    val inner = Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.82f, -0.68f, 0.82f, 0.68f)) }
    val hole = Path().apply { addOval(androidx.compose.ui.geometry.Rect(-0.33f, -0.56f, 0.33f, -0.06f)) }
    Path.combine(PathOperation.Difference, inner, hole)
}

/** A bagel with the hole high up, sesame seeds around it and the face underneath. */
private fun DrawScope.drawBagel(item: Item, t: Float) {
    drawPath(BagelRing, BreadCrust)
    drawPath(BagelCrumb, BreadCrumb)
    for (seed in listOf(-0.3f to -0.6f, 0.3f to -0.6f, -0.64f to -0.32f, 0.64f to -0.32f, -0.7f to 0.05f, 0.7f to 0.05f)) {
        drawCircle(BreadSalt, radius = 0.035f, center = Offset(seed.first, seed.second))
    }
    drawBreadFace(0.22f, item, t, 0.85f)
}

/** The rare sandwich: bread, lettuce, cheese and tomato, with the face on the top slice. */
private fun DrawScope.drawSandwichBody() {
    drawRoundRect(BreadCrust, topLeft = Offset(-0.85f, 0.3f), size = Size(1.7f, 0.42f), cornerRadius = CornerRadius(0.16f))
    drawRoundRect(BreadCrumb, topLeft = Offset(-0.78f, 0.3f), size = Size(1.56f, 0.3f), cornerRadius = CornerRadius(0.12f))
    var x = -0.8f
    while (x <= 0.81f) {
        drawCircle(SandwichLettuce, radius = 0.11f, center = Offset(x, 0.27f))
        x += 0.2f
    }
    drawRoundRect(SandwichCheese, topLeft = Offset(-0.92f, 0.1f), size = Size(1.84f, 0.13f), cornerRadius = CornerRadius(0.04f))
    drawRoundRect(SandwichTomato, topLeft = Offset(-0.8f, -0.03f), size = Size(1.6f, 0.14f), cornerRadius = CornerRadius(0.07f))
    drawRoundRect(BreadCrust, topLeft = Offset(-0.85f, -0.78f), size = Size(1.7f, 0.78f), cornerRadius = CornerRadius(0.42f, 0.42f))
    drawRoundRect(BreadCrumb, topLeft = Offset(-0.77f, -0.7f), size = Size(1.54f, 0.64f), cornerRadius = CornerRadius(0.34f, 0.34f))
}

// Halloween and Easter keep their own colours too, pre-blended against the dark page.
private val PumpkinOrange = Color(0xFFC9661F)
private val PumpkinRidge = Color(0xFF9E4A12)
private val PumpkinStem = Color(0xFF4C6B2F)
private val PumpkinEyes = shape {
    moveTo(-0.5f, -0.1f); lineTo(-0.3f, -0.42f); lineTo(-0.12f, -0.1f); close()
    moveTo(0.12f, -0.1f); lineTo(0.3f, -0.42f); lineTo(0.5f, -0.1f); close()
}
private val PumpkinMouth = shape {
    moveTo(-0.55f, 0.2f); lineTo(-0.34f, 0.32f); lineTo(-0.22f, 0.24f); lineTo(-0.08f, 0.38f); lineTo(0.08f, 0.28f)
    lineTo(0.22f, 0.39f); lineTo(0.34f, 0.27f); lineTo(0.55f, 0.2f)
    cubicTo(0.36f, 0.72f, -0.36f, 0.72f, -0.55f, 0.2f); close()
}
private val PumpkinStalk = shape {
    moveTo(-0.12f, -0.72f); quadraticTo(-0.08f, -1.08f, 0.14f, -1.2f); lineTo(0.27f, -1.07f)
    quadraticTo(0.1f, -0.98f, 0.12f, -0.72f); close()
}

/** A lantern built from shaded segments, its face glowing and flickering like a candle. */
private fun DrawScope.drawPumpkin(item: Item, t: Float) {
    val flicker = 0.85f + 0.15f * sin(t * 7f + item.phase) * sin(t * 2.3f)
    val a = item.alpha
    val r = item.sizeDp * density / 2f
    rotate(6f * sin(t * 0.7f + item.phase), Offset.Zero) {
        scale(r, r, Offset.Zero) {
            drawPath(PumpkinStalk, PumpkinStem.copy(alpha = a))
            for ((x, w) in listOf(-0.5f to 1.1f, 0.5f to 1.1f, -0.25f to 1.15f, 0.25f to 1.15f, 0f to 1.1f)) {
                drawOval(
                    PumpkinShades.getOrPut(x) {
                        Brush.radialGradient(listOf(PumpkinOrange, PumpkinRidge), center = Offset(x - 0.15f, -0.3f), radius = 1.1f)
                    },
                    Offset(x - w / 2f, -0.82f), Size(w, 1.68f), alpha = a,
                )
            }
            val glow = Color(0xFFFFD36B).copy(alpha = (a * flicker).coerceIn(0f, 1f))
            drawPath(PumpkinEyes, glow)
            drawPath(PumpkinMouth, glow)
        }
    }
}

/** A painted egg, shaded to look round, that rocks as it falls. */
private fun DrawScope.drawEgg(path: Path, r: Float, item: Item, t: Float) {
    val base = EggColors[item.kind % EggColors.size]
    val a = item.alpha
    rotate(item.rot + 14f * sin(t * 1.1f + item.phase), Offset.Zero) {
        scale(r, r, Offset.Zero) {
            clipPath(path) {
                drawRect(base.copy(alpha = a), Offset(-1f, -1.1f), Size(2f, 2.2f))
                if (item.kind % 2 == 0) {
                    drawPath(EggZigzag, Color.White.copy(alpha = a * 0.85f), style = Stroke(0.12f, join = StrokeJoin.Round))
                    for (x in listOf(-0.4f, 0f, 0.4f)) drawCircle(Color.White.copy(alpha = a * 0.8f), 0.08f, Offset(x, 0.44f))
                } else {
                    for (y in listOf(-0.22f, 0.3f)) translate(0f, y) { drawPath(EggWave, Color.White.copy(alpha = a * 0.8f), style = Stroke(0.1f)) }
                }
                // Light from the top left, shade round the lower right.
                drawRect(EggShade, Offset(-1f, -1.1f), Size(2f, 2.2f), alpha = a)
            }
        }
    }
}

/** A path in unit coordinates, built once. */
private fun shape(build: Path.() -> Unit): Path = Path().apply(build)

/** The pastel shells the eggs cycle through. */
private val EggColors = listOf(Color(0xFFE59BB5), Color(0xFF8FC7E8), Color(0xFFA9D89A), Color(0xFFF0D27A), Color(0xFFBBA4E0))

private val PumpkinShades = HashMap<Float, Brush>()
private val EggShade = Brush.radialGradient(
    0f to Color.White.copy(alpha = 0.45f), 0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.5f),
    center = Offset(-0.3f, -0.4f), radius = 1.55f,
)

private val EggZigzag = shape {
    moveTo(-0.9f, 0.14f)
    for (i in 1..8) lineTo(-0.9f + i * 0.225f, if (i % 2 == 0) 0.14f else -0.1f)
}
private val EggWave = shape {
    moveTo(-0.9f, 0f)
    for (i in 0 until 4) quadraticTo(-0.675f + i * 0.45f, if (i % 2 == 0) -0.18f else 0.18f, -0.45f + i * 0.45f, 0f)
}

/** A closed curve r(theta), scaled so its farthest point sits at radius 1. */
private fun polar(r: (Float) -> Float): Path {
    val steps = 180
    val radii = FloatArray(steps) { r((it * 2 * PI / steps).toFloat()) }
    val maxR = radii.max()
    return Path().apply {
        for (i in 0 until steps) {
            val a = (i * 2 * PI / steps).toFloat()
            val x = cos(a) * radii[i] / maxR
            val y = sin(a) * radii[i] / maxR
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
