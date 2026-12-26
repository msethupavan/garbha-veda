package com.example.wellness

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.Equalizer
import android.util.Log
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.GarbhaMantra
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class MantraPlayerStatus {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED,
    ERROR
}

data class MantraPlaybackState(
    val status: MantraPlayerStatus = MantraPlayerStatus.IDLE,
    val activeMantraId: String? = null,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val currentRepetition: Int = 0,
    val targetRepetitions: Int = 1, // 0 = continuous loop
    val cachedMantraIds: Set<String> = emptySet(),
    val errorMessage: String? = null
)

/**
 * Plays human Sanskrit recitations fetched from Wikimedia Commons and the Internet Archive
 * (openly licensed Ogg or MP3 audio) with automatic on-device caching so repeat chants
 * and subsequent sessions work offline without delay. A chant with [GarbhaMantra.bundledAudio] comes
 * with the app instead.
 *
 * Uses a monotonic [playbackToken] so tapping Stop or Pause immediately aborts
 * in-flight downloads, pending MediaPlayer.prepareAsync callbacks, and between-chant delays.
 */
class MantraAudioPlayer(
    context: Context,
    private val onAllRepetitionsComplete: () -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, "vedic_mantra_audio").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var softener: Equalizer? = null
    private var fadeInJob: Job? = null
    private var loadJob: Job? = null
    private var progressJob: Job? = null
    private var pauseBetweenCyclesJob: Job? = null
    private var currentMantra: GarbhaMantra? = null
    private var currentFile: File? = null
    private var pausedBetweenCyclesNextRep: Int? = null

    @Volatile
    private var playbackToken: Long = 0L

    @Volatile
    private var activeConnection: HttpURLConnection? = null

    private val _state = MutableStateFlow(
        MantraPlaybackState(cachedMantraIds = scanCachedMantraIds())
    )
    val state: StateFlow<MantraPlaybackState> = _state.asStateFlow()

    fun setTargetRepetitions(target: Int) {
        _state.update { it.copy(targetRepetitions = target) }
    }

    fun isActivelyPlayingOrLoading(): Boolean {
        val st = _state.value.status
        return st == MantraPlayerStatus.PLAYING || st == MantraPlayerStatus.LOADING
    }

    fun playMantra(mantra: GarbhaMantra, targetRepetitions: Int) {
        stopInternal(resetError = true)
        val myToken = ++playbackToken
        currentMantra = mantra
        pausedBetweenCyclesNextRep = null
        _state.update {
            it.copy(
                status = MantraPlayerStatus.LOADING,
                activeMantraId = mantra.id,
                currentPositionMs = 0,
                durationMs = 0,
                currentRepetition = 1,
                targetRepetitions = targetRepetitions,
                errorMessage = null
            )
        }

        loadJob = scope.launch {
            val file = withContext(Dispatchers.IO) {
                resolveOrDownloadAudio(mantra, myToken)
            }
            if (!isActive || playbackToken != myToken || currentMantra?.id != mantra.id) {
                return@launch
            }

            if (file == null || !file.exists() || file.length() < 1024L) {
                _state.update {
                    it.copy(
                        status = MantraPlayerStatus.ERROR,
                        errorMessage = "Could not load this recitation. Please check internet connection and tap Play to retry."
                    )
                }
                return@launch
            }

            currentFile = file
            _state.update { it.copy(cachedMantraIds = scanCachedMantraIds()) }
            startMediaPlayerFromFile(file, repetitionNumber = 1, token = myToken)
        }
    }

    fun pause() {
        if (_state.value.status != MantraPlayerStatus.PLAYING) return
        // If paused during the gap between repetitions, cancel the pending cycle timer cleanly
        if (pauseBetweenCyclesJob?.isActive == true) {
            pauseBetweenCyclesJob?.cancel()
            pauseBetweenCyclesJob = null
            pausedBetweenCyclesNextRep = _state.value.currentRepetition + 1
            stopProgressPolling()
            _state.update { it.copy(status = MantraPlayerStatus.PAUSED) }
            return
        }
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
            }
            stopProgressPolling()
            _state.update { it.copy(status = MantraPlayerStatus.PAUSED) }
        } catch (e: Exception) {
            Log.w(TAG, "Pause failed: ${e.message}")
            stop()
        }
    }

    fun resume() {
        if (_state.value.status != MantraPlayerStatus.PAUSED) return
        val pendingNextRep = pausedBetweenCyclesNextRep
        val cached = currentFile
        if (pendingNextRep != null && cached != null && cached.exists()) {
            pausedBetweenCyclesNextRep = null
            val myToken = playbackToken
            startMediaPlayerFromFile(cached, repetitionNumber = pendingNextRep, token = myToken)
            return
        }
        val mp = mediaPlayer ?: return
        try {
            mp.start()
            _state.update { it.copy(status = MantraPlayerStatus.PLAYING) }
            startProgressPolling()
        } catch (e: Exception) {
            Log.w(TAG, "Resume failed: ${e.message}")
            stop()
        }
    }

    fun togglePauseResume() {
        when (_state.value.status) {
            MantraPlayerStatus.PLAYING -> pause()
            MantraPlayerStatus.PAUSED -> resume()
            else -> Unit
        }
    }

    fun stop() {
        stopInternal(resetError = true)
        _state.update {
            it.copy(
                status = MantraPlayerStatus.IDLE,
                currentPositionMs = 0,
                currentRepetition = 0,
                errorMessage = null
            )
        }
    }

    fun release() {
        stopInternal(resetError = true)
        scope.cancel()
    }

    private fun startMediaPlayerFromFile(file: File, repetitionNumber: Int, token: Long) {
        if (token != playbackToken) return
        releasePlayerOnly()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                FileInputStream(file).use { fis ->
                    setDataSource(fis.fd)
                }
                setOnPreparedListener { prepared ->
                    // Guard against Stop/new Play arriving while prepareAsync was in flight
                    if (token != playbackToken || mediaPlayer !== prepared) {
                        try {
                            prepared.stop()
                        } catch (_: Exception) {
                        }
                        try {
                            prepared.release()
                        } catch (_: Exception) {
                        }
                        return@setOnPreparedListener
                    }
                    val dur = prepared.duration.coerceAtLeast(0)
                    _state.update {
                        it.copy(
                            status = MantraPlayerStatus.PLAYING,
                            currentPositionMs = 0,
                            durationMs = dur,
                            currentRepetition = repetitionNumber,
                            errorMessage = null
                        )
                    }
                    startGently(prepared)
                    startProgressPolling()
                }
                setOnCompletionListener { completed ->
                    if (token != playbackToken || mediaPlayer !== completed) return@setOnCompletionListener
                    stopProgressPolling()
                    val snap = _state.value
                    val target = snap.targetRepetitions
                    val shouldContinue = (target == 0) || (snap.currentRepetition < target)
                    if (shouldContinue && currentFile != null) {
                        val nextRep = snap.currentRepetition + 1
                        val pauseDelayMs = BREATH_BETWEEN_REPETITIONS_MS
                        pauseBetweenCyclesJob?.cancel()
                        pauseBetweenCyclesJob = scope.launch {
                            delay(pauseDelayMs)
                            val cached = currentFile
                            if (isActive && token == playbackToken && _state.value.status == MantraPlayerStatus.PLAYING && cached != null && cached.exists()) {
                                startMediaPlayerFromFile(cached, repetitionNumber = nextRep, token = token)
                            }
                        }
                    } else {
                        releasePlayerOnly()
                        _state.update {
                            it.copy(
                                status = MantraPlayerStatus.IDLE,
                                currentPositionMs = 0,
                                currentRepetition = 0
                            )
                        }
                        onAllRepetitionsComplete()
                    }
                }
                setOnErrorListener { errored, what, extra ->
                    if (token != playbackToken || mediaPlayer !== errored) return@setOnErrorListener true
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                    stopProgressPolling()
                    try {
                        if (file.exists()) file.delete()
                    } catch (_: Exception) {
                    }
                    releasePlayerOnly()
                    _state.update {
                        it.copy(
                            status = MantraPlayerStatus.ERROR,
                            cachedMantraIds = scanCachedMantraIds(),
                            errorMessage = "Audio playback interrupted. Tap Play to reload this Sanskrit recitation."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer", e)
            releasePlayerOnly()
            _state.update {
                it.copy(
                    status = MantraPlayerStatus.ERROR,
                    errorMessage = "Unable to start recitation playback on this device."
                )
            }
        }
    }

    /** Slightly slower, with sharp high tones eased and a fade-in, so a chant never starts abruptly. */
    private fun startGently(player: MediaPlayer) {
        player.setVolume(0f, 0f)
        softener = softenHighTones(player.audioSessionId)
        player.start()
        try {
            player.playbackParams = PlaybackParams().setSpeed(GENTLE_SPEED).setPitch(1f)
        } catch (e: Exception) {
            Log.w(TAG, "Gentle speed not supported: ${e.message}")
        }
        val fullVolume = currentMantra?.playbackVolume ?: 1f
        fadeInJob = scope.launch {
            for (step in 1..FADE_IN_STEPS) {
                if (mediaPlayer !== player) return@launch
                val level = fullVolume * step / FADE_IN_STEPS
                try {
                    player.setVolume(level, level)
                } catch (_: Exception) {
                    return@launch
                }
                delay(FADE_IN_MS / FADE_IN_STEPS)
            }
        }
    }

    /** Not every phone offers an equalizer; the chant still plays without it. */
    private fun softenHighTones(audioSessionId: Int): Equalizer? {
        var equalizer: Equalizer? = null
        return try {
            equalizer = Equalizer(0, audioSessionId)
            val lowest = equalizer.bandLevelRange[0].toInt()
            for (band in 0 until equalizer.numberOfBands) {
                val centerHz = equalizer.getCenterFreq(band.toShort()) / 1000
                val cutMillibels = when {
                    centerHz >= 8000 -> -900
                    centerHz >= 3000 -> -450
                    else -> 0
                }
                equalizer.setBandLevel(band.toShort(), cutMillibels.coerceAtLeast(lowest).toShort())
            }
            equalizer.enabled = true
            equalizer
        } catch (e: Exception) {
            Log.w(TAG, "Equalizer unavailable: ${e.message}")
            equalizer?.release()
            null
        }
    }

    private fun startProgressPolling() {
        stopProgressPolling()
        val myToken = playbackToken
        progressJob = scope.launch {
            while (isActive && myToken == playbackToken) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            val pos = mp.currentPosition.coerceAtLeast(0)
                            val dur = mp.duration.coerceAtLeast(0)
                            _state.update {
                                it.copy(currentPositionMs = pos, durationMs = dur)
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun stopInternal(resetError: Boolean) {
        playbackToken += 1L
        pausedBetweenCyclesNextRep = null
        loadJob?.cancel()
        loadJob = null
        try {
            activeConnection?.disconnect()
        } catch (_: Exception) {
        }
        activeConnection = null
        pauseBetweenCyclesJob?.cancel()
        pauseBetweenCyclesJob = null
        stopProgressPolling()
        releasePlayerOnly()
        if (resetError) {
            _state.update { it.copy(errorMessage = null) }
        }
    }

    private fun releasePlayerOnly() {
        fadeInJob?.cancel()
        fadeInJob = null
        try {
            softener?.release()
        } catch (_: Exception) {
        }
        softener = null
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                if (mp.isPlaying) {
                    mp.stop()
                }
            } catch (_: Exception) {
            }
            try {
                mp.reset()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun cacheFileFor(mantraId: String): File = File(cacheDir, "$mantraId.ogg")

    private fun scanCachedMantraIds(): Set<String> {
        val bundled: List<String> = GarbhaContentCatalog.mantras.filter { it.bundledAudio != null }.map { it.id }
        val files: Array<File> = cacheDir.listFiles() ?: emptyArray()
        val downloaded: List<String> = files
            .filter { it.isFile && it.name.endsWith(".ogg") && it.length() > 1024L }
            .map { it.name.removeSuffix(".ogg") }
        return (bundled + downloaded).toSet()
    }

    private fun resolveOrDownloadAudio(mantra: GarbhaMantra, token: Long): File? {
        mantra.bundledAudio?.let { return copyBundledAudio(it) }
        val targetFile = cacheFileFor(mantra.id)
        if (targetFile.exists() && targetFile.length() > 1024L) {
            return targetFile
        }
        for (url in mantra.audioUrls) {
            if (token != playbackToken) return null
            val downloaded = downloadWithRedirects(url, targetFile, token)
            if (downloaded != null) return downloaded
        }
        return null
    }

    /** Copied afresh each time, under its own name, so an older download of the same chant is never played. */
    private fun copyBundledAudio(assetPath: String): File? {
        val copy = File(cacheDir, "bundled_${assetPath.substringAfterLast('/')}")
        return try {
            appContext.assets.open(assetPath).use { input ->
                FileOutputStream(copy).use { output -> input.copyTo(output) }
            }
            copy
        } catch (e: Exception) {
            Log.w(TAG, "Could not read $assetPath: ${e.message}")
            null
        }
    }

    private fun downloadWithRedirects(startUrl: String, destFile: File, token: Long): File? {
        val tempFile = File(cacheDir, "${destFile.name}.tmp")
        var currentUrl = startUrl
        var redirects = 0
        while (redirects <= MAX_REDIRECTS && token == playbackToken) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", WIKIMEDIA_USER_AGENT)
                    setRequestProperty("Accept", "audio/ogg, audio/*, */*;q=0.8")
                }
                activeConnection = conn
                val code = conn.responseCode
                if (token != playbackToken) return null

                if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == HttpURLConnection.HTTP_SEE_OTHER ||
                    code == 307 || code == 308
                ) {
                    val location = conn.getHeaderField("Location") ?: return null
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }

                if (code !in 200..299) {
                    Log.w(TAG, "HTTP $code downloading $currentUrl")
                    return null
                }

                val contentType = conn.contentType.orEmpty().lowercase()
                if (contentType.contains("text/html")) {
                    Log.w(TAG, "Unexpected HTML response from $currentUrl")
                    return null
                }

                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (token == playbackToken) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }

                if (token != playbackToken) {
                    if (tempFile.exists()) tempFile.delete()
                    return null
                }

                if (tempFile.length() < 1024L) {
                    tempFile.delete()
                    return null
                }
                if (destFile.exists()) destFile.delete()
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }
                return destFile
            } catch (e: Exception) {
                Log.w(TAG, "Download error for $currentUrl: ${e.message}")
                try {
                    if (tempFile.exists()) tempFile.delete()
                } catch (_: Exception) {
                }
                return null
            } finally {
                if (activeConnection === conn) {
                    activeConnection = null
                }
                conn?.disconnect()
            }
        }
        return null
    }

    companion object {
        private const val TAG = "MantraAudioPlayer"
        private const val MAX_REDIRECTS = 6
        private const val GENTLE_SPEED = 0.92f
        private const val BREATH_BETWEEN_REPETITIONS_MS = 3000L
        private const val FADE_IN_MS = 400L
        private const val FADE_IN_STEPS = 10
        private const val WIKIMEDIA_USER_AGENT =
            "GarbhaVedaAndroid/3.0 (https://commons.wikimedia.org/wiki/Category:Mantra_Manjusha; pregnancy-sanctuary-app)"
    }
}
