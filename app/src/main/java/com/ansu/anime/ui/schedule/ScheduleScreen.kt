package com.ansu.anime.ui.schedule

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import com.ansu.anime.ui.components.ListSkeleton
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import com.ansu.anime.ui.components.BackdropState
import com.ansu.anime.ui.components.LocalNavBarBackdropBlur
import com.ansu.anime.ui.components.LocalNavBarFrostiness
import com.ansu.anime.ui.components.LocalNavBarRoundness
import com.ansu.anime.ui.components.backdropBlurSupported
import com.ansu.anime.ui.components.frostedBackdrop
import com.ansu.anime.ui.components.navBarShape
import com.ansu.anime.ui.components.pillCornerRadius
import com.ansu.anime.ui.components.navBarTintAlpha
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.components.AppBottomBarReserve
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.FrostedGlassCard
import com.ansu.anime.ui.components.HeavyGlassCard
import com.ansu.anime.ui.components.posterTransitionOrigin
import com.ansu.anime.ui.theme.AnsuColors
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private enum class ScheduleTab { SCHEDULE, NEWS }

/**
 * Schedule + News, sharing one screen: the pill toggle at the bottom switches
 * between AniList's real airing schedule (the next seven days, grouped by date) and the news feed.
 */
@Composable
fun ScheduleScreen(
    container: AppContainer,
    navController: NavHostController,
    backdrop: BackdropState,
    onEntrySelected: (ScheduleEntry) -> Unit = {},
    /** Tablet mode: this is the rail's own News tab, so it shows only the news (Schedule is a separate tab there). */
    newsOnly: Boolean = false,
) {
    val viewModel: ScheduleViewModel = viewModel(
        factory = viewModelFactory { initializer { ScheduleViewModel(container.aniListRepository, container.newsRepository, container.appearancePrefs.titleLanguage) } },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Tablet mode splits Schedule and News into separate rail tabs, so the pill switch below is not needed there.
    val separateTabs = com.ansu.anime.ui.components.LocalTabletMode.current
    var tab by remember(separateTabs) {
        mutableStateOf(if (separateTabs && !newsOnly) ScheduleTab.SCHEDULE else ScheduleTab.NEWS)
    }
    // Opening the tab (again) fetches news that has gone stale; a recent copy is shown as it is.
    LaunchedEffect(Unit) { viewModel.refreshNews() }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    // The article being read in the in-app reader; saved so a rotation keeps it open.
    var openArticleUrl by rememberSaveable { mutableStateOf<String?>(null) }
    openArticleUrl?.let { NewsReader(url = it, onClose = { openArticleUrl = null }) }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        bottomBar = { AppBottomBarReserve() },
    ) { padding ->
        val barInset = padding.calculateBottomPadding()
        // The floating toggle is a sibling of the content it blurs, never inside it.
        Box(modifier = Modifier.fillMaxSize()) {
            // The title scrolls away with the list (it is the list's first item), so the whole screen is for reading.
            // The list runs up under the status bar, which blurs and fades what passes beneath it.
            val title = if (tab == ScheduleTab.NEWS) tx(R.string.ui_b_552) else tx(R.string.ui_b_553)
            val topInset = padding.calculateTopPadding()
            Box(modifier = Modifier.fillMaxSize().backdropSource(backdrop)) {
                if (state.isLoading) {
                    Column(modifier = Modifier.fillMaxSize().padding(top = topInset)) {
                        ScreenTitle(title)
                        ListSkeleton(rows = 7)
                    }
                } else {
                    when (tab) {
                        ScheduleTab.NEWS -> NewsList(
                            title = title,
                            articles = state.news,
                            loading = state.newsLoading,
                            topInset = topInset,
                            bottomInset = barInset,
                            onOpen = { openArticleUrl = it },
                        )
                        ScheduleTab.SCHEDULE -> ScheduleList(
                            title = title,
                            entries = state.schedule,
                            selectedDate = selectedDate,
                            onSelectDate = { selectedDate = it },
                            onClick = onEntrySelected,
                            topInset = topInset,
                            bottomInset = barInset,
                        )
                    }
                }
            }
            com.ansu.anime.ui.components.StatusBarBlurFade(backdrop = backdrop, modifier = Modifier.align(Alignment.TopCenter))

            if (!separateTabs) {
                SubTabToggle(
                    selected = tab,
                    onSelect = { tab = it },
                    backdrop = backdrop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = barInset + 16.dp),
                )
            }
        }
    }
}

/**
 * The floating Schedule / News switch. It shares the bottom navigation bar's look and settings: the same
 * roundness, frostiness and live backdrop blur, a glass indicator that slides (stretching a little as it
 * travels) with the same accent glow, and the same swell while a finger is held on it.
 */
