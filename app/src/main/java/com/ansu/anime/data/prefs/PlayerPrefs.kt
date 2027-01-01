package com.ansu.anime.data.prefs

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Settings under Settings > Playback and Settings > Appearance > Player. Plain SharedPreferences exposed as StateFlows so the
 * player and the settings screen stay in sync live.
 */
class PlayerPrefs(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ansu_player", Context.MODE_PRIVATE)

    private val _doubleTapSeek = MutableStateFlow(prefs.getBoolean(KEY_DOUBLE_TAP, true))

    /** Double-tap the left/right side of the video to skip back/forward. */
    val doubleTapSeek: StateFlow<Boolean> = _doubleTapSeek

    private val _swipeSeek = MutableStateFlow(prefs.getBoolean(KEY_SWIPE_SEEK, false))

    /** Swipe left/right across the video to scrub back/forward. Off by default. */
    val swipeSeek: StateFlow<Boolean> = _swipeSeek

    fun setSwipeSeek(value: Boolean) {
        _swipeSeek.value = value
        prefs.edit().putBoolean(KEY_SWIPE_SEEK, value).apply()
    }

    private val _seekBarStyle = MutableStateFlow(prefs.getString(KEY_SEEK_BAR_STYLE, SEEK_STYLE_CLASSIC) ?: SEEK_STYLE_CLASSIC)

    /** Look of the player's progress bar: "classic", "cookie", "dot" or "outline" (Settings > Appearance > Player > Seek bar style). */
    val seekBarStyle: StateFlow<String> = _seekBarStyle

    fun setSeekBarStyle(value: String) {
        _seekBarStyle.value = value
        prefs.edit().putString(KEY_SEEK_BAR_STYLE, value).apply()
    }

    private val _minimalPlayer = MutableStateFlow(prefs.getBoolean("minimal_player", true))

    /** The Minimal player design: its own progress bar, no skip buttons, previous/next always shown. */
    val minimalPlayer: StateFlow<Boolean> = _minimalPlayer

    fun setMinimalPlayer(value: Boolean) {
        _minimalPlayer.value = value
        prefs.edit().putBoolean("minimal_player", value).apply()
    }

    private val _holdSpeed = MutableStateFlow(prefs.getBoolean(KEY_HOLD_SPEED, true))

    /** Press and hold the video to play at 2x until the finger lifts. On by default. */
    val holdSpeed: StateFlow<Boolean> = _holdSpeed

    private val _brightnessGesture = MutableStateFlow(prefs.getBoolean(KEY_BRIGHTNESS, true))

    /** Swipe up/down on the left half of the video to change brightness. */
    val brightnessGesture: StateFlow<Boolean> = _brightnessGesture

    fun setBrightnessGesture(value: Boolean) {
        _brightnessGesture.value = value
        prefs.edit().putBoolean(KEY_BRIGHTNESS, value).apply()
    }

    private val _volumeGesture = MutableStateFlow(prefs.getBoolean(KEY_VOLUME, true))

    /** Swipe up/down on the right half of the video to change volume. */
    val volumeGesture: StateFlow<Boolean> = _volumeGesture

    fun setVolumeGesture(value: Boolean) {
        _volumeGesture.value = value
        prefs.edit().putBoolean(KEY_VOLUME, value).apply()
    }

    private val _skipSeconds = MutableStateFlow(prefs.getInt(KEY_SKIP_SECONDS, DEFAULT_SKIP_SECONDS).let { if (it in SKIP_OPTIONS) it else DEFAULT_SKIP_SECONDS })

    /** Seconds jumped by a double tap and by the back/forward buttons on the controls. */
    val skipSeconds: StateFlow<Int> = _skipSeconds

    fun setSkipSeconds(value: Int) {
        if (value !in SKIP_OPTIONS) return
        _skipSeconds.value = value
        prefs.edit().putInt(KEY_SKIP_SECONDS, value).apply()
    }

    private val _pipEnabled = MutableStateFlow(prefs.getBoolean(KEY_PIP, true))

    /** Picture-in-picture: leaving the app (Home) while a video plays shrinks it into a floating window. */
    val pipEnabled: StateFlow<Boolean> = _pipEnabled

    fun setPipEnabled(value: Boolean) {
        _pipEnabled.value = value
        prefs.edit().putBoolean(KEY_PIP, value).apply()
    }

    private val _orientationLock = MutableStateFlow(
        prefs.getString(KEY_ORIENTATION_LOCK, ORIENTATION_LANDSCAPE).let { if (it in ORIENTATION_OPTIONS) it!! else ORIENTATION_LANDSCAPE },
    )

    /**
     * Which way the player opens (Settings > Appearance > Player > Orientation lock): [ORIENTATION_LANDSCAPE] (the fullscreen
     * layout, the way it always opened), [ORIENTATION_PORTRAIT] (player on top, episodes below) or
     * [ORIENTATION_SYSTEM] (follows the phone's auto-rotate).
     */
    val orientationLock: StateFlow<String> = _orientationLock

    fun setOrientationLock(value: String) {
        if (value !in ORIENTATION_OPTIONS) return
        _orientationLock.value = value
        prefs.edit().putString(KEY_ORIENTATION_LOCK, value).apply()
    }

    private val _autoplayNext = MutableStateFlow(prefs.getBoolean(KEY_AUTOPLAY_NEXT, true))

    /** When an episode ends, the next one starts on its own (the pill toggle in the player's top bar). */
    val autoplayNext: StateFlow<Boolean> = _autoplayNext

    fun setAutoplayNext(value: Boolean) {
        _autoplayNext.value = value
        prefs.edit().putBoolean(KEY_AUTOPLAY_NEXT, value).apply()
    }

    private val _incognito = MutableStateFlow(prefs.getBoolean(KEY_INCOGNITO, false))

    /**
     * Incognito mode: while on, nothing watched is saved or synced. No Continue Watching entry, no AniList
     * progress, no local list entry, and no remembered source or manual pick for the show.
     */
    val incognito: StateFlow<Boolean> = _incognito

    fun setIncognito(value: Boolean) {
        _incognito.value = value
        prefs.edit().putBoolean(KEY_INCOGNITO, value).apply()
    }

    private val _hideEpisodeButtons = MutableStateFlow(prefs.getBoolean(KEY_HIDE_EPISODE_BUTTONS, false))

    /** Hides the previous/next episode buttons on the player controls. */
    val hideEpisodeButtons: StateFlow<Boolean> = _hideEpisodeButtons

    fun setHideEpisodeButtons(value: Boolean) {
        _hideEpisodeButtons.value = value
        prefs.edit().putBoolean(KEY_HIDE_EPISODE_BUTTONS, value).apply()
    }

    private val _pauseSnow = MutableStateFlow(prefs.getBoolean("pause_snow", false))

    /** Pause screen effects: snow falling over the paused video. */
    val pauseSnow: StateFlow<Boolean> = _pauseSnow

    fun setPauseSnow(value: Boolean) {
        _pauseSnow.value = value
        prefs.edit().putBoolean("pause_snow", value).apply()
    }

    private val _animatedIcons = MutableStateFlow(prefs.getBoolean("animated_player_icons", true))

    /** Player buttons play a short motion when tapped. */
    val animatedIcons: StateFlow<Boolean> = _animatedIcons

    fun setAnimatedIcons(value: Boolean) {
        _animatedIcons.value = value
        prefs.edit().putBoolean("animated_player_icons", value).apply()
    }

    private val _castButton = MutableStateFlow(prefs.getBoolean(KEY_CAST_BUTTON, true))

    /** Shows the Chromecast button in the player's top bar, between the autoplay switch and the lock. */
    val castButton: StateFlow<Boolean> = _castButton

    fun setCastButton(value: Boolean) {
        _castButton.value = value
        prefs.edit().putBoolean(KEY_CAST_BUTTON, value).apply()
    }

    private val _castUnlocked = MutableStateFlow(prefs.getBoolean(KEY_CAST_UNLOCKED, false))

    /** Cast stays hidden (no button, no toggle) until it is switched on by tapping the Anisu logo in About seven times. */
    val castUnlocked: StateFlow<Boolean> = _castUnlocked

    /** Unlocks Cast: the toggle shows up in Appearance > Player and the player's Cast button is switched on. */
    fun unlockCast() {
        _castUnlocked.value = true
        _castButton.value = true
        prefs.edit().putBoolean(KEY_CAST_UNLOCKED, true).putBoolean(KEY_CAST_BUTTON, true).apply()
    }

    private val _autoSourcePick = MutableStateFlow(prefs.getBoolean(KEY_AUTO_SOURCE_PICK, false))

    /**
     * On: tapping an episode skips the source list and starts playing on its own, using the stream the player
     * picks from the preferred quality, language and source priority. Off: the source list opens first.
     */
    val autoSourcePick: StateFlow<Boolean> = _autoSourcePick

    fun setAutoSourcePick(value: Boolean) {
        _autoSourcePick.value = value
        prefs.edit().putBoolean(KEY_AUTO_SOURCE_PICK, value).apply()
    }

    private val _preferredQuality = MutableStateFlow(prefs.getInt(KEY_PREFERRED_QUALITY, DEFAULT_QUALITY).let { if (it in QUALITY_OPTIONS) it else DEFAULT_QUALITY })

    /** The resolution (1080, 720, 480 or 360) a stream is picked at when the show starts playing. */
    val preferredQuality: StateFlow<Int> = _preferredQuality

    fun setPreferredQuality(value: Int) {
        if (value !in QUALITY_OPTIONS) return
        _preferredQuality.value = value
        prefs.edit().putInt(KEY_PREFERRED_QUALITY, value).apply()
    }

    private val _preferredLanguage = MutableStateFlow(prefs.getString(KEY_PREFERRED_LANGUAGE, LANGUAGE_SUB).let { if (it == LANGUAGE_DUB) LANGUAGE_DUB else LANGUAGE_SUB })

    /** [LANGUAGE_SUB] or [LANGUAGE_DUB]: which version of an episode is picked when the show starts playing. */
    val preferredLanguage: StateFlow<String> = _preferredLanguage

    fun setPreferredLanguage(value: String) {
        if (value != LANGUAGE_SUB && value != LANGUAGE_DUB) return
        _preferredLanguage.value = value
        prefs.edit().putString(KEY_PREFERRED_LANGUAGE, value).apply()
    }

    /**
     * The stream the person chose by hand in the Sources panel for a show, kept for 3 days like the last played
     * source. It beats the preferred quality and language when the next episode picks its stream.
     */
    fun manualPickFor(anilistId: Int): com.ansu.anime.data.repository.LastPlayedSource? {
        val parts = prefs.getString("$KEY_MANUAL_PICK$anilistId", null)?.split('\t') ?: return null
        val sourceId = parts.getOrNull(0)?.toLongOrNull()
        val savedAt = parts.getOrNull(3)?.toLongOrNull()
        if (parts.size != 4 || sourceId == null || savedAt == null) return null
        if (System.currentTimeMillis() - savedAt > MANUAL_PICK_TTL_MILLIS) {
            prefs.edit().remove("$KEY_MANUAL_PICK$anilistId").apply()
            return null
        }
        return com.ansu.anime.data.repository.LastPlayedSource(sourceId, parts[1].ifEmpty { null }, parts[2].ifEmpty { null })
    }

    fun setManualPick(anilistId: Int, sourceId: Long, serverName: String?, label: String?) {
        // Tabs separate the fields; none of them can hold one.
        fun clean(text: String?) = text.orEmpty().replace('\t', ' ').replace('\n', ' ')
        prefs.edit()
            .putString("$KEY_MANUAL_PICK$anilistId", "$sourceId\t${clean(serverName)}\t${clean(label)}\t${System.currentTimeMillis()}")
            .apply()
    }

    private val _episodeGrid = MutableStateFlow(prefs.getBoolean(KEY_EPISODE_GRID, false))

    /** The landscape Episodes panel's style: false = list of cards, true = grid of numbered tiles. */
    val episodeGrid: StateFlow<Boolean> = _episodeGrid

    fun setEpisodeGrid(value: Boolean) {
        _episodeGrid.value = value
        prefs.edit().putBoolean(KEY_EPISODE_GRID, value).apply()
    }

    private val _subtitleSize = MutableStateFlow(prefs.getInt(KEY_SUBTITLE_SIZE, DEFAULT_SUBTITLE_SIZE).coerceIn(SUBTITLE_SIZE_RANGE))

    /** Subtitle text size in sp (player side panel > Subtitles). */
    val subtitleSize: StateFlow<Int> = _subtitleSize

    fun setSubtitleSize(value: Int) {
        val clean = value.coerceIn(SUBTITLE_SIZE_RANGE)
        _subtitleSize.value = clean
        prefs.edit().putInt(KEY_SUBTITLE_SIZE, clean).apply()
    }

    private val _subtitleHeight = MutableStateFlow(prefs.getInt(KEY_SUBTITLE_HEIGHT, DEFAULT_SUBTITLE_HEIGHT).coerceIn(SUBTITLE_HEIGHT_RANGE))

    /** How far the subtitles sit above the bottom edge of the video, in percent of the video height. */
    val subtitleHeight: StateFlow<Int> = _subtitleHeight

    fun setSubtitleHeight(value: Int) {
        val clean = value.coerceIn(SUBTITLE_HEIGHT_RANGE)
        _subtitleHeight.value = clean
        prefs.edit().putInt(KEY_SUBTITLE_HEIGHT, clean).apply()
    }

    private val _subtitleColor = MutableStateFlow(prefs.getInt(KEY_SUBTITLE_COLOR, DEFAULT_SUBTITLE_COLOR))

    /** Subtitle text colour (ARGB). */
    val subtitleColor: StateFlow<Int> = _subtitleColor

    fun setSubtitleColor(value: Int) {
        _subtitleColor.value = value
        prefs.edit().putInt(KEY_SUBTITLE_COLOR, value).apply()
    }

    private val _subtitleBgColor = MutableStateFlow(prefs.getInt(KEY_SUBTITLE_BG_COLOR, DEFAULT_SUBTITLE_BG_COLOR))

    /** Colour behind the subtitle text (ARGB; how see-through it is comes from [subtitleBgOpacity]). */
    val subtitleBgColor: StateFlow<Int> = _subtitleBgColor

    fun setSubtitleBgColor(value: Int) {
        _subtitleBgColor.value = value
        prefs.edit().putInt(KEY_SUBTITLE_BG_COLOR, value).apply()
    }

    private val _subtitleBgOpacity = MutableStateFlow(prefs.getInt(KEY_SUBTITLE_BG_OPACITY, DEFAULT_SUBTITLE_BG_OPACITY).coerceIn(0, 100))

    /** Density of the subtitle background in percent: 0 = none, 100 = solid. */
    val subtitleBgOpacity: StateFlow<Int> = _subtitleBgOpacity

    fun setSubtitleBgOpacity(value: Int) {
        val clean = value.coerceIn(0, 100)
        _subtitleBgOpacity.value = clean
        prefs.edit().putInt(KEY_SUBTITLE_BG_OPACITY, clean).apply()
    }

    private val _subtitleRoundedBg = MutableStateFlow(prefs.getBoolean(KEY_SUBTITLE_ROUNDED_BG, DEFAULT_SUBTITLE_ROUNDED_BG))

    /** True: a soft rounded bar behind each line of subtitles. False: one plain rectangle box behind the whole cue. */
    val subtitleRoundedBg: StateFlow<Boolean> = _subtitleRoundedBg

    fun setSubtitleRoundedBg(value: Boolean) {
        _subtitleRoundedBg.value = value
        prefs.edit().putBoolean(KEY_SUBTITLE_ROUNDED_BG, value).apply()
    }

    /** Puts size, height, colours and background back to their defaults. */
    fun resetSubtitleStyle() {
        setSubtitleSize(DEFAULT_SUBTITLE_SIZE)
        setSubtitleHeight(DEFAULT_SUBTITLE_HEIGHT)
        setSubtitleColor(DEFAULT_SUBTITLE_COLOR)
        setSubtitleBgColor(DEFAULT_SUBTITLE_BG_COLOR)
        setSubtitleBgOpacity(DEFAULT_SUBTITLE_BG_OPACITY)
        setSubtitleRoundedBg(DEFAULT_SUBTITLE_ROUNDED_BG)
    }

    private val _sourcePriority = MutableStateFlow(
        prefs.getString(KEY_SOURCE_PRIORITY, "").orEmpty().split(',').mapNotNull { it.toLongOrNull() },
    )

    /** Source ids in the order the person ranked them, most preferred first. Empty = no preference. */
    val sourcePriority: StateFlow<List<Long>> = _sourcePriority

    fun setSourcePriority(ids: List<Long>) {
        val clean = ids.distinct()
        _sourcePriority.value = clean
        prefs.edit().putString(KEY_SOURCE_PRIORITY, clean.joinToString(",")).apply()
    }

    /** Lower is better. Sources the person never ranked come after every ranked one. */
    fun rankOf(sourceId: Long?): Int {
        val list = _sourcePriority.value
        val index = if (sourceId == null) -1 else list.indexOf(sourceId)
        return if (index >= 0) index else list.size
    }

    private val _translateSubtitles = MutableStateFlow(prefs.getBoolean(KEY_TRANSLATE_SUBTITLES, false))

    /** True: subtitle lines are translated on the phone into [translateTarget] (Subtitles panel). Off by default. */
    val translateSubtitles: StateFlow<Boolean> = _translateSubtitles

    fun setTranslateSubtitles(value: Boolean) {
        _translateSubtitles.value = value
        prefs.edit().putBoolean(KEY_TRANSLATE_SUBTITLES, value).apply()
    }

    private val _translateTarget = MutableStateFlow(
        prefs.getString(KEY_TRANSLATE_TARGET, null) ?: java.util.Locale.getDefault().language,
    )

    /** The language subtitles are translated into, as a language code ("ar", "es"); starts as the phone's language. */
    val translateTarget: StateFlow<String> = _translateTarget

    fun setTranslateTarget(value: String) {
        _translateTarget.value = value
        prefs.edit().putString(KEY_TRANSLATE_TARGET, value).apply()
    }

    private val _raceSources = MutableStateFlow(prefs.getBoolean(KEY_RACE_SOURCES, true))

    /** True: when a stream has to be picked automatically, the best few are opened at once and the first to answer plays. */
    val raceSources: StateFlow<Boolean> = _raceSources

    fun setRaceSources(value: Boolean) {
        _raceSources.value = value
        prefs.edit().putBoolean(KEY_RACE_SOURCES, value).apply()
    }

    private val _downloadWifiOnly = MutableStateFlow(prefs.getBoolean(KEY_DOWNLOAD_WIFI_ONLY, false))

    /** True: downloads wait for an unmetered (Wi-Fi) connection. */
    val downloadWifiOnly: StateFlow<Boolean> = _downloadWifiOnly

    fun setDownloadWifiOnly(value: Boolean) {
        _downloadWifiOnly.value = value
        prefs.edit().putBoolean(KEY_DOWNLOAD_WIFI_ONLY, value).apply()
    }

    private val _downloadParallel = MutableStateFlow(prefs.getInt(KEY_DOWNLOAD_PARALLEL, DEFAULT_DOWNLOAD_PARALLEL).coerceIn(DOWNLOAD_PARALLEL_RANGE))

    /** How many episodes download at the same time. */
    val downloadParallel: StateFlow<Int> = _downloadParallel

    fun setDownloadParallel(value: Int) {
        val clean = value.coerceIn(DOWNLOAD_PARALLEL_RANGE)
        _downloadParallel.value = clean
        prefs.edit().putInt(KEY_DOWNLOAD_PARALLEL, clean).apply()
    }

    private val _downloadQuality = MutableStateFlow(
        prefs.getInt(KEY_DOWNLOAD_QUALITY, DOWNLOAD_QUALITY_SAME).let { if (it in DOWNLOAD_QUALITY_OPTIONS) it else DOWNLOAD_QUALITY_SAME },
    )

    /** Picture quality of a download: [DOWNLOAD_QUALITY_ASK] asks every time, [DOWNLOAD_QUALITY_SAME] follows the streaming quality. */
    val downloadQuality: StateFlow<Int> = _downloadQuality

    fun setDownloadQuality(value: Int) {
        if (value !in DOWNLOAD_QUALITY_OPTIONS) return
        _downloadQuality.value = value
        prefs.edit().putInt(KEY_DOWNLOAD_QUALITY, value).apply()
    }

    companion object {
        private const val KEY_ORIENTATION_LOCK = "orientation_lock"
        const val ORIENTATION_LANDSCAPE = "landscape"
        const val ORIENTATION_PORTRAIT = "portrait"
        const val ORIENTATION_SYSTEM = "system"
        val ORIENTATION_OPTIONS = listOf(ORIENTATION_LANDSCAPE, ORIENTATION_PORTRAIT, ORIENTATION_SYSTEM)
        private const val KEY_AUTOPLAY_NEXT = "autoplay_next"
        private const val KEY_INCOGNITO = "incognito"
        private const val KEY_SEEK_BAR_STYLE = "seek_bar_style"
        const val SEEK_STYLE_CLASSIC = "classic"
        private const val KEY_HIDE_EPISODE_BUTTONS = "hide_episode_buttons"
        private const val KEY_CAST_BUTTON = "cast_button"
        private const val KEY_CAST_UNLOCKED = "cast_unlocked"
        val SKIP_OPTIONS = listOf(5, 10, 15)
        /** "Any": no resolution is aimed for; playback starts on the first stream in the chosen language that answers. */
        const val QUALITY_ANY = 0
        val QUALITY_OPTIONS = listOf(QUALITY_ANY, 1080, 720, 480, 360)
        const val DEFAULT_QUALITY = 1080
        const val LANGUAGE_SUB = "sub"
        const val LANGUAGE_DUB = "dub"
        val SUBTITLE_SIZE_RANGE = 10..40
        val SUBTITLE_HEIGHT_RANGE = 0..40
        const val DEFAULT_SUBTITLE_SIZE = 18
        const val DEFAULT_SUBTITLE_HEIGHT = 8
        const val DEFAULT_SUBTITLE_COLOR = 0xFFFFFFFF.toInt()
        const val DEFAULT_SUBTITLE_BG_COLOR = 0xFF000000.toInt()
        const val DEFAULT_SUBTITLE_BG_OPACITY = 50
        const val DEFAULT_SUBTITLE_ROUNDED_BG = true
        const val DEFAULT_SKIP_SECONDS = 15 // the buttons were fixed at 15s before this was a setting

        const val DOWNLOAD_QUALITY_ASK = -1
        const val DOWNLOAD_QUALITY_SAME = -2
        val DOWNLOAD_QUALITY_OPTIONS = listOf(DOWNLOAD_QUALITY_ASK, DOWNLOAD_QUALITY_SAME, 1080, 720, 480, 360)
        val DOWNLOAD_PARALLEL_RANGE = 1..3
        const val DEFAULT_DOWNLOAD_PARALLEL = 2
        private const val KEY_TRANSLATE_SUBTITLES = "translate_subtitles"
        private const val KEY_TRANSLATE_TARGET = "translate_target"
        private const val KEY_RACE_SOURCES = "race_sources"
        private const val KEY_DOWNLOAD_WIFI_ONLY = "download_wifi_only"
        private const val KEY_DOWNLOAD_PARALLEL = "download_parallel"
        private const val KEY_DOWNLOAD_QUALITY = "download_quality"
        private const val KEY_DOUBLE_TAP = "double_tap_seek"
        private const val KEY_SWIPE_SEEK = "swipe_seek"
        private const val KEY_HOLD_SPEED = "hold_speed"
        private const val KEY_BRIGHTNESS = "brightness_gesture"
        private const val KEY_VOLUME = "volume_gesture"
        private const val KEY_PIP = "pip_enabled"
        private const val KEY_MANUAL_PICK = "manual_pick_"

        /** How long a stream picked by hand is kept: 3 days, the same as the last played source. */
        private const val MANUAL_PICK_TTL_MILLIS = 3L * 24 * 60 * 60 * 1000
        private const val KEY_AUTO_SOURCE_PICK = "auto_source_pick"
        private const val KEY_PREFERRED_QUALITY = "preferred_quality"
        private const val KEY_PREFERRED_LANGUAGE = "preferred_language"
        private const val KEY_EPISODE_GRID = "episode_grid"
        private const val KEY_SKIP_SECONDS = "skip_seconds"
        private const val KEY_SOURCE_PRIORITY = "source_priority"
        private const val KEY_SUBTITLE_SIZE = "subtitle_size"
        private const val KEY_SUBTITLE_HEIGHT = "subtitle_height"
        private const val KEY_SUBTITLE_COLOR = "subtitle_color"
        private const val KEY_SUBTITLE_BG_COLOR = "subtitle_bg_color"
        private const val KEY_SUBTITLE_BG_OPACITY = "subtitle_bg_opacity"
        private const val KEY_SUBTITLE_ROUNDED_BG = "subtitle_rounded_bg"
    }
}
