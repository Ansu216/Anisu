package com.ansu.anime.ui.search

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.anilist.AniListPersonHit
import com.ansu.anime.ui.components.PersonCard
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.ui.theme.AnsuColors
import com.ansu.anime.ui.tv.tvAutoFocus

private val KeyRows = "abcdefghijklmnopqrstuvwxyz1234567890".toList().chunked(9)

/** TV search, laid out for a remote: suggestions and history left, keyboard right, results underneath. */
@Composable
internal fun TvSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    mode: SearchPanelMode,
    onMode: (SearchPanelMode) -> Unit,
    history: List<String>,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    people: List<AniListPersonHit>,
    onOpenPerson: (AniListPersonHit) -> Unit,
    filtersOn: Boolean,
    onFilters: () -> Unit,
    suggestions: List<SAnime>,
    results: List<SAnime>,
    status: String?,
    gridState: LazyGridState,
    onOpen: (SAnime) -> Unit,
) {
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onQueryChange)
    }
    // Before anything is typed the list is the history; while typing, matching history first, then titles.
    val words = (history.filter { it.contains(query.trim(), ignoreCase = true) }.take(6).map { it to "History" } +
        suggestions.map { it.title to "Suggestion" }).distinctBy { it.first.lowercase() }

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Text(
            query.ifEmpty { "Search anime" },
            color = if (query.isEmpty()) AnsuColors.TextPrimary.copy(alpha = 0.5f) else AnsuColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                .background(AnsuColors.BackgroundElevated).padding(horizontal = 22.dp, vertical = 10.dp),
        )
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                SearchPanelMode.ANIME to "Anime",
                SearchPanelMode.CHARACTERS to "Characters",
                SearchPanelMode.STAFF to "Staff",
            ).forEach { (option, label) -> Chip(label, selected = mode == option) { onMode(option) } }
            // Filters and sources only narrow anime.
            if (mode == SearchPanelMode.ANIME) Chip("Filters and sources", selected = filtersOn, onClick = onFilters)
            if (history.isNotEmpty()) Chip("Clear history", selected = false, onClick = onClearHistory)
        }
        Row(Modifier.padding(vertical = 8.dp).height(202.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            LazyColumn(Modifier.weight(1f)) {
                items(words) { (word, kind) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onQueryChange(word) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(word, color = AnsuColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(kind, color = AnsuColors.TextPrimary.copy(alpha = 0.45f), fontSize = 11.sp)
                        }
                        // Press Right on a past search to reach its remove button.
                        if (kind == "History") Chip("Remove", selected = false) { onRemoveHistory(word) }
                    }
                }
            }
            Column(Modifier.width(360.dp).tvAutoFocus(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                KeyRows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { letter -> Key(letter.toString(), Modifier.weight(1f)) { onQueryChange(query + letter) } }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Key("Space", Modifier.weight(1f)) { if (query.isNotEmpty()) onQueryChange("$query ") }
                    Key("Delete", Modifier.weight(1f)) { onQueryChange(query.dropLast(1)) }
                    Key("Clear", Modifier.weight(1f)) { onQueryChange("") }
                    Key("Voice", Modifier.weight(1f)) {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        // Some TVs have no speech recogniser; the key then does nothing.
                        runCatching { voice.launch(intent) }
                    }
                }
            }
        }
        if (status != null) {
            Text(status, color = AnsuColors.TextPrimary.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 6.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            state = gridState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (mode == SearchPanelMode.ANIME) {
                items(results) { anime -> SearchGridCard(anime = anime, onClick = { onOpen(anime) }, animateOpen = true) }
            } else {
                items(people) { hit ->
                    PersonCard(imageUrl = hit.imageUrl, name = hit.name, role = hit.subtitle.orEmpty(), onClick = { onOpenPerson(hit) })
                }
            }
        }
    }
}

@Composable
private fun Key(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(31.dp).clip(RoundedCornerShape(8.dp)).background(AnsuColors.BackgroundElevated).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = AnsuColors.TextPrimary, fontSize = 14.sp)
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) AnsuColors.OnAccent else AnsuColors.TextPrimary,
        fontSize = 13.sp,
        modifier = Modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) AnsuColors.Accent else AnsuColors.BackgroundElevated)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
    )
}
