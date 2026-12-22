package com.ansu.anime.ui.home

import com.ansu.anime.anilist.AniListMedia

/** A show the user has been watching; [weight] says how much its recommendations count. */
internal data class PickSeed(val id: Int, val title: String, val weight: Double = 1.0)

internal data class RankedPick(val media: AniListMedia, val becauseOf: String)

private const val MAX_PER_SEED = 3

/**
 * Ranks every recommendation of every seed together. A title scores higher when several shows point to it,
 * when those shows were watched recently, when its genres match the user's and when it is well rated.
 */
internal fun rankPicks(
    seeds: List<PickSeed>,
    recommendations: Map<Int, List<AniListMedia>>,
    excluded: Set<Int>,
    genreCounts: Map<String, Int>,
    limit: Int = 8,
): List<RankedPick> {
    val topGenre = genreCounts.values.maxOrNull() ?: 0
    val support = LinkedHashMap<Int, MutableList<Pair<PickSeed, Double>>>()
    val media = HashMap<Int, AniListMedia>()
    for (seed in seeds) {
        recommendations[seed.id].orEmpty().forEachIndexed { rank, rec ->
            if (rec.id in excluded) return@forEachIndexed
            media[rec.id] = rec
            support.getOrPut(rec.id) { mutableListOf() } += seed to seed.weight / (1.0 + 0.25 * rank)
        }
    }
    val ranked = support.entries.sortedByDescending { (id, from) ->
        val rec = media.getValue(id)
        val genreMatch = if (topGenre == 0 || rec.genres.isEmpty()) 0.0
        else rec.genres.sumOf { (genreCounts[it] ?: 0).toDouble() / topGenre } / rec.genres.size
        val quality = 0.6 + (rec.averageScore ?: 65) / 160.0
        from.sumOf { it.second } * (1.0 + 0.5 * genreMatch) * quality
    }
    // No single show may fill the whole banner.
    val used = HashMap<Int, Int>()
    val picks = mutableListOf<RankedPick>()
    for ((id, from) in ranked) {
        if (picks.size >= limit) break
        val seed = from.maxByOrNull { it.second }!!.first
        val count = used[seed.id] ?: 0
        if (count >= MAX_PER_SEED) continue
        used[seed.id] = count + 1
        picks += RankedPick(media.getValue(id), seed.title)
    }
    return picks
}
