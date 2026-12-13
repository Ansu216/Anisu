package com.lagradost.cloudstream3.extractors

import com.fasterxml.jackson.annotation.JsonProperty
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.utils.ExtractorApi
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.ExtractorLinkType
import com.lagradost.cloudstream3.utils.Qualities
import com.lagradost.cloudstream3.utils.newExtractorLink
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * In CloudStream this extractor lives in the app module, not in the plugin library, so plugins that
 * use it (SoraStream, and everything built on it such as its `TravelR` subclass) link against
 * `com.lagradost.cloudstream3.extractors.GMPlayer` from the host. Anisu carries it for the same
 * reason it carries the `Plugin` shim: without it the plugin class fails to verify and the whole
 * plugin is dropped ("Missing class ..."). Kept identical to upstream `library`'s version
 * (v4.6.0 `GMPlayer.kt`), only the response parse follows this library's `parsedSafe` helper.
 */
open class GMPlayer : ExtractorApi() {
    override val name = "GM Player"
    override val mainUrl = "https://gmplayer.xyz"
    override val requiresReferer = true

    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit,
    ) {
        val ref = referer ?: return
        val id = url.substringAfter("/video/").substringBefore("/")

        val video = app.post(
            "$mainUrl/player/index.php?data=$id&do=getVideo",
            headers = mapOf(
                "accept" to "*/*",
                "referer" to ref,
                "x-requested-with" to "XMLHttpRequest",
                "origin" to mainUrl,
            ),
            data = mapOf("hash" to id, "r" to ref),
        ).parsedSafe<GmResponse>()?.videoSource ?: return

        callback.invoke(
            newExtractorLink(
                source = this.name,
                name = this.name,
                url = video,
                type = ExtractorLinkType.M3U8,
            ) {
                this.referer = ref
                this.quality = Qualities.Unknown.value
                this.headers = mapOf("accept" to "*/*")
            }
        )
    }

    @Serializable
    data class GmResponse(
        @JsonProperty("videoSource") @SerialName("videoSource") val videoSource: String? = null,
    )
}
