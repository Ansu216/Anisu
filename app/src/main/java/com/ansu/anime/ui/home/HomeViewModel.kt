package com.ansu.anime.ui.home

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.data.repository.ListStatus
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ansu.anime.anilist.AniListFeed
import com.ansu.anime.anilist.AniListNewRelease
import com.ansu.anime.anilist.AniListRepository
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.data.db.ContinueWatchingEntity
import com.ansu.anime.ui.components.isFinished
import com.ansu.anime.ui.components.PHONE_FEED_PAGE_SIZE
import com.ansu.anime.ui.components.TABLET_FEED_PAGE_SIZE
import com.ansu.anime.data.prefs.TitleLanguage
import com.ansu.anime.data.repository.ContinueWatchingRepository
import com.ansu.anime.data.repository.LocalListRepository
import com.ansu.anime.data.repository.toSAnime
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * How many rows one prefetch request carries. A request's weight is rows x titles per page, so Tablet mode (15 titles
 * a page) carries fewer rows per request than a phone (10): 3 x 15 = 45 titles against 4 x 10 = 40, which keeps every
 * request about as heavy as it always was and well clear of a timeout.
 */
private const val PREFETCH_CHUNK = 8
/** Rows per request when a bigger combined request fails. */
private const val SAFE_CHUNK = 4
private const val TABLET_PREFETCH_CHUNK = 3

/** Paging state of one endless catalogue row. */
data class FeedState(
    val feed: AniListFeed,
    /** Titles per page this row was loaded with; a page request must use the same size to continue where the last one ended. */
    val pageSize: Int = PHONE_FEED_PAGE_SIZE,
    val items: List<SAnime> = emptyList(),
    val nextPage: Int = 1,
    val hasNextPage: Boolean = true,
    val isLoading: Boolean = false,
    /** True once at least one page came back successfully. */
    val hasLoaded: Boolean = false,
    /** The last page request failed; cleared when a retry starts. */
    val loadFailed: Boolean = false,
)

/** One "Your Next Watch" card: a title worth watching, and the show of the user's it was suggested by. */
data class WatchPick(val anime: SAnime, val becauseOf: String)

/** What the picks are built from: the shows to draw on, the ones to leave out, and the genres watched. */
private data class Taste(val seeds: List<PickSeed>, val excluded: Set<Int>, val genreCounts: Map<String, Int>, val finished: List<PickSeed>)

data class HomeUiState(
    val isLoading: Boolean = true,
    val continueWatching: List<ContinueWatchingEntity> = emptyList(),
    /** For Continue Watching entries whose episode is (almost) over: the next episode, or when it airs. Keyed by AniList id. */
    val nextInfo: Map<Int, com.ansu.anime.ui.components.ResumeCardInfo> = emptyMap(),
    val feeds: List<FeedState> = AniListFeed.entries.map { FeedState(it) },
    /** Recommendations built from what the user watches; empty until there is something to base them on. */
    val picks: List<WatchPick> = emptyList(),
    /** Series that premiered recently, today's first, at most seven; the caption says when ("Released today"). */
    val newAnime: List<WatchPick> = emptyList(),
    /** Movies that premiered recently, ordered the same way. */
    val newMovies: List<WatchPick> = emptyList(),
    val error: String? = null,
) {
    fun feed(feed: AniListFeed): FeedState = feeds.first { it.feed == feed }
}

private fun HomeUiState.withFeed(feed: AniListFeed, change: (FeedState) -> FeedState): HomeUiState =
    copy(feeds = feeds.map { if (it.feed == feed) change(it) else it })

