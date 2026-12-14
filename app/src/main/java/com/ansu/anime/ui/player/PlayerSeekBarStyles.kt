package com.ansu.anime.ui.player

import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The looks the player's progress bar can have (Settings > Appearance > Player > Seek bar style).
 * [key] is what is stored in the preferences.
 */
enum class SeekBarStyle(val key: String, val label: String) {
    /** The original wide rounded bar with a vertical handle. */
    Classic("classic", "Classic"),

    /** A round track with a Material "cookie" shape as the handle, and a small shape sitting inside it. */
    Cookie("cookie", "Cookie"),

    /** A thick played part ending in a dot, a small gap, then a thin line for what is left. */
    Dot("dot", "Dot"),

    /** The played part is a gentle wave that drifts toward a tall handle; the rest is a straight thin line. */
    Wavy("wavy", "Wavy"),

    /** A slim bar whose handle is a white flower that swells and spins while it is dragged. */
    Squiggle("squiggle", "Squiggle"),

    /** The bar is cut into short pills that fill one by one. */
    Segmented("segmented", "Segments"),

    /** Pills cut at the intro, outro and recap, so those parts show up on the bar. */
    Chapters("chapters", "Chapters"),

    /** A thin line whose played part glows, brighter while dragging. */
    Glow("glow", "Glow"),

    /** A row of dots: played ones bright, buffered ones lit, the rest dim. */
    Buffer("buffer", "Buffer"),

    /** A thick bar with a handle that stretches wide like a drop while dragged. */
    Droplet("droplet", "Droplet");

    companion object {
        fun fromKey(key: String?): SeekBarStyle = entries.firstOrNull { it.key == key } ?: Classic
    }
}

private val TrackColor = Color(0xFF4A4660)

/** How tall the touch area of a non-classic bar is. */
internal fun styledSeekHeight(compact: Boolean): Dp = if (compact) 24.dp else 44.dp

/** What a marked stretch of the video is. */
enum class SeekMarkerKind { Intro, Outro, Other }

/** A stretch of the video (intro, outro, recap) as fractions 0..1 of its length, drawn on every seek bar style. */
data class SeekMarker(val start: Float, val end: Float, val kind: SeekMarkerKind = SeekMarkerKind.Other)

/**
 * Cuts a small gap through the bar at the start and end of every intro / outro, whichever style it is, and tints
 * those stretches with the accent colour. The gap is
 * cleared out of the drawing, so it takes the bar's own look. Apply it to the bar's drawing (not the touch area).
 */
internal fun Modifier.seekCuts(markers: List<SeekMarker>, compact: Boolean): Modifier {
    if (markers.isEmpty()) return this
    val edges = markers.flatMap { listOf(it.start, it.end) }.filter { it > 0.005f && it < 0.995f }.distinct()
    return this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            // The intro / outro stretches take a soft accent tint; SrcAtop paints only where the bar already is.
            markers.forEach { m ->
                val x0 = m.start.coerceIn(0f, 1f) * size.width
                val x1 = m.end.coerceIn(0f, 1f) * size.width
                if (x1 > x0) {
                    drawRect(
                        color = AnsuColors.Accent.copy(alpha = 0.32f),
                        topLeft = Offset(x0, 0f),
                        size = Size(x1 - x0, size.height),
                        blendMode = BlendMode.SrcAtop,
                    )
                }
            }
            val gap = (if (compact) 1.5.dp else 2.5.dp).toPx()
            edges.forEach { e ->
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(e * size.width - gap / 2f, 0f),
                    size = Size(gap, size.height),
                    blendMode = BlendMode.Clear,
                )
            }
        }
}

