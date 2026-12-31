package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CalmSoundCue
import com.example.data.model.DailyHealthLog
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.CalmWaterTeal
import com.example.ui.theme.DeepIndigoSky
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.LotusPink
import com.example.ui.viewmodel.SanctuaryTimerState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class PlaySanctuaryMode { PRANAYAMA, EYES_REST, BABY_GAMES }
private enum class BondingGameType(val label: String) {
    LOTUS_BREATH("Lotus Breath"),
    MANDALA_RAGA("Mandala Raga"),
    DIYA_POND("Diya Pond")
}

@Composable
fun SanctuaryPlayScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    todayLog: DailyHealthLog?,
    timerState: SanctuaryTimerState,
    selectedMode: PlaySanctuaryMode,
    onSelectMode: (PlaySanctuaryMode) -> Unit,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onStopOtherAudio: () -> Unit = {},
    onSelectMinutes: (Int) -> Unit,
    onStartSanctuary: (Boolean) -> Unit,
    onStopSanctuary: () -> Unit,
    onToggleSound: (CalmSoundCue) -> Unit,
    onToggleBreathHaptics: (Boolean) -> Unit,
    onLogCalmMinutes: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedGame by remember { mutableStateOf(BondingGameType.LOTUS_BREATH) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = selectedMode == PlaySanctuaryMode.PRANAYAMA,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectMode(PlaySanctuaryMode.PRANAYAMA)
                },
                label = { Text(strings.pranayamaTab, maxLines = 1) },
                leadingIcon = { Icon(Icons.Filled.Air, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_pranayama")
            )
            FilterChip(
                selected = selectedMode == PlaySanctuaryMode.EYES_REST,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectMode(PlaySanctuaryMode.EYES_REST)
                },
                label = { Text(strings.eyesRestAndSounds, maxLines = 1) },
                leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_eyes_rest")
            )
            FilterChip(
                selected = selectedMode == PlaySanctuaryMode.BABY_GAMES,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectMode(PlaySanctuaryMode.BABY_GAMES)
                },
                label = { Text(strings.babyGames, maxLines = 1) },
                leadingIcon = { Icon(Icons.Filled.Spa, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_baby_games")
            )
        }

        if (selectedMode == PlaySanctuaryMode.PRANAYAMA) {
            PranayamaScreen(
                profile = profile,
                journey = journey,
                todayLog = todayLog,
                haptics = haptics,
                soundEngine = soundEngine,
                onStopOtherAudio = onStopOtherAudio,
                onLogCalmMinutes = onLogCalmMinutes,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (selectedMode == PlaySanctuaryMode.EYES_REST) {
                        item {
                            val activeSound by soundEngine.activeAmbientSound.collectAsStateWithLifecycle()
                            EyesRestSanctuarySection(
                                profile = profile,
                                journey = journey,
                                todayLog = todayLog,
                                timerState = timerState.copy(activeSound = activeSound),
                                haptics = haptics,
                                onSelectMinutes = onSelectMinutes,
                                onStartSanctuary = onStartSanctuary,
                                onStopSanctuary = onStopSanctuary,
                                onToggleSound = onToggleSound,
                                onToggleBreathHaptics = onToggleBreathHaptics
                            )
                        }
                    } else {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Garbha Sanskar Bonding Play",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "Gentle, low-glare tactile games crafted to nurture calm breathing, musical harmony, and warm maternal-fetal bonding.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BondingGameType.entries.forEach { game ->
                                        FilterChip(
                                            selected = selectedGame == game,
                                            onClick = {
                                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                                selectedGame = game
                                            },
                                            label = { Text(game.label) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("game_chip_${game.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            when (selectedGame) {
                                BondingGameType.LOTUS_BREATH -> LotusBreathSyncGame(
                                    profile = profile,
                                    haptics = haptics,
                                    soundEngine = soundEngine,
                                    onCompleteCycleBonus = { onLogCalmMinutes(2) }
                                )
                                BondingGameType.MANDALA_RAGA -> VedicMandalaRagaGame(
                                    profile = profile,
                                    haptics = haptics,
                                    soundEngine = soundEngine
                                )
                                BondingGameType.DIYA_POND -> TwilightDiyaPondGame(
                                    profile = profile,
                                    haptics = haptics,
                                    soundEngine = soundEngine
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EyesRestSanctuarySection(
    profile: UserProfile,
    journey: PregnancyJourney,
    todayLog: DailyHealthLog?,
    timerState: SanctuaryTimerState,
    haptics: WarmHapticEngine,
    onSelectMinutes: (Int) -> Unit,
    onStartSanctuary: (Boolean) -> Unit,
    onStopSanctuary: () -> Unit,
    onToggleSound: (CalmSoundCue) -> Unit,
    onToggleBreathHaptics: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalExtendedStrings.current
    val todayMins = (todayLog?.screenFreeMinutes ?: 0L).toInt()
    val goalMins = profile.dailyScreenFreeGoalMins.toInt().coerceAtLeast(15)
    val progress = (todayMins.toFloat() / goalMins.toFloat()).coerceIn(0f, 1f)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Serene Forest Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_calm_forest_1797156284948),
                contentDescription = "Tranquil dawn forest sanctuary",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC1E1812))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            ) {
                Text(
                    text = "Step Away From Screens",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFFBF5)
                )
                Text(
                    text = ext.calmSanctuarySub,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF3E4D2)
                )
            }
        }

        // Daily Screen-Free Progress Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Today's Screen-Free Rest", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$todayMins / $goalMins ${ext.minShort}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    text = "Total shared sanctuary rest: ${journey.screenFreeMinutesTotal} minutes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Calming Nature Soundscapes
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Calming Nature Soundscapes", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "Soft synthesized acoustic nature sounds play smoothly even when you close your eyes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                CalmSoundCue.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { cue ->
                            val isPlaying = timerState.activeSound == cue
                            Surface(
                                color = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        onToggleSound(cue)
                                    }
                                    .testTag("sound_card_${cue.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cue.localizedLabel(ext),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlaying) "${ext.stopAudio} ${cue.localizedLabel(ext)}" else "${ext.playAudio} ${cue.localizedLabel(ext)}",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = cue.subtitle,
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

        // Screen-Free Timer & Dim Eyes-Rest Mode Launcher
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Digital Detox & Eyes-Rest Session", style = MaterialTheme.typography.titleMedium)

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 15, 20, 30, 45).forEach { mins ->
                        FilterChip(
                            selected = timerState.selectedMinutes == mins,
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onSelectMinutes(mins)
                            },
                            label = { Text("$mins ${ext.minShort}", maxLines = 1, softWrap = false) },
                            enabled = !timerState.running
                        )
                    }
                }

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
                        Icon(Icons.Filled.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Column {
                            Text("Gentle Breathing Vibration Pulses", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "A soft slow pulse every 12s to guide calm breathing eyes-closed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = timerState.breathHapticsActive,
                        onCheckedChange = {
                            haptics.breathWave(it)
                            onToggleBreathHaptics(it)
                        }
                    )
                }

                if (timerState.running) {
                    val m = timerState.remainingSeconds / 60
                    val s = timerState.remainingSeconds % 60
                    Text(
                        text = String.format("%02d:%02d remaining", m, s),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Button(
                        onClick = onStopSanctuary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("stop_sanctuary_button")
                    ) {
                        Text(ext.stopSession)
                    }
                } else {
                    Button(
                        onClick = {
                            haptics.breathWave(profile.warmHapticsEnabled)
                            onStartSanctuary(true)
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("start_eyes_rest_button")
                    ) {
                        Icon(Icons.Filled.SelfImprovement, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${ext.startSession} (${timerState.selectedMinutes} ${ext.minShort})")
                    }
                }

                // Play-compliant helper to silence other distracting apps via Android Do Not Disturb
                OutlinedButton(
                    onClick = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        try {
                            context.startActivity(Intent("android.settings.ZEN_MODE_SETTINGS"))
                        } catch (_: Exception) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))
                            } catch (_: Exception) {
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_dnd_settings_button")
                ) {
                    Icon(Icons.Filled.DoNotDisturbOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Quiet Other Apps (Do Not Disturb Settings)")
                }
            }
        }
    }
}

