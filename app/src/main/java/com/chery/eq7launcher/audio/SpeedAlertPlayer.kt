package com.chery.eq7launcher.audio

import android.media.AudioManager
import android.media.ToneGenerator

class SpeedAlertPlayer {
    private var toneGenerator: ToneGenerator? = null
    private var lastBeepMs: Long = 0L

    fun playAlertIfDue(enabled: Boolean, isOverSpeed: Boolean) {
        if (!enabled || !isOverSpeed) return
        val now = System.currentTimeMillis()
        if (now - lastBeepMs < 1800L) return
        lastBeepMs = now
        try {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 75)
            }
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
        } catch (_: Exception) {
            // Safe fallback on head units without alarm stream
        }
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