/** Turns skip segments into [SeekMarker]s for a video [durationMs] long. */
internal fun List<com.ansu.anime.data.repository.SkipSegment>.toSeekMarkers(durationMs: Long): List<SeekMarker> {
    if (durationMs <= 0L) return emptyList()
    return mapNotNull {
        val a = (it.startMs.toFloat() / durationMs).coerceIn(0f, 1f)
        val b = (it.endMs.toFloat() / durationMs).coerceIn(0f, 1f)
        val kind = when (it.type) {
            com.ansu.anime.data.repository.SkipType.INTRO -> SeekMarkerKind.Intro
            com.ansu.anime.data.repository.SkipType.OUTRO -> SeekMarkerKind.Outro
            else -> SeekMarkerKind.Other
        }
        if (b > a) SeekMarker(a, b, kind) else null
    }
}

private class ChapterPiece(val start: Float, val end: Float, val skip: Boolean)

/** Cuts 0..1 into the stretches between [markers]: the markers themselves (skip) and the normal parts around them. */
private fun chapterPieces(markers: List<SeekMarker>): List<ChapterPiece> {
    val pieces = ArrayList<ChapterPiece>()
    var cursor = 0f
    for (m in markers.sortedBy { it.start }) {
        val start = m.start.coerceAtLeast(cursor)
        if (m.end <= start) continue
        if (start > cursor) pieces.add(ChapterPiece(cursor, start, false))
        pieces.add(ChapterPiece(start, m.end, true))
        cursor = m.end
    }
    if (cursor < 1f) pieces.add(ChapterPiece(cursor, 1f, false))
    return pieces
}

private const val SEEK_TWO_PI = (2.0 * PI).toFloat()

private fun DrawScope.seekHandle(x: Float, cy: Float, width: Float, height: Float, color: Color) {
    drawRoundRect(color, Offset(x - width / 2f, cy - height / 2f), Size(width, height), CornerRadius(width / 2f))
}

