package com.example.ui.screens

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CalmSoundCue
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.GarbhaMantra
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.configureTtsLanguage
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.NightTempleBg
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

private val REPEAT_OPTIONS = listOf(3 to "3x", 5 to "5x", 11 to "11x", 0 to "Loop")

@Composable
fun MantrasAudioScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var ttsReady by remember { mutableStateOf(false) }
    var activeMantra by remember { mutableStateOf<GarbhaMantra?>(null) }
    var isChanting by remember { mutableStateOf(false) }
    var repeatTarget by remember { mutableIntStateOf(5) } // 0 = continuous loop
    var currentChantCount by remember { mutableIntStateOf(0) }
    var backgroundDroneEnabled by remember { mutableStateOf(true) }
    var activeStandaloneCue by remember { mutableStateOf<CalmSoundCue?>(soundEngine.activeSound()) }
    var expandedMantraId by remember { mutableStateOf<String?>(GarbhaContentCatalog.mantras.firstOrNull()?.id) }
    var showEyesClosedOverlay by remember { mutableStateOf(false) }

    // Mutable refs read safely from UtteranceProgressListener background callback
    val stateHolder = remember {
        object {
            var chanting = false
            var mantra: GarbhaMantra? = null
            var target = 5
            var count = 0
            var tts: TextToSpeech? = null
            var startedDrone = false
        }
    }

    fun stopAllChanting(stopDroneToo: Boolean = true) {
        stateHolder.chanting = false
        isChanting = false
        currentChantCount = 0
        try {
            stateHolder.tts?.stop()
        } catch (_: Exception) {
        }
        if (stopDroneToo && stateHolder.startedDrone) {
            soundEngine.stopAmbient()
            stateHolder.startedDrone = false
            activeStandaloneCue = null
        }
    }

    fun speakNextCycle() {
        val m = stateHolder.mantra ?: return
        if (!stateHolder.chanting) return
        val nextNum = stateHolder.count + 1
        stateHolder.count = nextNum
        currentChantCount = nextNum
        val uttId = "mantra_${m.id}_$nextNum"
        try {
            stateHolder.tts?.speak(m.spokenChant, TextToSpeech.QUEUE_FLUSH, null, uttId)
        } catch (_: Exception) {
            stopAllChanting()
        }
    }

    fun startChantingMantra(mantra: GarbhaMantra) {
        if (!ttsReady) return
        stopAllChanting(stopDroneToo = false)
        activeMantra = mantra
        expandedMantraId = mantra.id
        stateHolder.mantra = mantra
        stateHolder.target = repeatTarget
        stateHolder.count = 0
        stateHolder.chanting = true
        isChanting = true
        haptics.breathWave(profile.warmHapticsEnabled)
        if (backgroundDroneEnabled && profile.calmSoundEnabled) {
            soundEngine.startAmbient(mantra.pairedSound, true)
            stateHolder.startedDrone = true
            activeStandaloneCue = mantra.pairedSound
        }
        speakNextCycle()
    }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureTtsLanguage(engine, appLanguage)
                engine?.setSpeechRate(0.68f)
                engine?.setPitch(0.92f)
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { stopAllChanting() }
                    }
                    override fun onDone(utteranceId: String?) {
                        mainHandler.postDelayed({
                            if (!stateHolder.chanting) return@postDelayed
                            val target = stateHolder.target
                            if (target == 0 || stateHolder.count < target) {
                                speakNextCycle()
                            } else {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                stopAllChanting(stopDroneToo = true)
                            }
                        }, 1100L)
                    }
                })
                ttsReady = true
            }
        }
        stateHolder.tts = engine
        engine
    }

    LaunchedEffect(appLanguage, ttsReady) {
        if (ttsReady) {
            configureTtsLanguage(tts, appLanguage)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stateHolder.chanting = false
            mainHandler.removeCallbacksAndMessages(null)
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Exception) {
            }
            if (stateHolder.startedDrone) {
                soundEngine.stopAmbient()
                stateHolder.startedDrone = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Mantra Player Hero Card
            item {
                val featured = activeMantra ?: GarbhaContentCatalog.mantras.first()
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isChanting) Icons.Filled.GraphicEq else Icons.Filled.SelfImprovement,
                                        contentDescription = "Mantra audio player",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isChanting) strings.chantingNow else strings.garbhaMantras,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = featured.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (isChanting) {
                                            val countLabel = if (repeatTarget == 0) "Chant $currentChantCount • Loop" else "Chant $currentChantCount of $repeatTarget"
                                            "$countLabel • Rest your eyes"
                                        } else {
                                            "Slow calm chanting for Maa & ${journey.babyNickname}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    if (isChanting) {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        stopAllChanting()
                                    } else {
                                        startChantingMantra(featured)
                                    }
                                },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mantra_hero_play_button")
                            ) {
                                Icon(
                                    imageVector = if (isChanting) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = if (isChanting) "Stop chanting" else "Start chanting"
                                )
                            }
                        }

                        // Repeat Count Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Chants:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            REPEAT_OPTIONS.forEach { (countVal, label) ->
                                FilterChip(
                                    selected = repeatTarget == countVal,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        repeatTarget = countVal
                                        stateHolder.target = countVal
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("mantra_repeat_$label")
                                )
                            }
                        }

                        // Background Tanpura/Nature Drone Toggle + Eyes-Closed Dim Mode Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tanpura & Nature Drone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Switch(
                                checked = backgroundDroneEnabled,
                                onCheckedChange = { enabled ->
                                    backgroundDroneEnabled = enabled
                                    if (!enabled && stateHolder.startedDrone) {
                                        soundEngine.stopAmbient()
                                        stateHolder.startedDrone = false
                                        activeStandaloneCue = null
                                    } else if (enabled && isChanting && profile.calmSoundEnabled) {
                                        val cue = (activeMantra ?: featured).pairedSound
                                        soundEngine.startAmbient(cue, true)
                                        stateHolder.startedDrone = true
                                        activeStandaloneCue = cue
                                    }
                                },
                                modifier = Modifier.testTag("mantra_drone_switch")
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                haptics.breathWave(profile.warmHapticsEnabled)
                                if (!isChanting && ttsReady) {
                                    startChantingMantra(featured)
                                }
                                showEyesClosedOverlay = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mantra_eyes_closed_button")
                        ) {
                            Icon(Icons.Filled.Bedtime, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.listenEyesClosedDimMode)
                        }
                    }
                }
            }

            // Pure Soothing Audio Strip (No Voice — Offline Tanpura, Rain, River, Breeze)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(strings.pureAmbientAudio, style = MaterialTheme.typography.titleSmall)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CalmSoundCue.entries.forEach { cue ->
                                val playing = activeStandaloneCue == cue
                                FilterChip(
                                    selected = playing,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        if (playing) {
                                            soundEngine.stopAmbient()
                                            stateHolder.startedDrone = false
                                            activeStandaloneCue = null
                                        } else {
                                            soundEngine.startAmbient(cue, profile.calmSoundEnabled)
                                            stateHolder.startedDrone = true
                                            activeStandaloneCue = if (profile.calmSoundEnabled) cue else null
                                        }
                                    },
                                    label = { Text(cue.label) },
                                    modifier = Modifier.testTag("ambient_audio_chip_${cue.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Sacred Mantras List
            items(GarbhaContentCatalog.mantras, key = { it.id }) { mantra ->
                val isThisActive = isChanting && activeMantra?.id == mantra.id
                val isExpanded = expandedMantraId == mantra.id
                MantraCard(
                    mantra = mantra,
                    isPlaying = isThisActive,
                    isExpanded = isExpanded,
                    ttsReady = ttsReady,
                    onToggleExpand = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        expandedMantraId = if (isExpanded) null else mantra.id
                    },
                    onTogglePlay = {
                        if (isThisActive) {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            stopAllChanting()
                        } else {
                            startChantingMantra(mantra)
                        }
                    }
                )
            }
        }
    }

    if (showEyesClosedOverlay) {
        val current = activeMantra ?: GarbhaContentCatalog.mantras.first()
        EyesClosedMantraDialog(
            mantra = current,
            isChanting = isChanting,
            currentChantCount = currentChantCount,
            repeatTarget = repeatTarget,
            onTogglePlay = {
                if (isChanting) {
                    stopAllChanting()
                } else {
                    startChantingMantra(current)
                }
            },
            onDismiss = {
                showEyesClosedOverlay = false
            }
        )
    }
}

