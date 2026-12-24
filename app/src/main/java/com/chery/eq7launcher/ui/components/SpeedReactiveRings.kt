package com.chery.eq7launcher.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.chery.eq7launcher.ui.theme.AlertAmber
import com.chery.eq7launcher.ui.theme.AlertRed

/** حلقات ضوئية تتسارع نبضاتها مع السرعة وتومض بلون التحذير عند تجاوز الحد. */
@Composable
fun SpeedReactiveRings(speedKmh: Float, isOverSpeed: Boolean, accent: Color, cx: Int, cy: Int, rx: Int, ry: Int) {
    val factor = (speedKmh / 180f).coerceIn(0f, 1f)
    val duration = if (isOverSpeed) 260 else (1400 - (factor / 0.1f).toInt() * 95).coerceAtLeast(450)

    // key: تغيير مدة النبض يعيد إنشاء الحركة (بخطوات 18 km/h لتجنب التقطيع)
    key(duration) {
        val pulse by rememberInfiniteTransition(label = "rings").animateFloat(
            0f, 1f, infiniteRepeatable(tween(duration, easing = LinearEasing), RepeatMode.Restart), label = "p"
        )
        Canvas(Modifier.fillMaxSize()) {
            val u = 1.dp.toPx()
            val color = if (!isOverSpeed) accent else if (pulse > 0.5f) AlertRed else AlertAmber
            for (i in 0..2) {
                val phase = (pulse + i / 3f) % 1f
                val s = 0.82f + phase * 0.38f
                val alpha = (1f - phase) * (0.35f + factor * 0.5f + if (isOverSpeed) 0.15f else 0f)
                for ((w, a) in listOf(9f to alpha * 0.25f, 2.2f to alpha)) {
                    drawOval(
                        color.copy(alpha = a.coerceIn(0f, 1f)),
                        Offset((cx - rx * s) * u, (cy - ry * s) * u),
                        Size(rx * 2 * s * u, ry * 2 * s * u),
                        style = Stroke(w * u)
                    )
                }
            }
        }
    }
}
