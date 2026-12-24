package com.ansu.anime.data.notify

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ansu.anime.AnsuApp
import com.ansu.anime.core.diagnostics.LogCategory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Looks for what the user asked to be told about while the app is closed: a followed show that has just released,
 * and a new episode of a followed show or of anything on the Watching list. It runs at the time AniList gives for the next
 * episode, on every app launch, and every 15 minutes (the shortest WorkManager allows) as a backup.
 *
 * The first time a show is seen it is only recorded (its newest aired episode becomes the starting point), so
 * following or watching a show never fires a notification for episodes that were already out.
 */
class ReleaseCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as? AnsuApp)?.container ?: return Result.success()
        val prefs = container.notificationPrefs
        if (!prefs.enabled.value) return Result.success()
        return try {
            // Runs can overlap (periodic, launch, air time); one at a time, so an episode is not posted twice.
            lock.withLock { check(container) }
            Result.success()
        } catch (error: Exception) {
            container.diagnostics.log(LogCategory.UPDATE, "Release check failed: ${error.message}")
            Result.retry()
        }
    }

    private suspend fun check(container: com.ansu.anime.di.AppContainer) {
        val prefs = container.notificationPrefs
        val notifier = container.releaseNotifier
        val followed = prefs.followedIds.value
        val watching = if (prefs.newEpisodes.value) watchingIds(container) else emptySet()
        val ids = followed + watching
        if (ids.isEmpty()) return

        val releases = container.aniListApi.getReleaseInfo(ids)
        // In the diagnostics log, so a missed notification can be traced to what the check saw.
        container.diagnostics.log(
            LogCategory.UPDATE,
            "Release check: ${watching.size} watching, ${followed.size} followed, ${releases.size} answered",
        )
        if (releases.isEmpty()) throw java.io.IOException("AniList returned nothing")
        scheduleAtAirTimes(releases)
        releases.forEach { info ->
            val isFollowed = info.id in followed
            val previousStatus = prefs.lastStatus(info.id)

            // An unreleased show that came out since the last look.
            if (isFollowed && previousStatus == "NOT_YET_RELEASED" && info.status != "NOT_YET_RELEASED") {
                // Keep the old status when the notification could not be posted, so the next check tries again.
                if (notifier.notifyReleased(info.id, info.title, info.posterUrl)) prefs.setLastStatus(info.id, info.status)
            } else {
                prefs.setLastStatus(info.id, info.status)
            }

            // A new episode: only for shows that are airing (or just started), never for a finished back-catalogue.
            // A show seen before its premiere starts from zero, so episode 1 is announced too.
            if (info.status == "NOT_YET_RELEASED") {
                prefs.setLastEpisode(info.id, 0)
                return@forEach
            }
            val aired = info.airedEpisodes ?: return@forEach
            val last = prefs.lastEpisode(info.id) ?: if (previousStatus == "NOT_YET_RELEASED") 0 else null
            // The finale turns the show FINISHED as it airs, so it counts if the show was airing last time.
            val justAired = info.status == "RELEASING" || previousStatus == "RELEASING" || previousStatus == "NOT_YET_RELEASED"
            when {
                last == null -> prefs.setLastEpisode(info.id, aired)
                aired > last && justAired -> {
                    // Remember the episode only once the notification was really handed over, so a check that ran
                    // before the Android 13 permission was granted does not swallow it.
                    if (notifier.notifyEpisode(info.id, info.title, aired, info.posterUrl)) prefs.setLastEpisode(info.id, aired)
                }
                aired > last -> prefs.setLastEpisode(info.id, aired)
            }
        }
    }

    /** Queues a check just after each episode that airs in the next day. */
    private fun scheduleAtAirTimes(releases: List<com.ansu.anime.anilist.AniListReleaseInfo>) {
        val now = System.currentTimeMillis() / 1000
        releases.mapNotNull { it.nextAiringAt }.distinct()
            .filter { it > now && it - now <= 24 * 60 * 60 }
            .forEach { airingAt ->
                val request = OneTimeWorkRequestBuilder<ReleaseCheckWorker>()
                    .setConstraints(constraints)
                    .setInitialDelay(airingAt - now + 60, TimeUnit.SECONDS)
                    .addTag(AIR_TIME_TAG)
                    .build()
                // Named by air time: queuing it again is ignored, and a running check never cancels itself.
                WorkManager.getInstance(applicationContext)
                    .enqueueUniqueWork("$AIR_TIME_TAG-$airingAt", ExistingWorkPolicy.KEEP, request)
            }
    }

    /** AniList ids of everything being watched: the signed-in Watching list plus the on-device one. */
    private suspend fun watchingIds(container: com.ansu.anime.di.AppContainer): Set<Int> {
        val remote = runCatching { container.aniListRepository.getCurrentlyWatching().map { it.mediaId } }
            .getOrDefault(emptyList())
        val local = runCatching {
            container.localListRepository.snapshot().filter { it.status == "CURRENT" }.map { it.anilistId }
        }.getOrDefault(emptyList())
        return (remote + local).toSet()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "ansu-release-check"
        private const val RUN_NOW_NAME = "ansu-release-check-now"
        private const val AIR_TIME_TAG = "ansu-release-air-time"
        private const val INTERVAL_MINUTES = 15L
        private val lock = Mutex()

        private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        /** Schedules the periodic check. Idempotent: an existing schedule is updated to the current interval. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReleaseCheckWorker>(INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(UNIQUE_WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        }

        /** One check right now (when a show is followed), so its starting point is recorded without waiting hours. */
        fun runSoon(context: Context) {
            val request = OneTimeWorkRequestBuilder<ReleaseCheckWorker>().setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniqueWork(RUN_NOW_NAME, ExistingWorkPolicy.REPLACE, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
            WorkManager.getInstance(context).cancelAllWorkByTag(AIR_TIME_TAG)
        }
    }
}
