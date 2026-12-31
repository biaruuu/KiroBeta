package com.kirobeta.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.ui.components.Cover
import com.kirobeta.app.ui.components.KiroButton
import com.kirobeta.app.ui.components.SubDubBadge
import com.kirobeta.app.ui.components.TypeBadge
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type
import kotlinx.coroutines.launch

/** Hero pager. It moves only when the user swipes or picks a dot. */
@Composable
fun Spotlight(items: List<Anime>, height: Dp, wide: Boolean, onPlay: (Anime) -> Unit, onDetails: (Anime) -> Unit) {
    val pager = rememberPagerState { items.size }
    val scope = rememberCoroutineScope()
    val shape = RoundedCornerShape(16.dp)

    Box(Modifier.fillMaxWidth().height(height).clip(shape).border(1.dp, Kiro.colors.border, shape)) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val anime = items[page]
            Box(Modifier.fillMaxSize()) {
                Cover(anime, Modifier.fillMaxSize())
                // Neutral scrim so the text stays readable over any cover.
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xF209090B))),
                    ),
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .widthIn(max = 520.dp)
                        .padding(start = if (wide) 32.dp else 16.dp, end = 16.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TypeBadge(anime.type.label)
                        SubDubBadge(anime.subCount, anime.dubCount)
                    }
                    Text(anime.title, style = Type.display, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${anime.year}  ·  ${anime.genres}", style = Type.small, color = Color(0xFFD4D4D8))
                    Text(anime.synopsis, style = Type.body, color = Color(0xFFD4D4D8), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KiroButton("Watch now", { onPlay(anime) }, icon = R.drawable.ic_play)
                        KiroButton("Details", { onDetails(anime) }, icon = R.drawable.ic_info, outline = true)
                    }
                }
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxHeight(0.1f), verticalAlignment = Alignment.CenterVertically) {
            repeat(items.size) { i ->
                // 24dp touch target around an 8dp dot
                Box(
                    Modifier.size(24.dp).clip(CircleShape).clickable { scope.launch { pager.animateScrollToPage(i) } },
                    contentAlignment = Alignment.Center,
                ) {
                    val alpha = if (i == pager.currentPage) 1f else 0.35f
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White.copy(alpha = alpha)))
                }
            }
        }
    }
}
