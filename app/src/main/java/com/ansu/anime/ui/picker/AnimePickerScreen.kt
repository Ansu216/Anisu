package com.ansu.anime.ui.picker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull
import com.ansu.anime.anilist.AniListMedia
import com.ansu.anime.anilist.AniListSearchFilters
import com.ansu.anime.di.AppContainer
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Genres = listOf(
    "Any" to "🎲", "Action" to "⚔️", "Adventure" to "🧭", "Comedy" to "😄", "Drama" to "🎭", "Fantasy" to "🐉",
    "Horror" to "👻", "Mystery" to "🔍", "Romance" to "💗", "Sci-Fi" to "🚀", "Slice of Life" to "🍵",
    "Sports" to "🏀", "Supernatural" to "🔮", "Thriller" to "🔪",
)
// A deep tint of the accent, so this screen is never plain black, AMOLED or not.
private val Ink: Color @Composable get() = lerp(Color(0xFF15131F), MaterialTheme.colorScheme.primary, 0.12f)
private val Pink = Color(0xFFFF7EB6)
private val Sky = Color(0xFF6EC6FF)
private val Lilac: Color @Composable get() = MaterialTheme.colorScheme.primary

/** Asks for a genre and a year on a curved wheel, then shuffles to one random show. */
@Composable
fun AnimePickerScreen(container: AppContainer, onBack: () -> Unit, onOpen: (AniListMedia) -> Unit) {
    val years = remember {
        listOf("Any" to "🎲") + (Calendar.getInstance().get(Calendar.YEAR) downTo 1990).map { "$it" to "📅" }
    }
    var step by remember { mutableIntStateOf(0) } // 0 dials, 1 pick
    var active by remember { mutableIntStateOf(0) } // which dial is lit: 0 genre, 1 year
    var genre by remember { mutableStateOf("Any") }
    var year by remember { mutableStateOf("Any") }
    var shown by remember { mutableStateOf<AniListMedia?>(null) }
    var reel by remember { mutableStateOf(emptyList<AniListMedia>()) }
    var rolling by remember { mutableStateOf(false) }
    val position = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    var failed by remember { mutableStateOf(false) }
    var spin by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val genreList = rememberLazyListState()
    val yearList = rememberLazyListState()

    BackHandler(enabled = step > 0) { step = 0 }

    // Real posters for whatever the wheel is resting on, so the screen is never bare.
    val previews = remember { mutableStateMapOf<String, List<AniListMedia>>() }
    val previewKey = "$genre/$year"
    LaunchedEffect(previewKey) {
        if (previewKey in previews) return@LaunchedEffect
        delay(350) // wait for the wheel to settle
        val found = container.aniListRepository.searchPage(
            "",
            AniListSearchFilters(
                genres = if (genre == "Any") emptySet() else setOf(genre),
                year = year.toIntOrNull(),
                statuses = setOf("FINISHED", "RELEASING"),
            ),
            1,
        )?.media.orEmpty().filter { it.posterUrl != null }.take(5)
        if (found.isNotEmpty()) previews[previewKey] = found
    }
    // Keep the last posters up while the next set loads.
    var posters by remember { mutableStateOf(emptyList<AniListMedia>()) }
    val latest = previews[previewKey]
    LaunchedEffect(latest) { if (latest != null) posters = latest }
    val art = if (step == 1) shown else posters.firstOrNull()

    LaunchedEffect(step, spin) {
        if (step != 1) return@LaunchedEffect
        rolling = true
        failed = false
        reel = emptyList()
        val last = shown?.id
        shown = null
        position.snapTo(0f)
        reveal.snapTo(0f)
        val filters = AniListSearchFilters(
            genres = if (genre == "Any") emptySet() else setOf(genre),
            year = year.toIntOrNull(),
            statuses = setOf("FINISHED", "RELEASING"),
        )
        // A random page keeps it from always being the same popular shows; page 1 covers small result sets.
        var found = container.aniListRepository.searchPage("", filters, (1..4).random())?.media.orEmpty()
        if (found.isEmpty()) found = container.aniListRepository.searchPage("", filters, 1)?.media.orEmpty()
        val pick = found.filter { it.id != last }.randomOrNull() ?: found.randomOrNull()
        if (pick == null) {
            shown = null
            failed = true
        } else {
            // The winner sits near the end of the reel, so the spin has a long way to slow down.
            val strip = List(Landing) { found.random() } + pick + List(3) { found.random() }
            // Fetch the posters before spinning, or the cards fly past blank.
            withTimeoutOrNull(5000) {
                coroutineScope {
                    strip.mapNotNull { it.posterUrl }.distinct()
                        .map { url -> async { context.imageLoader.execute(ImageRequest.Builder(context).data(url).build()) } }
                        .awaitAll()
                }
            }
            reel = strip
            position.animateTo(Landing.toFloat(), tween(3600, easing = CubicBezierEasing(0.12f, 0.75f, 0.15f, 1f)))
            shown = pick
            reveal.animateTo(1f, spring(dampingRatio = 1f, stiffness = 220f))
        }
        rolling = false
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        Crossfade(art?.bannerUrl ?: art?.posterUrl, animationSpec = tween(600), label = "backdrop") { url ->
            if (url != null) {
                AsyncImage(
                    url, null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(36.dp).graphicsLayer { alpha = 0.3f },
                )
            }
        }
        FlowingColours(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().systemBarsPadding().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (step > 0) step = 0 else onBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    if (step == 0) "What are we watching?" else "Your pick",
                    color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                )
            }
            AnimatedContent(
                targetState = step,
                transitionSpec = { (fadeIn(tween(320)) + scaleIn(initialScale = 0.92f)) togetherWith fadeOut(tween(200)) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "pickerStep",
            ) { page ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (page == 0) {
                        Column(Modifier.fillMaxSize()) {
                            PosterFan(posters, Modifier.fillMaxWidth().weight(1f))
                            Dial("Genre", Genres, genreList, active == 0, { active = 0 }) { genre = Genres[it].first }
                            Dial("Year", years, yearList, active == 1, { active = 1 }) { year = years[it].first }
                        }
                    } else if (failed) {
                        Text(
                            "Nothing found. Try another genre or year, or check your connection.",
                            color = Color.LightGray, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp),
                        )
                    } else {
                        PosterWall(reel.ifEmpty { posters }, fast = shown == null, Modifier.fillMaxSize())
                        if (reel.isEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PosterFan(posters, Modifier.fillMaxWidth().height(260.dp))
                                CircularProgressIndicator(color = Lilac, modifier = Modifier.padding(top = 16.dp))
                                Text("Shuffling the deck…", color = Color.White, modifier = Modifier.padding(top = 8.dp))
                            }
                        } else {
                            if (shown != null) Celebration(reveal, Modifier.fillMaxSize())
                            Reel(reel, position, reveal, shown)
                        }
                    }
                }
            }
            Button(
                onClick = {
                    when {
                        step == 1 -> shown?.let(onOpen)
                        active == 0 -> active = 1
                        else -> step = 1
                    }
                },
                enabled = step == 0 || (!rolling && shown != null),
                colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Ink),
                modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().widthIn(max = 420.dp).height(56.dp),
            ) {
                Text(
                    if (step == 1) "Watch this" else if (active == 0) "Next: year" else "Surprise me",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                )
            }
            if (step == 1) TextButton(onClick = { spin++ }, enabled = !rolling) { Text("Spin again", color = Lilac) }
        }
    }
}

