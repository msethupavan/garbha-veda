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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.CalmSoundCue
import com.example.data.model.PrenatalTablet
import com.example.data.model.TabletInfo
import com.example.data.model.TabletMeal
import com.example.data.model.TabletMealTiming
import com.example.data.model.UserProfile
import com.example.data.model.formatTime12Hour
import com.example.data.model.meal
import com.example.data.model.minuteOfDay
import com.example.data.model.ownNotes
import com.example.data.model.timingClash
import com.example.data.model.whenToTake
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.wellness.CalmReminderScheduler
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import com.example.wellness.syncTabletAlarms
import java.util.Calendar

private fun TabletMeal.icon(): ImageVector = when (this) {
    TabletMeal.EARLY_MORNING, TabletMeal.BREAKFAST -> Icons.Filled.WbSunny
    TabletMeal.LUNCH -> Icons.Filled.LightMode
    TabletMeal.DINNER -> Icons.Filled.WbTwilight
    TabletMeal.BEDTIME -> Icons.Filled.Bedtime
}

private data class TabletPreset(
    val label: String,
    val name: String,
    val dosage: String,
    val meal: TabletMeal,
    val cue: CalmSoundCue
)

private val COMMON_PRENATAL_PRESETS = listOf(
    // Core routine supplements (MoHFW / ICMR / FOGSI guidelines)
    TabletPreset("Folic Acid", "Folic Acid", "1 tablet", TabletMeal.BREAKFAST, CalmSoundCue.CHIMES),
    TabletPreset("Iron", "Iron + Vitamin C", "1 tablet", TabletMeal.DINNER, CalmSoundCue.RAIN),
    TabletPreset("Calcium + D3", "Calcium + Vitamin D3", "1 tablet", TabletMeal.LUNCH, CalmSoundCue.BREEZE),
    TabletPreset("Vitamin D3", "Vitamin D3", "1 capsule", TabletMeal.BREAKFAST, CalmSoundCue.BREEZE),
    TabletPreset("Vitamin B12", "Vitamin B12", "1 tablet", TabletMeal.BREAKFAST, CalmSoundCue.CHIMES),
    TabletPreset("Prenatal Multi", "Prenatal Multivitamin", "1 tablet", TabletMeal.BREAKFAST, CalmSoundCue.CHIMES),
    TabletPreset("Omega-3 DHA", "Omega-3 DHA", "1 capsule", TabletMeal.LUNCH, CalmSoundCue.RIVER),
    TabletPreset("Protein Powder", "Prenatal Protein", "1 scoop", TabletMeal.BREAKFAST, CalmSoundCue.BREEZE),
    // Common symptom & doctor-prescribed options
    TabletPreset("Thyroid", "Thyroxine (Thyroid)", "1 tablet", TabletMeal.EARLY_MORNING, CalmSoundCue.CHIMES),
    TabletPreset("Progesterone", "Progesterone", "1 tablet", TabletMeal.BEDTIME, CalmSoundCue.RAIN),
    TabletPreset("Nausea (Dox+B6)", "Doxylamine + Vitamin B6", "1 tablet", TabletMeal.BEDTIME, CalmSoundCue.RAIN),
    TabletPreset("Vitamin B6", "Vitamin B6 (Pyridoxine)", "1 tablet", TabletMeal.BREAKFAST, CalmSoundCue.CHIMES),
    TabletPreset("Magnesium", "Magnesium", "1 tablet", TabletMeal.BEDTIME, CalmSoundCue.RIVER),
    TabletPreset("Low-Dose Aspirin", "Low-Dose Aspirin 75mg", "1 tablet", TabletMeal.DINNER, CalmSoundCue.RAIN),
    TabletPreset("L-Arginine", "L-Arginine", "1 sachet", TabletMeal.BREAKFAST, CalmSoundCue.RIVER)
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
    val ext = LocalExtendedStrings.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTablet by remember { mutableStateOf<PrenatalTablet?>(null) }
    var infoTablet by remember { mutableStateOf<PrenatalTablet?>(null) }
    var retimingGroup by remember { mutableStateOf<List<PrenatalTablet>?>(null) }
    var tipDismissed by rememberSaveable { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(CalmReminderScheduler.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onShowMessage("Tablet reminders are on, with one gentle alert for each time of day.")
        } else {
            onShowMessage("Tablets remain saved here; enable notifications anytime in settings for alerts.")
        }
    }

    // One reminder for each time of day, including tablets the partner added
    LaunchedEffect(tablets, hasNotifPermission) {
        if (hasNotifPermission && tablets.isNotEmpty()) {
            syncTabletAlarms(context, tablets, startNew = true)
        }
    }

    val takenCount = remember(tablets) { tablets.count { it.takenToday() } }
    val nextPending = remember(tablets) { tablets.firstOrNull { !it.takenToday() } }
    val grouped = remember(tablets) { tablets.groupBy { it.minuteOfDay() }.toSortedMap().values.toList() }
    val tip = remember(tablets) {
        val known = tablets.mapNotNull { TabletInfo.forName(it.name) }.distinct()
        if (known.isEmpty()) null else known[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % known.size]
    }
    val tipVisible = tip != null && !tipDismissed

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = if (tipVisible) 200.dp else 96.dp),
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
                                text = ext.tabletsEmptyTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = ext.tabletsEmptySubtitle,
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
                                Text(ext.tabletsAddFirst)
                            }
                        }
                    }
                }
            } else {
                grouped.forEach { group ->
                    item(key = "header_${group.first().minuteOfDay()}") {
                        MealReminderHeader(
                            tablets = group,
                            onChangeTime = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                retimingGroup = group
                            },
                            onToggleReminder = { enabled ->
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !CalmReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                group.filter { it.reminderEnabled != enabled }
                                    .forEach { onToggleTabletReminder(it, enabled) }
                            }
                        )
                    }

                    items(group, key = { it.id }) { tablet ->
                        TabletScheduleCard(
                            tablet = tablet,
                            leftOutOfReminder = !tablet.reminderEnabled && group.any { it.reminderEnabled },
                            clash = timingClash(tablet.name, tablet.minuteOfDay(), tablets - tablet),
                            onShowInfo = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                infoTablet = tablet
                            },
                            onToggleTaken = {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                                onToggleTabletTaken(tablet)
                            },
                            onEdit = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                editingTablet = tablet
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeleteTablet(tablet.id)
                            }
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tip != null && tipVisible) {
                FloatingTabletTip(text = tip.tip, onDismiss = { tipDismissed = true })
            }
            ExtendedFloatingActionButton(
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    showAddDialog = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(ext.tabletsAdd) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_tablet_fab")
            )
        }
    }

    if (showAddDialog) {
        AddEditTabletDialog(
            existing = null,
            otherTablets = tablets,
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
            otherTablets = tablets - tab,
            onSave = { name, dosage, mealTiming, hour, minute, notes, cue ->
                val timeLabel = formatTime12Hour(hour, minute)
                onUpdateTablet(tab.id, name, dosage, mealTiming, timeLabel, hour, minute, notes, cue)
                editingTablet = null
            },
            onDismiss = { editingTablet = null }
        )
    }

    infoTablet?.let { tablet ->
        TabletInfoDialog(
            name = tablet.name,
            ownNote = tablet.ownNotes(),
            onEditNote = {
                infoTablet = null
                editingTablet = tablet
            },
            onDismiss = { infoTablet = null }
        )
    }

    retimingGroup?.let { group ->
        ReminderTimePickerDialog(
            initialHour = group.first().hourOfDay.toInt(),
            initialMinute = group.first().minuteOfHour.toInt(),
            onConfirm = { hour, minute ->
                val meal = TabletMeal.forHour(hour)
                group.forEach { tab ->
                    val timing = if (meal == tab.meal()) tab.parsedMealTiming() else meal.foodTimingFrom(tab.parsedMealTiming())
                    onUpdateTablet(
                        tab.id, tab.name, tab.dosage, timing, formatTime12Hour(hour, minute),
                        hour, minute, tab.ownNotes(), tab.parsedSoundCue()
                    )
                }
                retimingGroup = null
            },
            onDismiss = { retimingGroup = null }
        )
    }
}

