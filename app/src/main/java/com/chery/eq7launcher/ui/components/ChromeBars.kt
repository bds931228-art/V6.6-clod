package com.chery.eq7launcher.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chery.eq7launcher.R
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun rememberNow(): Date {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) { while (true) { now = Date(); delay(1000) } }
    return now
}

private class Bar(
    val cy: Int, val en: Int, val bt: Int, val wifi: Int, val batt: IntRange, val temp: IntRange,
    val chip: IntRange, val word: IntRange, val car: IntRange
)

private val SPATIAL_BAR = Bar(30, 34, 77, 112, 139..267, 284..362, 1020..1092, 1109..1247, 1265..1326)
private val DIAGONAL_BAR = Bar(48, 55, 101, 138, 166..317, 335..424, 926..1033, 1052..1225, 1243..1307)
private val CLASSIC_BAR = Bar(46, 48, 88, 127, 157..301, 318..411, 988..1111, 1129..1212, 1226..1308)
private val HORIZON_BAR = Bar(40, 45, 86, 125, 154..306, 325..421, 972..1069, 1088..1262, 1280..1316)

@Composable
fun TopStatusBar(
    state: LauncherState,
    onToggleLang: () -> Unit, onCycleTheme: () -> Unit, onOpenStatus: () -> Unit, onOpenApps: () -> Unit
) {
    val home = state.subPage == SubPage.HOME
    val look = if (home) state.theme else LauncherTheme.CLASSIC
    val light = home && state.theme == LauncherTheme.DIAGONAL && state.wallpaper == Wallpaper.THEME
    val b = when (look) {
        LauncherTheme.SPATIAL -> SPATIAL_BAR
        LauncherTheme.DIAGONAL -> DIAGONAL_BAR
        LauncherTheme.CLASSIC -> CLASSIC_BAR
        LauncherTheme.HORIZON -> HORIZON_BAR
    }
    val fg = if (light) Color(0xFF22344A) else TextPrimary
    val sub = if (light) Color(0xFF6B7C90) else TextSecondary
    val chipFill = if (light) Color(0xCCFFFFFF) else Color(0x1A9FD6E8)
    val chipLine = if (light) Color(0x2222344A) else Color(0x26FFFFFF)
    val now = rememberNow()
    val time = SimpleDateFormat("HH:mm", Locale.US).format(now)
    val date = SimpleDateFormat("EEE dd", Locale.US).format(now).uppercase()

    when {
        light -> Box(Modifier.at(21, 19, 1302, 59).glass(14, Color(0xE6FFFFFF), Color(0x33FFFFFF)))
        look == LauncherTheme.SPATIAL -> {
            Box(Modifier.at(0, 0, 1344, 60).background(Color(0x66223442)))
            Box(Modifier.at(0, 60, 1344, 1).background(Color(0x55A8D8E8)))
        }
        look == LauncherTheme.CLASSIC -> Box(Modifier.at(50, 90, 1244, 1).background(Color(0x335DDCEB)))
    }

    Box(Modifier.at(b.en - 18, b.cy - 16, 36, 32).tap(onToggleLang), Alignment.Center) {
        T(if (state.isEnglish) "AR" else "EN", 16, color = fg, bold = true)
    }
    Box(Modifier.at(b.bt - 11, b.cy - 11, 22, 22)) { Ic(Icons.Default.Bluetooth, fg, 21) }
    Box(Modifier.at(b.wifi - 12, b.cy - 12, 24, 24)) { Ic(Icons.Default.Wifi, fg, 23) }
    Row(
        Modifier.at(b.batt.first, b.cy - 16, b.batt.last - b.batt.first, 32)
            .glass(16, chipFill, chipLine).tap(onOpenStatus),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        Ic(Icons.Default.BatteryFull, if (look == LauncherTheme.SPATIAL) Color(0xFF4ADEC0) else fg, 19, Modifier.rotate(90f))
        T("${state.vehicle.batteryPercent}% • ${state.rangeKm} km", 15, color = fg)
    }
    Row(
        Modifier.at(b.temp.first, b.cy - 16, b.temp.last - b.temp.first, 32).glass(16, chipFill, chipLine),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        Ic(Icons.Default.WbCloudy, Color(0xFFF4C35A), 18)
        Spacer(Modifier.width(6.dp))
        T("${state.vehicle.outsideTempC}°C", 15, color = fg)
    }

    if (light) {
        Row(Modifier.at(572, 30, 200, 36), Arrangement.Center, Alignment.CenterVertically) {
            T(time, 22, color = fg)
            Box(Modifier.padding(horizontal = 14.dp).size(1.dp, 26.dp).background(chipLine))
            T(date, 20, color = sub)
        }
    } else {
        val big = look == LauncherTheme.CLASSIC && home || !home
        Column(Modifier.at(592, if (look == LauncherTheme.SPATIAL && home) 7 else 14, 160, 68), horizontalAlignment = Alignment.CenterHorizontally) {
            val gold = home && look == LauncherTheme.HORIZON
            T(time, if (big) 30 else if (gold) 24 else 19, color = if (gold) state.accent else fg, bold = true)
            T(date, if (big) 15 else if (gold) 14 else 11, color = sub)
        }
    }

    val label = if (home) tr(state.theme.titleAr, state.theme.titleEn) else tr(state.subPage.ar, state.subPage.en)
    Row(
        Modifier.at(b.chip.first - 6, b.cy - 17, b.chip.last - b.chip.first + 12, 34)
            .glass(17, state.accent.copy(alpha = if (light) 0.45f else 0.16f), state.accent)
            .tap(onCycleTheme),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        T(label, 15, color = if (light) fg else if (look == LauncherTheme.HORIZON) state.accent else TextPrimary, bold = true, title = true)
        if (home && look != LauncherTheme.SPATIAL) {
            Spacer(Modifier.width(6.dp))
            Canvas(Modifier.size(26.dp, 12.dp)) {
                drawOval(if (light) fg else state.accent, style = Stroke(2.dp.toPx()))
            }
        }
    }
    val wordW = b.word.last - b.word.first
    Image(
        painterResource(R.drawable.logo_wordmark), "CHERY eQ7",
        Modifier.at(b.word.first, b.cy - wordW * 17 / 180, wordW, wordW * 17 / 90).tap(onOpenApps),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(if (look == LauncherTheme.HORIZON && home) state.accent else fg)
    )
    val vertical = look == LauncherTheme.HORIZON || !home
    Box(
        Modifier.at(b.car.first, b.cy - 24, b.car.last - b.car.first, 48).tap(onOpenStatus),
        Alignment.Center
    ) {
        Image(
            painterResource(state.carColor.top), null,
            Modifier.requiredSize(29.dp, 58.dp).rotate(if (vertical) 0f else -90f),
            contentScale = ContentScale.Fit
        )
    }
}

