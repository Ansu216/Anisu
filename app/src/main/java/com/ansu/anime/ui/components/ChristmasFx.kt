package com.ansu.anime.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.theme.AnsuColors
import com.ansu.anime.ui.theme.AnsuTheme
import kotlin.math.PI
import kotlin.math.sin

/**
 * The small Christmas animations, each behind its own switch in Developer options. An effect is on when its id is in
 * [LocalChristmasFx]; the set is empty unless Developer options are unlocked.
 */
val LocalChristmasFx = staticCompositionLocalOf<Set<String>> { emptySet() }

/** The id and label of every Christmas animation, in the order Developer options lists them. */
object ChristmasFx {
    val all: List<Triple<String, String, String>> = listOf(
        Triple("startup", "Start-up snow", "The Santa hat wobbles when it lands and snow falls over the logo."),
        Triple("refresh", "Snowflake refresh", "Pull to refresh turns a snowflake as you pull and spins it while loading."),
        Triple("spinner", "Fairy-light spinner", "Loading spinners become a ring of twinkling fairy lights."),
        Triple("tabbar", "Christmas navigation bar", "Sketched Christmas tab icons with icicles hanging under the bar."),
        Triple("headerlights", "Header fairy lights", "A twinkling string of lights above each shelf title, like Trending Anime."),
        Triple("seestar", "See more star", "The shelf arrow becomes a pulsing gold star that throws sparkles when pressed."),
        Triple("frost", "Frosty edges", "Frost creeps in from the corners of Home and Search while they load."),
        Triple("hero", "Details snow and icicles", "Snow drifts over the details banner and icicles hang under the title."),
        Triple("player", "Player snow and gift chip", "Faint snow over the paused picture, and a gift on the Skip intro/outro chip."),
        Triple("gift", "Download gift", "The episode download button fills a gift with red as it downloads and pops the lid when saved."),
        Triple("sleigh", "Sleigh Easter egg", "Three quick taps on the logo in About send Santa's sleigh across the screen."),
        Triple("crack", "Cracking ice Easter egg", "Press and hold an ice-framed poster and the ice cracks. Needs the Ice poster frame."),
        Triple("countdown", "Christmas countdown", "A chip on Home counts the days to Christmas, with confetti on the day."),
    )
}

@Composable
fun christmasFxOn(id: String): Boolean = id in LocalChristmasFx.current

/** [AnsuTheme] with the Christmas animation switches provided to everything inside it. */
@Composable
fun ChristmasAnsuTheme(container: AppContainer, content: @Composable () -> Unit) {
    val fx by container.appearancePrefs.christmasFx.collectAsStateWithLifecycle()
    val developer by container.appearancePrefs.developerUnlocked.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalChristmasFx provides (if (developer) fx else emptySet())) {
        AnsuTheme {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
                content()
                SleighOverlay()
            }
        }
    }
}

private fun DrawScope.flake(c: Offset, r: Float, color: Color, stroke: Float) {
    for (k in 0 until 6) {
        rotate(60f * k, pivot = c) {
            drawLine(color, c, c + Offset(0f, -r), stroke, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.6f), c + Offset(-r * 0.27f, -r * 0.87f), stroke, StrokeCap.Round)
            drawLine(color, c + Offset(0f, -r * 0.6f), c + Offset(r * 0.27f, -r * 0.87f), stroke, StrokeCap.Round)
        }
    }
}

// ---------------------------------------------------------------- 1. Start-up snow

/** Snow drifting down over the logo while the start-up animation plays. */
@Composable
fun LogoSnow(modifier: Modifier = Modifier, alpha: Float = 0.9f) {
    val clock = rememberInfiniteTransition(label = "logoSnow")
    val t by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart), label = "t")
    Canvas(modifier) {
        val d = density
        for (i in 0 until 18) {
            val a = ((i * 7919) % 97) / 97f
            val k = 1f + (i % 2)
            val ph = ((i * 104729) % 89) / 89f
            val y = (((t * k + ph) % 1f) * (size.height + 12f * d)) - 6f * d
            val x = a * size.width + sin(((t * k + ph) * 2f * PI).toFloat()) * 6f * d
            drawCircle(Color.White.copy(alpha = alpha), (1.2f + (i % 3) * 0.7f) * d, Offset(x, y))
        }
    }
}

// ---------------------------------------------------------------- 2. Snowflake pull-to-refresh

