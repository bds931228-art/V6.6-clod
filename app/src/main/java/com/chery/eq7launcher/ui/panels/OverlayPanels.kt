package com.chery.eq7launcher.ui.panels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chery.eq7launcher.R
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.screens.Update
import com.chery.eq7launcher.ui.theme.*

private val Muted = Color(0xFFA9BAC8)
private val Green = Color(0xFF3DD68C)

@Composable
private fun Shell(x: Int, y: Int, w: Int, h: Int, accent: Color, onClose: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xB3050A10)).tap(onClose))
    Box(Modifier.at(x, y, w, h).glass(20, Color(0xF21E2C39), accent.copy(alpha = 0.35f), Color(0xF2141F2A)).tap { })
    Box(Modifier.at(x + w / 4, y, w / 2, 2).background(Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.Transparent))))
    content()
}

@Composable
private fun Line(x: Int, y: Int, w: Int, h: Int = 1) = Box(Modifier.at(x, y, w, h).background(Color(0x24FFFFFF)))

@Composable
private fun Slide(x: Int, y: Int, w: Int, value: Float, range: ClosedFloatingPointRange<Float>, accent: Color, hollow: Boolean = false, fill: Float? = null, onChange: (Float) -> Unit) {
    val change by rememberUpdatedState(onChange)
    val f = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    fun at(px: Float, width: Int) = change(range.start + (px / width).coerceIn(0f, 1f) * (range.endInclusive - range.start))
    Canvas(
        Modifier.at(x, y - 18, w, 36)
            .pointerInput(range) { detectTapGestures { at(it.x, size.width) } }
            .pointerInput(range) { detectHorizontalDragGestures { ch, _ -> at(ch.position.x, size.width) } }
    ) {
        val u = 1.dp.toPx()
        val mid = size.height / 2
        drawLine(Color(0x40FFFFFF), Offset(0f, mid), Offset(size.width, mid), 9 * u, StrokeCap.Round)
        drawLine(accent, Offset(0f, mid), Offset(size.width * (fill ?: f), mid), 9 * u, StrokeCap.Round)
        val p = Offset(size.width * f, mid)
        drawCircle(accent.copy(alpha = 0.25f), 16 * u, p)
        drawCircle(accent, 11 * u, p)
        if (hollow) drawCircle(Color(0xFF1B2835), 7 * u, p)
    }
}

@Composable
private fun Switch(x: Int, y: Int, w: Int, h: Int, on: Boolean, accent: Color, onClick: () -> Unit) {
    Box(Modifier.at(x, y, w, h).glass(h / 2, if (on) accent else Color(0x22FFFFFF), Color(0x66FFFFFF)).tap(onClick))
    Box(Modifier.at(if (on) x + w - h + 2 else x + 2, y + 2, h - 4, h - 4).glass(h / 2, if (on) Color.White else Muted, Color.Transparent))
}

@Composable
private fun Choice(x: Int, y: Int, w: Int, h: Int, selected: Boolean, accent: Color, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.at(x, y, w, h).glass(
            9, if (selected) accent.copy(alpha = 0.22f) else Color(0x14FFFFFF),
            if (selected) accent else Color(0x33FFFFFF)
        ).tap(onClick),
        Arrangement.Center, Alignment.CenterVertically, content
    )
}

@Composable
private fun Badge(x: Int, y: Int, accent: Color) =
    Box(Modifier.at(x, y, 18, 18).glass(9, accent, Color.Transparent), Alignment.Center) { Ic(Icons.Default.Check, Color(0xFF08202A), 13) }

// ───────────────────────── حالة السيارة والتشخيص ─────────────────────────

