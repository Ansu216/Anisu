package com.ansu.anime.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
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
        Triple("tabbar", "Snowy tab bar", "A snow cap on the selected tab icon and a dusting along the bar's top edge."),
        Triple("headerlights", "Header fairy lights", "A twinkling string of lights above each shelf title, like Trending Anime."),
        Triple("seestar", "See more star", "The shelf arrow becomes a pulsing gold star that throws sparkles when pressed."),
        Triple("frost", "Frosty edges", "Frost creeps in from the corners of Home and Search while they load."),
        Triple("hero", "Details snow and icicles", "Snow drifts over the details banner and icicles hang under the title."),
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
        AnsuTheme(content = content)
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
fun LogoSnow(modifier: Modifier = Modifier) {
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
            drawCircle(Color.White.copy(alpha = 0.9f), (1.2f + (i % 3) * 0.7f) * d, Offset(x, y))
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
