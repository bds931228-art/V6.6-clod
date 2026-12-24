package com.chery.eq7launcher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.R

val AlertRed = Color(0xFFFF453A)
val AlertAmber = Color(0xFFFF9F0A)
val TextPrimary = Color(0xFFF3F8FC)
val TextSecondary = Color(0xFF9CB0C1)

val Outfit = FontFamily(Font(R.font.outfit_regular), Font(R.font.outfit_bold, FontWeight.Bold))
val Cairo = FontFamily(Font(R.font.cairo_regular), Font(R.font.cairo_bold, FontWeight.Bold))
val Plex = FontFamily(Font(R.font.ibm_plex_sans_arabic_regular), Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold))

val LocalEn = staticCompositionLocalOf { false }

@Composable
fun tr(ar: String, en: String): String = if (LocalEn.current) en else ar

@Composable
fun CheryEQ7Theme(accent: Color, content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(primary = accent, background = Color(0xFF060B10), onBackground = TextPrimary),
        typography = base.copy(bodyLarge = base.bodyLarge.copy(fontFamily = Plex), bodyMedium = base.bodyMedium.copy(fontFamily = Plex)),
        content = content
    )
}

/** النص: العربي بخط IBM Plex، واللاتيني والأرقام بخط Outfit، والعناوين العربية بخط Cairo. */
@Composable
fun T(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    bold: Boolean = false,
    title: Boolean = false,
    align: TextAlign = TextAlign.Center,
    lines: Int = 1
) {
    val arabic = text.any { it in '\u0600'..'\u06FF' }
    Text(
        text, modifier = modifier, color = color, fontSize = size.sp, lineHeight = (size * 1.3f).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = if (!arabic) Outfit else if (title) Cairo else Plex,
        textAlign = align, maxLines = lines, overflow = TextOverflow.Ellipsis
    )
}

/** وضع عنصر بإحداثيات التصميم (1344×756). */
fun Modifier.at(x: Int, y: Int, w: Int, h: Int): Modifier = this.offset(x.dp, y.dp).size(w.dp, h.dp)

fun Modifier.tap(onClick: () -> Unit): Modifier = composed {
    clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick)
}

fun Modifier.glass(
    radius: Int,
    fill: Color = Color(0x14FFFFFF),
    stroke: Color = Color(0x2EFFFFFF),
    bottom: Color = fill
): Modifier = this
    .clip(RoundedCornerShape(radius.dp))
    .background(Brush.verticalGradient(listOf(fill, bottom)))
    .border(1.dp, stroke, RoundedCornerShape(radius.dp))

@Composable
fun Ic(icon: ImageVector, tint: Color, size: Int, modifier: Modifier = Modifier) =
    Icon(icon, null, modifier.size(size.dp), tint)

@Composable
fun Ic(icon: Painter, tint: Color, size: Int, modifier: Modifier = Modifier) =
    Icon(icon, null, modifier.size(size.dp), tint)
