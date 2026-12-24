@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.ansu.anime.data.download

import androidx.media3.common.C
import androidx.media3.common.util.Util
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.exoplayer.offline.DefaultDownloaderFactory
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.Downloader
import androidx.media3.exoplayer.offline.DownloaderFactory
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

private const val PARTS = 4
private const val CHUNK = 8L * 1024 * 1024

/** Single-file videos download in [PARTS] ranges at once; everything else goes to Media3's own downloaders. */
internal class SplitDownloaderFactory(
    private val cache: Cache,
    private val ranged: CacheDataSource.Factory,
    private val fallback: DefaultDownloaderFactory,
) : DownloaderFactory {
    override fun createDownloader(request: DownloadRequest): Downloader {
        val normal = fallback.createDownloader(request)
        val single = Util.inferContentTypeForUriAndMimeType(request.uri, request.mimeType) == C.CONTENT_TYPE_OTHER
        return if (single) SplitDownloader(request, cache, ranged, normal) else normal
    }
}

private class SplitDownloader(
    private val request: DownloadRequest,
    private val cache: Cache,
    private val factory: CacheDataSource.Factory,
    private val normal: Downloader,
) : Downloader {
    private val key = request.customCacheKey ?: request.uri.toString()
    private val writers = ConcurrentHashMap.newKeySet<CacheWriter>()

    @Volatile
    private var cancelled = false

    private fun spec(position: Long, length: Long) = DataSpec.Builder()
        .setUri(request.uri).setKey(key).setPosition(position).setLength(length)
        .setFlags(DataSpec.FLAG_ALLOW_CACHE_FRAGMENTATION)
        .build()

    override fun download(progressListener: Downloader.ProgressListener?) {
        try {
            val length = rangedLength()
            if (length > 2 * CHUNK) {
                downloadParts(length, progressListener)
                return
            }
        } catch (e: IOException) {
            // Some servers refuse extra connections. What was fetched stays, and one connection fetches the rest.
        }
        if (cancelled) throw InterruptedException()
        normal.download(progressListener)
    }

    /** The file's size if the server serves byte ranges, else -1. */
    private fun rangedLength(): Long {
        var length = ContentMetadata.getContentLength(cache.getContentMetadata(key))
        if (length == C.LENGTH_UNSET.toLong()) {
            val source = factory.createDataSourceForDownloading()
            length = try {
                source.open(spec(0, C.LENGTH_UNSET.toLong()))
            } finally {
                source.close()
            }
        }
        if (length <= 2 * CHUNK) return -1
        // Ask for the first byte not on disk yet: a ranged answer says so in Content-Range.
        var position = 1L
        while (position < length) {
            val cached = cache.getCachedLength(key, position, length - position)
            if (cached <= 0) break
            position += cached
        }
        if (position >= length) return -1
        val source = factory.createDataSourceForDownloading()
        return try {
            source.open(spec(position, 1))
            if (source.responseHeaders.keys.any { it.equals("Content-Range", ignoreCase = true) }) length else -1
        } finally {
            source.close()
        }
    }

    private fun downloadParts(length: Long, listener: Downloader.ProgressListener?) {
        val done = AtomicLong(cache.getCachedBytes(key, 0, length))
        val pool = Executors.newFixedThreadPool(PARTS)
        try {
            val results = ExecutorCompletionService<Unit>(pool)
            val starts = (0 until length step CHUNK).toList()
            for (start in starts) {
                results.submit {
                    if (cancelled) throw InterruptedException()
                    val writer = CacheWriter(
                        factory.createDataSourceForDownloading(),
                        spec(start, minOf(CHUNK, length - start)),
                        null,
                    ) { _, _, added ->
                        val total = done.addAndGet(added)
                        synchronized(done) { listener?.onProgress(length, total, total * 100f / length) }
                    }
                    writers.add(writer)
                    if (cancelled) writer.cancel()
                    try {
                        writer.cache()
                    } finally {
                        writers.remove(writer)
                    }
                }
            }
            repeat(starts.size) {
                try {
                    results.take().get()
                } catch (e: ExecutionException) {
                    throw e.cause as? IOException ?: IOException(e.cause)
                }
            }
            // A server can end a part early without an error. The single connection then fills the gap.
            if (!cache.isCached(key, 0, length)) throw IOException("Split download left a gap")
        } finally {
            writers.forEach { it.cancel() }
            pool.shutdownNow()
            // Wait for the parts to let go of the cache before anything else writes to it.
            var interrupted = false
            while (true) {
                try {
                    if (pool.awaitTermination(1, TimeUnit.SECONDS)) break
                } catch (e: InterruptedException) {
                    interrupted = true
                }
            }
            if (interrupted) Thread.currentThread().interrupt()
        }
    }

    override fun cancel() {
        cancelled = true
        writers.forEach { it.cancel() }
        normal.cancel()
    }

    override fun remove() = normal.remove()
}
