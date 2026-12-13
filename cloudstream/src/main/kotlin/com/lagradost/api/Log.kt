package com.lagradost.api

/**
 * The logger every vendored CloudStream file imports. Upstream declares it as an
 * `expect object` with an `actual` on each platform; this module is the merged
 * Android side, so the object is declared once and forwards to `android.util.Log`.
 */
object Log {
    fun d(tag: String, message: String) {
        android.util.Log.d(tag, message)
    }

    fun i(tag: String, message: String) {
        android.util.Log.i(tag, message)
    }

    fun w(tag: String, message: String) {
        android.util.Log.w(tag, message)
    }

    fun e(tag: String, message: String) {
        android.util.Log.e(tag, message)
    }
}