/** "Morning tablets" with the one time and reminder switch its tablets share. */
@Composable
private fun MealReminderHeader(
    tablets: List<PrenatalTablet>,
    onChangeTime: () -> Unit,
    onToggleReminder: (Boolean) -> Unit
) {
    val ext = LocalExtendedStrings.current
    val meal = tablets.first().meal()
    val reminderOn = tablets.any { it.reminderEnabled }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = meal.icon(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = meal.localizedLabel(ext),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = when {
                    !reminderOn -> "Reminder off"
                    tablets.size == 1 -> "One reminder"
                    else -> "One reminder for ${tablets.size} tablets"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(
            onClick = onChangeTime,
            modifier = Modifier.testTag("change_meal_time_${tablets.first().minuteOfDay()}")
        ) {
            Icon(Icons.Filled.AccessTime, contentDescription = ext.change, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(tablets.first().timeLabel)
        }
        Switch(
            checked = reminderOn,
            onCheckedChange = onToggleReminder,
            thumbContent = {
                Icon(
                    imageVector = if (reminderOn) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                    contentDescription = "${meal.reminderTitle} reminder",
                    modifier = Modifier.size(14.dp)
                )
            },
            modifier = Modifier.testTag("toggle_meal_reminder_${tablets.first().minuteOfDay()}")
        )
    }
}

@Composable
private fun FloatingTabletTip(text: String, onDismiss: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("floating_tablet_tip")
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${LocalExtendedStrings.current.tabletsHelpfulTip}: $text",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close tip",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** [onEditNote] is null while the tablet is still being added. */
@Composable
private fun TabletInfoDialog(
    name: String,
    ownNote: String,
    onEditNote: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val info = TabletInfo.forName(name)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(info?.title ?: name, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (ownNote.isNotBlank()) InfoSection(ext.tabletsNotesLabel, ownNote)
                if (info != null) {
                    InfoSection(ext.tabletsWhyItHelps, info.why)
                    InfoSection(ext.tabletsWhenToTake, info.whenToTake)
                    InfoSection(ext.tabletsHelpfulTip, info.tip)
                    InfoSection(ext.tabletsSideEffects, info.sideEffects)
                    Text(
                        text = ext.tabletsDoctorNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (ownNote.isBlank()) {
                    Text(ext.tabletsEmptySubtitle)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(ext.ok) } },
        dismissButton = {
            if (onEditNote != null) {
                TextButton(onClick = onEditNote) { Text(ext.edit) }
            }
        }
    )
}

@Composable
private fun InfoSection(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium)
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
    val ext = LocalExtendedStrings.current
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
                                contentDescription = ext.tabletsInfoTitle,
                                tint = if (allTaken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = ext.tabletsInfoTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = when {
                                    totalCount == 0 -> ext.tabletsEmptyTitle
                                    allTaken -> ext.tabletsAllDone
                                    else -> "$takenCount/$totalCount • ${ext.tabletsTakenToday}"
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
                                text = "${ext.tabletsNextPrefix}: ${nextPending.name} • ${nextPending.timeLabel} (${nextPending.parsedMealTiming().localizedLabel(ext)})",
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
                                    text = ext.tabletsEnableAlerts,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Text(
                                text = ext.ok,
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
    leftOutOfReminder: Boolean,
    clash: String?,
    onShowInfo: () -> Unit,
    onToggleTaken: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val taken = tablet.takenToday()
    val ownNote = tablet.ownNotes()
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
                        contentDescription = if (taken) ext.tabletsTakenToday else ext.tabletsMarkTaken,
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
                                text = tablet.parsedMealTiming().localizedLabel(ext),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onShowInfo,
                    modifier = Modifier.testTag("tablet_info_${tablet.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "About ${tablet.name}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (clash != null) {
                Text(
                    text = clash,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (ownNote.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ownNote,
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
                    text = if (taken) ext.tabletsTakenToday else if (leftOutOfReminder) ext.tabletsMarkTaken else "",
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
                            contentDescription = "Edit tablet",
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
    otherTablets: List<PrenatalTablet>,
    onSave: (String, String, TabletMealTiming, Int, Int, String, CalmSoundCue) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dosage by remember { mutableStateOf(existing?.dosage ?: "1 tablet") }
    var mealTiming by remember { mutableStateOf(existing?.parsedMealTiming() ?: TabletMealTiming.AFTER_MEAL) }
    var hour by remember { mutableIntStateOf(existing?.hourOfDay?.toInt() ?: 8) }
    var minute by remember { mutableIntStateOf(existing?.minuteOfHour?.toInt() ?: 30) }
    var notes by remember { mutableStateOf(existing?.ownNotes() ?: "") }
    var showNotes by remember { mutableStateOf(notes.isNotBlank()) }
    var mealChosen by remember { mutableStateOf(existing != null) }
    var showInfo by remember { mutableStateOf(false) }
    var soundCue by remember { mutableStateOf(existing?.parsedSoundCue() ?: CalmSoundCue.CHIMES) }

    val meal = TabletMeal.forHour(hour)
    val info = TabletInfo.forName(name)
    val sharing = otherTablets.filter { it.minuteOfDay() == hour * 60 + minute }
    val clash = timingClash(name, hour * 60 + minute, otherTablets)

    fun setTime(newHour: Int, newMinute: Int) {
        val newMeal = TabletMeal.forHour(newHour)
        if (newMeal != meal) mealTiming = newMeal.foodTimingFrom(mealTiming)
        hour = newHour
        minute = newMinute
    }

    // Joins the reminder already used for that meal, if there is one
    fun chooseMeal(newMeal: TabletMeal) {
        val same = otherTablets.firstOrNull { it.meal() == newMeal }
        setTime(
            same?.hourOfDay?.toInt() ?: newMeal.defaultHour,
            same?.minuteOfHour?.toInt() ?: newMeal.defaultMinute
        )
    }

    LaunchedEffect(Unit) {
        if (existing == null) chooseMeal(TabletMeal.BREAKFAST)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) ext.tabletsAdd else ext.tabletsEdit,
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
                        text = "Common prenatal tablets (tap to fill, swipe for more)",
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
                                    if (!mealChosen) chooseMeal(preset.meal)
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
                    label = { Text(ext.tabletsNameLabel) },
                    placeholder = { Text("e.g., Folic Acid 5mg, Iron, Thyroid") },
                    trailingIcon = if (info == null) null else {
                        {
                            IconButton(onClick = { showInfo = true }) {
                                Icon(Icons.Outlined.Info, contentDescription = "About ${info.title}")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_name_input")
                )

                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it.take(40) },
                    label = { Text(ext.tabletsDosageLabel) },
                    placeholder = { Text("e.g., 1 tablet, 500 mg") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_dosage_input")
                )

                Text(ext.tabletsWhenToTake, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TabletMeal.entries.forEach { option ->
                        FilterChip(
                            selected = meal == option,
                            onClick = {
                                mealChosen = true
                                if (option != meal) chooseMeal(option)
                            },
                            label = { Text(option.localizedLabel(ext)) },
                            modifier = Modifier.testTag("tablet_meal_${option.name.lowercase()}")
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (meal.foodOptions() + mealTiming).distinct().forEach { option ->
                        FilterChip(
                            selected = mealTiming == option,
                            onClick = { mealTiming = option },
                            label = { Text(option.localizedLabel(ext)) }
                        )
                    }
                }

                ReminderTimeField(
                    hour = hour,
                    minute = minute,
                    onTimeChange = { newHour, newMinute ->
                        mealChosen = true
                        setTime(newHour, newMinute)
                    },
                    modifier = Modifier.testTag("tablet_time_button")
                )
                if (sharing.isNotEmpty()) {
                    Text(
                        text = "Shares one reminder with ${sharing.joinToString { it.name }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (clash != null) {
                    Text(text = clash, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                if (showNotes) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(200) },
                        label = { Text(ext.tabletsNotesLabel) },
                        placeholder = { Text(ext.optional) },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tablet_notes_input")
                    )
                } else {
                    TextButton(
                        onClick = { showNotes = true },
                        modifier = Modifier.testTag("tablet_add_note_button")
                    ) { Text(ext.tabletsNotesLabel) }
                }

                Text(ext.soundCueLabel, style = MaterialTheme.typography.labelMedium)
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
                            label = { Text(cue.localizedLabel(ext)) }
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
                Text(if (existing == null) ext.tabletsSave else ext.done)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )

    if (showInfo) {
        TabletInfoDialog(
            name = name,
            ownNote = "",
            onEditNote = null,
            onDismiss = { showInfo = false }
        )
    }
}
