package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyHealthLog
import com.example.data.model.MaternalMood
import com.example.data.model.PrenatalTablet
import com.example.data.model.UserProfile
import com.example.data.model.dateKeyDaysAgo
import com.example.data.model.formatDateKeyReadable
import com.example.i18n.ExtendedStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.localizedLabel
import com.example.i18n.withParentNames
import com.example.ui.theme.CalmWaterTeal
import com.example.ui.theme.LotusPink
import com.example.wellness.WarmHapticEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter {
    ALL,
    TABLETS,
    HEALTH;

    fun localizedLabel(ext: ExtendedStrings): String = when (this) {
        ALL -> ext.historyAllDays
        TABLETS -> ext.historyTabletsLog
        HEALTH -> ext.historyHealthVitals
    }
}

@Composable
fun HistoryScreen(
    profile: UserProfile,
    healthLogs: List<DailyHealthLog>,
    tablets: List<PrenatalTablet>,
    haptics: WarmHapticEngine,
    isGuestMode: Boolean,
    onAddToDay: (dateKey: String, sleepHours: Double?, mood: MaternalMood?) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedStrings.current
    var addingSleepTo by remember { mutableStateOf<String?>(null) }
    var addingMoodTo by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    val sortedLogs = remember(healthLogs) { healthLogs.sortedByDescending { it.dateKey } }
    val last7Days = remember(sortedLogs) {
        val byDate = sortedLogs.associateBy { it.dateKey }
        (6 downTo 0).map { ago ->
            val key = dateKeyDaysAgo(ago)
            key to byDate[key]
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Summary & 7-Day Adherence Overview
            item {
                HistoryOverviewCard(
                    logs = sortedLogs,
                    last7Days = last7Days,
                    scheduledTabletCount = tablets.size,
                    isGuestMode = isGuestMode
                )
            }

            // 2. Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryFilter.entries.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                filter = option
                            },
                            label = { Text(option.localizedLabel(ext)) },
                            modifier = Modifier.testTag("history_filter_${option.name.lowercase()}")
                        )
                    }
                }
            }

            if (sortedLogs.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(ext.historyEmptyTitle, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = ext.historyEmptySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(sortedLogs, key = { it.dateKey }) { log ->
                    DailyHistoryCard(
                        log = log,
                        scheduledTabletCount = tablets.size,
                        filter = filter,
                        onAddSleep = { addingSleepTo = log.dateKey },
                        onAddMood = { addingMoodTo = log.dateKey }
                    )
                }
            }
        }
    }

    addingSleepTo?.let { dateKey ->
        SleepHoursDialog(
            onSave = { hours ->
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                onAddToDay(dateKey, hours, null)
                addingSleepTo = null
            },
            onDismiss = { addingSleepTo = null }
        )
    }
    addingMoodTo?.let { dateKey ->
        MoodDialog(
            selected = null,
            onSelect = { mood ->
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                onAddToDay(dateKey, null, mood)
                addingMoodTo = null
            },
            onDismiss = { addingMoodTo = null }
        )
    }
}