@Composable
private fun MantraCard(
    mantra: GarbhaMantra,
    isPlaying: Boolean,
    isExpanded: Boolean,
    ttsReady: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePlay: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("mantra_card_${mantra.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onTogglePlay,
                    enabled = ttsReady,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("play_mantra_${mantra.id}")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Stop ${mantra.title}" else "Play ${mantra.title}"
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = mantra.intentionTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = mantra.bestTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = mantra.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Hide verse" else "Show verse",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mantra.sanskritVerse,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = "Meaning: ${mantra.englishMeaning}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Garbha Sanskar: ${mantra.garbhaBenefit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EyesClosedMantraDialog(
    mantra: GarbhaMantra,
    isChanting: Boolean,
    currentChantCount: Int,
    repeatTarget: Int,
    onTogglePlay: () -> Unit,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mantra_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E0907),
                            NightTempleBg,
                            Color(0xFF0C0806)
                        )
                    )
                )
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Text(
                    text = "EYES-CLOSED MANTRA SANCTUARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldenDiya.copy(alpha = 0.75f)
                )

                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.minDimension / 2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    GoldenDiya.copy(alpha = 0.28f * pulse),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxRadius * pulse
                            ),
                            radius = maxRadius * pulse,
                            center = center
                        )
                        drawCircle(
                            color = GoldenDiya.copy(alpha = 0.18f),
                            radius = maxRadius * 0.45f * pulse,
                            center = center
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isChanting) {
                                if (repeatTarget == 0) "Chant $currentChantCount" else "$currentChantCount / $repeatTarget"
                            } else {
                                "Paused"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFFF4E2)
                        )
                        Text(
                            text = mantra.pairedSound.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE6C9A6)
                        )
                    }
                }

                Text(
                    text = mantra.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFFFF4E2),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Close your eyes, place a gentle hand on your belly, and breathe slowly with the sound.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD5BEAA),
                    textAlign = TextAlign.Center
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onTogglePlay,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldenDiya,
                            contentColor = Color(0xFF23150B)
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("dim_mantra_toggle_button")
                    ) {
                        Icon(if (isChanting) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isChanting) "Stop Chanting" else "Resume Chanting")
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("dim_mantra_exit_button")
                    ) {
                        Text("Return", color = Color(0xFFF3DEC7))
                    }
                }
            }
        }
    }
}
