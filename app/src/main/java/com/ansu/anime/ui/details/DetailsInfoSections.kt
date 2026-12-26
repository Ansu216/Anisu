@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.ansu.anime.ui.details

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ansu.anime.anilist.AniListRanking
import com.ansu.anime.anilist.AniListScoreBucket
import com.ansu.anime.anilist.AniListStudio
import com.ansu.anime.anilist.AniListTag
import com.ansu.anime.ui.theme.AnsuColors
import java.text.NumberFormat
import java.util.Locale

// The Tags, Ratings, Popularity and Studio sections of the Streaming details page. The section headers
// (DetailsSectionHeader) are drawn by the page itself; these draw what sits under them.

/** How many tags show before the "More" button. */
private const val TAGS_COLLAPSED = 8

private val StarAmber = Color(0xFFFFB300)

/** Spoiler tags are drawn in this red so they cannot be mistaken for the ordinary ones. */
private val SpoilerRed = Color(0xFFFF6B6B)

/** The "Tags" header with the "Show Spoiler" / "Hide Spoiler" button at its right end (only when the show has spoiler tags). */
@Composable
internal fun DetailsTagsHeader(hasSpoilers: Boolean, showSpoilers: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tx(R.string.ui_b_592),
            color = AnsuColors.TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (hasSpoilers) {
            Text(
                text = if (showSpoilers) tx(R.string.ui_b_306) else tx(R.string.ui_b_307),
                color = if (showSpoilers) SpoilerRed else AnsuColors.Accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

/**
 * AniList's tags as filled chips with the agreement percentage in front ("98% Pirates"). Spoiler tags only appear when
 * [showSpoilers] is on, and are coloured red. Past the first few the rest fold behind a "More" button.
 */
@Composable
internal fun DetailsTagsSection(tags: List<AniListTag>, showSpoilers: Boolean = false) {
    val visible = if (showSpoilers) tags else tags.filter { !it.isSpoiler }
    if (visible.isEmpty()) return
    var expanded by remember(tags) { mutableStateOf(false) }
    val collapsible = visible.size > TAGS_COLLAPSED
    val shown = if (expanded || !collapsible) visible else visible.take(TAGS_COLLAPSED)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).animateContentSize()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            shown.forEach { tag -> TagChip(tag) }
        }
        if (collapsible) {
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AnsuColors.Accent,
                    modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = if (expanded) 180f else 0f },
                )
                Text(
                    text = if (expanded) tx(R.string.ui_b_308) else tx(R.string.ui_b_309),
                    color = AnsuColors.Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun TagChip(tag: AniListTag) {
    val tint = if (tag.isSpoiler) SpoilerRed else AnsuColors.Accent
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(tint.copy(alpha = 0.16f))
            .then(if (tag.isSpoiler) Modifier.border(1.dp, SpoilerRed.copy(alpha = 0.55f), shape) else Modifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(com.ansu.anime.ui.components.decodingNumbers("${tag.rank}%"), color = tint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(tag.name, color = if (tag.isSpoiler) SpoilerRed.copy(alpha = 0.9f) else AnsuColors.TextPrimary, fontSize = 13.sp, maxLines = 1)
    }
}

/**
 * The 5-to-1 star bars (AniList scores are 1-10, so each star covers two points) with the number of ratings under
 * them, and the "Add your rating" button under that. [onAddRating] is the button; the page decides what it does
 * (a rating needs an AniList account).
 */
@Composable
internal fun DetailsRatingsSection(
    distribution: List<AniListScoreBucket>,
    userScore: Float?,
    showButton: Boolean,
    onAddRating: () -> Unit,
) {
    val total = distribution.sumOf { it.amount }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        if (total > 0) {
            // Star count -> the two score buckets it covers.
            for (stars in 5 downTo 1) {
                val high = stars * 20
                val count = distribution.filter { it.score == high || it.score == high - 10 }.sumOf { it.amount }
                val fraction = count.toFloat() / total
                // Each bar grows from empty to its place when the section first appears, the 5-star bar first,
                // with the percentage counting up alongside and the row sliding in.
                val progress = remember { Animatable(0f) }
                LaunchedEffect(fraction) {
                    progress.snapTo(0f)
                    progress.animateTo(
                        1f,
                        tween(durationMillis = 1100, delayMillis = (5 - stars) * 120 + 150, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)),
                    )
                }
                val shownFraction = fraction * progress.value
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .graphicsLayer { translationX = (1f - progress.value.coerceIn(0f, 1f)) * -40f }
                        .alpha((progress.value * 4f).coerceIn(0f, 1f)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(com.ansu.anime.ui.components.decodingNumbers("$stars"), color = AnsuColors.TextPrimary, fontSize = 14.sp, modifier = Modifier.width(14.dp))
                    Icon(Icons.Filled.Star, contentDescription = null, tint = StarAmber, modifier = Modifier.padding(start = 2.dp, end = 10.dp).size(16.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(AnsuColors.BackgroundElevated)
                            .border(1.dp, AnsuColors.TextTertiary.copy(alpha = 0.35f), CircleShape),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(shownFraction.coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(AnsuColors.Accent),
                        )
                    }
                    Text(
                        text = com.ansu.anime.ui.components.decodingNumbers("${Math.round(shownFraction * 100f)}%"),
                        color = AnsuColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(44.dp),
                    )
                }
            }
            Text(
                text = com.ansu.anime.ui.components.decodingNumbers("${NumberFormat.getIntegerInstance().format(total)} ratings"),
                color = AnsuColors.TextTertiary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        } else {
            Text(tx(R.string.ui_b_310), color = AnsuColors.TextTertiary, fontSize = 13.sp)
        }
        if (showButton) {
            val shape = RoundedCornerShape(14.dp)
            val rated = userScore != null && userScore > 0f
            Box(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .clip(shape)
                    .border(1.dp, AnsuColors.TextTertiary.copy(alpha = 0.5f), shape)
                    .clickable(onClick = onAddRating)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (rated) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = if (rated) StarAmber else AnsuColors.TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (rated) tx(R.string.ui_b_311, scoreText(userScore!!)) else tx(R.string.ui_b_312),
                        color = AnsuColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** "8", or "8.5" when the score has a half. */
private fun scoreText(score: Float): String =
    if (score % 1f == 0f) score.toInt().toString() else String.format(Locale.US, "%.1f", score)

/** The rating picker: five stars that take half steps (tap the left half of a star for the half), saved as 0-10. */
@Composable
internal fun RatingDialog(
    current: Float?,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit,
) {
    var picked by remember { mutableFloatStateOf(current ?: 0f) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AnsuColors.BackgroundElevated,
        title = { Text(tx(R.string.ui_b_313), color = AnsuColors.TextPrimary) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row {
                    for (i in 1..5) {
                        val value = picked / 2f
                        val icon = when {
                            value >= i -> Icons.Filled.Star
                            value >= i - 0.5f -> Icons.Filled.StarHalf
                            else -> Icons.Outlined.StarBorder
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .pointerInput(i) {
                                    detectTapGestures { offset ->
                                        picked = if (offset.x < size.width / 2f) i * 2 - 1f else i * 2f
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = null, tint = if (picked > 0f) StarAmber else AnsuColors.TextTertiary, modifier = Modifier.size(38.dp))
                        }
                    }
                }
                Text(
                    text = if (picked > 0f) "${scoreText(picked)}/10" else tx(R.string.ui_b_314),
                    color = AnsuColors.TextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(picked) }, enabled = picked != (current ?: 0f)) {
                Text(if (picked == 0f) tx(R.string.ui_b_315) else tx(R.string.ui_b_316), color = AnsuColors.Accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tx(R.string.ui_b_5), color = AnsuColors.TextSecondary) }
        },
    )
}

/** AniList's rankings as rows in one outlined box: "#10 Highest rated all time", "#4 Most popular 2026" ... */
@Composable
internal fun DetailsPopularitySection(rankings: List<AniListRanking>) {
    // AniList also lists a ranking for every season; the all-time and whole-year lines are the ones shown,
    // unless a show only has season lines.
    val wanted = rankings.filter { it.allTime || it.season == null }.ifEmpty { rankings }
    val rows = wanted.sortedWith(
        compareByDescending<AniListRanking> { it.allTime }
            .thenByDescending { it.type == "RATED" }
            .thenByDescending { it.year ?: 0 },
    )
    if (rows.isEmpty()) return
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(shape)
            .border(1.dp, AnsuColors.TextTertiary.copy(alpha = 0.4f), shape),
    ) {
        rows.forEachIndexed { index, ranking ->
            if (index > 0) Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AnsuColors.TextTertiary.copy(alpha = 0.3f)))
            val rated = ranking.type == "RATED"
            val label = if (rated) tx(R.string.ui_b_317) else tx(R.string.ui_b_318)
            val whenText = when {
                ranking.allTime -> "all time"
                ranking.season != null && ranking.year != null ->
                    "${ranking.season.lowercase().replaceFirstChar { it.uppercase() }} ${ranking.year}"
                ranking.year != null -> "${ranking.year}"
                else -> ""
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    if (rated) Icons.Filled.Star else Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = if (rated) StarAmber else Color(0xFFFF8A80),
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "#${ranking.rank} $label $whenText".trim(),
                    color = AnsuColors.TextPrimary,
                    fontSize = 15.sp,
                )
            }
        }
    }
}

/** The studios that made the show, as icon tiles with the name under each one. */
@Composable
internal fun DetailsStudiosSection(studios: List<AniListStudio>) {
    if (studios.isEmpty()) return
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(studios, key = { index, studio -> "studio:${studio.id}#$index" }) { _, studio ->
            val shape = RoundedCornerShape(18.dp)
            Column(modifier = Modifier.width(104.dp)) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(shape)
                        .background(AnsuColors.BackgroundElevated)
                        .border(1.dp, AnsuColors.TextTertiary.copy(alpha = 0.4f), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Business, contentDescription = null, tint = AnsuColors.TextSecondary, modifier = Modifier.size(38.dp))
                }
                Text(
                    text = studio.name,
                    color = AnsuColors.TextPrimary,
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}
