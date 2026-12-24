package com.chery.eq7launcher.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chery.eq7launcher.R
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.components.*
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

typealias Update = (LauncherState.() -> LauncherState) -> Unit

val CITIES = listOf("الموصل" to "Mosul", "دهوك" to "Duhok", "أربيل" to "Erbil")

/** طبقة الخلفية لكل ثيم أو الخلفية المخصصة. */
@Composable
fun HomeBackground(state: LauncherState) {
    val context = LocalContext.current
    val custom by produceState<ImageBitmap?>(null, state.wallpaperUri, state.wallpaper) {
        value = if (state.wallpaper != Wallpaper.CUSTOM || state.wallpaperUri.isEmpty()) null
        else withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(state.wallpaperUri)
                val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
                o.inSampleSize = maxOf(1, o.outWidth / 1920)
                o.inJustDecodeBounds = false
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }?.asImageBitmap()
            }.getOrNull()
        }
    }
    val res = when {
        state.wallpaper == Wallpaper.GLASSHOUSE -> R.drawable.bg_glasshouse
        state.theme == LauncherTheme.SPATIAL -> R.drawable.bg_spatial
        state.theme == LauncherTheme.DIAGONAL -> R.drawable.bg_diagonal
        state.theme == LauncherTheme.HORIZON -> R.drawable.bg_horizon
        else -> null
    }
    val bitmap = custom
    when {
        bitmap != null -> Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        res != null -> Image(painterResource(res), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        else -> Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0D1B27), Color(0xFF0A141E)))))
    }
}

@Composable
fun HomeStage(state: LauncherState, update: Update) {
    var cityMenu by remember { mutableStateOf(false) }
    var palette by remember { mutableStateOf(false) }

    if (state.theme == LauncherTheme.CLASSIC) ClassicStage(state, update, { cityMenu = !cityMenu }, { palette = !palette })
    else OpenStage(state, { cityMenu = !cityMenu }, { palette = !palette })

    if (cityMenu) {
        val (x, y) = when (state.theme) {
            LauncherTheme.CLASSIC -> 723 to 159
            LauncherTheme.DIAGONAL -> 1140 to 148
            LauncherTheme.HORIZON -> 1130 to 134
            LauncherTheme.SPATIAL -> 1150 to 188
        }
        Box(Modifier.fillMaxSize().tap { cityMenu = false })
        CityMenu(state, x, y) { update { copy(city = it) }; cityMenu = false }
    }
    if (palette) {
        val (x, y) = when (state.theme) {
            LauncherTheme.CLASSIC -> 122 to 641
            LauncherTheme.DIAGONAL -> 93 to 608
            LauncherTheme.HORIZON -> 260 to 600
            LauncherTheme.SPATIAL -> 90 to 620
        }
        Box(Modifier.fillMaxSize().tap { palette = false })
        AccentPopup(state, x, y) { update { copy(customAccent = it) }; palette = false }
    }
}

@Composable
private fun CarImage(state: LauncherState, cx: Int, cy: Int, carWidth: Int) {
    // السيارة تشغل 1010×484 بدءاً من (139,156) داخل صورة 1280×720
    val w = carWidth * 1280 / 1010
    val h = w * 720 / 1280
    Image(
        painterResource(state.carColor.side), "Chery eQ7",
        Modifier.at(cx - w * 644 / 1280, cy - h * 398 / 720, w, h), contentScale = ContentScale.Fit
    )
}

private class Chip(val x: Int, val y: Int, val dotX: Int, val dotY: Int)

