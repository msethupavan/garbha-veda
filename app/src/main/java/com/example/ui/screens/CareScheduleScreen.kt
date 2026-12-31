package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.KickSession
import com.example.data.model.KickStrength
import com.example.data.model.MaternalMood
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.formatTime12Hour
import com.example.i18n.AppStrings
import com.example.i18n.CareStrings
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.ui.CareData
import com.example.ui.LoadProblemCard
import com.example.ui.LoadProblemScreen
import com.example.ui.LoadStatus
import com.example.ui.LoadingScreen
import com.example.wellness.AlarmGroup
import com.example.wellness.CalmReminderScheduler
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

enum class CareSection { TOGETHER_SYNC, KICK_COUNTER, TABLETS, AYURVEDIC_DIET, PARTNER_LIST, HISTORY, DAILY_ROUTINES, DOCTOR_VISITS, DOCTOR_CALL }

private fun CareSection.title(strings: AppStrings, care: CareStrings): String = when (this) {
    CareSection.TOGETHER_SYNC -> strings.careTogetherSync
    CareSection.KICK_COUNTER -> strings.careKickCounter
    CareSection.TABLETS -> strings.careTablets
    CareSection.AYURVEDIC_DIET -> strings.careAyurvedicDiet
    CareSection.PARTNER_LIST -> strings.carePitasList
    CareSection.HISTORY -> strings.careHistory
    CareSection.DAILY_ROUTINES -> strings.careRoutines
    CareSection.DOCTOR_VISITS -> strings.careDoctorVisits
    CareSection.DOCTOR_CALL -> care.doctorTitle
}

/** The list this section is about. Without it the section has nothing to show. */
private fun CareSection.mainData(): CareData? = when (this) {
    CareSection.TABLETS -> CareData.TABLETS
    CareSection.PARTNER_LIST -> CareData.PARTNER_TASKS
    CareSection.HISTORY -> CareData.HEALTH
    CareSection.DAILY_ROUTINES -> CareData.REMINDERS
    CareSection.DOCTOR_VISITS -> CareData.APPOINTMENTS
    CareSection.TOGETHER_SYNC, CareSection.KICK_COUNTER, CareSection.AYURVEDIC_DIET, CareSection.DOCTOR_CALL -> null
}

/** Lists this section can work without, for now. */
private fun CareSection.otherData(): Set<CareData> = when (this) {
    CareSection.TOGETHER_SYNC -> setOf(
        CareData.REMINDERS, CareData.TABLETS, CareData.PARTNER_TASKS, CareData.MILESTONES, CareData.APPOINTMENTS
    )
    CareSection.KICK_COUNTER -> setOf(CareData.KICKS, CareData.HEALTH)
    else -> emptySet()
}

