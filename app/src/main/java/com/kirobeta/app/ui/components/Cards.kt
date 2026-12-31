package com.kirobeta.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

/** Remote image over a muted block, which doubles as the loading skeleton. */
@Composable
fun Picture(url: String?, description: String?, modifier: Modifier = Modifier) {
    Box(modifier.background(Kiro.colors.muted)) {
        AsyncImage(url, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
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
private fun CountSegment(@DrawableRes icon: Int, label: String, count: Int?, color: Color) {
    Row(
        Modifier.background(color).height(24.dp).padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), label, Modifier.size(14.dp), Badge.ink)
        if (count != null) Text("$count", style = Type.badge, color = Badge.ink)
    }
}

/**
 * Green: episodes out. Blue: an English dub is listed.
 * AniList has no dubbed episode count, so the blue part shows no number.
 */
@Composable
fun SubDubBadge(anime: Anime, modifier: Modifier = Modifier) {
    Row(modifier.clip(RoundedCornerShape(6.dp))) {
        if (anime.episodesOut > 0) CountSegment(R.drawable.ic_cc, "Episodes out", anime.episodesOut, Badge.sub)
        if (anime.hasEnglishDub) CountSegment(R.drawable.ic_mic, "English dub", null, Badge.dub)
    }
}

fun ago(epochSeconds: Long): String {
    val minutes = maxOf(0L, System.currentTimeMillis() / 1000 - epochSeconds) / 60
    return when {
        minutes < 60 -> "${minutes}m ago"
        minutes < 1440 -> "${minutes / 60}h ago"
        else -> "${minutes / 1440}d ago"
    }
}

fun subtitle(anime: Anime): String = when {
    anime.airedAt > 0 -> "EP ${anime.latestEpisode} · ${ago(anime.airedAt)}"
    anime.format == "Movie" -> if (anime.year > 0) "Movie · ${anime.year}" else "Movie"
    anime.totalEpisodes > 0 -> "EP ${anime.episodesOut} of ${anime.totalEpisodes}"
    anime.episodesOut > 0 -> "EP ${anime.episodesOut}"
    else -> if (anime.year > 0) "${anime.year}" else "Coming soon"
}

@Composable
fun PosterCard(anime: Anime, onClick: () -> Unit, modifier: Modifier = Modifier, rank: Int? = null) {
    val c = Kiro.colors
    Column(modifier.focusRing(CardShape).clickable(onClick = onClick).padding(4.dp)) {
        Box(Modifier.aspectRatio(2f / 3f).clip(CardShape).border(1.dp, c.border, CardShape)) {
            Picture(anime.coverUrl, anime.title, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.TopStart).padding(8.dp)) { TypeBadge(anime.format) }
            SubDubBadge(anime, Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (rank != null) Text("$rank", style = Type.display, color = c.mutedForeground)
            Column {
                Text(anime.title, style = Type.label, color = c.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle(anime), style = Type.small, color = c.mutedForeground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