@Composable
private fun TireChips(state: LauncherState, chips: List<Chip>, light: Boolean, w: Int = 100, h: Int = 34, size: Int = 16) {
    val line = if (light) Color(0xFF9AAAC0) else state.accent.copy(alpha = 0.75f)
    Canvas(Modifier.fillMaxSize()) {
        scale(1.dp.toPx(), Offset.Zero) {
            chips.forEach { c ->
                val above = c.dotY > c.y
                val start = if (light) Offset(c.x.toFloat(), c.y + if (above) h / 2f else -h / 2f)
                else Offset(c.x + if (c.dotX > c.x) w / 2f else -w / 2f, c.y.toFloat())
                val bend = if (light) Offset(c.x.toFloat(), c.dotY + if (above) -34f else 34f)
                else Offset(start.x + if (c.dotX > c.x) 10f else -10f, start.y)
                val end = Offset(c.dotX.toFloat(), c.dotY.toFloat())
                drawLine(line, start, bend, 1.2f)
                drawLine(line, bend, end, 1.2f)
                drawCircle(line, 3.5f, end)
            }
        }
    }
    chips.forEachIndexed { i, c ->
        Row(
            Modifier.at(c.x - w / 2, c.y - h / 2, w, h).glass(
                11, if (light) Color(0xE6FFFFFF) else Color(0xB3223040),
                if (light) Color(0x2222344A) else Color(0x55A8C4D8)
            ),
            Arrangement.Center, Alignment.CenterVertically
        ) {
            val fg = if (light) Color(0xFF22344A) else TextPrimary
            T(listOf("FL", "FR", "RL", "RR")[i] + " ", size, color = fg.copy(alpha = 0.65f))
            T("${state.vehicle.tireBar[i]} bar", size, color = fg, bold = true)
        }
    }
}

@Composable
private fun PaletteButton(x: Int, y: Int, light: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.at(x - 33, y - 21, 66, 42)
            .glass(21, if (light) Color.White else Color(0xCC1C2A36), Color(0x55A8C4D8)).tap(onClick),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(24.dp)) {
            drawCircle(Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
            drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent)))
        }
        Ic(Icons.Default.ArrowDropDown, if (light) Color(0xFF22344A) else TextPrimary, 22)
    }
}

@Composable
private fun AccentPopup(state: LauncherState, x: Int, y: Int, onPick: (Color?) -> Unit) {
    val pastel = state.theme == LauncherTheme.DIAGONAL
    val colors = if (pastel)
        listOf(state.theme.accent, Color(0xFF8CCBF0), Color(0xFFF0A58C), Color(0xFF8EDB9E), Color(0xFFC59BE8))
    else listOf(Color(0xFF5DDCEB), Color(0xFF2B7FF0), Color(0xFFFF8C1A), Color(0xFFF23A3A), Color(0xFF35C759), Color(0xFFE8B45B))
    val spectrum = listOf(Color(0xFFFF7A7A), Color(0xFFF5E663), Color(0xFF5CE68A), Color(0xFF4DD8F0), Color(0xFF5B7CFF), Color(0xFFC45BE8), Color(0xFFFF5A5A), Color(0xFF2FBF5B))
    Column(
        Modifier.offset(x.dp, y.dp).width(206.dp)
            .glass(12, if (pastel) Color.White else Color(0xF22A3844), Color(0x55A8C4D8)).tap { }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!pastel) {
            Box(
                Modifier.fillMaxWidth().height(16.dp).glass(8).background(Brush.horizontalGradient(spectrum))
                    .pointerInput(Unit) {
                        detectTapGestures { p ->
                            val f = (p.x / size.width).coerceIn(0f, 0.999f) * (spectrum.size - 1)
                            onPick(lerp(spectrum[f.toInt()], spectrum[f.toInt() + 1], f - f.toInt()))
                        }
                    }
            )
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            colors.forEach { c ->
                Box(
                    Modifier.size(24.dp)
                        .glass(12, c, if (state.accent == c) Color(0xFF7A90A8).takeIf { pastel } ?: Color.White else Color.Transparent)
                        .tap { onPick(if (c == state.theme.accent) null else c) }
                )
            }
        }
    }
}

