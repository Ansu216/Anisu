package com.ansu.anime.data.prefs

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * User-facing appearance settings, persisted in plain SharedPreferences
 * (nothing sensitive here) and exposed as a StateFlow so every screen —
 * the real bottom bar and the live preview in Settings — updates instantly.
 */
class AppearancePrefs(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ansu_appearance", Context.MODE_PRIVATE)

    private val _navBarRoundness = MutableStateFlow(
        prefs.getFloat(KEY_NAV_ROUNDNESS, DEFAULT_NAV_ROUNDNESS).coerceIn(0f, 1f),
    )

    /** 0f = square corners, 1f = fully rounded pill. */
    val navBarRoundness: StateFlow<Float> = _navBarRoundness

    fun setNavBarRoundness(value: Float) {
        val v = value.coerceIn(0f, 1f)
        _navBarRoundness.value = v
        prefs.edit().putFloat(KEY_NAV_ROUNDNESS, v).apply()
    }

    private val _navBarFrostiness = MutableStateFlow(
        prefs.getFloat(KEY_NAV_FROSTINESS, DEFAULT_NAV_FROSTINESS).coerceIn(0f, 1f),
    )

    /** Frostiness / opacity: 0f = clear glass (background shows through), 1f = fully opaque solid bar. */
    val navBarFrostiness: StateFlow<Float> = _navBarFrostiness

    fun setNavBarFrostiness(value: Float) {
        val v = value.coerceIn(0f, 1f)
        _navBarFrostiness.value = v
        prefs.edit().putFloat(KEY_NAV_FROSTINESS, v).apply()
    }

    private val _navBarBackdropBlur = MutableStateFlow(prefs.getBoolean(KEY_NAV_BACKDROP_BLUR, DEFAULT_NAV_BACKDROP_BLUR))

    /**
     * Frosted blur of whatever scrolls behind the bottom bar. On Android 12+ it is a real blur of the screen
     * content; on Android 8-11, which have no such effect, the bar simply keeps its frosted glass.
     */
    val navBarBackdropBlur: StateFlow<Boolean> = _navBarBackdropBlur

    fun setNavBarBackdropBlur(value: Boolean) {
        _navBarBackdropBlur.value = value
        prefs.edit().putBoolean(KEY_NAV_BACKDROP_BLUR, value).apply()
    }

    private val _amoledBlack = MutableStateFlow(prefs.getBoolean(KEY_AMOLED, DEFAULT_AMOLED))

    /** Pure black (#000) app background instead of the near-black default, for AMOLED screens. */
    val amoledBlack: StateFlow<Boolean> = _amoledBlack

    init {
        AnsuColors.setAmoled(_amoledBlack.value)
    }

    fun setAmoledBlack(value: Boolean) {
        _amoledBlack.value = value
        AnsuColors.setAmoled(value)
        prefs.edit().putBoolean(KEY_AMOLED, value).apply()
    }

    private val _backgroundStyle = MutableStateFlow(BackgroundStyle.fromKey(prefs.getString(KEY_BACKGROUND_STYLE, null)))

    /** The animation drifting behind the app's screens (Appearance > Background animation). */
    val backgroundStyle: StateFlow<BackgroundStyle> = _backgroundStyle

    fun setBackgroundStyle(value: BackgroundStyle) {
        _backgroundStyle.value = value
        prefs.edit().putString(KEY_BACKGROUND_STYLE, value.key).apply()
    }

    private val _titleLanguage = MutableStateFlow(
        TitleLanguage.fromKey(prefs.getString(KEY_TITLE_LANGUAGE, null)),
    )

    /** Which title (and matching artwork) the app shows for every anime. */
    val titleLanguage: StateFlow<TitleLanguage> = _titleLanguage

    fun setTitleLanguage(value: TitleLanguage) {
        _titleLanguage.value = value
        prefs.edit().putString(KEY_TITLE_LANGUAGE, value.key).apply()
    }

    private val _accent = MutableStateFlow(AccentPalette.fromKey(prefs.getString(KEY_ACCENT, null)))

    /** Colour used for the white pills, play buttons and the player's progress bar. */
    val accent: StateFlow<AccentPalette> = _accent

    init {
        AnsuColors.setAccent(_accent.value.color, _accent.value.end)
    }

    fun setAccent(value: AccentPalette) {
        _accent.value = value
        AnsuColors.setAccent(value.color, value.end)
        prefs.edit().putString(KEY_ACCENT, value.key).apply()
    }

    private val _detailsLayout = MutableStateFlow(DetailsLayout.fromKey(prefs.getString(KEY_DETAILS_LAYOUT, null)))

    /** Which details page layout is drawn. Classic is the original and the default. */
    val detailsLayout: StateFlow<DetailsLayout> = _detailsLayout

    fun setDetailsLayout(value: DetailsLayout) {
        _detailsLayout.value = value
        prefs.edit().putString(KEY_DETAILS_LAYOUT, value.key).apply()
    }

    private val _portraitComments = MutableStateFlow(prefs.getBoolean(KEY_PORTRAIT_COMMENTS, true))

    /**
     * The episode's AniList discussion under its description in the player (portrait). Only a choice with the
     * Streaming details layout; the Classic layout always shows it, as before.
     */
    val portraitComments: StateFlow<Boolean> = _portraitComments

    fun setPortraitComments(value: Boolean) {
        _portraitComments.value = value
        prefs.edit().putBoolean(KEY_PORTRAIT_COMMENTS, value).apply()
    }

    private val _verticalHero = MutableStateFlow(prefs.getBoolean(KEY_VERTICAL_HERO, false))

    /**
     * The Streaming details page opens with the show's portrait cover as a tall hero instead of the wide banner.
     * Only a choice with the Streaming layout; the Classic layout is not affected. Off by default.
     */
    val verticalHero: StateFlow<Boolean> = _verticalHero

    fun setVerticalHero(value: Boolean) {
        _verticalHero.value = value
        prefs.edit().putBoolean(KEY_VERTICAL_HERO, value).apply()
    }

    private val _tabletUnlocked = MutableStateFlow(prefs.getBoolean(KEY_TABLET_UNLOCKED, false) || android.content.res.Resources.getSystem().configuration.smallestScreenWidthDp >= 600)

    /** Tablet mode stays hidden (no toggle) until it is unlocked by tapping the Anisu logo in About seven times. */
    val tabletUnlocked: StateFlow<Boolean> = _tabletUnlocked

    /** Unlocks the Tablet mode toggle in Appearance. It does not switch tablet mode on by itself. */
    fun unlockTablet() {
        _tabletUnlocked.value = true
        prefs.edit().putBoolean(KEY_TABLET_UNLOCKED, true).apply()
    }

    private val _tabletMode = MutableStateFlow(prefs.getBoolean(KEY_TABLET_MODE, android.content.res.Resources.getSystem().configuration.smallestScreenWidthDp >= 600))

    /** Tablet layout: side rail instead of the bottom bar, wider banner, bigger posters, 15 titles per page. */
    val tabletMode: StateFlow<Boolean> = _tabletMode

    fun setTabletMode(value: Boolean) {
        _tabletMode.value = value
        prefs.edit().putBoolean(KEY_TABLET_MODE, value).apply()
    }

    private val _tabletRailRight = MutableStateFlow(prefs.getBoolean(KEY_TABLET_RAIL_RIGHT, false))

    /** Tablet mode: the navigation rail sits on the right (true) or the left (false, the default); the layout mirrors with it. */
    val tabletRailRight: StateFlow<Boolean> = _tabletRailRight

    fun setTabletRailRight(value: Boolean) {
        _tabletRailRight.value = value
        prefs.edit().putBoolean(KEY_TABLET_RAIL_RIGHT, value).apply()
    }

    private val _searchGrid = MutableStateFlow(prefs.getBoolean(KEY_SEARCH_GRID, true))

    /** Search results as a poster grid (true) or a list (false); remembered across screens and restarts. */
    val searchGrid: StateFlow<Boolean> = _searchGrid

    fun setSearchGrid(value: Boolean) {
        _searchGrid.value = value
        prefs.edit().putBoolean(KEY_SEARCH_GRID, value).apply()
    }

    // A single choice saved by an earlier build is carried over until the first new choice is made.
    private val _searchSources = MutableStateFlow(
        prefs.getString(KEY_SEARCH_SOURCES, null)?.split(',')?.mapNotNull { it.toLongOrNull() }?.toSet()
            ?: setOfNotNull(prefs.getLong(KEY_SEARCH_SOURCE, NO_SOURCE).takeIf { it != NO_SOURCE }),
    )

    /** The sources Search is limited to (chosen in the filter sheet); empty = the normal search. Kept across restarts. */
    val searchSources: StateFlow<Set<Long>> = _searchSources

    fun setSearchSources(ids: Set<Long>) {
        _searchSources.value = ids
        prefs.edit().putString(KEY_SEARCH_SOURCES, ids.joinToString(",")).apply()
    }

    private val _mySpaceTab = MutableStateFlow(prefs.getString(KEY_MY_SPACE_TAB, null) ?: "Watching")

    /** Name of the My Space list chip that was last open. */
    val mySpaceTab: StateFlow<String> = _mySpaceTab

    fun setMySpaceTab(name: String) {
        _mySpaceTab.value = name
        prefs.edit().putString(KEY_MY_SPACE_TAB, name).apply()
    }

    // ---- Fonts the person added (Appearance > Font) ----

    private val appContext = context.applicationContext
    private val fontDir get() = java.io.File(appContext.filesDir, "fonts").also { it.mkdirs() }

    private val _appFontName = MutableStateFlow(storedFontName(KEY_APP_FONT_FILE, KEY_APP_FONT_NAME))

    /** Display name of the font added for the whole app, or null when none was added. */
    val appFontName: StateFlow<String?> = _appFontName

    private val _subtitleFontName = MutableStateFlow(storedFontName(KEY_SUB_FONT_FILE, KEY_SUB_FONT_NAME))

    /** Display name of the font added for subtitles only, or null when none was added. */
    val subtitleFontName: StateFlow<String?> = _subtitleFontName

    private val _subtitleFontSeparate = MutableStateFlow(prefs.getBoolean(KEY_SUB_FONT_SEPARATE, false))

    /** True: subtitles use their own font. False: they follow the app font. */
    val subtitleFontSeparate: StateFlow<Boolean> = _subtitleFontSeparate

    fun setSubtitleFontSeparate(value: Boolean) {
        _subtitleFontSeparate.value = value
        prefs.edit().putBoolean(KEY_SUB_FONT_SEPARATE, value).apply()
        applyFonts()
    }

    init {
        applyFonts()
    }

    private fun storedFontName(fileKey: String, nameKey: String): String? {
        val file = prefs.getString(fileKey, null)?.let { java.io.File(fontDir, it) }
        return if (file != null && file.isFile) prefs.getString(nameKey, null) else null
    }

    private fun storedFontFile(fileKey: String): java.io.File? =
        prefs.getString(fileKey, null)?.let { java.io.File(fontDir, it) }?.takeIf { it.isFile }

    /** Hands the current font files to the theme (app text) and the player (subtitles). */
    private fun applyFonts() {
        val appFile = storedFontFile(KEY_APP_FONT_FILE)
        val subtitleFile = if (_subtitleFontSeparate.value) storedFontFile(KEY_SUB_FONT_FILE) else appFile
        com.ansu.anime.ui.theme.AnsuFont.apply(appFile, subtitleFile)
    }

    /**
     * Copies the font the person picked into the app's private storage (the picked file may disappear, and the
     * app needs a plain file path), then uses it. Returns the display name, or null when the file is not a font.
     * Call off the main thread.
     */
    fun importFont(uri: android.net.Uri, forSubtitles: Boolean): String? {
        val resolver = appContext.contentResolver
        val displayName = runCatching {
            resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull()
        val name = (displayName ?: "Custom font").substringBeforeLast('.').ifBlank { "Custom font" }
        val fileKey = if (forSubtitles) KEY_SUB_FONT_FILE else KEY_APP_FONT_FILE
        val fileName = "${if (forSubtitles) "subtitle" else "app"}_${System.currentTimeMillis()}.font"
        val target = java.io.File(fontDir, fileName)
        val copied = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { out ->
                    // Fonts are a few hundred KB; anything near this size is not one.
                    var total = 0L
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_FONT_BYTES) return@runCatching false
                        out.write(buffer, 0, read)
                    }
                }
                true
            } ?: false
        }.getOrDefault(false)
        if (!copied || !looksLikeFont(target) || runCatching { android.graphics.Typeface.createFromFile(target) }.isFailure) {
            target.delete()
            return null
        }
        // The new file has a new name, so nothing keeps showing the old font from a cache.
        storedFontFile(fileKey)?.delete()
        prefs.edit()
            .putString(fileKey, fileName)
            .putString(if (forSubtitles) KEY_SUB_FONT_NAME else KEY_APP_FONT_NAME, name)
            .apply()
        if (forSubtitles) _subtitleFontName.value = name else _appFontName.value = name
        applyFonts()
        return name
    }

    /** Removes the added font; text goes back to the default font (or, for subtitles, the app font or default). */
    fun clearFont(forSubtitles: Boolean) {
        val fileKey = if (forSubtitles) KEY_SUB_FONT_FILE else KEY_APP_FONT_FILE
        storedFontFile(fileKey)?.delete()
        prefs.edit().remove(fileKey).remove(if (forSubtitles) KEY_SUB_FONT_NAME else KEY_APP_FONT_NAME).apply()
        if (forSubtitles) _subtitleFontName.value = null else _appFontName.value = null
        applyFonts()
    }

    /** TrueType, OpenType, TrueType collection or the old Apple 'true' signature: the first four bytes say. */
    private fun looksLikeFont(file: java.io.File): Boolean {
        val head = ByteArray(4)
        val read = runCatching { file.inputStream().use { it.read(head) } }.getOrDefault(-1)
        if (read < 4) return false
        val tag = String(head, Charsets.ISO_8859_1)
        return tag == "OTTO" || tag == "true" || tag == "ttcf" ||
            (head[0] == 0.toByte() && head[1] == 1.toByte() && head[2] == 0.toByte() && head[3] == 0.toByte())
    }

    // ---- Developer options and the hidden seasonal themes ----

    private val _developerUnlocked = MutableStateFlow(prefs.getBoolean(KEY_DEVELOPER_UNLOCKED, false))

    /** Hidden options, unlocked by tapping the version code in About seven times. */
    val developerUnlocked: StateFlow<Boolean> = _developerUnlocked

    fun unlockDeveloperOptions() {
        _developerUnlocked.value = true
        prefs.edit().putBoolean(KEY_DEVELOPER_UNLOCKED, true).apply()
    }

    /** Hides Developer options again; the season choice is dropped so no theme is left stuck on. */
    fun lockDeveloperOptions() {
        _developerUnlocked.value = false
        prefs.edit().putBoolean(KEY_DEVELOPER_UNLOCKED, false).apply()
        setSeasonalOverride(null)
        setSeasonalDisabled(false)
        setChristmasListCards(false)
        _christmasFx.value = emptySet()
        prefs.edit().remove(KEY_CHRISTMAS_FX).apply()
    }

    private val _christmasFx = MutableStateFlow(prefs.getStringSet(KEY_CHRISTMAS_FX, emptySet()).orEmpty().toSet())

    /** Developer options: ids of the small Christmas animations that are switched on (see `ChristmasFx.all`). */
    val christmasFx: StateFlow<Set<String>> = _christmasFx

    fun setChristmasFx(id: String, on: Boolean) {
        val next = if (on) _christmasFx.value + id else _christmasFx.value - id
        _christmasFx.value = next
        prefs.edit().putStringSet(KEY_CHRISTMAS_FX, next).apply()
    }

    private val _christmasListCards = MutableStateFlow(prefs.getBoolean(KEY_CHRISTMAS_LIST_CARDS, false))

    /** Developer option: the Christmas look (lights, falling snow, a snow drift and a tree) on list-view cards. */
    val christmasListCards: StateFlow<Boolean> = _christmasListCards

    fun setChristmasListCards(value: Boolean) {
        _christmasListCards.value = value
        prefs.edit().putBoolean(KEY_CHRISTMAS_LIST_CARDS, value).apply()
    }

    /** The saved poster frame; a user who had the old "Ice poster frame" switch on keeps the Ice frame. */
    private fun storedPosterFrame(): PosterFrameStyle? =
        prefs.getString(KEY_POSTER_FRAME, null)?.let { PosterFrameStyle.fromKey(it) }

    private val _posterFrame = MutableStateFlow(storedPosterFrame())

    /** Appearance > Frames: the frame on vertical posters. Null until picked, so the season's default applies. */
    val posterFrame: StateFlow<PosterFrameStyle?> = _posterFrame

    fun setPosterFrame(style: PosterFrameStyle) {
        _posterFrame.value = style
        prefs.edit().putString(KEY_POSTER_FRAME, style.key).apply()
    }

    private val _bannerFrame = MutableStateFlow(
        if (prefs.contains(KEY_BANNER_FRAME)) prefs.getBoolean(KEY_BANNER_FRAME, false) else null,
    )

    /** Appearance > Frames: the icy frame on the wide banner cards. Null until switched, like [posterFrame]. */
    val bannerFrame: StateFlow<Boolean?> = _bannerFrame

    fun setBannerFrame(value: Boolean) {
        _bannerFrame.value = value
        prefs.edit().putBoolean(KEY_BANNER_FRAME, value).apply()
    }

    /** Forgets both frame choices, going back to the season's default. */
    fun resetFrames() {
        _posterFrame.value = null
        _bannerFrame.value = null
        prefs.edit().remove(KEY_POSTER_FRAME).remove(KEY_BANNER_FRAME).apply()
    }

    private val _startupAnimation = MutableStateFlow(prefs.getBoolean(KEY_STARTUP_ANIMATION, true))

    /** The Anisu start-up animation (the logo and the name); off opens the app straight away. */
    val startupAnimation: StateFlow<Boolean> = _startupAnimation

    fun setStartupAnimation(value: Boolean) {
        _startupAnimation.value = value
        prefs.edit().putBoolean(KEY_STARTUP_ANIMATION, value).apply()
    }

    private val _animationsOff = MutableStateFlow(prefs.getBoolean("animations_off", false))

    /** Turns the app's animations off, for older devices. */
    val animationsOff: StateFlow<Boolean> = _animationsOff

    fun setAnimationsOff(value: Boolean) {
        _animationsOff.value = value
        com.ansu.anime.ui.components.AppMotion.off = value
        prefs.edit().putBoolean("animations_off", value).apply()
    }

    private val _animePicker = MutableStateFlow(prefs.getBoolean("anime_picker", false))

    /** The anime picker, hidden from the public until it is switched on in Developer options. */
    val animePicker: StateFlow<Boolean> = _animePicker

    fun setAnimePicker(value: Boolean) {
        _animePicker.value = value
        prefs.edit().putBoolean("anime_picker", value).apply()
    }

    private val _seasonalOverride = MutableStateFlow(
        SeasonalTheme.fromKey(prefs.getString(KEY_SEASONAL_OVERRIDE, null)),
    )

    /** A season forced from developer options; null means "follow the calendar". */
    val seasonalOverride: StateFlow<SeasonalTheme?> = _seasonalOverride

    private val _seasonalDisabled = MutableStateFlow(prefs.getBoolean(KEY_SEASONAL_DISABLED, false))

    /** True when every seasonal theme is held off from developer options ("Off"), whatever the date. */
    val seasonalDisabled: StateFlow<Boolean> = _seasonalDisabled

    private val _seasonalTheme = MutableStateFlow(
        if (_seasonalDisabled.value) {
            null
        } else {
            _seasonalOverride.value ?: SeasonalTheme.activeOn(java.time.LocalDate.now())
        },
    )

    /** The season in effect right now (forced or from the calendar), or null. */
    val seasonalTheme: StateFlow<SeasonalTheme?> = _seasonalTheme

    init {
        resolveTheme(forceSeason = false)
    }

    /**
     * Works out the accent and background in effect. A season (from the calendar or forced in Developer options)
     * only fills in what the person has never chosen: once they pick a colour or an animation themselves, that
     * choice is kept on every launch, in every season. The seasonal values are applied in memory only, never
     * written to disk, so the person's stored choice is always there to come back to.
     *
     * [forceSeason] is for the moment a season is forced from Developer options, so it shows straight away even
     * over a stored choice; the next launch goes back to the person's own pick.
     */
    private fun resolveTheme(forceSeason: Boolean) {
        val season = _seasonalTheme.value
        val ownAccent = prefs.contains(KEY_ACCENT)
        val ownBackground = prefs.contains(KEY_BACKGROUND_STYLE)
        _accent.value = if (season != null && (forceSeason || !ownAccent)) season.accent else AccentPalette.fromKey(prefs.getString(KEY_ACCENT, null))
        AnsuColors.setAccent(_accent.value.color, _accent.value.end)
        _backgroundStyle.value = if (season != null && (forceSeason || !ownBackground)) season.background else BackgroundStyle.fromKey(prefs.getString(KEY_BACKGROUND_STYLE, null))
    }

    /** Forgets the person's colour and animation choice, so the defaults (or the current season) apply again. */
    fun clearThemeChoice() {
        prefs.edit().remove(KEY_ACCENT).remove(KEY_BACKGROUND_STYLE).apply()
        resolveTheme(forceSeason = false)
    }

    fun setSeasonalOverride(theme: SeasonalTheme?) {
        _seasonalDisabled.value = false
        _seasonalOverride.value = theme
        _seasonalTheme.value = theme ?: SeasonalTheme.activeOn(java.time.LocalDate.now())
        prefs.edit()
            .putString(KEY_SEASONAL_OVERRIDE, theme?.key.orEmpty())
            .putBoolean(KEY_SEASONAL_DISABLED, false)
            .apply()
        resolveTheme(forceSeason = theme != null)
    }

    /**
     * Holds every seasonal theme off ("Off" in developer options), so no season comes back on its
     * own: the calendar is not consulted. Picking Auto or a season turns this back off.
     */
    fun setSeasonalDisabled(disabled: Boolean) {
        _seasonalDisabled.value = disabled
        _seasonalTheme.value = if (disabled) {
            null
        } else {
            _seasonalOverride.value ?: SeasonalTheme.activeOn(java.time.LocalDate.now())
        }
        prefs.edit().putBoolean(KEY_SEASONAL_DISABLED, disabled).apply()
        resolveTheme(forceSeason = false)
    }

    companion object {
        private const val KEY_ACCENT = "accent_palette"
        private const val KEY_DEVELOPER_UNLOCKED = "developer_options_unlocked"
        private const val KEY_SEASONAL_OVERRIDE = "seasonal_theme_override"
        private const val KEY_SEASONAL_DISABLED = "seasonal_theme_disabled"
        private const val KEY_STARTUP_ANIMATION = "startup_animation"
        private const val KEY_POSTER_FRAME = "poster_frame_style"
        private const val KEY_BANNER_FRAME = "ice_banner_frame"
        private const val KEY_CHRISTMAS_LIST_CARDS = "christmas_list_cards"
        private const val KEY_CHRISTMAS_FX = "christmas_fx"
        private const val KEY_APP_FONT_FILE = "app_font_file"
        private const val KEY_APP_FONT_NAME = "app_font_name"
        private const val KEY_SUB_FONT_FILE = "subtitle_font_file"
        private const val KEY_SUB_FONT_NAME = "subtitle_font_name"
        private const val KEY_SUB_FONT_SEPARATE = "subtitle_font_separate"
        private const val MAX_FONT_BYTES = 25L * 1024 * 1024
        private const val KEY_SEARCH_GRID = "search_grid_layout"
        private const val KEY_TABLET_UNLOCKED = "tablet_mode_unlocked"
        private const val KEY_TABLET_MODE = "tablet_mode"
        private const val KEY_TABLET_RAIL_RIGHT = "tablet_rail_right"
        private const val KEY_SEARCH_SOURCE = "search_source_id"
        private const val KEY_SEARCH_SOURCES = "search_source_ids"
        private const val NO_SOURCE = Long.MIN_VALUE
        private const val KEY_MY_SPACE_TAB = "my_space_tab"
        private const val KEY_TITLE_LANGUAGE = "title_language"
        private const val KEY_DETAILS_LAYOUT = "details_layout"
        private const val KEY_PORTRAIT_COMMENTS = "portrait_comments"
        private const val KEY_VERTICAL_HERO = "vertical_hero"

        private const val KEY_BACKGROUND_STYLE = "background_style"
        private const val KEY_AMOLED = "amoled_black"
        const val DEFAULT_AMOLED = false

        private const val KEY_NAV_ROUNDNESS = "nav_bar_roundness"
        const val DEFAULT_NAV_ROUNDNESS = 0.7f // ≈ the previous fixed 24dp corners

        private const val KEY_NAV_FROSTINESS = "nav_bar_frostiness"
        const val DEFAULT_NAV_FROSTINESS = 0.5f // = the previous fixed 0.5 tint alpha

        private const val KEY_NAV_BACKDROP_BLUR = "nav_bar_backdrop_blur"
        const val DEFAULT_NAV_BACKDROP_BLUR = true
    }
}

