package com.ansu.anime.ui.tv

import android.content.Context
import android.util.Base64
import com.ansu.anime.data.db.ContinueWatchingEntity
import com.ansu.anime.data.db.LocalListEntity
import com.ansu.anime.di.AppContainer
import fi.iki.elonen.NanoHTTPD
import java.io.DataInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

/**
 * Keeps a paired phone and TV in step over the home network. The pairing key comes from the QR code.
 * The phone starts every exchange: watch progress, library and repos merge both ways (newest wins), and
 * extensions the TV is missing are pushed to it. Removals are not copied across.
 */
object DeviceLink {
    const val PREFS = "device_link"
    private const val PORT = 47821
    private const val IV_BYTES = 12
    private const val MAX_BODY = 60 * 1024 * 1024
    private var server: NanoHTTPD? = null
    @Volatile private var syncing = false

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(context: Context): ByteArray? =
        prefs(context).getString("key", null)?.let { Base64.decode(it, Base64.NO_WRAP) }

    /** [host] is the TV's address on the phone, and null on the TV itself. */
    fun pair(context: Context, key: ByteArray, host: String?) {
        prefs(context).edit()
            .putString("key", Base64.encodeToString(key, Base64.NO_WRAP))
            .putString("host", host)
            .commit()
    }

    private fun seal(key: ByteArray, plain: ByteArray): ByteArray {
        val iv = ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        return iv + cipher(Cipher.ENCRYPT_MODE, key, iv).doFinal(plain)
    }

    private fun open(key: ByteArray, data: ByteArray): ByteArray =
        cipher(Cipher.DECRYPT_MODE, key, data.copyOfRange(0, IV_BYTES)).doFinal(data, IV_BYTES, data.size - IV_BYTES)