/** A closed shape of [lobes] soft bumps around a circle, scaled so its farthest point sits at radius 1. */
private fun lobedPath(lobes: Int, amplitude: Float): Path {
    val steps = 180
    val radii = FloatArray(steps) { 1f + amplitude * cos(lobes * (it * 2 * PI / steps).toFloat()) }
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

/**
 * Draws one of the non-classic bars. [fraction] is how far playback is (0..1) and [dragging] is true while a
 * finger is on the bar, which makes the handle grow a little and, for [SeekBarStyle.Cookie], drops the small
 * inner shape back into the handle.
 */
@Composable
internal fun StyledSeekVisual(
    style: SeekBarStyle,
    fraction: Float,
    dragging: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
    buffered: Float = 0f,
    markers: List<SeekMarker> = emptyList(),
) {
    val accent = AnsuColors.Accent
    // Blends toward the palette's second colour along the played part; a solid palette stays one colour.
    val accentBrush = AnsuColors.AccentBrush
    val wavePath = remember { Path() }
    val pieces = remember(markers) { chapterPieces(markers) }
    // The wave only runs (and only redraws every frame) while the Wavy bar is the one on screen.
    val phase = if (style == SeekBarStyle.Wavy) {
        rememberInfiniteTransition(label = "wave").animateFloat(
            initialValue = 0f,
            targetValue = SEEK_TWO_PI,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
            label = "wavePhase",
        )
    } else {
        null
    }
    val cookie = remember { lobedPath(lobes = 9, amplitude = 0.09f) }
    val flower = remember { lobedPath(lobes = 5, amplitude = 0.24f) }
    val pop by animateFloatAsState(
        targetValue = if (dragging) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "seekPop",
    )
    // The inner shape starts above the handle each time a finger lands and drops into it.
    val drop = remember { Animatable(0f) }
    LaunchedEffect(dragging) {
        if (dragging) {
            drop.snapTo(-1.5f)
            drop.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 320f))
        }
    }
    val f = fraction.coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val cy = size.height / 2f
        when (style) {
            SeekBarStyle.Cookie -> {
                val trackH = (if (compact) 8.dp else 18.dp).toPx()
                val r = (if (compact) 10.dp else 19.dp).toPx() * (1f + 0.14f * pop)
                val cx = r + f * (w - 2 * r)
                drawRoundRect(TrackColor, Offset(0f, cy - trackH / 2), Size(w, trackH), CornerRadius(trackH / 2))
                drawRoundRect(accentBrush, Offset(0f, cy - trackH / 2), Size(cx.coerceAtLeast(trackH), trackH), CornerRadius(trackH / 2))
                // The handle turns as it travels, like a wheel.
                withTransform({
                    translate(cx, cy)
                    rotate(f * 1080f, Offset.Zero)
                    scale(r, r, Offset.Zero)
                }) {
                    drawPath(cookie, Color.White)
                }
                withTransform({
                    translate(cx, cy + drop.value * r * 1.6f)
                    rotate(-f * 720f, Offset.Zero)
                    scale(r * 0.46f, r * 0.46f, Offset.Zero)
                }) {
                    drawPath(flower, accent)
                }
            }

            SeekBarStyle.Dot -> {
                val thick = (if (compact) 6.dp else 12.dp).toPx() * (1f + 0.2f * pop)
                val thin = (if (compact) 1.5.dp else 3.dp).toPx()
                val dotR = thick * 0.62f
                val gap = (if (compact) 3.dp else 5.dp).toPx()
                val cx = (dotR + f * (w - 2 * dotR))
                val playedEnd = cx - dotR - gap
                if (playedEnd > 0f) {
                    drawRoundRect(accentBrush, Offset(0f, cy - thick / 2), Size(playedEnd, thick), CornerRadius(thick / 2))
                }
                drawCircle(accent, dotR, Offset(cx, cy))
                val restStart = cx + dotR + gap
                if (restStart < w) {
                    drawLine(TrackColor, Offset(restStart, cy), Offset(w, cy), strokeWidth = thin, cap = StrokeCap.Round)
                }
            }

            SeekBarStyle.Wavy -> {
                val stroke = (if (compact) 3.dp else 5.dp).toPx()
                val amp = (if (compact) 2.dp else 4.dp).toPx() * (1f + 0.4f * pop)
                val wavelength = (if (compact) 16.dp else 28.dp).toPx()
                val thumbX = (f * w).coerceIn(stroke, w - stroke)
                val ph = phase?.value ?: 0f
                val room = (if (compact) 3.dp else 5.dp).toPx()
                val waveEnd = thumbX - room
                val restStart = thumbX + room
                if (restStart < w) {
                    drawLine(TrackColor, Offset(restStart, cy), Offset(w - stroke / 2f, cy), strokeWidth = stroke * 0.6f, cap = StrokeCap.Round)
                }
                if (waveEnd > stroke) {
                    wavePath.rewind()
                    var x = stroke / 2f
                    wavePath.moveTo(x, cy + amp * sin(SEEK_TWO_PI * x / wavelength - ph))
                    while (x < waveEnd) {
                        x = minOf(x + 4f, waveEnd)
                        wavePath.lineTo(x, cy + amp * sin(SEEK_TWO_PI * x / wavelength - ph))
                    }
                    drawPath(wavePath, accent, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                seekHandle(
                    thumbX, cy,
                    (if (compact) 3.5.dp else 5.dp).toPx(),
                    (if (compact) 14.dp else 26.dp).toPx() * (1f + 0.15f * pop),
                    accent,
                )
            }

            SeekBarStyle.Squiggle -> {
                val trackH = (if (compact) 4.dp else 8.dp).toPx()
                val r = (if (compact) 6.dp else 9.dp).toPx() * (1f + 0.9f * pop)
                val cx = (r + f * (w - 2 * r)).coerceIn(r, (w - r).coerceAtLeast(r))
                drawRoundRect(TrackColor, Offset(0f, cy - trackH / 2), Size(w, trackH), CornerRadius(trackH / 2))
                drawRoundRect(accentBrush, Offset(0f, cy - trackH / 2), Size(cx.coerceAtLeast(trackH), trackH), CornerRadius(trackH / 2))
                // The flower turns as it travels, and spins faster while it is held.
                withTransform({
                    translate(cx, cy)
                    rotate(f * 1440f + pop * 180f, Offset.Zero)
                    scale(r, r, Offset.Zero)
                }) {
                    drawPath(flower, Color.White)
                }
                drawCircle(accent, r * 0.28f, Offset(cx, cy))
            }

            SeekBarStyle.Segmented -> {
                val h = (if (compact) 4.dp else 8.dp).toPx()
                val gap = (if (compact) 2.dp else 3.dp).toPx()
                val target = (if (compact) 14.dp else 24.dp).toPx()
                val n = ((w + gap) / (target + gap)).toInt().coerceAtLeast(2)
                val segW = (w - gap * (n - 1)) / n
                for (i in 0 until n) {
                    val x0 = i * (segW + gap)
                    val fill = ((f * w - x0) / segW).coerceIn(0f, 1f)
                    drawRoundRect(TrackColor, Offset(x0, cy - h / 2), Size(segW, h), CornerRadius(h / 2))
                    if (fill > 0f) {
                        drawRoundRect(accentBrush, Offset(x0, cy - h / 2), Size((segW * fill).coerceAtLeast(minOf(h, segW)), h), CornerRadius(h / 2))
                    }
                }
                seekHandle(
                    (f * w).coerceIn(2f, w - 2f), cy,
                    (if (compact) 3.dp else 5.dp).toPx(),
                    (if (compact) 12.dp else 22.dp).toPx() * (1f + 0.2f * pop),
                    Color.White,
                )
            }

            SeekBarStyle.Chapters -> {
                val h = (if (compact) 4.dp else 8.dp).toPx() * (1f + 0.25f * pop)
                val gap = (if (compact) 2.dp else 3.dp).toPx()
                pieces.forEachIndexed { i, piece ->
                    val x0 = piece.start * w + if (i == 0) 0f else gap / 2f
                    val x1 = piece.end * w - if (i == pieces.lastIndex) 0f else gap / 2f
                    if (x1 > x0) {
                        drawRoundRect(
                            if (piece.skip) accent.copy(alpha = 0.32f) else TrackColor,
                            Offset(x0, cy - h / 2), Size(x1 - x0, h), CornerRadius(h / 2),
                        )
                        val fill = ((f - piece.start) / (piece.end - piece.start)).coerceIn(0f, 1f)
                        if (fill > 0f) {
                            drawRoundRect(
                                accent, Offset(x0, cy - h / 2),
                                Size(((x1 - x0) * fill).coerceAtLeast(minOf(h, x1 - x0)), h), CornerRadius(h / 2),
                            )
                        }
                    }
                }
                seekHandle(
                    (f * w).coerceIn(2f, w - 2f), cy,
                    (if (compact) 3.dp else 5.dp).toPx(),
                    (if (compact) 12.dp else 22.dp).toPx() * (1f + 0.2f * pop),
                    Color.White,
                )
            }

            SeekBarStyle.Glow -> {
                val line = (if (compact) 2.dp else 3.dp).toPx()
                val thumbX = (f * w).coerceIn(0f, w)
                val glowBoost = 1f + 0.8f * pop
                drawLine(TrackColor, Offset(0f, cy), Offset(w, cy), strokeWidth = line, cap = StrokeCap.Round)
                if (thumbX > 0f) {
                    drawLine(accent.copy(alpha = 0.18f * glowBoost), Offset(0f, cy), Offset(thumbX, cy), strokeWidth = line * 5f, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.40f * glowBoost), Offset(0f, cy), Offset(thumbX, cy), strokeWidth = line * 2.6f, cap = StrokeCap.Round)
                    drawLine(accent, Offset(0f, cy), Offset(thumbX, cy), strokeWidth = line, cap = StrokeCap.Round)
                }
                val r = (if (compact) 4.dp else 6.dp).toPx() * (1f + 0.3f * pop)
                drawCircle(accent.copy(alpha = 0.25f * glowBoost), r * 2.2f, Offset(thumbX, cy))
                drawCircle(Color.White, r, Offset(thumbX, cy))
            }

            SeekBarStyle.Buffer -> {
                val dotR = (if (compact) 1.6.dp else 2.6.dp).toPx()
                val spacing = dotR * 2f + (if (compact) 4.dp else 6.dp).toPx()
                val n = (w / spacing).toInt().coerceAtLeast(2)
                val playedX = f * w
                val bufferedX = buffered.coerceIn(f, 1f) * w
                for (i in 0 until n) {
                    val x = (i + 0.5f) * w / n
                    val color = when {
                        x <= playedX -> accent
                        x <= bufferedX -> Color.White.copy(alpha = 0.6f)
                        else -> TrackColor
                    }
                    drawCircle(color, dotR, Offset(x, cy))
                }
                val r = (if (compact) 6.dp else 9.dp).toPx() * (1f + 0.2f * pop)
                drawCircle(Color.White, r, Offset(playedX.coerceIn(r, (w - r).coerceAtLeast(r)), cy))
            }

            SeekBarStyle.Droplet -> {
                val trackH = (if (compact) 8.dp else 16.dp).toPx()
                val baseW = (if (compact) 7.dp else 12.dp).toPx()
                val baseH = (if (compact) 16.dp else 30.dp).toPx()
                // Held, the handle stretches wide and flattens like a drop; it springs back when let go.
                val hw = baseW * (1f + 1.1f * pop)
                val hh = baseH * (1f - 0.18f * pop)
                val cx = (f * w).coerceIn(hw / 2f, (w - hw / 2f).coerceAtLeast(hw / 2f))
                drawRoundRect(TrackColor, Offset(0f, cy - trackH / 2), Size(w, trackH), CornerRadius(trackH / 2))
                drawRoundRect(accentBrush, Offset(0f, cy - trackH / 2), Size(cx.coerceAtLeast(trackH), trackH), CornerRadius(trackH / 2))
                drawRoundRect(Color.White, Offset(cx - hw / 2f, cy - hh / 2f), Size(hw, hh), CornerRadius(minOf(hw, hh) / 2f))
            }

            SeekBarStyle.Classic -> Unit
        }
    }
}

