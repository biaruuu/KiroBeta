package com.kirobeta.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.kirobeta.app.ui.theme.Kiro
import com.kirobeta.app.ui.theme.Type

val ControlShape = RoundedCornerShape(8.dp)

/** shadcn focus ring, so TV remotes and keyboards can see where they are. */
fun Modifier.focusRing(shape: Shape = ControlShape): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val color = if (focused) Kiro.colors.foreground else Color.Transparent
    onFocusChanged { focused = it.hasFocus }.border(2.dp, color, shape)
}

@Composable
fun KiroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    outline: Boolean = false,
) {
    val c = Kiro.colors
    val content = if (outline) c.foreground else c.primaryForeground
    Row(
        modifier = modifier
            .focusRing()
            .padding(2.dp)
            .height(40.dp)
            .clip(ControlShape)
            .background(if (outline) c.background else c.primary)
            .border(1.dp, if (outline) c.border else c.primary, ControlShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.size(16.dp), content)
        Text(text, style = Type.label, color = content, maxLines = 1)
    }
}

@Composable
fun IconButtonOutline(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    val c = Kiro.colors
    Box(
        Modifier
            .focusRing()
            .padding(2.dp)
            .size(40.dp)
            .clip(ControlShape)
            .background(c.background)
            .border(1.dp, c.border, ControlShape)
            .clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), label, Modifier.size(18.dp), c.foreground)
    }
}

/** shadcn Tabs: a muted track with the selected tab raised. */
@Composable
fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val c = Kiro.colors
    Row(Modifier.clip(RoundedCornerShape(10.dp)).background(c.muted).padding(4.dp)) {
        options.forEachIndexed { index, option ->
            val active = index == selected
            Box(
                Modifier
                    .focusRing(RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (active) c.background else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(option, style = Type.label, color = if (active) c.foreground else c.mutedForeground)
            }
        }
    }
}
