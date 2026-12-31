package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BreathMotion
import com.example.data.model.BreathPhaseSpec
import com.example.data.model.DailyHealthLog
import com.example.data.model.NostrilFocus
import com.example.data.model.PranayamaCatalog
import com.example.data.model.PranayamaPractice
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.ui.FitText
import com.example.ui.theme.CalmWaterTeal
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.LotusPink
import com.example.ui.theme.NightTempleBg
import com.example.ui.theme.SageSecondary
import com.example.ui.theme.TerracottaPrimary
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

private enum class PranayamaSessionStatus {
    READY,
    RUNNING,
    PAUSED,
    COMPLETED
}

private const val FRAME_TICK_MS = 50L

@Composable
fun PranayamaScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    todayLog: DailyHealthLog?,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onStopOtherAudio: () -> Unit = {},
    onLogCalmMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val currentWeek = remember(journey.dueDateEpochDay) { journey.currentPregnancyWeek() }
    val currentTrimester = remember(journey, currentWeek) { journey.trimester(currentWeek) }
    val recommendedPractice = remember(currentTrimester) {
        PranayamaCatalog.recommendedForTrimester(currentTrimester)
    }

    var selectedPractice by remember { mutableStateOf(recommendedPractice) }
    var selectedDurationMin by remember { mutableIntStateOf(recommendedPractice.recommendedMinutes) }
    var status by remember { mutableStateOf(PranayamaSessionStatus.READY) }

    // Precision visual timer state
    val totalSessionMs = remember(selectedDurationMin) { selectedDurationMin * 60_000L }
    var elapsedSessionMs by remember { mutableLongStateOf(0L) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    var phaseElapsedMs by remember { mutableLongStateOf(0L) }
    var completedCycles by remember { mutableIntStateOf(0) }
    var lastCompletedMinutes by remember { mutableIntStateOf(0) }

    // Companion sensory toggles
    var phaseChimesEnabled by remember { mutableStateOf(profile.calmSoundEnabled) }
    var ambientDroneEnabled by remember { mutableStateOf(false) }
    var startedAmbientHere by remember { mutableStateOf(false) }
    var breathHapticsEnabled by remember { mutableStateOf(profile.warmHapticsEnabled) }
    var showEyesClosedOverlay by remember { mutableStateOf(false) }
    var expandedGuideId by remember { mutableStateOf<String?>(null) }

    val activeAmbientSound by soundEngine.activeAmbientSound.collectAsStateWithLifecycle()

    val currentPhase: BreathPhaseSpec = selectedPractice.phases
        .getOrElse(phaseIndex) { selectedPractice.phases.first() }
    val phaseDurationMs = (currentPhase.durationSec * 1000L).coerceAtLeast(1000L)
    val phaseFraction = (phaseElapsedMs.toFloat() / phaseDurationMs.toFloat()).coerceIn(0f, 1f)
    val sessionFraction = (elapsedSessionMs.toFloat() / totalSessionMs.toFloat()).coerceIn(0f, 1f)
    val remainingSessionSec = ceil(((totalSessionMs - elapsedSessionMs).coerceAtLeast(0L)) / 1000.0).toInt()
    val phaseRemainingSec = ceil(((phaseDurationMs - phaseElapsedMs).coerceAtLeast(0L)) / 1000.0)
        .toInt()
        .coerceAtLeast(1)

    // Smooth sinusoidal easing for organic breath expansion
    val easedPhase = ((1.0 - cos(phaseFraction * PI)) / 2.0).toFloat()
    val visualScale = when (status) {
        PranayamaSessionStatus.READY, PranayamaSessionStatus.COMPLETED -> 0.68f
        else -> when (currentPhase.motion) {
            BreathMotion.INHALE -> 0.50f + 0.50f * easedPhase
            BreathMotion.SOFT_PAUSE -> 1.0f
            BreathMotion.EXHALE, BreathMotion.HUMMING_EXHALE -> 1.0f - 0.50f * easedPhase
        }
    }

    fun triggerPhaseCue(phase: BreathPhaseSpec) {
        if (breathHapticsEnabled && profile.warmHapticsEnabled) {
            when (phase.motion) {
                BreathMotion.INHALE -> haptics.breathWave(true)
                BreathMotion.SOFT_PAUSE -> haptics.softBlossomTap(true)
                BreathMotion.EXHALE, BreathMotion.HUMMING_EXHALE -> haptics.softBlossomTap(true)
            }
        }
        if (phaseChimesEnabled && profile.calmSoundEnabled) {
            soundEngine.playRagaNote(phase.chimeNoteIndex, true)
        }
    }

    fun stopLocalAmbientIfStarted() {
        if (startedAmbientHere) {
            soundEngine.stopAmbient()
            startedAmbientHere = false
        }
    }

    fun resetSessionState() {
        status = PranayamaSessionStatus.READY
        elapsedSessionMs = 0L
        phaseIndex = 0
        phaseElapsedMs = 0L
        completedCycles = 0
        soundEngine.stopRagaNote()
        stopLocalAmbientIfStarted()
    }

    fun startOrResumeSession() {
        val isFreshStart = status == PranayamaSessionStatus.READY || status == PranayamaSessionStatus.COMPLETED
        onStopOtherAudio()
        if (isFreshStart) {
            elapsedSessionMs = 0L
            phaseIndex = 0
            phaseElapsedMs = 0L
            completedCycles = 0
        }
        if (ambientDroneEnabled && profile.calmSoundEnabled) {
            soundEngine.startAmbient(selectedPractice.pairedSound, true)
            startedAmbientHere = true
        }
        status = PranayamaSessionStatus.RUNNING
        if (isFreshStart) {
            triggerPhaseCue(selectedPractice.phases.first())
        }
    }

    fun pauseSession() {
        status = PranayamaSessionStatus.PAUSED
        soundEngine.stopRagaNote()
        stopLocalAmbientIfStarted()
    }

    // Cleanup all Pranayama audio immediately if mother switches tabs or exits screen
    DisposableEffect(Unit) {
        onDispose {
            soundEngine.stopRagaNote()
            if (startedAmbientHere) {
                soundEngine.stopAmbient()
                startedAmbientHere = false
            }
        }
    }

    // High-precision calming breath & session timer loop
    LaunchedEffect(status, selectedPractice.id, selectedDurationMin) {
        if (status != PranayamaSessionStatus.RUNNING) return@LaunchedEffect

        var lastFrameMs = System.currentTimeMillis()
        while (status == PranayamaSessionStatus.RUNNING) {
            delay(FRAME_TICK_MS)
            val now = System.currentTimeMillis()
            val dt = (now - lastFrameMs).coerceIn(10L, 250L)
            lastFrameMs = now

            elapsedSessionMs += dt
            phaseElapsedMs += dt

            if (elapsedSessionMs >= totalSessionMs) {
                elapsedSessionMs = totalSessionMs
                val loggedMins = selectedDurationMin.coerceAtLeast(1)
                lastCompletedMinutes = loggedMins
                status = PranayamaSessionStatus.COMPLETED
                showEyesClosedOverlay = false
                soundEngine.stopRagaNote()
                stopLocalAmbientIfStarted()
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                if (phaseChimesEnabled && profile.calmSoundEnabled) {
                    soundEngine.playRagaNote(6, true)
                }
                onLogCalmMinutes(loggedMins)
                break
            }

            val activePhase = selectedPractice.phases.getOrElse(phaseIndex) { selectedPractice.phases.first() }
            val activeDurationMs = (activePhase.durationSec * 1000L).coerceAtLeast(1000L)
            if (phaseElapsedMs >= activeDurationMs) {
                phaseElapsedMs -= activeDurationMs
                val nextIndex = (phaseIndex + 1) % selectedPractice.phases.size
                if (nextIndex == 0) {
                    completedCycles++
                }
                phaseIndex = nextIndex
                triggerPhaseCue(selectedPractice.phases[nextIndex])
            }
        }
    }

    val todayCalmMins = (todayLog?.screenFreeMinutes ?: 0L).toInt()
    val goalCalmMins = profile.dailyScreenFreeGoalMins.toInt().coerceAtLeast(15)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.pranayamaTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "$todayCalmMins/$goalCalmMins ${ext.minShort}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.pranayamaSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Completion Celebration Card
            item {
                AnimatedVisibility(
                    visible = status == PranayamaSessionStatus.COMPLETED,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    PranayamaCompletionCard(
                        practice = selectedPractice,
                        completedMinutes = lastCompletedMinutes,
                        completedCycles = completedCycles.coerceAtLeast(1),
                        onPracticeAgain = {
                            haptics.breathWave(profile.warmHapticsEnabled)
                            startOrResumeSession()
                        },
                        onResetReady = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            resetSessionState()
                        }
                    )
                }
            }

            // Hero Calming Visual Timer Studio Card
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Active practice title & rhythm pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedPractice.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedPractice.sanskritName} • ${selectedPractice.rhythmBadge}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = formatMmSs(remainingSessionSec),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.testTag("pranayama_session_countdown")
                                    )
                                }
                            }
                        }

                        // Alternate-Nostril Visual Indicator for Anulom Vilom
                        if (selectedPractice.phases.any { it.nostril != NostrilFocus.BOTH }) {
                            NostrilGuidanceRow(
                                activeNostril = if (status == PranayamaSessionStatus.RUNNING || status == PranayamaSessionStatus.PAUSED) {
                                    currentPhase.nostril
                                } else {
                                    NostrilFocus.BOTH
                                },
                                motion = currentPhase.motion
                            )
                        }

                        // Calming Lotus Visual Breath & Session Timer Canvas
                        PranayamaLotusVisualTimer(
                            breathScale = visualScale,
                            phaseFraction = if (status == PranayamaSessionStatus.RUNNING || status == PranayamaSessionStatus.PAUSED) {
                                phaseFraction
                            } else {
                                0f
                            },
                            sessionFraction = sessionFraction,
                            phaseMotion = currentPhase.motion,
                            phaseLabel = when (status) {
                                PranayamaSessionStatus.READY -> strings.readyToBreathe
                                PranayamaSessionStatus.PAUSED -> ext.pauseAudio
                                PranayamaSessionStatus.COMPLETED -> strings.pranayamaComplete
                                PranayamaSessionStatus.RUNNING -> localizedPhaseLabel(currentPhase, strings)
                            },
                            phaseCountdownText = when (status) {
                                PranayamaSessionStatus.RUNNING, PranayamaSessionStatus.PAUSED -> "$phaseRemainingSec"
                                PranayamaSessionStatus.COMPLETED -> "✓"
                                PranayamaSessionStatus.READY -> "$selectedDurationMin ${ext.minShort}"
                            },
                            cycleSubLabel = when (status) {
                                PranayamaSessionStatus.READY -> "Tap Start when seated comfortably"
                                PranayamaSessionStatus.COMPLETED -> "${completedCycles.coerceAtLeast(1)} mindful cycles complete"
                                else -> "Cycle ${completedCycles + 1} • ${formatMmSs(remainingSessionSec)} left"
                            },
                            isDarkOverlay = MaterialTheme.colorScheme.background.luminance() < 0.5f,
                            modifier = Modifier
                                .size(256.dp)
                                .testTag("pranayama_visual_timer")
                        )

                        // Soft Guidance Cue Strip
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when (status) {
                                    PranayamaSessionStatus.READY -> selectedPractice.postureTip
                                    PranayamaSessionStatus.COMPLETED -> selectedPractice.closingAffirmation
                                    else -> currentPhase.gentleCue
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        // Visual Phase Sequence Dots
                        PhaseSequencePillRow(
                            phases = selectedPractice.phases,
                            activePhaseIndex = if (status == PranayamaSessionStatus.RUNNING || status == PranayamaSessionStatus.PAUSED) {
                                phaseIndex
                            } else {
                                -1
                            }
                        )

                        // Duration Selector Chips (only editable before starting or after completion)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            PranayamaCatalog.durationOptionsMinutes.forEach { mins ->
                                FilterChip(
                                    selected = selectedDurationMin == mins,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        selectedDurationMin = mins
                                        if (status != PranayamaSessionStatus.READY) {
                                            resetSessionState()
                                        }
                                    },
                                    label = { Text("$mins ${ext.minShort}") },
                                    modifier = Modifier.testTag("pranayama_duration_$mins")
                                )
                            }
                        }

                        // Primary Start / Pause + Stop Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    when (status) {
                                        PranayamaSessionStatus.RUNNING -> pauseSession()
                                        else -> startOrResumeSession()
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("pranayama_start_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (status == PranayamaSessionStatus.RUNNING) {
                                        Icons.Filled.Pause
                                    } else {
                                        Icons.Filled.PlayArrow
                                    },
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (status) {
                                        PranayamaSessionStatus.RUNNING -> ext.pauseAudio
                                        PranayamaSessionStatus.PAUSED -> ext.resumeAudio
                                        PranayamaSessionStatus.COMPLETED -> ext.beginPractice
                                        PranayamaSessionStatus.READY -> ext.beginPractice
                                    }
                                )
                            }

                            if (status == PranayamaSessionStatus.RUNNING || status == PranayamaSessionStatus.PAUSED) {
                                OutlinedButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        resetSessionState()
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("pranayama_stop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stop,
                                        contentDescription = "Stop breathing session"
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(ext.stopSession)
                                }
                            }
                        }

                        // Eyes-Closed Dim Candlelight Sanctuary Button
                        FilledTonalButton(
                            onClick = {
                                haptics.breathWave(profile.warmHapticsEnabled)
                                if (status != PranayamaSessionStatus.RUNNING) {
                                    startOrResumeSession()
                                }
                                showEyesClosedOverlay = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pranayama_dim_mode_button")
                        ) {
                            Icon(Icons.Filled.Bedtime, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dim Candlelight Mode (Low Glare)")
                        }
                    }
                }
            }

            // Gentle Sensory Companions Card (Phase Chimes, Ambient Nature Sound, Haptic Breath Pulse)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Sensory Breath Guides",
                            style = MaterialTheme.typography.titleMedium
                        )

                        SensoryToggleRow(
                            icon = Icons.Filled.MusicNote,
                            title = "Soft Phase Chime Cues",
                            subtitle = "Gentle pitch tones mark inhale & exhale",
                            checked = phaseChimesEnabled && profile.calmSoundEnabled,
                            onCheckedChange = { enabled ->
                                phaseChimesEnabled = enabled
                                if (!enabled) {
                                    soundEngine.stopRagaNote()
                                } else if (profile.calmSoundEnabled) {
                                    soundEngine.playRagaNote(2, true)
                                }
                            },
                            testTag = "pranayama_chimes_toggle"
                        )

                        SensoryToggleRow(
                            icon = Icons.Filled.VolumeUp,
                            title = "${ext.soundCueLabel}: ${selectedPractice.pairedSound.localizedLabel(ext)}",
                            subtitle = if (activeAmbientSound != null) "Playing gentle background soundscape" else "Soft offline nature backdrop during session",
                            checked = ambientDroneEnabled && profile.calmSoundEnabled,
                            onCheckedChange = { enabled ->
                                ambientDroneEnabled = enabled
                                if (!enabled) {
                                    soundEngine.stopAmbient()
                                    startedAmbientHere = false
                                } else if (status == PranayamaSessionStatus.RUNNING && profile.calmSoundEnabled) {
                                    soundEngine.startAmbient(selectedPractice.pairedSound, true)
                                    startedAmbientHere = true
                                }
                            },
                            testTag = "pranayama_ambient_toggle"
                        )

                        SensoryToggleRow(
                            icon = Icons.Filled.Vibration,
                            title = "Eyes-Closed Breath Haptics",
                            subtitle = "Soft pulse on each phase shift so eyes can rest",
                            checked = breathHapticsEnabled && profile.warmHapticsEnabled,
                            onCheckedChange = { enabled ->
                                breathHapticsEnabled = enabled
                                if (enabled && profile.warmHapticsEnabled) {
                                    haptics.breathWave(true)
                                }
                            },
                            testTag = "pranayama_haptics_toggle"
                        )
                    }
                }
            }

            // Choose Pranayama Practice Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Pregnancy-Safe Pranayama Practices",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Tailored for Trimester $currentTrimester • Gentle rhythmic breathing with zero forceful breath-holding",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Practice Selection Cards
            items(PranayamaCatalog.practices, key = { it.id }) { practice ->
                val isSelected = selectedPractice.id == practice.id
                val isRecommended = recommendedPractice.id == practice.id
                val isExpanded = expandedGuideId == practice.id

                PranayamaPracticeCard(
                    practice = practice,
                    isSelected = isSelected,
                    isRecommended = isRecommended,
                    isExpanded = isExpanded,
                    trimester = currentTrimester,
                    onSelect = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        if (selectedPractice.id != practice.id) {
                            resetSessionState()
                            selectedPractice = practice
                            selectedDurationMin = practice.recommendedMinutes
                        }
                    },
                    onToggleExpand = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        expandedGuideId = if (isExpanded) null else practice.id
                    }
                )
            }

            // Gentle Prenatal Safety Note
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Gentle Prenatal Breathing Reminder",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Sit comfortably supported on a cushion or left side. Never force or hold your breath (no Kumbhaka, Kapalabhati, or rapid breathing). Return to natural breathing immediately if you feel lightheaded, and follow your doctor's guidance for your pregnancy.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showEyesClosedOverlay) {
        PranayamaDimCandlelightDialog(
            practice = selectedPractice,
            status = status,
            breathScale = visualScale,
            phaseFraction = phaseFraction,
            sessionFraction = sessionFraction,
            currentPhase = currentPhase,
            phaseLabel = if (status == PranayamaSessionStatus.PAUSED) {
                ext.pauseAudio
            } else {
                localizedPhaseLabel(currentPhase, strings)
            },
            phaseRemainingSec = phaseRemainingSec,
            remainingSessionSec = remainingSessionSec,
            completedCycles = completedCycles,
            onTogglePauseResume = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                if (status == PranayamaSessionStatus.RUNNING) {
                    pauseSession()
                } else {
                    startOrResumeSession()
                }
            },
            onStopAndExit = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                showEyesClosedOverlay = false
                resetSessionState()
            }
        )
    }
}

