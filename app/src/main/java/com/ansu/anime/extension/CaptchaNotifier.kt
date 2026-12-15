package com.ansu.anime.extension

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ansu.anime.MainActivity
import com.ansu.anime.R
import com.ansu.anime.core.diagnostics.Diagnostics
import com.ansu.anime.core.diagnostics.LogCategory
import com.ansu.anime.core.util.NotificationIcons

/**
 * Tells the person, with a real system notification, that a source needs a captcha solved before it works
 * (Extensions shows a Verify button on it). Each site is announced once; once it checks out again it can be
 * announced anew if the problem comes back.
 */
class CaptchaNotifier(
    private val context: Context,
    private val diagnostics: Diagnostics? = null,
) {
    private val prefs = context.getSharedPreferences("captcha_notified", Context.MODE_PRIVATE)

    /** Posts the notification for [sourceName] on [host] unless that site was already announced. */
    fun notifyNeeded(sourceName: String, host: String) {
        if (prefs.getBoolean(host, false)) return
        if (post(sourceName, host)) prefs.edit().putBoolean(host, true).apply()
    }

    /** The site checked out fine (or was solved): a later challenge is news again. */
    fun clear(host: String) {
        if (prefs.contains(host)) prefs.edit().remove(host).apply()
        runCatching { NotificationManagerCompat.from(context).cancel(notificationId(host)) }
    }

    private fun notificationId(host: String) = BASE_ID + (host.hashCode() and 0xFFFF)

    @SuppressLint("MissingPermission")
    private fun post(sourceName: String, host: String): Boolean {
        val enabled = runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }.getOrDefault(false)
        val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!enabled || !permitted) {
            diagnostics?.log(LogCategory.APP, "Captcha notification for $host not posted: notifications are blocked")
            return false
        }
        // A request that was stopped inside the network layer only knows the site, not the source's name.
        val named = sourceName != host
        return runCatching {
            ensureChannel()
            val open = PendingIntent.getActivity(
                context,
                notificationId(host),
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setLargeIcon(NotificationIcons.largeIcon(context))
                .setContentTitle(if (named) "$sourceName needs verification" else "A source needs verification")
                .setContentText("Solve the captcha in Extensions > Installed to use it")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "$host is asking for a human check. Open Extensions > Installed and tap Verify on " +
                            (if (named) sourceName else "the source that uses it") + "; once it is solved the source works again.",
                    ),
                )
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(open)
                .build()
            NotificationManagerCompat.from(context).notify(notificationId(host), notification)
            diagnostics?.log(LogCategory.APP, "Posted captcha notification for $host")
            true
        }.getOrElse {
            diagnostics?.log(LogCategory.APP, "Captcha notification for $host failed: ${it.message}")
            false
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Source verification", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Tells you when a source needs a captcha solved before it works."
            },
        )
    }

    private companion object {
        const val CHANNEL_ID = "ansu_source_verification"
        const val BASE_ID = 2000
    }
}
