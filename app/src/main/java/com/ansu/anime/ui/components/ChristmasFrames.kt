package com.ansu.anime.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ansu.anime.data.prefs.PosterFrameStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** True while the "Icy banner frame" developer option is on (the Your Next Watch / New Anime / New Movies cards). */
val LocalBannerFrame = staticCompositionLocalOf { false }

/** Which Christmas frame vertical posters get; [PosterFrameStyle.Off] when none (or Developer options are off). */
val LocalPosterFrame = staticCompositionLocalOf { PosterFrameStyle.Off }

private val IceWhite = Color(0xFFF4FBFF)
private val IceLight = Color(0xFFCFEAFF)
private val IceMid = Color(0xFF8FC8F5)
private val IceLine = Color(0xFF3B6FA0)
private val SnowShadow = Color(0xFFBFD9EE)
private val CandyRed = Color(0xFFE0343F)
private val CandyWhite = Color(0xFFFFF6F6)
private val InkLine = Color(0xFF3A3F47)

// ---------------------------------------------------------------------------------------------------------------------
// Shared pieces
// ---------------------------------------------------------------------------------------------------------------------

private fun DrawScope.snowflake(c: Offset, r: Float, w: Float, color: Color) {
    for (k in 0 until 6) {
        rotate(60f * k, pivot = c) {
            drawLine(color, c, c + Offset(0f, -r), w, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.6f), c + Offset(-r * 0.27f, -r * 0.87f), w, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.6f), c + Offset(r * 0.27f, -r * 0.87f), w, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.33f), c + Offset(-r * 0.2f, -r * 0.53f), w, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.33f), c + Offset(r * 0.2f, -r * 0.53f), w, StrokeCap.Round)
        }
    }
    drawCircle(color, w * 1.4f, c)
}

