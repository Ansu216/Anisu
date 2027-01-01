@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.ansu.anime.ui.sources

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.ListSkeleton
import com.ansu.anime.ui.components.ChristmasProgress
import com.ansu.anime.ui.components.backdropSource
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.ui.tv.tvAutoFocus
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.data.download.DownloadPhase
import com.ansu.anime.data.download.downloadKey
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.GlassDropdownMenu
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.player.PlayableSource
import com.ansu.anime.ui.player.byQualityDescending
import com.ansu.anime.ui.player.kindChip
import com.ansu.anime.ui.player.qualityChip
import com.ansu.anime.ui.theme.AnsuColors

/** Name used for a stream whose extension did not say who it is. */
private const val UNKNOWN_EXTENSION = "Source"

/**
 * Opens when an episode is tapped: lists every stream every installed extension found for it, grouped by
 * extension. Tap a stream to play it; hold one for the Download option.
 */
@Composable
fun SourcePickerScreen(container: AppContainer, navController: NavHostController) {
    val viewModel: SourcePickerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SourcePickerViewModel(
                    container.extensionManager,
                    container.selectionHolder,
                    container.playerPrefs,
                    container.aniListRepository,
                    container.diagnostics,
                    container.streamClient,
                )
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val downloadItems by container.downloads.items.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val anime = state.anime
    val episode = state.episode
    // null = the "All" chip.
    var filter by remember { mutableStateOf<String?>(null) }
    var menuFor by remember { mutableStateOf<PlayableSource?>(null) }

    val groups = remember(state.sources) {
        state.sources.groupBy { it.extensionName ?: UNKNOWN_EXTENSION }
    }
    // A chip for an extension that vanished after a refresh must not keep an empty list on screen.
    val activeFilter = filter?.takeIf { it in groups }

    fun play(source: PlayableSource) {
        container.diagnostics.log(LogCategory.CLICK, "Source picked: ${source.extensionName} ${source.serverName.orEmpty()} ${source.label}")
        viewModel.pick(source)
        // Back from the player goes to the details page, not to a list that belongs to an older episode.
        navController.navigate(Dest.PLAYER) { popUpTo(Dest.SOURCES) { inclusive = true } }
    }

    fun download(source: PlayableSource) {
        if (anime == null || episode == null) return
        val id = anime.anilistId?.let { downloadKey(it, episode.episodeNumber) }
        val existing = id?.let { key -> downloadItems.firstOrNull { it.entry.id == key }?.status }
        val message = when (existing?.phase) {
            DownloadPhase.Completed -> tx(R.string.ui_b_237)
            DownloadPhase.Preparing, DownloadPhase.Queued, DownloadPhase.Downloading -> tx(R.string.ui_b_238)
            else -> {
                container.diagnostics.log(LogCategory.CLICK, "Download from picker: ${anime.title} E${episode.episodeNumber} via ${source.extensionName}")
                container.downloads.enqueue(anime, episode, source, state.sources)
                tx(R.string.ui_b_239)
            }
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    if (com.ansu.anime.ui.tv.rememberIsTv()) {
        var logo by remember { mutableStateOf<String?>(null) }
        androidx.compose.runtime.LaunchedEffect(anime?.anilistId) {
            logo = anime?.anilistId?.let { container.artworkRepository.get(it) }?.logoUrl
        }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AsyncImage(anime?.bannerUrl ?: episode?.thumbnailUrl ?: anime?.posterUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.5f)
            Row(Modifier.fillMaxSize().padding(32.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                Column(
                    Modifier.weight(0.4f).fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (logo != null) {
                        AsyncImage(logo, anime?.title, Modifier.fillMaxWidth().height(110.dp), contentScale = ContentScale.Fit)
                    } else {
                        Text(anime?.title.orEmpty(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 3)
                    }
                    episode?.let {
                        Text("E${formatNumber(it.episodeNumber)}", color = Color.White, fontSize = 22.sp, modifier = Modifier.padding(top = 20.dp))
                        Text(it.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                    }
                }
                Column(
                    Modifier.weight(0.6f).fillMaxSize().clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.65f)).padding(16.dp),
                ) {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RefreshChip(loading = state.isLoading, onClick = { viewModel.refresh() })
                        FilterChip(text = tx(R.string.ui_b_392), selected = activeFilter == null, onClick = { filter = null })
                        groups.keys.forEach { name -> FilterChip(text = name, selected = activeFilter == name, onClick = { filter = name }) }
                    }
                    val shown = groups.filterKeys { activeFilter == null || it == activeFilter }.values.flatMap { it.byQualityDescending() }
                    if (shown.isEmpty()) {
                        Text(
                            if (state.isLoading) "Finding sources…" else state.error ?: tx(R.string.ui_b_544),
                            color = Color.White,
                            modifier = Modifier.padding(12.dp),
                        )
                    } else {
                        // Keyed on having results, so the first card takes focus when they arrive.
                        LazyColumn(Modifier.tvAutoFocus(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(shown.size) { i ->
                                val source = shown[i]
                                val tvNoDownloads = com.ansu.anime.ui.tv.rememberIsTv()
                                SourceCard(source = source, size = state.sizes[source.url], onClick = { play(source) }, onLongClick = { if (!tvNoDownloads) download(source) })
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val pickerBackdrop = com.ansu.anime.ui.components.rememberBackdropState()
    val pickerListState = androidx.compose.foundation.lazy.rememberLazyListState()
    val pickerScrolled by remember { androidx.compose.runtime.derivedStateOf { pickerListState.firstVisibleItemIndex > 0 || pickerListState.firstVisibleItemScrollOffset > 200 } }
    Box(modifier = Modifier.fillMaxSize().background(AnsuColors.Background)) {
        LazyColumn(modifier = Modifier.fillMaxSize().backdropSource(pickerBackdrop), state = pickerListState) {
            item(key = "hero") {
                PickerHero(
                    imageUrl = episode?.thumbnailUrl ?: anime?.bannerUrl ?: anime?.posterUrl,
                    episodeLabel = episode?.let { "E${formatNumber(it.episodeNumber)}" }.orEmpty(),
                    title = episode?.name?.takeIf { it.isNotBlank() && !it.startsWith("Episode") } ?: anime?.title.orEmpty(),
                    subtitle = anime?.title.orEmpty(),
                    onBack = { navController.popBackStack() },
                )
            }
            item(key = "chips") {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RefreshChip(loading = state.isLoading, onClick = { viewModel.refresh() })
                        FilterChip(text = tx(R.string.ui_b_392), selected = activeFilter == null, onClick = { filter = null })
                        groups.keys.forEach { name ->
                            FilterChip(text = name, selected = activeFilter == name, onClick = { filter = name })
                        }
                    }
                    if (state.sources.isNotEmpty()) {
                        Text(
                            text = tx(R.string.ui_b_623),
                            color = AnsuColors.TextTertiary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            if (state.sources.isEmpty() && state.isLoading) {
                item(key = "status") { ListSkeleton(Modifier.padding(top = 20.dp), rows = 5) }
            } else if (state.sources.isEmpty()) {
                item(key = "status") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(state.error ?: tx(R.string.ui_b_544), color = AnsuColors.TextSecondary, fontSize = 15.sp)
                    }
                }
            }
            groups.forEach { (extension, list) ->
                if (activeFilter != null && activeFilter != extension) return@forEach
                item(key = "header:$extension") {
                    Text(
                        text = extension,
                        color = AnsuColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
                    )
                }
                // Highest quality first inside every extension.
                list.byQualityDescending().forEachIndexed { index, source ->
                    item(key = "source:$extension:$index:${source.serverName}:${source.label}") {
                        Box(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) {
                            SourceCard(
                                source = source,
                                size = state.sizes[source.url],
                                onClick = {
                                    play(source)
                                },
                                onLongClick = {
                                    menuFor = source
                                },
                            )
                            if (!com.ansu.anime.ui.tv.rememberIsTv()) {
                            GlassDropdownMenu(expanded = menuFor === source, onDismissRequest = { menuFor = null }) {
                                val key = anime?.anilistId?.let { id -> episode?.let { downloadKey(id, it.episodeNumber) } }
                                val done = key != null && downloadItems.any { it.entry.id == key && it.status.phase == DownloadPhase.Completed }
                                DropdownMenuItem(
                                    text = { Text(if (done) tx(R.string.ui_b_179) else tx(R.string.ui_b_189), color = AnsuColors.TextPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            if (done) Icons.Filled.DownloadDone else Icons.Filled.Download,
                                            contentDescription = null,
                                            tint = AnsuColors.TextPrimary,
                                        )
                                    },
                                    onClick = {
                                        menuFor = null
                                        download(source)
                                    },
                                )
                            }
                            }
                        }
                    }
                }
            }
            item(key = "end") { Spacer(Modifier.navigationBarsPadding().height(28.dp)) }
        }
        com.ansu.anime.ui.components.StatusBarBlurFade(
            backdrop = pickerBackdrop,
            visible = pickerScrolled,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun PickerHero(imageUrl: String?, episodeLabel: String, title: String, subtitle: String, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
        if (imageUrl.isNullOrBlank()) {
            com.ansu.anime.ui.components.NoImageBanner(seed = title)
        } else {
            AsyncImage(model = imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.35f),
                    0.55f to Color.Black.copy(alpha = 0.15f),
                    1f to AnsuColors.Background,
                ),
            ),
        )
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 14.dp, top = 8.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_b_35), tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 6.dp)) {
            if (episodeLabel.isNotBlank()) {
                Text(episodeLabel, color = AnsuColors.Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text(title, color = AnsuColors.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank() && subtitle != title) {
                Text(subtitle, color = AnsuColors.TextSecondary, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun RefreshChip(loading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(AnsuColors.BackgroundElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            ChristmasProgress(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AnsuColors.TextPrimary)
        } else {
            Icon(Icons.Rounded.Refresh, contentDescription = tx(R.string.ui_b_624), tint = AnsuColors.TextPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(if (selected) AnsuColors.Accent else AnsuColors.BackgroundElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) AnsuColors.OnAccent else AnsuColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun SourceCard(source: PlayableSource, size: String?, onClick: () -> Unit, onLongClick: () -> Unit) {
    val title = listOfNotNull(source.extensionName, source.serverName).joinToString(" \u00b7 ").ifBlank { source.label }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(AnsuColors.BackgroundElevated)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, color = AnsuColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(source.label.ifBlank { tx(R.string.ui_b_625) }, color = AnsuColors.TextSecondary, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val chips = listOfNotNull(
            source.qualityChip(),
            source.kindChip(),
            size,
            source.subtitles.size.takeIf { it > 0 }?.let { "$it subs" },
            source.audioTracks.size.takeIf { it > 0 }?.let { "$it audio" },
        )
        if (chips.isNotEmpty()) {
            Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                chips.forEach { chip ->
                    Text(
                        text = chip.uppercase(),
                        color = AnsuColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

/** 7 for 7.0, 7.5 for 7.5. */
private fun formatNumber(value: Float): String =
    if (value % 1f == 0f) value.toInt().toString() else value.toString()
