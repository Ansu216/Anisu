package com.ansu.anime.data.prefs

import android.content.Context
import com.ansu.anime.anilist.AniListFeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The order and visibility of the home screen's sections, chosen in Settings > Home layout.
 * Stored as two comma-separated key lists in SharedPreferences; unknown saved keys are dropped
 * and sections added by a later version append at the end, so an old file never breaks the home.
 */
class HomeLayoutPrefs(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("ansu_home_layout", Context.MODE_PRIVATE)

    private val _order = MutableStateFlow(loadOrder())
    /** Every section key in the order it should render. */
    val order: StateFlow<List<String>> = _order

    private val _hidden = MutableStateFlow(loadHidden())
    /** Section keys the user switched off. */
    val hidden: StateFlow<Set<String>> = _hidden

    private fun loadOrder(): List<String> {
        val saved = prefs.getString(KEY_ORDER, null)?.split(",")?.filter { it.isNotBlank() }.orEmpty()
        val known = saved.filter { it in DEFAULT_ORDER }
        return known + DEFAULT_ORDER.filter { it !in known }
    }

    private fun loadHidden(): Set<String> =
        prefs.getString(KEY_HIDDEN, null)?.split(",")?.filter { it in DEFAULT_ORDER }?.toSet().orEmpty()

    /** Moves a section one slot earlier ([delta] = -1) or later (+1) in the order. */
    fun move(key: String, delta: Int) {
        val current = _order.value.toMutableList()
        val from = current.indexOf(key)
        val to = from + delta
        if (from < 0 || to !in current.indices) return
        current.add(to, current.removeAt(from))
        _order.value = current
        prefs.edit().putString(KEY_ORDER, current.joinToString(",")).apply()
    }

    /** Saves a whole new order at once, as a drag-and-drop reorder produces it. */
    fun setOrder(keys: List<String>) {
        val known = keys.filter { it in DEFAULT_ORDER }.distinct()
        val next = known + DEFAULT_ORDER.filter { it !in known }
        if (next == _order.value) return
        _order.value = next
        prefs.edit().putString(KEY_ORDER, next.joinToString(",")).apply()
    }

    /** Shows or hides one section. */
    fun setHidden(key: String, hidden: Boolean) {
        val current = if (hidden) _hidden.value + key else _hidden.value - key
        _hidden.value = current
        prefs.edit().putString(KEY_HIDDEN, current.joinToString(",")).apply()
    }

    /** Back to the original order with everything visible. */
    fun reset() {
        _order.value = DEFAULT_ORDER
        _hidden.value = emptySet()
        prefs.edit().remove(KEY_ORDER).remove(KEY_HIDDEN).apply()
    }

    companion object {
        private const val KEY_ORDER = "order"
        private const val KEY_HIDDEN = "hidden"

        const val CONTINUE_WATCHING = "continue_watching"
        const val NEXT_WATCH = "next_watch"

        /** A catalogue row's section key is its [AniListFeed] name. */
        fun feedKey(feed: AniListFeed): String = feed.name

        /** The home's original section order. */
        val DEFAULT_ORDER: List<String> = listOf(
            CONTINUE_WATCHING,
            NEXT_WATCH,
        ) + AniListFeed.entries.map { it.name }

        /** Display name for a section key, for the Settings list. */
        fun titleFor(key: String): String = when (key) {
            CONTINUE_WATCHING -> "Continue Watching"
            NEXT_WATCH -> "Your Next Watch"
            else -> AniListFeed.entries.firstOrNull { it.name == key }?.title ?: key
        }
    }
}