private class Dock(
    val x: Int, val y: Int, val w: Int, val h: Int, val icons: List<Int>, val sep: Int,
    val media: IntRange, val b1: Int, val b2: Int
)

private fun Context.mediaKey(code: Int) {
    val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
}

@Composable
fun BottomGlassDock(state: LauncherState, onHome: () -> Unit, onOpenPanel: (ActivePanel) -> Unit) {
    val context = LocalContext.current
    val home = state.subPage == SubPage.HOME
    val look = if (home) state.theme else LauncherTheme.CLASSIC
    val light = home && state.theme == LauncherTheme.DIAGONAL && state.wallpaper == Wallpaper.THEME
    val d = if (!home) Dock(278, 675, 787, 67, listOf(321, 390, 456, 526), 572, 590..1050, 975, 1019) else when (look) {
        LauncherTheme.SPATIAL -> Dock(331, 679, 691, 64, listOf(378, 440, 498, 558), 594, 608..1000, 932, 969)
        LauncherTheme.DIAGONAL -> Dock(336, 666, 670, 72, listOf(381, 456, 532, 607), 655, 672..996, 923, 967)
        LauncherTheme.CLASSIC -> Dock(348, 683, 648, 73, listOf(392, 464, 534, 606), 650, 672..978, 913, 951)
        LauncherTheme.HORIZON -> Dock(323, 692, 696, 51, listOf(356, 410, 463, 517), 554, 575..1009, 951, 989)
    }
    val fg = if (light) Color(0xFF22344A) else Color(0xFFD5E0E9)
    val mid = d.y + d.h / 2

    if (look == LauncherTheme.SPATIAL) {
        Canvas(Modifier.at(d.x - 30, d.y - 8, d.w + 60, d.h + 8)) {
            scale(1.dp.toPx(), Offset.Zero) {
                val w = d.w + 60f
                val h = d.h + 8f
                val p = Path().apply {
                    moveTo(0f, h); cubicTo(28f, h - 4, 28f, 0f, 62f, 0f); lineTo(w - 62, 0f)
                    cubicTo(w - 28, 0f, w - 28, h - 4, w, h); close()
                }
                drawPath(p, Color(0xD91B2A37))
                drawPath(p, Color(0x669CC8DC), style = Stroke(1.2f))
            }
        }
    } else {
        Box(
            Modifier.at(d.x, d.y, d.w, d.h).glass(
                14, if (light) Color(0xF2FFFFFF) else Color(0xE62A3845),
                if (light) Color(0x2222344A) else Color(0x40B8D0E0),
                if (light) Color(0xF2F4F7FA) else Color(0xE6141E28)
            )
        )
    }

    val items = listOf(
        Triple<Any, Boolean, () -> Unit>(Icons.Default.Home, home && state.activePanel == ActivePanel.NONE, onHome),
        Triple(R.drawable.ic_fan, state.activePanel == ActivePanel.CLIMATE, { onOpenPanel(ActivePanel.CLIMATE) }),
        Triple(Icons.Default.Call, false, {
            runCatching { context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            Unit
        }),
        Triple(Icons.Default.Settings, state.activePanel == ActivePanel.SETTINGS, { onOpenPanel(ActivePanel.SETTINGS) })
    )
    items.forEachIndexed { i, (icon, selected, click) ->
        val x = d.icons[i]
        val tint = if (selected && look != LauncherTheme.DIAGONAL && look != LauncherTheme.CLASSIC) state.accent else fg
        Box(Modifier.at(x - 24, mid - 24, 48, 48).tap(click), Alignment.Center) {
            if (icon is Int) Ic(painterResource(icon), tint, 30)
            else Ic(icon as androidx.compose.ui.graphics.vector.ImageVector, tint, 30)
        }
        if (selected && (look == LauncherTheme.SPATIAL || look == LauncherTheme.HORIZON)) {
            Box(Modifier.at(x - 22, d.y + d.h - 3, 44, 3).background(state.accent))
        }
    }
    Box(Modifier.at(d.sep, mid - 18, 1, 36).background(fg.copy(alpha = 0.25f)))

    val mw = d.media.last - d.media.first
    Box(
        Modifier.at(d.media.first, mid - (d.h - 16) / 2, mw, d.h - 16)
            .glass(10, if (light) Color(0xFFF1F4F8) else Color(0x1FFFFFFF), Color(0x1F8899AA))
    )
    val stacked = look == LauncherTheme.DIAGONAL || look == LauncherTheme.CLASSIC
    Row(Modifier.at(d.media.first + 12, mid - 22, mw - 110, 44), verticalAlignment = Alignment.CenterVertically) {
        if (look != LauncherTheme.SPATIAL && home) {
            Box(Modifier.size(if (stacked) 34.dp else 24.dp).glass(7, Color(0x33889AAA)), Alignment.Center) {
                Ic(Icons.Default.MusicNote, if (look == LauncherTheme.HORIZON) state.accent else fg, if (stacked) 22 else 16)
            }
            Spacer(Modifier.width(12.dp))
        }
        if (stacked && home) Column {
            T("Chery eQ7 Drive Mix", 15, color = fg, bold = true, align = TextAlign.Start)
            T("Bluetooth Audio", 12, color = fg.copy(alpha = 0.65f), align = TextAlign.Start)
        } else {
            T("Chery eQ7 Drive Mix", 14, color = fg, bold = true)
            T("  •  Bluetooth Audio", 14, color = fg.copy(alpha = 0.6f))
        }
    }
    val toggle = KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
    val classic = look == LauncherTheme.CLASSIC && home
    Box(Modifier.at(d.b1 - 18, mid - 18, 36, 36).tap { context.mediaKey(toggle) }, Alignment.Center) {
        Ic(if (classic || !home) Icons.Default.PlayArrow else Icons.Default.Pause, fg, 28)
    }
    Box(
        Modifier.at(d.b2 - 18, mid - 18, 36, 36)
            .tap { context.mediaKey(if (classic) toggle else KeyEvent.KEYCODE_MEDIA_NEXT) },
        Alignment.Center
    ) {
        Ic(
            if (classic) Icons.Default.Pause else if (look == LauncherTheme.HORIZON) Icons.Default.FastForward else Icons.Default.SkipNext,
            fg, 28
        )
    }
}
