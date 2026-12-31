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
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.data.HomeFeed
import com.kirobeta.app.ui.components.IconButtonOutline
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

@Composable
fun HomeScreen(feed: HomeFeed, dark: Boolean, onToggleTheme: () -> Unit, onRefresh: () -> Unit) {
    val c = Kiro.colors
    val list = rememberLazyListState()
    val uri = LocalUriHandler.current
    var details by remember { mutableStateOf<Anime?>(null) }
    val scrolled by remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 40 } }

    val openUrl: (String) -> Unit = { url -> runCatching { uri.openUri(url) } }
    val open: (Anime) -> Unit = { details = it }
    // Straight to the official service when there is one, otherwise show the options.
    val watch: (Anime) -> Unit = { a -> if (a.streams.size == 1) openUrl(a.streams[0].url) else open(a) }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        val width = maxWidth
        val content = minOf(width, 1440.dp)
        val wide = width >= 840.dp || width > maxHeight
        val gutter = if (width >= 600.dp) 24.dp else 12.dp
        val cardWidth = when {
            content >= 840.dp -> 184.dp
            content >= 600.dp -> 160.dp
            else -> 140.dp
        }
        val columns = ((content - gutter * 2) / (if (content >= 600.dp) 168.dp else 108.dp)).toInt().coerceIn(2, 8)
        val heroHeight = maxHeight.coerceAtLeast(360.dp)
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val section = Modifier.widthIn(max = 1440.dp).fillMaxWidth().padding(horizontal = gutter)

        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                bottom = 32.dp + bottomInset,
            ),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            item { Spotlight(feed.spotlight, heroHeight, wide, bottomInset, watch, open) }
            if (feed.stale) {
                item { Text("Offline. Showing the last saved list", section, style = Type.small, color = c.mutedForeground) }
            }
            item { Box(section) { PosterGrid("Latest episodes", "Just aired in Japan", feed.latestEpisodes, columns, open) } }
            item { Box(section) { PosterRow("Trending", "What people are watching now", feed.trending, cardWidth, open, ranked = true) } }
            item { Box(section) { PosterRow("New releases", "Recently started and still airing", feed.newReleases, cardWidth, open) } }
            item { Box(section) { TopTen(feed, open) } }
            item {
                val lists = listOf("Top airing" to feed.topAiring, "Most popular" to feed.mostPopular, "Completed" to feed.completed)
                if (content >= 840.dp) {
                    Row(section, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        lists.forEach { (title, items) -> RankCard(title, items, open, Modifier.weight(1f)) }
                    }
                } else {
                    Column(section, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        lists.forEach { (title, items) -> RankCard(title, items, open, Modifier.fillMaxWidth()) }
                    }
                }
            }
            item { Box(section) { PosterRow("Top movies", "Highest rated films", feed.topMovies, cardWidth, open) } }
            item { Text("Data from AniList", section.padding(start = 4.dp), style = Type.small, color = c.mutedForeground) }
        }

        TopBar(scrolled, dark, onToggleTheme, onRefresh)
    }

    details?.let { DetailsSheet(it, onDismiss = { details = null }, onOpenUrl = openUrl) }
}

/** Transparent over the hero, solid once the page scrolls. */
@Composable
private fun TopBar(solid: Boolean, dark: Boolean, onToggleTheme: () -> Unit, onRefresh: () -> Unit) {
    val c = Kiro.colors
    val background by animateColorAsState(if (solid) c.background else Color.Transparent, label = "bar")
    Column(Modifier.fillMaxWidth().background(background).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("KiroBeta", Modifier.weight(1f), style = Type.title, color = c.foreground)
            IconButtonOutline(R.drawable.ic_refresh, "Refresh", onRefresh)
            IconButtonOutline(
                icon = if (dark) R.drawable.ic_sun else R.drawable.ic_moon,
                label = if (dark) "Switch to light theme" else "Switch to dark theme",
                onClick = onToggleTheme,
            )
            Box(Modifier.size(36.dp).clip(CircleShape).background(c.primary), contentAlignment = Alignment.Center) {
                Text("K", style = Type.label, color = c.primaryForeground)
            }
        }
        Box(Modifier.fillMaxWidth().background(if (solid) c.border else Color.Transparent).padding(top = 1.dp))
    }
}