@Composable
private fun CityMenu(state: LauncherState, x: Int, y: Int, onPick: (Int) -> Unit) {
    val context = LocalContext.current
    val online = tr("إضافة المدن أونلاين غير متاحة بعد", "Adding cities online isn't available yet")
    Column(Modifier.offset(x.dp, y.dp).width(176.dp).glass(10, Color(0xF22B3945), Color(0x44A8C4D8)).padding(7.dp)) {
        CITIES.forEachIndexed { i, c ->
            Row(
                Modifier.fillMaxWidth().height(33.dp)
                    .glass(6, if (i == state.city) Color(0x335DDCEB) else Color.Transparent, Color.Transparent)
                    .tap { onPick(i) }.padding(horizontal = 10.dp),
                Arrangement.End, Alignment.CenterVertically
            ) {
                T(tr(c.first, c.second), 15)
                Box(Modifier.padding(start = 10.dp).size(7.dp).glass(4, if (i == state.city) state.accent else Color.Transparent, Color.Transparent))
            }
        }
        Box(Modifier.padding(vertical = 5.dp).fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
        Box(
            Modifier.fillMaxWidth().height(32.dp).tap { Toast.makeText(context, online, Toast.LENGTH_SHORT).show() },
            Alignment.Center
        ) { T(tr("+ إضافة مدينة (أونلاين)", "+ Add city (online)"), 14) }
    }
}

/** زر ‎.mbtiles: يختار ملفاً من الجهاز (محرك الخرائط غير مدمج بعد). */
@Composable
private fun rememberMbtilesPicker(): () -> Unit {
    val context = LocalContext.current
    val msg = tr("تم اختيار الملف، لكن عرض خرائط mbtiles غير مدعوم بعد", "File picked, but rendering .mbtiles is not supported yet")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }
    return { runCatching { picker.launch(arrayOf("*/*")) } }
}

/** الثيمات المفتوحة: الفضائي، القطري، الأفق. */
@Composable
private fun OpenStage(state: LauncherState, onCity: () -> Unit, onPalette: () -> Unit) {
    val glass = state.wallpaper == Wallpaper.GLASSHOUSE
    val themed = state.wallpaper == Wallpaper.THEME
    val light = themed && state.theme == LauncherTheme.DIAGONAL
    val v = state.vehicle
    val pickMap = rememberMbtilesPicker()
    val city = CITIES[state.city.coerceIn(0, 2)].second
    val speedColor = if (state.isOverSpeed) AlertRed else if (light) Color(0xFF1B2D45) else Color.White

    // مركز السيارة وعرضها وحلقاتها لكل ثيم
    val car = when {
        glass -> intArrayOf(670, 527, 310, 672, 596, 200, 50)
        state.theme == LauncherTheme.HORIZON -> intArrayOf(671, 527, 314, 672, 592, 265, 52)
        state.theme == LauncherTheme.DIAGONAL -> intArrayOf(662, 396, (0.44f * 1344 * 1010 / 1280).toInt(), 662, 472, 265, 58)
        else -> intArrayOf(660, 391, (0.44f * 1344 * 1010 / 1280).toInt(), 661, 456, 265, 55)
    }
    SpeedReactiveRings(v.speedKmh, state.isOverSpeed, state.accent, car[3], car[4], car[5], car[6])
    CarImage(state, car[0], car[1], car[2])

    val chips = when {
        glass || state.theme == LauncherTheme.HORIZON -> listOf(
            Chip(452, 461, 541, 486), Chip(919, 461, 831, 486), Chip(416, 614, 511, 585), Chip(923, 614, 831, 585)
        )
        state.theme == LauncherTheme.DIAGONAL -> listOf(
            Chip(462, 240, 498, 350), Chip(881, 240, 855, 323), Chip(459, 566, 482, 491), Chip(884, 566, 847, 466)
        )
        else -> listOf(Chip(439, 232, 501, 338), Chip(894, 232, 837, 306), Chip(439, 547, 493, 491), Chip(894, 547, 839, 473))
    }
    TireChips(state, chips, light || (themed && state.theme == LauncherTheme.DIAGONAL))

    if (state.theme == LauncherTheme.HORIZON) {
        HorizonArcGauges(v.speedKmh, v.powerKw, state.isOverSpeed, state.accent)
        listOf(Triple(79, "${v.speedKmh.toInt()}", "km/h"), Triple(1155, "${v.powerKw.toInt()}", "kW")).forEach { (x, n, unit) ->
            Column(Modifier.at(x, 492, 110, 96), horizontalAlignment = Alignment.CenterHorizontally) {
                T(n, 58, color = if (unit == "km/h") speedColor else Color.White, bold = true)
                T(unit, 17, color = TextSecondary)
            }
        }
    } else {
        val y = if (state.theme == LauncherTheme.DIAGONAL) 328 else 318
        val x = if (state.theme == LauncherTheme.DIAGONAL) 179 else 129
        Column(Modifier.at(x - 90, y, 180, 140), horizontalAlignment = Alignment.CenterHorizontally) {
            T("${v.speedKmh.toInt()}", 90, color = speedColor, bold = true)
            T("km/h", 21, color = if (light) Color(0xFF5E7088) else Color(0xFF7FB4D4))
        }
    }

    // شريط الخريطة وزر المدينة
    val pill = if (light) Color(0xF2FFFFFF) else Color(0xCC24333F)
    val pillFg = if (light) Color(0xFF22344A) else TextPrimary
    fun Modifier.pill(r: Int) = glass(r, pill, Color(0x44A8C4D8))
    if (themed) when (state.theme) {
        LauncherTheme.SPATIAL -> {
            Row(Modifier.at(1012, 148, 254, 38).pill(19), Arrangement.Center, Alignment.CenterVertically) {
                Ic(Icons.Default.UploadFile, pillFg, 20, Modifier.tap(pickMap))
                T("  $city", 14, color = pillFg, bold = true)
                T(" • MapLibre 3D • 118 MB", 14, color = TextSecondary)
            }
            Box(Modifier.at(1289, 148, 38, 38).pill(19).tap(onCity), Alignment.Center) { Ic(Icons.Default.MoreVert, pillFg, 22) }
        }
        LauncherTheme.DIAGONAL -> {
            Box(Modifier.at(1192, 112, 78, 33).pill(16).tap(pickMap), Alignment.Center) { T(".mbtiles", 15, color = pillFg) }
            Box(Modifier.at(1278, 112, 33, 33).pill(16).tap(onCity), Alignment.Center) { Ic(Icons.Default.MoreVert, pillFg, 20) }
        }
        else -> {
            Row(Modifier.at(39, 98, 105, 35).pill(8).tap(pickMap), Arrangement.Center, Alignment.CenterVertically) {
                Ic(Icons.Default.Layers, pillFg, 18); T(" .mbtiles", 15, color = pillFg)
            }
            T("$city • MapLibre 3D • 118 MB", 15, Modifier.at(960, 105, 298, 24), TextSecondary, align = TextAlign.End)
            Box(Modifier.at(1269, 98, 36, 35).pill(8).tap(onCity), Alignment.Center) { Ic(Icons.Default.MoreVert, pillFg, 22) }
        }
    }

    val (px, py) = when (state.theme) {
        LauncherTheme.DIAGONAL -> 179 to 576
        LauncherTheme.HORIZON -> 228 to 716
        else -> 129 to 581
    }
    PaletteButton(px, py, light, onPalette)
}