@Composable
private fun LotusBreathSyncGame(
    profile: UserProfile,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onCompleteCycleBonus: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var active by remember { mutableStateOf(false) }
    var phaseText by remember { mutableStateOf("Tap Start to Bloom With Baby") }
    var completedCycles by remember { mutableIntStateOf(0) }

    val transition = rememberInfiniteTransition(label = "lotus")
    val bloom by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bloom"
    )

    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (active) {
            phaseText = "Inhale Gently (4s) — Feel Warmth Rising"
            haptics.breathWave(profile.warmHapticsEnabled)
            soundEngine.playRagaNote(0, profile.calmSoundEnabled)
            delay(4000L)

            phaseText = "Hold Softly (3s) — Share Calm With Baby"
            haptics.heartbeatWarmth(profile.warmHapticsEnabled)
            delay(3000L)

            phaseText = "Exhale Slowly (5s) — Release All Tension"
            soundEngine.playRagaNote(4, profile.calmSoundEnabled)
            delay(5000L)

            completedCycles++
            if (completedCycles % 3 == 0) {
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                onCompleteCycleBonus()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            soundEngine.stopRagaNote()
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Lotus Breath & Heartbeat Sync", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = phaseText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .size(210.dp)
                    .clickable {
                        haptics.heartbeatWarmth(profile.warmHapticsEnabled)
                        soundEngine.playRagaNote(2, profile.calmSoundEnabled)
                    },
                contentAlignment = Alignment.Center
            ) {
                val scale = if (active) bloom else 0.72f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val maxR = size.minDimension * 0.42f * scale

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GoldenDiya.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = maxR * 1.25f
                        ),
                        radius = maxR * 1.25f,
                        center = Offset(cx, cy)
                    )
                    for (i in 0 until 12) {
                        val angle = (i * 30.0) * PI / 180.0
                        val px = cx + (cos(angle) * maxR * 0.58f).toFloat()
                        val py = cy + (sin(angle) * maxR * 0.58f).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) LotusPink.copy(alpha = 0.42f) else GoldenDiya.copy(alpha = 0.36f),
                            radius = maxR * 0.42f,
                            center = Offset(px, py)
                        )
                    }
                    drawCircle(
                        color = Color(0xFFFFF5E1),
                        radius = maxR * 0.30f,
                        center = Offset(cx, cy)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$completedCycles", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF5A2A14))
                    Text("calm breaths", style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B4C3B))
                }
            }

            Button(
                onClick = {
                    val nextActive = !active
                    active = nextActive
                    if (!nextActive) {
                        soundEngine.stopRagaNote()
                        phaseText = "Paused — Tap Start to continue calm breathing"
                    }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lotus_breath_toggle_button")
            ) {
                Text(if (active) ext.pauseAudio else ext.beginPractice)
            }
        }
    }
}

