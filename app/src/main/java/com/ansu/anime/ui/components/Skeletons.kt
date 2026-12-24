package com.ansu.anime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ansu.anime.ui.theme.AnsuColors

@Composable
private fun Bone(modifier: Modifier, shape: Shape = RoundedCornerShape(8.dp)) {
    Box(modifier.clip(shape).background(AnsuColors.BackgroundElevated).shimmer())
}

/** One poster with its title line. */
@Composable
fun PosterSkeleton(modifier: Modifier = Modifier) {
    Column(modifier) {
        Bone(Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Spacer(Modifier.height(8.dp))
        Bone(Modifier.fillMaxWidth(0.8f).height(12.dp))
    }
}

@Composable
fun PosterGridSkeleton(columns: Int, modifier: Modifier = Modifier, rows: Int = 4) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(columns) { PosterSkeleton(Modifier.weight(1f)) }
            }
        }
    }
}

/** Thumbnail (or avatar) rows with two text lines. */
@Composable
fun ListSkeleton(modifier: Modifier = Modifier, rows: Int = 5, circle: Boolean = false, sidePadding: Dp = 20.dp) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = sidePadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(rows) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (circle) Bone(Modifier.size(40.dp), CircleShape) else Bone(Modifier.width(64.dp).height(88.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Bone(Modifier.fillMaxWidth(0.65f).height(14.dp))
                    Spacer(Modifier.height(10.dp))
                    Bone(Modifier.fillMaxWidth(0.9f).height(10.dp))
                }
            }
        }
    }
}

/** Paragraph lines for a document page. */
@Composable
fun TextSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        repeat(12) { line ->
            Bone(Modifier.fillMaxWidth(if (line % 4 == 3) 0.55f else 1f).height(12.dp))
            Spacer(Modifier.height(if (line % 4 == 3) 24.dp else 10.dp))
        }
    }
}

/** A character or staff profile before it arrives: the facts card, then the bio paragraphs. */
@Composable
fun ProfileSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Label and value widths differ a little, so the rows read as text.
            listOf(0.6f to 0.5f, 0.75f to 0.85f, 0.9f to 0.4f, 0.5f to 0.7f).forEach { (label, value) ->
                Row(Modifier.height(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(0.34f)) { Bone(Modifier.fillMaxWidth(label).height(12.dp)) }
                    Box(Modifier.weight(0.66f)) { Bone(Modifier.fillMaxWidth(value).height(12.dp)) }
                }
            }
        }
        Column(Modifier.padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(2) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(1f, 0.95f, 1f, 0.6f).forEach { width -> Bone(Modifier.fillMaxWidth(width).height(12.dp)) }
                }
            }
        }
    }
}

/** The home screen before its first feed arrives: the hero banner and two poster rows. */
@Composable
fun HomeSkeleton() {
    Column(Modifier.fillMaxWidth()) {
        Bone(Modifier.fillMaxWidth().height(380.dp), RoundedCornerShape(0.dp))
        repeat(2) {
            Bone(Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp).width(140.dp).height(18.dp))
            PosterGridSkeleton(columns = 3, rows = 1, modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}
