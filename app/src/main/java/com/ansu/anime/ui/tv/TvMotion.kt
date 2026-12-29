package com.ansu.anime.ui.tv

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ansu.anime.di.AppContainer
import com.ansu.anime.ui.player.getWithRetry
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay

/** What the remote is resting on; the Home backdrop follows it. */
data class Spotlight(val anilistId: Int?, val title: String, val image: String?, val meta: String = "", val description: String? = null)

object TvSpotlight {
    var current by mutableStateOf<Spotlight?>(null)
}

fun Modifier.tvSpotlight(anilistId: Int?, title: String, image: String?, meta: String = "", description: String? = null): Modifier =
    onFocusChanged { if (it.hasFocus) TvSpotlight.current = Spotlight(anilistId, title, image, meta, description) }

private val BackdropShade = Brush.verticalGradient(0f to Color.Transparent, 0.4f to Color.Black.copy(alpha = 0.3f), 1f to Color.Black.copy(alpha = 0.95f))

/** The focused show's banner behind Home, with its title logo sliding in. */
@Composable
fun TvBackdrop(container: AppContainer) {
    var shown by remember { mutableStateOf<Spotlight?>(null) }
    // Waits for the remote to rest, so fast scrolling neither flickers nor loads every banner on the way.
    // Watched as a flow, so a D-pad press does not recompose the backdrop.
    LaunchedEffect(Unit) {
        snapshotFlow { TvSpotlight.current }.collectLatest {
            delay(500)
            shown = it
        }
    }
    Crossfade(shown, animationSpec = androidx.compose.animation.core.snap(), label = "tvBackdrop") { spot ->
        if (spot == null) return@Crossfade
        var logo by remember { mutableStateOf<String?>(null) }
        val slide = remember { Animatable(0f) }
        LaunchedEffect(spot) {
            logo = spot.anilistId?.let { container.artworkRepository.getWithRetry(it) }?.logoUrl
            slide.animateTo(1f, tween(450))
        }
        Box(Modifier.fillMaxSize()) {
            AsyncImage(spot.image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.85f), 0.65f to Color.Transparent)))
            Box(Modifier.fillMaxSize().background(BackdropShade))
            androidx.compose.foundation.layout.Column(
                Modifier.padding(start = 110.dp, top = 24.dp).width(420.dp).graphicsLayer {
                    alpha = slide.value
                    translationX = (1f - slide.value) * -40.dp.toPx()
                },
            ) {
                if (logo != null) {
                    AsyncImage(logo, spot.title, Modifier.width(260.dp).height(84.dp), alignment = Alignment.CenterStart, contentScale = ContentScale.Fit)
                } else {
                    Line(spot.title, 28, 2)
                }
                if (spot.meta.isNotEmpty()) Line(spot.meta, 13, 1)
                // AniList descriptions carry HTML tags.
                spot.description?.let { Line(it.replace(Regex("<[^>]*>"), "").trim(), 13, 3) }
            }
        }
    }
}

@Composable
private fun Line(text: String, size: Int, lines: Int) {
    androidx.compose.material3.Text(
        text,
        Modifier.padding(top = 6.dp),
        color = Color.White,
        fontSize = androidx.compose.ui.unit.TextUnit(size.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp),
        maxLines = lines,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
    )
}

/** Keeps the focused item a fifth of the way in, so the row or page glides underneath it. */
@OptIn(ExperimentalFoundationApi::class)
object TvGlide : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        offset - ((containerSize - size) * 0.2f).coerceAtLeast(0f)
}
