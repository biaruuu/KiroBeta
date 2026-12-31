package com.kirobeta.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kirobeta.app.R
import com.kirobeta.app.data.Anime
import com.kirobeta.app.ui.components.KiroButton
import com.kirobeta.app.ui.components.Picture
import com.kirobeta.app.ui.components.SubDubBadge
import com.kirobeta.app.ui.components.subtitle
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

/** shadcn Drawer: details plus the official places to watch. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailsSheet(anime: Anime, onDismiss: () -> Unit, onOpenUrl: (String) -> Unit) {
    val c = Kiro.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.background,
        contentColor = c.foreground,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Picture(anime.coverUrl, null, Modifier.size(96.dp, 144.dp).clip(RoundedCornerShape(12.dp)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(anime.title, style = Type.title, color = c.foreground)
                    Text("${anime.format} · ${subtitle(anime)}", style = Type.small, color = c.mutedForeground)
                    if (anime.genres.isNotEmpty()) Text(anime.genres, style = Type.small, color = c.mutedForeground)
                    SubDubBadge(anime)
                }
            }
            Text("Watch on", style = Type.label, color = c.foreground)
            if (anime.streams.isEmpty()) {
                Text("No official streaming link is listed yet", style = Type.body, color = c.mutedForeground)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                anime.streams.forEach { link ->
                    KiroButton(link.site, { onOpenUrl(link.url) }, icon = R.drawable.ic_play)
                }
                anime.trailerUrl?.let { url -> KiroButton("Trailer", { onOpenUrl(url) }, outline = true) }
                anime.siteUrl?.let { url -> KiroButton("AniList", { onOpenUrl(url) }, outline = true) }
            }
            Text(anime.synopsis, style = Type.body, color = c.mutedForeground)
        }
    }
}
