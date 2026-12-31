package com.kirobeta.app.ui.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.ui.components.KiroButton
import com.kirobeta.app.ui.components.Picture
import com.kirobeta.app.ui.components.SubDubBadge
import com.kirobeta.app.ui.components.TypeBadge
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type
import kotlinx.coroutines.launch

/** Fullscreen swipeable hero that fades into the page, with centered dots. */
@Composable
fun Spotlight(items: List<Anime>, height: Dp, wide: Boolean, bottomInset: Dp, onWatch: (Anime) -> Unit, onDetails: (Anime) -> Unit) {
    if (items.isEmpty()) return
    val pager = rememberPagerState { items.size }
    val scope = rememberCoroutineScope()
    val c = Kiro.colors
    val short = height < 520.dp
    val align = if (wide) Alignment.Start else Alignment.CenterHorizontally
    val textAlign = if (wide) TextAlign.Start else TextAlign.Center

    Box(Modifier.fillMaxWidth().height(height)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val anime = items[page]
            Box(Modifier.fillMaxSize()) {
                // Tall cover on upright screens, wide banner on landscape ones.
                Picture(if (wide) anime.bannerUrl ?: anime.coverUrl else anime.coverUrl, null, Modifier.fillMaxSize())
                // Shadow under the top bar, then a long fade into the page color.
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to c.background.copy(alpha = 0.7f),
                            0.18f to Color.Transparent,
                            0.4f to Color.Transparent,
                            0.64f to c.background.copy(alpha = 0.85f),
                            0.9f to c.background,
                        ),
                    ),
                )
                if (wide) {
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.horizontalGradient(0f to c.background.copy(alpha = 0.9f), 0.65f to Color.Transparent),
                        ),
                    )
                }
                Column(
                    Modifier
                        .align(if (wide) Alignment.BottomStart else Alignment.BottomCenter)
                        .widthIn(max = 640.dp)
                        .padding(start = if (wide) 48.dp else 24.dp, end = 24.dp, bottom = 56.dp + bottomInset),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = align,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TypeBadge(anime.format)
                        SubDubBadge(anime)
                    }
                    Text(
                        anime.title,
                        style = if (wide && !short) Type.heroWide else Type.hero,
                        color = c.foreground, textAlign = textAlign, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    val facts = listOfNotNull(
                        anime.year.takeIf { it > 0 }?.toString(),
                        anime.score.takeIf { it > 0 }?.let { "$it% score" },
                        anime.genres.takeIf { it.isNotEmpty() },
                    ).joinToString("  ·  ")
                    Text(facts, style = Type.small, color = c.mutedForeground, textAlign = textAlign, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!short) {
                        Text(anime.synopsis, style = Type.body, color = c.mutedForeground, textAlign = textAlign, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KiroButton("Watch now", { onWatch(anime) }, icon = R.drawable.ic_play)
                        KiroButton("Details", { onDetails(anime) }, icon = R.drawable.ic_info, outline = true)
                    }
                }
            }
        }
        // Covers the hairline that rounding can leave between the image and the page.
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(c.background))
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp + bottomInset)) {
            repeat(items.size) { i ->
                val dot by animateDpAsState(if (i == pager.currentPage) 24.dp else 8.dp, label = "dot")
                Box(
                    Modifier
                        .size(width = dot + 8.dp, height = 24.dp)
                        .clip(CircleShape)
                        .clickable { scope.launch { pager.animateScrollToPage(i) } },
                    contentAlignment = Alignment.Center,
                ) {
                    val color = if (i == pager.currentPage) c.foreground else c.foreground.copy(alpha = 0.3f)
                    Box(Modifier.width(dot).height(8.dp).clip(CircleShape).background(color))
                }
            }
        }
    }
}
