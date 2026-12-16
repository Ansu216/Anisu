package com.ansu.anime.data.prefs

/**
 * The Christmas frame drawn around vertical posters (a Developer option). Only one can be on at a time,
 * because they all sit on the poster's edge.
 *
 *  - [Ice]: the first winter frame: thin uneven ice, a snowflake patch top-left and a gift bottom-left.
 *  - [Candy]: a candy-cane striped band with holly and snow in the top-left corner.
 *  - [Glass]: thin icy-blue glass all round, icicles along the top, a snowflake top-left and a gift bottom-left.
 */
enum class PosterFrameStyle(val key: String, val label: String) {
    Off("off", "Off"),
    Ice("ice", "Ice"),
    Candy("candy", "Candy cane"),
    Glass("glass", "Icy glass");

    companion object {
        fun fromKey(key: String?): PosterFrameStyle = entries.firstOrNull { it.key == key } ?: Off
    }
}
