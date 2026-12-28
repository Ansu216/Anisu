package com.ansu.anime.ui.picker

import androidx.activity.compose.BackHandler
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
    var rolling by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var spin by remember { mutableIntStateOf(0) }
    val genreList = rememberLazyListState()
    val yearList = rememberLazyListState()

    BackHandler(enabled = step > 0) { step-- }

    LaunchedEffect(step, spin) {
        if (step != 2) return@LaunchedEffect
        rolling = true
        failed = false
        val filters = AniListSearchFilters(
            genres = if (genre == "Any") emptySet() else setOf(genre),
            year = year.toIntOrNull(),
            statuses = setOf("FINISHED", "RELEASING"),
        )
        // A random page keeps it from always being the same popular shows; page 1 covers small result sets.
        var found = container.aniListRepository.searchPage("", filters, (1..4).random())?.media.orEmpty()
        if (found.isEmpty()) found = container.aniListRepository.searchPage("", filters, 1)?.media.orEmpty()
        val pick = found.filter { it.id != shown?.id }.randomOrNull() ?: found.randomOrNull()
        if (pick == null) {
            shown = null
            failed = true
        } else {
            repeat(14) {
                shown = found.random()
                delay(60L + it * it)
            }
            shown = pick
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
        if (step < 2) {
            val options = if (step == 0) Genres else years
            val state = if (step == 0) genreList else yearList
            var chosen by remember(step) { mutableStateOf(if (step == 0) genre else year) }
            key(step) {
                Wheel(options, state, Modifier.weight(1f).fillMaxWidth()) { chosen = options[it].first }
            }
            Button(
                onClick = {
                    if (step == 0) genre = chosen else year = chosen
                    step++
                },
                colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Ink),
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).height(56.dp),
            ) { Text(if (step == 0) "Continue" else "Pick for me") }
        } else {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val anime = shown
                if (anime != null) {
                    AsyncImage(
                        anime.posterUrl, anime.title, contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f, fill = false).aspectRatio(0.7f, matchHeightConstraintsFirst = true)
                            .clip(RoundedCornerShape(24.dp)),
                    )
                    Text(
                        anime.title, color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center,
                        maxLines = 2, modifier = Modifier.padding(top = 16.dp),
                    )
                } else if (failed) {
                    Text("Nothing found. Try another genre or year, or check your connection.", color = Color.Gray, textAlign = TextAlign.Center)
                } else {
                    CircularProgressIndicator(color = Lilac)
                }
            }
            Button(
                onClick = { shown?.let(onOpen) },
                enabled = !rolling && shown != null,
                colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Ink),
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).height(56.dp),
            ) { Text("Open") }
            TextButton(onClick = { spin++ }, enabled = !rolling) { Text("Spin again", color = Lilac) }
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
    LaunchedEffect(centre) { onCentre(centre) }

    BoxWithConstraints(modifier) {
        val row = 80.dp
        Canvas(Modifier.fillMaxSize()) {
            val left = size.width - 40.dp.toPx()
            val radius = size.height * 0.75f
            drawCircle(Lilac.copy(alpha = 0.4f), radius, Offset(left + radius, size.height / 2), style = Stroke(1.dp.toPx()))
            drawCircle(Lilac, 6.dp.toPx(), Offset(left, size.height / 2))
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
                            .background(if (selected) Lilac else Color(0xFF1C1C1E)),
                        contentAlignment = Alignment.Center,
                    ) { Text(icon, fontSize = 22.sp) }
                }
            }
        }
    }
}
