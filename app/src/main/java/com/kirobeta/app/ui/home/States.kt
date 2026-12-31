package com.kirobeta.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kirobeta.app.ui.components.KiroButton
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

@Composable
private fun Skeleton(modifier: Modifier, radius: Dp = 8.dp) {
    Box(modifier.clip(RoundedCornerShape(radius)).background(Kiro.colors.muted))
}

/** Static placeholders shaped like the hero text and first shelf. */
@Composable
fun LoadingState() {
    Column(
        Modifier.fillMaxSize().background(Kiro.colors.background).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Skeleton(Modifier.width(240.dp).height(32.dp))
        Skeleton(Modifier.width(180.dp).height(16.dp))
        Skeleton(Modifier.width(260.dp).height(40.dp))
        Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { Skeleton(Modifier.weight(1f).height(160.dp), 12.dp) }
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Kiro.colors.background).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Couldn't load anime", style = Type.title, color = Kiro.colors.foreground)
        Text(message, style = Type.body, color = Kiro.colors.mutedForeground, textAlign = TextAlign.Center)
        KiroButton("Try again", onRetry)
    }
}
