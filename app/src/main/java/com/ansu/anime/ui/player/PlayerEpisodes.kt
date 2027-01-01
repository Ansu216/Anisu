@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.player

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.GlassModalBottomSheet
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ansu.anime.core.model.SEpisode
import com.ansu.anime.core.util.formatEpisodeNumber
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

private fun airedText(episode: SEpisode): String? =
    episode.airDate?.takeIf { it.isNotBlank() }
        ?: episode.dateUpload.takeIf { it > 0 }?.let {
            java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it))
        }

private fun isSameEpisode(a: SEpisode?, b: SEpisode): Boolean =
    a != null && a.id == b.id && a.episodeNumber == b.episodeNumber

/** One "E1 · Episode name · Aired date" card, as in the sketch's episode list. */
@Composable
fun EpisodeRow(
    episode: SEpisode,
    current: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Something at the end of the row, such as the download button (portrait list only). */
    trailing: (@Composable () -> Unit)? = null,
    /** Series art shown when the episode has no thumbnail of its own. */
    fallbackImageUrl: String? = null,
) {
    val number = episode.episodeNumber.formatEpisodeNumber()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (current) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(128.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .then(if (current) Modifier.border(1.5.dp, com.ansu.anime.ui.theme.AnsuColors.Accent, RoundedCornerShape(8.dp)) else Modifier),
        ) {
            val imageUrl = episode.thumbnailUrl.takeUnless { it.isNullOrBlank() }
                ?: fallbackImageUrl.takeUnless { it.isNullOrBlank() }
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text("E$number", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            if (current) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = tx(R.string.ui_b_490),
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.Center).size(32.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                episode.name.ifBlank { tx(R.string.ui_b_322, number) },
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            airedText(episode)?.let {
                Text(it, color = AnsuColors.TextSecondary, fontSize = 12.sp, maxLines = 1)
            }
        }
        trailing?.invoke()
    }
}

