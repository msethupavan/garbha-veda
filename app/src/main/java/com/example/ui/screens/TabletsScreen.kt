package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CalmSoundCue
import com.example.data.model.PrenatalTablet
import com.example.data.model.TabletMealTiming
import com.example.data.model.UserProfile
import com.example.data.model.formatTime12Hour
import com.example.wellness.AlarmGroup
import com.example.wellness.CalmReminderScheduler
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

private enum class DaySlot(val title: String, val subtitle: String, val icon: ImageVector) {
    MORNING("Morning", "Before 12:00 PM", Icons.Filled.WbSunny),
    AFTERNOON("Afternoon", "12:00 PM – 5:00 PM", Icons.Filled.LightMode),
    EVENING("Evening", "5:00 PM – 9:00 PM", Icons.Filled.WbTwilight),
    NIGHT("Night", "9:00 PM onwards", Icons.Filled.Bedtime)
}

private fun daySlotForHour(hour: Long): DaySlot = when {
    hour < 12L -> DaySlot.MORNING
    hour < 17L -> DaySlot.AFTERNOON
    hour < 21L -> DaySlot.EVENING
    else -> DaySlot.NIGHT
}

internal fun tabletRequestCode(tabletId: String): Int = ("tablet_$tabletId").hashCode()

private data class TabletPreset(
    val label: String,
    val name: String,
    val dosage: String,
    val timing: TabletMealTiming,
    val hour: Int,
    val minute: Int,
    val notes: String,
    val cue: CalmSoundCue
)

private val COMMON_PRENATAL_PRESETS = listOf(
    TabletPreset("Folic Acid", "Folic Acid 5mg", "1 tablet", TabletMealTiming.AFTER_MEAL, 8, 30, "After breakfast for healthy baby development", CalmSoundCue.CHIMES),
    TabletPreset("Iron", "Iron + Vitamin C", "1 tablet", TabletMealTiming.AFTER_MEAL, 21, 0, "Take with water/citrus; keep 2 hrs away from Calcium", CalmSoundCue.RAIN),
    TabletPreset("Calcium + D3", "Calcium + Vitamin D3", "1 tablet", TabletMealTiming.AFTER_MEAL, 14, 0, "After lunch; avoid taking together with Iron", CalmSoundCue.BREEZE),
    TabletPreset("Thyroid", "Thyroxine (Thyroid)", "1 tablet", TabletMealTiming.EMPTY_STOMACH, 6, 30, "Take 30–45 min before morning tea or food", CalmSoundCue.CHIMES),
    TabletPreset("Omega-3 DHA", "Omega-3 DHA", "1 capsule", TabletMealTiming.AFTER_MEAL, 13, 30, "Supports baby's brain & eye growth", CalmSoundCue.RIVER),
    TabletPreset("Progesterone", "Progesterone", "1 tablet", TabletMealTiming.BEDTIME, 22, 0, "Take before sleep as advised by doctor", CalmSoundCue.RAIN)
)

