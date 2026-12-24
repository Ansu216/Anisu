package com.ansu.anime.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ansu.anime.data.prefs.PosterFrameStyle

/**
 * The winter frame for vertical posters: a thin uneven ice border all round, a thicker crystal patch with a
 * snowflake in the top-left corner, and a small gift in the bottom-left corner. It draws on top of the poster
 * (so put it before `.clip(...)` is fine, it follows the poster's own rounded corners) and does nothing when
 * the poster frame is Off. Everything is measured against a 200 x 300 poster, so it scales to any size.
 */
fun Modifier.iceFrame(corner: Dp = 12.dp): Modifier = composed {
    // The chosen Christmas poster frame (Developer options > Poster frame); nothing when it is Off.
    when (LocalPosterFrame.current) {
        PosterFrameStyle.Off -> Modifier
        PosterFrameStyle.Candy -> Modifier.candyFrame(corner)
        PosterFrameStyle.Glass -> Modifier.glassFrame(corner)
    }
}