/**
 * The Classic bar with the Minimal sketch's floating handle: played part, a small gap, the handle, a small gap,
 * then the rest of the track. Same sizes as the old Classic bar, so only the gaps are new.
 */
@Composable
internal fun ClassicSeekVisual(
    fraction: Float,
    trackHeight: Dp,
    thumbWidth: Dp,
    thumbHeight: Dp,
    showEndDot: Boolean,
    modifier: Modifier = Modifier,
) {
    val accent = AnsuColors.Accent
    Canvas(modifier = modifier) {
        val h = trackHeight.toPx()
        val tw = thumbWidth.toPx()
        val th = thumbHeight.toPx()
        val gap = tw / 2f + 5.dp.toPx()
        val cy = size.height / 2f
        val x = (fraction * size.width).coerceIn(tw / 2f, (size.width - tw / 2f).coerceAtLeast(tw / 2f))
        val playedW = x - gap
        if (playedW > 0f) {
            drawRoundRect(accent.copy(alpha = 0.85f), Offset(0f, cy - h / 2f), Size(playedW, h), CornerRadius(minOf(h, playedW) / 2f))
        }
        val restX = x + gap
        val restW = size.width - restX
        if (restW > 0f) {
            drawRoundRect(TrackColor, Offset(restX, cy - h / 2f), Size(restW, h), CornerRadius(minOf(h, restW) / 2f))
            if (showEndDot && restW > 16.dp.toPx()) drawCircle(accent, 2.5.dp.toPx(), Offset(size.width - 8.dp.toPx() - 2.5.dp.toPx(), cy))
        }
        drawRoundRect(accent, Offset(x - tw / 2f, cy - th / 2f), Size(tw, th), CornerRadius(tw / 2f))
    }
}
