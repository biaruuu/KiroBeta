package com.kirobeta.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kirobeta.app.R

/** shadcn/ui "neutral" tokens: white and near black only. */
data class KiroColors(
    val background: Color,
    val card: Color,
    val muted: Color,
    val border: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val primary: Color,
    val primaryForeground: Color,
)

private val Dark = KiroColors(
    background = Color(0xFF0A0A0A), card = Color(0xFF141414), muted = Color(0xFF262626),
    border = Color(0x1AFFFFFF), foreground = Color(0xFFFAFAFA), mutedForeground = Color(0xFFA3A3A3),
    primary = Color(0xFFFAFAFA), primaryForeground = Color(0xFF171717),
)

private val Light = KiroColors(
    background = Color(0xFFFFFFFF), card = Color(0xFFFFFFFF), muted = Color(0xFFF5F5F5),
    border = Color(0xFFE5E5E5), foreground = Color(0xFF0A0A0A), mutedForeground = Color(0xFF666666),
    primary = Color(0xFF171717), primaryForeground = Color(0xFFFAFAFA),
)

/** The only color in the app: the sub and dub badges. */
object Badge {
    val sub = Color(0xFFB0E3AF)
    val dub = Color(0xFFB7E6FF)
    val ink = Color(0xFF111113)
    val type = Color(0xD9171717)
}

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = Geist, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight,
)

object Type {
    val hero = style(26, 32, FontWeight.SemiBold)
    val heroWide = style(36, 42, FontWeight.SemiBold)
    val display = style(28, 34, FontWeight.SemiBold)
    val title = style(18, 24, FontWeight.SemiBold)
    val body = style(14, 22)
    val label = style(14, 20, FontWeight.Medium)
    val small = style(12, 16)
    val badge = style(10, 12, FontWeight.SemiBold)
}

private val LocalColors = staticCompositionLocalOf { Dark }

object Kiro {
    val colors: KiroColors
        @Composable @ReadOnlyComposable get() = LocalColors.current
}

@Composable
fun KiroTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) Dark else Light
    val base = if (dark) darkColorScheme() else lightColorScheme()
    CompositionLocalProvider(LocalColors provides c) {
        MaterialTheme(
            colorScheme = base.copy(
                primary = c.primary, onPrimary = c.primaryForeground,
                background = c.background, onBackground = c.foreground,
                surface = c.background, onSurface = c.foreground,
            ),
            content = content,
        )
    }
}
