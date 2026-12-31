package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CalmSoundCue
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.GarbhaMantra
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.localizedLabel
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.NightTempleBg
import com.example.wellness.CalmSoundEngine
import com.example.wellness.MantraAudioPlayer
import com.example.wellness.MantraPlayerStatus
import com.example.wellness.WarmHapticEngine

private val REPEAT_OPTIONS = listOf(1 to "1x", 3 to "3x", 5 to "5x", 11 to "11x", 0 to "Loop")

@Composable
fun MantrasAudioScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    mantraPlayer: MantraAudioPlayer,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current

    var selectedMantra by remember { mutableStateOf(GarbhaContentCatalog.mantras.first()) }
    var repeatTarget by remember {
        mutableIntStateOf(if (GarbhaContentCatalog.mantras.first().isShortMantra) 3 else 1)
    } // 0 = continuous loop
    var backgroundDroneEnabled by remember { mutableStateOf(false) }
    var expandedMantraId by remember { mutableStateOf<String?>(GarbhaContentCatalog.mantras.firstOrNull()?.id) }
    var showEyesClosedOverlay by remember { mutableStateOf(false) }

    val playbackState by mantraPlayer.state.collectAsStateWithLifecycle()
    val activeAmbientSound by soundEngine.activeAmbientSound.collectAsStateWithLifecycle()

    fun stopAllPlayback(stopDroneToo: Boolean = true) {
        mantraPlayer.stop()
        if (stopDroneToo) {
            soundEngine.stopAmbient()
        }
    }

    fun startRecitation(mantra: GarbhaMantra, overrideTarget: Int? = null) {
        val effectiveTarget = overrideTarget ?: if (!mantra.isShortMantra && repeatTarget > 3) {
            1
        } else {
            repeatTarget
        }
        repeatTarget = effectiveTarget
        selectedMantra = mantra
        expandedMantraId = mantra.id
        haptics.breathWave(profile.warmHapticsEnabled)
        if (backgroundDroneEnabled && profile.calmSoundEnabled) {
            soundEngine.startAmbient(mantra.pairedSound, true, CalmSoundEngine.BEHIND_CHANT_VOLUME)
        }
        mantraPlayer.playMantra(mantra, effectiveTarget)
    }

    fun pauseOrResumeRecitation(mantra: GarbhaMantra) {
        when (playbackState.status) {
            MantraPlayerStatus.PLAYING -> {
                mantraPlayer.pause()
                if (backgroundDroneEnabled) {
                    soundEngine.stopAmbient()
                }
            }
            MantraPlayerStatus.PAUSED -> {
                mantraPlayer.resume()
                if (backgroundDroneEnabled && profile.calmSoundEnabled) {
                    soundEngine.startAmbient(mantra.pairedSound, true, CalmSoundEngine.BEHIND_CHANT_VOLUME)
                }
            }
            else -> Unit
        }
    }

    val activeMantra = remember(playbackState.activeMantraId, selectedMantra) {
        GarbhaContentCatalog.mantras.firstOrNull { it.id == playbackState.activeMantraId } ?: selectedMantra
    }
    val isLoading = playbackState.status == MantraPlayerStatus.LOADING
    val isPlaying = playbackState.status == MantraPlayerStatus.PLAYING
    val isPaused = playbackState.status == MantraPlayerStatus.PAUSED
    val isActiveSession = isPlaying || isPaused || isLoading

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Vedic Recitation Hero Player Card
            item {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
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
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.5.dp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.SelfImprovement,
                                            contentDescription = "Vedic mantra player",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = when (playbackState.status) {
                                                MantraPlayerStatus.LOADING -> "Loading Vedic Audio..."
                                                MantraPlayerStatus.PLAYING -> strings.chantingNow
                                                MantraPlayerStatus.PAUSED -> ext.pauseAudio
                                                else -> strings.garbhaMantras
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = activeMantra.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (isPlaying || isPaused) {
                                            val repLabel = if (playbackState.targetRepetitions == 0) {
                                                "Chant ${playbackState.currentRepetition} • Loop"
                                            } else {
                                                "Chant ${playbackState.currentRepetition} of ${playbackState.targetRepetitions}"
                                            }
                                            "$repLabel • ${formatAudioMillis(playbackState.currentPositionMs)} / ${formatAudioMillis(playbackState.durationMs)}"
                                        } else {
                                            "${activeMantra.sourceLabel()} • ${activeMantra.durationLabel} • For ${LocalParentNames.current.motherInEnglish} & ${journey.babyNickname}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isPlaying || isPaused) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                                            pauseOrResumeRecitation(activeMantra)
                                        },
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("mantra_hero_pause_resume_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlaying) ext.pauseAudio else ext.resumeAudio
                                        )
                                    }
                                    FilledTonalIconButton(
                                        onClick = {
                                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                                            stopAllPlayback()
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("mantra_hero_stop_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Stop,
                                            contentDescription = ext.stopAudio
                                        )
                                    }
                                } else {
                                    FilledTonalIconButton(
                                        onClick = {
                                            if (isLoading) {
                                                stopAllPlayback()
                                            } else {
                                                startRecitation(activeMantra)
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
                                            imageVector = if (isLoading) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isLoading) ext.cancel else ext.playAudio
                                        )
                                    }
                                }
                            }
                        }

                        // Live Audio Progress Bar when playing or paused
                        if (isActiveSession && playbackState.durationMs > 0) {
                            val progress = (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat())
                                .coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            )
                        }

                        // Error Banner with Retry guidance if network unavailable on first fetch
                        playbackState.errorMessage?.let { err ->
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        // Repeat Count Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                                        mantraPlayer.setTargetRepetitions(countVal)
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("mantra_repeat_$label")
                                )
                            }
                        }

                        // Optional Soft Tanpura / Nature Drone Toggle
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
                                    text = "Soft Nature Drone Behind Chant",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Switch(
                                checked = backgroundDroneEnabled,
                                onCheckedChange = { enabled ->
                                    backgroundDroneEnabled = enabled
                                    if (!enabled) {
                                        soundEngine.stopAmbient()
                                    } else if (isPlaying && profile.calmSoundEnabled) {
                                        soundEngine.startAmbient(
                                            activeMantra.pairedSound, true, CalmSoundEngine.BEHIND_CHANT_VOLUME
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("mantra_drone_switch")
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                haptics.breathWave(profile.warmHapticsEnabled)
                                if (!isActiveSession) {
                                    startRecitation(activeMantra)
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
                                val playing = activeAmbientSound == cue
                                FilterChip(
                                    selected = playing,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        if (playing) {
                                            soundEngine.stopAmbient()
                                        } else {
                                            soundEngine.startAmbient(cue, profile.calmSoundEnabled)
                                        }
                                    },
                                    label = { Text(cue.localizedLabel(ext)) },
                                    modifier = Modifier.testTag("ambient_audio_chip_${cue.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Authentic Sanskrit Vedic Mantras List
            items(GarbhaContentCatalog.mantras, key = { it.id }) { mantra ->
                val isThisMantra = playbackState.activeMantraId == mantra.id
                val isThisPlaying = isThisMantra && isPlaying
                val isThisPaused = isThisMantra && isPaused
                val isThisLoading = isThisMantra && isLoading
                val isExpanded = expandedMantraId == mantra.id
                val isCached = playbackState.cachedMantraIds.contains(mantra.id)

                MantraCard(
                    mantra = mantra,
                    isPlaying = isThisPlaying,
                    isPaused = isThisPaused,
                    isLoading = isThisLoading,
                    isCachedOffline = isCached,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        expandedMantraId = if (isExpanded) null else mantra.id
                    },
                    onTogglePlay = {
                        when {
                            isThisPlaying || isThisPaused -> {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                pauseOrResumeRecitation(mantra)
                            }
                            isThisLoading -> {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                stopAllPlayback()
                            }
                            else -> {
                                val defaultReps = if (mantra.isShortMantra) repeatTarget.coerceAtLeast(1) else 1
                                startRecitation(mantra, overrideTarget = defaultReps)
                            }
                        }
                    },
                    onStop = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        stopAllPlayback()
                    }
                )
            }
        }
    }

    if (showEyesClosedOverlay) {
        EyesClosedMantraDialog(
            mantra = activeMantra,
            status = playbackState.status,
            currentChantCount = playbackState.currentRepetition,
            repeatTarget = playbackState.targetRepetitions,
            positionMs = playbackState.currentPositionMs,
            durationMs = playbackState.durationMs,
            onTogglePlay = {
                when (playbackState.status) {
                    MantraPlayerStatus.PLAYING, MantraPlayerStatus.PAUSED -> pauseOrResumeRecitation(activeMantra)
                    MantraPlayerStatus.LOADING -> stopAllPlayback()
                    else -> startRecitation(activeMantra)
                }
            },
            onStopAndDismiss = {
                stopAllPlayback()
                showEyesClosedOverlay = false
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
    isPaused: Boolean,
    isLoading: Boolean,
    isCachedOffline: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onStop: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val isActive = isPlaying || isPaused || isLoading
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("play_mantra_${mantra.id}")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "${ext.pauseAudio} ${mantra.title}" else "${ext.playAudio} ${mantra.title}"
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                            text = "${mantra.durationLabel} • ${mantra.bestTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = mantra.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mantra.sourceLabel(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isCachedOffline) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Saved offline",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                if (isActive) {
                    FilledTonalIconButton(
                        onClick = onStop,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("stop_mantra_${mantra.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "${ext.stopAudio} ${mantra.title}",
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = mantra.devanagariVerse,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mantra.sanskritVerse,
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                    Text(
                        text = mantra.reciterAttribution,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

private fun GarbhaMantra.sourceLabel(): String = if (isAiVoice) "$scriptureSource • AI voice" else scriptureSource

@Composable
private fun EyesClosedMantraDialog(
    mantra: GarbhaMantra,
    status: MantraPlayerStatus,
    currentChantCount: Int,
    repeatTarget: Int,
    positionMs: Int,
    durationMs: Int,
    onTogglePlay: () -> Unit,
    onStopAndDismiss: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val isPlaying = status == MantraPlayerStatus.PLAYING
    val isLoading = status == MantraPlayerStatus.LOADING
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
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Text(
                    text = "EYES-CLOSED VEDIC SANCTUARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldenDiya.copy(alpha = 0.75f)
                )

                Box(
                    modifier = Modifier.size(195.dp),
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
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = GoldenDiya,
                                modifier = Modifier.size(30.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = when (status) {
                                    MantraPlayerStatus.PLAYING -> {
                                        if (repeatTarget == 0) "Chant $currentChantCount" else "$currentChantCount / $repeatTarget"
                                    }
                                    MantraPlayerStatus.PAUSED -> "Paused"
                                    else -> "Ready"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFFF4E2)
                            )
                        }
                        Text(
                            text = if (durationMs > 0) {
                                "${formatAudioMillis(positionMs)} / ${formatAudioMillis(durationMs)}"
                            } else {
                                mantra.durationLabel
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE6C9A6)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = mantra.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFFFF4E2),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = mantra.devanagariVerse,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF3DEC7),
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Close your eyes, place a gentle hand on your belly, and breathe slowly with the Vedic recitation.",
                    style = MaterialTheme.typography.bodySmall,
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
                        Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying) ext.pauseAudio else ext.playAudio)
                    }
                    OutlinedButton(
                        onClick = onStopAndDismiss,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("dim_mantra_exit_button")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, tint = Color(0xFFF3DEC7))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ext.endSession, color = Color(0xFFF3DEC7))
                    }
                }
            }
        }
    }
}

private fun formatAudioMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}