/** Three soft pools of colour drifting slowly behind everything. */
@Composable
private fun FlowingColours(modifier: Modifier) {
    val colours = listOf(Lilac, Pink, Sky)
    val drift = rememberInfiniteTransition(label = "flow")
    val t = drift.animateFloat(
        0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "t",
    )
    Canvas(modifier) {
        colours.forEachIndexed { i, colour ->
            val a = t.value + i * 2.1f
            val centre = Offset(
                size.width * (0.5f + 0.45f * cos(a)),
                size.height * (0.2f + 0.3f * i + 0.12f * sin(a)),
            )
            val radius = size.width * 0.85f
            drawCircle(Brush.radialGradient(listOf(colour.copy(alpha = 0.32f), Color.Transparent), centre, radius), radius, centre)
        }
    }
}

/** Tilted columns of posters streaming past; they race during the spin and drift after it. */
@Composable
private fun PosterWall(shows: List<AniListMedia>, fast: Boolean, modifier: Modifier) {
    val urls = remember(shows) { shows.mapNotNull { it.posterUrl }.distinct().take(12) }
    if (urls.isEmpty()) return
    val speed by animateFloatAsState(if (fast) 420f else 24f, tween(900), label = "speed") // dp per second
    val currentSpeed by rememberUpdatedState(speed)
    var travelled by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var before = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            travelled += currentSpeed * (now - before) / 1_000_000_000f
            before = now
        }
    }
    BoxWithConstraints(modifier.clipToBounds()) {
        val gap = 10.dp
        val width = (maxWidth - gap * 2) / 3
        val height = width * 1.42f
        val perColumn = (maxHeight / (height + gap)).toInt() + 2
        Row(
            Modifier.fillMaxSize().graphicsLayer { rotationZ = -8f; scaleX = 1.25f; scaleY = 1.25f; alpha = 0.28f },
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            for (column in 0 until 3) {
                val mine = List(perColumn) { urls[(column * 4 + it) % urls.size] }
                Column(
                    Modifier.width(width)
                        .wrapContentHeight(Alignment.Top, unbounded = true)
                        .graphicsLayer {
                            val cycle = (height + gap).toPx() * perColumn
                            val moved = (travelled.dp.toPx() * (1f + column * 0.15f)) % cycle
                            // The middle column runs the other way.
                            translationY = if (column == 1) moved - cycle else -moved
                        },
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    // Drawn twice so the loop has no seam.
                    (mine + mine).forEach { url ->
                        AsyncImage(
                            url, null, contentScale = ContentScale.Crop,
                            modifier = Modifier.size(width, height).clip(RoundedCornerShape(14.dp)),
                        )
                    }
                }
            }
        }
    }
}

