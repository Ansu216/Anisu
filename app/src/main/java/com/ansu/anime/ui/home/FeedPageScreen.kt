package com.ansu.anime.ui.home

import com.ansu.anime.ui.components.ChristmasProgress
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.ansu.anime.anilist.AniListFeed
import com.ansu.anime.anilist.AniListRepository
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.data.repository.toSAnime
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.BouncyIconButton
import com.ansu.anime.ui.components.ErrorGlassCard
import com.ansu.anime.ui.components.FadingTopAppBar
import com.ansu.anime.ui.components.LocalTabletMode
import com.ansu.anime.ui.components.hoverLift
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.iceFrame
import com.ansu.anime.ui.components.posterTransitionOrigin
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Titles fetched per request on the "see all" page: a few screens' worth, so the grid rarely waits. */
private const val FEED_PAGE_SIZE = 30

data class FeedPageState(
    val items: List<SAnime> = emptyList(),
    val nextPage: Int = 1,
    val hasNext: Boolean = true,
    val loading: Boolean = false,
    val failed: Boolean = false,
)

/** Pages through one home catalogue row (Trending Now, Top Rated Movies, ...) for the vertical "see all" page. */
class FeedPageViewModel(private val repository: AniListRepository, private val feed: AniListFeed) : ViewModel() {
    private val _state = MutableStateFlow(FeedPageState())
    val state: StateFlow<FeedPageState> = _state.asStateFlow()

    init {
        loadMore()
    }

    fun loadMore() {
        val current = _state.value
        if (current.loading || !current.hasNext) return
        _state.update { it.copy(loading = true, failed = false) }
        viewModelScope.launch {
            val result = repository.getFeedPage(feed, current.nextPage, FEED_PAGE_SIZE)
            _state.update { state ->
                if (result == null) {
                    state.copy(loading = false, failed = true)
                } else {
                    state.copy(
                        // AniList's ordering can shift between requests, so drop repeats.
                        items = (state.items + result.media.map { it.toSAnime() }).distinctBy { it.id },
                        nextPage = state.nextPage + 1,
                        hasNext = result.hasNextPage,
                        loading = false,
                        failed = false,
                    )
                }
            }
        }
    }
}

/** Every title of one home row in a vertical poster grid, reached from the arrow beside the row's name. */
@Composable
fun FeedPageScreen(container: AppContainer, navController: NavHostController, feed: AniListFeed) {
    val viewModel: FeedPageViewModel = viewModel(
        key = "feed-page-${feed.name}",
        factory = viewModelFactory { initializer { FeedPageViewModel(container.aniListRepository, feed) } },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val backdrop = rememberBackdropState()
    val columns = if (LocalTabletMode.current) com.ansu.anime.ui.components.tabletPostersPerRow() else 3

    // Keep fetching while the last few posters are on screen, so the page never runs dry.
    LaunchedEffect(gridState, state.items.size, state.hasNext) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .collect { last -> if (last >= state.items.size - columns * 3) viewModel.loadMore() }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            FadingTopAppBar(
                backdrop = backdrop,
                title = {
                    Text(text = feed.title, style = MaterialTheme.typography.titleLarge, color = AnsuColors.TextPrimary)
                },
                navigationIcon = {
                    BouncyIconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize().backdropSource(backdrop),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(com.ansu.anime.ui.components.tabletDp(12.dp, com.ansu.anime.ui.components.TabletPosterGap)),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.items, key = { it.id }, contentType = { "poster" }) { anime ->
                FeedPageCard(
                    modifier = Modifier.animateItem(),
                    anime = anime,
                    onClick = {
                        container.selectionHolder.selectAnime(anime)
                        navController.navigate(Dest.DETAILS)
                    },
                )
            }
            if (state.failed) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "failed") {
                    ErrorGlassCard(
                        title = "Couldn't load more",
                        message = "Check your connection and try again.",
                        onRetry = viewModel::loadMore,
                        compact = true,
                    )
                }
            } else if (state.loading || state.hasNext) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                        ChristmasProgress(color = AnsuColors.Accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedPageCard(anime: SAnime, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier = modifier.hoverLift().clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(com.ansu.anime.ui.components.posterRatio())
                .iceFrame(12.dp)
                .posterTransitionOrigin(anime.posterUrl, 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AnsuColors.BackgroundElevated),
        ) {
            AsyncImage(
                model = com.ansu.anime.ui.components.fadingImage(anime.posterUrl),
                contentDescription = anime.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(
            text = anime.title,
            style = MaterialTheme.typography.bodySmall,
            color = AnsuColors.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}