/** Background animations; None keeps the plain background. */
enum class BackgroundStyle(val key: String, val label: String, val seasonal: Boolean = false) {
    NONE("none", "None"),
    CIRCLES("circles", "Circles"),
    TRIANGLES("triangles", "Triangles"),
    SHAPES("shapes", "Material shapes"),
    SAKURA("sakura", "Cherry blossom"),
    SNOW("snow", "Snowfall"),
    BREAD("bread", "Cute bread"),
    CHRISTMAS("christmas", "Christmas"),
    // Hidden seasonal backgrounds: they appear with their season and are not listed in the picker.
    HALLOWEEN("halloween", "Halloween", seasonal = true),
    EASTER("easter", "Easter eggs", seasonal = true);

    companion object {
        fun fromKey(key: String?): BackgroundStyle = entries.firstOrNull { it.key == key } ?: NONE
    }
}

/** Language of anime titles: AniList's romanised Japanese title, or its official English one. */
enum class TitleLanguage(val key: String, val label: String) {
    ROMAJI("romaji", "Romaji"),
    ENGLISH("english", "English");

    companion object {
        fun fromKey(key: String?): TitleLanguage = entries.firstOrNull { it.key == key } ?: ROMAJI
    }
}

/** The details page layout: the original, or the streaming-app style with a logo hero, action row and tabs. */
enum class DetailsLayout(val key: String, val label: String) {
    CLASSIC("classic", "Classic"),
    STREAMING("streaming", "Streaming");