/** A snowflake that turns as it is pulled down, then spins while the list reloads. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnowflakeRefreshIndicator(state: PullToRefreshState, isRefreshing: Boolean, modifier: Modifier = Modifier) {
    val clock = rememberInfiniteTransition(label = "refreshFlake")
    val spin by clock.animateFloat(0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "spin")
    Canvas(
        modifier
            .size(40.dp)
            .graphicsLayer {
                val pull = state.distanceFraction
                val shown = if (isRefreshing) 1f else pull.coerceIn(0f, 1f)
                alpha = shown
                translationY = (if (isRefreshing) 1f else pull.coerceIn(0f, 1.3f)) * 44.dp.toPx() - 20.dp.toPx()
                rotationZ = if (isRefreshing) spin else pull * 270f
                val s = 0.6f + 0.4f * shown
                scaleX = s
                scaleY = s
            },
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color.Black.copy(alpha = 0.45f), size.minDimension / 2f, c)
        flake(c, size.minDimension * 0.34f, Color.White, 1.8f * density)
        drawCircle(Color(0xFF8FC8F5), 2.2f * density, c)
    }
}

// ---------------------------------------------------------------- 3. Fairy-light spinner

private val BulbPalette = listOf(Color(0xFFFF4D4D), Color(0xFF4DDB7A), Color(0xFFFFD54A), Color(0xFF5AB8FF))

/**
 * Drop-in for the indeterminate [CircularProgressIndicator]: the same size rules (the caller's size wins, 48 dp
 * otherwise), but while "Fairy-light spinner" is on it draws a ring of coloured lights that chase each other.
 * Calls with a `progress` stay on the real indicator; they are not used through here.
 */
@Composable
fun ChristmasProgress(
    modifier: Modifier = Modifier,
    color: Color = AnsuColors.Accent,
    strokeWidth: Dp = 4.dp,
) {
    if (!christmasFxOn("spinner")) {
        CircularProgressIndicator(modifier = modifier, color = color, strokeWidth = strokeWidth)
        return
    }
    val clock = rememberInfiniteTransition(label = "lights")
    val t by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart), label = "t")
    Canvas(modifier.size(48.dp)) {
        val n = 8
        val r = size.minDimension / 2f - strokeWidth.toPx()
        val c = Offset(size.width / 2f, size.height / 2f)
        for (i in 0 until n) {
            val ang = (2f * PI * i / n - PI / 2).toFloat()
            // The light "at the head" is biggest and brightest; the ones behind it fade like a comet tail.
            val behind = (((t * n) - i) % n + n) % n / n
            val glow = 1f - behind
            val col = BulbPalette[i % BulbPalette.size]
            val p = Offset(c.x + r * kotlin.math.cos(ang), c.y + r * sin(ang))
            val base = strokeWidth.toPx() * (0.5f + 0.5f * glow)
            drawCircle(col.copy(alpha = 0.25f * glow), base * 2.2f, p)
            drawCircle(col.copy(alpha = 0.35f + 0.65f * glow), base, p)
        }
    }
}

// ---------------------------------------------------------------- 4. Snowy tab bar

/** A little snow cap sitting on top of whatever it is applied to (the selected tab icon). */
fun Modifier.snowCap(): Modifier = drawWithContent {
    drawContent()
    val d = density
    val w = size.width
    val cap = Path().apply {
        moveTo(w * 0.12f, 3f * d)
        quadraticBezierTo(w * 0.5f, -7f * d, w * 0.88f, 3f * d)
        quadraticBezierTo(w * 0.78f, 6f * d, w * 0.66f, 3.5f * d)
        quadraticBezierTo(w * 0.55f, 7.5f * d, w * 0.45f, 3.5f * d)
        quadraticBezierTo(w * 0.32f, 6.5f * d, w * 0.12f, 3f * d)
        close()
    }
    drawPath(cap, Color.White)
    drawPath(cap, Color(0xFFBFD9F2), style = Stroke(width = 0.6f * d))
}

/** A thin dusting of snow along the top edge of whatever it is applied to (the bar's glass). */
fun Modifier.snowDust(): Modifier = drawWithContent {
    drawContent()
    val d = density
    val w = size.width
    val dust = Path().apply {
        moveTo(0f, 0f)
        var x = 0f
        var i = 0
        while (x < w) {
            val bump = (2f + ((i * 37) % 5)) * d
            quadraticBezierTo(x + 4f * d, bump * 1.7f, x + 8f * d, 0f)
            x += 8f * d
            i++
        }
        lineTo(w, 0f)
        close()
    }
    drawPath(dust, Color.White.copy(alpha = 0.85f))
}