// The widest text that stays inside the circle at its smallest size (256.dp timer)
private const val CIRCLE_RADIUS_FRACTION = 0.46f
private val CIRCLE_TEXT_WIDTH = 86.dp

@Composable
private fun PranayamaLotusVisualTimer(
    breathScale: Float,
    phaseFraction: Float,
    sessionFraction: Float,
    phaseMotion: BreathMotion,
    phaseLabel: String,
    phaseCountdownText: String,
    cycleSubLabel: String,
    isDarkOverlay: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = if (isDarkOverlay) GoldenDiya else MaterialTheme.colorScheme.primary
    val secondaryColor = if (isDarkOverlay) Color(0xFF9EC7A4) else SageSecondary
    val accentPetalColor = when (phaseMotion) {
        BreathMotion.INHALE -> if (isDarkOverlay) Color(0xFF9EC7A4) else CalmWaterTeal
        BreathMotion.SOFT_PAUSE -> GoldenDiya
        BreathMotion.HUMMING_EXHALE -> LotusPink
        BreathMotion.EXHALE -> if (isDarkOverlay) Color(0xFFEFA582) else TerracottaPrimary
    }
    val trackBgColor = if (isDarkOverlay) {
        Color(0xFFFFFFFF).copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val labelTextColor = if (isDarkOverlay) Color(0xFFF5ECE3) else MaterialTheme.colorScheme.onSurface
    val subTextColor = if (isDarkOverlay) Color(0xFFC9B9AB) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f

                // 1. Outer Session Progress Ring
                val outerInset = 8.dp.toPx()
                val outerArcSize = Size(size.width - outerInset * 2f, size.height - outerInset * 2f)
                drawArc(
                    color = trackBgColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(outerInset, outerInset),
                    size = outerArcSize,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
                if (sessionFraction > 0.002f) {
                    drawArc(
                        color = secondaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * sessionFraction.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(outerInset, outerInset),
                        size = outerArcSize,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // 2. Inner Breath-Phase Sweeping Timer Ring
                val phaseInset = 22.dp.toPx()
                val phaseArcSize = Size(size.width - phaseInset * 2f, size.height - phaseInset * 2f)
                drawArc(
                    color = trackBgColor.copy(alpha = 0.55f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(phaseInset, phaseInset),
                    size = phaseArcSize,
                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                )
                if (phaseFraction > 0.002f) {
                    val sweep = 360f * phaseFraction.coerceIn(0f, 1f)
                    drawArc(
                        color = accentPetalColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(phaseInset, phaseInset),
                        size = phaseArcSize,
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Glowing tip bead tracking breath progress
                    val angleRad = ((-90f + sweep) * PI / 180.0)
                    val ringRadius = (size.minDimension - phaseInset * 2f) / 2f
                    val beadCenter = Offset(
                        x = center.x + (cos(angleRad) * ringRadius).toFloat(),
                        y = center.y + (sin(angleRad) * ringRadius).toFloat()
                    )
                    drawCircle(
                        color = accentPetalColor.copy(alpha = 0.35f),
                        radius = 9.dp.toPx(),
                        center = beadCenter
                    )
                    drawCircle(
                        color = accentPetalColor,
                        radius = 4.5.dp.toPx(),
                        center = beadCenter
                    )
                }

                // 3. Soft Breathing Aura Glow
                val lotusMaxRadius = maxRadius - 36.dp.toPx()
                val scaledRadius = lotusMaxRadius * breathScale.coerceIn(0.42f, 1.04f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentPetalColor.copy(alpha = if (isDarkOverlay) 0.30f else 0.24f),
                            GoldenDiya.copy(alpha = if (isDarkOverlay) 0.14f else 0.12f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = scaledRadius * 1.18f
                    ),
                    radius = scaledRadius * 1.18f,
                    center = center
                )

                // 4. Bhramari Gentle Humming Resonance Ripples
                if (phaseMotion == BreathMotion.HUMMING_EXHALE && phaseFraction > 0f) {
                    val wave1 = (phaseFraction * 2f) % 1f
                    val wave2 = ((phaseFraction * 2f) + 0.5f) % 1f
                    listOf(wave1, wave2).forEach { w ->
                        drawCircle(
                            color = LotusPink.copy(alpha = (1f - w) * 0.45f),
                            radius = scaledRadius * (0.75f + w * 0.48f),
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // 5. 12-Petal Sacred Lotus Bloom Geometry
                val petalCount = 12
                val petalLength = scaledRadius * 0.94f
                val petalWidth = scaledRadius * 0.34f
                for (i in 0 until petalCount) {
                    val degrees = i * (360f / petalCount) + (breathScale * 14f)
                    rotate(degrees = degrees, pivot = center) {
                        val petalPath = Path().apply {
                            moveTo(center.x, center.y)
                            cubicTo(
                                center.x - petalWidth, center.y - petalLength * 0.45f,
                                center.x - petalWidth * 0.55f, center.y - petalLength * 0.92f,
                                center.x, center.y - petalLength
                            )
                            cubicTo(
                                center.x + petalWidth * 0.55f, center.y - petalLength * 0.92f,
                                center.x + petalWidth, center.y - petalLength * 0.45f,
                                center.x, center.y
                            )
                            close()
                        }
                        val fillColor = if (i % 2 == 0) {
                            accentPetalColor.copy(alpha = if (isDarkOverlay) 0.24f else 0.18f)
                        } else {
                            GoldenDiya.copy(alpha = if (isDarkOverlay) 0.20f else 0.16f)
                        }
                        drawPath(path = petalPath, color = fillColor)
                        drawPath(
                            path = petalPath,
                            color = accentPetalColor.copy(alpha = if (isDarkOverlay) 0.35f else 0.28f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }

                // 6. Serene Core Medallion
                drawCircle(
                    color = if (isDarkOverlay) Color(0xFF211812).copy(alpha = 0.88f) else Color(0xFFFFFBF5).copy(alpha = 0.92f),
                    radius = maxRadius * CIRCLE_RADIUS_FRACTION,
                    center = center
                )
                drawCircle(
                    color = primaryColor.copy(alpha = 0.32f),
                    radius = maxRadius * CIRCLE_RADIUS_FRACTION,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // The circle can't grow, so very large system text is held back inside it
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.1f))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    FitText(
                        text = phaseCountdownText,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 30.sp,
                            lineHeight = 34.sp
                        ),
                        color = accentPetalColor,
                        maxWidth = CIRCLE_TEXT_WIDTH
                    )
                    FitText(
                        text = phaseLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = labelTextColor,
                        maxWidth = CIRCLE_TEXT_WIDTH,
                        maxLines = 2
                    )
                }
            }
        }
        Text(
            text = cycleSubLabel,
            style = MaterialTheme.typography.bodySmall,
            color = subTextColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NostrilGuidanceRow(
    activeNostril: NostrilFocus,
    motion: BreathMotion
) {
    val leftActive = activeNostril == NostrilFocus.LEFT
    val rightActive = activeNostril == NostrilFocus.RIGHT
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NostrilPill(
            title = "Left Nostril\n(Ida)",
            active = leftActive,
            actionHint = if (leftActive) {
                if (motion == BreathMotion.INHALE) "Inhale ↑" else "Exhale ↓"
            } else {
                "Softly Rest"
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        NostrilPill(
            title = "Right Nostril\n(Pingala)",
            active = rightActive,
            actionHint = if (rightActive) {
                if (motion == BreathMotion.INHALE) "Inhale ↑" else "Exhale ↓"
            } else {
                "Softly Rest"
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun NostrilPill(
    title: String,
    active: Boolean,
    actionHint: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = modifier.then(
            if (active) {
                Modifier.border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                )
            } else {
                Modifier
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = actionHint,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun PhaseSequencePillRow(
    phases: List<BreathPhaseSpec>,
    activePhaseIndex: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        phases.forEachIndexed { idx, phase ->
            val isActive = idx == activePhaseIndex
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                }
            ) {
                Text(
                    text = "${phase.label} ${phase.durationSec}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActive) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun SensoryToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PranayamaCompletionCard(
    practice: PranayamaPractice,
    completedMinutes: Int,
    completedCycles: Int,
    onPracticeAgain: () -> Unit,
    onResetReady: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pranayama_completion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Pranayama complete",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = "Pranayama Session Complete",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Text(
                text = "+$completedMinutes calm min added to today's sanctuary • $completedCycles mindful breath cycles with ${practice.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "“${practice.closingAffirmation}”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPracticeAgain,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pranayama_practice_again_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(ext.beginPractice)
                }
                OutlinedButton(
                    onClick = onResetReady,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(ext.done)
                }
            }
        }
    }
}

@Composable
private fun PranayamaPracticeCard(
    practice: PranayamaPractice,
    isSelected: Boolean,
    isRecommended: Boolean,
    isExpanded: Boolean,
    trimester: Int,
    onSelect: () -> Unit,
    onToggleExpand: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(24.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onSelect)
            .testTag("pranayama_practice_${practice.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (practice.id == "bhramari") Icons.Filled.Spa else Icons.Filled.Air,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = practice.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isRecommended) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "T$trimester Pick",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${practice.sanskritName} • ${practice.rhythmBadge} • ${practice.recommendedMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleExpand)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Hide guide" else "Show breathing guide",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "${practice.subtitle} — ${practice.bestFor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "How to Sit & Breathe",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = practice.postureTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = practice.trimesterGuidance,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    practice.benefits.forEach { benefit ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = benefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PranayamaDimCandlelightDialog(
    practice: PranayamaPractice,
    status: PranayamaSessionStatus,
    breathScale: Float,
    phaseFraction: Float,
    sessionFraction: Float,
    currentPhase: BreathPhaseSpec,
    phaseLabel: String,
    phaseRemainingSec: Int,
    remainingSessionSec: Int,
    completedCycles: Int,
    onTogglePauseResume: () -> Unit,
    onStopAndExit: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    Dialog(
        onDismissRequest = onStopAndExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E0A07), NightTempleBg, Color(0xFF120C08))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = practice.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFF5ECE3)
                )
                Text(
                    text = "${practice.sanskritName} • ${formatMmSs(remainingSessionSec)} remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldenDiya.copy(alpha = 0.9f)
                )

                PranayamaLotusVisualTimer(
                    breathScale = breathScale,
                    phaseFraction = phaseFraction,
                    sessionFraction = sessionFraction,
                    phaseMotion = currentPhase.motion,
                    phaseLabel = phaseLabel,
                    phaseCountdownText = "$phaseRemainingSec",
                    cycleSubLabel = "Breath cycle ${completedCycles + 1}",
                    isDarkOverlay = true,
                    modifier = Modifier.size(280.dp)
                )

                Text(
                    text = currentPhase.gentleCue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD8C9B8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = onTogglePauseResume,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("pranayama_dim_pause_resume")
                    ) {
                        Icon(
                            imageVector = if (status == PranayamaSessionStatus.RUNNING) {
                                Icons.Filled.Pause
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (status == PranayamaSessionStatus.RUNNING) ext.pauseAudio else ext.resumeAudio)
                    }

                    Button(
                        onClick = onStopAndExit,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4C2B1A),
                            contentColor = Color(0xFFF5ECE3)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("pranayama_dim_stop_exit")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ext.endSession)
                    }
                }
            }
        }
    }
}

private fun localizedPhaseLabel(
    phase: BreathPhaseSpec,
    strings: com.example.i18n.AppStrings
): String = when {
    phase.nostril != NostrilFocus.BOTH -> phase.label
    phase.motion == BreathMotion.INHALE -> strings.phaseInhale
    phase.motion == BreathMotion.SOFT_PAUSE -> strings.phaseSoftPause
    phase.motion == BreathMotion.HUMMING_EXHALE -> phase.label
    else -> strings.phaseExhale
}

private fun formatMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format("%02d:%02d", mins, secs)
}