/** A four-point sparkle with concave sides. */
private fun DrawScope.sparkle(c: Offset, r: Float, fill: Color, line: Color, lineWidth: Float) {
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticBezierTo(c.x, c.y, c.x + r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y + r)
        quadraticBezierTo(c.x, c.y, c.x - r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(p, fill)
    drawPath(p, line, style = Stroke(lineWidth, join = StrokeJoin.Round))
}

private fun starPath(c: Offset, outer: Float, inner: Float): Path = Path().apply {
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val a = (-90.0 + i * 36.0) * PI / 180.0
        val x = c.x + (r * cos(a)).toFloat()
        val y = c.y + (r * sin(a)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun DrawScope.snowMound(x: Float, y: Float, wd: Float, ht: Float) {
    drawOval(SnowShadow, Offset(x, y + ht * 0.2f), Size(wd, ht))
    drawOval(Color.White, Offset(x, y), Size(wd, ht))
}

private fun hollyLeaf(len: Float, wid: Float): Path = Path().apply {
    val top = listOf(
        0.12f to -0.22f, 0.2f to -0.12f, 0.31f to -0.38f, 0.4f to -0.22f,
        0.54f to -0.34f, 0.62f to -0.16f, 0.8f to -0.14f,
    )
    moveTo(0f, 0f)
    top.forEach { (x, y) -> lineTo(x * len, y * wid) }
    lineTo(len, 0f)
    top.reversed().forEach { (x, y) -> lineTo(x * len, -y * wid) }
    close()
}

private fun DrawScope.holly(base: Offset, s: Float) {
    val leaf = hollyLeaf(30f * s, 26f * s)
    val green = Brush.linearGradient(
        listOf(Color(0xFF5BAA5F), Color(0xFF2E7A3F)),
        start = Offset.Zero, end = Offset(30f * s, 0f),
    )
    val dark = Color(0xFF1F5A2E)
    listOf(-18f to 1f, 70f to 0.9f, 38f to 0.78f).forEach { (deg, k) ->
        withTransform({
            translate(base.x, base.y)
            rotate(deg, Offset.Zero)
            scale(k, k, Offset.Zero)
        }) {
            drawPath(leaf, green)
            drawPath(leaf, dark, style = Stroke(0.9f * s, join = StrokeJoin.Round))
            drawLine(dark, Offset.Zero, Offset(26f * s, 0f), 0.8f * s, StrokeCap.Round)
        }
    }
    listOf(Offset(-1.5f, -2f), Offset(3f, -1f), Offset(0f, 3f), Offset(4.5f, 3.5f)).forEach { o ->
        val c = base + Offset(o.x * s, o.y * s)
        drawCircle(Color(0xFFD62839), 3.6f * s, c)
        drawCircle(Color(0xFF7E1020), 3.6f * s, c, style = Stroke(0.7f * s))
        drawCircle(Color.White.copy(alpha = 0.8f), 0.9f * s, c + Offset(-1.1f * s, -1.1f * s))
    }
}

/** A pale icy-blue gift with a white ribbon and bow, for the glass frame. */
private fun DrawScope.iceGift(x: Float, y: Float, gw: Float, gh: Float, s: Float) {
    val body = Brush.linearGradient(
        listOf(Color(0xFFB7DDFB), Color(0xFF6FAEE3)),
        start = Offset(x, y), end = Offset(x + gw, y + gh),
    )
    drawRoundRect(body, Offset(x, y), Size(gw, gh), CornerRadius(2.5f * s))
    drawRect(Color.White.copy(alpha = 0.75f), Offset(x, y + gh * 0.5f), Size(gw, gh * 0.14f))
    drawRoundRect(Color.White.copy(alpha = 0.8f), Offset(x - 1f * s, y), Size(gw + 2f * s, gh * 0.24f), CornerRadius(2f * s))
    drawRect(Color.White.copy(alpha = 0.95f), Offset(x + gw * 0.42f, y), Size(gw * 0.16f, gh))
    drawRoundRect(IceLine.copy(alpha = 0.7f), Offset(x, y), Size(gw, gh), CornerRadius(2.5f * s), style = Stroke(0.8f * s))
    val c = Offset(x + gw / 2f, y)
    val bow = Path().apply {
        moveTo(c.x, c.y)
        cubicTo(c.x - 9f * s, c.y - 11f * s, c.x - 12f * s, c.y - 1f * s, c.x, c.y)
        moveTo(c.x, c.y)
        cubicTo(c.x + 9f * s, c.y - 11f * s, c.x + 12f * s, c.y - 1f * s, c.x, c.y)
    }
    drawPath(bow, Color.White)
    drawPath(bow, IceLine.copy(alpha = 0.7f), style = Stroke(0.8f * s))
    drawCircle(Color.White, 2f * s, c)
    drawCircle(IceLine.copy(alpha = 0.7f), 2f * s, c, style = Stroke(0.7f * s))
}

// ---------------------------------------------------------------------------------------------------------------------
// Candy cane poster frame (vertical)
// ---------------------------------------------------------------------------------------------------------------------

/**
 * A candy-cane striped band round the whole poster (red and white stripes that follow the rounded corners, thin dark
 * outlines on both edges), with holly and a little snow in the top-left corner. Measured against a 200 x 300 poster.
 */
fun Modifier.candyFrame(corner: Dp): Modifier = drawWithCache {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@drawWithCache onDrawWithContent { drawContent() }
    val s = w / 200f
    val cr = corner.toPx()
    val band = 8f * s
    val half = band / 2f
    val innerR = (cr - band).coerceAtLeast(2f * s)
    val ring = Path().apply {
        fillType = PathFillType.EvenOdd
        addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(cr)))
        addRoundRect(RoundRect(band, band, w - band, h - band, CornerRadius(innerR)))
    }
    // The stripes are laid along the band's centre line so they turn the corners with it.
    val centre = Path().apply {
        addRoundRect(RoundRect(half, half, w - half, h - half, CornerRadius((cr - half).coerceAtLeast(1f))))
    }
    val pm = PathMeasure()
    pm.setPath(centre, false)
    val len = pm.length
    val reds = Path()
    if (len > 1f) {
        val count = (len / (15f * s)).roundToInt().coerceAtLeast(1)
        val step = len / count
        val redLen = step * 0.5f
        val slant = band * 0.9f
        val reach = half + 1f * s
        fun at(d: Float): Offset = pm.getPosition(((d % len) + len) % len)
        fun nrm(d: Float): Offset {
            val t = pm.getTangent(((d % len) + len) % len)
            return Offset(-t.y, t.x)
        }
        for (i in 0 until count) {
            val d0 = i * step
            val d1 = d0 + redLen
            val a = at(d0) + nrm(d0) * reach
            val b = at(d1) + nrm(d1) * reach
            val c = at(d1 + slant) - nrm(d1 + slant) * reach
            val d = at(d0 + slant) - nrm(d0 + slant) * reach
            reds.moveTo(a.x, a.y)
            reds.lineTo(b.x, b.y)
            reds.lineTo(c.x, c.y)
            reds.lineTo(d.x, d.y)
            reds.close()
        }
    }

    onDrawWithContent {
        drawContent()
        drawPath(ring, CandyWhite)
        clipPath(ring) { drawPath(reds, CandyRed) }
        // A soft shadow on the inner edge makes the band read as a round candy cane.
        drawRoundRect(
            Color.Black.copy(alpha = 0.14f), Offset(band, band), Size(w - 2 * band, h - 2 * band),
            CornerRadius(innerR), style = Stroke(1.6f * s),
        )
        drawRoundRect(InkLine, Offset.Zero, Size(w, h), CornerRadius(cr), style = Stroke(0.9f * s))
        drawRoundRect(
            InkLine, Offset(band, band), Size(w - 2 * band, h - 2 * band),
            CornerRadius(innerR), style = Stroke(0.9f * s),
        )
        // Snow resting on the top edge, beside the holly.
        snowMound(26f * s, 1.5f * s, 24f * s, 11f * s)
        snowMound(42f * s, 0f, 30f * s, 12f * s)
        snowMound(62f * s, 2.5f * s, 22f * s, 9f * s)
        // Pinned right on the band's corner (the middle of its curve), its leaves running along both edges.
        val pin = cr - (cr - half) * 0.7071f
        holly(Offset(pin + 1.5f * s, pin + 1.5f * s), s)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// Icy glass poster frame (vertical)
// ---------------------------------------------------------------------------------------------------------------------

/**
 * Thin icy-blue glass all the way round the poster: a see-through band with an uneven inner edge, a glossy sheen,
 * icicles hanging along the top, a frosted snowflake top-left and a gift bottom-left. Measured against 200 x 300.
 */
fun Modifier.glassFrame(corner: Dp): Modifier = drawWithCache {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@drawWithCache onDrawWithContent { drawContent() }
    val s = w / 200f
    val cr = corner.toPx()
    fun p(x: Float, y: Float) = Offset(x * s, y * s)

    var seed = (w * 29f + h * 13f).toInt().coerceAtLeast(1)
    fun r(): Float {
        seed = ((seed.toLong() * 9301L + 49297L) % 233280L).toInt()
        return seed / 233280f
    }
    fun off() = (4.2f + r() * 1.6f) * s
    val pts = ArrayList<Offset>()
    val step = 6f * s
    var x = 12f * s
    while (x <= w - 12f * s) { pts += Offset(x, off()); x += step }
    var y = 12f * s
    while (y <= h - 12f * s) { pts += Offset(w - off(), y); y += step }
    x = w - 12f * s
    while (x >= 12f * s) { pts += Offset(x, h - off()); x -= step }
    y = h - 12f * s
    while (y >= 12f * s) { pts += Offset(off(), y); y -= step }
    if (pts.size < 3) return@drawWithCache onDrawWithContent { drawContent() }

    val inner = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        close()
    }
    val ring = Path().apply {
        fillType = PathFillType.EvenOdd
        addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(cr)))
        addPath(inner)
    }
    val glass = Brush.linearGradient(
        listOf(
            IceWhite.copy(alpha = 0.9f), IceLight.copy(alpha = 0.72f),
            IceMid.copy(alpha = 0.62f), IceWhite.copy(alpha = 0.85f),
        ),
        start = Offset.Zero, end = Offset(w, h),
    )
    val sheen = Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.6f), Color.Transparent, Color.White.copy(alpha = 0.3f)),
        start = Offset.Zero, end = Offset(w * 0.7f, h * 0.7f),
    )
    val iceFill = Brush.verticalGradient(
        listOf(IceWhite.copy(alpha = 0.92f), IceMid.copy(alpha = 0.7f)),
        startY = 0f, endY = 34f * s,
    )
    // x, length, base width (poster units)
    val icicles = listOf(
        Triple(40f, 14f, 5f), Triple(62f, 8f, 4f), Triple(88f, 19f, 6f), Triple(118f, 10f, 4.5f),
        Triple(142f, 16f, 5.5f), Triple(165f, 9f, 4f), Triple(184f, 13f, 5f),
    ).map { (ix, len, bw) ->
        val top = 5f * s
        Path().apply {
            moveTo((ix - bw / 2f) * s, top)
            quadraticBezierTo((ix - bw * 0.15f) * s, top + len * 0.5f * s, ix * s, top + len * s)
            quadraticBezierTo((ix + bw * 0.15f) * s, top + len * 0.5f * s, (ix + bw / 2f) * s, top)
            close()
        } to Offset(ix * s, top)
    }

    onDrawWithContent {
        drawContent()
        drawPath(ring, glass)
        drawPath(ring, sheen)
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset.Zero, Size(w, h), CornerRadius(cr), style = Stroke(0.9f * s))
        drawPath(inner, IceLine.copy(alpha = 0.55f), style = Stroke(0.8f * s, join = StrokeJoin.Round))

        icicles.forEach { (path, base) ->
            drawPath(path, iceFill)
            drawPath(path, Color.White.copy(alpha = 0.8f), style = Stroke(0.6f * s, join = StrokeJoin.Round))
            drawLine(Color.White.copy(alpha = 0.7f), base + Offset(0f, 1.5f * s), base + Offset(0f, 6f * s), 0.6f * s, StrokeCap.Round)
        }

        // Frosted snowflake, top-left.
        drawCircle(
            Brush.radialGradient(
                listOf(IceWhite.copy(alpha = 0.65f), Color.Transparent),
                center = p(14f, 14f), radius = 24f * s,
            ),
            radius = 24f * s, center = p(14f, 14f),
        )
        snowflake(p(15f, 15f), 15f * s, 3.4f * s, IceMid.copy(alpha = 0.85f))
        snowflake(p(15f, 15f), 15f * s, 1.5f * s, Color.White)

        iceGift(11f * s, 268f * s, 30f * s, 25f * s, s)
        sparkle(p(172f, 44f), 5f * s, Color.White.copy(alpha = 0.95f), IceMid, 0.6f * s)
        sparkle(p(30f, 232f), 4f * s, Color.White.copy(alpha = 0.9f), IceMid, 0.6f * s)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// Icy banner frame (horizontal)