// ---------------------------------------------------------------- 5. Fairy lights on section headers

/** A sagging string of twinkling bulbs along the top of a section header. Only does anything when "headerlights" is on. */
fun Modifier.fairyLights(): Modifier = composed {
    if (!christmasFxOn("headerlights")) return@composed Modifier
    val clock = rememberInfiniteTransition(label = "headerLights")
    val t by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart), label = "t")
    Modifier.drawWithContent {
        drawContent()
        val d = density
        val w = size.width
        val n = (w / (30f * d)).toInt().coerceAtLeast(4)
        val sag = 5f * d
        val y0 = 3f * d
        val wire = Path().apply {
            moveTo(0f, y0)
            for (i in 0 until n) quadraticBezierTo(w * (i + 0.5f) / n, y0 + sag * 2f, w * (i + 1f) / n, y0)
        }
        drawPath(wire, Color.White.copy(alpha = 0.35f), style = Stroke(width = 0.9f * d))
        for (i in 0 until n) {
            val cx = w * (i + 0.5f) / n
            val glow = (0.55f + 0.45f * sin(((t * 3f + i.toFloat() / n) * 2f * PI).toFloat())).coerceIn(0.25f, 1f)
            val c = BulbPalette[i % BulbPalette.size]
            drawCircle(c.copy(alpha = 0.22f * glow), 5.5f * d, Offset(cx, y0 + sag + 2.5f * d))
            drawCircle(c.copy(alpha = glow), 2.3f * d, Offset(cx, y0 + sag + 2.5f * d))
        }
    }
}

// ---------------------------------------------------------------- 6. "See more" star

/**
 * The arrow at the end of a shelf header, as a starburst that gently pulses. Each change of [burst] (a press on the
 * header) sends a ring of sparkles out of it.
 */