// ───────────────────────── الثيم الكلاسيكي ─────────────────────────

private fun polar(c: Offset, deg: Float, r: Float): Offset {
    val a = Math.toRadians(deg.toDouble())
    return Offset(c.x + (cos(a) * r).toFloat(), c.y + (sin(a) * r).toFloat())
}

@Composable
private fun ClassicStage(state: LauncherState, update: Update, onCity: () -> Unit, onPalette: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    val v = state.vehicle
    val pickMap = rememberMbtilesPicker()
    fun Modifier.card() = glass(18, Color(0xFF233440), Color(0x555DB8CC), Color(0xFF172430))

    Box(Modifier.at(27, 113, 381, 544).card())
    Box(Modifier.at(936, 113, 381, 544).card())
    Image(painterResource(R.drawable.bg_classic_map), null, Modifier.at(427, 113, 490, 263).glass(14), contentScale = ContentScale.FillBounds)
    Image(painterResource(R.drawable.bg_classic_stage), null, Modifier.at(427, 395, 490, 261).glass(14), contentScale = ContentScale.FillBounds)

    T("${CITIES[state.city.coerceIn(0, 2)].second} • MapLibre 3D • 118 MB", 17, Modifier.at(445, 128, 330, 26), bold = true, align = TextAlign.Start)
    Box(Modifier.at(868, 124, 36, 32).tap(onCity), Alignment.Center) { Ic(Icons.Default.MoreVert, TextPrimary, 22) }
    Row(Modifier.at(445, 160, 90, 28).glass(7, Color(0xCC2A3A46)).tap(pickMap), Arrangement.Center, Alignment.CenterVertically) {
        Ic(Icons.Default.FileUpload, TextPrimary, 16); T(" .mbtiles", 13)
    }

    T("eQ7 Kinetic Stage", 19, Modifier.at(445, 408, 240, 28), bold = true, align = TextAlign.Start)
    SpeedReactiveRings(v.speedKmh, state.isOverSpeed, state.accent, 671, 590, 180, 38)
    CarImage(state, 668, 533, 245)
    TireChips(state, listOf(Chip(498, 483, 578, 503), Chip(845, 475, 778, 497), Chip(498, 612, 579, 593), Chip(845, 612, 751, 585)), false, 87, 27, 13)

    T(tr("عداد السرعة الكهربائي الفاخر", "Luxury Electric Speedometer Gauge"), 19, Modifier.at(60, 133, 315, 60), bold = true, title = true, lines = 2)
    SpeedDial(state)
    Column(Modifier.at(157, 305, 120, 130), horizontalAlignment = Alignment.CenterHorizontally) {
        T("GEAR", 12, color = TextSecondary)
        T("P", 22, color = state.accent, bold = true)
        T("${v.speedKmh.toInt()}", 50, color = if (state.isOverSpeed) AlertRed else Color.White, bold = true)
        T("km/h", 15, color = TextSecondary)
    }
    PaletteButton(217, 611, false, onPalette)

    val title = listOf(
        tr("كرونومتر السيارة السويسري الفاخر", "Swiss Luxury Automotive Chronometer"),
        tr("حالة الشحن", "Charge status"), tr("استهلاك الطاقة", "Power flow"), tr("البوصلة", "Compass")
    )[tab]
    T(title, 19, Modifier.at(969, 133, 315, 60), bold = true, title = true, lines = 2)
    ChronoDial(state, tab)

    Box(Modifier.at(974, 592, 306, 39).glass(20, Color(0x33101820)))
    listOf(tr("ساعة", "Clock"), tr("شحن", "Charge"), tr("طاقة", "Power"), tr("بوصلة", "Compass")).forEachIndexed { i, s ->
        Box(
            Modifier.at(977 + i * 76, 595, 72, 33)
                .glass(17, if (tab == i) state.accent else Color.Transparent, Color.Transparent).tap { tab = i },
            Alignment.Center
        ) { T(s, 15, color = if (tab == i) Color(0xFF08202A) else TextPrimary, bold = true) }
    }
}

