package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AyurvedicDietCatalog
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.MaternalMood
import com.example.data.model.MilestoneNote
import com.example.data.model.PartnerCareTask
import com.example.data.model.PranayamaCatalog
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.UserProfile
import com.example.data.model.formatEpochDay
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.CalmWaterTeal
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.LotusPink
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JourneyHomeScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    todayLog: DailyHealthLog?,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    reminders: List<CareReminder>,
    milestones: List<MilestoneNote>,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onAdjustWater: (Int) -> Unit,
    onRecordKick: () -> Unit,
    onSelectMood: (MaternalMood) -> Unit,
    onToggleVitamins: () -> Unit,
    onUpdateVitals: (Double?, Double?, String?) -> Unit,
    onSendBlessing: (String) -> Unit,
    onOpenSanctuary: () -> Unit,
    onOpenPranayama: () -> Unit,
    onOpenSharedSync: () -> Unit,
    onOpenKickCounter: () -> Unit,
    onOpenTablets: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPartnerChecklist: () -> Unit,
    onOpenMantras: () -> Unit,
    onOpenAyurvedicDiet: () -> Unit,
    onShowMessage: (String) -> Unit,
    isGuestMode: Boolean = false,
    onSignInToSync: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val actualWeek = remember(journey.dueDateEpochDay) { journey.currentPregnancyWeek() }
    val actualDaysIntoWeek = remember(journey.dueDateEpochDay) { journey.currentPregnancyDaysIntoWeek() }
    var inspectedWeek by remember(actualWeek) { mutableIntStateOf(actualWeek) }
    val growth = remember(inspectedWeek) { GarbhaContentCatalog.growthForWeek(inspectedWeek) }

    var showPartnerDialog by remember { mutableStateOf(false) }
    var showBlessingDialog by remember { mutableStateOf(false) }
    var showVitalsDialog by remember { mutableStateOf(false) }

    val waterCount = (todayLog?.waterGlasses ?: 0L).toInt()
    val kickCount = (todayLog?.kickCount ?: 0L).toInt()
    val sleepHours = todayLog?.enteredSleepHours()
    val mood = todayLog?.parsedMood()
    val vitaminsTaken = todayLog?.vitaminsTaken ?: false
    val screenFreeMins = (todayLog?.screenFreeMinutes ?: 0L).toInt()
    val screenFreeGoal = profile.dailyScreenFreeGoalMins.toInt().coerceAtLeast(15)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Sanctuary Banner with Live Couple Status
            item {
                HeroJourneyCard(
                    journey = journey,
                    actualWeek = actualWeek,
                    actualDaysIntoWeek = actualDaysIntoWeek,
                    isGuestMode = isGuestMode,
                    onPartnerClick = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        showPartnerDialog = true
                    }
                )
            }

            // 2. Partner Warm Blessing & Heartbeat Pulse Banner
            item {
                PartnerBlessingCard(
                    journey = journey,
                    onSendBlessingClick = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        showBlessingDialog = true
                    }
                )
            }

            // 2b. Shared Milestones & Daily Tasks Live Sync Shortcut
            item {
                val dailyDone = reminders.count { it.completedToday() } + tablets.count { it.takenToday() }
                val dailyTotal = reminders.size + tablets.size
                val jointDone = partnerTasks.count { it.completed }
                val msDone = milestones.count { it.completed }
                val isPairedLive = !isGuestMode && journey.partnerConnected()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            onOpenSharedSync()
                        }
                        .testTag("home_shared_sync_shortcut"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sync,
                                contentDescription = "Shared milestone and daily task sync",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = strings.togetherSyncTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = "${ext.dailyCountPrefix} $dailyDone/$dailyTotal • ${ext.jointCountPrefix} $jointDone/${partnerTasks.size} • ${ext.milestonesCountPrefix} $msDone/${milestones.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                            Text(
                                text = if (isPairedLive) {
                                    ext.liveSyncActiveNote
                                } else if (isGuestMode) {
                                    ext.guestSyncNote
                                } else {
                                    "${ext.pairPartnerNote} (${journey.inviteCode})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open shared milestone and daily task sync",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // 3. Graphic Week-by-Week Baby Growth Card
            item {
                WeekGrowthShowcaseCard(
                    actualWeek = actualWeek,
                    inspectedWeek = inspectedWeek,
                    growth = growth,
                    babyNickname = journey.babyNickname,
                    onWeekChange = { next ->
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        inspectedWeek = next.coerceIn(4, 40)
                    }
                )
            }

            // 4. Daily Health & Bonding Dashboard
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.todaysSharedCare,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            onOpenHistory()
                        },
                        modifier = Modifier.testTag("open_history_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.history)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hydration Ring Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = CalmWaterTeal, modifier = Modifier.size(18.dp))
                                Text(strings.hydration, style = MaterialTheme.typography.titleSmall)
                            }
                            CircularMetricRing(
                                progress = (waterCount / 8f).coerceIn(0f, 1f),
                                valueText = "$waterCount/8",
                                subText = strings.glasses,
                                ringColor = CalmWaterTeal
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        onAdjustWater(-1)
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("water_minus_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease water")
                                }
                                FilledTonalIconButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        soundEngine.playRagaNote(waterCount, profile.calmSoundEnabled)
                                        onAdjustWater(1)
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("water_plus_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add water glass")
                                }
                            }
                        }
                    }

                    // Warm-Haptic Baby Kick Counter Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onOpenKickCounter()
                            }
                            .testTag("baby_kicks_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = LotusPink, modifier = Modifier.size(18.dp))
                                Text(strings.babyKicks, style = MaterialTheme.typography.titleSmall)
                            }
                            CircularMetricRing(
                                progress = (kickCount / 10f).coerceIn(0f, 1f),
                                valueText = "$kickCount",
                                subText = strings.feltToday,
                                ringColor = LotusPink
                            )
                            Button(
                                onClick = {
                                    haptics.heartbeatWarmth(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(kickCount + 2, profile.calmSoundEnabled)
                                    onRecordKick()
                                },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("record_kick_button")
                            ) {
                                Text(strings.feelAKick, style = MaterialTheme.typography.labelLarge)
                            }
                            TextButton(
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    onOpenKickCounter()
                                },
                                modifier = Modifier.testTag("open_kick_counter_home_button")
                            ) {
                                Text(strings.openKickCounter, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Vitamins, Vitals & Screen-Free Rest Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val tabletsTakenCount = tablets.count { it.takenToday() }
                    val allTabletsTaken = tablets.isNotEmpty() && tabletsTakenCount == tablets.size
                    val nextTablet = tablets.firstOrNull { !it.takenToday() }
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onOpenTablets()
                            }
                            .testTag("vitamins_toggle_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (allTabletsTaken) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (allTabletsTaken) Icons.Filled.CheckCircle else Icons.Filled.Medication,
                                contentDescription = "Daily tablets schedule",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(strings.dailyTablets, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = when {
                                    tablets.isEmpty() -> ext.tabletsEmptyTitle
                                    allTabletsTaken -> "${ext.tabletsAllDone} (${tablets.size})"
                                    nextTablet != null -> "$tabletsTakenCount/${tablets.size} • ${ext.tabletsNextPrefix} ${nextTablet.timeLabel}"
                                    else -> "$tabletsTakenCount/${tablets.size} ${ext.tabletsTakenToday}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                showVitalsDialog = true
                            }
                            .testTag("vitals_edit_card"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonitorHeart,
                                contentDescription = "Vitals and rest",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(strings.restAndVitals, style = MaterialTheme.typography.titleSmall)
                            val bpText = todayLog?.bloodPressure?.let { " • ${ext.historyBloodPressure} $it" } ?: ""
                            Text(
                                text = (sleepHours?.let { "$it${ext.hrsShort} ${ext.historySleep}" } ?: "${ext.historySleep}: ${care.notAdded}") + bpText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Screen-Free Calm Rest Shortcut Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            haptics.breathWave(profile.warmHapticsEnabled)
                            onOpenSanctuary()
                        }
                        .testTag("screen_free_shortcut_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SelfImprovement,
                                contentDescription = "Eyes rest sanctuary",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.eyesRestShield,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "$screenFreeMins / $screenFreeGoal ${ext.minShort} • ${ext.calmSanctuarySub}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open sanctuary",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Dedicated Pranayama & Mindful Breathing Quick Card
            item {
                val homeTrimester = remember(actualWeek) { journey.trimester(actualWeek) }
                val suggestedPranayama = remember(homeTrimester) {
                    PranayamaCatalog.recommendedForTrimester(homeTrimester)
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            haptics.breathWave(profile.warmHapticsEnabled)
                            onOpenPranayama()
                        }
                        .testTag("home_pranayama_shortcut"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Air,
                                contentDescription = "Pranayama and mindful breathing",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.pranayamaShortcut,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${suggestedPranayama.title} (${suggestedPranayama.rhythmBadge}) • Calming visual timers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open pranayama session",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Mantras & Audio + Pita's Checklist Quick Shortcuts
            item {
                val doneTasks = partnerTasks.count { it.completed }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onOpenMantras()
                            }
                            .testTag("home_mantras_shortcut"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Mantras and audio",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(strings.mantrasAndAudio, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Chant & listen eyes-closed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onOpenPartnerChecklist()
                            }
                            .testTag("home_partner_checklist_shortcut"),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Checklist,
                                contentDescription = "Husband checklist",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Text(strings.pitasChecklist, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (partnerTasks.isEmpty()) "Hospital bag & care" else "$doneTasks/${partnerTasks.size} ready together",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Trimester-Specific Ayurvedic Diet & Nutrition Quick Card
            item {
                val currentTrimester = remember(actualWeek) { journey.trimester(actualWeek) }
                val dietPlan = remember(currentTrimester) { AyurvedicDietCatalog.planForTrimester(currentTrimester) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            onOpenAyurvedicDiet()
                        }
                        .testTag("home_ayurvedic_diet_shortcut"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestaurantMenu,
                                contentDescription = "Ayurvedic diet and nutrition",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.trimesterPrefix} $currentTrimester • ${strings.ayurvedicDiet}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "${dietPlan.title} • Sattvic meal plan, superfoods & safety guide",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Ayurvedic diet guide",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Maternal Mood & Emotional Wellness Card
            item {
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
                            Icon(Icons.Filled.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.howIsMaaFeeling, style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MaternalMood.entries.forEach { option ->
                                FilterChip(
                                    selected = mood == option,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        onSelectMood(option)
                                    },
                                    label = { Text(option.localizedLabel(ext)) },
                                    modifier = Modifier.testTag("mood_chip_${option.name.lowercase()}")
                                )
                            }
                        }
                        if (mood != null) Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mood.guidance,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showPartnerDialog) {
        PartnerConnectionDialog(
            journey = journey,
            isGuestMode = isGuestMode,
            onCopyCode = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Garbha Veda Partner Code", journey.inviteCode))
                onShowMessage("Partner code ${journey.inviteCode} copied!")
            },
            onSignInToSync = {
                showPartnerDialog = false
                onSignInToSync()
            },
            onDismiss = { showPartnerDialog = false }
        )
    }

    if (showBlessingDialog) {
        SendBlessingDialog(
            onSend = { msg ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                onSendBlessing(msg)
                showBlessingDialog = false
            },
            onDismiss = { showBlessingDialog = false }
        )
    }

    if (showVitalsDialog) {
        EditVitalsDialog(
            initialSleep = sleepHours,
            initialWeight = todayLog?.weightKg,
            initialBp = todayLog?.bloodPressure ?: "",
            onSave = { sleep, weight, bp ->
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                onUpdateVitals(sleep, weight, bp)
                showVitalsDialog = false
            },
            onDismiss = { showVitalsDialog = false }
        )
    }
}

@Composable
private fun HeroJourneyCard(
    journey: PregnancyJourney,
    actualWeek: Int,
    actualDaysIntoWeek: Int,
    isGuestMode: Boolean,
    onPartnerClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val trimester = journey.trimester(actualWeek)
    val daysLeft = journey.daysUntilDue()
    val partnerSummary = when {
        isGuestMode -> ext.connectPartner
        journey.partnerConnected() -> "${journey.motherName.ifBlank { ext.roleMaa }} & ${journey.fatherName.ifBlank { ext.rolePita }}"
        else -> "${ext.connectPartner} • ${journey.inviteCode}"
    }
    val ageTitle = if (actualDaysIntoWeek > 0) {
        "${strings.weekPrefix} $actualWeek, ${ext.dayShort} $actualDaysIntoWeek"
    } else {
        "${strings.weekPrefix} $actualWeek • ${strings.trimesterPrefix} $trimester"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_sanctuary_1797156283038),
            contentDescription = "Sacred golden lotus pregnancy banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x332A190E),
                            Color(0xC22D1B10)
                        )
                    )
                )
        )

        // Partner connection pill top-right
        Surface(
            color = Color(0xD9FFF8EE),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onPartnerClick)
                .testTag("partner_sync_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.People,
                    contentDescription = "Partner connection status",
                    tint = Color(0xFFB5532E),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = partnerSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF3E2212),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = ageTitle,
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFFFFFBF5)
            )
            Text(
                text = "${journey.babyNickname} • ${strings.trimesterPrefix} $trimester • $daysLeft days to ${formatEpochDay(journey.dueDateEpochDay)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFDE6CC)
            )
        }
    }
}

