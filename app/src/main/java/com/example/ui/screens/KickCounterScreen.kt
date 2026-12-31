package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.KickDraftStore
import com.example.data.model.DailyHealthLog
import com.example.data.model.KickDraft
import com.example.data.model.KickSession
import com.example.data.model.KickStrength
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.data.model.dateKeyDaysAgo
import com.example.data.model.dateKeyOf
import com.example.data.model.formatDateKeyReadable
import com.example.data.model.todayDateKey
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.localizedLabel
import com.example.ui.theme.GoldenDiya
import com.example.ui.theme.LotusPink
import com.example.ui.theme.SageSecondary
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KickCounterScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    healthLogs: List<DailyHealthLog>,
    kickSessions: List<KickSession>,
    isGuestMode: Boolean,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onSaveKickSession: (
        startedAtMillis: Long,
        endedAtMillis: Long,
        durationSeconds: Long,
        kickCount: Int,
        kickTimestampsMillis: List<Long>,
        strength: KickStrength,
        note: String
    ) -> Unit,
    onDeleteKickSession: (String) -> Unit,
    onOpenDoctorCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val todayKey = todayDateKey()
    val todayLog = remember(healthLogs, todayKey) { healthLogs.firstOrNull { it.dateKey == todayKey } }
    val todaySessions = remember(kickSessions, todayKey) { kickSessions.filter { it.dateKey == todayKey } }

    // The count is saved on the phone at every change, so leaving the screen never loses it
    val context = LocalContext.current
    val draftStore = remember(context) { KickDraftStore(context) }
    var draft by remember(profile.userId) { mutableStateOf(draftStore.load(profile.userId)) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var tapPulseTick by remember { mutableIntStateOf(0) }
    var isPressedAnim by remember { mutableStateOf(false) }

    val kickTimestamps = draft.kickTimestamps
    val isSessionActive = draft.isActive
    val isLeftOver = draft.isLeftOver(nowMillis)
    val kickCount = kickTimestamps.size
    val goalKicks = 10

    LaunchedEffect(isSessionActive) {
        while (isSessionActive) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    fun updateDraft(next: KickDraft) {
        draft = next
        draftStore.save(profile.userId, next)
    }

    LaunchedEffect(tapPulseTick) {
        if (tapPulseTick > 0) {
            isPressedAnim = true
            delay(130L)
            isPressedAnim = false
        }
    }

    val buttonScale by animateFloatAsState(
        targetValue = if (isPressedAnim) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "kick_pad_scale"
    )

    val averageIntervalSec = remember(kickTimestamps) {
        if (kickTimestamps.size < 2) null
        else {
            val spanMs = (kickTimestamps.last() - kickTimestamps.first()).coerceAtLeast(0L)
            (spanMs / 1000L) / (kickTimestamps.size - 1)
        }
    }

    fun recordTap() {
        val now = System.currentTimeMillis()
        nowMillis = now
        // New kicks must not be mixed into a count left over from earlier
        if (draft.isLeftOver(now)) return
        updateDraft(draft.withKick(now))
        tapPulseTick++
        haptics.heartbeatWarmth(profile.warmHapticsEnabled)
        soundEngine.playRagaNote(draft.kickTimestamps.size + 1, profile.calmSoundEnabled)
    }

    fun undoLastTap() {
        if (!draft.isActive) return
        haptics.softBlossomTap(profile.warmHapticsEnabled)
        updateDraft(draft.withoutLastKick())
    }

    fun resetSession() {
        haptics.softBlossomTap(profile.warmHapticsEnabled)
        draft = KickDraft()
        draftStore.clear(profile.userId)
    }

    fun saveCurrentSession() {
        if (!draft.isActive) return
        haptics.lotusShimmer(profile.warmHapticsEnabled)
        val now = System.currentTimeMillis()
        onSaveKickSession(
            draft.startedAtMillis,
            draft.endMillis(now),
            draft.elapsedSeconds(now).coerceAtMost(14400L),
            draft.kickTimestamps.size,
            draft.kickTimestamps,
            draft.strength,
            draft.note
        )
        resetSession()
    }

    val last7Days = remember(healthLogs, kickSessions) {
        (6 downTo 0).map { offset ->
            val key = dateKeyDaysAgo(offset)
            val logKicks = healthLogs.firstOrNull { it.dateKey == key }?.kickCount?.toInt() ?: 0
            val sessionKicks = kickSessions.filter { it.dateKey == key }.sumOf { it.kickCount.toInt() }
            val totalForDay = max(logKicks, sessionKicks)
            val label = SimpleDateFormat("EE", Locale.US).format(
                Date(System.currentTimeMillis() - offset * 86_400_000L)
            ).take(2)
            Triple(key, label, totalForDay)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = LotusPink
                            )
                            Text(
                                text = strings.kickCounterTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "${strings.kickCounterSubtitle} • ${journey.babyNickname}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        if (!isGuestMode && journey.partnerConnected()) {
                            Text(
                                text = ext.liveSyncActiveNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (isLeftOver) {
                item {
                    KickCountNote(
                        text = care.kickCountOld.format(
                            "${formatDateKeyReadable(dateKeyOf(draft.startedAtMillis))}, " +
                                formatMillisShortTime(draft.startedAtMillis)
                        ),
                        needsAction = true
                    )
                }
            }

            // 2. Interactive Tap-to-Record Pad
            item {
                val primaryColor = MaterialTheme.colorScheme.primary
                val goalReached = kickCount >= goalKicks
                val progress = (kickCount.toFloat() / goalKicks.toFloat()).coerceIn(0f, 1f)

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Status row: timer + goal badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isSessionActive) {
                                            formatDurationMmSs(draft.elapsedSeconds(nowMillis))
                                        } else {
                                            ext.kickReady
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (goalReached) {
                                    SageSecondary.copy(alpha = 0.16f)
                                } else {
                                    GoldenDiya.copy(alpha = 0.16f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (goalReached) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SageSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = if (goalReached) ext.kickGoalReached else ext.kickGoalTarget,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (goalReached) SageSecondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Large Interactive Lotus Tap Button with Goal Arc
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .scale(buttonScale)
                                .clip(CircleShape)
                                .clickable(
                                    enabled = !isLeftOver,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = androidx.compose.material3.ripple(color = LotusPink)
                                ) { recordTap() }
                                .testTag("kick_tap_pad_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 12.dp.toPx()
                                val inset = strokePx / 2f + 4.dp.toPx()
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val topLeft = Offset(inset, inset)

                                // Outer track
                                drawArc(
                                    color = LotusPink.copy(alpha = 0.18f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )

                                // Progress sweep
                                if (progress > 0f) {
                                    drawArc(
                                        color = if (goalReached) SageSecondary else LotusPink,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                    )
                                }

                                // Soft inner glowing circle
                                val innerRadius = size.minDimension * 0.37f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            LotusPink.copy(alpha = 0.28f),
                                            primaryColor.copy(alpha = 0.12f)
                                        )
                                    ),
                                    radius = innerRadius
                                )

                                // Subtle decorative lotus petals
                                for (i in 0 until 8) {
                                    rotate(degrees = i * 45f) {
                                        drawOval(
                                            color = GoldenDiya.copy(alpha = 0.16f),
                                            topLeft = Offset(center.x - 12.dp.toPx(), center.y - innerRadius * 0.92f),
                                            size = Size(24.dp.toPx(), innerRadius * 0.45f)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TouchApp,
                                    contentDescription = strings.tapForKick,
                                    tint = if (goalReached) SageSecondary else LotusPink,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "$kickCount",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.tapForKick,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (averageIntervalSec != null) {
                                    Text(
                                        text = String.format(ext.kickAvgApart, formatIntervalShort(averageIntervalSec)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Latest tap strip
                        if (kickTimestamps.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                kickTimestamps.takeLast(8).forEachIndexed { idx, ts ->
                                    val kickNumber = (kickTimestamps.size - kickTimestamps.takeLast(8).size) + idx + 1
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = LotusPink.copy(alpha = 0.13f)
                                    ) {
                                        Text(
                                            text = "#$kickNumber • ${formatMillisShortTime(ts)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Undo + Reset controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { undoLastTap() },
                                enabled = isSessionActive,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("kick_undo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ext.kickUndoTap)
                            }
                            OutlinedButton(
                                onClick = { resetSession() },
                                enabled = isSessionActive,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("kick_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ext.reset)
                            }
                        }

                        // Strength Selector + Note + Save (shown prominently once at least 1 kick is tapped)
                        AnimatedVisibility(visible = isSessionActive) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = ext.kickMovementStrength,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    KickStrength.entries.forEach { strength ->
                                        FilterChip(
                                            selected = draft.strength == strength,
                                            onClick = {
                                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                                updateDraft(draft.copy(strength = strength))
                                            },
                                            label = { Text(strength.localizedLabel(ext)) },
                                            modifier = Modifier.testTag("kick_strength_${strength.name.lowercase()}")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = draft.note,
                                    onValueChange = { if (it.length <= 200) updateDraft(draft.copy(note = it)) },
                                    label = { Text(ext.kickNoteLabel) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("kick_note_input")
                                )

                                Button(
                                    onClick = { saveCurrentSession() },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("save_kick_session_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${strings.saveKickSession} ($kickCount)")
                                }
                            }
                        }
                    }
                }
            }

            // Below the pad, so the pad does not move under her finger at the first tap
            if (isSessionActive && !isLeftOver) {
                item { KickCountNote(text = care.kickCountKept, needsAction = false) }
            }

            item { DoctorCallLink(title = care.fewerKicks, onClick = onOpenDoctorCall) }

            // 3. Reassuring Guidance Tip
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = ext.kickDailyGuide,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // 4. Today & 7-Day Kick Trend Summary
            item {
                val dailyTotalKicks = max((todayLog?.kickCount ?: 0L).toInt(), todaySessions.sumOf { it.kickCount.toInt() })
                val totalAvg = remember(last7Days) {
                    val nonZero = last7Days.map { it.third }.filter { it > 0 }
                    if (nonZero.isEmpty()) 0 else nonZero.sum() / nonZero.size
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = ext.kickWeeklyRhythm,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${ext.kickTodaySummary}: $dailyTotalKicks • ${todaySessions.size} • $totalAvg",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        KickWeeklyTrendChart(
                            days = last7Days,
                            todayKey = todayKey,
                            todayLabel = ext.today
                        )
                    }
                }
            }

            // 5. Kick Session History Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.kickHistoryTitle} (${kickSessions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (kickSessions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = ext.kickEmptyTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ext.kickEmptySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(kickSessions, key = { it.id }) { session ->
                    KickSessionHistoryCard(
                        journey = journey,
                        session = session,
                        onDelete = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            onDeleteKickSession(session.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun KickCountNote(text: String, needsAction: Boolean) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (needsAction) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kick_count_note")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (needsAction) Icons.Filled.Info else Icons.Filled.CheckCircle,
                contentDescription = null
            )
            Text(text = text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun KickWeeklyTrendChart(
    days: List<Triple<String, String, Int>>,
    todayKey: String,
    todayLabel: String
) {
    val maxVal = max(12, days.maxOfOrNull { it.third } ?: 12)
    val goalColor = SageSecondary
    val barColor = LotusPink
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
        ) {
            val count = days.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.44f).coerceAtMost(28.dp.toPx())
            val chartHeight = size.height - 12.dp.toPx()

            // 10-kick reference line
            val goalRatio = (10f / maxVal.toFloat()).coerceIn(0f, 1f)
            val goalY = chartHeight - (chartHeight * goalRatio)
            drawLine(
                color = goalColor.copy(alpha = 0.5f),
                start = Offset(0f, goalY),
                end = Offset(size.width, goalY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )

            days.forEachIndexed { index, (_, _, kicks) ->
                val centerX = slotWidth * index + slotWidth / 2f
                val left = centerX - barWidth / 2f

                // Track background
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.45f),
                    topLeft = Offset(left, 4.dp.toPx()),
                    size = Size(barWidth, chartHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )

                if (kicks > 0) {
                    val ratio = (kicks.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                    val h = chartHeight * ratio
                    drawRoundRect(
                        color = if (kicks >= 10) goalColor else barColor,
                        topLeft = Offset(left, chartHeight - h + 4.dp.toPx()),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            days.forEach { (key, label, kicks) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$kicks",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (key == todayKey) FontWeight.Bold else FontWeight.Normal,
                        color = if (key == todayKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (key == todayKey) todayLabel else label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (key == todayKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun KickSessionHistoryCard(
    journey: PregnancyJourney,
    session: KickSession,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var expanded by remember { mutableStateOf(false) }
    val strength = session.parsedStrength()

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                            .background(
                                if (session.targetReached) SageSecondary.copy(alpha = 0.16f)
                                else LotusPink.copy(alpha = 0.16f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${session.kickCount}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (session.targetReached) SageSecondary else LotusPink
                        )
                    }
                    Column {
                        Text(
                            text = formatDateKeyReadable(session.dateKey),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${formatMillisShortTime(session.startedAtMillis)} – ${formatMillisShortTime(session.endedAtMillis)} • ${formatDurationReadable(session.durationSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_kick_session_${session.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete kick session",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Badges row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = strength.localizedLabel(ext),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (session.targetReached) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SageSecondary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = ext.kickGoalBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = SageSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (session.recordedByName.isNotBlank()) {
                    Text(
                        text = "${ext.byPrefix} ${LocalParentNames.current.identityByName(session.recordedByName, journey)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (session.note.isNotBlank()) {
                Text(
                    text = session.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (session.kickTimestampsMillis.isNotEmpty()) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("toggle_kick_timestamps_${session.id}")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (expanded) ext.kickHideTimestamps else String.format(ext.kickViewTimestamps, session.kickTimestampsMillis.size),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        session.kickTimestampsMillis.forEachIndexed { idx, ts ->
                            val gapSec = if (idx == 0) 0L else ((ts - session.kickTimestampsMillis[idx - 1]) / 1000L).coerceAtLeast(0L)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${ext.kickWord} #${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (idx == 0) {
                                        formatMillisTimeWithSeconds(ts)
                                    } else {
                                        "${formatMillisTimeWithSeconds(ts)}  (+${formatIntervalShort(gapSec)})"
                                    },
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
}

private fun formatDurationMmSs(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun formatDurationReadable(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val mins = safe / 60L
    val secs = safe % 60L
    return when {
        mins >= 60L -> "${mins / 60L}h ${mins % 60L}m"
        mins > 0L -> "${mins}m ${secs}s"
        else -> "${secs}s"
    }
}

private fun formatIntervalShort(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    return if (safe >= 60L) {
        "${safe / 60L}m ${safe % 60L}s"
    } else {
        "${safe}s"
    }
}

private fun formatMillisShortTime(millis: Long): String {
    if (millis <= 0L) return "--:--"
    return SimpleDateFormat("hh:mm a", Locale.US).format(Date(millis))
}

private fun formatMillisTimeWithSeconds(millis: Long): String {
    if (millis <= 0L) return "--:--:--"
    return SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(millis))
}