class HomeViewModel(
    private val continueWatchingRepository: ContinueWatchingRepository,
    private val aniListRepository: AniListRepository,
    titleLanguage: StateFlow<TitleLanguage>,
    private val localListRepository: LocalListRepository,
    private val episodeMetadataRepository: com.ansu.anime.data.repository.EpisodeMetadataRepository? = null,
    /** Tablet mode (Appearance): rows load 15 titles per page instead of 10. */
    private val tabletMode: StateFlow<Boolean> = MutableStateFlow(false),
) : ViewModel() {

    /** Titles per page for a row that has not loaded yet: 15 in Tablet mode, 10 otherwise. */
    private val feedPageSize: Int get() = if (tabletMode.value) TABLET_FEED_PAGE_SIZE else PHONE_FEED_PAGE_SIZE

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _favouriteIds = MutableStateFlow<Set<Int>>(emptySet())

    /** AniList ids of the titles the user has hearted (AniList's favourites when signed in, the device's otherwise); drives the hero banner's heart. */
    val favouriteIds: StateFlow<Set<Int>> = _favouriteIds

    private val _savedIds = MutableStateFlow<Set<Int>>(emptySet())

    /** AniList ids of the titles saved to the Planning list (AniList's when signed in, the device's otherwise); drives the tablet banner's save button. */
    val savedIds: StateFlow<Set<Int>> = _savedIds

    init {
        continueWatchingRepository.entries
            .onEach { list ->
                _uiState.update { it.copy(continueWatching = list) }
                refreshNextInfo(list)
            }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            // Re-read whenever the account changes or a heart is toggled on the device.
            combine(aniListRepository.isLoggedIn, localListRepository.favourites) { loggedIn, local -> loggedIn to local }
                // Signed in, the hearts are AniList's: a change in the device's own list says nothing new, so it
                // must not ask AniList for every favourite again.
                .distinctUntilChanged { old, new -> old.first && new.first }
                .collectLatest { (loggedIn, local) ->
                    _favouriteIds.value =
                        if (loggedIn) aniListRepository.getLikedIds() else local.map { it.id }.toSet()
                }
        }
        viewModelScope.launch {
            // Same idea as the hearts above: AniList's Planning list when signed in, the device's own otherwise.
            combine(aniListRepository.isLoggedIn, localListRepository.withStatus(com.ansu.anime.data.repository.ListStatus.PLANNING)) { loggedIn, local -> loggedIn to local }
                .distinctUntilChanged { old, new -> old.first && new.first }
                .collectLatest { (loggedIn, local) ->
                    _savedIds.value =
                        if (loggedIn) aniListRepository.getPlanning().map { it.mediaId }.toSet() else local.map { it.id }.toSet()
                }
        }
        viewModelScope.launch { observePicks() }
        refresh()
        // Titles are fetched in the chosen language, so a change in Settings reloads the rows.
        titleLanguage.drop(1)
            .onEach { refresh() }
            .launchIn(viewModelScope)
        // Turning Tablet mode on or off changes the page size, so the rows start over with the new size.
        tabletMode.drop(1)
            .onEach { refresh() }
            .launchIn(viewModelScope)
    }

    /**
     * Rebuilds the "Your Next Watch" picks whenever the set of shows the user watches changes: what is in
     * Continue Watching, plus their Watching and Completed lists (AniList's when signed in, the device's otherwise).
     * Progress ticks do not change the seed ids, so the picks are not rebuilt while an episode plays.
     */
    private suspend fun observePicks() {
        combine(
            // Progress is saved every second while an episode plays; only a change of shows should restart the picks.
            continueWatchingRepository.entries
                .map { list -> list.map { PickSeed(it.anilistId, it.title) } }
                .distinctUntilChanged(),
            aniListRepository.isLoggedIn,
            localListRepository.withStatus(ListStatus.CURRENT),
            localListRepository.withStatus(ListStatus.COMPLETED),
            combine(
                localListRepository.withStatus(ListStatus.PAUSED),
                localListRepository.withStatus(ListStatus.DROPPED),
            ) { paused, dropped -> paused + dropped },
        ) { history, loggedIn, localCurrent, localCompleted, localStopped ->
            val current = if (loggedIn) aniListRepository.getCurrentlyWatching().map { it.media.copy(id = it.mediaId) } else localCurrent
            val completed = if (loggedIn) aniListRepository.getCompleted().map { it.media.copy(id = it.mediaId) } else localCompleted
            val stopped = if (loggedIn) {
                (aniListRepository.getPaused() + aniListRepository.getDropped()).map { it.mediaId }
            } else {
                localStopped.map { it.id }
            }
            // The most recently watched show counts most; list entries fill in behind the history.
            val recent = history.filter { it.id !in stopped }.take(4)
                .mapIndexed { i, seed -> seed.copy(weight = 1.0 - 0.12 * i) }
            val fromLists = (current.take(4) + completed.take(4)).map { PickSeed(it.id, it.title, 0.6) }
            Taste(
                seeds = (recent + fromLists).distinctBy { it.id }.take(6),
                excluded = (history.map { it.id } + current.map { it.id } + completed.map { it.id } + stopped).toSet(),
                genreCounts = (current + completed).flatMap { it.genres }.groupingBy { it }.eachCount(),
                finished = completed.take(10).map { PickSeed(it.id, it.title) },
            )
        }
            .distinctUntilChanged()
            .collectLatest { taste -> _uiState.update { it.copy(picks = buildPicks(taste)) } }
    }

    private suspend fun buildPicks(taste: Taste): List<WatchPick> {
        if (taste.seeds.isEmpty()) return emptyList()
        val (byId, sequelsById) = aniListRepository.getPicksData(taste.seeds.map { it.id }, taste.finished.map { it.id })
        // Unwatched next seasons of finished shows lead the banner.
        val sequels = taste.finished
            .flatMap { seed -> sequelsById[seed.id].orEmpty().map { WatchPick(it.toSAnime(), seed.title) to it.id } }
            .filter { it.second !in taste.excluded }
            .distinctBy { it.second }
            .take(3)
        val similar = rankPicks(taste.seeds, byId, taste.excluded + sequels.map { it.second }, taste.genreCounts, limit = 8 - sequels.size)
        return sequels.map { it.first } + similar.map { WatchPick(it.media.toSAnime(), it.becauseOf) }
    }

    /** Hearts or un-hearts [anime]. The heart changes at once; a signed-in change that AniList refuses is put back. */
    fun toggleFavourite(anime: SAnime) {
        val id = anime.anilistId ?: return
        viewModelScope.launch {
            if (aniListRepository.isLoggedIn.value) {
                val before = _favouriteIds.value
                _favouriteIds.value = if (id in before) before - id else before + id
                if (!aniListRepository.toggleFavourite(id)) _favouriteIds.value = before
            } else {
                // The device's own list is observed above, so the heart follows the database.
                localListRepository.toggleFavourite(anime)
            }
        }
    }

    /** Saves [anime] to the Planning list, or takes it out again when it is already there. */
    fun toggleSaved(anime: SAnime) {
        val id = anime.anilistId ?: return
        viewModelScope.launch {
            val status = if (id in _savedIds.value) null else com.ansu.anime.data.repository.ListStatus.PLANNING
            if (aniListRepository.isLoggedIn.value) {
                val before = _savedIds.value
                _savedIds.value = if (status == null) before - id else before + id
                if (!aniListRepository.setListStatus(id, status)) _savedIds.value = before
            } else {
                // The device's own list is observed above, so the button follows the database.
                localListRepository.setStatus(anime, status)
            }
        }
    }

    /** Episode number each running/finished lookup was made for, so a card is resolved once per episode. */
    private val nextInfoJobs = HashMap<Int, Pair<Float, kotlinx.coroutines.Job>>()

    /**
     * Works out, for every show whose last episode has ~30 seconds or less left, what its card should show:
     * the next episode (name + thumbnail), the countdown to it, or nothing when the show is over.
     */
    private fun refreshNextInfo(list: List<ContinueWatchingEntity>) {
        val finished = list.filter { !it.isMovie && it.isFinished() }
        val ids = finished.map { it.anilistId }.toSet()
        _uiState.update { state ->
            val kept = state.nextInfo.filterKeys { it in ids }
            if (kept.size == state.nextInfo.size) state else state.copy(nextInfo = kept)
        }
        nextInfoJobs.keys.filter { it !in ids }.forEach { nextInfoJobs.remove(it)?.second?.cancel() }
        finished.forEach { entry ->
            val running = nextInfoJobs[entry.anilistId]
            if (running != null && running.first == entry.episodeNumber) return@forEach
            running?.second?.cancel()
            // Started only after it is registered, so a lookup that fails at once cannot unregister itself too early.
            val job = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) { resolveNextInfo(entry) }
            nextInfoJobs[entry.anilistId] = entry.episodeNumber to job
            job.start()
        }
    }

    private suspend fun resolveNextInfo(entry: ContinueWatchingEntity) {
        val nextNumber = kotlin.math.floor(entry.episodeNumber.toDouble()).toInt() + 1
        val airing = aniListRepository.getAiringInfo(entry.anilistId)
        if (airing == null) {
            // Offline or rate limited: leave the plain card and look again on the next change.
            nextInfoJobs.remove(entry.anilistId)
            return
        }
        val nextAiring = airing.nextEpisode
        val airAt = airing.nextAiringAt
        val info: com.ansu.anime.ui.components.ResumeCardInfo = when {
            // The episode after the one just watched has not aired: count down to it.
            nextAiring != null && airAt != null && nextNumber >= nextAiring ->
                com.ansu.anime.ui.components.ResumeCardInfo.Countdown(nextAiring.toFloat(), airAt * 1000)
            // The watched episode was the last one that will ever exist.
            airing.episodes != null && nextNumber > airing.episodes ->
                com.ansu.anime.ui.components.ResumeCardInfo.CaughtUp
            // Still airing but nothing scheduled (break / hiatus): nothing to show yet.
            nextAiring == null && (airing.status == "RELEASING" || airing.status == "HIATUS" || airing.status == "NOT_YET_RELEASED") ->
                com.ansu.anime.ui.components.ResumeCardInfo.CaughtUp
            else -> {
                val meta = runCatching { episodeMetadataRepository?.getEpisodeMeta(entry.anilistId) }.getOrNull()?.get(nextNumber)
                if (airing.episodes == null && meta == null) {
                    // No count and no metadata for the next number: do not invent an episode.
                    com.ansu.anime.ui.components.ResumeCardInfo.CaughtUp
                } else {
                    com.ansu.anime.ui.components.ResumeCardInfo.NextUp(nextNumber.toFloat(), meta?.title, meta?.thumbnailUrl)
                }
            }
        }
        _uiState.update { it.copy(nextInfo = it.nextInfo + (entry.anilistId to info)) }
    }

    fun removeContinueWatching(anilistId: Int) {
        viewModelScope.launch { continueWatchingRepository.remove(anilistId) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null, feeds = AniListFeed.entries.map { f -> FeedState(f) })
            }

            // Trending's first page and both "new releases" rows are one request each (not one per row);
            // every other row is then prefetched in a few combined requests instead of one per row.
            val releases = async { aniListRepository.getNewReleasesBoth() }
            val first = firstPages(listOf(AniListFeed.TRENDING_NOW))
            val (anime, movies) = releases.await()
            first.join()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    newAnime = anime.map { r -> r.toPick() },
                    newMovies = movies.map { r -> r.toPick() },
                )
            }
            // The rest in a few combined requests, one after the other; a request never carries more titles than a
            // phone's does, so a tablet's bigger pages cannot make one time out.
            val chunk = if (tabletMode.value) TABLET_PREFETCH_CHUNK else PREFETCH_CHUNK
            AniListFeed.entries.filter { it != AniListFeed.TRENDING_NOW }.chunked(chunk).forEach { firstPages(it).join() }
        }
    }

    /**
     * Loads the first page of [feeds] with one combined request and fills their rows. The rows read as loading
     * meanwhile, so a shelf scrolling into view does not start its own request; a row the batch did not return is
     * marked failed, which lets the shelf load it alone.
     */
    private fun firstPages(feeds: List<AniListFeed>): Job {
        val targets = feeds.filter { f -> _uiState.value.feed(f).let { !it.isLoading && !it.hasLoaded } }
        if (targets.isEmpty()) return viewModelScope.launch { }
        _uiState.update { state -> targets.fold(state) { acc, f -> acc.withFeed(f) { it.copy(isLoading = true, loadFailed = false) } } }
        return viewModelScope.launch {
            val size = feedPageSize
            val bigPages = size > PHONE_FEED_PAGE_SIZE
            // A tablet's bigger page is tried first and quietly: if it fails (a slow connection, a timeout) the rows
            // it missed are asked again with the phone's lighter 10-title page, so the person sees rows, not errors.
            val heavy = bigPages || targets.size > SAFE_CHUNK
            var pages = aniListRepository.getFeedFirstPages(targets, size, quiet = heavy)
            val retried = if (heavy) targets.filter { it !in pages } else emptyList()
            retried.chunked(SAFE_CHUNK).forEach {
                pages = pages + aniListRepository.getFeedFirstPages(it, PHONE_FEED_PAGE_SIZE)
            }
            _uiState.update { state ->
                targets.fold(state) { acc, f ->
                    val result = pages[f]
                    acc.withFeed(f) { row ->
                        if (result == null) {
                            row.copy(isLoading = false, loadFailed = true)
                        } else {
                            row.copy(
                                pageSize = if (f in retried) PHONE_FEED_PAGE_SIZE else size,
                                items = result.media.map { it.toSAnime() }.distinctBy { it.id },
                                nextPage = 2,
                                hasNextPage = result.hasNextPage,
                                isLoading = false,
                                hasLoaded = true,
                                loadFailed = false,
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Fetches the next page (10 titles, 15 in Tablet mode) of [feed] — the first page if nothing
     * is loaded yet. A no-op while a request for that row is in flight or once the
     * row is exhausted. Returns the loading job, or null if nothing was started.
     */
    fun loadMore(feed: AniListFeed): Job? {
        var started = false
        _uiState.update { state ->
            started = false
            val row = state.feed(feed)
            if (row.isLoading || !row.hasNextPage) {
                state
            } else {
                started = true
                state.withFeed(feed) { it.copy(isLoading = true, loadFailed = false) }
            }
        }
        if (!started) return null

        val current = _uiState.value.feed(feed)
        val page = current.nextPage
        // A row keeps the page size it started with, so page 2 begins exactly where page 1 ended.
        val size = if (current.hasLoaded) current.pageSize else feedPageSize
        return viewModelScope.launch {
            val result = aniListRepository.getFeedPage(feed, page, size)
            _uiState.update { state ->
                state.withFeed(feed) { row ->
                    if (result == null) {
                        row.copy(isLoading = false, loadFailed = true)
                    } else {
                        row.copy(
                            // AniList's ordering can shift between requests, so drop repeats.
                            items = (row.items + result.media.map { it.toSAnime() }).distinctBy { it.id },
                            nextPage = row.nextPage + 1,
                            hasNextPage = result.hasNextPage,
                            isLoading = false,
                            hasLoaded = true,
                            loadFailed = false,
                        )
                    }
                }
            }
        }
    }
}

/** A recent premiere as a banner card; the caption says how long ago it came out. */
private fun AniListNewRelease.toPick(): WatchPick {
    val days = java.time.temporal.ChronoUnit.DAYS.between(releasedOn, LocalDate.now()).coerceAtLeast(0)
    val caption = when (days) {
        0L -> tx(R.string.ui_b_402)
        1L -> tx(R.string.ui_b_403)
        else -> tx(R.string.ui_b_404, days)
    }
    return WatchPick(media.toSAnime(), caption)
}