@Composable
private fun SubTabToggle(
    selected: ScheduleTab,
    onSelect: (ScheduleTab) -> Unit,
    backdrop: BackdropState,
    modifier: Modifier = Modifier,
) {
    val roundness = LocalNavBarRoundness.current
    val frostiness = LocalNavBarFrostiness.current
    val backdropBlur = LocalNavBarBackdropBlur.current
    val shape = navBarShape(roundness)
    val blurActive = backdropBlur && backdropBlurSupported
    val tintAlpha = navBarTintAlpha(frostiness) * (if (blurActive) 0.6f else 1f)

    val scheduleSource = remember { MutableInteractionSource() }
    val newsSource = remember { MutableInteractionSource() }
    val held = scheduleSource.collectIsPressedAsState().value || newsSource.collectIsPressedAsState().value
    val holdAmount by animateFloatAsState(
        targetValue = if (held) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "scheduleToggleHold",
    )
    // 0 = Schedule, 1 = News; the spring overshoots a touch, like the nav pill.
    val position by animateFloatAsState(
        targetValue = if (selected == ScheduleTab.SCHEDULE) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "scheduleTogglePosition",
    )

    val barWidth = 210.dp
    val barHeight = 46.dp
    val inset = 4.dp
    val slotWidth = (barWidth - inset * 2) / 2
    val slotHeight = barHeight - inset * 2
    val slotPx = with(LocalDensity.current) { slotWidth.toPx() }

    // Slides down and back up with the navigation bar (same amount, same moment), instead of staying put.
    val navHide = com.ansu.anime.ui.components.LocalNavBarHide.current
    val hideDistancePx = with(LocalDensity.current) { com.ansu.anime.ui.components.NavBarHideDistance.toPx() }
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = 1f + 0.04f * holdAmount
            scaleY = 1f + 0.06f * holdAmount
            translationY = (navHide?.value ?: 0f) * hideDistancePx
        },
    ) {
        // Like the nav bar, once the live backdrop blur is on the card must not also paint the animated-background
        // glass: that is drawn over the blur and hid it.
        FrostedGlassCard(
            modifier = Modifier
                .width(barWidth)
                .height(barHeight)
                .frostedBackdrop(backdrop, backdropBlur, shape),
            shape = shape,
            tintAlpha = tintAlpha,
            sampleBackground = !blurActive,
        ) {}
        Box(modifier = Modifier.padding(inset)) {
            // The glass indicator: accent gradient, white sheen and a hairline edge, as on the nav bar's pill.
            Box(
                modifier = Modifier
                    .offset { IntOffset((position * slotPx).roundToInt(), 0) }
                    .size(width = slotWidth, height = slotHeight)
                    .drawBehind {
                        val travel = (4f * position * (1f - position)).coerceIn(0f, 1f)
                        val extraW = 14.dp.toPx() * travel + 20.dp.toPx() * holdAmount
                        val extraH = 14.dp.toPx() * holdAmount + 6.dp.toPx() * travel
                        val w = size.width + extraW
                        val h = size.height + extraH
                        val topLeft = Offset(-extraW / 2f, -extraH / 2f)
                        val glow = (holdAmount + travel).coerceAtMost(1.2f)
                        val radius = pillCornerRadius(w, h, roundness, 1.dp.toPx())
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    AnsuColors.Accent.copy(alpha = (0.16f + 0.14f * glow).coerceAtMost(0.5f)),
                                    AnsuColors.Accent.copy(alpha = (0.10f + 0.08f * glow).coerceAtMost(0.4f)),
                                ),
                            ),
                            topLeft = topLeft,
                            size = Size(w, h),
                            cornerRadius = radius,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = (0.12f * glow).coerceAtMost(0.2f)),
                            topLeft = topLeft,
                            size = Size(w, h),
                            cornerRadius = radius,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = (0.10f + 0.22f * glow).coerceAtMost(0.34f)),
                            topLeft = topLeft,
                            size = Size(w, h),
                            cornerRadius = radius,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    },
            )
            Row(modifier = Modifier.size(width = slotWidth * 2, height = slotHeight)) {
                ToggleSegment(
                    text = tx(R.string.ui_b_553),
                    isSelected = selected == ScheduleTab.SCHEDULE,
                    onClick = { onSelect(ScheduleTab.SCHEDULE) },
                    interactionSource = scheduleSource,
                    modifier = Modifier.weight(1f),
                )
                ToggleSegment(
                    text = "News",
                    isSelected = selected == ScheduleTab.NEWS,
                    onClick = { onSelect(ScheduleTab.NEWS) },
                    interactionSource = newsSource,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ToggleSegment(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(interactionSource = interactionSource, indication = null) {
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (isSelected) AnsuColors.TextPrimary else AnsuColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

/** The big heading at the top of the Schedule and News pages. */
@Composable
private fun ScreenTitle(text: String) {
    Text(
        text = text,
        color = AnsuColors.TextPrimary,
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun NewsList(title: String, articles: List<NewsArticle>, loading: Boolean, topInset: Dp, bottomInset: Dp, onOpen: (String) -> Unit) {
    if (articles.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(top = topInset)) {
            ScreenTitle(title)
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (loading) {
                    ListSkeleton(Modifier.align(Alignment.TopCenter), rows = 6)
                } else {
                    EmptyState(text = tx(R.string.ui_b_554))
                }
            }
        }
        return
    }
    val columns = if (com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()) 2 else 1
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topInset, bottom = bottomInset + 72.dp),
    ) {
        item(key = "title", contentType = "title") { ScreenTitle(title) }
        items(articles.chunked(columns), key = { it.first().id }, contentType = { "article" }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { article -> Box(Modifier.weight(1f)) { NewsCard(article = article, onOpen = onOpen) } }
                repeat(columns - pair.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun NewsCard(article: NewsArticle, onOpen: (String) -> Unit) {
    HeavyGlassCard(
        modifier = Modifier.fillMaxWidth().then(
            if (article.url != null) {
                Modifier.clickable { onOpen(article.url) }
            } else {
                Modifier
            },
        ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = article.title,
                color = AnsuColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (article.snippet.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = article.snippet,
                    color = AnsuColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = article.category,
                    color = AnsuColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = article.dateDisplay,
                    color = AnsuColors.TextTertiary,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ScheduleList(
    title: String,
    entries: List<ScheduleEntry>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onClick: (ScheduleEntry) -> Unit,
    topInset: Dp,
    bottomInset: Dp,
) {
    val dayEntries = remember(entries, selectedDate) { entries.filter { it.date == selectedDate } }
    val columns = if (com.ansu.anime.ui.components.LocalTabletMode.current && !com.ansu.anime.ui.components.isTabletPortrait()) 2 else 1
    // The title and the day pills are the first items, so they scroll away with the episodes instead of
    // keeping a third of the screen for themselves.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topInset, bottom = bottomInset + 72.dp),
    ) {
        item(key = "title", contentType = "title") { ScreenTitle(title) }
        item(key = "days", contentType = "days") { DayPillBar(selectedDate = selectedDate, onSelectDate = onSelectDate) }
        if (dayEntries.isEmpty()) {
            item(key = "empty", contentType = "empty") {
                Box(modifier = Modifier.fillMaxWidth().height(240.dp)) {
                    EmptyState(text = "Nothing airing on ${selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())}.")
                }
            }
        } else {
            items(dayEntries.chunked(columns), key = { "${it.first().animeId}-${it.first().episodeNumber}" }, contentType = { "episode" }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { entry -> Box(Modifier.weight(1f)) { ScheduleCard(entry = entry, onClick = { onClick(entry) }) } }
                    repeat(columns - pair.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** One rounded pill holding the next [SCHEDULE_DAYS] days (weekday over day-of-month); scrolls sideways and centres today's selection. */
@Composable
private fun DayPillBar(selectedDate: LocalDate, onSelectDate: (LocalDate) -> Unit) {
    val today = remember { LocalDate.now() }
    val days = remember(today) { List(SCHEDULE_DAYS) { today.plusDays(it.toLong()) } }
    val listState = rememberLazyListState()
    val pillShape = RoundedCornerShape(28.dp)

    LaunchedEffect(selectedDate) {
        val index = days.indexOf(selectedDate)
        if (index >= 0) listState.animateScrollToItem((index - 1).coerceAtLeast(0))
    }

    Box(
        modifier = Modifier
            // In Tablet mode the pill is only as wide as its days.
            .then(if (com.ansu.anime.ui.components.LocalTabletMode.current) Modifier else Modifier.fillMaxWidth())
            .padding(horizontal = com.ansu.anime.ui.components.tabletDp(16.dp, 20.dp), vertical = 12.dp)
            .clip(pillShape)
            .background(AnsuColors.BackgroundElevated)
            .border(1.dp, AnsuColors.StrokeGlass, pillShape),
    ) {
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(days, key = { it.toEpochDay() }) { date ->
                val isSelected = date == selectedDate
                val bg by animateColorAsState(if (isSelected) AnsuColors.Accent else Color.Transparent, tween(200), label = "dayBg")
                val dayColor by animateColorAsState(if (isSelected) AnsuColors.OnAccent else AnsuColors.TextTertiary, tween(200), label = "dayText")
                val dateColor by animateColorAsState(if (isSelected) AnsuColors.OnAccent else AnsuColors.TextPrimary, tween(200), label = "dateText")
                Column(
                    modifier = Modifier
                        .width(62.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(bg)
                        .clickable { onSelectDate(date) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                        color = dayColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = dateColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleCard(entry: ScheduleEntry, onClick: () -> Unit) {
    HeavyGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(com.ansu.anime.ui.components.tabletDp(56.dp, 80.dp))
                    .posterTransitionOrigin(entry.imageUrl, 10.dp)
                    .clip(RoundedCornerShape(10.dp)),
            ) {
                if (entry.imageUrl != null) {
                    AsyncImage(
                        model = entry.imageUrl,
                        contentDescription = entry.animeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(AnsuColors.BackgroundElevated))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.animeTitle,
                    color = AnsuColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = com.ansu.anime.ui.components.decodingNumbers(tx(R.string.ui_b_556, entry.episodeNumber)),
                    color = AnsuColors.TextTertiary,
                    fontSize = 12.sp,
                )
            }
            Text(
                text = entry.airTimeLabel,
                color = AnsuColors.Accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, color = AnsuColors.TextTertiary, fontSize = 14.sp)
    }
}
