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

        // The library's Jackson mapper is only a runtime dependency here, so it is called by reflection.
        private fun toJsonText(value: Any?): String {
            val m: Any = mapper
            return m.javaClass.getMethod("writeValueAsString", Any::class.java).invoke(m, value) as String
        }

        private fun <T> fromJsonText(text: String, type: Class<T>): T? {
            val m: Any = mapper
            @Suppress("UNCHECKED_CAST")
            return m.javaClass.getMethod("readValue", String::class.java, Class::class.java).invoke(m, text, type) as T?
        }

        private fun prefs() = context?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        @PublishedApi
        internal fun join(folder: String, path: String) = "$folder/$path"

        fun <T : Any> setKeyClass(path: String, value: T) {
            runCatching { prefs()?.edit()?.putString(path, toJsonText(value))?.apply() }
        }

        fun <T : Any> getKeyClass(path: String, valueType: Class<T>): T? = runCatching {
            prefs()?.getString(path, null)?.let { fromJsonText(it, valueType) }
        }.getOrNull()

        fun <T> setKey(path: String, value: T) {
            runCatching {
                if (value == null) prefs()?.edit()?.remove(path)?.apply()
                else prefs()?.edit()?.putString(path, toJsonText(value))?.apply()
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