/** Turning light rays and a burst of confetti behind the winner. */
@Composable
private fun Celebration(reveal: Animatable<Float, *>, modifier: Modifier) {
    val colours = listOf(Lilac, Pink, Sky, Color(0xFFFFD66B))
    val spinning = rememberInfiniteTransition(label = "rays").animateFloat(
        0f, 360f, infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "angle",
    )
    val burst = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        burst.animateTo(1f, tween(1600, easing = CubicBezierEasing(0.1f, 0.7f, 0.3f, 1f)))
    }
    Canvas(modifier) {
        val glow = reveal.value.coerceIn(0f, 1f)
        val reach = size.maxDimension
        rotate(spinning.value) {
            val ray = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.22f * glow), Color.Transparent), center, reach * 0.6f)
            for (i in 0 until 12) {
                drawArc(ray, i * 30f, 12f, useCenter = true, topLeft = center - Offset(reach, reach), size = Size(reach * 2, reach * 2))
            }
        }
        val b = burst.value
        // A flash and two shockwave rings the moment it lands.
        drawRect(Color.White, alpha = (0.5f - b * 2.5f).coerceAtLeast(0f))
        for (ring in 0..1) {
            val r = (b * 1.4f - ring * 0.2f).coerceIn(0f, 1f)
            if (r > 0f) drawCircle(colours[ring].copy(alpha = 1f - r), size.width * r, center, style = Stroke((10 * (1f - r) + 1).dp.toPx()))
        }
        for (i in 0 until 70) {
            val angle = i * 2.39996f // golden angle spreads the pieces evenly
            val far = size.width * (0.35f + (i % 7) * 0.07f) * b
            val at = center + Offset(cos(angle) * far, sin(angle) * far + size.height * 0.25f * b * b)
            drawCircle(colours[i % colours.size].copy(alpha = (1f - b).coerceIn(0f, 1f)), (3 + i % 4).dp.toPx(), at)
        }
    }
}

/** Up to five posters spread like a hand of cards, the most popular in front. */
@Composable
private fun PosterFan(posters: List<AniListMedia>, modifier: Modifier) {
    Crossfade(posters, modifier, animationSpec = tween(400), label = "fan") { list ->
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val width = minOf(maxWidth * 0.36f, maxHeight * 0.62f)
            // Slot order: centre, left, right, far left, far right.
            val slots = listOf(0f, -1f, 1f, -2f, 2f)
            list.take(5).forEachIndexed { i, anime ->
                val d = slots[i]
                AsyncImage(
                    anime.posterUrl, anime.title, contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .zIndex(-abs(d))
                        .size(width, width * 1.42f)
                        .graphicsLayer {
                            translationX = d * size.width * 0.48f
                            translationY = d * d * 12.dp.toPx()
                            rotationZ = d * 8f
                            scaleX = 1f - 0.1f * abs(d)
                            scaleY = scaleX
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(20.dp)),
                )
            }
        }
    }
}

private const val Landing = 20