@Composable
private fun SpeedDial(state: LauncherState) {
    val speed = state.vehicle.speedKmh.coerceIn(0f, 160f)
    val c = Offset(217f, 379f)
    Canvas(Modifier.fillMaxSize()) {
        scale(1.dp.toPx(), Offset.Zero) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF152533), Color(0xFF2B3F4E)), c, 163f), 163f, c)
            drawCircle(Color(0xFF8AA2B2), 162f, c, style = Stroke(3f))
            drawCircle(state.accent.copy(alpha = 0.35f), 157f, c, style = Stroke(2f))
            for (i in 0..32) {
                val deg = 146f + i * 7.75f
                val major = i % 4 == 0
                drawLine(
                    if (i >= 24) Color(0xFFE5484D) else state.accent,
                    polar(c, deg, 150f), polar(c, deg, if (major) 134f else 142f), if (major) 3f else 1.3f
                )
            }
            drawArc(Color(0xAAE5484D), 332f, 62f, false, c - Offset(146f, 146f), androidx.compose.ui.geometry.Size(292f, 292f), style = Stroke(9f))
            drawCircle(Color(0xFF17222D), 86f, c)
            drawCircle(Color(0xFF51697A), 86f, c, style = Stroke(2f))
            val deg = 146f + speed * 1.55f
            drawLine(state.accent.copy(alpha = 0.3f), polar(c, deg, 30f), polar(c, deg, 140f), 10f, StrokeCap.Round)
            drawLine(state.accent, polar(c, deg, 30f), polar(c, deg, 140f), 4f, StrokeCap.Round)
        }
    }
    for (i in 0..8) {
        val p = polar(c, 146f + i * 31f, 117f)
        T("${i * 20}", 18, Modifier.at(p.x.toInt() - 22, p.y.toInt() - 12, 44, 26))
    }
}

