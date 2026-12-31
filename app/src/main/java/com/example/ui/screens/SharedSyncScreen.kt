package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DoctorAppointment
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.formatTime12Hour
import com.example.i18n.ExtendedStrings
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.localizedLabel
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

private enum class SharedSyncFilter { ALL, DAILY_TASKS, JOINT_TASKS, MILESTONES }
private enum class AddSharedItemType {
    JOINT_TASK,
    DAILY_ROUTINE,
    MILESTONE;

    fun localizedLabel(strings: com.example.i18n.AppStrings): String = when (this) {
        JOINT_TASK -> strings.jointResponsibilitiesSection
        DAILY_ROUTINE -> strings.dailyTasksSection
        MILESTONE -> strings.sharedMilestonesSection
    }
}

@Composable
fun SharedSyncScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    isGuestMode: Boolean,
    reminders: List<CareReminder>,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    milestones: List<MilestoneNote>,
    appointments: List<DoctorAppointment>,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onToggleReminderDone: (CareReminder) -> Unit,
    onAddReminder: (String, String, Int, Int, ReminderCategory, CalmSoundCue) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onToggleTabletTaken: (PrenatalTablet) -> Unit,
    onAddPartnerTask: (String, PartnerTaskCategory, String, TaskAssignee) -> Unit,
    onTogglePartnerTask: (PartnerCareTask) -> Unit,
    onDeletePartnerTask: (String) -> Unit,
    onAddMilestone: (String, String, Int, MilestoneCategory) -> Unit,
    onUpdateMilestone: (String, String, String, Int, MilestoneCategory) -> Unit,
    onToggleMilestoneDone: (MilestoneNote) -> Unit,
    onDeleteMilestone: (String) -> Unit,
    onToggleAppointmentDone: (DoctorAppointment) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onSignInToSync: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current

    var selectedFilter by remember { mutableStateOf(SharedSyncFilter.ALL) }
    var selectedAssignee by remember { mutableStateOf<TaskAssignee?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingMilestone by remember { mutableStateOf<MilestoneNote?>(null) }

    val dailyDone = remember(reminders, tablets) {
        reminders.count { it.completedToday() } + tablets.count { it.takenToday() }
    }
    val dailyTotal = reminders.size + tablets.size

    val jointDone = remember(partnerTasks) { partnerTasks.count { it.completed } }
    val jointTotal = partnerTasks.size

    val milestonesDone = remember(milestones, appointments) {
        milestones.count { it.completed } + appointments.count { it.completed }
    }
    val milestonesTotal = milestones.size + appointments.size

    val totalDone = dailyDone + jointDone + milestonesDone
    val totalAll = dailyTotal + jointTotal + milestonesTotal
    val overallProgress = if (totalAll == 0) 0f else (totalDone.toFloat() / totalAll.toFloat()).coerceIn(0f, 1f)

    val sortedReminders = remember(reminders) { reminders.sortedBy { it.completedToday() } }
    val sortedTablets = remember(tablets) { tablets.sortedBy { it.takenToday() } }
    val filteredJointTasks = remember(partnerTasks, selectedAssignee) {
        val base = if (selectedAssignee == null) partnerTasks else partnerTasks.filter { it.parsedAssignee() == selectedAssignee }
        base.sortedBy { it.completed }
    }
    val sortedMilestones = remember(milestones) { milestones.sortedWith(compareBy<MilestoneNote> { it.completed }.thenBy { it.pregnancyWeek }) }
    val sortedAppointments = remember(appointments) { appointments.sortedBy { it.completed } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live Couple Sync Hero Card
            item {
                CoupleLiveSyncHeaderCard(
                    profile = profile,
                    journey = journey,
                    isGuestMode = isGuestMode,
                    dailyDone = dailyDone,
                    dailyTotal = dailyTotal,
                    jointDone = jointDone,
                    jointTotal = jointTotal,
                    milestonesDone = milestonesDone,
                    milestonesTotal = milestonesTotal,
                    overallProgress = overallProgress,
                    onCopyInviteCode = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Garbha Veda Partner Code", journey.inviteCode))
                        onShowMessage("${ext.partnerCodePrefix}: ${journey.inviteCode}")
                    },
                    onSignInToSync = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        onSignInToSync()
                    }
                )
            }

            // 2. Unified Section Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == SharedSyncFilter.ALL,
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            selectedFilter = SharedSyncFilter.ALL
                        },
                        label = { Text("${ext.all} ($totalDone/$totalAll)") },
                        modifier = Modifier.testTag("sync_filter_all")
                    )
                    FilterChip(
                        selected = selectedFilter == SharedSyncFilter.DAILY_TASKS,
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            selectedFilter = SharedSyncFilter.DAILY_TASKS
                        },
                        label = { Text("${strings.dailyTasksSection} ($dailyDone/$dailyTotal)") },
                        leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("sync_filter_daily")
                    )
                    FilterChip(
                        selected = selectedFilter == SharedSyncFilter.JOINT_TASKS,
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            selectedFilter = SharedSyncFilter.JOINT_TASKS
                        },
                        label = { Text("${strings.jointResponsibilitiesSection} ($jointDone/$jointTotal)") },
                        leadingIcon = { Icon(Icons.Filled.Checklist, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("sync_filter_joint")
                    )
                    FilterChip(
                        selected = selectedFilter == SharedSyncFilter.MILESTONES,
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            selectedFilter = SharedSyncFilter.MILESTONES
                        },
                        label = { Text("${strings.sharedMilestonesSection} ($milestonesDone/$milestonesTotal)") },
                        leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("sync_filter_milestones")
                    )
                }
            }

            // 3. Today's Daily Tasks (Routines & Prenatal Tablets)
            if (selectedFilter == SharedSyncFilter.ALL || selectedFilter == SharedSyncFilter.DAILY_TASKS) {
                item {
                    SyncSectionHeader(
                        title = strings.dailyTasksSection,
                        subtitle = ext.routinesBanner,
                        badgeText = "$dailyDone/$dailyTotal"
                    )
                }
                if (sortedReminders.isEmpty() && sortedTablets.isEmpty()) {
                    item {
                        SyncEmptySectionCard(
                            text = ext.routinesEmptySubtitle
                        )
                    }
                } else {
                    items(sortedReminders, key = { "rem_${it.id}" }) { reminder ->
                        SharedDailyRoutineCard(
                            reminder = reminder,
                            onToggle = {
                                if (!reminder.completedToday()) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(3, profile.calmSoundEnabled)
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                                onToggleReminderDone(reminder)
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeleteReminder(reminder.id)
                            }
                        )
                    }
                    items(sortedTablets, key = { "tab_${it.id}" }) { tablet ->
                        SharedDailyTabletCard(
                            tablet = tablet,
                            onToggle = {
                                if (!tablet.takenToday()) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(2, profile.calmSoundEnabled)
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                                onToggleTabletTaken(tablet)
                            }
                        )
                    }
                }
            }

            // 4. Joint Responsibilities (Mother / Father / Together)
            if (selectedFilter == SharedSyncFilter.ALL || selectedFilter == SharedSyncFilter.JOINT_TASKS) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SyncSectionHeader(
                            title = strings.jointResponsibilitiesSection,
                            subtitle = ext.liveSyncActiveNote,
                            badgeText = "$jointDone/$jointTotal"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedAssignee == null,
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    selectedAssignee = null
                                },
                                label = { Text(ext.all) },
                                modifier = Modifier.testTag("sync_assignee_all")
                            )
                            TaskAssignee.entries.forEach { assignee ->
                                FilterChip(
                                    selected = selectedAssignee == assignee,
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        selectedAssignee = if (selectedAssignee == assignee) null else assignee
                                    },
                                    label = { Text(assignee.localizedLabel(ext)) },
                                    modifier = Modifier.testTag("sync_assignee_${assignee.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
                if (filteredJointTasks.isEmpty()) {
                    item {
                        SyncEmptySectionCard(
                            text = ext.emptyCategorySubtitle
                        )
                    }
                } else {
                    items(filteredJointTasks, key = { "joint_${it.id}" }) { task ->
                        SharedJointTaskCard(
                            task = task,
                            onToggle = {
                                if (!task.completed) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                                onTogglePartnerTask(task)
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeletePartnerTask(task.id)
                            }
                        )
                    }
                }
            }

            // 5. Shared Pregnancy Milestones & Doctor Visits
            if (selectedFilter == SharedSyncFilter.ALL || selectedFilter == SharedSyncFilter.MILESTONES) {
                item {
                    SyncSectionHeader(
                        title = strings.sharedMilestonesSection,
                        subtitle = ext.milestonesSubtitle,
                        badgeText = "$milestonesDone/$milestonesTotal"
                    )
                }
                if (sortedMilestones.isEmpty() && sortedAppointments.isEmpty()) {
                    item {
                        SyncEmptySectionCard(
                            text = ext.emptyMilestonesSubtitle
                        )
                    }
                } else {
                    items(sortedMilestones, key = { "ms_${it.id}" }) { milestone ->
                        val canEdit = milestone.authorUid == profile.userId || milestone.authorUid.isBlank()
                        SharedMilestoneCheckCard(
                            milestone = milestone,
                            canEdit = canEdit,
                            onToggle = {
                                if (!milestone.completed) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                                onToggleMilestoneDone(milestone)
                            },
                            onEdit = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                editingMilestone = milestone
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeleteMilestone(milestone.id)
                            }
                        )
                    }
                    items(sortedAppointments, key = { "appt_${it.id}" }) { appt ->
                        SharedAppointmentSyncCard(
                            appointment = appt,
                            onToggle = {
                                if (!appt.completed) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                                onToggleAppointmentDone(appt)
                            },
                            onDelete = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                onDeleteAppointment(appt.id)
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
            text = { Text(ext.addTask) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_shared_sync_fab")
        )
    }

    if (showAddDialog) {
        AddSharedSyncItemDialog(
            defaultWeek = journey.currentPregnancyWeek(),
            initialType = when (selectedFilter) {
                SharedSyncFilter.DAILY_TASKS -> AddSharedItemType.DAILY_ROUTINE
                SharedSyncFilter.MILESTONES -> AddSharedItemType.MILESTONE
                else -> AddSharedItemType.JOINT_TASK
            },
            onAddJointTask = { title, cat, note, assignee ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                onAddPartnerTask(title, cat, note, assignee)
                showAddDialog = false
            },
            onAddDailyRoutine = { title, hour, minute, cat ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                onAddReminder(title, formatTime12Hour(hour, minute), hour, minute, cat, CalmSoundCue.CHIMES)
                showAddDialog = false
            },
            onAddMilestone = { title, content, week, cat ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                onAddMilestone(title, content, week, cat)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingMilestone?.let { note ->
        MilestoneFormDialog(
            defaultWeek = journey.currentPregnancyWeek(),
            initialNote = note,
            onSave = { title, content, week, cat ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                onUpdateMilestone(note.id, title, content, week, cat)
                editingMilestone = null
            },
            onDismiss = { editingMilestone = null }
        )
    }
}

@Composable
private fun CoupleLiveSyncHeaderCard(
    profile: UserProfile,
    journey: PregnancyJourney,
    isGuestMode: Boolean,
    dailyDone: Int,
    dailyTotal: Int,
    jointDone: Int,
    jointTotal: Int,
    milestonesDone: Int,
    milestonesTotal: Int,
    overallProgress: Float,
    onCopyInviteCode: () -> Unit,
    onSignInToSync: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val pulseTransition = rememberInfiniteTransition(label = "live_sync_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val names = LocalParentNames.current
    val isLiveConnected = !isGuestMode && journey.partnerConnected()

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shared_sync_header_card")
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
                            imageVector = Icons.Filled.Sync,
                            contentDescription = "Real-time couple sync",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = strings.togetherSyncTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = strings.togetherSyncSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            // Couple avatars + real-time sync badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = names.identity(ParentRole.MOTHER, journey.motherName),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = names.identity(ParentRole.FATHER, journey.fatherName),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    color = if (isLiveConnected) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(if (isLiveConnected) dotAlpha else 1f)
                                .clip(CircleShape)
                                .background(
                                    if (isLiveConnected) MaterialTheme.colorScheme.onSecondary
                                    else MaterialTheme.colorScheme.tertiary
                                )
                        )
                        Text(
                            text = when {
                                isLiveConnected -> strings.liveCoupleSync
                                isGuestMode -> ext.guestSyncNote.substringBefore(" •")
                                else -> ext.connectPartner
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLiveConnected) {
                                MaterialTheme.colorScheme.onSecondary
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Invite code or Sign-in prompt when not yet paired in cloud
            if (isGuestMode) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = ext.guestSyncNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onSignInToSync,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("sync_sign_in_button")
                        ) {
                            Text(strings.liveCoupleSync, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            } else if (!journey.partnerConnected() && journey.inviteCode.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ext.pairPartnerNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = journey.inviteCode,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onCopyInviteCode,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("copy_sync_invite_code")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(ext.copyCode, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Overall Progress + 3 mini metrics
            LinearProgressIndicator(
                progress = { overallProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SyncMetricPill(
                    label = ext.dailyCountPrefix,
                    value = "$dailyDone/$dailyTotal",
                    modifier = Modifier.weight(1f)
                )
                SyncMetricPill(
                    label = ext.jointCountPrefix,
                    value = "$jointDone/$jointTotal",
                    modifier = Modifier.weight(1f)
                )
                SyncMetricPill(
                    label = ext.milestonesCountPrefix,
                    value = "$milestonesDone/$milestonesTotal",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SyncMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.78f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SyncSectionHeader(
    title: String,
    subtitle: String,
    badgeText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun SyncEmptySectionCard(text: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun SharedDailyRoutineCard(
    reminder: CareReminder,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val done = reminder.completedToday()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (done) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_reminder_card_${reminder.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_toggle_reminder_${reminder.id}")
            ) {
                Icon(
                    imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (done) "Mark routine incomplete" else "Mark routine done today",
                    tint = if (done) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${reminder.timeLabel} • ${reminder.parsedCategory().localizedLabel(ext)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                )
                if (done) {
                    CompletedByBadge(
                        completedByName = reminder.completedByName,
                        completedByRole = reminder.completedByRole,
                        verb = ext.done
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete daily routine",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SharedDailyTabletCard(
    tablet: PrenatalTablet,
    onToggle: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val taken = tablet.takenToday()
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (taken) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_tablet_card_${tablet.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_toggle_tablet_${tablet.id}")
            ) {
                Icon(
                    imageVector = if (taken) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (taken) "Mark tablet not taken" else "Mark tablet taken today",
                    tint = if (taken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Medication,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${tablet.timeLabel} • ${tablet.parsedMealTiming().localizedLabel(ext)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${tablet.name} (${tablet.dosage})",
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (taken) TextDecoration.LineThrough else TextDecoration.None
                )
            }
            if (taken) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Text(
                        text = ext.tabletsTakenToday,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedJointTaskCard(
    task: PartnerCareTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val assignee = task.parsedAssignee()
    val assigneeContainerColor = when (assignee) {
        TaskAssignee.BOTH -> MaterialTheme.colorScheme.tertiaryContainer
        TaskAssignee.MOTHER -> MaterialTheme.colorScheme.primaryContainer
        TaskAssignee.FATHER -> MaterialTheme.colorScheme.secondaryContainer
    }
    val assigneeTextColor = when (assignee) {
        TaskAssignee.BOTH -> MaterialTheme.colorScheme.onTertiaryContainer
        TaskAssignee.MOTHER -> MaterialTheme.colorScheme.onPrimaryContainer
        TaskAssignee.FATHER -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.completed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_joint_card_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_toggle_joint_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (task.completed) "Mark joint task incomplete" else "Mark joint task complete",
                    tint = if (task.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = assigneeContainerColor,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = assignee.localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = assigneeTextColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = task.parsedCategory().localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.note.isNotBlank()) {
                    Text(
                        text = task.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (task.completed) {
                    CompletedByBadge(
                        completedByName = task.completedByName,
                        completedByRole = task.completedByRole,
                        verb = ext.done
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_delete_joint_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete joint responsibility",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SharedMilestoneCheckCard(
    milestone: MilestoneNote,
    canEdit: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (milestone.completed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_milestone_card_${milestone.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_toggle_milestone_${milestone.id}")
            ) {
                Icon(
                    imageVector = if (milestone.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (milestone.completed) "Mark milestone pending" else "Celebrate milestone complete",
                    tint = if (milestone.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${ext.wkShort} ${milestone.pregnancyWeek}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = milestone.parsedCategory().localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (milestone.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                if (milestone.content.isNotBlank()) {
                    Text(
                        text = milestone.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (milestone.completed) {
                    CompletedByBadge(
                        completedByName = milestone.completedByName,
                        completedByRole = milestone.completedByRole,
                        verb = ext.done
                    )
                } else if (milestone.authorName.isNotBlank()) {
                    Text(
                        text = "${ext.writtenByPrefix} ${LocalParentNames.current.identity(milestone.parsedAuthorRole(), milestone.authorName)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (canEdit) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sync_edit_milestone_${milestone.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = ext.edit,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete milestone",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedAppointmentSyncCard(
    appointment: DoctorAppointment,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (appointment.completed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sync_toggle_appointment_${appointment.id}")
            ) {
                Icon(
                    imageVector = if (appointment.completed) Icons.Filled.CheckCircle else Icons.Filled.CalendarMonth,
                    contentDescription = if (appointment.completed) "Mark visit pending" else "Mark visit complete",
                    tint = if (appointment.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = appointment.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (appointment.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${appointment.dateText} • ${appointment.timeText}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                val clinicLine = listOf(appointment.doctorName, appointment.clinicLocation)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                if (clinicLine.isNotBlank()) {
                    Text(
                        text = clinicLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete doctor visit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompletedByBadge(
    completedByName: String,
    completedByRole: String,
    verb: String
) {
    val ext = LocalExtendedStrings.current
    val label = if (completedByName.isNotBlank()) {
        "${ext.completedByPrefix} ${LocalParentNames.current.identity(completedByRole, completedByName)}"
    } else {
        "$verb • ${ext.ownerBoth}"
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun AddSharedSyncItemDialog(
    defaultWeek: Int,
    initialType: AddSharedItemType,
    onAddJointTask: (String, PartnerTaskCategory, String, TaskAssignee) -> Unit,
    onAddDailyRoutine: (String, Int, Int, ReminderCategory) -> Unit,
    onAddMilestone: (String, String, Int, MilestoneCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var itemType by remember { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var taskCategory by remember { mutableStateOf(PartnerTaskCategory.DAILY_CARE) }
    var taskAssignee by remember { mutableStateOf(TaskAssignee.BOTH) }
    var routineHour by remember { mutableIntStateOf(9) }
    var routineMinute by remember { mutableIntStateOf(0) }
    var routineCategory by remember { mutableStateOf(ReminderCategory.NUTRITION) }
    var milestoneWeek by remember { mutableIntStateOf(defaultWeek) }
    var milestoneCategory by remember { mutableStateOf(MilestoneCategory.PARTNER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.addJointTaskTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AddSharedItemType.entries.forEach { type ->
                        FilterChip(
                            selected = itemType == type,
                            onClick = { itemType = type },
                            label = { Text(type.localizedLabel(strings)) },
                            modifier = Modifier.testTag("add_shared_type_${type.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = {
                        Text(
                            when (itemType) {
                                AddSharedItemType.JOINT_TASK -> ext.taskTitleLabel
                                AddSharedItemType.DAILY_ROUTINE -> ext.routinesNameLabel
                                AddSharedItemType.MILESTONE -> ext.milestoneTitleLabel
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (itemType) {
                                AddSharedItemType.JOINT_TASK -> ext.addJointTaskTitle
                                AddSharedItemType.DAILY_ROUTINE -> ext.routinesPlaceholder
                                AddSharedItemType.MILESTONE -> ext.newMilestoneTitle
                            }
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shared_item_title_input")
                )

                when (itemType) {
                    AddSharedItemType.JOINT_TASK -> {
                        Text(ext.assignedToLabel, style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TaskAssignee.entries.forEach { who ->
                                FilterChip(
                                    selected = taskAssignee == who,
                                    onClick = { taskAssignee = who },
                                    label = { Text(who.localizedLabel(ext)) },
                                    modifier = Modifier.testTag("shared_assign_${who.name.lowercase()}")
                                )
                            }
                        }
                        Text(ext.categoryLabel, style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PartnerTaskCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = taskCategory == cat,
                                    onClick = { taskCategory = cat },
                                    label = { Text(cat.localizedLabel(ext)) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(280) },
                            label = { Text(ext.helpfulNoteLabel) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    AddSharedItemType.DAILY_ROUTINE -> {
                        Text(ext.reminderTime, style = MaterialTheme.typography.labelMedium)
                        ReminderTimeField(
                            hour = routineHour,
                            minute = routineMinute,
                            onTimeChange = { newHour, newMinute ->
                                routineHour = newHour
                                routineMinute = newMinute
                            },
                            modifier = Modifier.testTag("shared_routine_time_button")
                        )
                        Text(ext.categoryLabel, style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReminderCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = routineCategory == cat,
                                    onClick = { routineCategory = cat },
                                    label = { Text(cat.localizedLabel(ext)) }
                                )
                            }
                        }
                    }

                    AddSharedItemType.MILESTONE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${ext.pregnancyWeekLabel}: $milestoneWeek", style = MaterialTheme.typography.titleSmall)
                            Row {
                                TextButton(onClick = { if (milestoneWeek > 4) milestoneWeek-- }) { Text("-1${ext.wkShort}") }
                                TextButton(onClick = { if (milestoneWeek < 40) milestoneWeek++ }) { Text("+1${ext.wkShort}") }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MilestoneCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = milestoneCategory == cat,
                                    onClick = { milestoneCategory = cat },
                                    label = { Text(cat.localizedLabel(ext)) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(500) },
                            label = { Text(ext.milestoneContentLabel) },
                            placeholder = { Text(ext.optional) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isBlank()) return@Button
                    when (itemType) {
                        AddSharedItemType.JOINT_TASK -> onAddJointTask(trimmedTitle, taskCategory, note.trim(), taskAssignee)
                        AddSharedItemType.DAILY_ROUTINE -> onAddDailyRoutine(trimmedTitle, routineHour, routineMinute, routineCategory)
                        AddSharedItemType.MILESTONE -> onAddMilestone(
                            trimmedTitle,
                            note.trim().ifBlank { "A milestone for us both." },
                            milestoneWeek,
                            milestoneCategory
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_shared_sync_item_button")
            ) {
                Text(ext.saveTask)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}
