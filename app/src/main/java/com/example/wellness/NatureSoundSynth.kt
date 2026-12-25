package com.example.wellness

import com.example.data.model.CalmSoundCue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Generates the rain, river and breeze soundscapes one sample at a time.
 *
 * Each is a soft pink-noise bed that drifts slowly and never repeats on a beat, with quiet natural
 * detail on top: drops, small bubbles, or a distant flute in Raag Bhupali.
 */
internal class NatureSoundSynth(
    private val cue: CalmSoundCue,
    private val sampleRate: Int,
    private val rng: Random = Random.Default
) {
    private class Tone(
        val freq: Double,
        val glide: Double,
        val level: Double,
        val attack: Double,
        val decay: Double
    ) {
        var age = 0.0
        var phase = 0.0
    }

    private val dt = 1.0 / sampleRate
    private var time = 0.0

    private var p0 = 0.0
    private var p1 = 0.0
    private var p2 = 0.0

    private var low1 = 0.0
    private var low2 = 0.0
    private var rumble = 0.0

    private var drift = 0.5
    private var driftTarget = 0.5
    private var nextDriftAt = 0.0

    private val tones = ArrayList<Tone>(MAX_TONES)
    private var nextNoteAt = 5.0
    private var noteIndex = 2

    private val echo = DoubleArray((sampleRate * 0.31).toInt())
    private var echoPos = 0

    fun next(): Double {
        updateDrift()
        val bed: Double
        val detail: Double
        when (cue) {
            CalmSoundCue.RAIN -> {
                bed = softNoise(cutoffHz = 1900.0) * (0.50 + 0.12 * drift)
                if (chance(perSecond = 7.0 + 5.0 * drift)) {
                    addTone(rng.nextDouble(480.0, 1250.0), -0.15, rng.nextDouble(0.008, 0.035), 0.004, 0.045)
                }
                detail = mixTones()
            }
            CalmSoundCue.RIVER -> {
                bed = softNoise(cutoffHz = 750.0 + 250.0 * drift) * (0.72 + 0.18 * drift)
                if (chance(perSecond = 9.0 + 6.0 * drift)) {
                    addTone(rng.nextDouble(260.0, 760.0), 0.9, rng.nextDouble(0.010, 0.034), 0.012, 0.075)
                }
                detail = mixTones()
            }
            else -> {
                bed = softNoise(cutoffHz = 260.0 + 420.0 * drift) * (0.55 + 0.55 * drift)
                if (time >= nextNoteAt) {
                    // Move by one step of the scale at most, so the phrase stays unhurried
                    noteIndex = (noteIndex + rng.nextInt(-1, 2)).coerceIn(0, FLUTE_NOTES.lastIndex)
                    addTone(FLUTE_NOTES[noteIndex], 0.0, 0.045, 0.9, 1.5)
                    nextNoteAt = time + rng.nextDouble(5.0, 9.0)
                }
                detail = mixTones(vibrato = 0.004, overtone = 0.12)
            }
        }
        // A short, quiet echo gives the detail some distance
        val spacious = detail + echo[echoPos] * 0.32
        echo[echoPos] = spacious
        echoPos = (echoPos + 1) % echo.size

        time += dt
        val fadeIn = min(1.0, time / FADE_IN_SECONDS)
        return tanh(bed + spacious) * fadeIn * fadeIn
    }

    private fun updateDrift() {
        if (time >= nextDriftAt) {
            driftTarget = rng.nextDouble()
            nextDriftAt = time + rng.nextDouble(4.0, 9.0)
        }
        drift += (driftTarget - drift) * dt / 3.5
    }

    /** Pink noise with the hiss above [cutoffHz] and the rumble below about 90 Hz taken out. */
    private fun softNoise(cutoffHz: Double): Double {
        val white = rng.nextDouble(-1.0, 1.0)
        p0 = 0.99765 * p0 + white * 0.0990460
        p1 = 0.96300 * p1 + white * 0.2965164
        p2 = 0.57000 * p2 + white * 1.0526913
        val pink = (p0 + p1 + p2 + white * 0.1848) * 0.16
        val k = 1.0 - exp(-2.0 * PI * cutoffHz * dt)
        low1 += (pink - low1) * k
        low2 += (low1 - low2) * k
        rumble += (low2 - rumble) * (2.0 * PI * 90.0 * dt)
        return low2 - rumble
    }

    private fun chance(perSecond: Double) = rng.nextDouble() < perSecond * dt

    private fun addTone(freq: Double, glide: Double, level: Double, attack: Double, decay: Double) {
        if (tones.size < MAX_TONES) tones += Tone(freq, glide, level, attack, decay)
    }

    private fun mixTones(vibrato: Double = 0.0, overtone: Double = 0.0): Double {
        var sum = 0.0
        var i = tones.size - 1
        while (i >= 0) {
            val tone = tones[i]
            val attack = min(1.0, tone.age / tone.attack)
            val shape = attack * attack * (3.0 - 2.0 * attack) *
                exp(-(tone.age - tone.attack).coerceAtLeast(0.0) / tone.decay)
            sum += tone.level * shape * (sin(tone.phase) + overtone * sin(2.0 * tone.phase))
            val wobble = 1.0 + vibrato * sin(2.0 * PI * 4.6 * tone.age) + tone.glide * tone.age
            tone.phase += 2.0 * PI * tone.freq * wobble * dt
            tone.age += dt
            if (tone.age > tone.attack + tone.decay * 7.0) tones.removeAt(i)
            i--
        }
        return sum
    }

    private companion object {
        const val MAX_TONES = 12
        const val FADE_IN_SECONDS = 3.0

        // Sa Re Ga Pa Dha Sa, kept low and warm
        val FLUTE_NOTES = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)
    }
}