/** اللوحة اليمنى: ساعة / شحن / طاقة / بوصلة بنفس الإطار المعدني. */
@Composable
private fun ChronoDial(state: LauncherState, tab: Int) {
    val now = rememberNow()
    val cal = Calendar.getInstance().apply { time = now }
    val c = Offset(1126f, 378f)
    Canvas(Modifier.fillMaxSize()) {
        scale(1.dp.toPx(), Offset.Zero) {
            drawCircle(Brush.linearGradient(listOf(Color(0xFFD8E0E6), Color(0xFF5B666F), Color(0xFFB9C2C9)), c - Offset(163f, 163f), c + Offset(163f, 163f)), 163f, c)
            drawCircle(Brush.sweepGradient(listOf(Color(0xFF2A3036), Color(0xFF565E66), Color(0xFF2A3036), Color(0xFF565E66), Color(0xFF2A3036)), c), 148f, c)
            if (tab == 0 || tab == 3) for (i in 0..59) {
                val deg = i * 6f - 90f
                if (i % 5 == 0) {
                    drawLine(Color(0xFFDDE6EC), polar(c, deg, 138f), polar(c, deg, 108f), 9f)
                    drawLine(Color(0xFF9FF0E8), polar(c, deg, 135f), polar(c, deg, 111f), 4f)
                } else drawLine(Color(0x88DDE6EC), polar(c, deg, 143f), polar(c, deg, 137f), 1f)
            }
            when (tab) {
                0 -> {
                    val m = cal.get(Calendar.MINUTE)
                    val h = cal.get(Calendar.HOUR) + m / 60f
                    fun hand(deg: Float, len: Float, w: Float) {
                        drawLine(Color(0xFFE8EEF2), c, polar(c, deg - 90f, len), w, StrokeCap.Round)
                        drawLine(Color(0xFF9FF0E8), polar(c, deg - 90f, len * 0.35f), polar(c, deg - 90f, len - 6f), w * 0.35f, StrokeCap.Round)
                    }
                    hand(h * 30f, 82f, 10f)
                    hand(m * 6f, 122f, 7f)
                    val s = cal.get(Calendar.SECOND) * 6f - 90f
                    drawLine(state.accent, polar(c, s + 180f, 28f), polar(c, s, 132f), 2.5f)
                    drawCircle(Color(0xFFD8E0E6), 8f, c)
                    drawCircle(state.accent, 3f, c)
                }
                1, 2 -> {
                    val f = if (tab == 1) state.vehicle.batteryPercent / 100f else (state.vehicle.powerKw.coerceIn(0f, 150f) / 150f)
                    val o = c - Offset(120f, 120f)
                    val sz = androidx.compose.ui.geometry.Size(240f, 240f)
                    drawArc(Color(0x44FFFFFF), 135f, 270f, false, o, sz, style = Stroke(14f, cap = StrokeCap.Round))
                    drawArc(state.accent, 135f, 270f * f, false, o, sz, style = Stroke(14f, cap = StrokeCap.Round))
                }
                else -> {
                    drawLine(Color(0xFFE5484D), c, polar(c, -90f, 96f), 9f, StrokeCap.Round)
                    drawLine(Color(0xFFDDE6EC), c, polar(c, 90f, 96f), 9f, StrokeCap.Round)
                    drawCircle(state.accent, 8f, c)
                }
            }
        }
    }
    when (tab) {
        0 -> {
            Image(painterResource(R.drawable.logo_wordmark), null, Modifier.at(1086, 298, 80, 20), contentScale = ContentScale.Fit)
            Row(Modifier.at(1166, 365, 72, 27).glass(3, Color(0xFF1B2025)), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                T(SimpleDateFormat("EEE", Locale.US).format(now).uppercase(), 13, bold = true)
                Box(Modifier.size(28.dp, 21.dp).background(Color(0xFFE8EEF2)), Alignment.Center) {
                    T("${cal.get(Calendar.DAY_OF_MONTH)}", 14, color = Color.Black, bold = true)
                }
            }
        }
        1, 2 -> Column(Modifier.at(1046, 340, 160, 90), horizontalAlignment = Alignment.CenterHorizontally) {
            T(if (tab == 1) "${state.vehicle.batteryPercent}%" else "${state.vehicle.powerKw.toInt()}", 46, bold = true)
            T(if (tab == 1) "${state.rangeKm} km" else "kW", 18, color = TextSecondary)
        }
        else -> T("N", 26, Modifier.at(1106, 250, 40, 34), bold = true)
    }
}
