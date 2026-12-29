package com.ansu.anime.ui.tv

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ansu.anime.core.model.SEpisode

/** Episodes as wide cards side by side: picture, number, name and synopsis. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TvEpisodeRow(
    episodes: List<SEpisode>,
    fallbackImage: String?,
    watchedUpTo: Float,
    onClick: (SEpisode) -> Unit,
    onLongClick: (SEpisode) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        items(episodes) { episode ->
            Box(
                Modifier.width(300.dp).height(190.dp)
                    .tvReturnFocus(episode.id)
                    .combinedClickable(onClick = { onClick(episode) }, onLongClick = { onLongClick(episode) })
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                AsyncImage(episode.thumbnailUrl ?: fallbackImage, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.92f)))))
                Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    val watched = if (episode.episodeNumber <= watchedUpTo) "  ✓ Watched" else ""
                    Text("EPISODE ${episode.episodeNumber.toInt()}$watched", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(episode.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(episode.description.orEmpty(), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