@Composable
private fun HistoryOverviewCard(
    logs: List<DailyHealthLog>,
    last7Days: List<Pair<String, DailyHealthLog?>>,
    scheduledTabletCount: Int,
    isGuestMode: Boolean
) {
    val ext = LocalExtendedStrings.current
    val recent7Logs = remember(last7Days) { last7Days.mapNotNull { it.second } }
    val avgWater = if (recent7Logs.isEmpty()) 0.0 else recent7Logs.map { it.waterGlasses }.average()
    val totalKicks = recent7Logs.sumOf { it.kickCount }
    val totalTabletDoses = recent7Logs.sumOf { it.takenTabletNames.size }
    val totalCalmMins = recent7Logs.sumOf { it.screenFreeMinutes }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Daily history",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Daily Care History",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isGuestMode) {
                                "${logs.size} days saved locally • Sign in to keep forever in cloud"
                            } else {
                                "${logs.size} days preserved & synced for Maa, Paa, and OB visits".withParentNames(LocalParentNames.current)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }

                // 7-day mini adherence dots
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ext.history7DaySummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            last7Days.forEach { (dateKey, dayLog) ->
                                val dayLetter = remember(dateKey) { dayInitialFromKey(dateKey) }
                                val tabCount = dayLog?.takenTabletNames?.size ?: 0
                                val hasAnyActivity = dayLog != null && (
                                    tabCount > 0 || dayLog.waterGlasses > 0 || dayLog.kickCount > 0 || dayLog.screenFreeMinutes > 0
                                )
                                val fullTablets = scheduledTabletCount > 0 && tabCount >= scheduledTabletCount
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    fullTablets -> MaterialTheme.colorScheme.secondary
                                                    hasAnyActivity -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (tabCount > 0) "$tabCount" else if (hasAnyActivity) "•" else "–",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (hasAnyActivity || fullTablets) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = dayLetter,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 compact 7-day totals
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatPill(
                        label = ext.historyTabletDoses,
                        value = "$totalTabletDoses",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = ext.historyAvgWater,
                        value = String.format(Locale.US, "%.1f", avgWater),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = ext.historyTotalKicks,
                        value = "$totalKicks",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatPill(
                        label = ext.historyCalmMins,
                        value = "${totalCalmMins}${ext.minShort}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyHistoryCard(
    log: DailyHealthLog,
    scheduledTabletCount: Int,
    filter: HistoryFilter,
    onAddSleep: () -> Unit,
    onAddMood: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val mood = log.parsedMood()
    val sleepHours = log.enteredSleepHours()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_day_${log.dateKey}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Date & Mood header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDateKeyReadable(log.dateKey),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (mood != null) Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = mood.localizedLabel(ext),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Health & Vitals Row
            if (filter == HistoryFilter.ALL || filter == HistoryFilter.HEALTH) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricChip(
                        icon = Icons.Filled.WaterDrop,
                        text = "${log.waterGlasses} ${ext.historyAvgWater}",
                        tint = CalmWaterTeal
                    )
                    MetricChip(
                        icon = Icons.Filled.Favorite,
                        text = "${log.kickCount} ${ext.historyTotalKicks}",
                        tint = LotusPink
                    )
                    if (sleepHours != null) {
                        MetricChip(
                            icon = Icons.Filled.Bedtime,
                            text = "$sleepHours${ext.hrsShort} ${ext.historySleep}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    MetricChip(
                        icon = Icons.Filled.SelfImprovement,
                        text = "${log.screenFreeMinutes}${ext.minShort} ${ext.historyCalmMins}",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    log.weightKg?.let { kg ->
                        MetricChip(
                            icon = Icons.Filled.MonitorHeart,
                            text = "${ext.historyWeight}: ${String.format(Locale.US, "%.1f", kg)} kg",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    log.bloodPressure?.takeIf { it.isNotBlank() }?.let { bp ->
                        MetricChip(
                            icon = Icons.Filled.MonitorHeart,
                            text = "${ext.historyBloodPressure}: $bp",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            if (filter != HistoryFilter.TABLETS) {
                if (sleepHours == null) {
                    NotAddedRow(Icons.Filled.Bedtime, ext.historySleep, "history_add_sleep_${log.dateKey}", onAddSleep)
                }
                if (mood == null) {
                    NotAddedRow(Icons.Filled.Mood, care.mood, "history_add_mood_${log.dateKey}", onAddMood)
                }
            }

            // Tablets Taken Section
            if (filter == HistoryFilter.ALL || filter == HistoryFilter.TABLETS) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val takenCount = log.takenTabletNames.size
                        val headerText = if (scheduledTabletCount > 0) {
                            "${ext.historyTabletsTaken} ($takenCount/$scheduledTabletCount)"
                        } else {
                            "${ext.historyTabletsTaken} ($takenCount)"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Medication,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = headerText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (log.takenTabletNames.isEmpty()) {
                            Text(
                                text = if (log.vitaminsTaken) "Prenatal vitamins marked taken" else "No tablets marked taken on this day",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                log.takenTabletNames.forEach { tabletName ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = tabletName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Completed Daily Routines Section
            if (filter == HistoryFilter.ALL && log.completedRoutineTitles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TaskAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${ext.historyRoutinesDone} (${log.completedRoutineTitles.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    log.completedRoutineTitles.forEach { routine ->
                        Text(
                            text = "• $routine",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotAddedRow(icon: ImageVector, label: String, testTag: String, onAdd: () -> Unit) {
    val care = LocalCareStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = care.notAdded,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FilledTonalButton(onClick = onAdd, modifier = Modifier.testTag(testTag)) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(care.add)
        }
    }
}

@Composable
private fun MetricChip(
    icon: ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun dayInitialFromKey(dateKey: String): String {
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: Date()
        SimpleDateFormat("EE", Locale.US).format(parsed).take(2)
    } catch (_: Exception) {
        "•"
    }
}
