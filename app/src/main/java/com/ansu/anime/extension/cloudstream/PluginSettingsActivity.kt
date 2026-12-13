package com.ansu.anime.extension.cloudstream

import android.content.Context
import android.content.Intent
import android.os.Bundle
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
        }
    }

    companion object {
        private var pending: ((Context) -> Unit)? = null

        fun open(context: Context, settings: (Context) -> Unit) {
            pending = settings
            context.startActivity(Intent(context, PluginSettingsActivity::class.java))
        }
    }
}
