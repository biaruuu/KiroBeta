package com.kirobeta.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.kirobeta.app.data.Anime
import com.kirobeta.app.data.HomeFeed
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(feed: HomeFeed, refreshing: Boolean, onRefresh: () -> Unit) {
    val c = Kiro.colors
    val list = rememberLazyListState()
    val uri = LocalUriHandler.current
    var details by remember { mutableStateOf<Anime?>(null) }
    val scrolled by remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 40 } }

    val openUrl: (String) -> Unit = remember(uri) { { url -> runCatching { uri.openUri(url) } } }
    val open: (Anime) -> Unit = remember { { details = it } }
    // Straight to the official service when there is one, otherwise show the options.
    val watch: (Anime) -> Unit = { a -> if (a.streams.size == 1) openUrl(a.streams[0].url) else open(a) }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        val content = minOf(maxWidth, 1440.dp)
        val gutter = if (content >= 600.dp) 24.dp else 12.dp
        val cardWidth = when {
            content >= 840.dp -> 200.dp
            content >= 600.dp -> 180.dp
            else -> 160.dp
        }
        // Two columns on phones, more as the screen gets wider.
        val columns = ((content - gutter * 2) / (if (content >= 600.dp) 188.dp else 160.dp)).toInt().coerceIn(2, 7)
        val heroHeight = (maxHeight * 0.6f).coerceIn(minOf(320.dp, maxHeight), 540.dp)
        val wide = maxWidth > heroHeight * 1.2f
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val section = Modifier.widthIn(max = 1440.dp).fillMaxWidth().padding(horizontal = gutter)
        val spaced = section.padding(top = 28.dp)
        val latest = remember(feed, columns) { gridRows(feed.latestEpisodes, columns) }

        PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = list,
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(bottom = 24.dp + bottomInset),
            ) {
                item(key = "hero") { Spotlight(feed.spotlight, heroHeight, wide, watch, open) }
                item(key = "latest-title") { Box(section.padding(top = 12.dp)) { SectionTitle("Latest episodes") } }
                items(latest, key = { row -> "latest-${row.first().id}" }) { PosterGridRow(it, columns, open, section) }
                item(key = "trending") { Box(spaced) { PosterRow("Trending", feed.trending, cardWidth, open, ranked = true) } }
                item(key = "new") { Box(spaced) { PosterRow("New releases", feed.newReleases, cardWidth, open) } }
                item(key = "top10") { Box(spaced) { TopTen(feed, open) } }
                val lists = listOf("Top airing" to feed.topAiring, "Most popular" to feed.mostPopular, "Completed" to feed.completed)
                if (content >= 840.dp) {
                    item(key = "ranks") {
                        Row(spaced, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            lists.forEach { (title, entries) -> RankCard(title, entries, open, Modifier.weight(1f)) }
                        }
                    }
                } else {
                    lists.forEach { (title, entries) ->
                        item(key = title) { Box(section.padding(top = 16.dp)) { RankCard(title, entries, open, Modifier.fillMaxWidth()) } }
                    }
                }
                item(key = "movies") { Box(spaced) { PosterRow("Top movies", feed.topMovies, cardWidth, open) } }
                item(key = "credits") {
                    Text(
                        "Data from AniList. Dub data © MyDubList (mydublist.com), CC BY 4.0",
                        spaced.padding(start = 4.dp), style = Type.small, color = c.mutedForeground,
                    )
                }
            }
        }

        TopBar(scrolled)
    }

    details?.let { DetailsSheet(it, onDismiss = { details = null }, onOpenUrl = openUrl) }
}

/** Transparent over the hero, solid once the page scrolls. */
@Composable
private fun TopBar(solid: Boolean) {
    val c = Kiro.colors
    val background by animateColorAsState(if (solid) c.background else Color.Transparent, label = "bar")
    Column(Modifier.fillMaxWidth().background(background).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("KiroBeta", Modifier.weight(1f), style = Type.title, color = c.foreground)
            Box(Modifier.size(32.dp).clip(CircleShape).background(c.primary), contentAlignment = Alignment.Center) {
                Text("K", style = Type.label, color = c.primaryForeground)
            }
        }
        Box(Modifier.fillMaxWidth().background(if (solid) c.border else Color.Transparent).padding(top = 1.dp))
    }
}