/** Shows the groups page when [selectedSection] is null. */
@Composable
fun CareScheduleScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    selectedSection: CareSection?,
    onSelectSection: (CareSection) -> Unit,
    onBack: () -> Unit,
    healthLogs: List<DailyHealthLog>,
    kickSessions: List<KickSession>,
    isGuestMode: Boolean,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    reminders: List<CareReminder>,
    appointments: List<DoctorAppointment>,
    milestones: List<MilestoneNote>,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    loadStatus: LoadStatus,
    onRetryLoading: () -> Unit,
    onAddToDay: (String, Double?, MaternalMood?) -> Unit,
    onSaveKickSession: (Long, Long, Long, Int, List<Long>, KickStrength, String) -> Unit,
    onDeleteKickSession: (String) -> Unit,
    onAddTablet: (String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onUpdateTablet: (String, String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onToggleTabletTaken: (PrenatalTablet) -> Unit,
    onToggleTabletReminder: (PrenatalTablet, Boolean) -> Unit,
    onDeleteTablet: (String) -> Unit,
    onAddPartnerTask: (String, PartnerTaskCategory, String, TaskAssignee) -> Unit,
    onTogglePartnerTask: (PartnerCareTask) -> Unit,
    onDeletePartnerTask: (String) -> Unit,
    onAddReminder: (String, String, Int, Int, ReminderCategory, CalmSoundCue) -> Unit,
    onToggleReminderDone: (CareReminder) -> Unit,
    onToggleReminderEnabled: (CareReminder, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onAddAppointment: (String, String, String, String, String, Long, String) -> Unit,
    onToggleAppointmentDone: (DoctorAppointment) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onAddMilestone: (String, String, Int, MilestoneCategory) -> Unit,
    onUpdateMilestone: (String, String, String, Int, MilestoneCategory) -> Unit,
    onToggleMilestoneDone: (MilestoneNote) -> Unit,
    onDeleteMilestone: (String) -> Unit,
    onSignInToSync: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    if (selectedSection == null) {
        CareHubScreen(
            journey = journey,
            healthLogs = healthLogs,
            tablets = tablets,
            partnerTasks = partnerTasks,
            reminders = reminders,
            appointments = appointments,
            loadStatus = loadStatus,
            onRetryLoading = onRetryLoading,
            onOpen = { section ->
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                onSelectSection(section)
            }
        )
        return
    }

    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showAddAppointmentDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onShowMessage("Calm gentle reminders enabled — soft vibration pulses and zero harsh beeps.")
        } else {
            onShowMessage("In-app reminders remain active even without system notifications.")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(start = 4.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onBack()
                },
                modifier = Modifier.testTag("care_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = care.back)
            }
            Text(
                text = selectedSection.title(strings, care),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
        }

        if (loadStatus.anyFailed(selectedSection.otherData())) {
            LoadProblemCard(
                onRetry = onRetryLoading,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        val mainData = selectedSection.mainData()
        if (mainData != null && !loadStatus.isReady(mainData)) {
            if (mainData in loadStatus.failed) {
                LoadProblemScreen(onRetry = onRetryLoading, modifier = Modifier.weight(1f))
            } else {
                LoadingScreen(modifier = Modifier.weight(1f))
            }
        } else when (selectedSection) {
            CareSection.TOGETHER_SYNC -> {
                SharedSyncScreen(
                    profile = profile,
                    journey = journey,
                    isGuestMode = isGuestMode,
                    reminders = reminders,
                    tablets = tablets,
                    partnerTasks = partnerTasks,
                    milestones = milestones,
                    appointments = appointments,
                    haptics = haptics,
                    soundEngine = soundEngine,
                    onToggleReminderDone = onToggleReminderDone,
                    onAddReminder = onAddReminder,
                    onDeleteReminder = onDeleteReminder,
                    onToggleTabletTaken = onToggleTabletTaken,
                    onAddPartnerTask = onAddPartnerTask,
                    onTogglePartnerTask = onTogglePartnerTask,
                    onDeletePartnerTask = onDeletePartnerTask,
                    onAddMilestone = onAddMilestone,
                    onUpdateMilestone = onUpdateMilestone,
                    onToggleMilestoneDone = onToggleMilestoneDone,
                    onDeleteMilestone = onDeleteMilestone,
                    onToggleAppointmentDone = onToggleAppointmentDone,
                    onDeleteAppointment = onDeleteAppointment,
                    onSignInToSync = onSignInToSync,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.KICK_COUNTER -> {
                KickCounterScreen(
                    profile = profile,
                    journey = journey,
                    healthLogs = healthLogs,
                    kickSessions = kickSessions,
                    isGuestMode = isGuestMode,
                    haptics = haptics,
                    soundEngine = soundEngine,
                    onSaveKickSession = onSaveKickSession,
                    onDeleteKickSession = onDeleteKickSession,
                    onOpenDoctorCall = { onSelectSection(CareSection.DOCTOR_CALL) },
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.TABLETS -> {
                TabletsScreen(
                    profile = profile,
                    tablets = tablets,
                    haptics = haptics,
                    soundEngine = soundEngine,
                    onAddTablet = onAddTablet,
                    onUpdateTablet = onUpdateTablet,
                    onToggleTabletTaken = onToggleTabletTaken,
                    onToggleTabletReminder = onToggleTabletReminder,
                    onDeleteTablet = onDeleteTablet,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.AYURVEDIC_DIET -> {
                AyurvedicDietScreen(
                    profile = profile,
                    journey = journey,
                    haptics = haptics,
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.PARTNER_LIST -> {
                PartnerChecklistScreen(
                    profile = profile,
                    partnerTasks = partnerTasks,
                    isGuestMode = isGuestMode,
                    haptics = haptics,
                    soundEngine = soundEngine,
                    onAddTask = onAddPartnerTask,
                    onToggleTask = onTogglePartnerTask,
                    onDeleteTask = onDeletePartnerTask,
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.HISTORY -> {
                HistoryScreen(
                    profile = profile,
                    healthLogs = healthLogs,
                    tablets = tablets,
                    haptics = haptics,
                    isGuestMode = isGuestMode,
                    onAddToDay = onAddToDay,
                    modifier = Modifier.weight(1f)
                )
            }
            CareSection.DOCTOR_CALL -> {
                DoctorCallScreen(
                    profile = profile,
                    haptics = haptics,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedSection == CareSection.DAILY_ROUTINES) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = ext.routinesBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (reminders.isEmpty()) {
                    item {
                        EmptyCareCard(
                            title = ext.routinesEmptyTitle,
                            subtitle = ext.routinesEmptySubtitle
                        )
                    }
                } else {
                    items(reminders, key = { it.id }) { reminder ->
                        DailyReminderCard(
                            reminder = reminder,
                            onToggleDone = {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(3, profile.calmSoundEnabled)
                                onToggleReminderDone(reminder)
                            },
                            onToggleEnabled = { enabled ->
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !CalmReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                // A newly added reminder's alarm is keyed by title until it is toggled
                                CalmReminderScheduler.cancelReminder(context, reminder.title.hashCode())
                                if (enabled) {
                                    CalmReminderScheduler.scheduleDailyCalmReminder(
                                        context = context,
                                        requestCode = reminder.id.hashCode(),
                                        title = "Garbha Veda • ${reminder.parsedCategory().label}",
                                        body = reminder.title,
                                        hourOfDay = reminder.hourOfDay.toInt(),
                                        minuteOfHour = reminder.minuteOfHour.toInt(),
                                        group = AlarmGroup.CARE
                                    )
                                } else {
                                    CalmReminderScheduler.cancelReminder(context, reminder.id.hashCode())
                                }
                                onToggleReminderEnabled(reminder, enabled)
                            },
                            onPreviewSound = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(reminder.parsedSoundCue().ordinal * 2, profile.calmSoundEnabled)
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeleteReminder(reminder.id)
                            }
                        )
                    }
                }
            } else {
                if (appointments.isEmpty()) {
                    item {
                        EmptyCareCard(
                            title = ext.visitsEmptyTitle,
                            subtitle = ext.visitsEmptySubtitle
                        )
                    }
                } else {
                    items(appointments, key = { it.id }) { appt ->
                        DoctorAppointmentCard(
                            appointment = appt,
                            onToggleDone = {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                onToggleAppointmentDone(appt)
                            },
                            onDelete = { onDeleteAppointment(appt.id) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                if (selectedSection == CareSection.DAILY_ROUTINES) showAddReminderDialog = true
                else showAddAppointmentDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_care_item_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add care reminder or appointment")
        }
            }
            }
        }
    }

    if (showAddReminderDialog) {
        AddReminderDialog(
            onSave = { title, hour, minute, category, cue ->
                val label = formatTime12Hour(hour, minute)
                onAddReminder(title, label, hour, minute, category, cue)
                if (CalmReminderScheduler.hasNotificationPermission(context)) {
                    CalmReminderScheduler.scheduleDailyCalmReminder(
                        context = context,
                        requestCode = title.trim().take(80).hashCode(), // same clean-up as the saved title
                        title = "Garbha Veda • ${category.label}",
                        body = title,
                        hourOfDay = hour,
                        minuteOfHour = minute,
                        group = AlarmGroup.CARE
                    )
                }
                showAddReminderDialog = false
            },
            onDismiss = { showAddReminderDialog = false }
        )
    }

    if (showAddAppointmentDialog) {
        AddAppointmentDialog(
            onSave = { title, doctor, clinic, date, time, epochMillis, notes ->
                onAddAppointment(title, doctor, clinic, date, time, epochMillis, notes)
                showAddAppointmentDialog = false
            },
            onDismiss = { showAddAppointmentDialog = false }
        )
    }
}

@Composable
private fun DailyReminderCard(
    reminder: CareReminder,
    onToggleDone: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onPreviewSound: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val done = reminder.completedToday()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (done) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.testTag("toggle_reminder_done_${reminder.id}")
            ) {
                Icon(
                    imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (done) "Completed today" else "Mark completed",
                    tint = if (done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${reminder.timeLabel} • ${reminder.parsedCategory().localizedLabel(ext)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onPreviewSound)
                ) {
                    Text(
                        text = "${ext.cuePrefix} ${reminder.parsedSoundCue().localizedLabel(ext)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = reminder.enabled,
                    onCheckedChange = onToggleEnabled,
                    thumbContent = {
                        Icon(
                            imageVector = if (reminder.enabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete reminder",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorAppointmentCard(
    appointment: DoctorAppointment,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (appointment.completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onToggleDone) {
                        Icon(
                            imageVector = if (appointment.completed) Icons.Filled.CheckCircle else Icons.Filled.CalendarMonth,
                            contentDescription = "Toggle visit complete",
                            tint = if (appointment.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = appointment.title,
                            style = MaterialTheme.typography.titleMedium,
                            textDecoration = if (appointment.completed) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Text(
                            text = "${appointment.dateText} • ${appointment.timeText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete appointment")
                }
            }
            if (appointment.doctorName.isNotBlank() || appointment.clinicLocation.isNotBlank()) {
                Text(
                    text = listOf(appointment.doctorName, appointment.clinicLocation).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (appointment.notes.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = appointment.notes,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCareCard(title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AddReminderDialog(
    onSave: (String, Int, Int, ReminderCategory, CalmSoundCue) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var title by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf(ReminderCategory.NUTRITION) }
    var cue by remember { mutableStateOf(CalmSoundCue.CHIMES) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.routinesNewTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(ext.routinesNameLabel) },
                    placeholder = { Text(ext.routinesPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )
                Text(ext.reminderTime, style = MaterialTheme.typography.labelMedium)
                ReminderTimeField(
                    hour = hour,
                    minute = minute,
                    onTimeChange = { newHour, newMinute ->
                        hour = newHour
                        minute = newMinute
                    },
                    modifier = Modifier.testTag("reminder_time_button")
                )
                Text(ext.categoryLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(ReminderCategory.NUTRITION, ReminderCategory.VITAMIN, ReminderCategory.REST).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.localizedLabel(ext)) }
                        )
                    }
                }
                Text(ext.soundCueLabel, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(CalmSoundCue.CHIMES, CalmSoundCue.RAIN, CalmSoundCue.RIVER).forEach { sound ->
                        FilterChip(
                            selected = cue == sound,
                            onClick = { cue = sound },
                            label = { Text(sound.localizedLabel(ext)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title, hour, minute, category, cue) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                Text(ext.routinesSave)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(ext.cancel) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAppointmentDialog(
    onSave: (String, String, String, String, String, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var title by remember { mutableStateOf("") }
    var doctor by remember { mutableStateOf("") }
    var clinic by remember { mutableStateOf("") }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var timeText by remember { mutableStateOf("10:30 AM") }
    var notes by remember { mutableStateOf("") }

    val dateFormatter = remember {
        SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    val dateLabel = selectedDateMillis?.let { dateFormatter.format(Date(it)) } ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.visitsAddTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text(ext.visitsTitleLabel) },
                    placeholder = { Text(ext.visitsPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("appointment_title_input")
                )
                OutlinedTextField(
                    value = doctor,
                    onValueChange = { doctor = it.take(80) },
                    label = { Text(ext.visitsDoctorLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = clinic,
                    onValueChange = { clinic = it.take(120) },
                    label = { Text(ext.visitsClinicLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClickLabel = ext.visitsDateLabel, role = Role.Button) {
                            showDatePicker = true
                        }
                        .testTag("appointment_date_picker_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ext.visitsDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateLabel.ifBlank { "Pick a date" },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (dateLabel.isNotBlank()) FontWeight.Medium else FontWeight.Normal,
                                color = if (dateLabel.isNotBlank()) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Text(
                            text = ext.change,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it.take(20) },
                    label = { Text(ext.visitsTimeLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(500) },
                    label = { Text(ext.visitsNotesLabel) },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            doctor,
                            clinic,
                            dateLabel.ifBlank { "Upcoming" },
                            timeText.ifBlank { "10:00 AM" },
                            selectedDateMillis?.coerceAtLeast(0L) ?: System.currentTimeMillis(),
                            notes
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_appointment_button")
            ) {
                Text(ext.visitsSave)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(ext.cancel) } }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("confirm_appointment_date_button")
                ) {
                    Text(ext.done)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(ext.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
