@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.ansu.anime.ui.downloads

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.animation.togetherWith
import com.ansu.anime.ui.components.BouncyIconButton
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.ansu.anime.core.model.MediaOrigin
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.core.model.SEpisode
import com.ansu.anime.data.download.DownloadItem
import com.ansu.anime.data.download.DownloadPhase
import com.ansu.anime.data.download.PauseState
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.components.withoutTop
import com.ansu.anime.ui.components.GlassAlertDialog
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors

/** "Your downloads": every episode saved on this device, with its progress, playable without a connection. */
@Composable
fun DownloadsScreen(container: AppContainer, navController: NavHostController) {
    val items by container.downloads.items.collectAsStateWithLifecycle()
    val pause by container.downloads.pauseState.collectAsStateWithLifecycle()
    // Pause all / Resume all only make sense while something is running or waiting.
    val hasQueue = items.any { it.status.phase != DownloadPhase.Completed && it.status.phase != DownloadPhase.Failed }
    // How many waiting downloads there are, to know which arrows to show.
    val waitingCount = items.count { it.status.queuePosition > 0 }
    // The download the person tapped the bin on; nothing is deleted until they confirm.
    var pendingDelete by remember { mutableStateOf<DownloadItem?>(null) }
    pendingDelete?.let { target ->
        val entry = target.entry
        val label = entry.episodeName.takeIf { it.isNotBlank() } ?: tx(R.string.ui_b_341, entry.episodeNumber.toInt())
        GlassAlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(tx(R.string.ui_b_342)) },
            text = {
                Text(
                    text = com.ansu.anime.ui.components.decodingNumbers("${entry.animeTitle} \u00B7 $label will be removed from this device. You can download it again later."),
                    color = AnsuColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    container.downloads.remove(entry.id)
                    pendingDelete = null
                }) { Text(tx(R.string.ui_b_343), color = AnsuColors.Error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(tx(R.string.ui_b_5)) } },
        )
    }
    val topBackdrop = rememberBackdropState()
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = topBackdrop,
                title = {
                    Text(
                        text = tx(R.string.ui_b_344),
                        style = MaterialTheme.typography.titleLarge,
                        color = AnsuColors.TextPrimary,
                    )
                },
                navigationIcon = {
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tx(R.string.ui_b_35))
                    }
                },
                actions = {
                    if (hasQueue || pause == PauseState.User) {
                        val paused = pause != PauseState.None
                        BouncyIconButton(onClick = { container.downloads.setPausedAll(pause != PauseState.User) }) {
                            Icon(
                                imageVector = if (pause == PauseState.User) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = if (pause == PauseState.User) tx(R.string.ui_b_345) else tx(R.string.ui_b_346),
                                tint = if (paused) AnsuColors.Accent else AnsuColors.TextSecondary,
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding.withoutTop()).backdropSource(topBackdrop),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = padding.calculateTopPadding(), bottom = 24.dp),
        ) {
            item(key = "intro") {
                Text(
                    text = tx(R.string.ui_b_347),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AnsuColors.TextSecondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (items.isEmpty()) {
                item(key = "empty") {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 36.dp), contentAlignment = Alignment.TopCenter) {
                        Text(
                            text = tx(R.string.ui_b_348),
                            color = AnsuColors.TextSecondary,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            } else {
                items(items, key = { it.entry.id }) { item ->
                    DownloadCard(
                        modifier = Modifier.animateItem(),
                        item = item,
                        onPlay = {
                            val entry = item.entry
                            val anime = SAnime(
                                id = entry.anilistId.toString(),
                                title = entry.animeTitle,
                                posterUrl = entry.posterUrl,
                                bannerUrl = entry.bannerUrl,
                                anilistId = entry.anilistId,
                                origin = MediaOrigin.Extension(sourceId = entry.sourceId ?: 1L, urlPath = entry.anilistId.toString()),
                            )
                            val episode = SEpisode(id = entry.episodeId, name = entry.episodeName, episodeNumber = entry.episodeNumber)
                            container.selectionHolder.selectOffline(anime, episode, entry.id)
                            navController.navigate(Dest.PLAYER)
                        },
                        onDelete = { pendingDelete = item },
                        onRetry = { container.downloads.retry(item.entry.id) },
                        onMoveUp = { container.downloads.moveUp(item.entry.id) },
                        onMoveDown = { container.downloads.moveDown(item.entry.id) },
                        onMoveToTop = { container.downloads.moveToTop(item.entry.id) },
                        waitingCount = waitingCount,
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadCard(
    item: DownloadItem,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onMoveToTop: () -> Unit,
    waitingCount: Int,
    modifier: Modifier = Modifier,
) {
    val entry = item.entry
    val status = item.status
    val playable = status.phase == DownloadPhase.Completed
    HeavyGlassCard(
        modifier = modifier.fillMaxWidth().then(if (playable) Modifier.clickable(onClick = onPlay) else Modifier),
        shape = RoundedCornerShape(16.dp),
        tintAlpha = 0.4f,
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = entry.posterUrl,
                contentDescription = entry.animeTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(64.dp).height(92.dp).clip(RoundedCornerShape(10.dp)).background(AnsuColors.BackgroundElevated),
            )
            Column(modifier = Modifier.padding(start = 14.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = entry.animeTitle,
                    color = AnsuColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val episodeLabel = "Episode ${entry.episodeNumber.let { if (it % 1f == 0f) it.toInt().toString() else it.toString() }}"
                Text(text = episodeLabel, color = AnsuColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                val detail = listOfNotNull(
                    entry.sourceLabel.takeIf { it.isNotBlank() },
                    entry.subtitles.size.takeIf { it > 0 }?.let { "$it subtitle${if (it == 1) "" else "s"}" },
                ).joinToString(" · ")
                if (detail.isNotEmpty()) {
                    Text(text = detail, color = AnsuColors.TextTertiary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                StatusLine(status.phase, status.percent, status.bytes, status.message)
            }
            // Waiting downloads can be put in a different order; the arrows move one place, the bar jumps to the front.
            if (status.queuePosition > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BouncyIconButton(onClick = onMoveToTop, enabled = status.queuePosition > 1, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.VerticalAlignTop, contentDescription = tx(R.string.ui_b_350), tint = if (status.queuePosition > 1) AnsuColors.TextSecondary else AnsuColors.TextTertiary, modifier = Modifier.size(18.dp))
                    }
                    BouncyIconButton(onClick = onMoveUp, enabled = status.queuePosition > 1, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = tx(R.string.ui_b_351), tint = if (status.queuePosition > 1) AnsuColors.TextSecondary else AnsuColors.TextTertiary)
                    }
                    BouncyIconButton(onClick = onMoveDown, enabled = status.queuePosition < waitingCount, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = tx(R.string.ui_b_352), tint = if (status.queuePosition < waitingCount) AnsuColors.TextSecondary else AnsuColors.TextTertiary)
                    }
                }
            }
            if (status.retryable) {
                BouncyIconButton(onClick = onRetry) {
                    Icon(Icons.Filled.Refresh, contentDescription = tx(R.string.ui_b_129), tint = AnsuColors.Accent)
                }
            }
            // A ring while downloading that turns into a tick when it is done.
            androidx.compose.animation.AnimatedContent(
                targetState = status.phase,
                transitionSpec = {
                    androidx.compose.animation.scaleIn() togetherWith androidx.compose.animation.scaleOut()
                },
                label = "downloadState",
            ) { phase ->
                when (phase) {
                    DownloadPhase.Downloading, DownloadPhase.Preparing -> androidx.compose.material3.CircularProgressIndicator(
                        color = AnsuColors.Accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp),
                    )
                    DownloadPhase.Completed -> Icon(Icons.Filled.CheckCircle, contentDescription = tx(R.string.ui_b_179), tint = AnsuColors.Accent, modifier = Modifier.size(20.dp))
                    else -> androidx.compose.foundation.layout.Spacer(Modifier.size(0.dp))
                }
            }
            BouncyIconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = tx(R.string.ui_b_353), tint = AnsuColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun StatusLine(phase: DownloadPhase, percent: Float, bytes: Long, message: String?) {
    // The percentage counts up to its new value instead of jumping.
    val counted by androidx.compose.animation.core.animateIntAsState(percent.toInt().coerceAtLeast(0), label = "downloadPercent")
    val text = when (phase) {
        DownloadPhase.Preparing -> message ?: tx(R.string.ui_b_354)
        DownloadPhase.Queued -> message ?: tx(R.string.ui_b_355)
        DownloadPhase.Downloading -> if (percent >= 0f) tx(R.string.ui_b_356, counted, formatSize(bytes)) else tx(R.string.ui_b_357, formatSize(bytes))
        DownloadPhase.Completed -> tx(R.string.ui_b_358, formatSize(bytes))
        DownloadPhase.Failed -> message ?: tx(R.string.ui_b_359)
    }
    Text(
        text = text,
        color = if (phase == DownloadPhase.Failed) MaterialTheme.colorScheme.error else AnsuColors.TextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
    if (phase == DownloadPhase.Downloading || phase == DownloadPhase.Preparing || phase == DownloadPhase.Queued) {
        Box(modifier = Modifier.padding(top = 2.dp).fillMaxWidth().height(4.dp).clip(CircleShape).background(AnsuColors.AccentSoft)) {
            if (phase == DownloadPhase.Downloading && percent >= 0f) {
                val shown by androidx.compose.animation.core.animateFloatAsState((percent / 100f).coerceIn(0f, 1f), label = "downloadProgress")
                Box(modifier = Modifier.fillMaxWidth(shown).height(4.dp).clip(CircleShape).background(AnsuColors.AccentBrush))
            } else {
                Box(modifier = Modifier.fillMaxWidth(0.25f).height(4.dp).clip(CircleShape).background(AnsuColors.Accent.copy(alpha = 0.5f)))
            }
        }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1L shl 30 -> String.format(java.util.Locale.US, "%.1f GB", bytes / (1L shl 30).toDouble())
    bytes >= 1L shl 20 -> String.format(java.util.Locale.US, "%d MB", bytes / (1L shl 20))
    else -> String.format(java.util.Locale.US, "%d KB", bytes / 1024)
}