/** Posters fanned along an arc; [position] is the one at the front, [reveal] opens up the winner. */
@Composable
private fun Reel(
    reel: List<AniListMedia>,
    position: Animatable<Float, *>,
    reveal: Animatable<Float, *>,
    winner: AniListMedia?,
) {
    val haptics = LocalHapticFeedback.current
    // Only a change of front poster recomposes; the movement in between is drawn.
    val front by remember(reel) { derivedStateOf { position.value.roundToInt() } }
    LaunchedEffect(front) { if (front > 0) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val width = minOf(maxWidth * 0.64f, maxHeight * 0.56f)
        for (i in (front - 3).coerceAtLeast(0)..(front + 3).coerceAtMost(reel.lastIndex)) {
            key(i) {
                val anime = reel[i]
                AsyncImage(
                    anime.posterUrl, anime.title, contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .zIndex(-abs(i - front).toFloat())
                        .size(width, width * 1.42f)
                        .graphicsLayer {
                            val d = i - position.value
                            val open = reveal.value
                            val won = i == Landing
                            translationX = d * size.width * 0.62f
                            translationY = d * d * 18.dp.toPx()
                            rotationZ = d * 9f
                            val scale = (1f - 0.14f * abs(d)).coerceAtLeast(0.5f) + if (won) 0.15f * open else 0f
                            scaleX = scale
                            scaleY = scale
                            // The winner turns over once as it grows into place.
                            if (won) rotationY = open * 360f
                            cameraDistance = 14f * density
                            alpha = (1f - 0.25f * abs(d)).coerceIn(0f, 1f) * if (won) 1f else (1f - open).coerceIn(0f, 1f)
                        }
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
        }
        if (winner != null) {
            Column(
                Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    .graphicsLayer { alpha = reveal.value.coerceIn(0f, 1f) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    winner.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, maxLines = 2,
                )
                val facts = listOfNotNull(
                    winner.averageScore?.let { "★ ${it / 10f}" },
                    winner.episodes?.let { if (it == 1) "1 episode" else "$it episodes" },
                    winner.year?.toString(),
                )
                Text(facts.joinToString("   "), color = Lilac, fontSize = 14.sp)
                Text(winner.genres.take(3).joinToString(", "), color = Color.LightGray, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
}

/** A sideways dial bent along an arc; greyed out until it is the one being chosen. */
@Composable
private fun Dial(
    label: String,
    options: List<Pair<String, String>>,
    state: LazyListState,
    active: Boolean,
    onTouch: () -> Unit,
    onCentre: (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    fun distance(index: Int): Float? {
        val info = state.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
        return item.offset + item.size / 2f - (info.viewportStartOffset + info.viewportEndOffset) / 2f
    }
    val centre by remember(state) {
        derivedStateOf {
            state.layoutInfo.visibleItemsInfo.minByOrNull { abs(distance(it.index) ?: 0f) }?.index
                ?: state.firstVisibleItemIndex
        }
    }
    val haptics = LocalHapticFeedback.current
    var ticked by remember { mutableStateOf(false) }
    LaunchedEffect(centre) {
        onCentre(centre)
        if (ticked) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        ticked = true
    }
    val touched by rememberUpdatedState(onTouch)
    val lit by animateFloatAsState(if (active) 1f else 0f, label = "lit")
    val accent = Lilac
    val ink = Ink

    Column(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .graphicsLayer { alpha = 0.35f + 0.65f * lit }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touched()
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, color = if (active) accent else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        BoxWithConstraints(Modifier.fillMaxWidth().height(116.dp)) {
            val cell = 88.dp
            LazyRow(
                state = state,
                flingBehavior = rememberSnapFlingBehavior(state),
                contentPadding = PaddingValues(horizontal = ((maxWidth - cell) / 2).coerceAtLeast(0.dp)),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(options, key = { _, it -> it.first }) { index, (name, icon) ->
                    val selected = index == centre
                    Column(
                        Modifier.width(cell)
                            .graphicsLayer {
                                val d = ((distance(index) ?: 0f) / (state.layoutInfo.viewportSize.width / 2f).coerceAtLeast(1f)).coerceIn(-1f, 1f)
                                translationY = d * d * 30.dp.toPx()
                                rotationZ = d * 16f
                                scaleX = 1.08f - 0.3f * abs(d)
                                scaleY = scaleX
                            }
                            .clickable { scope.launch { state.animateScrollBy(distance(index) ?: 0f) } }
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(60.dp).clip(CircleShape)
                                .background(if (selected) (if (active) accent else Color.Gray) else Color.White.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) { Text(icon, fontSize = 26.sp, color = ink) }
                        Text(
                            if (name == "Any") "Any ${label.lowercase()}" else name,
                            color = if (selected) Color.White else Color.LightGray,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp, maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
