package com.chery.eq7launcher.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.chery.eq7launcher.R
import com.chery.eq7launcher.ui.theme.AlertRed
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val R_ARC = 147f
private const val CY = 537f
private const val HALF = 56f

private fun DrawScope.arcGauge(
    left: Boolean, value: Float, ticks: List<Int>, majors: List<Int>, window: Float,
    accent: Color, paint: Paint
) {
    val cx = if (left) 199f else 1146f
    fun point(deg: Float, r: Float): Offset {
        val a = Math.toRadians((if (left) 180f + deg else -deg).toDouble())
        return Offset(cx + (cos(a) * r).toFloat(), CY + (sin(a) * r).toFloat())
    }
    drawArc(
        accent.copy(alpha = 0.45f), if (left) 180f - HALF else -HALF, HALF * 2, false,
        Offset(cx - R_ARC, CY - R_ARC), Size(R_ARC * 2, R_ARC * 2), style = Stroke(1.5f)
    )
    for (v in ticks) {
        val n = (v - value) / window
        if (abs(n) > 1f) continue
        val fade = (1f - n * n * 0.9f).coerceIn(0f, 1f)
        val major = v in majors
        // على اليسار القيم الأعلى للأعلى
        val deg = n * HALF
        drawLine(
            (if (major) accent else Color.White).copy(alpha = fade * if (major) 1f else 0.45f),
            point(deg, R_ARC), point(deg, R_ARC - if (major) 12f else 6f),
            if (major) 2.4f else 1f, StrokeCap.Round
        )
        if (major) {
            val p = point(deg, R_ARC - 27f)
            val near = abs(v - value) < 10f
            paint.textSize = if (near) 16f else 13f
            paint.color = (if (near) Color.White else Color(0xFFB9C2CC)).copy(alpha = fade).toArgb()
            drawContext.canvas.nativeCanvas.drawText(if (!left && v > 0) "+$v" else "$v", p.x, p.y + 5f, paint)
        }
    }
    drawLine(accent, point(0f, R_ARC + 6f), point(0f, R_ARC - 18f), 4f, StrokeCap.Round)
}

/** 0–180 km/h: ترقيم كل 20 مع 9 شخطات فرعية، وطاقة من -99 إلى +150 kW بتقسيم كل 25. */
@Composable
fun HorizonArcGauges(speedKmh: Float, powerKw: Float, isOverSpeed: Boolean, accent: Color) {
    val speed by animateFloatAsState(speedKmh.coerceIn(0f, 180f), tween(220), label = "speed")
    val power by animateFloatAsState(powerKw.coerceIn(-99f, 150f), tween(220), label = "power")
    val context = LocalContext.current
    val paint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = ResourcesCompat.getFont(context, R.font.outfit_regular)
        }
    }
    val speedMajors = (0..180 step 20).toList()
    val powerMajors = listOf(-99) + (-75..150 step 25).toList()
    Canvas(Modifier.fillMaxSize()) {
        scale(1.dp.toPx(), Offset.Zero) {
            arcGauge(true, speed, (0..180 step 2).toList(), speedMajors, 100f, if (isOverSpeed) AlertRed else accent, paint)
            arcGauge(false, power, powerMajors + (-95..145 step 5).filter { it % 25 != 0 }, powerMajors, 110f,
                if (power < 0) Color(0xFF34D399) else accent, paint)
        }
    }
}