@Composable
fun VehicleStatusPanel(state: LauncherState, update: Update, onClose: () -> Unit) {
    val a = state.accent
    val v = state.vehicle
    Shell(169, 91, 1007, 574, a, onClose) {
        val diag = tr("التشخيص الذكي", "Smart diagnostics")
        T("Chery eQ7 • $diag", 17, Modifier.at(202, 122, 260, 26), Muted, align = TextAlign.Start)
        Row(Modifier.at(202, 150, 220, 22), verticalAlignment = Alignment.CenterVertically) {
            Ic(Icons.Default.CheckCircle, Green, 17)
            T("  " + tr("الأنظمة سليمة", "All systems normal"), 14, color = Green)
        }
        Row(Modifier.at(472, 118, 400, 60), Arrangement.Center, Alignment.CenterVertically) {
            Ic(Icons.Default.DirectionsCar, a, 36)
            Spacer(Modifier.width(12.dp))
            T(tr("حالة السيارة", "Vehicle status"), 32, bold = true, title = true)
        }
        Row(Modifier.at(1040, 128, 105, 34).tap(onClose), Arrangement.End, Alignment.CenterVertically) {
            Ic(Icons.Default.Close, Muted, 22); T("  " + tr("إغلاق", "Close"), 16, color = Muted)
        }
        Line(201, 198, 942)
        Line(672, 232, 1, 400)

        Row(Modifier.at(202, 238, 330, 64), verticalAlignment = Alignment.CenterVertically) {
            T("${v.batteryPercent}%", 46, color = a, bold = true)
            T("  •  ", 22, color = Muted)
            T("${state.rangeKm}", 46, color = a, bold = true)
            T(" km", 28, color = Muted, bold = true)
        }
        T(tr("حد الشحن: ", "Charge limit: ") + "${state.chargeLimitPercent}%", 14, Modifier.at(480, 278, 157, 22), Muted, align = TextAlign.End)
        Slide(201, 315, 436, state.chargeLimitPercent.toFloat(), 0f..100f, a, hollow = true, fill = v.batteryPercent / 100f) {
            update { copy(chargeLimitPercent = it.toInt().coerceIn(50, 100)) }
        }
        T(
            tr("شحن سريع DC • متبقي 22 دقيقة حتى ${state.chargeLimitPercent}%", "DC fast charge • 22 min left to ${state.chargeLimitPercent}%"),
            14, Modifier.at(202, 330, 435, 22), Muted, align = TextAlign.Start
        )
        T(tr("معيار حساب المدى", "Range standard"), 17, Modifier.at(202, 382, 240, 28), bold = true, align = TextAlign.Start)
        RangeStandard.entries.forEachIndexed { i, s ->
            val on = s == state.rangeStandard
            Row(
                Modifier.at(201 + i * 149, 417, 138, 43)
                    .glass(8, if (on) a else Color(0x14FFFFFF), if (on) a else Color(0x40FFFFFF))
                    .tap { update { copy(rangeStandard = s) } },
                Arrangement.Center, Alignment.CenterVertically
            ) {
                val c = if (on) Color(0xFF08202A) else TextPrimary
                if (on) Ic(Icons.Default.Check, c, 18, Modifier.padding(end = 6.dp))
                T(s.name, 17, color = c, bold = on)
            }
        }

        @Composable
        fun action(x: Int, y: Int, ar: String, en: String, icon: Int?, vector: ImageVector?, on: Boolean, click: () -> Unit) {
            Choice(x, y, 211, 57, on, a, click) {
                if (icon != null) Ic(painterResource(icon), a, 30) else Ic(vector!!, a, 28)
                Spacer(Modifier.width(12.dp))
                T(tr(ar, en), 16, bold = true)
            }
        }
        action(201, 504, if (state.doorsLocked) "قفل الأبواب" else "الأبواب مفتوحة", if (state.doorsLocked) "Doors locked" else "Doors unlocked",
            null, if (state.doorsLocked) Icons.Default.Lock else Icons.Default.LockOpen, !state.doorsLocked) { update { copy(doorsLocked = !doorsLocked) } }
        action(426, 504, "الصندوق الخلفي", "Trunk", R.drawable.ic_trunk, null, state.trunkOpen) { update { copy(trunkOpen = !trunkOpen) } }
        action(201, 575, "منفذ الشحن", "Charge port", null, Icons.Default.Power, state.chargePortOpen) { update { copy(chargePortOpen = !chargePortOpen) } }
        action(426, 575, "طي المرايا", "Fold mirrors", R.drawable.ic_mirror, null, state.mirrorsFolded) { update { copy(mirrorsFolded = !mirrorsFolded) } }

        Image(painterResource(state.carColor.top), null, Modifier.at(836, 248, 172, 342), contentScale = ContentScale.FillBounds)
        val names = listOf(
            tr("أمامية يسار: FL", "Front left: FL"), tr("أمامية يمين: FR", "Front right: FR"),
            tr("خلفية يسار: RL", "Rear left: RL"), tr("خلفية يمين: RR", "Rear right: RR")
        )
        val pos = listOf(702 to 266, 1020 to 266, 702 to 492, 1020 to 492)
        pos.forEachIndexed { i, (x, y) ->
            Line(if (i % 2 == 0) x + 124 else 996, if (i < 2) 314 else 514, if (i % 2 == 0) 28 else 24)
            Column(
                Modifier.at(x, y, 124, 77).glass(9, Color(0x1AFFFFFF)).padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                T(names[i], 12, color = Muted)
                T("${v.tireBar[i]} bar • ${v.tireTemp[i]}°C", 15, bold = true)
                T(tr("طبيعي", "Normal"), 12, color = Green)
            }
        }
        T(tr("حالة الإطارات: مستقرة  •  حرارة المكابح: طبيعية", "Tires: stable  •  Brake temperature: normal"), 14, Modifier.at(690, 610, 466, 24), Muted)
    }
}