    companion object {
        fun fromKey(key: String?): DetailsLayout = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}

/** Accent colour choices; White is the original look. */
enum class AccentPalette(val key: String, val label: String, val color: Color, val end: Color? = null) {
    WHITE("white", "White", Color(0xFFFFFFFF)),
    SKY("sky", "Sky", Color(0xFF2D9CDB)),
    MINT("mint", "Mint", Color(0xFF1FAF7A)),
    LIME("green", "Green", Color(0xFF3BA935)),
    GOLD("amber", "Amber", Color(0xFFD98E00)),
    ORANGE("orange", "Orange", Color(0xFFF2792B)),
    ROSE("rose", "Rose", Color(0xFFE8456B)),
    VIOLET("violet", "Violet", Color(0xFF7C5CE6)),
    // Added later; kept mid-tone because the text on an accent is white for every colour except White.
    RED("red", "Red", Color(0xFFE5393B)),
    CRIMSON("crimson", "Crimson", Color(0xFFB3202F)),
    CORAL("coral", "Coral", Color(0xFFEE6352)),
    PINK("pink", "Pink", Color(0xFFD63FA8)),
    PURPLE("purple", "Purple", Color(0xFFA647D1)),
    INDIGO("indigo", "Indigo", Color(0xFF4F5BD5)),
    BLUE("blue", "Blue", Color(0xFF2F6FEB)),
    CYAN("cyan", "Cyan", Color(0xFF0E9FB5)),
    TEAL("teal", "Teal", Color(0xFF138F86)),
    BROWN("brown", "Brown", Color(0xFFA0643C)),
    SLATE("slate", "Slate", Color(0xFF6B7A99)),
    // A soft cherry-blossom pink. It is light, so text on it switches to dark (see AnsuColors.OnAccent).
    SAKURA("sakura", "Sakura", Color(0xFFF6B3CB)),