@Composable
fun SeeAllStar(burst: Int, modifier: Modifier = Modifier) {
    val clock = rememberInfiniteTransition(label = "seeStar")
    val pulse by clock.animateFloat(
        1f, 1.12f, infiniteRepeatable(tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse",
    )
    val spark = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    androidx.compose.runtime.LaunchedEffect(burst) {
        if (burst > 0) {
            spark.snapTo(0f)
            spark.animateTo(1f, tween(550, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    Canvas(modifier.size(28.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val d = density
        val star = Path().apply {
            val pts = 10
            for (i in 0 until pts * 2) {
                val r = (if (i % 2 == 0) 13.5f else 9.5f) * d * pulse
                val a = (PI * i / pts - PI / 2).toFloat()
                val p = Offset(c.x + r * kotlin.math.cos(a), c.y + r * sin(a))
                if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        drawPath(star, Color(0xFFFFD54A))
        drawPath(star, Color(0xFFE0A41C), style = Stroke(width = 0.8f * d))
        // The arrow, in the star's middle.
        val dark = Color(0xFF5A3B00)
        drawLine(dark, Offset(c.x - 4.5f * d, c.y), Offset(c.x + 4.5f * d, c.y), 1.8f * d, StrokeCap.Round)
        drawLine(dark, Offset(c.x + 1.2f * d, c.y - 3.4f * d), Offset(c.x + 4.5f * d, c.y), 1.8f * d, StrokeCap.Round)
        drawLine(dark, Offset(c.x + 1.2f * d, c.y + 3.4f * d), Offset(c.x + 4.5f * d, c.y), 1.8f * d, StrokeCap.Round)
        // Sparkles: eight short rays flying outward and fading.
        val s = spark.value
        if (s < 1f) {
            for (k in 0 until 8) {
                val a = (2f * PI * k / 8).toFloat()
                val r0 = (13f + 12f * s) * d
                val r1 = r0 + 4f * d * (1f - s)
                drawLine(
                    Color.White.copy(alpha = 1f - s),
                    Offset(c.x + r0 * kotlin.math.cos(a), c.y + r0 * sin(a)),
                    Offset(c.x + r1 * kotlin.math.cos(a), c.y + r1 * sin(a)),
                    1.6f * d, StrokeCap.Round,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- 7. Frost on the edges

/** Frost that creeps in from the screen corners while [active] (something is loading) and melts away after. */
@Composable
fun FrostEdges(active: Boolean, modifier: Modifier = Modifier) {
    if (!christmasFxOn("frost")) return
    val amount by androidx.compose.animation.core.animateFloatAsState(
        if (active) 1f else 0f, tween(if (active) 900 else 1400), label = "frost",
    )
    if (amount <= 0.01f) return
    Canvas(modifier.fillMaxSize()) {
        val d = density
        val reach = size.minDimension * 0.62f * amount
        val ice = Color(0xFFDDF0FF)
        val corners = listOf(Offset(0f, 0f), Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height))
        corners.forEach { c ->
            drawCircle(
                androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(ice.copy(alpha = 0.55f * amount), ice.copy(alpha = 0.18f * amount), Color.Transparent),
                    center = c, radius = reach.coerceAtLeast(1f),
                ),
                radius = reach.coerceAtLeast(1f), center = c,
            )
        }
        // Crystal speckles clustered toward each corner.
        for (i in 0 until 40) {
            val a = ((i * 7919) % 97) / 97f
            val b = ((i * 104729) % 89) / 89f
            val corner = corners[i % 4]
            val fx = if (corner.x == 0f) 1f else -1f
            val fy = if (corner.y == 0f) 1f else -1f
            val dist = (a * a) * reach * 0.9f
            val ang = b * (PI.toFloat() / 2f)
            val p = Offset(corner.x + fx * dist * kotlin.math.cos(ang), corner.y + fy * dist * sin(ang))
            if (a * a * 0.9f < amount) drawCircle(Color.White.copy(alpha = 0.7f * amount), (0.8f + (i % 3) * 0.5f) * d, p)
        }
    }
}

// ---------------------------------------------------------------- 8. Details page: hero snow and icicles

/** A row of small icicles hanging from the bottom edge of whatever it is applied to (the hero's title). */
fun Modifier.icicles(): Modifier = composed {
    if (!christmasFxOn("hero")) return@composed Modifier
    Modifier.drawWithContent {
        drawContent()
        val d = density
        val w = size.width
        val y = size.height
        drawRoundRectBar(w, y, d)
        var x = 2f * d
        var i = 0
        while (x < w - 4f * d) {
            val len = (6f + ((i * 53) % 11)) * d
            val wid = (3f + (i % 3)) * d
            val p = Path().apply {
                moveTo(x, y)
                lineTo(x + wid, y)
                lineTo(x + wid / 2f, y + len)
                close()
            }
            drawPath(p, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White, Color(0xFF9FD0F5)), startY = y, endY = y + len), alpha = 0.92f)
            x += wid + (2f + ((i * 7) % 5)) * d
            i++
        }
    }
}

private fun DrawScope.drawRoundRectBar(w: Float, y: Float, d: Float) {
    drawRoundRect(
        Color.White.copy(alpha = 0.85f),
        Offset(0f, y - 1.5f * d), androidx.compose.ui.geometry.Size(w, 3f * d),
        androidx.compose.ui.geometry.CornerRadius(1.5f * d),
    )
}

// ---------------------------------------------------------------- 9 + 10. Gift: skip chip and download progress

/** A small gift, drawn on a 24 x 24 grid. [fill] is how much of the box is red (1 = full, -1 = full), [lift] raises and tips the lid. */
private fun DrawScope.drawGift(extent: Float, fill: Float, lift: Float) {
    val u = extent / 24f
    fun o(x: Float, y: Float) = Offset(x * u, y * u)
    val red = Color(0xFFE0344B)
    val gold = Color(0xFFFFE9A8)
    // Box: an outline, filled red from the bottom up.
    val body = androidx.compose.ui.geometry.Size(18f * u, 11f * u)
    drawRect(Color.White.copy(alpha = 0.18f), o(3f, 11f), body)
    val f = if (fill < 0f) 1f else fill.coerceIn(0f, 1f)
    if (f > 0f) drawRect(red, o(3f, 22f - 11f * f), androidx.compose.ui.geometry.Size(18f * u, 11f * f * u))
    drawRect(gold, o(11f, 11f), androidx.compose.ui.geometry.Size(2f * u, 11f * u))
    drawRect(Color.White.copy(alpha = 0.8f), o(3f, 11f), body, style = Stroke(width = 1.1f * u))
    // Lid, with its bow: it lifts and tips when the gift is open.
    val l = lift.coerceAtLeast(0f)
    withTransform({
        translate(left = 1.5f * l * u, top = -5f * l * u)
        rotate(14f * l, pivot = o(21f, 7f))
    }) {
        drawRect(Color(0xFFF25A6E), o(2f, 7f), androidx.compose.ui.geometry.Size(20f * u, 4f * u))
        drawRect(gold, o(11f, 7f), androidx.compose.ui.geometry.Size(2f * u, 4f * u))
        val bow = Path().apply {
            moveTo(12f * u, 7f * u); cubicTo(5f * u, 0f * u, 4f * u, 7f * u, 12f * u, 7f * u)
            moveTo(12f * u, 7f * u); cubicTo(19f * u, 0f * u, 20f * u, 7f * u, 12f * u, 7f * u)
        }
        drawPath(bow, gold)
        drawCircle(Color(0xFFF4C542), 1.4f * u, o(12f, 7f))
    }
    if (l > 0.3f) {
        val a = (l - 0.3f).coerceIn(0f, 1f)
        for (k in 0 until 3) drawLine(Color.White.copy(alpha = a), o(8f + k * 4f, 5f - l * 2f), o(8f + k * 4f, 3f - l * 2f), 1f * u, StrokeCap.Round)
    }
}

/** A small gift to put beside a label, with its lid hopping now and then. [open] tips the lid off for good. */
@Composable
fun GiftGlyph(modifier: Modifier = Modifier, open: Boolean = false) {
    val clock = rememberInfiniteTransition(label = "giftGlyph")
    val t by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "t")
    Canvas(modifier.size(18.dp)) {
        val hop = if (t > 0.8f) sin(((t - 0.8f) / 0.2f * PI).toFloat()) * 0.45f else 0f
        drawGift(size.minDimension, -1f, if (open) 1f else hop)
    }
}

/** The download button's gift: red rises in the box as the file comes in, and the lid pops open when it is saved. */
@Composable
fun GiftProgress(progress: Float?, done: Boolean, modifier: Modifier = Modifier) {
    val lift by androidx.compose.animation.core.animateFloatAsState(
        if (done) 1f else 0f,
        androidx.compose.animation.core.spring(dampingRatio = 0.4f, stiffness = 300f),
        label = "giftLift",
    )
    val clock = rememberInfiniteTransition(label = "giftHop")
    val hop by clock.animateFloat(0f, 1f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "hop")
    Canvas(modifier.size(24.dp)) {
        val bounce = if (progress == null && !done) -kotlin.math.abs(sin((hop * PI).toFloat())) * 2f * density else 0f
        translate(top = bounce) {
            drawGift(size.minDimension, if (done) -1f else (progress ?: 0.35f), lift)
        }
    }
}

// ---------------------------------------------------------------- 11. Easter eggs: the sleigh

/** One-shot events the Christmas overlays listen for. */
object ChristmasEvents {
    /** Fired by three quick taps on the logo in About. */
    val sleigh = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 1)
}

/** Santa's sleigh flying across the top of the screen when [ChristmasEvents.sleigh] fires. Shown over the whole app. */
@Composable
fun SleighOverlay() {
    val on = christmasFxOn("sleigh")
    val fly = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    androidx.compose.runtime.LaunchedEffect(on) {
        if (on) ChristmasEvents.sleigh.collect {
            fly.snapTo(0f)
            fly.animateTo(1f, tween(4800, easing = LinearEasing))
        }
    }
    if (!on || fly.value >= 1f) return
    Canvas(Modifier.fillMaxSize()) {
        val d = density
        val p = fly.value
        val x = -150f * d + (size.width + 300f * d) * p
        val y = 110f * d - 46f * d * sin((p * PI).toFloat()) + 6f * d * sin((p * 14f * PI).toFloat())
        // Sparkles left behind.
        for (k in 1..14) {
            val tx = x - 70f * d - k * 15f * d
            val ty = y + sin((k + p * 20f).toFloat()) * 7f * d
            drawCircle(Color.White.copy(alpha = (1f - k / 15f) * 0.85f), (2.4f - k * 0.12f).coerceAtLeast(0.6f) * d, Offset(tx, ty))
        }
        withTransform({
            translate(left = x, top = y)
            scale(d, d, pivot = Offset.Zero)
            rotate(-4f * sin((p * 6f * PI).toFloat()), pivot = Offset.Zero)
        }) {
            val red = Color(0xFFD62839)
            val gold = Color(0xFFF4C542)
            val brown = Color(0xFF8A5A33)
            // Reins.
            drawLine(Color(0xFF5A3B1E), Offset(-8f, -6f), Offset(26f, -4f), 1.2f)
            // Reindeer.
            drawOval(brown, Offset(24f, -10f), androidx.compose.ui.geometry.Size(36f, 16f))
            drawCircle(brown, 7f, Offset(62f, -12f))
            drawLine(brown, Offset(30f, 4f), Offset(27f, 16f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(36f, 4f), Offset(39f, 16f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(50f, 4f), Offset(47f, 16f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(56f, 4f), Offset(59f, 16f), 2.2f, StrokeCap.Round)
            drawLine(brown, Offset(61f, -18f), Offset(58f, -27f), 1.6f, StrokeCap.Round)
            drawLine(brown, Offset(64f, -18f), Offset(68f, -27f), 1.6f, StrokeCap.Round)
            drawCircle(Color(0xFFFF4D4D).copy(alpha = 0.3f), 8f, Offset(68f, -10f))
            drawCircle(Color(0xFFFF4D4D), 3.4f, Offset(68f, -10f))
            drawCircle(Color.Black, 1.2f, Offset(64f, -14f))
            // Sleigh: body, runner, Santa and a sack of gifts.
            val body = Path().apply {
                moveTo(-62f, -14f); lineTo(-18f, -14f); quadraticBezierTo(-8f, -6f, -10f, 8f); lineTo(-52f, 10f); close()
            }
            drawPath(body, red)
            val runner = Path().apply { moveTo(-68f, 15f); lineTo(-16f, 15f); quadraticBezierTo(-4f, 14f, -4f, 3f) }
            drawPath(runner, gold, style = Stroke(width = 2.4f, cap = StrokeCap.Round))
            drawCircle(brown, 9f, Offset(-54f, -20f))
            drawCircle(Color(0xFFFFD9B0), 6f, Offset(-34f, -22f))
            val hat = Path().apply { moveTo(-40f, -25f); lineTo(-28f, -25f); lineTo(-36f, -38f); close() }
            drawPath(hat, red)
            drawCircle(Color.White, 2.6f, Offset(-36f, -38f))
            drawRect(Color.White, Offset(-41f, -26f), androidx.compose.ui.geometry.Size(14f, 3f))
        }
    }
}

// ---------------------------------------------------------------- 12. Days to Christmas

/** A chip counting down to 25 December (1 to 25 December only); on the day itself it throws confetti once. */
@Composable
fun ChristmasCountdownChip(modifier: Modifier = Modifier) {
    if (!christmasFxOn("countdown")) return
    val today = androidx.compose.runtime.remember { java.time.LocalDate.now() }
    if (today.monthValue != 12 || today.dayOfMonth > 25) return
    val days = (25 - today.dayOfMonth)
    val label = when (days) {
        0 -> "Merry Christmas!"
        1 -> "1 day to Christmas"
        else -> "$days days to Christmas"
    }
    val burst = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(if (days == 0) 0f else 1f) }
    androidx.compose.runtime.LaunchedEffect(days) { if (days == 0) burst.animateTo(1f, tween(2200, easing = LinearEasing)) }
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(50)
    androidx.compose.foundation.layout.Box(modifier.padding(start = 20.dp, top = 8.dp)) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .clip(shape)
                .background(Color(0x33FF4D4D))
                .border(1.dp, Color(0x99FF4D4D), shape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            GiftGlyph(open = days == 0)
            androidx.compose.material3.Text(
                text = "  $label",
                color = AnsuColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            )
        }
        if (burst.value < 1f) {
            Canvas(Modifier.matchParentSize()) {
                val b = burst.value
                val c = Offset(size.width / 2f, size.height / 2f)
                val colors = listOf(Color(0xFFFF4D4D), Color(0xFF4DDB7A), Color(0xFFFFD54A), Color(0xFF5AB8FF), Color.White)
                for (i in 0 until 46) {
                    val a = ((i * 7919) % 97) / 97f * 2f * PI.toFloat()
                    val speed = (0.5f + ((i * 104729) % 89) / 89f) * 160f * density
                    val px = c.x + kotlin.math.cos(a) * speed * b
                    val py = c.y + sin(a) * speed * b + 140f * density * b * b
                    drawCircle(colors[i % colors.size].copy(alpha = 1f - b), (2f + (i % 3)) * density, Offset(px, py))
                }
            }
        }
    }
}
