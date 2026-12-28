package com.ansu.anime.ui.picker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
private val Ink = Color(0xFF0F0F10)
private val Lilac = Color(0xFFDDB6FB)

/** Asks for a genre and a year on a curved wheel, then shuffles to one random show. */
@Composable
fun AnimePickerScreen(container: AppContainer, onBack: () -> Unit, onOpen: (AniListMedia) -> Unit) {
    val years = remember {
        listOf("Any" to "🎲") + (Calendar.getInstance().get(Calendar.YEAR) downTo 1990).map { "$it" to "📅" }
    }
    var step by remember { mutableIntStateOf(0) } // 0 genre, 1 year, 2 pick
    var genre by remember { mutableStateOf("Any") }
    var year by remember { mutableStateOf("Any") }
    var shown by remember { mutableStateOf<AniListMedia?>(null) }
    var reel by remember { mutableStateOf(emptyList<AniListMedia>()) }
    var rolling by remember { mutableStateOf(false) }
    val position = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    var failed by remember { mutableStateOf(false) }
    var spin by remember { mutableIntStateOf(0) }
    val genreList = rememberLazyListState()
    val yearList = rememberLazyListState()

    BackHandler(enabled = step > 0) { step-- }

    LaunchedEffect(step, spin) {
        if (step != 2) return@LaunchedEffect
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
            reel = List(Landing) { found.random() } + pick + List(3) { found.random() }
            position.animateTo(Landing.toFloat(), tween(2800, easing = CubicBezierEasing(0.12f, 0.75f, 0.15f, 1f)))
            shown = pick
            reveal.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 220f))
        }
        rolling = false
    }

    Column(
        Modifier.fillMaxSize().background(Ink).systemBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.fillMaxWidth()) {
            TextButton(onClick = { if (step > 0) step-- else onBack() }) { Text("‹ Back", color = Lilac) }
            Text(
                listOf("Choose a genre", "Choose a year", "Your pick")[step],
                color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold,
            )
        }
        // What has been chosen so far stays on top; tapping a chip goes back to that wheel.
        Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (step > 0) AssistChip(onClick = { step = 0 }, label = { Text(genre, color = Lilac) })
            if (step > 1) AssistChip(onClick = { step = 1 }, label = { Text(year, color = Lilac) })
        }
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(220)) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "pickerStep",
        ) { page ->
            // Each page swings in and out around a point off to the right, like the next turn of the wheel.
            val turn by transition.animateFloat(transitionSpec = { tween(360) }, label = "turn") {
                when (it) {
                    EnterExitState.PreEnter -> 24f
                    EnterExitState.Visible -> 0f
                    EnterExitState.PostExit -> -24f
                }
            }
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    transformOrigin = TransformOrigin(1.3f, 0.5f)
                    rotationZ = turn
                },
                contentAlignment = Alignment.Center,
            ) {
                if (page < 2) {
                    Wheel(if (page == 0) Genres else years, if (page == 0) genreList else yearList, Modifier.fillMaxSize()) {
                        if (page == 0) genre = Genres[it].first else year = years[it].first
                    }
                } else if (failed) {
                    Text("Nothing found. Try another genre or year, or check your connection.", color = Color.Gray, textAlign = TextAlign.Center)
                } else if (reel.isEmpty()) {
                    CircularProgressIndicator(color = Lilac)
                } else {
                    Reel(reel, position, reveal, shown)
                }
            }
        }
        Button(
            onClick = { if (step < 2) step++ else shown?.let(onOpen) },
            enabled = step < 2 || (!rolling && shown != null),
            colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Ink),
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).height(56.dp),
        ) { Text(listOf("Continue", "Pick for me", "Open")[step]) }
        if (step == 2) TextButton(onClick = { spin++ }, enabled = !rolling) { Text("Spin again", color = Lilac) }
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
        val width = minOf(maxWidth * 0.52f, maxHeight * 0.5f)
        if (winner != null) {
            AsyncImage(
                winner.bannerUrl ?: winner.posterUrl, null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = reveal.value.coerceIn(0f, 1f) * 0.35f }.blur(24.dp),
            )
        }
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
            Text(
                winner.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, maxLines = 2,
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    .graphicsLayer { alpha = reveal.value.coerceIn(0f, 1f) },
            )
        }
    }
}

/** A snapping list bent along an arc; the middle row is the choice. */
@Composable
private fun Wheel(
    options: List<Pair<String, String>>,
    state: LazyListState,
    modifier: Modifier,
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
            state.layoutInfo.visibleItemsInfo.minByOrNull { kotlin.math.abs(distance(it.index) ?: 0f) }?.index ?: 0
        }
    }
    val haptics = LocalHapticFeedback.current
    var ticked by remember { mutableStateOf(false) }
    LaunchedEffect(centre) {
        onCentre(centre)
        if (ticked) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        ticked = true
    }

    BoxWithConstraints(modifier) {
        val row = 80.dp
        Canvas(Modifier.fillMaxSize()) {
            val left = size.width - 40.dp.toPx()
            val radius = size.height * 0.75f
            drawCircle(Lilac.copy(alpha = 0.4f), radius, Offset(left + radius, size.height / 2), style = Stroke(1.dp.toPx()))
            drawCircle(Lilac, 6.dp.toPx(), Offset(left, size.height / 2))
            // The highlight stays put and the icons slide through it.
            drawRoundRect(
                Lilac,
                topLeft = Offset(size.width - 152.dp.toPx(), size.height / 2 - 28.dp.toPx()),
                size = Size(76.dp.toPx(), 56.dp.toPx()),
                cornerRadius = CornerRadius(28.dp.toPx()),
            )
        }
        LazyColumn(
            state = state,
            flingBehavior = rememberSnapFlingBehavior(state),
            contentPadding = PaddingValues(vertical = ((maxHeight - row) / 2).coerceAtLeast(0.dp)),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(options, key = { _, it -> it.first }) { index, (name, icon) ->
                val selected = index == centre
                Row(
                    Modifier.fillMaxWidth().height(row)
                        .graphicsLayer {
                            // Read while drawing, so scrolling moves rows without recomposing them.
                            val d = ((distance(index) ?: 0f) / (state.layoutInfo.viewportSize.height / 2f)).coerceIn(-1f, 1f)
                            translationX = d * d * 96.dp.toPx()
                            alpha = 1f - d * d * 0.75f
                            transformOrigin = TransformOrigin(0.8f, 0.5f)
                            scaleX = 1f - 0.22f * abs(d)
                            scaleY = scaleX
                            rotationZ = -d * 14f
                        }
                        .clickable { scope.launch { state.animateScrollBy(distance(index) ?: 0f) } }
                        .padding(end = 76.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        name, color = if (selected) Color.White else Color.Gray,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                    Box(
                        Modifier.padding(start = 16.dp).size(width = 76.dp, height = 56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .drawBehind {
                                val away = (abs(distance(index) ?: 0f) / row.toPx()).coerceIn(0f, 1f)
                                drawRect(Color(0xFF1C1C1E), alpha = away)
                            },
                        contentAlignment = Alignment.Center,
                    ) { Text(icon, fontSize = 22.sp) }
                }
            }
        }
    }
}