@Composable
fun TabletsScreen(
    profile: UserProfile,
    tablets: List<PrenatalTablet>,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onAddTablet: (String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onUpdateTablet: (String, String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onToggleTabletTaken: (PrenatalTablet) -> Unit,
    onToggleTabletReminder: (PrenatalTablet, Boolean) -> Unit,
    onDeleteTablet: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTablet by remember { mutableStateOf<PrenatalTablet?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(CalmReminderScheduler.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            tablets.filter { it.reminderEnabled }.forEach { tab ->
                CalmReminderScheduler.scheduleDailyCalmReminder(
                    context = context,
                    requestCode = tabletRequestCode(tab.id),
                    title = "Time for ${tab.name} (${tab.dosage})",
                    body = "${tab.parsedMealTiming().label}${if (tab.notes.isNotBlank()) " • ${tab.notes}" else ""}",
                    hourOfDay = tab.hourOfDay.toInt(),
                    minuteOfHour = tab.minuteOfHour.toInt(),
                    group = AlarmGroup.TABLET
                )
            }
            onShowMessage("Tablet reminders active — gentle vibration pulses at each scheduled time.")
        } else {
            onShowMessage("Tablets remain saved here; enable notifications anytime in settings for alerts.")
        }
    }

    // Keep system reminders synced with any newly synced tablets (e.g., added by partner)
    LaunchedEffect(tablets, hasNotifPermission) {
        if (hasNotifPermission) {
            tablets.forEach { tab ->
                // Versions up to 6.0 also set a second alarm when a tablet was added; clear it
                CalmReminderScheduler.cancelReminder(
                    context, tabletRequestCode("${tab.name}_${tab.hourOfDay}_${tab.minuteOfHour}")
                )
                if (tab.reminderEnabled) {
                    CalmReminderScheduler.scheduleDailyCalmReminder(
                        context = context,
                        requestCode = tabletRequestCode(tab.id),
                        title = "Time for ${tab.name} (${tab.dosage})",
                        body = "${tab.parsedMealTiming().label}${if (tab.notes.isNotBlank()) " • ${tab.notes}" else ""}",
                        hourOfDay = tab.hourOfDay.toInt(),
                        minuteOfHour = tab.minuteOfHour.toInt(),
                        group = AlarmGroup.TABLET
                    )
                } else {
                    CalmReminderScheduler.cancelReminder(context, tabletRequestCode(tab.id))
                }
            }
        }
    }

    val takenCount = remember(tablets) { tablets.count { it.takenToday() } }
    val nextPending = remember(tablets) { tablets.firstOrNull { !it.takenToday() } }
    val grouped = remember(tablets) {
        DaySlot.entries.mapNotNull { slot ->
            val itemsInSlot = tablets.filter { daySlotForHour(it.hourOfDay) == slot }
            if (itemsInSlot.isEmpty()) null else slot to itemsInSlot
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Daily Tablet Progress Hero Card
            item {
                TabletProgressHeroCard(
                    totalCount = tablets.size,
                    takenCount = takenCount,
                    nextPending = nextPending,
                    hasNotifPermission = hasNotifPermission,
                    onRequestPermission = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }

            if (tablets.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Medication,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "Note Your Daily Tablets",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Add Folic Acid, Iron, Calcium, Thyroid, or any doctor-prescribed tablet with its exact timing so the app gently reminds you each day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilledTonalButton(
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    showAddDialog = true
                                },
                                modifier = Modifier.testTag("empty_add_tablet_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Add First Tablet")
                            }
                        }
                    }
                }
            } else {
                grouped.forEach { (slot, slotTablets) ->
                    item(key = "header_${slot.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = slot.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = slot.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "• ${slot.subtitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(slotTablets, key = { it.id }) { tablet ->
                        TabletScheduleCard(
                            tablet = tablet,
                            onToggleTaken = {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                                onToggleTabletTaken(tablet)
                            },
                            onToggleReminder = { enabled ->
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !CalmReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                if (enabled) {
                                    CalmReminderScheduler.scheduleDailyCalmReminder(
                                        context = context,
                                        requestCode = tabletRequestCode(tablet.id),
                                        title = "Time for ${tablet.name} (${tablet.dosage})",
                                        body = "${tablet.parsedMealTiming().label}${if (tablet.notes.isNotBlank()) " • ${tablet.notes}" else ""}",
                                        hourOfDay = tablet.hourOfDay.toInt(),
                                        minuteOfHour = tablet.minuteOfHour.toInt(),
                                        group = AlarmGroup.TABLET
                                    )
                                } else {
                                    CalmReminderScheduler.cancelReminder(context, tabletRequestCode(tablet.id))
                                }
                                onToggleTabletReminder(tablet, enabled)
                            },
                            onEdit = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                editingTablet = tablet
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                CalmReminderScheduler.cancelReminder(context, tabletRequestCode(tablet.id))
                                onDeleteTablet(tablet.id)
                            }
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                showAddDialog = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Add Tablet") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_tablet_fab")
        )
    }

    if (showAddDialog) {
        AddEditTabletDialog(
            existing = null,
            onSave = { name, dosage, mealTiming, hour, minute, notes, cue ->
                val timeLabel = formatTime12Hour(hour, minute)
                onAddTablet(name, dosage, mealTiming, timeLabel, hour, minute, notes, cue)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !CalmReminderScheduler.hasNotificationPermission(context)
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    // The sync above sets the alarm once the new tablet appears in the list
                    hasNotifPermission = true
                }
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingTablet?.let { tab ->
        AddEditTabletDialog(
            existing = tab,
            onSave = { name, dosage, mealTiming, hour, minute, notes, cue ->
                val timeLabel = formatTime12Hour(hour, minute)
                onUpdateTablet(tab.id, name, dosage, mealTiming, timeLabel, hour, minute, notes, cue)
                if (tab.reminderEnabled && CalmReminderScheduler.hasNotificationPermission(context)) {
                    CalmReminderScheduler.scheduleDailyCalmReminder(
                        context = context,
                        requestCode = tabletRequestCode(tab.id),
                        title = "Time for $name ($dosage)",
                        body = "${mealTiming.label}${if (notes.isNotBlank()) " • $notes" else ""}",
                        hourOfDay = hour,
                        minuteOfHour = minute,
                        group = AlarmGroup.TABLET
                    )
                }
                editingTablet = null
            },
            onDismiss = { editingTablet = null }
        )
    }
}

@Composable
private fun TabletProgressHeroCard(
    totalCount: Int,
    takenCount: Int,
    nextPending: PrenatalTablet?,
    hasNotifPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    val progress = if (totalCount == 0) 0f else (takenCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    val allTaken = totalCount > 0 && takenCount == totalCount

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
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (allTaken) Icons.Filled.CheckCircle else Icons.Filled.Medication,
                                contentDescription = "Daily tablets progress",
                                tint = if (allTaken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Daily Tablets & Timings",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = when {
                                    totalCount == 0 -> "No tablets listed yet"
                                    allTaken -> "All $totalCount tablets taken today"
                                    else -> "$takenCount of $totalCount taken today • synced live"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                if (totalCount > 0) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (allTaken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        strokeCap = StrokeCap.Round
                    )
                }

                if (nextPending != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Next: ${nextPending.name} at ${nextPending.timeLabel} (${nextPending.parsedMealTiming().label})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onRequestPermission)
                            .testTag("enable_tablet_alerts_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tap to allow gentle tablet reminders",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Text(
                                text = "Allow",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletScheduleCard(
    tablet: PrenatalTablet,
    onToggleTaken: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val taken = tablet.takenToday()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (taken) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tablet_card_${tablet.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onToggleTaken,
                    modifier = Modifier.testTag("toggle_tablet_taken_${tablet.id}")
                ) {
                    Icon(
                        imageVector = if (taken) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = if (taken) "Marked taken today" else "Mark tablet taken",
                        tint = if (taken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = tablet.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (taken) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tablet.timeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tablet.dosage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = tablet.parsedMealTiming().label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Switch(
                    checked = tablet.reminderEnabled,
                    onCheckedChange = onToggleReminder,
                    thumbContent = {
                        Icon(
                            imageVector = if (tablet.reminderEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.testTag("toggle_tablet_alarm_${tablet.id}")
                )
            }

            if (tablet.notes.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tablet.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (taken) "Taken today" else if (tablet.reminderEnabled) "Gentle alert on" else "Reminder paused",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (taken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_tablet_${tablet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit tablet timing",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_tablet_${tablet.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete tablet",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEditTabletDialog(
    existing: PrenatalTablet?,
    onSave: (String, String, TabletMealTiming, Int, Int, String, CalmSoundCue) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dosage by remember { mutableStateOf(existing?.dosage ?: "1 tablet") }
    var mealTiming by remember { mutableStateOf(existing?.parsedMealTiming() ?: TabletMealTiming.AFTER_MEAL) }
    var hour by remember { mutableIntStateOf(existing?.hourOfDay?.toInt() ?: 8) }
    var minute by remember { mutableIntStateOf(existing?.minuteOfHour?.toInt() ?: 30) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var soundCue by remember { mutableStateOf(existing?.parsedSoundCue() ?: CalmSoundCue.CHIMES) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "Note a Prenatal Tablet" else "Edit Tablet Schedule",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existing == null) {
                    Text(
                        text = "Quick presets (tap to fill)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        COMMON_PRENATAL_PRESETS.forEach { preset ->
                            SuggestionChip(
                                onClick = {
                                    name = preset.name
                                    dosage = preset.dosage
                                    mealTiming = preset.timing
                                    hour = preset.hour
                                    minute = preset.minute
                                    notes = preset.notes
                                    soundCue = preset.cue
                                },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Tablet / Supplement Name *") },
                    placeholder = { Text("e.g., Folic Acid 5mg, Iron, Thyroid") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_name_input")
                )

                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it.take(40) },
                    label = { Text("Dosage") },
                    placeholder = { Text("e.g., 1 tablet, 500 mg") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_dosage_input")
                )

                // Timing Picker Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Reminder Time", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable(onClickLabel = "Change time", role = Role.Button) {
                                    showTimePicker = true
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("tablet_time_button"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = formatTime12Hour(hour, minute),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Change",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Early morning" to (6 to 30),
                                "Breakfast" to (8 to 30),
                                "Lunch" to (14 to 0),
                                "Night" to (21 to 0)
                            ).forEach { (slotLabel, hm) ->
                                FilterChip(
                                    selected = hour == hm.first && minute == hm.second,
                                    onClick = {
                                        hour = hm.first
                                        minute = hm.second
                                    },
                                    label = { Text("$slotLabel • ${formatTime12Hour(hm.first, hm.second)}") }
                                )
                            }
                        }
                    }
                }

                Text("When to Take", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TabletMealTiming.entries.forEach { option ->
                        FilterChip(
                            selected = mealTiming == option,
                            onClick = { mealTiming = option },
                            label = { Text(option.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text("Doctor's Note or Pairing Tip (optional)") },
                    placeholder = { Text("e.g., Keep 2 hrs gap from Calcium") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_notes_input")
                )

                Text("Gentle Reminder Cue", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CalmSoundCue.entries.forEach { cue ->
                        FilterChip(
                            selected = soundCue == cue,
                            onClick = { soundCue = cue },
                            label = { Text(cue.label.substringBefore(" ")) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name.trim(),
                            dosage.trim().ifBlank { "1 tablet" },
                            mealTiming,
                            hour,
                            minute,
                            notes.trim(),
                            soundCue
                        )
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_tablet_button")
            ) {
                Text(if (existing == null) "Save Tablet" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showTimePicker) {
        TabletTimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onConfirm = { newHour, newMinute ->
                hour = newHour
                minute = newMinute
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

/** Clock face by default, with a switch to typing the time. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabletTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    var typing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        // The clock is wider than the default dialog on small phones
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = { Text("Reminder Time", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (typing) TimeInput(state = state) else TimePicker(state = state)
                TextButton(onClick = { typing = !typing }) {
                    Text(if (typing) "Use the clock instead" else "Type the time instead")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(state.hour, state.minute) },
                modifier = Modifier.testTag("confirm_tablet_time_button")
            ) { Text("Set Time") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
