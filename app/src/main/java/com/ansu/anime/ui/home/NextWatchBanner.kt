package com.ansu.anime.ui.home

import com.ansu.anime.ui.tv.tvReturnFocus
import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.ansu.anime.ui.components.shimmer
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.ui.components.ShelfHeader
import com.ansu.anime.ui.components.LocalBannerFrame
import com.ansu.anime.ui.components.bannerIceFrame
import com.ansu.anime.ui.components.posterTransitionOrigin
import com.ansu.anime.ui.components.rememberIsResumed
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlin.math.abs

/** How long a card rests before the banner slides on to the next one on its own. */
private const val AUTO_ADVANCE_MS = 4500L

/** How long the slide to the next card takes. */
private const val SLIDE_MS = 750

/**
 * "Your Next Watch": a horizontal banner of titles picked from what the user watches. Each wide card
 * shows the title on top and, at the bottom, the show of theirs it was suggested by.
 *
 * The cards peek in from both sides and the banner loops endlessly. It slides on by itself every few
 * seconds: the centred card is full size, its neighbours are slightly smaller and dimmer, and the
 * text on a card lags behind the picture a little, so it appears to slide in after it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NextWatchBanner(
    picks: List<WatchPick>,
    onClick: (SAnime) -> Unit,
    modifier: Modifier = Modifier,
    header: String = tx(R.string.ui_b_17),
    /** Shown before [WatchPick.becauseOf] on the bottom line; empty when that text already says it all. */
    captionPrefix: String = tx(R.string.ui_b_405),
) {
    if (picks.isEmpty()) return
    val loops = picks.size > 1
    // Same trick as the hero banner: an enormous page count, page N shows pick N % size, so it never ends.
    val startPage = remember(picks.size) { (Int.MAX_VALUE / 2).let { it - it % picks.size } }
    val pagerState = rememberPagerState(
        initialPage = if (loops) startPage else 0,
        pageCount = { if (loops) Int.MAX_VALUE else picks.size },
    )

    // The timer restarts after every settled page, so a manual swipe gets a full rest, and it never fires
    // while a finger is on the banner.
    // It also waits for the home screen to be in front, so a slide never starts while a details page opens over it.
    val resumed = rememberIsResumed()
    // On TV the auto slide fought the remote focus (the banner jumped back and forth).
    val tv = com.ansu.anime.ui.tv.rememberIsTv()
    LaunchedEffect(picks, pagerState.settledPage) {
        if (!loops || tv) return@LaunchedEffect
        delay(AUTO_ADVANCE_MS)
        if (!resumed.value) {
            snapshotFlow { resumed.value }.first { it }
            delay(1500)
        }
        if (!pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(
                pagerState.currentPage + 1,
                animationSpec = tween(durationMillis = SLIDE_MS, easing = FastOutSlowInEasing),
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        ShelfHeader(header)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = bannerSidePadding()),
            pageSpacing = if (com.ansu.anime.ui.components.LocalTabletMode.current) 20.dp else 12.dp,
        ) { page ->
            val pick = picks[page % picks.size]
            // 0 on the centred card; -1 / +1 when a card is a whole page to the right / left.
            val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            NextWatchCard(
                pick = pick,
                captionPrefix = captionPrefix,
                offset = { offset },
                onClick = { onClick(pick.anime) },
            )
        }
    }
}

@Composable
private fun NextWatchCard(
    pick: WatchPick,
    captionPrefix: String,
    offset: () -> Float,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    // With the Christmas banner frame on, the bow takes the top-left and the tree the bottom-right: the texts move over.
    val framed = LocalBannerFrame.current
    val tablet = com.ansu.anime.ui.components.LocalTabletMode.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (com.ansu.anime.ui.components.isTabletPortrait()) 240.dp else if (tablet) 280.dp else 176.dp)
            .graphicsLayer {
                val distance = abs(offset()).coerceIn(0f, 1f)
                val scale = 1f - 0.08f * distance
                scaleX = scale
                scaleY = scale
                alpha = 1f - 0.45f * distance
            }
            // Tapping a card opens its details in two stages: the card widens until its sides touch the screen
            // edges, then grows from its top and bottom together until it reaches the corners.
            .posterTransitionOrigin(
                posterUrl = pick.anime.bannerUrl?.takeIf { it.isNotBlank() },
                cornerRadius = 20.dp,
                // A card with no picture opens as its own "No image" gradient.
                cover = if (pick.anime.bannerUrl.isNullOrBlank()) {
                    { com.ansu.anime.ui.components.NoImageBanner(seed = pick.anime.title) }
                } else {
                    null
                },
                staged = true,
            )
            .clip(shape)
            .background(AnsuColors.BackgroundElevated)
            .bannerIceFrame(20.dp)
            .tvReturnFocus(pick.anime.id).clickable(onClick = onClick),
    ) {
        val pickImage = pick.anime.bannerUrl
        if (pickImage.isNullOrBlank()) {
            com.ansu.anime.ui.components.NoImageBanner(seed = pick.anime.title)
        } else {
            var loading by androidx.compose.runtime.remember(pickImage) { androidx.compose.runtime.mutableStateOf(true) }
            var failed by androidx.compose.runtime.remember(pickImage) { androidx.compose.runtime.mutableStateOf(false) }
            if (loading) Box(Modifier.fillMaxSize().shimmer())
            if (failed) com.ansu.anime.ui.components.NoImageBanner(seed = pick.anime.title)
            AsyncImage(
                model = pickImage,
                contentDescription = pick.anime.title,
                contentScale = ContentScale.Crop,
                onLoading = { loading = true },
                onSuccess = { loading = false },
                onError = { loading = false; failed = true },
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Darkens the top (the title) and the bottom (the reason) so both stay readable on any picture.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.62f),
                        0.45f to Color.Black.copy(alpha = 0.10f),
                        1f to Color.Black.copy(alpha = 0.72f),
                    ),
                ),
        )
        // The text lags behind the picture: it is pushed the way the card is moving away from, then slides home.
        val lag: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit = {
            translationX = -offset() * size.width * 0.3f
        }
        Text(
            text = pick.anime.title,
            color = Color.White,
            fontSize = if (tablet) 26.sp else 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = if (framed) 40.dp else if (tablet) 24.dp else 16.dp, end = 16.dp, top = if (tablet) 20.dp else 14.dp)
                .graphicsLayer(lag),
        )
        Text(
            text = buildAnnotatedString {
                if (captionPrefix.isNotEmpty()) {
                    withStyle(SpanStyle(color = Color.White.copy(alpha = 0.72f))) { append(captionPrefix) }
                }
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold)) { append(pick.becauseOf) }
            },
            fontSize = if (tablet) 16.sp else 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = if (tablet) 24.dp else 16.dp, end = if (framed) 64.dp else 16.dp, bottom = if (tablet) 20.dp else 14.dp)
                .graphicsLayer(lag),
        )
    }
}

/**
 * Side padding of the banner pager: 28 dp on a phone. In Tablet mode the centred card is held to about 760 dp wide
 * (the neighbours peek in on both sides), instead of one very wide, flat card across the tablet.
 */
@androidx.compose.runtime.Composable
private fun bannerSidePadding(): androidx.compose.ui.unit.Dp {
    if (!com.ansu.anime.ui.components.LocalTabletMode.current) return 28.dp
    val available = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp - com.ansu.anime.ui.components.TabletRailWidth
    return ((available - 760.dp) / 2).coerceAtLeast(28.dp)
}
