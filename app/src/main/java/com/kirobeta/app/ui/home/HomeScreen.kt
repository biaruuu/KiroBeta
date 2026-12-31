package com.kirobeta.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.data.HomeFeed
import com.kirobeta.app.ui.components.IconButtonOutline
import com.kirobeta.app.ui.components.KiroButton
import com.kirobeta.app.ui.components.SubDubBadge
import com.kirobeta.app.ui.components.episodeLine
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type
import kotlinx.coroutines.launch

// Jump labels, in the same order as the list items that follow the chip row.
private val Sections = listOf("Latest", "Trending", "New", "Top 10", "Rankings", "Movies")
private const val FirstSectionIndex = 2

@Composable
fun HomeScreen(feed: HomeFeed, dark: Boolean, onToggleTheme: () -> Unit) {
    val c = Kiro.colors
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var details by remember { mutableStateOf<Anime?>(null) }

    val play: (Anime) -> Unit = { anime ->
        scope.launch { snackbar.showSnackbar("No video source connected for ${anime.title}") }
    }
    val open: (Anime) -> Unit = { details = it }

    Box(Modifier.fillMaxSize().background(c.background)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            TopBar(dark, onToggleTheme)

            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val width = minOf(maxWidth, 1440.dp)
                val wide = width >= 840.dp
                val gutter = if (width >= 600.dp) 24.dp else 12.dp
                val cardWidth = when {
                    wide -> 184.dp
                    width >= 600.dp -> 160.dp
                    else -> 136.dp
                }
                val columns = ((width - gutter * 2) / (if (width >= 600.dp) 168.dp else 108.dp)).toInt().coerceIn(2, 8)
                // Shorter hero on landscape phones so content stays visible.
                val heroHeight = (maxHeight * 0.75f).coerceIn(320.dp, 440.dp)

                LazyColumn(
                    state = list,
                    modifier = Modifier.widthIn(max = 1440.dp).fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = gutter, end = gutter, top = 12.dp,
                        bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                    ),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    item { Spotlight(feed.spotlight, heroHeight, wide, play, open) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            itemsIndexed(Sections) { i, name ->
                                KiroButton(
                                    name,
                                    { scope.launch { list.animateScrollToItem(FirstSectionIndex + i) } },
                                    outline = true,
                                )
                            }
                        }
                    }
                    item { PosterGrid("Latest episodes", feed.latestEpisodes, columns, open) }
                    item { PosterRow("Trending", feed.trending, cardWidth, open, ranked = true) }
                    item { PosterRow("New releases", feed.newReleases, cardWidth, open) }
                    item { TopTen(feed, open) }
                    item {
                        val lists = listOf(
                            "Top airing" to feed.topAiring,
                            "Most popular" to feed.mostPopular,
                            "Completed" to feed.completed,
                        )
                        if (wide) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                lists.forEach { (title, items) -> RankCard(title, items, open, Modifier.weight(1f)) }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                lists.forEach { (title, items) -> RankCard(title, items, open, Modifier.fillMaxWidth()) }
                            }
                        }
                    }
                    item { PosterRow("Top movies", feed.topMovies, cardWidth, open) }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp))
    }

    details?.let { anime ->
        DetailsDialog(anime, onDismiss = { details = null }, onPlay = { details = null; play(anime) })
    }
}

@Composable
private fun TopBar(dark: Boolean, onToggleTheme: () -> Unit) {
    val c = Kiro.colors
    Column(Modifier.statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("KiroBeta", Modifier.weight(1f), style = Type.title, color = c.foreground)
            IconButtonOutline(
                icon = if (dark) R.drawable.ic_sun else R.drawable.ic_moon,
                label = if (dark) "Switch to light theme" else "Switch to dark theme",
                onClick = onToggleTheme,
            )
            Box(Modifier.size(36.dp).clip(CircleShape).background(c.muted), contentAlignment = Alignment.Center) {
                Text("K", style = Type.label, color = c.foreground)
            }
        }
        Box(Modifier.fillMaxWidth().background(c.border).padding(top = 1.dp))
    }
}

/** shadcn Dialog. */
@Composable
private fun DetailsDialog(anime: Anime, onDismiss: () -> Unit, onPlay: () -> Unit) {
    val c = Kiro.colors
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.clip(shape).background(c.background).border(1.dp, c.border, shape).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(anime.title, style = Type.title, color = c.foreground)
            Text("${anime.type.label}  ·  ${anime.genres}  ·  ${episodeLine(anime)}", style = Type.small, color = c.mutedForeground)
            SubDubBadge(anime.subCount, anime.dubCount)
            Text(anime.synopsis, style = Type.body, color = c.foreground)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KiroButton("Watch now", onPlay, icon = R.drawable.ic_play)
                KiroButton("Close", onDismiss, outline = true)
            }
        }
    }
}
