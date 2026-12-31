package com.kirobeta.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.ui.theme.Badge
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

private val CardShape = RoundedCornerShape(12.dp)

private val Tones = listOf(
    Color(0xFF2F4A45), Color(0xFF4A2F38), Color(0xFF2F3A55),
    Color(0xFF4F4128), Color(0xFF3D3352), Color(0xFF35452C),
)

/** Cover image, or a flat drawn placeholder when there is no URL. */
@Composable
fun Cover(anime: Anime, modifier: Modifier = Modifier) {
    val tone = Tones[Math.floorMod(anime.id.hashCode(), Tones.size)]
    Box(modifier.background(tone)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(Color.White.copy(alpha = 0.12f), radius = w * 0.28f, center = Offset(w * 0.68f, h * 0.3f))
            val ridge = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.38f, h * 0.45f)
                lineTo(w * 0.62f, h * 0.66f)
                lineTo(w * 0.8f, h * 0.56f)
                lineTo(w, h * 0.7f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(ridge, Color.Black.copy(alpha = 0.35f))
        }
        if (anime.coverUrl != null) {
            AsyncImage(anime.coverUrl, anime.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

@Composable
fun TypeBadge(label: String) {
    Text(
        label,
        Modifier.clip(RoundedCornerShape(6.dp)).background(Badge.type).padding(horizontal = 8.dp, vertical = 4.dp),
        style = Type.badge,
        color = Color.White,
    )
}

@Composable
private fun CountSegment(@DrawableRes icon: Int, label: String, count: Int, color: Color) {
    Row(
        Modifier.background(color).padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), label, Modifier.size(14.dp), Badge.ink)
        Text("$count", style = Type.badge, color = Badge.ink)
    }
}

/** Joined sub (green) and dub (blue) counts. A zero count is hidden. */
@Composable
fun SubDubBadge(sub: Int, dub: Int, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(6.dp))) {
        if (sub > 0) CountSegment(R.drawable.ic_cc, "Subbed episodes", sub, Badge.sub)
        if (dub > 0) CountSegment(R.drawable.ic_mic, "Dubbed episodes", dub, Badge.dub)
    }
}

fun episodeLine(anime: Anime): String =
    if (anime.type == Anime.Type.MOVIE) "Movie, ${anime.year}"
    else "EP ${maxOf(anime.subCount, anime.dubCount)} of ${anime.totalEpisodes}"

@Composable
fun PosterCard(anime: Anime, onClick: () -> Unit, modifier: Modifier = Modifier, rank: Int? = null) {
    val c = Kiro.colors
    Column(modifier.focusRing(CardShape).clickable(onClick = onClick).padding(4.dp)) {
        Box(Modifier.aspectRatio(2f / 3f).clip(CardShape)) {
            Cover(anime, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.TopStart).padding(8.dp)) { TypeBadge(anime.type.label) }
            SubDubBadge(anime.subCount, anime.dubCount, Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (rank != null) Text("$rank", style = Type.display, color = c.mutedForeground)
            Column {
                Text(anime.title, style = Type.label, color = c.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(episodeLine(anime), style = Type.small, color = c.mutedForeground, maxLines = 1)
            }
        }
    }
}