// ───────────────────────── التكييف والمناخ ─────────────────────────

@Composable
fun ClimateControlPanel(state: LauncherState, update: Update, onClose: () -> Unit) {
    val a = state.accent
    Shell(182, 155, 981, 469, a, onClose) {
        Box(Modifier.at(183, 156, 979, 59).background(Color(0x14FFFFFF)))
        Row(Modifier.at(207, 170, 260, 28)) {
            T(tr("الوضع التلقائي: ", "Auto mode: "), 15, color = Muted)
            T(if (state.acAuto) tr("نشط", "Active") else tr("متوقف", "Off"), 15, color = a, bold = true)
        }
        Row(Modifier.at(523, 164, 300, 40).tap(onClose), Arrangement.Center, Alignment.CenterVertically) {
            Ic(painterResource(R.drawable.ic_fan), TextPrimary, 24)
            T("  " + tr("التكييف والمناخ", "Climate") + "  ", 19, bold = true, title = true)
            Ic(Icons.Default.KeyboardArrowDown, TextPrimary, 24)
        }
        Box(Modifier.at(1106, 164, 40, 40).tap(onClose), Alignment.Center) { Ic(Icons.Default.Close, TextPrimary, 26) }

        @Composable
        fun round(cx: Int, cy: Int, r: Int, sign: String, ring: Color, click: () -> Unit) {
            Box(Modifier.at(cx - r, cy - r, r * 2, r * 2).glass(r, Color(0x22FFFFFF), ring).tap(click), Alignment.Center) {
                T(sign, if (r > 20) 30 else 20, color = if (r > 20) a else TextPrimary)
            }
        }
        fun temp(driver: Boolean, delta: Float) = update {
            val t = ((if (driver) driverTempC else passengerTempC) + delta).coerceIn(16f, 30f)
            when {
                acSync -> copy(driverTempC = t, passengerTempC = t)
                driver -> copy(driverTempC = t)
                else -> copy(passengerTempC = t)
            }
        }
        T(tr("السائق", "Driver"), 14, Modifier.at(259, 248, 120, 22), Muted)
        round(239, 295, 27, "−", a) { temp(true, -0.5f) }
        T(String.format(java.util.Locale.US, "%.1f°C", state.driverTempC), 27, Modifier.at(267, 277, 104, 36), bold = true)
        round(398, 295, 27, "+", a) { temp(true, 0.5f) }
        T(tr("المرافق", "Passenger"), 14, Modifier.at(964, 248, 120, 22), Muted)
        round(945, 295, 27, "−", a) { temp(false, -0.5f) }
        T(String.format(java.util.Locale.US, "%.1f°C", state.passengerTempC), 27, Modifier.at(973, 277, 104, 36), bold = true)
        round(1104, 295, 27, "+", a) { temp(false, 0.5f) }

        Row(Modifier.at(522, 245, 300, 26), Arrangement.Center, Alignment.CenterVertically) {
            Ic(painterResource(R.drawable.ic_fan), TextPrimary, 22)
            T("  " + tr("سرعة المروحة: ", "Fan speed: ") + state.fanLevel, 15)
        }
        round(486, 289, 16, "−", Color(0x33FFFFFF)) { update { copy(fanLevel = (fanLevel - 1).coerceAtLeast(0)) } }
        round(858, 289, 16, "+", Color(0x33FFFFFF)) { update { copy(fanLevel = (fanLevel + 1).coerceAtMost(7)) } }
        for (i in 0..6) {
            Box(Modifier.at(515 + i * 45, 278, 43, 22).tap { update { copy(fanLevel = i + 1) } }, Alignment.Center) {
                Box(Modifier.fillMaxWidth().height(9.dp).background(if (i < state.fanLevel) a else Color(0x40FFFFFF)))
            }
        }
        T("${state.fanLevel} / 7", 15, Modifier.at(642, 302, 60, 22), bold = true)

        @Composable
        fun flow(cx: Int, icon: Int, ar: String, en: String, on: Boolean, click: () -> Unit) {
            Column(Modifier.at(cx - 46, 342, 92, 56).tap(click), horizontalAlignment = Alignment.CenterHorizontally) {
                Ic(painterResource(icon), if (on) a else Muted, 34)
                T(tr(ar, en), 12, color = if (on) a else Muted)
            }
        }
        flow(494, R.drawable.ic_flow_face, "الوجه", "Face", state.airflow == 0) { update { copy(airflow = 0) } }
        flow(582, R.drawable.ic_flow_both, "الوجه والقدمين", "Face & feet", state.airflow == 1) { update { copy(airflow = 1) } }
        flow(671, R.drawable.ic_flow_feet, "القدمين", "Feet", state.airflow == 2) { update { copy(airflow = 2) } }
        flow(760, R.drawable.ic_defrost_front, "الزجاج الأمامي", "Windshield", state.defrostFront) { update { copy(defrostFront = !defrostFront) } }
        flow(848, R.drawable.ic_defrost_rear, "الزجاج الخلفي", "Rear window", state.defrostRear) { update { copy(defrostRear = !defrostRear) } }

        // المقعد: الضغط يبدّل تسخين ← تبريد ← إيقاف
        @Composable
        fun seat(x: Int, barsX: Int, level: Int, mirrored: Boolean, click: () -> Unit) {
            Box(Modifier.at(x, 343, 44, 44).tap(click), Alignment.Center) {
                Ic(
                    painterResource(R.drawable.ic_seat_heat), if (level == 1) AlertAmber else if (level == -1) a else Muted, 44,
                    Modifier.scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f)
                )
            }
            listOf(1 to Color(0xFFFF8A3D), 0 to Color(0xFF66737F), -1 to a).forEachIndexed { i, (l, c) ->
                Box(Modifier.at(barsX, 349 + i * 13, 18, 5).background(if (level == l || l == 0) c else c.copy(alpha = 0.3f)))
            }
        }
        seat(303, 276, state.driverSeat, false) { update { copy(driverSeat = if (driverSeat == 1) -1 else driverSeat + 1) } }
        seat(996, 1049, state.passengerSeat, true) { update { copy(passengerSeat = if (passengerSeat == 1) -1 else passengerSeat + 1) } }

        Line(216, 420, 912)

        @Composable
        fun toggle(i: Int, top: String?, icon: Int?, sub: String, on: Boolean, click: () -> Unit) {
            val x = 256 + i * 142
            Box(Modifier.at(x, 444, 122, 53).glass(27, if (on) a.copy(alpha = 0.18f) else Color(0x14FFFFFF), if (on) a else Color(0x2EFFFFFF)).tap(click))
            Column(Modifier.at(x, 449, 122, 46), horizontalAlignment = Alignment.CenterHorizontally) {
                if (icon != null) Ic(painterResource(icon), TextPrimary, 24) else T(top!!, 17, bold = true)
                T(sub, 12, color = Muted)
            }
            Box(Modifier.at(x + 99, 456, 9, 9).glass(5, if (on) a else Color(0x66FFFFFF), Color.Transparent))
        }
        toggle(0, "AUTO", null, if (state.acAuto) tr("نشط", "Active") else tr("متوقف", "Off"), state.acAuto) { update { copy(acAuto = !acAuto) } }
        toggle(1, "SYNC", null, tr("مزامنة", "Sync"), state.acSync) {
            update { copy(acSync = !acSync, passengerTempC = if (!acSync) driverTempC else passengerTempC) }
        }
        toggle(2, null, R.drawable.ic_recirc, tr("إعادة تدوير", "Recirculate"), state.acRecirc) { update { copy(acRecirc = !acRecirc) } }
        toggle(3, "AQS", null, tr("جودة الهواء", "Air quality"), state.acAqs) { update { copy(acAqs = !acAqs) } }
        toggle(4, "AC", null, tr("التبريد", "Cooling"), state.acCooling) { update { copy(acCooling = !acCooling) } }
        toggle(5, null, R.drawable.ic_steering_heat, tr("تسخين المقود", "Wheel heat"), state.steeringHeat) { update { copy(steeringHeat = !steeringHeat) } }

        Line(216, 521, 912)
        Line(710, 537, 1, 66)
        T(tr("معطر المقصورة", "Cabin fragrance"), 16, Modifier.at(420, 533, 250, 26), bold = true, align = TextAlign.End)
        val scents = listOf(tr("هادئ", "Soft"), tr("طبيعي", "Natural"), tr("مكثف", "Strong"))
        scents.forEachIndexed { i, s ->
            Box(Modifier.at(578 - i * 68 + 0, 561, 62, 26).tap { update { copy(scentLevel = i) } }, Alignment.Center) {
                T(s, 14, color = if (i == state.scentLevel) a else Muted, bold = i == state.scentLevel)
            }
            if (i < 2) Box(Modifier.at(573 - i * 68, 573, 3, 3).background(Muted))
        }
        T(tr("عطر الغابة الساحرة (نشط)", "Enchanted forest (active)"), 12, Modifier.at(420, 586, 220, 22), Muted, align = TextAlign.End)
        Box(Modifier.at(645, 566, 32, 36)) { Ic(painterResource(R.drawable.ic_bottle), Muted, 32) }
        T(tr("تنقية الهواء ION", "ION air purifier"), 16, Modifier.at(730, 533, 126, 26), bold = true, align = TextAlign.End)
        T(if (state.ionizerOn) tr("نشط", "Active") else tr("متوقف", "Off"), 15, Modifier.at(770, 561, 52, 24), a)
        Switch(830, 564, 36, 19, state.ionizerOn, a) { update { copy(ionizerOn = !ionizerOn) } }
    }
}

