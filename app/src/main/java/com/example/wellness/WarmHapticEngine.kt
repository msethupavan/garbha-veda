package com.example.wellness

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Delivers soothing, low-intensity warm haptic pulses designed for prenatal relaxation
 * rather than harsh mechanical buzzes.
 */
class WarmHapticEngine(context: Context) {
    private val appContext = context.applicationContext

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /** Delicate warm blossom tap for gentle UI confirmations and game petals. */
    fun softBlossomTap(enabled: Boolean = true) {
        if (!enabled) return
        vibrateWaveform(
            timings = longArrayOf(0, 22),
            amplitudes = intArrayOf(0, 55)
        )
    }

    /** Gentle maternal-fetal lub-dub heartbeat rhythm for kick logging & bonding. */
    fun heartbeatWarmth(enabled: Boolean = true) {
        if (!enabled) return
        vibrateWaveform(
            timings = longArrayOf(0, 45, 110, 35),
            amplitudes = intArrayOf(0, 75, 0, 50)
        )
    }

    /** Slow rising and falling ocean/breath wave for pranayama relaxation. */
    fun breathWave(enabled: Boolean = true) {
        if (!enabled) return
        vibrateWaveform(
            timings = longArrayOf(0, 120, 120, 140, 140, 120),
            amplitudes = intArrayOf(0, 35, 60, 80, 55, 25)
        )
    }

    /** Joyful warm shimmer for milestones, trivia answers, and partner blessings. */
    fun lotusShimmer(enabled: Boolean = true) {
        if (!enabled) return
        vibrateWaveform(
            timings = longArrayOf(0, 30, 80, 40, 90, 30),
            amplitudes = intArrayOf(0, 45, 0, 70, 0, 40)
        )
    }

    private fun vibrateWaveform(timings: LongArray, amplitudes: IntArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (v.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }
                v.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(timings, -1)
            }
        } catch (_: Exception) {
            // Silently ignore if device denies or lacks haptic actuator
        }
    }
}
