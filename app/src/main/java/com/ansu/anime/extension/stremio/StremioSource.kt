package com.ansu.anime.extension.stremio

import com.ansu.anime.core.model.AnimeFilterList
import com.ansu.anime.core.model.AnimesPage
import com.ansu.anime.core.model.MediaOrigin
import com.ansu.anime.core.model.SAnime
import com.ansu.anime.core.model.SEpisode
import com.ansu.anime.core.model.SubtitleTrack
import com.ansu.anime.core.model.Video
import com.ansu.anime.extension.api.AnimeCatalogueSource
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private val http = OkHttpClient.Builder().callTimeout(30, TimeUnit.SECONDS).build()
private const val KITSU = "https://anime-kitsu.strem.fun"

internal suspend fun fetchJson(url: String): JSONObject = withContext(Dispatchers.IO) {
    http.newCall(Request.Builder().url(url).build()).execute().use {
        if (!it.isSuccessful) error("HTTP ${it.code}")
        JSONObject(it.body!!.string())
    }
}

private fun JSONArray?.objects() = if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }

/**
 * A Stremio stream addon. Titles and episodes come from the Kitsu addon (one entry per season, like AniList),
 * and the streams for a `kitsu:` id come from this addon.
 */
class StremioSource(manifestUrl: String, manifest: JSONObject) : AnimeCatalogueSource {
    private val base = manifestUrl.substringBefore("/manifest.json")
    override val name: String = manifest.getString("name")
    override val lang = "all"
    override val baseUrl = base
    override val id: Long = MessageDigest.getInstance("MD5").digest("stremio/$manifestUrl".toByteArray())
        .take(8).fold(0L) { acc, b -> (acc shl 8) or (b.toLong() and 0xff) } and Long.MAX_VALUE

    private val types = manifest.optJSONArray("types")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty()

    override suspend fun getPopularAnime(page: Int) = catalog("$KITSU/catalog/anime/kitsu-anime-popular.json", page)

    override suspend fun getSearchAnime(page: Int, query: String, filters: AnimeFilterList) =
        catalog("$KITSU/catalog/anime/kitsu-anime-list/search=${encode(query)}.json", page)

    private fun encode(text: String) = URLEncoder.encode(text, "UTF-8").replace("+", "%20")

    private suspend fun catalog(url: String, page: Int): AnimesPage {
        if (page > 1) return AnimesPage(emptyList(), false)
        val list = fetchJson(url).optJSONArray("metas").objects().map { meta ->
            val kitsu = meta.getString("id")
            SAnime(
                id = "$id:$kitsu",
                title = meta.optString("name"),
                posterUrl = meta.optString("poster").ifBlank { null },
                format = if (meta.optString("type") == "movie") "Movie" else null,
                origin = MediaOrigin.Extension(sourceId = id, urlPath = kitsu),
            )
        }
        return AnimesPage(list, false)
    }

    override suspend fun getEpisodeList(anime: SAnime): List<SEpisode> {
        val kitsu = anime.id.substringAfter(':')
        val meta = fetchJson("$KITSU/meta/anime/$kitsu.json").getJSONObject("meta")
        val videos = meta.optJSONArray("videos").objects()
        if (videos.isEmpty()) return listOf(SEpisode(id = "$id:movie:$kitsu", name = anime.title, episodeNumber = 1f, sourceId = id))
        return videos.map {
            val number = it.optInt("episode", 1)
            SEpisode(
                id = "$id:series:${it.getString("id")}",
                name = it.optString("title").ifBlank { "Episode $number" },
                episodeNumber = number.toFloat(),
                thumbnailUrl = it.optString("thumbnail").ifBlank { null },
                sourceId = id,
            )
        }
    }

    override suspend fun getVideoList(episode: SEpisode): List<Video> {
        val (_, kind, videoId) = episode.id.split(":", limit = 3)
        // Anime addons declare "anime"; general ones only know "series" and "movie".
        val type = if ("anime" in types) "anime" else kind
        return fetchJson("$base/stream/$type/$videoId.json").optJSONArray("streams").objects().mapNotNull { s ->
            // Only direct links: torrent (infoHash) and web-page streams cannot be played by this app.
            val url = s.optString("url")
            if (!url.startsWith("http")) return@mapNotNull null
            val headers = s.optJSONObject("behaviorHints")?.optJSONObject("proxyHeaders")?.optJSONObject("request")
            Video(
                url = url,
                quality = s.optString("name").ifBlank { s.optString("title") }.replace('\n', ' ').ifBlank { "Auto" },
                sourceLabel = name,
                headers = headers?.keys()?.asSequence()?.associateWith { headers.getString(it) }.orEmpty(),
                subtitleTracks = s.optJSONArray("subtitles").objects()
                    .map { SubtitleTrack(it.optString("url"), it.optString("lang")) },
            )
        }
    }
}
