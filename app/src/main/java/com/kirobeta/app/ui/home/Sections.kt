package com.kirobeta.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kirobeta.app.data.Anime
import com.kirobeta.app.data.HomeFeed
import com.kirobeta.app.ui.components.Picture
import com.kirobeta.app.ui.components.PosterCard
import com.kirobeta.app.ui.components.SegmentedTabs
import com.kirobeta.app.ui.components.SubDubBadge
import com.kirobeta.app.ui.components.focusRing
import com.kirobeta.app.ui.components.subtitle
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

@Composable
fun SectionTitle(title: String, hint: String) {
    Column(Modifier.padding(start = 4.dp, bottom = 12.dp)) {
        Text(title, style = Type.title, color = Kiro.colors.foreground)
        Text(hint, style = Type.small, color = Kiro.colors.mutedForeground)
    }
}

/** Horizontal shelf of posters. */
@Composable
fun PosterRow(title: String, hint: String, items: List<Anime>, cardWidth: Dp, onOpen: (Anime) -> Unit, ranked: Boolean = false) {
    Column {
        SectionTitle(title, hint)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp), contentPadding = PaddingValues(end = 16.dp)) {
            itemsIndexed(items, key = { _, a -> a.id }) { index, anime ->
                PosterCard(anime, { onOpen(anime) }, Modifier.width(cardWidth), if (ranked) index + 1 else null)
            }
        }
    }
}

/** Grid whose column count follows the available width. */
@Composable
fun PosterGrid(title: String, hint: String, items: List<Anime>, columns: Int, onOpen: (Anime) -> Unit) {
    Column {
        SectionTitle(title, hint)
        // Whole rows only: two on wide screens, four on phones.
        val rows = if (columns >= 5) 2 else 4
        val shown = items.take(maxOf(columns, minOf(items.size / columns, rows) * columns))
        shown.chunked(columns).forEach { row ->
            Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { PosterCard(it, { onOpen(it) }, Modifier.weight(1f)) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun RankRow(rank: Int, anime: Anime, onClick: () -> Unit) {
    val c = Kiro.colors
    Row(
        Modifier.fillMaxWidth().focusRing().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("$rank", Modifier.width(24.dp), style = Type.title, color = if (rank <= 3) c.foreground else c.mutedForeground)
        Picture(anime.coverUrl, null, Modifier.size(52.dp, 72.dp).clip(RoundedCornerShape(6.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(anime.title, style = Type.label, color = c.foreground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${anime.format} · ${subtitle(anime)}", style = Type.small, color = c.mutedForeground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            SubDubBadge(anime)
        }
    }
}

/** shadcn Card holding a ranked list. */
@Composable
fun RankCard(
    title: String,
    items: List<Anime>,
    onOpen: (Anime) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
) {
    val c = Kiro.colors
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.clip(shape).background(c.card).border(1.dp, c.border, shape).padding(8.dp)) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = Type.title, color = c.foreground)
            header()
        }
        items.forEachIndexed { i, anime -> RankRow(i + 1, anime) { onOpen(anime) } }
    }
}

@Composable
fun TopTen(feed: HomeFeed, onOpen: (Anime) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val list = when (tab) {
        0 -> feed.topToday
        1 -> feed.topWeek
        else -> feed.topMonth
    }
    RankCard("Top 10", list, onOpen, Modifier.fillMaxWidth()) {
        SegmentedTabs(listOf("Today", "Week", "Month"), tab) { tab = it }
    }
}