@Composable
private fun VedicMandalaRagaGame(
    profile: UserProfile,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine
) {
    val ext = LocalExtendedStrings.current
    val scope = rememberCoroutineScope()
    val petalCount = 8
    var sequence by remember { mutableStateOf(listOf(0, 2, 4)) }
    var userStep by remember { mutableIntStateOf(0) }
    var highlightedPetal by remember { mutableIntStateOf(-1) }
    var isDemoPlaying by remember { mutableStateOf(false) }
    var harmonyLevel by remember { mutableIntStateOf(1) }
    var statusText by remember { mutableStateOf("Tap 'Play Melody' then echo the glowing lotus petals.") }

    var demoJob by remember { mutableStateOf<Job?>(null) }

    fun stopPattern() {
        demoJob?.cancel()
        demoJob = null
        highlightedPetal = -1
        isDemoPlaying = false
        soundEngine.stopRagaNote()
    }

    fun playPattern(pattern: List<Int>) {
        stopPattern()
        demoJob = scope.launch {
            isDemoPlaying = true
            userStep = 0
            statusText = "Listen & watch the gentle raga petals..."
            delay(350L)
            for (petal in pattern) {
                highlightedPetal = petal
                soundEngine.playRagaNote(petal, profile.calmSoundEnabled)
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                delay(650L)
                highlightedPetal = -1
                delay(220L)
            }
            isDemoPlaying = false
            statusText = "Your turn — gently tap the petals in harmony."
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopPattern()
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vedic Mandala Raga", style = MaterialTheme.typography.headlineSmall)
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Harmony $harmonyLevel",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            val petalColors = listOf(
                Color(0xFFD96B43),
                Color(0xFFE59849),
                Color(0xFFD9AE48),
                Color(0xFF7B9E75),
                Color(0xFF5D9292),
                Color(0xFF7B85B0),
                Color(0xFFB87BA0),
                Color(0xFFE0877D)
            )

            Canvas(
                modifier = Modifier
                    .size(240.dp)
                    .pointerInput(sequence, isDemoPlaying, userStep) {
                        detectTapGestures { offset ->
                            if (isDemoPlaying) return@detectTapGestures
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = offset.x - cx
                            val dy = offset.y - cy
                            if (hypot(dx, dy) < size.width * 0.14f) return@detectTapGestures
                            var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                            if (deg < 0) deg += 360.0
                            val tappedIndex = (((deg + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)

                            highlightedPetal = tappedIndex
                            soundEngine.playRagaNote(tappedIndex, profile.calmSoundEnabled)
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            scope.launch {
                                delay(260L)
                                if (highlightedPetal == tappedIndex) highlightedPetal = -1
                            }

                            if (tappedIndex == sequence[userStep]) {
                                userStep++
                                if (userStep >= sequence.size) {
                                    harmonyLevel++
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    val nextLen = (sequence.size + 1).coerceAtMost(6)
                                    val nextSeq = List(nextLen) { Random.nextInt(petalCount) }
                                    sequence = nextSeq
                                    statusText = "Beautiful harmony! Playing next gentle raga..."
                                    playPattern(nextSeq)
                                } else {
                                    statusText = "Lovely! ${sequence.size - userStep} more petal(s)..."
                                }
                            } else {
                                statusText = "No rush at all — let's listen to that gentle melody again."
                                playPattern(sequence)
                            }
                        }
                    }
                    .testTag("mandala_raga_canvas")
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val ringRadius = size.minDimension * 0.34f
                val petalRadius = size.minDimension * 0.125f

                drawCircle(
                    color = GoldenDiya.copy(alpha = 0.18f),
                    radius = ringRadius + petalRadius * 0.4f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )

                for (i in 0 until petalCount) {
                    val angle = Math.toRadians((i * 45).toDouble())
                    val px = cx + (cos(angle) * ringRadius).toFloat()
                    val py = cy + (sin(angle) * ringRadius).toFloat()
                    val isLit = highlightedPetal == i
                    drawCircle(
                        color = petalColors[i].copy(alpha = if (isLit) 1f else 0.55f),
                        radius = if (isLit) petalRadius * 1.18f else petalRadius,
                        center = Offset(px, py)
                    )
                    if (isLit) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = petalRadius * 0.45f,
                            center = Offset(px, py)
                        )
                    }
                }
                drawCircle(
                    color = GoldenDiya.copy(alpha = 0.85f),
                    radius = size.minDimension * 0.09f,
                    center = Offset(cx, cy)
                )
            }

            FilledTonalButton(
                onClick = {
                    if (isDemoPlaying) {
                        stopPattern()
                        statusText = "Melody paused — tap 'Play Gentle Raga Melody' anytime."
                    } else {
                        playPattern(sequence)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_mandala_melody_button")
            ) {
                Text(if (isDemoPlaying) ext.stopAudio else ext.playAudio)
            }
        }
    }
}

private data class FloatingDiya(val x: Float, val y: Float, val note: Int, val createdMs: Long)

@Composable
private fun TwilightDiyaPondGame(
    profile: UserProfile,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine
) {
    val diyas = remember { mutableStateListOf<FloatingDiya>() }
    var ripplesCount by remember { mutableIntStateOf(0) }
    var tick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(50L)
            tick++
            val now = System.currentTimeMillis()
            diyas.removeAll { now - it.createdMs > 5500L }
        }
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Twilight Diya Pond", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "$ripplesCount diyas lit",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                text = "Tap the still evening pond whenever baby wiggles or kicks to float a glowing golden diya and soft chime ripple.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepIndigoSky, Color(0xFF1F2A3E), CalmWaterTeal.copy(alpha = 0.85f))
                        )
                    )
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val note = ((pos.x / size.width.coerceAtLeast(1)) * 8f).toInt().coerceIn(0, 7)
                            diyas.add(FloatingDiya(pos.x, pos.y, note, System.currentTimeMillis()))
                            ripplesCount++
                            haptics.heartbeatWarmth(profile.warmHapticsEnabled)
                            soundEngine.playRagaNote(note, profile.calmSoundEnabled)
                        }
                    }
                    .testTag("diya_pond_canvas")
            ) {
                val now = System.currentTimeMillis()
                @Suppress("UNUSED_VARIABLE")
                val frame = tick
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (d in diyas) {
                        val age = ((now - d.createdMs).coerceAtLeast(0L)) / 5500f
                        val alpha = (1f - age).coerceIn(0f, 1f)
                        val rippleR = 16.dp.toPx() + age * 78.dp.toPx()
                        val driftY = d.y - age * 28.dp.toPx()
                        drawCircle(
                            color = Color(0xFFFFE5A3).copy(alpha = alpha * 0.45f),
                            radius = rippleR,
                            center = Offset(d.x, driftY),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(GoldenDiya.copy(alpha = alpha), Color.Transparent),
                                center = Offset(d.x, driftY),
                                radius = 24.dp.toPx()
                            ),
                            radius = 24.dp.toPx(),
                            center = Offset(d.x, driftY)
                        )
                        drawCircle(
                            color = Color(0xFFFFF8DF).copy(alpha = alpha),
                            radius = 6.dp.toPx(),
                            center = Offset(d.x, driftY)
                        )
                    }
                }
                if (diyas.isEmpty()) {
                    Text(
                        text = "Tap gently on the water to light a diya",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE6D9C7).copy(alpha = 0.85f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen ultra-dim candlelight overlay that encourages mother to put the phone down
 * and avoid bright scrolling while nature sounds & warm breath haptics keep her serene.
 */
@Composable
fun DimEyesRestOverlay(
    timerState: SanctuaryTimerState,
    onExit: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val m = timerState.remainingSeconds / 60
    val s = timerState.remainingSeconds % 60
    val transition = rememberInfiniteTransition(label = "rest_glow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.34f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0A07))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(260.dp)) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(GoldenDiya.copy(alpha = glowAlpha), Color.Transparent)
                )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.NightsStay,
                contentDescription = "Eyes rest sanctuary",
                tint = Color(0xFFE0B472),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Rest Your Eyes",
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFFF3E2C8)
            )
            Text(
                text = String.format("%02d:%02d", m, s),
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFFE8A838)
            )
            Text(
                text = timerState.activeSound?.let { "${it.localizedLabel(ext)} • ${ext.calmSanctuarySub}" }
                    ?: ext.calmSanctuarySub,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB5A38E),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("exit_eyes_rest_overlay_button")
            ) {
                Text(ext.endSession, color = Color(0xFFE0B472))
            }
        }
    }
}
