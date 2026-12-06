package com.lagradost.cloudstream3

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import java.lang.ref.WeakReference

/**
 * The CloudStream app's application class. Plugins are compiled against the app, not only the plugin library, and
 * most of them touch this class (for `getKey` / `setKey` storage or the app `context`), so without it every plugin
 * fails to load with "Missing class com.lagradost.cloudstream3.CloudStreamApp". Anisu provides it under the same name
 * (it is never started as an Application): the storage is a private SharedPreferences file, values stored as JSON.
 */
open class CloudStreamApp {
    companion object {
        private const val PREFS = "cloudstream_plugin_data"

        private var contextRef: WeakReference<Context>? = null

        /** The application context; Anisu sets it at startup. */
        var context: Context?
            get() = contextRef?.get()
            set(value) { contextRef = value?.let { WeakReference(it.applicationContext ?: it) } }

        /** Walks up a context wrapper chain to the Activity it belongs to. */
        tailrec fun Context.getActivity(): Activity? = when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.getActivity()
            else -> null
        }

        // Values are stored as text with a one-letter type tag. Jackson (the library's mapper) is only a runtime
        // dependency of this module, so it cannot be named here; plain values, maps and lists cover what plugins store.
        private fun toJsonText(value: Any?): String? = when (value) {
            null -> null
            is String -> "s:$value"
            is Boolean -> "b:$value"
            is Int -> "i:$value"
            is Long -> "l:$value"
            is Float -> "f:$value"
            is Double -> "d:$value"
            is Map<*, *> -> "j:" + org.json.JSONObject(value).toString()
            is Collection<*> -> "j:" + org.json.JSONArray(value).toString()
            else -> null
        }

        private fun <T> fromJsonText(text: String, type: Class<T>): T? {
            if (text.length < 2 || text[1] != ':') return null
            val body = text.substring(2)
            val value: Any? = when (text[0]) {
                's' -> body
                'b' -> body.toBooleanStrictOrNull()
                'i' -> body.toIntOrNull()
                'l' -> body.toLongOrNull()
                'f' -> body.toFloatOrNull()
                'd' -> body.toDoubleOrNull()
                'j' -> runCatching {
                    if (body.startsWith("[")) org.json.JSONArray(body).let { a -> (0 until a.length()).map { a.get(it) } }
                    else org.json.JSONObject(body).let { o -> o.keys().asSequence().associateWith { k -> o.get(k) } }
                }.getOrNull()
                else -> null
            }
            @Suppress("UNCHECKED_CAST")
            return if (value != null && (type.isInstance(value) || type == Any::class.java)) value as T else null
        }

        private fun prefs() = context?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        @PublishedApi
        internal fun join(folder: String, path: String) = "$folder/$path"

        fun <T : Any> setKeyClass(path: String, value: T) {
            runCatching { toJsonText(value)?.let { prefs()?.edit()?.putString(path, it)?.apply() } }
        }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? = runCatching {
            prefs()?.getString(path, null)?.let { fromJsonText(it, valueType) }
        }.getOrNull()

        fun <T> setKey(path: String, value: T) {
            runCatching {
                if (value == null) prefs()?.edit()?.remove(path)?.apply()
                else toJsonText(value)?.let { prefs()?.edit()?.putString(path, it)?.apply() }
            }
        }

        fun <T> setKey(folder: String, path: String, value: T) = setKey(join(folder, path), value)

        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? =
            getKeyClass(path, T::class.java) ?: defVal

        inline fun <reified T : Any> getKey(path: String): T? = getKeyClass(path, T::class.java)

        inline fun <reified T : Any> getKey(folder: String, path: String): T? = getKey(join(folder, path))

        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? =
            getKey(join(folder, path), defVal)

        fun getKeys(folder: String): List<String>? =
            prefs()?.all?.keys?.filter { it.startsWith("$folder/") }

        fun removeKey(path: String) {
            runCatching { prefs()?.edit()?.remove(path)?.apply() }
        }

        fun removeKey(folder: String, path: String) = removeKey(join(folder, path))

        fun removeKeys(folder: String): Int? {
            val keys = getKeys(folder) ?: return null
            runCatching { prefs()?.edit()?.apply { keys.forEach { remove(it) } }?.apply() }
            return keys.size
        }
    }
}