    // Multi-colour palettes: the first colour is the accent used everywhere, the second is blended in on
    // progress bars, the player seek bar and selected pills. Both stay mid-tone so white text reads on them.
    SUNSET("sunset", "Sunset", Color(0xFFF2792B), Color(0xFFE8456B)),
    OCEAN("ocean", "Ocean", Color(0xFF0E9FB5), Color(0xFF2F6FEB)),
    AURORA("aurora", "Aurora", Color(0xFF1FAF7A), Color(0xFF7C5CE6)),
    BERRY("berry", "Berry", Color(0xFFD63FA8), Color(0xFF7C5CE6)),
    LAVA("lava", "Lava", Color(0xFFE5393B), Color(0xFFD98E00)),
    NEON("neon", "Neon", Color(0xFF0E9FB5), Color(0xFFD63FA8)),
    FOREST("forest", "Forest", Color(0xFF3BA935), Color(0xFF138F86)),
    CANDY("candy", "Candy", Color(0xFFE8456B), Color(0xFF2D9CDB)),
    GALAXY("galaxy", "Galaxy", Color(0xFF4F5BD5), Color(0xFFA647D1));

    /** True for the palettes that blend two colours. */
    val isMulti: Boolean get() = end != null

    companion object {
        fun fromKey(key: String?): AccentPalette = entries.firstOrNull { it.key == key } ?: WHITE
    }
}