// ───────────────────────── مركز التحكم والضبط ─────────────────────────

@Composable
fun ControlCenterPanel(state: LauncherState, update: Update, onClose: () -> Unit, onClean: () -> Unit, onPickImage: () -> Unit) {
    val a = state.accent
    var wallMenu by remember { mutableStateOf(false) }
    Shell(169, 95, 1007, 625, a, onClose) {
        Box(Modifier.at(183, 110, 40, 40).tap(onClose), Alignment.Center) { Ic(Icons.Default.Close, TextPrimary, 28) }
        Row(Modifier.at(452, 108, 440, 46), Arrangement.Center, Alignment.CenterVertically) {
            T(tr("مركز التحكم والضبط", "Control center"), 24, bold = true, title = true)
            Spacer(Modifier.width(12.dp))
            Ic(Icons.Default.Tune, TextPrimary, 28)
        }
        Line(170, 166, 1005)
        listOf(190 to 188, 681 to 188, 190 to 367, 681 to 367).forEach { (x, y) ->
            Box(Modifier.at(x, y, 473, if (y == 188) 162 else 157).glass(12, Color(0x12FFFFFF)))
        }
        @Composable
        fun title(x: Int, y: Int, s: String) = T(s, 17, Modifier.at(x, y, 440, 28), bold = true, align = if (LocalEn.current) TextAlign.Start else TextAlign.End)

        // لون السيارة
        title(206, 203, tr("لون السيارة", "Car color"))
        CarColor.entries.forEachIndexed { i, c ->
            val x = 207 + i * 113
            val on = state.carColor == c
            Choice(x, 246, 101, 50, on, a, { update { copy(carColor = c) } }) {
                T(tr(c.ar, c.en), 15)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(30.dp).glass(15, c.swatch, Color(0x99FFFFFF)))
            }
            if (on) Badge(x + 87, 241, a)
        }
        T(tr("يتطابق عبر جميع الثيمات الأربعة", "Applies across all four themes"), 14, Modifier.at(206, 311, 440, 24), Muted, align = if (LocalEn.current) TextAlign.Start else TextAlign.End)

        // السرعة المحددة
        title(696, 203, tr("السرعة المحددة", "Speed limit"))
        Slide(698, 265, 319, state.speedLimitKmh.toFloat(), 40f..180f, a) { update { copy(speedLimitKmh = it.toInt()) } }
        Row(Modifier.at(1028, 242, 112, 46), verticalAlignment = Alignment.Bottom) {
            T("${state.speedLimitKmh}", 34, color = a, bold = true)
            T(" km/h", 15, Modifier.padding(bottom = 6.dp), Muted)
        }
        listOf(80, 100, 120, 140).forEachIndexed { i, p ->
            Choice(698 + i * 48, 305, 40, 28, state.speedLimitKmh == p, a, { update { copy(speedLimitKmh = p) } }) { T("$p", 14) }
        }
        T("km/h", 14, Modifier.at(888, 308, 40, 22), Muted)
        T(tr("نغمة التنبيه عند التجاوز", "Overspeed chime"), 13, Modifier.at(928, 309, 160, 22), align = TextAlign.End)
        Switch(1096, 307, 42, 23, state.speedAlertToneEnabled, a) { update { copy(speedAlertToneEnabled = !speedAlertToneEnabled) } }

        // وضع القيادة
        title(206, 382, tr("وضع القيادة", "Drive mode"))
        DriveMode.entries.forEachIndexed { i, m ->
            val x = 207 + i * 150
            val on = state.driveMode == m
            Choice(x, 425, 139, 45, on, a, {
                update { copy(driveMode = m, customAccent = if (driveModeLinksAccent) m.accent else customAccent) }
            }) {
                Ic(
                    when (m) { DriveMode.ECO -> Icons.Default.Eco; DriveMode.COMFORT -> Icons.Default.DirectionsCar; DriveMode.SPORT -> Icons.Default.SportsScore },
                    if (m == DriveMode.COMFORT) a else m.accent, 22
                )
                T("  ${m.name}", 15, color = if (m == DriveMode.COMFORT) TextPrimary else m.accent)
            }
            if (on) Badge(x + 124, 420, a)
        }
        Row(
            Modifier.at(206, 484, 440, 28).tap { update { copy(driveModeLinksAccent = !driveModeLinksAccent) } },
            if (LocalEn.current) Arrangement.Start else Arrangement.End
        ) {
            T(tr("الربط التلقائي للثيم: ", "Auto theme link: "), 14, color = Muted)
            T(if (state.driveModeLinksAccent) tr("مفعل", "On") else tr("معطل", "Off"), 14, color = a)
        }

        // الصوت والسطوع
        title(696, 382, tr("مستوى الصوت والسطوع", "Sound and brightness"))
        @Composable
        fun level(y: Int, icon: ImageVector, label: String, value: Int, set: (Int) -> Unit) {
            Box(Modifier.at(699, y - 12, 24, 24)) { Ic(icon, TextPrimary, 24) }
            T(label, 14, Modifier.at(728, y - 12, 96, 24), align = TextAlign.End)
            Slide(836, y, 254, value.toFloat(), 0f..100f, a) { set(it.toInt()) }
            T("$value%", 16, Modifier.at(1100, y - 12, 44, 24), a)
        }
        level(443, Icons.Default.LightMode, tr("سطوع الشاشة", "Brightness"), state.brightnessPercent) { update { copy(brightnessPercent = it.coerceAtLeast(10)) } }
        level(491, Icons.Default.VolumeUp, tr("مستوى الصوت", "Volume"), state.volumePercent) { update { copy(volumePercent = it) } }

        @Composable
        fun tile(i: Int, label: String, on: Boolean, drawable: Int?, vector: ImageVector?, click: () -> Unit) {
            val x = 190 + i * 164 - if (i == 5) 3 else 0
            Box(Modifier.at(x, 541, 146, 88).glass(12, if (on) a.copy(alpha = 0.16f) else Color(0x14FFFFFF), if (on) a else Color(0x26FFFFFF)).tap(click))
            Column(Modifier.at(x, 553, 146, 70), horizontalAlignment = Alignment.CenterHorizontally) {
                if (drawable != null) Ic(painterResource(drawable), if (on) a else Muted, 38) else Ic(vector!!, if (on) a else Muted, 36)
                Spacer(Modifier.height(6.dp))
                T(label, 14)
            }
        }
        tile(0, tr("تثبيت تلقائي", "Auto hold"), state.autoHold, R.drawable.ic_hold, null) { update { copy(autoHold = !autoHold) } }
        tile(1, tr("نظام الثبات", "Stability"), state.escOn, R.drawable.ic_esc, null) { update { copy(escOn = !escOn) } }
        tile(2, tr("كاميرا 360°", "360° camera"), state.camera360On, null, Icons.Default.Videocam) { update { copy(camera360On = !camera360On) } }
        tile(3, tr("إضاءة محيطية", "Ambient light"), state.ambientLightOn, null, Icons.Default.Lightbulb) { update { copy(ambientLightOn = !ambientLightOn) } }
        tile(4, tr("تنظيف الشاشة", "Clean screen"), false, null, Icons.Default.AutoAwesome, onClean)
        tile(5, tr("خلفية مخصصة", "Wallpaper"), state.wallpaper != Wallpaper.THEME, null, Icons.Default.Photo) { wallMenu = !wallMenu }

        Line(170, 650, 1005)
        T(tr("نسخة النظام: ", "System version: ") + "Chery OS v6.6.0", 14, Modifier.at(190, 674, 300, 24), Muted, align = TextAlign.Start)
        Box(Modifier.at(1030, 667, 124, 37).glass(8, a, a).tap(onClose), Alignment.Center) {
            T(tr("حفظ وتطبيق", "Save & apply"), 16, color = Color(0xFF08202A), bold = true)
        }

        if (wallMenu) {
            Column(Modifier.at(954, 400, 200, 134).glass(12, Color(0xFF2B3945), a).padding(7.dp)) {
                listOf(
                    tr("خلفية الثيم", "Theme background") to { update { copy(wallpaper = Wallpaper.THEME) } },
                    tr("البيت الزجاجي", "Glasshouse") to { update { copy(wallpaper = Wallpaper.GLASSHOUSE) } },
                    tr("صورة من الجهاز", "From device") to onPickImage
                ).forEach { (label, act) ->
                    Box(Modifier.fillMaxWidth().height(40.dp).tap { wallMenu = false; act() }, Alignment.Center) { T(label, 15) }
                }
            }
        }
    }
}