// ---------------------------------------------------------------------------------------------------------------------

/**
 * The frame for the wide banner cards: an icy rim with candy-cane posts down both sides, snow on the top beam with a
 * few icicles under it, a snow drift along the bottom, a red bow top-left, a little tree bottom-right and sparkles.
 * Does nothing while [LocalBannerFrame] is off. Everything is measured against a 176 dp tall card.
 */
fun Modifier.bannerIceFrame(corner: Dp = 20.dp): Modifier = composed {
    if (!LocalBannerFrame.current) Modifier else Modifier.drawBannerFrame(corner)
}

private fun Modifier.drawBannerFrame(corner: Dp): Modifier = drawWithCache {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@drawWithCache onDrawWithContent { drawContent() }
    val u = h / 176f
    val cr = corner.toPx()
    val t = 6f * u
    val innerR = (cr - t).coerceAtLeast(3f * u)
    val ring = Path().apply {
        fillType = PathFillType.EvenOdd
        addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(cr)))
        addRoundRect(RoundRect(t, t, w - t, h - t, CornerRadius(innerR)))
    }
    val iceBrush = Brush.linearGradient(
        listOf(IceWhite, IceLight, IceMid, IceLight, IceWhite),
        start = Offset.Zero, end = Offset(w, h),
    )

    // Candy-cane posts: stripes lean up to the right, on the straight part of both sides only.
    val stripes = Path().apply {
        val period = 15f * u
        val redH = 7.5f * u
        val sl = 5f * u
        var y = cr
        while (y < h - cr + period) {
            moveTo(0f, y); lineTo(t, y - sl); lineTo(t, y - sl + redH); lineTo(0f, y + redH); close()
            moveTo(w - t, y); lineTo(w, y - sl); lineTo(w, y - sl + redH); lineTo(w - t, y + redH); close()
            y += period
        }
    }

    // Snow drift along the bottom.
    fun driftTop(px: Float): Float =
        h - t - (2.4f + 1.6f * sin(px / (13f * u)) + 0.9f * sin(px / (4.6f * u) + 1f)) * u
    val crestPts = ArrayList<Offset>()
    var cx = t
    while (cx < w - t) { crestPts += Offset(cx, driftTop(cx)); cx += 3f * u }
    crestPts += Offset(w - t, driftTop(w - t))
    val crest = Path().apply {
        moveTo(crestPts[0].x, crestPts[0].y)
        for (i in 1 until crestPts.size) lineTo(crestPts[i].x, crestPts[i].y)
    }
    val drift = Path().apply {
        moveTo(crestPts[0].x, crestPts[0].y)
        for (i in 1 until crestPts.size) lineTo(crestPts[i].x, crestPts[i].y)
        lineTo(w - t, h - t + 1f)
        lineTo(t, h - t + 1f)
        close()
    }

    // Icicles under the top beam: position (fraction of the width), length, base width.
    val iceFill = Brush.verticalGradient(
        listOf(IceWhite.copy(alpha = 0.95f), IceMid.copy(alpha = 0.8f)),
        startY = t, endY = t + 14f * u,
    )
    val icicles = listOf(
        Triple(0.36f, 13f, 5f), Triple(0.50f, 8f, 4f), Triple(0.70f, 11f, 4.5f), Triple(0.88f, 7f, 3.5f),
    ).map { (fx, len, bw) ->
        val ix = fx * w
        val top = t - 1f * u
        Path().apply {
            moveTo(ix - bw / 2f * u, top)
            quadraticBezierTo(ix - bw * 0.15f * u, top + len * 0.5f * u, ix, top + len * u)
            quadraticBezierTo(ix + bw * 0.15f * u, top + len * 0.5f * u, ix + bw / 2f * u, top)
            close()
        }
    }

    // The red bow, hanging on the top-left corner.
    // Tied over the corner: its loops overlap both the top and the left band so it reads as attached.
    val k = Offset(16f * u, 11f * u)
    val b = 0.72f * u
    fun bx(dx: Float) = k.x + dx * b
    fun by(dy: Float) = k.y + dy * b
    val loopL = Path().apply {
        moveTo(k.x, k.y)
        cubicTo(bx(-6f), by(-13f), bx(-21f), by(-8f), bx(-17f), by(3f))
        cubicTo(bx(-14f), by(9f), bx(-6f), by(5f), k.x, k.y)
    }
    val loopR = Path().apply {
        moveTo(k.x, k.y)
        cubicTo(bx(6f), by(-13f), bx(21f), by(-8f), bx(17f), by(3f))
        cubicTo(bx(14f), by(9f), bx(6f), by(5f), k.x, k.y)
    }
    val tailL = Path().apply {
        moveTo(bx(-3f), by(2f)); lineTo(bx(2f), by(2f)); lineTo(bx(-3f), by(30f))
        lineTo(bx(-6.5f), by(26f)); lineTo(bx(-10f), by(29f)); close()
    }
    val tailR = Path().apply {
        moveTo(bx(3f), by(2f)); lineTo(bx(-2f), by(2f)); lineTo(bx(3f), by(30f))
        lineTo(bx(6.5f), by(26f)); lineTo(bx(10f), by(29f)); close()
    }
    val bowRed = Brush.linearGradient(
        listOf(Color(0xFFF0505F), Color(0xFFC62838)),
        start = Offset(k.x - 16f * b, k.y - 10f * b), end = Offset(k.x + 16f * b, k.y + 30f * b),
    )
    val bowEdge = Color(0xFF7E1020)

    // A small tree bottom-right.
    val tx = w - 30f * u
    val yb = h - 7f * u
    fun tier(cxx: Float, apex: Float, base: Float, hw: Float): Path = Path().apply {
        moveTo(cxx, apex)
        lineTo(cxx + hw, base)
        quadraticBezierTo(cxx, base + 2f * u, cxx - hw, base)
        close()
    }
    val tier1 = tier(tx, yb - 31f * u, yb - 11f * u, 17f * u)
    val tier2 = tier(tx, yb - 43f * u, yb - 25f * u, 13f * u)
    val tier3 = tier(tx, yb - 54f * u, yb - 38f * u, 9.5f * u)
    val treeGreen = Brush.verticalGradient(
        listOf(Color(0xFF3FA467), Color(0xFF1E6B3E)),
        startY = yb - 54f * u, endY = yb - 8f * u,
    )
    val treeEdge = Color(0xFF14452A)
    fun cap(cxx: Float, apex: Float, base: Float, hw: Float): Path {
        val ht = (base - apex) * 0.38f
        val cw = hw * 0.38f
        return Path().apply {
            moveTo(cxx, apex)
            lineTo(cxx + cw, apex + ht)
            quadraticBezierTo(cxx + cw * 0.4f, apex + ht * 0.7f, cxx, apex + ht * 1.05f)
            quadraticBezierTo(cxx - cw * 0.4f, apex + ht * 0.7f, cxx - cw, apex + ht)
            close()
        }
    }
    val caps = listOf(
        cap(tx, yb - 31f * u, yb - 11f * u, 17f * u),
        cap(tx, yb - 43f * u, yb - 25f * u, 13f * u),
        cap(tx, yb - 54f * u, yb - 38f * u, 9.5f * u),
    )
    val star = starPath(Offset(tx, yb - 57f * u), 5f * u, 2.2f * u)

    onDrawWithContent {
        drawContent()

        // Ice rim and candy-cane posts.
        drawPath(ring, iceBrush)
        clipPath(ring) {
            clipRect(0f, cr, w, h - cr) {
                drawRect(CandyWhite, Offset(0f, cr), Size(t, h - 2 * cr))
                drawRect(CandyWhite, Offset(w - t, cr), Size(t, h - 2 * cr))
                drawPath(stripes, CandyRed)
            }
        }
        drawRoundRect(IceLine.copy(alpha = 0.8f), Offset.Zero, Size(w, h), CornerRadius(cr), style = Stroke(0.9f * u))
        drawRoundRect(
            IceLine.copy(alpha = 0.8f), Offset(t, t), Size(w - 2 * t, h - 2 * t),
            CornerRadius(innerR), style = Stroke(0.8f * u),
        )

        // Snow on the top beam and on the posts.
        snowMound(0.30f * w - 14f * u, -0.5f * u, 28f * u, 8f * u)
        snowMound(0.58f * w - 11f * u, -0.5f * u, 22f * u, 7f * u)
        snowMound(0.82f * w - 13f * u, -0.5f * u, 26f * u, 8f * u)
        snowMound(-2f * u, 0.66f * h, t + 4f * u, 6f * u)
        snowMound(w - t - 2f * u, 0.22f * h, t + 4f * u, 6f * u)

        // Icicles.
        icicles.forEach { ic ->
            drawPath(ic, iceFill)
            drawPath(ic, IceLine.copy(alpha = 0.5f), style = Stroke(0.6f * u, join = StrokeJoin.Round))
        }

        // Snow drift along the bottom.
        drawPath(drift, Color.White.copy(alpha = 0.96f))
        drawPath(crest, IceMid.copy(alpha = 0.55f), style = Stroke(0.8f * u, join = StrokeJoin.Round))

        // Tree.
        drawRect(Color(0xFF6B4A32), Offset(tx - 2.5f * u, yb - 9f * u), Size(5f * u, 6f * u))
        listOf(tier1, tier2, tier3).forEach { tr ->
            drawPath(tr, treeGreen)
            drawPath(tr, treeEdge.copy(alpha = 0.85f), style = Stroke(0.8f * u, join = StrokeJoin.Round))
        }
        caps.forEach { drawPath(it, Color.White.copy(alpha = 0.95f)) }
        drawCircle(Color(0xFFE0343F), 2.3f * u, Offset(tx - 7f * u, yb - 15f * u))
        drawCircle(Color(0xFF8FC8F5), 2.3f * u, Offset(tx + 8f * u, yb - 17f * u))
        drawCircle(Color(0xFFF4C542), 2.1f * u, Offset(tx + 1f * u, yb - 24f * u))
        drawCircle(Color(0xFFE0343F), 2f * u, Offset(tx - 5f * u, yb - 31f * u))
        drawCircle(Color(0xFF8FC8F5), 1.9f * u, Offset(tx + 5f * u, yb - 41f * u))
        drawPath(star, Color(0xFFFFE27A))
        drawPath(star, Color(0xFFC79A1E), style = Stroke(0.6f * u, join = StrokeJoin.Round))

        // Sparkles and two small baubles.
        sparkle(Offset(0.86f * w, 0.30f * h), 6f * u, Color.White.copy(alpha = 0.95f), IceMid, 0.6f * u)
        sparkle(Offset(0.16f * w, 0.58f * h), 5.5f * u, Color.White.copy(alpha = 0.9f), IceMid, 0.6f * u)
        sparkle(Offset(0.93f * w - 4f * u, 0.64f * h), 4f * u, Color.White.copy(alpha = 0.9f), IceMid, 0.6f * u)
        drawCircle(Color.White.copy(alpha = 0.85f), 1.7f * u, Offset(0.84f * w, 0.5f * h))
        drawCircle(IceMid, 1.7f * u, Offset(0.84f * w, 0.5f * h), style = Stroke(0.5f * u))
        drawCircle(Color.White.copy(alpha = 0.85f), 1.4f * u, Offset(0.93f * w - 6f * u, 0.4f * h))
        drawCircle(IceMid, 1.4f * u, Offset(0.93f * w - 6f * u, 0.4f * h), style = Stroke(0.5f * u))

        // Bow, on top of everything.
        drawPath(tailL, bowRed)
        drawPath(tailL, bowEdge, style = Stroke(0.7f * u, join = StrokeJoin.Round))
        drawPath(tailR, bowRed)
        drawPath(tailR, bowEdge, style = Stroke(0.7f * u, join = StrokeJoin.Round))
        drawPath(loopL, bowRed)
        drawPath(loopL, bowEdge, style = Stroke(0.7f * u, join = StrokeJoin.Round))
        drawPath(loopR, bowRed)
        drawPath(loopR, bowEdge, style = Stroke(0.7f * u, join = StrokeJoin.Round))
        drawLine(Color.White.copy(alpha = 0.4f), Offset(bx(-6f), by(-4f)), Offset(bx(-15f), by(-1f)), 0.9f * u, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.4f), Offset(bx(6f), by(-4f)), Offset(bx(15f), by(-1f)), 0.9f * u, StrokeCap.Round)
        drawCircle(Color(0xFFB01E2E), 3.2f * u, k)
        drawCircle(bowEdge, 3.2f * u, k, style = Stroke(0.7f * u))
        drawCircle(Color.White.copy(alpha = 0.5f), 1f * u, k + Offset(-1f * u, -1f * u))
    }
}