@Composable
private fun PartnerBlessingCard(
    journey: PregnancyJourney,
    onSendBlessingClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Partner blessing",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (journey.latestBlessingFrom.isNotBlank()) "Warm Note from ${journey.latestBlessingFrom}" else "Shared Blessing",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = journey.latestBlessing.ifBlank { "Send a loving warm blessing to your spouse today." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            FilledTonalButton(
                onClick = onSendBlessingClick,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("send_blessing_button")
            ) {
                Text(strings.send, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun WeekGrowthShowcaseCard(
    actualWeek: Int,
    inspectedWeek: Int,
    growth: com.example.data.model.WeekGrowthInfo,
    babyNickname: String,
    onWeekChange: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val progressFraction = (inspectedWeek / 40f).coerceIn(0.08f, 1f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onWeekChange(inspectedWeek - 1) },
                    enabled = inspectedWeek > 4,
                    modifier = Modifier.testTag("prev_week_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous week")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (inspectedWeek == actualWeek) "${strings.weekPrefix} $inspectedWeek (${ext.today})" else "${strings.weekPrefix} $inspectedWeek",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$babyNickname is the size of a ${growth.sizeMetaphor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onWeekChange(inspectedWeek + 1) },
                    enabled = inspectedWeek < 40,
                    modifier = Modifier.testTag("next_week_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next week")
                }
            }

            // Graphic Lotus Progress Emblem + Size Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 8.dp.toPx()
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(stroke / 2f, stroke / 2f)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(primaryColor, tertiaryColor, primaryColor)),
                            startAngle = -90f,
                            sweepAngle = 360f * progressFraction,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        // Draw subtle sacred 8-petal lotus center
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.22f
                        for (i in 0 until 8) {
                            val angle = Math.toRadians((i * 45).toDouble())
                            val px = cx + (cos(angle) * r * 0.65f).toFloat()
                            val py = cy + (sin(angle) * r * 0.65f).toFloat()
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.16f),
                                radius = r * 0.55f,
                                center = Offset(px, py)
                            )
                        }
                        drawCircle(
                            color = GoldenDiya.copy(alpha = 0.85f),
                            radius = r * 0.42f,
                            center = Offset(cx, cy)
                        )
                    }
                    Text(
                        text = "${(progressFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF3E2212),
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = growth.sizeMetaphor,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = growth.indianSymbol,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricPill("Length", growth.lengthCm)
                        MetricPill(ext.historyWeight, growth.weightGrams)
                    }
                }
            }

            Text(
                text = growth.babyHighlight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Garbha Sanskar Ritual", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Text(growth.garbhaSanskarPractice, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Together (Partner Tip)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(growth.partnerAction, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CircularMetricRing(
    progress: Float,
    valueText: String,
    subText: String,
    ringColor: Color
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = Modifier.size(88.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valueText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PartnerConnectionDialog(
    journey: PregnancyJourney,
    isGuestMode: Boolean,
    onCopyCode: () -> Unit,
    onSignInToSync: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.connectPartner, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isGuestMode) {
                    Text(
                        text = "You are exploring Garbha Veda in local Guest Mode. Sign in with Google to generate a shared 6-character Partner Code so husband and wife see baby growth, kicks, doctor visits, and notes live on both phones.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    if (journey.partnerConnected()) {
                        Text(
                            text = "Your sanctuary is lovingly connected! Both ${journey.motherName.ifBlank { "Mother" }} and ${journey.fatherName.ifBlank { "Father" }} see baby growth, health logs, appointments, and milestone letters live.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "Share this 6-character Partner Code with your spouse. When they sign in to Garbha Veda and choose 'Connect Partner', both apps sync live.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = journey.inviteCode,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalButton(
                                onClick = onCopyCode,
                                modifier = Modifier.testTag("copy_partner_code_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ext.copyCode)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isGuestMode) {
                Button(onClick = onSignInToSync) { Text("Sign in with Google") }
            } else {
                TextButton(onClick = onDismiss) { Text(ext.done) }
            }
        },
        dismissButton = if (isGuestMode) {
            { TextButton(onClick = onDismiss) { Text("Stay in Guest Mode") } }
        } else null
    )
}

@Composable
private fun SendBlessingDialog(
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var message by remember { mutableStateOf("") }
    val presets = listOf(
        "Sending a warm hug — rest your eyes and sip some water, love!",
        "Thinking of you and our little lotus right now.",
        "Can't wait to read tonight's Dharma story together."
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.blessingDialogTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                presets.forEach { preset ->
                    OutlinedButton(
                        onClick = { message = preset },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(preset, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(200) },
                    label = { Text("Your loving note") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blessing_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (message.isNotBlank()) onSend(message) },
                enabled = message.isNotBlank(),
                modifier = Modifier.testTag("confirm_send_blessing_button")
            ) {
                Text(ext.sendBlessing)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}

@Composable
private fun EditVitalsDialog(
    initialSleep: Double?,
    initialWeight: Double?,
    initialBp: String,
    onSave: (Double?, Double?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var sleepText by remember { mutableStateOf(initialSleep?.toString() ?: "") }
    var weightText by remember { mutableStateOf(initialWeight?.toString() ?: "") }
    var bpText by remember { mutableStateOf(initialBp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.vitalsDialogTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = sleepText,
                    onValueChange = { sleepText = it.take(5) },
                    label = { Text("${ext.historySleep} (${ext.hrsShort})") },
                    leadingIcon = { Icon(Icons.Filled.Bedtime, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.take(6) },
                    label = { Text("${ext.historyWeight} (kg, ${ext.optional})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bpText,
                    onValueChange = { bpText = it.take(20) },
                    label = { Text("${ext.historyBloodPressure} (118/76)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sleep = parseSleepHours(sleepText) ?: initialSleep
                    val weight = weightText.toDoubleOrNull()?.coerceIn(25.0, 250.0)
                    onSave(sleep, weight, bpText.trim().takeIf { it.isNotEmpty() })
                }
            ) {
                Text(ext.done)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}