/** Portrait layout below the video: episode name + description, then "More episodes". */
@Composable
fun EpisodeInfoPane(
    state: PlayerUiState,
    onPlayEpisode: (SEpisode) -> Unit,
    downloads: com.ansu.anime.data.download.DownloadsRepository,
    playerPrefs: com.ansu.anime.data.prefs.PlayerPrefs,
    container: com.ansu.anime.di.AppContainer,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // Read here (not in the player screen) so the once-a-second progress updates only redraw this list.
    val downloadItems by downloads.items.collectAsStateWithLifecycle()
    val statuses = remember(downloadItems) { downloadItems.associate { it.entry.id to it.status } }
    var downloadDialogFor by remember { mutableStateOf<SEpisode?>(null) }
    val anilistKey = state.anime?.let { it.anilistId ?: it.id.toIntOrNull() }
    // The Classic details layout always shows the episode discussion; with Streaming it is a setting.
    val detailsLayout by container.appearancePrefs.detailsLayout.collectAsStateWithLifecycle()
    val portraitComments by container.appearancePrefs.portraitComments.collectAsStateWithLifecycle()
    val showEpisodeComments = detailsLayout == com.ansu.anime.data.prefs.DetailsLayout.CLASSIC || portraitComments
    fun keyOf(episode: SEpisode): String? = anilistKey?.let { com.ansu.anime.data.download.downloadKey(it, episode.episodeNumber) }
    fun startDownload(episode: SEpisode) {
        val show = state.anime ?: return
        when (keyOf(episode)?.let { statuses[it] }?.phase) {
            com.ansu.anime.data.download.DownloadPhase.Completed ->
                android.widget.Toast.makeText(context, tx(R.string.ui_b_237), android.widget.Toast.LENGTH_SHORT).show()
            com.ansu.anime.data.download.DownloadPhase.Preparing,
            com.ansu.anime.data.download.DownloadPhase.Queued,
            com.ansu.anime.data.download.DownloadPhase.Downloading ->
                android.widget.Toast.makeText(context, tx(R.string.ui_b_238), android.widget.Toast.LENGTH_SHORT).show()
            else ->
                if (playerPrefs.downloadQuality.value == com.ansu.anime.data.prefs.PlayerPrefs.DOWNLOAD_QUALITY_ASK) {
                    downloadDialogFor = episode
                } else {
                    downloads.enqueue(show, episode)
                    android.widget.Toast.makeText(context, tx(R.string.ui_b_239), android.widget.Toast.LENGTH_SHORT).show()
                }
        }
    }
    downloadDialogFor?.let { episode ->
        com.ansu.anime.ui.components.DownloadOptionsDialog(
            bulk = false,
            defaultQuality = playerPrefs.preferredQuality.value,
            defaultLanguage = playerPrefs.preferredLanguage.value,
            onDismiss = { downloadDialogFor = null },
            onConfirm = { quality, _, _, language ->
                downloadDialogFor = null
                state.anime?.let { show ->
                    downloads.enqueue(show, episode, quality = quality, language = language)
                    android.widget.Toast.makeText(context, tx(R.string.ui_b_239), android.widget.Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
    val episodes = remember(state.episodes) { state.episodes.sortedBy { it.episodeNumber } }
    val currentIndex = episodes.indexOfFirst { isSameEpisode(state.episode, it) }
    val listState = rememberLazyListState()
    // The header is item 0, so episode i is item i + 1.
    LaunchedEffect(currentIndex, episodes.size) {
        if (currentIndex >= 0) listState.animateScrollToItem(currentIndex + 1)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text(
                    state.episode?.name?.takeIf { it.isNotBlank() } ?: episodeLine(state.episode),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    listOfNotNull(state.anime?.title, episodeLine(state.episode).takeIf { it.isNotBlank() }).joinToString(" \u2022 "),
                    color = AnsuColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                state.selectedSource?.let {
                    Text(it.label, color = AnsuColors.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                state.episode?.description?.takeIf { it.isNotBlank() }?.let { description ->
                    // The description starts collapsed to a few lines; "More" opens it, "Less" closes it again.
                    var descriptionExpanded by remember(state.episode?.id) { mutableStateOf(false) }
                    Text(
                        description,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        if (descriptionExpanded) tx(R.string.ui_b_308) else tx(R.string.ui_b_309),
                        color = AnsuColors.Accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable { descriptionExpanded = !descriptionExpanded },
                    )
                }
                // The episode's AniList discussion, under its description (needs the show's AniList id).
                val commentsMedia = anilistKey
                // A source that gives no usable number (0 or -1) falls back to the episode's place in the list.
                val commentsEpisode = state.episode?.episodeNumber?.toInt()?.takeIf { it > 0 }
                    ?: (currentIndex + 1).takeIf { currentIndex >= 0 }
                val commentsIsMovie = (state.anime?.format).equals("MOVIE", ignoreCase = true)
                if (!showEpisodeComments || com.ansu.anime.ui.tv.rememberIsTv()) {
                    // Switched off in Settings > Appearance > Layout (Streaming details layout only).
                } else if (commentsMedia != null && commentsIsMovie) {
                    // A movie has no episode to match a discussion to, so all of the title's discussions show.
                    MovieCommentsSection(
                        container = container,
                        mediaId = commentsMedia,
                        mediaTitle = state.anime?.title.orEmpty(),
                        modifier = Modifier.padding(top = 20.dp),
                    )
                } else if (commentsMedia != null && commentsEpisode != null && commentsEpisode > 0) {
                    EpisodeCommentsSection(
                        container = container,
                        mediaId = commentsMedia,
                        mediaTitle = state.anime?.title.orEmpty(),
                        episode = commentsEpisode,
                        modifier = Modifier.padding(top = 20.dp),
                    )
                }
                if (episodes.isNotEmpty()) {
                    Text(
                        tx(R.string.ui_b_491),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
                    )
                }
            }
        }
        itemsIndexed(episodes, key = { index, episode -> "${episode.id}#$index" }) { _, episode ->
            EpisodeRow(
                episode = episode,
                current = isSameEpisode(state.episode, episode),
                onClick = { onPlayEpisode(episode) },
                fallbackImageUrl = state.anime?.bannerUrl ?: state.anime?.posterUrl,
                trailing = {
                    com.ansu.anime.ui.components.EpisodeDownloadButton(
                        status = keyOf(episode)?.let { statuses[it] },
                        onClick = { startDownload(episode) },
                    )
                },
            )
        }
    }
}

/** Landscape: the "Episodes" pill item opens the same list in a sheet. */
@Composable
fun EpisodeListSheet(
    state: PlayerUiState,
    onPlayEpisode: (SEpisode) -> Unit,
    onDismiss: () -> Unit,
) {
    val episodes = remember(state.episodes) { state.episodes.sortedBy { it.episodeNumber } }
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Text(
            tx(R.string.ui_b_326),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (episodes.isEmpty()) {
            Text(
                tx(R.string.ui_b_492),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
        } else {
            val listState = rememberLazyListState()
            val currentIndex = episodes.indexOfFirst { isSameEpisode(state.episode, it) }
            LaunchedEffect(currentIndex) { if (currentIndex >= 0) listState.scrollToItem(currentIndex) }
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(episodes, key = { index, episode -> "${episode.id}#$index" }) { _, episode ->
                    EpisodeRow(
                        episode = episode,
                        current = isSameEpisode(state.episode, episode),
                        fallbackImageUrl = state.anime?.bannerUrl ?: state.anime?.posterUrl,
                        onClick = {
                            onPlayEpisode(episode)
                            onDismiss()
                        },
                    )
                }
            }
        }
    }
}

/** The gear menu in the portrait player. */
@Composable
fun SettingsMenuSheet(
    fitLabel: String,
    speedLabel: String,
    actions: PlayerActions,
    onDismiss: () -> Unit,
) {
    GlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text(
                tx(R.string.ui_b_488),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            SheetRow(tx(R.string.ui_b_436), onClick = { onDismiss(); actions.onSubs() })
            SheetRow(tx(R.string.ui_b_534), onClick = { onDismiss(); actions.onAudio() })
            SheetRow("Sources", onClick = { onDismiss(); actions.onSources() })
            SheetRow(tx(R.string.ui_b_493), trailing = speedLabel, onClick = actions.onSpeed)
            SheetRow(tx(R.string.ui_b_494), trailing = fitLabel, onClick = actions.onFit)
            SheetRow(tx(R.string.ui_b_465), onClick = { onDismiss(); actions.onEnhance() })
        }
    }
}

@Composable
private fun SheetRow(label: String, selected: Boolean = false, trailing: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.bodyMedium)
        if (selected) Icon(Icons.Rounded.Check, contentDescription = tx(R.string.ui_b_495), modifier = Modifier.size(20.dp))
    }
}
