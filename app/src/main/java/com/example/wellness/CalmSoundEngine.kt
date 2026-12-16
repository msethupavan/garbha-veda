package com.example.wellness

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.CalmSoundCue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes calming natural soundscapes and soft Indian pentatonic raga chimes
 * completely offline via AudioTrack so mothers experience gentle acoustic serenity
 * instead of harsh system notifications.
 *
 * Thread-safe and race-free: stopping immediately pauses, flushes, and stops the active
 * AudioTrack so sound halts instantaneously even if the synthesizer loop is mid-write.
 */
class CalmSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val lock = Any()

    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null
    @Volatile
    private var ambientSessionId: Long = 0L

    private var chimeJob: Job? = null
    private var chimeTrack: AudioTrack? = null
    @Volatile
    private var chimeSessionId: Long = 0L

    private val _activeAmbientSound = MutableStateFlow<CalmSoundCue?>(null)
    val activeAmbientSound: StateFlow<CalmSoundCue?> = _activeAmbientSound.asStateFlow()

    private val sampleRate = 22050

    fun isPlaying(cue: CalmSoundCue): Boolean = _activeAmbientSound.value == cue

    fun activeSound(): CalmSoundCue? = _activeAmbientSound.value

    fun startAmbient(cue: CalmSoundCue, enabled: Boolean = true) {
        if (!enabled) {
            stopAmbient()
            return
        }
        val mySessionId: Long
        synchronized(lock) {
            stopAmbientLocked()
            ambientSessionId += 1L
            mySessionId = ambientSessionId
            _activeAmbientSound.value = cue
        }

        val job = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                synchronized(lock) {
                    if (ambientSessionId == mySessionId) {
                        _activeAmbientSound.value = null
                    }
                }
                return@launch
            }

            // Register track only if this session is still active; otherwise discard immediately
            val stillCurrent = synchronized(lock) {
                if (ambientSessionId == mySessionId && isActive) {
                    ambientTrack = track
                    true
                } else {
                    false
                }
            }
            if (!stillCurrent) {
                safeReleaseTrack(track)
                return@launch
            }

            try {
                track.play()
                val buffer = ShortArray(1024)
                var sampleIndex = 0L
                var lp1 = 0.0
                var lp2 = 0.0
                val rng = Random(42)

                while (isActive && ambientSessionId == mySessionId) {
                    for (i in buffer.indices) {
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        val rawSample = when (cue) {
                            CalmSoundCue.RAIN -> {
                                val white = rng.nextDouble(-1.0, 1.0)
                                lp1 = lp1 * 0.92 + white * 0.08
                                lp2 = lp2 * 0.72 + lp1 * 0.28
                                val swell = 0.75 + 0.25 * sin(2.0 * PI * 0.09 * t)
                                lp2 * 1.9 * swell
                            }
                            CalmSoundCue.RIVER -> {
                                val white = rng.nextDouble(-1.0, 1.0)
                                lp1 = lp1 * 0.965 + white * 0.035
                                lp2 = lp2 * 0.88 + lp1 * 0.12
                                val wave = 0.65 + 0.35 * sin(2.0 * PI * 0.16 * t) * sin(2.0 * PI * 0.07 * t)
                                lp2 * 2.6 * wave
                            }
                            CalmSoundCue.CHIMES -> {
                                val drone = (
                                    0.18 * sin(2.0 * PI * 130.81 * t) +
                                        0.11 * sin(2.0 * PI * 196.00 * t) +
                                        0.08 * sin(2.0 * PI * 261.63 * t)
                                    ) * (0.8 + 0.2 * sin(2.0 * PI * 0.22 * t))
                                val cycle = t % 4.5
                                val chimeFreq = when (((t / 4.5).toInt()) % 5) {
                                    0 -> 523.25 // Sa
                                    1 -> 587.33 // Re
                                    2 -> 659.25 // Ga
                                    3 -> 783.99 // Pa
                                    else -> 880.00 // Dha (Raag Bhupali)
                                }
                                val env = exp(-cycle * 1.9)
                                val chime = 0.16 * env * sin(2.0 * PI * chimeFreq * cycle)
                                drone + chime
                            }
                            CalmSoundCue.BREEZE -> {
                                val white = rng.nextDouble(-1.0, 1.0)
                                lp1 = lp1 * 0.982 + white * 0.018
                                lp2 = lp2 * 0.95 + lp1 * 0.05
                                val gust = 0.55 + 0.45 * sin(2.0 * PI * 0.11 * t)
                                val fluteWhisper = 0.045 * sin(2.0 * PI * 329.63 * t) * (0.5 + 0.5 * sin(2.0 * PI * 0.14 * t))
                                lp2 * 3.1 * gust + fluteWhisper
                            }
                        }
                        val clamped = rawSample.coerceIn(-0.45, 0.45)
                        buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                        sampleIndex++
                    }
                    if (!isActive || ambientSessionId != mySessionId) break
                    val written = track.write(buffer, 0, buffer.size)
                    if (written < 0) break
                }
            } catch (_: Exception) {
                // Safe teardown on stop / cancellation
            } finally {
                synchronized(lock) {
                    if (ambientTrack === track) {
                        ambientTrack = null
                    }
                    if (ambientSessionId == mySessionId) {
                        _activeAmbientSound.value = null
                    }
                }
                safeReleaseTrack(track)
            }
        }

        synchronized(lock) {
            if (ambientSessionId == mySessionId) {
                ambientJob = job
            } else {
                job.cancel()
            }
        }
    }

    fun stopAmbient() {
        synchronized(lock) {
            stopAmbientLocked()
        }
    }

    private fun stopAmbientLocked() {
        ambientSessionId += 1L
        _activeAmbientSound.value = null
        ambientJob?.cancel()
        ambientJob = null
        val track = ambientTrack
        ambientTrack = null
        // Pause & flush immediately unblocks any pending track.write() and halts audio instantly
        if (track != null) {
            safeStopTrack(track)
        }
    }

    /**
     * Plays a single soothing Raag Bhupali pentatonic bell note for games, kick logs, or calm reminders.
     */
    fun playRagaNote(noteIndex: Int, enabled: Boolean = true) {
        if (!enabled) return
        val frequencies = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33, 659.25)
        val freq = frequencies[noteIndex.mod(frequencies.size)]

        val myChimeId: Long
        synchronized(lock) {
            stopRagaNoteLocked()
            chimeSessionId += 1L
            myChimeId = chimeSessionId
        }

        val job = scope.launch {
            val durationSamples = (sampleRate * 0.75).toInt()
            val pcm = ShortArray(durationSamples)
            for (i in 0 until durationSamples) {
                val t = i.toDouble() / sampleRate.toDouble()
                val attack = (t / 0.018).coerceAtMost(1.0)
                val decay = exp(-t * 4.2)
                val sample = attack * decay * (
                    0.32 * sin(2.0 * PI * freq * t) +
                        0.12 * sin(2.0 * PI * freq * 2.0 * t)
                    )
                pcm[i] = (sample.coerceIn(-0.6, 0.6) * Short.MAX_VALUE).toInt().toShort()
            }
            if (!isActive || chimeSessionId != myChimeId) return@launch

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            val stillCurrent = synchronized(lock) {
                if (chimeSessionId == myChimeId && isActive) {
                    chimeTrack = track
                    true
                } else {
                    false
                }
            }
            if (!stillCurrent) {
                safeReleaseTrack(track)
                return@launch
            }

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                delay(780)
            } catch (_: Exception) {
            } finally {
                synchronized(lock) {
                    if (chimeTrack === track) {
                        chimeTrack = null
                    }
                }
                safeReleaseTrack(track)
            }
        }

        synchronized(lock) {
            if (chimeSessionId == myChimeId) {
                chimeJob = job
            } else {
                job.cancel()
            }
        }
    }

    fun stopRagaNote() {
        synchronized(lock) {
            stopRagaNoteLocked()
        }
    }

    private fun stopRagaNoteLocked() {
        chimeSessionId += 1L
        chimeJob?.cancel()
        chimeJob = null
        val track = chimeTrack
        chimeTrack = null
        if (track != null) {
            safeStopTrack(track)
        }
    }

    fun stopAll() {
        synchronized(lock) {
            stopAmbientLocked()
            stopRagaNoteLocked()
        }
    }

    fun release() {
        stopAll()
        scope.cancel()
    }

    private fun safeStopTrack(track: AudioTrack) {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
            }
        } catch (_: Exception) {
        }
        try {
            track.flush()
        } catch (_: Exception) {
        }
        try {
            track.stop()
        } catch (_: Exception) {
        }
    }

    private fun safeReleaseTrack(track: AudioTrack) {
        safeStopTrack(track)
        try {
            track.release()
        } catch (_: Exception) {
        }
    }
}
