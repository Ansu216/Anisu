package com.ansu.anime.ui.home

import com.ansu.anime.ui.components.tabletRailPadding
import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.HomeSkeleton
import com.ansu.anime.ui.components.shimmer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import kotlinx.coroutines.launch
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ansu.anime.ui.components.ContinueWatchingActionTarget
import com.ansu.anime.ui.components.ContinueWatchingActionOverlay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ansu.anime.data.repository.heroPosterFor
import com.ansu.anime.data.repository.logoFor
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import com.ansu.anime.anilist.AniListFeed
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.AppBottomBarReserve
import com.ansu.anime.ui.components.BackdropState
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.ContinueWatchingRow
import com.ansu.anime.ui.components.HeroCarousel
import com.ansu.anime.ui.components.PagedPosterRow
import com.ansu.anime.ui.components.ShelfHeader
import com.ansu.anime.ui.navigation.feedRoute
import com.ansu.anime.ui.navigation.Dest
import com.ansu.anime.ui.theme.AnsuColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@Composable
fun HomeScreen(
    container: AppContainer,
    navController: NavHostController,
    onAnimeSelected: (SAnime) -> Unit,
    backdrop: BackdropState,
) {
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    container.continueWatchingRepository,
                    container.aniListRepository,
                    container.appearancePrefs.titleLanguage,
                    container.localListRepository,
                    container.episodeMetadataRepository,
                    container.appearancePrefs.tabletMode,
                )
            }
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favouriteIds by viewModel.favouriteIds.collectAsStateWithLifecycle()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    val notifications by container.notificationHistory.entries.collectAsStateWithLifecycle()
    val titleLanguage by container.appearancePrefs.titleLanguage.collectAsStateWithLifecycle()
    val layoutOrder by container.homeLayoutPrefs.order.collectAsStateWithLifecycle()
    val hiddenSections by container.homeLayoutPrefs.hidden.collectAsStateWithLifecycle()
    // Stable until the language changes, so the carousel re-resolves its logos exactly then.
    val logoLookup: suspend (Int) -> String? = remember(titleLanguage) {
        { id -> container.artworkRepository.get(id).logoFor(titleLanguage) }
    }
    // TMDB's portrait poster for a slide when there is one (it needs the TMDB key); AniList's cover otherwise.
    // A landscape tablet's wide banner asks for a 16:9 picture instead; AniList's banner strip is the last resort.
    val wideHero = com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()
    val posterLookup: suspend (SAnime) -> String? = remember(wideHero) {
        { anime ->
            anime.anilistId?.let { id ->
                val artwork = container.artworkRepository.get(id)
                if (wideHero) {
                    com.ansu.anime.data.repository.pickHeroImage(anime.title, anime.format, false, null, null, artwork)
                } else {
                    artwork.heroPosterFor(anime.title, anime.format)
                }
            }
        }
    }
    val trending = state.feed(AniListFeed.TRENDING_NOW).items
    // Logo / poster lookups are made by the carousel itself, a slide ahead of the one on screen (see HeroCarousel),
    // not for all eight slides up front. A details page asks for its own title's art when it opens.
    // Every way into a title goes through here, so one tap line is logged instead of five.
    val selectAnime: (SAnime) -> Unit = { anime ->
        container.diagnostics.log(LogCategory.CLICK, "Anime opened: ${anime.title}")
        onAnimeSelected(anime)
    }

    var actionTarget by remember { mutableStateOf<ContinueWatchingActionTarget?>(null) }
    Box(modifier = Modifier.fillMaxSize()) {
        val tv = com.ansu.anime.ui.tv.rememberIsTv()
        if (tv) {
            com.ansu.anime.ui.tv.TvBackdrop(container)
            // Something to show before the remote has moved.
            LaunchedEffect(trending.firstOrNull()?.id) {
                val first = trending.firstOrNull()
                if (first != null && com.ansu.anime.ui.tv.TvSpotlight.current == null) {
                    com.ansu.anime.ui.tv.TvSpotlight.current = com.ansu.anime.ui.tv.Spotlight(first.anilistId, first.title, first.bannerUrl ?: first.posterUrl, description = first.description)
                }
            }
        }
        com.ansu.anime.ui.components.FrostEdges(active = state.isLoading)
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = { AppBottomBarReserve() },
        ) { padding ->
            if (state.isLoading && trending.isEmpty()) {
                HomeSkeleton()
                return@Scaffold
            }

            // TV: Back away from the top returns there first; a second Back leaves as before.
            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
            val listFocus = remember { androidx.compose.ui.focus.FocusRequester() }
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            val scrolledDown by remember(listState) {
                androidx.compose.runtime.derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0 }
            }
            androidx.activity.compose.BackHandler(enabled = tv && scrolledDown) {
                scope.launch {
                    listState.scrollToItem(0)
                    // One frame, so the top row exists before the remote is put on it.
                    androidx.compose.runtime.withFrameNanos { }
                    runCatching { listFocus.requestFocus() }
                }
            }

            LazyColumn(
                state = listState,
                // No top padding: the hero banner runs behind the status bar, edge to edge.
                modifier = Modifier
                    .fillMaxSize()
                    // TV: rows scroll below the focused title's details.
                    .padding(top = if (tv) 230.dp else 0.dp)
                    .focusRequester(listFocus)
                    .then(if (tv) Modifier.focusGroup() else Modifier)
                    .backdropSource(backdrop),
                // Content runs behind the floating bar; the padding lets the last row scroll clear of it.
                contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 24.dp),
            ) {
                // The hero mirrors what's airing/trending right now.
                val heroSource = trending
                if (!tv && heroSource.isNotEmpty()) {
                    item {
                        HeroCarousel(
                            items = heroSource,
                            onClick = selectAnime,
                            logoFor = logoLookup,
                            posterFor = posterLookup,
                            favouriteIds = favouriteIds,
                            onToggleFavourite = viewModel::toggleFavourite,
                            savedIds = savedIds,
                            onToggleSave = viewModel::toggleSaved,
                            notifications = notifications,
                            onOpenNotification = { entry ->
                                selectAnime(
                                    SAnime(
                                        id = entry.anilistId.toString(),
                                        title = entry.title,
                                        posterUrl = entry.posterUrl,
                                        anilistId = entry.anilistId,
                                        origin = com.ansu.anime.core.model.MediaOrigin.Extension(
                                            sourceId = 1L,
                                            urlPath = entry.anilistId.toString(),
                                        ),
                                    ),
                                )
                            },
                            onNotificationsRead = container.notificationHistory::markAllRead,
                            onClearNotifications = container.notificationHistory::clear,
                        )
                    }
                }

                // Every section after the hero renders in the order chosen in Settings > Home layout;
                // a section switched off there is skipped here.
                item(key = "christmas-countdown") { Box(Modifier.tabletRailPadding()) { com.ansu.anime.ui.components.ChristmasCountdownChip() } }
                for (section in layoutOrder) {
                    if (section in hiddenSections) continue
                    when {
                        section == com.ansu.anime.data.prefs.HomeLayoutPrefs.CONTINUE_WATCHING && state.continueWatching.isNotEmpty() -> {
                            item(key = "section:continue") {
                                Column(Modifier.animateItem().tabletRailPadding()) {
                                    ShelfHeader(tx(R.string.ui_b_16))
                        ContinueWatchingRow(
                            entries = state.continueWatching,
                            hiddenId = actionTarget?.entry?.anilistId,
                            nextInfo = state.nextInfo,
                            onLongPress = { entry, bounds, info -> actionTarget = ContinueWatchingActionTarget(entry, bounds, info) },
                            onClick = resume@{ entry, info ->
                                val origin = com.ansu.anime.core.model.MediaOrigin.Extension(
                                    sourceId = entry.originExtensionSourceId ?: 1L,
                                    urlPath = entry.anilistId.toString(),
                                )
                                val anime = SAnime(
                                    id = entry.anilistId.toString(),
                                    title = entry.title,
                                    posterUrl = entry.posterUrl,
                                    bannerUrl = entry.bannerUrl,
                                    anilistId = entry.anilistId,
                                    origin = origin,
                                )
                                // Next episode not out yet: nothing to play, so open the show instead.
                                if (info is com.ansu.anime.ui.components.ResumeCardInfo.Countdown) {
                                    selectAnime(anime)
                                    return@resume
                                }
                                // Episode finished and the next one is out: start that one from the top.
                                val episode = if (info is com.ansu.anime.ui.components.ResumeCardInfo.NextUp) {
                                    val number = info.episodeNumber.toInt()
                                    com.ansu.anime.core.model.SEpisode(
                                        id = "${entry.anilistId}-al-$number",
                                        name = info.title ?: tx(R.string.ui_b_322, number),
                                        episodeNumber = info.episodeNumber,
                                        thumbnailUrl = info.thumbnailUrl,
                                    )
                                } else {
                                    com.ansu.anime.core.model.SEpisode(
                                        id = entry.episodeId,
                                        name = entry.episodeName,
                                        episodeNumber = entry.episodeNumber,
                                    )
                                }
                                container.selectionHolder.selectAnime(anime)
                                container.selectionHolder.selectEpisode(episode)
                                navController.navigate(Dest.PLAYER)
                            },
                        )
                                }
                            }
                        }

                        // Titles AniList suggests from the shows the user watches; hidden until there is something to base them on.
                        section == com.ansu.anime.data.prefs.HomeLayoutPrefs.NEXT_WATCH && state.picks.isNotEmpty() -> {
                            item(key = "next-watch") {
                                NextWatchBanner(picks = state.picks, onClick = selectAnime, modifier = Modifier.animateItem().tabletRailPadding())
                            }
                        }

                        else -> {
                            // A catalogue row: the section key is the feed's enum name. The two "new releases"
                            // banners sit right above the matching Upcoming row.
                            val feed = AniListFeed.entries.firstOrNull { it.name == section }
                            if (feed != null) {
                                item(key = "feed:${feed.name}") {
                                    Column(Modifier.animateItem().tabletRailPadding()) {
                                        if (feed == AniListFeed.UPCOMING_ANIME && state.newAnime.isNotEmpty()) {
                                            NextWatchBanner(
                                                picks = state.newAnime,
                                                onClick = selectAnime,
                                                header = tx(R.string.ui_b_398),
                                                captionPrefix = "",
                                            )
                                        }
                                        if (feed == AniListFeed.UPCOMING_MOVIES && state.newMovies.isNotEmpty()) {
                                            NextWatchBanner(
                                                picks = state.newMovies,
                                                onClick = selectAnime,
                                                header = tx(R.string.ui_b_399),
                                                captionPrefix = "",
                                            )
                                        }
                                        FeedShelf(
                                            row = state.feed(feed),
                                            onLoadMore = { viewModel.loadMore(feed) },
                                            onClick = selectAnime,
                                            onSeeAll = { navController.navigate(feedRoute(feed)) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                state.error?.let { error ->
                    item {
                        Text(
                            text = com.ansu.anime.ui.components.decodingNumbers(tx(R.string.ui_b_400, error)),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.tabletRailPadding().padding(16.dp),
                        )
                    }
                }
            }
        }

        actionTarget?.let { target ->
            key(target.entry.anilistId) {
                ContinueWatchingActionOverlay(
                    target = target,
                    backdrop = backdrop,
                    onGoToDetails = { entry ->
                        actionTarget = null
                        selectAnime(
                            SAnime(
                                id = entry.anilistId.toString(),
                                title = entry.title,
                                posterUrl = entry.posterUrl,
                                bannerUrl = entry.bannerUrl,
                                anilistId = entry.anilistId,
                                origin = com.ansu.anime.core.model.MediaOrigin.Extension(
                                    sourceId = entry.originExtensionSourceId ?: 1L,
                                    urlPath = entry.anilistId.toString(),
                                ),
                            ),
                        )
                    },
                    onPlayManually = { entry ->
                        actionTarget = null
                        // The episode this card would resume (the next one when it says Next Up), with the source list first.
                        val info = target.info
                        val episode = if (info is com.ansu.anime.ui.components.ResumeCardInfo.NextUp) {
                            val number = info.episodeNumber.toInt()
                            com.ansu.anime.core.model.SEpisode(
                                id = "${entry.anilistId}-al-$number",
                                name = info.title ?: tx(R.string.ui_b_322, number),
                                episodeNumber = info.episodeNumber,
                                thumbnailUrl = info.thumbnailUrl,
                            )
                        } else {
                            com.ansu.anime.core.model.SEpisode(
                                id = entry.episodeId,
                                name = entry.episodeName,
                                episodeNumber = entry.episodeNumber,
                            )
                        }
                        container.selectionHolder.selectAnime(
                            SAnime(
                                id = entry.anilistId.toString(),
                                title = entry.title,
                                posterUrl = entry.posterUrl,
                                bannerUrl = entry.bannerUrl,
                                anilistId = entry.anilistId,
                                origin = com.ansu.anime.core.model.MediaOrigin.Extension(
                                    sourceId = entry.originExtensionSourceId ?: 1L,
                                    urlPath = entry.anilistId.toString(),
                                ),
                            ),
                        )
                        container.selectionHolder.selectEpisode(episode)
                        navController.navigate(Dest.SOURCES)
                    },
                    onRemove = { entry -> viewModel.removeContinueWatching(entry.anilistId) },
                    onFinished = { actionTarget = null },
                )
            }
        }
    }
}

/**
 * One endless catalogue row: header, a placeholder until the first page arrives, then
 * a [PagedPosterRow] that keeps fetching a page (ten titles, fifteen in Tablet mode) at a time as it is scrolled.
 * Hidden entirely if the feed loaded but had nothing in it.
 */
@Composable
private fun FeedShelf(
    row: FeedState,
    onLoadMore: () -> Unit,
    onClick: (SAnime) -> Unit,
    onSeeAll: () -> Unit,
) {
    // Runs when the row first composes (i.e. scrolls into view) and again if it
    // leaves and re-enters composition after a failed first load.
    LaunchedEffect(row.feed) { if (!row.hasLoaded) onLoadMore() }

    if (row.hasLoaded && row.items.isEmpty()) return

    Column {
        ShelfHeader(row.feed.title, onSeeAll = onSeeAll)
        if (row.items.isEmpty()) {
            if (row.loadFailed) {
                com.ansu.anime.ui.components.ErrorGlassCard(
                    title = tx(R.string.ui_b_401),
                    message = tx(R.string.ui_b_397),
                    onRetry = onLoadMore,
                    compact = true,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = com.ansu.anime.ui.components.tabletDp(20.dp, 32.dp)),
                    horizontalArrangement = Arrangement.spacedBy(com.ansu.anime.ui.components.tabletDp(12.dp, com.ansu.anime.ui.components.TabletPosterGap)),
                ) {
                    repeat(if (com.ansu.anime.ui.components.LocalTabletMode.current) com.ansu.anime.ui.components.tabletPostersPerRow() else 3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(com.ansu.anime.ui.components.posterRatio())
                                .clip(RoundedCornerShape(12.dp))
                                .background(AnsuColors.BackgroundElevated)
                                .shimmer(),
                        )
                    }
                }
            }
        } else {
            PagedPosterRow(
                items = row.items,
                hasMore = row.hasNextPage,
                isLoadingMore = row.isLoading,
                loadFailed = row.loadFailed,
                onLoadMore = onLoadMore,
                onClick = onClick,
            )
        }
    }
}
