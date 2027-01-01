package com.ansu.anime.ui.extensions

import com.ansu.anime.core.util.tx
import com.ansu.anime.R
import androidx.compose.runtime.mutableIntStateOf
import com.ansu.anime.ui.components.BlurFadeHeader
import com.ansu.anime.ui.components.BouncyIconButton
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.collectAsState
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import androidx.navigation.NavHostController
import com.ansu.anime.di.AppContainer
import com.ansu.anime.extension.ExtensionRepoEntry
import com.ansu.anime.extension.JsonUrlResult
import com.ansu.anime.core.util.ContentFilter
import com.ansu.anime.extension.SiteStatus
import com.ansu.anime.extension.isAdult
import com.ansu.anime.extension.SourceTestResult
import com.ansu.anime.extension.TestTarget
import com.ansu.anime.extension.aniyomi.AniyomiSourceAdapter
import com.ansu.anime.ui.components.GlassDropdownMenu
import com.ansu.anime.ui.components.backdropBlurSupported
import com.ansu.anime.ui.components.backdropSource
import com.ansu.anime.ui.components.frostedBackdrop
import com.ansu.anime.ui.components.rememberBackdropState
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Extensions: a frosted Available / Installed bar floats at the bottom with a circle beside it. The circle
 * adds a repo (a card rises from under the screen), or, on Installed when something is outdated, updates
 * sources. Installed rows have a Test button, and holding one floats it over a live blur with Configuration,
 * Enable / Disable and Delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionsScreen(container: AppContainer, navController: NavHostController) {
    val manager = container.extensionManager
    val repo = container.extensionRepo
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val packageManager = context.packageManager
    val density = LocalDensity.current

    val extensions by manager.extensions.collectAsStateWithLifecycle()
    val disabledIds by manager.disabledSourceIds.collectAsStateWithLifecycle()
    val showNsfw by manager.showNsfw.collectAsStateWithLifecycle()
    var menuOpen by remember { mutableStateOf(false) }

    val backdrop = rememberBackdropState()
    var tab by rememberSaveable { mutableStateOf(ExtensionsTab.Available) }
    var sheet by remember { mutableStateOf<ExtensionSheet?>(null) }
    var shownSheet by remember { mutableStateOf<ExtensionSheet?>(null) }
    val sheetProgress = remember { Animatable(0f) }

    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    // Languages picked in the filter row; none means every language. Kept between visits.
    val filterContext = androidx.compose.ui.platform.LocalContext.current
    val filterPrefs = remember { filterContext.getSharedPreferences("extension_filters", android.content.Context.MODE_PRIVATE) }
    var pickedLangs by remember { mutableStateOf(filterPrefs.getStringSet("languages", emptySet()).orEmpty().toSet()) }
    fun pickLangs(langs: Set<String>) {
        pickedLangs = langs
        filterPrefs.edit().putStringSet("languages", langs).apply()
    }

    var jsonUrl by remember { mutableStateOf("") }
    var isAdding by remember { mutableStateOf(false) }
    var addMessage by remember { mutableStateOf<String?>(null) }
    var addFailed by remember { mutableStateOf(false) }

    var repoUrls by remember { mutableStateOf(repo.savedRepoUrls()) }
    var repoNames by remember { mutableStateOf(repo.savedRepoNames()) }
    var disabledRepos by remember { mutableStateOf(repo.disabledRepoUrls()) }
    var availableByRepo by remember { mutableStateOf<Map<String, List<ExtensionRepoEntry>>>(emptyMap()) }
    var installError by remember { mutableStateOf<String?>(null) }
    var installingPkgs by remember { mutableStateOf<Set<String>>(emptySet()) }

    var testingKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var results by remember { mutableStateOf<Map<String, SourceTestResult>>(emptyMap()) }
    // Live: what a quick look at each source's website found, and the step each running test is on.
    val siteStatus = remember { mutableStateMapOf<String, SiteStatus>() }
    val testProgress = remember { mutableStateMapOf<String, String>() }
    // Pull to refresh on Installed: rescans the packages, then every site is looked at again.
    var refreshing by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var actionTarget by remember { mutableStateOf<ExtensionActionTarget?>(null) }
    var settingsFor by remember { mutableStateOf<AniyomiSourceAdapter?>(null) }

    // Re-read every saved repo, so the Available list survives a restart. An index is fetched once and kept
    // while its repo is only switched off, so flipping the switch back is instant.
    LaunchedEffect(repoUrls) {
        val loaded = availableByRepo.filterKeys { it in repoUrls }.toMutableMap()
        for (url in repoUrls) {
            if (url in loaded) continue
            val parsed = repo.resolve(url).getOrNull()
            if (parsed is JsonUrlResult.Repo) {
                loaded[parsed.indexUrl] = parsed.entries
                parsed.name?.let { repo.saveRepoName(parsed.indexUrl, it) }
            }
        }
        repoNames = repo.savedRepoNames()
        availableByRepo = loaded
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        scope.launch { withContext(Dispatchers.IO) { manager.reloadAll() } }
    }

    val available = availableByRepo
        .filterKeys { it !in disabledRepos }
        .flatMap { (indexUrl, entries) -> entries.map { AvailableExtension(indexUrl, it) } }
        .sortedByDescending { it.entry.code }
        .distinctBy { it.entry.pkg }
    // The checkbox only trims the Available tab; updates and installed state still see every entry.
    val listedAvailable = if (showNsfw) available else available.filter { !it.entry.isAdult() }
    val installedCodes = extensions.associate { it.packageName to it.versionCode }

    val extensionSources = extensions.flatMap { it.sources }
    val builtInSources = manager.allSourcesIncludingDisabled().filter { built -> extensionSources.none { it.id == built.id } }

    val updates = extensions.mapNotNull { ext ->
        val newer = available.firstOrNull { it.entry.pkg == ext.packageName && it.entry.code > ext.versionCode } ?: return@mapNotNull null
        UpdateItem(
            packageName = ext.packageName,
            name = ext.displayName,
            icon = ext.icon ?: runCatching { packageManager.getApplicationIcon(ext.packageName) }.getOrNull(),
            fromVersion = ext.versionName,
            available = newer,
        )
    }
    val updatePkgs = updates.map { it.packageName }.toSet()

    // Two installed packages can expose a source with the same id (the same name and language from two repos), and a
    // package can even list one twice. A LazyColumn throws "Key was already used" the moment both rows are composed,
    // which is when the list is scrolled far enough, so every row key is made unique here. The first row keeps the
    // plain key; later ones get a "#2", "#3"... suffix. The order is stable, so a row keeps its key between redraws.
    val usedRowKeys = HashSet<String>()
    fun uniqueRowKey(base: String): String {
        var candidate = base
        var n = 2
        while (!usedRowKeys.add(candidate)) candidate = "$base#${n++}"
        return candidate
    }

    val installedRows = buildList {
        builtInSources.forEach { s ->
            add(
                InstalledSource(
                    key = uniqueRowKey("src:${s.id}"), title = s.name, lang = s.lang, versionName = null, icon = null, source = s,
                    packageName = null, sourcesInPackage = 1, enabled = s.id !in disabledIds, hasUpdate = false,
                    error = null, settings = null,
                ),
            )
        }
        extensions.forEach { ext ->
            val icon = ext.icon ?: runCatching { packageManager.getApplicationIcon(ext.packageName) }.getOrNull()
            val extAdult = ext.isNsfw || ContentFilter.isAdultName(ext.packageName) || ContentFilter.isAdultName(ext.displayName)
            if (ext.sources.isEmpty()) {
                add(
                    InstalledSource(
                        key = uniqueRowKey("ext:${ext.packageName}"), title = ext.displayName, lang = "", versionName = ext.versionName,
                        icon = icon, source = null, packageName = ext.packageName, sourcesInPackage = 0, enabled = true,
                        hasUpdate = ext.packageName in updatePkgs, error = ext.loadError ?: tx(R.string.ui_b_381), settings = null, adult = extAdult,
                    ),
                )
            } else {
                ext.sources.forEach { s ->
                    add(
                        InstalledSource(
                            key = uniqueRowKey("src:${ext.packageName}:${s.id}"), title = s.name, lang = s.lang, versionName = ext.versionName, icon = icon,
                            source = s, packageName = ext.packageName, sourcesInPackage = ext.sources.size,
                            enabled = s.id !in disabledIds, hasUpdate = ext.packageName in updatePkgs, error = null,
                            settings = (s as? AniyomiSourceAdapter)?.takeIf { it.hasSettings },
                            pluginSettings = (s as? com.ansu.anime.extension.cloudstream.CloudStreamSourceAdapter)?.openSettings,
                            adult = extAdult || ContentFilter.isAdultName(s.name),
                        ),
                    )
                }
            }
        }
    }

    // A quick look at every installed source's website when the list opens, filling in as each answers, so a dead or
    // blocked one shows before anyone tries to stream from it.
    val siteCheckKeys = installedRows.filter { it.source != null }.map { it.key }
    // Solving a captcha makes every site look again, so a solved source loses its Verify button.
    val captchasSolved by eu.kanade.tachiyomi.network.interceptor.CaptchaCoordinator.solved.collectAsState()
    LaunchedEffect(siteCheckKeys, captchasSolved, refreshTick) {
        val gate = Semaphore(4)
        coroutineScope {
            installedRows.forEach { row ->
                val source = row.source ?: return@forEach
                launch {
                    gate.withPermit {
                        val url = runCatching { source.baseUrl }.getOrDefault("")
                        container.sourceTester.checkSite(url)?.let { status ->
                            siteStatus[row.key] = status
                            // Only sources that can use a solved captcha (Aniyomi-style) are flagged and announced.
                            if (source.canVerify) {
                                val host = url.toHttpUrlOrNull()?.host
                                if (host != null) {
                                    if (status is SiteStatus.NeedsVerification) container.captchaNotifier.notifyNeeded(row.title, host)
                                    else container.captchaNotifier.clear(host)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val q = query.trim()
    val searchedAvailable = if (q.isEmpty()) listedAvailable else listedAvailable.filter { item ->
        item.entry.name.contains(q, true) || item.entry.pkg.contains(q, true) || item.entry.lang.contains(q, true) ||
            item.entry.sources.any { it.name.contains(q, true) }
    }
    val searchedInstalled = if (q.isEmpty()) installedRows else installedRows.filter {
        it.title.contains(q, true) || it.lang.contains(q, true)
    }

    // The chips offer the languages present on the open tab. A pick that isn't on this tab is ignored there,
    // so switching tabs or removing a repo never leaves a list empty with no chip to turn off.
    val tabLangs = if (tab == ExtensionsTab.Available) {
        listedAvailable.map { languageKey(it.entry.lang) }
    } else {
        installedRows.filter { it.source != null }.map { languageKey(it.lang) }
    }.distinct().sortedBy { languageLabel(it) }
    val availableLangs = listedAvailable.mapTo(HashSet()) { languageKey(it.entry.lang) }
    val installedLangs = installedRows.filter { it.source != null }.mapTo(HashSet()) { languageKey(it.lang) }
    val onAvailable = pickedLangs.filterTo(HashSet()) { it in availableLangs }
    val onInstalled = pickedLangs.filterTo(HashSet()) { it in installedLangs }
    val shownAvailable = searchedAvailable.filter { onAvailable.isEmpty() || languageKey(it.entry.lang) in onAvailable }
    // Rows without a source are broken packages: they stay visible so they can still be removed.
    val shownInstalled = searchedInstalled.filter {
        it.source == null || onInstalled.isEmpty() || languageKey(it.lang) in onInstalled
    }

    // Download, then store inside Anisu: no Android installer, nothing lands on the phone.
    suspend fun installOne(item: AvailableExtension) {
        installingPkgs = installingPkgs + item.entry.pkg
        repo.downloadApk(item.indexUrl, item.entry)
            .mapCatching { apk -> withContext(Dispatchers.IO) { manager.installPrivate(apk).getOrThrow() } }
            .onFailure { installError = it.message ?: tx(R.string.ui_b_382) }
        installingPkgs = installingPkgs - item.entry.pkg
    }

    val action = when {
        sheet != null -> ExtensionsAction.Close
        tab == ExtensionsTab.Installed && updates.isNotEmpty() -> ExtensionsAction.Download
        else -> ExtensionsAction.Add
    }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    LaunchedEffect(sheet) {
        if (sheet == null) focusManager.clearFocus(force = true)
        if (sheet != null) {
            shownSheet = sheet
            sheetProgress.animateTo(1f, spring(dampingRatio = 1f, stiffness = 420f))
        } else {
            sheetProgress.animateTo(0f, tween(230, easing = androidx.compose.animation.core.CubicBezierEasing(0.3f, 0f, 0.6f, 1f)))
        }
    }
    // Nothing left to update: the card has done its job.
    LaunchedEffect(updates.isEmpty(), sheet) {
        if (sheet == ExtensionSheet.Update && updates.isEmpty()) sheet = null
    }
    val tvRemote = com.ansu.anime.ui.tv.rememberIsTv()
    BackHandler(enabled = sheet != null && actionTarget == null) { sheet = null }

    settingsFor?.let { adapter -> ExtensionSettingsSheet(source = adapter, onDismiss = { settingsFor = null }) }

    val barBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val availableState = rememberLazyListState()
    val installedState = rememberLazyListState()

    var headerPx by remember { mutableIntStateOf(0) }
    // The lists scroll up under the blurred header, so they start below it (minus most of its fade).
    val pullState = rememberPullToRefreshState()
    val topInset = (with(density) { headerPx.toDp() } - 20.dp).coerceAtLeast(0.dp)
    Box(modifier = Modifier.fillMaxSize()) {
        // ---------------- Content (what the bar and the cards blur) ----------------
        Column(
            modifier = Modifier
                .fillMaxSize()
                .backdropSource(backdrop),
        ) {
            val listPadding = PaddingValues(start = 16.dp, end = 16.dp, top = topInset + 10.dp, bottom = barBottom + ExtensionsBarHeight + 40.dp)
            Crossfade(targetState = tab, animationSpec = tween(220), modifier = Modifier.weight(1f), label = "extensionsTab") { current ->
                when (current) {
                    ExtensionsTab.Available -> LazyColumn(
                        state = availableState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = listPadding,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        installError?.let { message ->
                            item(key = "install-error") { Text(message, color = AnsuColors.Error, style = MaterialTheme.typography.bodySmall) }
                        }
                        if (shownAvailable.isEmpty()) {
                            item(key = "empty") {
                                Text(
                                    if (listedAvailable.isEmpty()) tx(R.string.ui_b_383) else tx(R.string.ui_b_384, q),
                                    color = AnsuColors.TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 24.dp),
                                )
                            }
                        }
                        items(shownAvailable, key = { it.entry.pkg }) { item ->
                            androidx.compose.foundation.layout.Column(Modifier.animateItem()) {
                                val installedCode = installedCodes[item.entry.pkg]
                                val isInstalled = installedCode != null
                                val hasUpdate = installedCode != null && item.entry.code > installedCode
                                ExtensionCard(
                                    icon = repo.iconUrl(item.indexUrl, item.entry),
                                    title = item.entry.name,
                                    subtitle = plainLine(item.entry.version.takeIf { it.isNotBlank() }?.let { "v$it" }, item.entry.lang, adult = item.entry.isAdult()),
                                    trailing = {
                                        OutlineAction(
                                            text = if (hasUpdate) tx(R.string.ui_b_219) else if (isInstalled) tx(R.string.ui_b_363) else tx(R.string.ui_b_385),
                                            enabled = !isInstalled || hasUpdate,
                                            loading = item.entry.pkg in installingPkgs,
                                            onClick = { scope.launch { installError = null; installOne(item) } },
                                        )
                                    },
                                )
                            }
                        }
                    }

                    ExtensionsTab.Installed -> PullToRefreshBox(
                        isRefreshing = refreshing,
                        onRefresh = {
                            scope.launch {
                                refreshing = true
                                withContext(Dispatchers.IO) { runCatching { manager.reloadAll() } }
                                siteStatus.clear()
                                refreshTick++
                                refreshing = false
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        state = pullState,
                        indicator = {
                            if (com.ansu.anime.ui.components.christmasFxOn("refresh")) {
                                com.ansu.anime.ui.components.SnowflakeRefreshIndicator(
                                    state = pullState,
                                    isRefreshing = refreshing,
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = topInset),
                                )
                            } else {
                                PullToRefreshDefaults.Indicator(
                                    state = pullState,
                                    isRefreshing = refreshing,
                                    modifier = Modifier.align(Alignment.TopCenter).padding(top = topInset),
                                )
                            }
                        },
                    ) { LazyColumn(
                        state = installedState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = listPadding,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (shownInstalled.isEmpty()) {
                            item(key = "empty") {
                                Text(
                                    if (installedRows.isEmpty()) tx(R.string.ui_b_386) else tx(R.string.ui_b_387, q),
                                    color = AnsuColors.TextSecondary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 24.dp),
                                )
                            }
                        }
                        items(shownInstalled, key = { it.key }) { row ->
                            androidx.compose.foundation.layout.Column(Modifier.animateItem()) {
                                val holder = remember { arrayOf(Rect.Zero) }
                                val result = results[row.key]
                                val line = result?.let {
                                    val text = if (it.ok) {
                                        listOfNotNull(
                                            "Working",
                                            it.pingMs?.let { ms -> "ping $ms ms" },
                                            it.latencyMs?.let { ms -> "$ms ms" },
                                            it.itemCount?.let { n -> "$n results" },
                                        ).joinToString(" · ")
                                    } else {
                                        tx(R.string.ui_b_388) + (it.error?.let { e -> " · $e" } ?: "")
                                    }
                                    text to it.ok
                                } ?: row.source?.id?.let { id ->
                                    // No test this session: show what the last one found ("Streams OK · 3d ago").
                                    container.sourceHealth.label(id)?.let { it to (container.sourceHealth.isWorking(id) == true) }
                                }
                                InstalledSourceCard(
                                    row = row,
                                    testing = row.key in testingKeys,
                                    resultLine = line,
                                    siteLine = siteStatus[row.key]?.let { it.label to it.good },
                                    progressLine = testProgress[row.key],
                                    needsVerification = row.source.canVerify && siteStatus[row.key] is SiteStatus.NeedsVerification,
                                    onVerify = {
                                        row.source?.baseUrl?.takeIf { it.startsWith("http") }?.let {
                                            eu.kanade.tachiyomi.network.interceptor.CaptchaCoordinator.openManual(
                                                it, row.source.verifyAgent,
                                            )
                                        }
                                    },
                                    onTest = {
                                        val source = row.source
                                        if (source != null) {
                                            scope.launch {
                                                testingKeys = testingKeys + row.key
                                                val r = container.sourceTester.test(TestTarget.Extension(source)) { step ->
                                                    testProgress[row.key] = step
                                                }
                                                testProgress.remove(row.key)
                                                results = results + (row.key to r)
                                                testingKeys = testingKeys - row.key
                                            }
                                        }
                                    },
                                    onMore = if (tvRemote) ({ actionTarget = ExtensionActionTarget(row, holder[0]) }) else null,
                                    modifier = Modifier
                                        .onGloballyPositioned { holder[0] = it.boundsInWindow() }
                                        .pointerInput(row.key, row.enabled, row.hasUpdate) {
                                            detectTapGestures(onLongPress = {
                                                actionTarget = ExtensionActionTarget(row, holder[0])
                                            })
                                        },
                                )
                            }
                        }
                    } }
                }
            }
        }

        // ---------------- Blurred header: the title row (and the search field) fade out over the lists ----------------
        BlurFadeHeader(
            backdrop = backdrop,
            modifier = Modifier.align(Alignment.TopCenter).onSizeChanged { headerPx = it.height },
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!com.ansu.anime.ui.components.LocalHideBack.current) BouncyIconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, tx(R.string.ui_b_35)) }
                    Text(
                        "Extensions",
                        style = MaterialTheme.typography.titleLarge,
                        color = AnsuColors.TextPrimary,
                        modifier = Modifier.weight(1f).padding(start = 4.dp),
                    )
                    BouncyIconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                        Icon(Icons.Filled.Search, "Search")
                    }
                    Box {
                        BouncyIconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, tx(R.string.ui_b_309)) }
                        GlassDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(tx(R.string.ui_b_389))
                                        Text(
                                            tx(R.string.ui_b_390),
                                            color = AnsuColors.TextSecondary,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                },
                                trailingIcon = { Checkbox(checked = showNsfw, onCheckedChange = null) },
                                onClick = {
                                    manager.setShowNsfw(!showNsfw)
                                },
                            )
                        }
                    }
                }
                AnimatedVisibility(
                    visible = searching,
                    enter = fadeIn(tween(160)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(120)) + shrinkVertically(tween(180)),
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(tx(R.string.ui_b_391)) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
                // TV: the tabs and the add button sit at the top, where the remote reaches them without
                // travelling past the whole list.
                if (tvRemote) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExtensionsTab.entries.forEach { item ->
                            FilterChip(
                                selected = tab == item,
                                onClick = { tab = item; query = ""; searching = false },
                                label = { Text(item.label) },
                            )
                        }
                        FilterChip(
                            selected = false,
                            onClick = {
                                sheet = if (action == ExtensionsAction.Download) ExtensionSheet.Update else ExtensionSheet.Add
                            },
                            label = { Text(if (action == ExtensionsAction.Download) tx(R.string.ui_b_365) else tx(R.string.ui_b_364)) },
                        )
                    }
                }
                if (tabLangs.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = tabLangs.none { it in pickedLangs },
                            onClick = { pickLangs(emptySet()) },
                            label = { Text(tx(R.string.ui_b_392)) },
                        )
                        tabLangs.forEach { lang ->
                            FilterChip(
                                selected = lang in pickedLangs,
                                onClick = { pickLangs(if (lang in pickedLangs) pickedLangs - lang else pickedLangs + lang) },
                                label = { Text(languageLabel(lang)) },
                            )
                        }
                    }
                }
            }
        }

        // ---------------- Frosted scrim behind the card ----------------
        // Judged by the progress value, not isRunning: when the sheet is closed the first frame is composed before the
        // close animation has started, and isRunning would still be false, so the scrim and the card vanished for one
        // frame and then came back to animate out - the double flash. The value is still 1 in that frame.
        if (sheet != null || sheetProgress.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Fades out ahead of the card leaving, so the blur never holds until the end and then snaps off.
                        alpha = (sheetProgress.value * 1.5f).coerceIn(0f, 1f)
                    }
                    .frostedBackdrop(backdrop, enabled = true, shape = RectangleShape, radius = 26.dp)
                    .background(Color.Black.copy(alpha = if (backdropBlurSupported) 0.42f else 0.82f))
                    .pointerInput(Unit) { detectTapGestures { sheet = null } },
            )
        }

        // ---------------- The card that rises from under the screen ----------------
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val containerHeight = maxHeight
            val containerHeightPx = with(density) { containerHeight.toPx() }
            // The open card, or the one still leaving; reading `sheet` first means a card is there from the very first frame.
            val card = sheet ?: shownSheet
            var cardHeightPx by remember { mutableStateOf(0f) }
            if (card != null && (sheet != null || sheetProgress.value > 0f)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = ExtensionsBarHeight + 8.dp + 16.dp)
                        .imePadding()
                        .onSizeChanged { cardHeightPx = it.height.toFloat() }
                        .graphicsLayer {
                            // Only as far as the card needs to leave the screen (not the whole screen height),
                            // so the exit is visible from its first frame instead of lagging, then vanishing.
                            val travel = (cardHeightPx + with(density) { (ExtensionsBarHeight + 48.dp).toPx() })
                                .coerceIn(1f, containerHeightPx)
                            translationY = (1f - sheetProgress.value) * travel
                            alpha = (sheetProgress.value * 2.2f).coerceIn(0f, 1f)
                            compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                        },
                ) {
                    BottomCard(modifier = Modifier.heightIn(max = containerHeight * 0.68f)) {
                        when (card) {
                            ExtensionSheet.Add -> AddExtensionCardContent(
                                url = jsonUrl,
                                onUrlChange = { jsonUrl = it },
                                adding = isAdding,
                                message = addMessage,
                                failed = addFailed,
                                onAdd = {
                                    scope.launch {
                                        isAdding = true
                                        addMessage = null
                                        val address = jsonUrl.trim()
                                        val isAddon = address.startsWith("stremio://") || address.substringBefore('?').endsWith("/manifest.json")
                                        val outcome = if (isAddon) runCatching {
                                            "${container.extensionManager.addStremioAddon(address)} added"
                                        } else repo.resolve(jsonUrl).mapCatching { parsed ->
                                            when (parsed) {
                                                is JsonUrlResult.Repo -> {
                                                    repo.saveRepoUrl(parsed.indexUrl, parsed.name)
                                                    repoNames = repo.savedRepoNames()
                                                    repo.setRepoEnabled(parsed.indexUrl, true)
                                                    disabledRepos = repo.disabledRepoUrls()
                                                    availableByRepo = availableByRepo + (parsed.indexUrl to parsed.entries)
                                                    repoUrls = repo.savedRepoUrls()
                                                    "${com.ansu.anime.extension.repoDisplayName(parsed.indexUrl, parsed.name)} added: ${parsed.entries.size} extensions available"
                                                }
                                            }
                                        }
                                        outcome.fold(
                                            onSuccess = { addMessage = it; addFailed = false; jsonUrl = "" },
                                            onFailure = { addMessage = it.message ?: tx(R.string.ui_b_393); addFailed = true },
                                        )
                                        isAdding = false
                                    }
                                },
                                repoUrls = repoUrls,
                                repoNames = repoNames,
                                disabledRepos = disabledRepos,
                                onRepoEnabled = { url, on ->
                                    repo.setRepoEnabled(url, on)
                                    disabledRepos = repo.disabledRepoUrls()
                                },
                                onRepoRemove = { url ->
                                    repo.removeRepoUrl(url)
                                    repoUrls = repo.savedRepoUrls()
                                    disabledRepos = repo.disabledRepoUrls()
                                },
                                onDone = { sheet = null },
                            )

                            ExtensionSheet.Update -> UpdateCardContent(
                                updates = updates,
                                updatingPkgs = installingPkgs,
                                onUpdate = { item -> scope.launch { installError = null; installOne(item.available) } },
                                onUpdateAll = {
                                    val queue = updates.map { it.available }
                                    scope.launch { queue.forEach { installOne(it) } }
                                },
                                onNotNow = { sheet = null },
                            )
                        }
                    }
                }
            }
        }

        // ---------------- Floating bar + circle ----------------
        if (!com.ansu.anime.ui.tv.rememberIsTv()) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExtensionsTabBar(tab = tab, onTabSelected = { tab = it; query = ""; searching = false }, backdrop = backdrop)
            ExtensionsActionButton(
                action = action,
                backdrop = backdrop,
                onClick = {
                    sheet = when (action) {
                        ExtensionsAction.Close -> null
                        ExtensionsAction.Download -> ExtensionSheet.Update
                        ExtensionsAction.Add -> ExtensionSheet.Add
                    }
                },
            )
        }
        }

        // ---------------- Long-press menu for an installed row ----------------
        actionTarget?.let { target ->
            key(target.row.key) {
                ExtensionActionOverlay(
                    target = target,
                    backdrop = backdrop,
                    onConfigure = { row ->
                        val plugin = row.pluginSettings
                        if (plugin != null) com.ansu.anime.extension.cloudstream.PluginSettingsActivity.open(context, plugin)
                        else settingsFor = row.settings
                    },
                    onVerify = { row ->
                        row.source?.baseUrl?.takeIf { it.startsWith("http") }?.let {
                            eu.kanade.tachiyomi.network.interceptor.CaptchaCoordinator.openManual(
                                it, row.source.verifyAgent,
                            )
                        }
                    },
                    // Read the live state, not the row captured when the menu opened: switching back on must see "disabled".
                    onToggleEnabled = { row -> row.source?.let { manager.setSourceEnabled(it.id, it.id in manager.disabledSourceIds.value) } },
                    onDelete = { row ->
                        row.packageName?.let { pkg -> scope.launch(Dispatchers.IO) { manager.uninstall(pkg) } }
                    },
                    onFinished = { actionTarget = null },
                )
            }
        }
    }
}

/** "en-US", "EN" and "en" are one filter; a blank language counts as multi-language. */
private fun languageKey(lang: String): String =
    lang.trim().lowercase().substringBefore('-').substringBefore('_').ifEmpty { "all" }

private fun languageLabel(key: String): String = when (key) {
    "all", "multi" -> "Multi"
    // Some CloudStream repos use a country code here.
    "mx" -> "Spanish (MX)"
    else -> java.util.Locale(key).getDisplayLanguage(java.util.Locale.ENGLISH)
        .takeIf { it.isNotBlank() && !it.equals(key, ignoreCase = true) } ?: key.uppercase()
}
