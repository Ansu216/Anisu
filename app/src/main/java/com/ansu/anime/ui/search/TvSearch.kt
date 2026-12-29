package com.ansu.anime.ui.search

import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.foundation.layout.Spacer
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


/** TV search, laid out for a remote: search bar on top, the TV keyboard for typing. */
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
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    Column(Modifier.fillMaxSize().padding(horizontal = 40.dp, vertical = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (mode == SearchPanelMode.ANIME) Chip("Filters", selected = filtersOn, onClick = onFilters)
            Chip("\uD83C\uDFA4", selected = false) {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                // Some TVs have no speech recogniser; the button then does nothing.
                runCatching { voice.launch(intent) }
            }
            // Selecting the field opens the TV's own keyboard.
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = AnsuColors.TextPrimary, fontSize = 20.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(AnsuColors.Accent),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focus.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }),
                modifier = Modifier.weight(1f).tvAutoFocus()
                    .onPreviewKeyEvent { event ->
                        // A text field keeps Up and Down to itself; pass them on so the remote can leave it.
                        val direction = when (event.nativeKeyEvent.keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_UP -> androidx.compose.ui.focus.FocusDirection.Up
                            android.view.KeyEvent.KEYCODE_DPAD_DOWN -> androidx.compose.ui.focus.FocusDirection.Down
                            else -> return@onPreviewKeyEvent false
                        }
                        if (event.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN) focus.moveFocus(direction)
                        true
                    },
                decorationBox = { field ->
                    Box(Modifier.clip(RoundedCornerShape(12.dp)).background(AnsuColors.BackgroundElevated).padding(horizontal = 20.dp, vertical = 14.dp)) {
                        if (query.isEmpty()) Text("Search anime & movies", color = AnsuColors.TextPrimary.copy(alpha = 0.5f), fontSize = 20.sp)
                        field()
                    }
                },
            )
        }
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                SearchPanelMode.ANIME to "Anime",
                SearchPanelMode.CHARACTERS to "Characters",
                SearchPanelMode.STAFF to "Staff",
            ).forEach { (option, label) -> Chip(label, selected = mode == option) { onMode(option) } }
            Spacer(Modifier.weight(1f))
            if (query.isEmpty() && history.isNotEmpty()) Chip("Clear history", selected = false, onClick = onClearHistory)
        }
        if (query.isEmpty() && history.isNotEmpty()) {
            Text("Recent searches", color = AnsuColors.TextPrimary, fontWeight = FontWeight.Bold)
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history) { word ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(AnsuColors.BackgroundElevated)
                                .clickable { onQueryChange(word) }.padding(horizontal = 18.dp, vertical = 12.dp),
                        ) { Text(word, color = AnsuColors.TextPrimary) }
                        Chip("\u2715", selected = false) { onRemoveHistory(word) }
                    }
                }
            }
        }
        if (status != null) {
            Text(status, color = AnsuColors.TextPrimary.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 6.dp))
        }
        if (query.isNotEmpty() || history.isEmpty()) LazyVerticalGrid(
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