    private fun cipher(mode: Int, key: ByteArray, iv: ByteArray) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
    }

    private fun extensionDir(context: Context) = File(context.filesDir, "exts").apply { mkdirs() }

    private fun extensionFiles(context: Context) =
        extensionDir(context).listFiles()?.filter { it.isFile }.orEmpty()

    // ---- TV side -----------------------------------------------------------------------------------------------

    @Synchronized
    fun startServer(context: Context, container: AppContainer) {
        if (server != null || key(context) == null) return
        server = runCatching { Server(context.applicationContext, container).apply { start() } }.getOrNull()
    }

    private class Server(val context: Context, val container: AppContainer) : NanoHTTPD(PORT) {
        override fun serve(session: IHTTPSession): Response = runCatching {
            // Read on every request, so pairing again takes effect without a restart.
            val key = checkNotNull(key(context))
            val length = session.headers.getValue("content-length").toInt()
            require(length in (IV_BYTES + 1)..MAX_BODY)
            val body = ByteArray(length).also { DataInputStream(session.inputStream).readFully(it) }
            // Anything not sealed with the pairing key fails here, before it is looked at.
            val plain = open(key, body)
            val reply = when (session.uri) {
                "/sync" -> {
                    val incoming = JSONObject(String(plain))
                    runBlocking { merge(container, incoming) }
                    val have = extensionFiles(context).associate { it.name to it.length() }
                    val offered = incoming.getJSONObject("extensions")
                    val want = offered.keys().asSequence().filter { have[it] != offered.getLong(it) }.toList()
                    runBlocking { snapshot(context, container) }.put("want", JSONArray(want)).toString()
                }
                "/extension" -> {
                    install(plain)
                    "OK"
                }
                else -> error("Unknown request")
            }
            val sealed = seal(key, reply.toByteArray())
            newFixedLengthResponse(Response.Status.OK, "application/octet-stream", sealed.inputStream(), sealed.size.toLong())
        }.getOrElse { newFixedLengthResponse(Response.Status.FORBIDDEN, MIME_PLAINTEXT, "Refused") }

        /** Body: the file name, a newline, then the file. */
        private fun install(data: ByteArray) {
            val split = data.indexOf('\n'.code.toByte())
            val name = File(String(data, 0, split)).name
            val bytes = data.copyOfRange(split + 1, data.size)
            if (name.endsWith(".stremio")) {
                File(extensionDir(context), name).writeBytes(bytes)
                container.extensionManager.reloadAll()
            } else {
                require(name.endsWith(".ext"))
                val temp = File(context.cacheDir, "linked-$name").apply { writeBytes(bytes) }
                container.extensionManager.installPrivate(temp).getOrThrow()
            }
        }
    }

    // ---- Phone side --------------------------------------------------------------------------------------------

    /** Safe to call often; does nothing unless this device has paired with a TV. */
    fun sync(context: Context, container: AppContainer) {
        val host = prefs(context).getString("host", null) ?: return
        val key = key(context) ?: return
        if (syncing) return
        syncing = true
        container.backgroundScope.launch {
            // The TV being off or away is normal, so failures are silent and the next call tries again.
            runCatching {
                val files = extensionFiles(context).associateBy { it.name }
                val mine = snapshot(context, container)
                    .put("extensions", JSONObject(files.mapValues { it.value.length() }))
                val reply = JSONObject(String(open(key, post(host, "/sync", seal(key, mine.toString().toByteArray())))))
                merge(container, reply)
                val want = reply.getJSONArray("want")
                for (i in 0 until want.length()) {
                    val file = files[want.getString(i)] ?: continue
                    // One extension failing must not stop the others.
                    runCatching {
                        post(host, "/extension", seal(key, "${file.name}\n".toByteArray() + file.readBytes()))
                    }
                }
            }
            syncing = false
        }
    }

    private fun post(host: String, path: String, body: ByteArray): ByteArray {
        val connection = URL("http://$host:$PORT$path").openConnection() as HttpURLConnection
        connection.connectTimeout = 4_000
        connection.readTimeout = 60_000
        connection.doOutput = true
        connection.setFixedLengthStreamingMode(body.size)
        connection.setRequestProperty("Content-Type", "application/octet-stream")
        connection.outputStream.use { it.write(body) }
        check(connection.responseCode == 200)
        return connection.inputStream.use { it.readBytes() }
    }

    // ---- Shared data -------------------------------------------------------------------------------------------

    private suspend fun snapshot(context: Context, container: AppContainer): JSONObject {
        val watching = container.database.continueWatchingDao().observeAll().first().map { it.toJson() }
        val library = container.database.localListDao().getAll().map { it.toJson() }
        val names = container.extensionRepo.savedRepoNames()
        val repos = JSONObject()
        container.extensionRepo.savedRepoUrls().forEach { repos.put(it, names[it].orEmpty()) }
        return JSONObject()
            .put("watching", JSONArray(watching))
            .put("library", JSONArray(library))
            .put("repos", repos)
    }

    private suspend fun merge(container: AppContainer, data: JSONObject) {
        val watching = container.database.continueWatchingDao()
        val rows = data.getJSONArray("watching")
        for (i in 0 until rows.length()) {
            val row = rows.getJSONObject(i).toWatching()
            val current = watching.get(row.anilistId)
            if (current == null || row.lastWatchedAt > current.lastWatchedAt) watching.upsert(row)
        }
        val library = container.database.localListDao()
        val entries = data.getJSONArray("library")
        for (i in 0 until entries.length()) {
            val entry = entries.getJSONObject(i).toListEntry()
            val current = library.get(entry.anilistId)
            if (current == null || entry.updatedAt > current.updatedAt) library.upsert(entry)
        }
        val repos = data.getJSONObject("repos")
        val saved = container.extensionRepo.savedRepoUrls().toSet()
        repos.keys().forEach { if (it !in saved) container.extensionRepo.saveRepoUrl(it, repos.getString(it)) }
    }

    // JSONObject.put drops a null value, so an absent key reads back as null.
    private fun JSONObject.text(name: String): String? = if (has(name)) getString(name) else null
    private fun JSONObject.number(name: String): Int? = if (has(name)) getInt(name) else null

    private fun ContinueWatchingEntity.toJson() = JSONObject()
        .put("anilistId", anilistId).put("title", title).put("posterUrl", posterUrl).put("bannerUrl", bannerUrl)
        .put("episodeId", episodeId).put("episodeNumber", episodeNumber.toDouble()).put("episodeName", episodeName)
        .put("positionSeconds", positionSeconds).put("durationSeconds", durationSeconds)
        .put("sourceId", originExtensionSourceId?.toString()).put("lastWatchedAt", lastWatchedAt).put("isMovie", isMovie)

    private fun JSONObject.toWatching() = ContinueWatchingEntity(
        anilistId = getInt("anilistId"),
        title = getString("title"),
        posterUrl = text("posterUrl"),
        bannerUrl = text("bannerUrl"),
        episodeId = getString("episodeId"),
        episodeNumber = getDouble("episodeNumber").toFloat(),
        episodeName = getString("episodeName"),
        positionSeconds = getLong("positionSeconds"),
        durationSeconds = getLong("durationSeconds"),
        originExtensionSourceId = text("sourceId")?.toLong(),
        lastWatchedAt = getLong("lastWatchedAt"),
        isMovie = getBoolean("isMovie"),
    )

    private fun LocalListEntity.toJson() = JSONObject()
        .put("anilistId", anilistId).put("title", title).put("posterUrl", posterUrl).put("bannerUrl", bannerUrl)
        .put("description", description).put("genresCsv", genresCsv).put("year", year).put("averageScore", averageScore)
        .put("episodes", episodes).put("isFavourite", isFavourite).put("status", status).put("progress", progress)
        .put("updatedAt", updatedAt).put("format", format)

    private fun JSONObject.toListEntry() = LocalListEntity(
        anilistId = getInt("anilistId"),
        title = getString("title"),
        posterUrl = text("posterUrl"),
        bannerUrl = text("bannerUrl"),
        description = text("description"),
        genresCsv = getString("genresCsv"),
        year = number("year"),
        averageScore = number("averageScore"),
        episodes = number("episodes"),
        isFavourite = getBoolean("isFavourite"),
        status = text("status"),
        progress = getInt("progress"),
        updatedAt = getLong("updatedAt"),
        format = text("format"),
    )
}
