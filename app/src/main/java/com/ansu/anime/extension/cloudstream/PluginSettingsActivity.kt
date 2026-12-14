package com.ansu.anime.extension.cloudstream

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager

/**
 * CloudStream plugins draw their settings as dialogs and expect an AppCompatActivity to show them on, which the main
 * screen is not. This see-through activity hosts them and closes with the dialog.
 */
class PluginSettingsActivity : AppCompatActivity() {
    private var lostFocus = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(null) // never restore a plugin's fragment: its class is not on the app's class loader
        val open = pending
        if (open == null || savedInstanceState != null) return finish()
        setContentView(View(this).apply { setOnClickListener { finish() } })
        supportFragmentManager.registerFragmentLifecycleCallbacks(object : FragmentManager.FragmentLifecycleCallbacks() {
            override fun onFragmentDetached(fm: FragmentManager, f: Fragment) {
                if (fm.fragments.isEmpty() && !isChangingConfigurations) finish()
            }
        }, false)
        runCatching { open(this) }.onFailure {
            CloudStreamRuntime.report("Plugin settings failed to open", it)
            Toast.makeText(this, "This plugin's settings can't be opened in Anisu", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        // Safety net: if the plugin showed nothing (no fragment, no dialog taking focus), do not leave an empty
        // screen behind.
        handler.postDelayed({
            if (!isFinishing && !lostFocus && supportFragmentManager.fragments.isEmpty()) {
                Toast.makeText(this, "This plugin has no settings to show", Toast.LENGTH_SHORT).show()
                finish()
            }
        }, 1500)
    }

    /** A plugin that uses a plain AlertDialog (not a fragment) takes window focus; when it closes, so does this. */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) lostFocus = true
        else if (lostFocus && !isChangingConfigurations && supportFragmentManager.fragments.isEmpty()) finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        private var pending: ((Context) -> Unit)? = null

        fun open(context: Context, settings: (Context) -> Unit) {
            pending = settings
            context.startActivity(Intent(context, PluginSettingsActivity::class.java))
        }
    }
}
