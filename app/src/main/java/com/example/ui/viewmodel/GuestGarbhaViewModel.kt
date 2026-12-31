package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GuestLocalStore
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.KickSession
import com.example.data.model.KickStrength
import com.example.data.model.MaternalMood
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.dateKeyOf
import com.example.data.model.defaultDueDateEpochDay
import com.example.data.model.todayDateKey
import com.example.i18n.MAX_PARENT_NAME
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Purely on-device ViewModel for Guest Mode backed by SharedPreferences ([GuestLocalStore]).
 * Never touches Firestore or anonymous auth, letting users track privately on-device with
 * persistent history while keeping cloud partner sync gated behind Google Sign-In.
 */
class GuestGarbhaViewModel(
    private val store: GuestLocalStore? = null
) : ViewModel() {

    private val _profile = MutableStateFlow(store?.loadProfile() ?: defaultProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _journey = MutableStateFlow(store?.loadJourney() ?: defaultJourney())
    val journey: StateFlow<PregnancyJourney> = _journey.asStateFlow()

    private val _healthLogs = MutableStateFlow(store?.loadHealthLogs() ?: emptyList())
    val healthLogs: StateFlow<List<DailyHealthLog>> = _healthLogs.asStateFlow()

    private val _reminders = MutableStateFlow(store?.loadReminders() ?: defaultReminders())
    val reminders: StateFlow<List<CareReminder>> = _reminders.asStateFlow()

    private val _appointments = MutableStateFlow(store?.loadAppointments() ?: emptyList())
    val appointments: StateFlow<List<DoctorAppointment>> = _appointments.asStateFlow()

    private val _milestones = MutableStateFlow(store?.loadMilestones() ?: defaultMilestones())
    val milestones: StateFlow<List<MilestoneNote>> = _milestones.asStateFlow()

    private val _tablets = MutableStateFlow(store?.loadTablets() ?: defaultTablets())
    val tablets: StateFlow<List<PrenatalTablet>> = _tablets.asStateFlow()

    private val _partnerTasks = MutableStateFlow(store?.loadPartnerTasks() ?: defaultPartnerTasks())
    val partnerTasks: StateFlow<List<PartnerCareTask>> = _partnerTasks.asStateFlow()

    private val _kickSessions = MutableStateFlow(store?.loadKickSessions() ?: emptyList())
    val kickSessions: StateFlow<List<KickSession>> = _kickSessions.asStateFlow()

    private val _sanctuaryTimer = MutableStateFlow(SanctuaryTimerState())
    val sanctuaryTimer: StateFlow<SanctuaryTimerState> = _sanctuaryTimer.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var timerJob: Job? = null

    private fun updateTodayLog(transform: (DailyHealthLog) -> DailyHealthLog) =
        updateLog(todayDateKey(), transform)

    private fun updateLog(dateKey: String, transform: (DailyHealthLog) -> DailyHealthLog) {
        val current = _healthLogs.value
        val existing = current.firstOrNull { it.dateKey == dateKey } ?: DailyHealthLog(
            id = dateKey,
            journeyId = "guest_local",
            memberUids = listOf("guest"),
            dateKey = dateKey,
            updatedByUid = "guest"
        )
        val updated = transform(existing)
        val nextList = (listOf(updated) + current.filterNot { it.dateKey == dateKey })
            .sortedByDescending { it.dateKey }
        _healthLogs.value = nextList
        store?.saveHealthLogs(nextList)
    }

    fun applyInitialSetupIfRequested(babyNickname: String, dueDateEpochDay: Long) {
        val updated = _journey.value.copy(
            babyNickname = babyNickname.trim().take(40).ifBlank { "Little Lotus" },
            dueDateEpochDay = dueDateEpochDay.coerceIn(18000L, 32000L)
        )
        _journey.value = updated
        store?.saveJourney(updated)
    }

    fun resetLocalGuestData() {
        stopSanctuarySession()
        store?.clearAll()
        store?.setGuestSessionActive(true)
        _profile.value = defaultProfile()
        _journey.value = defaultJourney()
        _healthLogs.value = emptyList()
        _reminders.value = defaultReminders()
        _appointments.value = emptyList()
        _milestones.value = defaultMilestones()
        _tablets.value = defaultTablets()
        _partnerTasks.value = defaultPartnerTasks()
        _kickSessions.value = emptyList()
        _toastMessage.value = "Local Guest data cleared on this device."
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun adjustWater(delta: Int) {
        updateTodayLog { log ->
            log.copy(waterGlasses = (log.waterGlasses + delta).coerceIn(0L, 25L))
        }
    }

    fun selectMood(mood: MaternalMood) {
        updateTodayLog { log -> log.copy(mood = mood.name) }
    }

    /** Fills in sleep or mood for a past day, from History. */
    fun addToDay(dateKey: String, sleepHours: Double?, mood: MaternalMood?) {
        updateLog(dateKey) { log ->
            log.copy(
                sleepHours = sleepHours?.coerceIn(0.0, 24.0) ?: log.sleepHours,
                mood = mood?.name ?: log.mood
            )
        }
    }

    fun updateVitals(sleepHours: Double?, weightKg: Double?, bloodPressure: String?) {
        updateTodayLog { log ->
            log.copy(
                sleepHours = sleepHours?.coerceIn(0.0, 24.0) ?: log.sleepHours,
                weightKg = weightKg,
                bloodPressure = bloodPressure
            )
        }
        _toastMessage.value = "Vitals saved to device history."
    }

    fun sendPartnerBlessing(message: String) {
        val updated = _journey.value.copy(
            latestBlessing = message.trim().take(200),
            latestBlessingFrom = _profile.value.displayName
        )
        _journey.value = updated
        store?.saveJourney(updated)
        _toastMessage.value = "Note saved on this device. Sign in with Google to send live to your spouse."
    }

    fun updateJourneyInfo(babyNickname: String, dueDateEpochDay: Long) {
        val updated = _journey.value.copy(
            babyNickname = babyNickname.trim().take(40).ifBlank { "Little Lotus" },
            dueDateEpochDay = dueDateEpochDay.coerceIn(18000L, 32000L)
        )
        _journey.value = updated
        store?.saveJourney(updated)
        _toastMessage.value = "Baby age & details updated."
    }

    fun updateParentNames(motherCalled: String, fatherCalled: String) {
        val updated = _journey.value.copy(
            motherCalled = motherCalled.trim().take(MAX_PARENT_NAME),
            fatherCalled = fatherCalled.trim().take(MAX_PARENT_NAME)
        )
        _journey.value = updated
        store?.saveJourney(updated)
    }

    fun updateCalmPreferences(soundEnabled: Boolean, hapticsEnabled: Boolean, screenFreeGoal: Long) {
        val updated = _profile.value.copy(
            calmSoundEnabled = soundEnabled,
            warmHapticsEnabled = hapticsEnabled,
            dailyScreenFreeGoalMins = screenFreeGoal.coerceIn(5L, 480L)
        )
        _profile.value = updated
        store?.saveProfile(updated)
    }

    fun recordTriviaPoint() {
        val updated = _journey.value.copy(triviaScore = _journey.value.triviaScore + 10L)
        _journey.value = updated
        store?.saveJourney(updated)
    }

    fun recordStoryCompleted() {
        val updated = _journey.value.copy(completedStoriesCount = _journey.value.completedStoriesCount + 1L)
        _journey.value = updated
        store?.saveJourney(updated)
        _toastMessage.value = "Story marked complete!"
    }

    fun logScreenFreeMinutes(minutes: Int) {
        if (minutes <= 0) return
        updateTodayLog { log -> log.copy(screenFreeMinutes = log.screenFreeMinutes + minutes) }
        val updated = _journey.value.copy(screenFreeMinutesTotal = _journey.value.screenFreeMinutesTotal + minutes)
        _journey.value = updated
        store?.saveJourney(updated)
    }

    fun addReminder(
        title: String,
        timeLabel: String,
        hour: Int,
        minute: Int,
        category: ReminderCategory,
        soundCue: CalmSoundCue
    ) {
        val next = CareReminder(
            id = "g_rem_${UUID.randomUUID()}",
            journeyId = "guest_local",
            title = title.trim().take(80),
            timeLabel = timeLabel,
            hourOfDay = hour.toLong(),
            minuteOfHour = minute.toLong(),
            category = category.name,
            soundCue = soundCue.name,
            enabled = true
        )
        val updated = (_reminders.value + next)
            .sortedWith(compareBy<CareReminder> { it.hourOfDay }.thenBy { it.minuteOfHour })
        _reminders.value = updated
        store?.saveReminders(updated)
        _toastMessage.value = "Daily routine saved."
    }

    fun toggleReminderDone(reminder: CareReminder) {
        val wasDone = reminder.completedToday()
        val nextDate = if (wasDone) "" else todayDateKey()
        val byName = if (wasDone) "" else _profile.value.displayName
        val byRole = if (wasDone) "" else _profile.value.role
        val updated = _reminders.value.map {
            if (it.id == reminder.id) {
                it.copy(
                    lastCompletedDate = nextDate,
                    completedByName = byName,
                    completedByRole = byRole
                )
            } else it
        }
        _reminders.value = updated
        store?.saveReminders(updated)
        updateTodayLog { log ->
            val updatedRoutines = if (wasDone) {
                log.completedRoutineTitles.filterNot { it == reminder.title }
            } else {
                (log.completedRoutineTitles + reminder.title).distinct()
            }
            log.copy(completedRoutineTitles = updatedRoutines)
        }
    }

    fun toggleReminderEnabled(reminder: CareReminder, enabled: Boolean) {
        val updated = _reminders.value.map {
            if (it.id == reminder.id) it.copy(enabled = enabled) else it
        }
        _reminders.value = updated
        store?.saveReminders(updated)
    }

    fun deleteReminder(reminderId: String) {
        val updated = _reminders.value.filterNot { it.id == reminderId }
        _reminders.value = updated
        store?.saveReminders(updated)
    }

    fun addAppointment(
        title: String,
        doctor: String,
        clinic: String,
        dateText: String,
        timeText: String,
        epochMillis: Long,
        notes: String
    ) {
        val next = DoctorAppointment(
            id = "g_appt_${UUID.randomUUID()}",
            journeyId = "guest_local",
            title = title.trim().take(100),
            doctorName = doctor.trim().take(80),
            clinicLocation = clinic.trim().take(120),
            dateText = dateText.ifBlank { "Upcoming" },
            timeText = timeText.ifBlank { "10:00 AM" },
            epochMillis = epochMillis,
            notes = notes.trim().take(500),
            completed = false
        )
        val updated = listOf(next) + _appointments.value
        _appointments.value = updated
        store?.saveAppointments(updated)
        _toastMessage.value = "Doctor visit saved."
    }

    fun toggleAppointmentDone(appointment: DoctorAppointment) {
        val updated = _appointments.value.map {
            if (it.id == appointment.id) it.copy(completed = !it.completed) else it
        }
        _appointments.value = updated
        store?.saveAppointments(updated)
    }

    fun deleteAppointment(appointmentId: String) {
        val updated = _appointments.value.filterNot { it.id == appointmentId }
        _appointments.value = updated
        store?.saveAppointments(updated)
    }

    fun addMilestone(title: String, content: String, week: Int, category: MilestoneCategory) {
        val next = MilestoneNote(
            id = "g_note_${UUID.randomUUID()}",
            journeyId = "guest_local",
            title = title.trim().take(100),
            content = content.trim().take(1500),
            pregnancyWeek = week.toLong(),
            category = category.name,
            authorUid = "guest",
            authorName = _profile.value.displayName,
            authorRole = _profile.value.role
        )
        val updated = listOf(next) + _milestones.value
        _milestones.value = updated
        store?.saveMilestones(updated)
        _toastMessage.value = "Milestone memory saved."
    }

    fun updateMilestone(
        milestoneId: String,
        title: String,
        content: String,
        week: Int,
        category: MilestoneCategory
    ) {
        val cleanTitle = title.trim().take(100)
        val cleanContent = content.trim().take(1500)
        if (cleanTitle.isEmpty() || cleanContent.isEmpty()) return
        val updated = _milestones.value.map {
            if (it.id == milestoneId) {
                it.copy(
                    title = cleanTitle,
                    content = cleanContent,
                    pregnancyWeek = week.coerceIn(1, 42).toLong(),
                    category = category.name
                )
            } else it
        }
        _milestones.value = updated
        store?.saveMilestones(updated)
        _toastMessage.value = "Milestone note updated."
    }

    fun toggleMilestoneDone(milestone: MilestoneNote) {
        val nextDone = !milestone.completed
        val byName = if (nextDone) _profile.value.displayName else ""
        val byRole = if (nextDone) _profile.value.role else ""
        val updated = _milestones.value.map {
            if (it.id == milestone.id) {
                it.copy(
                    completed = nextDone,
                    completedByName = byName,
                    completedByRole = byRole
                )
            } else it
        }
        _milestones.value = updated
        store?.saveMilestones(updated)
    }

    fun deleteMilestone(milestoneId: String) {
        val updated = _milestones.value.filterNot { it.id == milestoneId }
        _milestones.value = updated
        store?.saveMilestones(updated)
    }

    fun addTablet(
        name: String,
        dosage: String,
        mealTiming: TabletMealTiming,
        timeLabel: String,
        hour: Int,
        minute: Int,
        notes: String,
        soundCue: CalmSoundCue
    ) {
        val next = PrenatalTablet(
            id = "g_tab_${UUID.randomUUID()}",
            journeyId = "guest_local",
            name = name.trim().take(80),
            dosage = dosage.trim().take(40).ifBlank { "1 tablet" },
            mealTiming = mealTiming.name,
            timeLabel = timeLabel,
            hourOfDay = hour.toLong(),
            minuteOfHour = minute.toLong(),
            notes = notes.trim().take(200),
            soundCue = soundCue.name,
            reminderEnabled = true
        )
        val updated = (_tablets.value + next)
            .sortedWith(compareBy<PrenatalTablet> { it.hourOfDay }.thenBy { it.minuteOfHour }.thenBy { it.name })
        _tablets.value = updated
        store?.saveTablets(updated)
        _toastMessage.value = "${next.name} noted for $timeLabel."
    }

    fun updateTablet(
        tabletId: String,
        name: String,
        dosage: String,
        mealTiming: TabletMealTiming,
        timeLabel: String,
        hour: Int,
        minute: Int,
        notes: String,
        soundCue: CalmSoundCue
    ) {
        val updated = _tablets.value.map { tab ->
            if (tab.id == tabletId) {
                tab.copy(
                    name = name.trim().take(80),
                    dosage = dosage.trim().take(40).ifBlank { "1 tablet" },
                    mealTiming = mealTiming.name,
                    timeLabel = timeLabel,
                    hourOfDay = hour.toLong(),
                    minuteOfHour = minute.toLong(),
                    notes = notes.trim().take(200),
                    soundCue = soundCue.name
                )
            } else tab
        }.sortedWith(compareBy<PrenatalTablet> { it.hourOfDay }.thenBy { it.minuteOfHour }.thenBy { it.name })
        _tablets.value = updated
        store?.saveTablets(updated)
        _toastMessage.value = "${name.trim()} updated ($timeLabel)."
    }

    fun toggleTabletTaken(tablet: PrenatalTablet) {
        val wasTaken = tablet.takenToday()
        val nextDate = if (wasTaken) "" else todayDateKey()
        val updated = _tablets.value.map {
            if (it.id == tablet.id) it.copy(lastTakenDate = nextDate) else it
        }
        _tablets.value = updated
        store?.saveTablets(updated)
        updateTodayLog { log ->
            val updatedTablets = if (wasTaken) {
                log.takenTabletNames.filterNot { it == tablet.name }
            } else {
                (log.takenTabletNames + tablet.name).distinct()
            }
            log.copy(
                takenTabletNames = updatedTablets,
                vitaminsTaken = updatedTablets.isNotEmpty()
            )
        }
    }

    fun toggleTabletReminder(tablet: PrenatalTablet, enabled: Boolean) {
        val updated = _tablets.value.map {
            if (it.id == tablet.id) it.copy(reminderEnabled = enabled) else it
        }
        _tablets.value = updated
        store?.saveTablets(updated)
    }

    fun deleteTablet(tabletId: String) {
        val updated = _tablets.value.filterNot { it.id == tabletId }
        _tablets.value = updated
        store?.saveTablets(updated)
    }

    fun addPartnerTask(
        title: String,
        category: PartnerTaskCategory,
        note: String,
        assignee: TaskAssignee = TaskAssignee.BOTH
    ) {
        val next = PartnerCareTask(
            id = "g_pt_${UUID.randomUUID()}",
            journeyId = "guest_local",
            title = title.trim().take(100),
            category = category.name,
            note = note.trim().take(200),
            completed = false,
            assignee = assignee.name
        )
        val updated = listOf(next) + _partnerTasks.value
        _partnerTasks.value = updated
        store?.savePartnerTasks(updated)
        _toastMessage.value = "Added to shared checklist."
    }

    fun togglePartnerTask(task: PartnerCareTask) {
        val nextDone = !task.completed
        val byName = if (nextDone) _profile.value.displayName else ""
        val byRole = if (nextDone) _profile.value.role else ""
        val updated = _partnerTasks.value.map {
            if (it.id == task.id) {
                it.copy(
                    completed = nextDone,
                    completedByName = byName,
                    completedByRole = byRole
                )
            } else it
        }.sortedWith(compareBy<PartnerCareTask> { it.completed }.thenBy { it.category })
        _partnerTasks.value = updated
        store?.savePartnerTasks(updated)
    }

    fun deletePartnerTask(taskId: String) {
        val updated = _partnerTasks.value.filterNot { it.id == taskId }
        _partnerTasks.value = updated
        store?.savePartnerTasks(updated)
    }

    fun saveKickSession(
        startedAtMillis: Long,
        endedAtMillis: Long,
        durationSeconds: Long,
        kickCount: Int,
        kickTimestampsMillis: List<Long>,
        strength: KickStrength,
        note: String
    ) {
        val safeKicks = kickCount.coerceIn(1, 200)
        val safeStart = startedAtMillis.coerceAtLeast(0L)
        val safeEnd = endedAtMillis.coerceAtLeast(safeStart)
        val session = KickSession(
            id = "g_kick_${UUID.randomUUID()}",
            journeyId = "guest_local",
            memberUids = listOf("guest"),
            dateKey = dateKeyOf(safeStart),
            startedAtMillis = safeStart,
            endedAtMillis = safeEnd,
            durationSeconds = durationSeconds.coerceIn(0L, 14400L),
            kickCount = safeKicks.toLong(),
            kickTimestampsMillis = kickTimestampsMillis.take(200),
            targetReached = safeKicks >= 10,
            strength = strength.name,
            note = note.trim().take(200),
            recordedByUid = "guest",
            recordedByName = _profile.value.displayName
        )
        val updated = (listOf(session) + _kickSessions.value).sortedByDescending { it.startedAtMillis }
        _kickSessions.value = updated
        store?.saveKickSessions(updated)
        updateLog(session.dateKey) { log ->
            log.copy(kickCount = (log.kickCount + safeKicks).coerceIn(0L, 300L))
        }
        _toastMessage.value = "Saved kick session ($safeKicks kicks) to history."
    }

    fun deleteKickSession(sessionId: String) {
        val updated = _kickSessions.value.filterNot { it.id == sessionId }
        _kickSessions.value = updated
        store?.saveKickSessions(updated)
    }

    fun selectSanctuaryMinutes(minutes: Int) {
        if (_sanctuaryTimer.value.running) return
        _sanctuaryTimer.value = _sanctuaryTimer.value.copy(
            selectedMinutes = minutes,
            remainingSeconds = minutes * 60
        )
    }

    fun setActiveSoundState(sound: CalmSoundCue?) {
        _sanctuaryTimer.value = _sanctuaryTimer.value.copy(activeSound = sound)
    }

    fun setBreathHapticsActive(active: Boolean) {
        _sanctuaryTimer.value = _sanctuaryTimer.value.copy(breathHapticsActive = active)
    }

    fun startSanctuarySession(openEyesRestOverlay: Boolean, onBreathPulse: () -> Unit) {
        timerJob?.cancel()
        val totalSeconds = _sanctuaryTimer.value.selectedMinutes * 60
        _sanctuaryTimer.value = _sanctuaryTimer.value.copy(
            running = true,
            eyesRestOverlayActive = openEyesRestOverlay,
            remainingSeconds = totalSeconds
        )
        timerJob = viewModelScope.launch {
            var elapsed = 0
            while (_sanctuaryTimer.value.remainingSeconds > 0 && _sanctuaryTimer.value.running) {
                delay(1000L)
                elapsed++
                val next = (_sanctuaryTimer.value.remainingSeconds - 1).coerceAtLeast(0)
                _sanctuaryTimer.value = _sanctuaryTimer.value.copy(remainingSeconds = next)
                if (_sanctuaryTimer.value.breathHapticsActive && elapsed % 12 == 0) {
                    onBreathPulse()
                }
            }
            val completedMins = (elapsed / 60).coerceAtLeast(if (elapsed >= 20) 1 else 0)
            if (completedMins > 0) {
                logScreenFreeMinutes(completedMins)
                _toastMessage.value = "Logged $completedMins screen-free rest min."
            }
            _sanctuaryTimer.value = _sanctuaryTimer.value.copy(
                running = false,
                eyesRestOverlayActive = false,
                remainingSeconds = _sanctuaryTimer.value.selectedMinutes * 60
            )
        }
    }

    fun stopSanctuarySession() {
        val state = _sanctuaryTimer.value
        val elapsedSec = (state.selectedMinutes * 60) - state.remainingSeconds
        timerJob?.cancel()
        timerJob = null
        val minsEarned = elapsedSec / 60
        if (minsEarned >= 1) {
            logScreenFreeMinutes(minsEarned)
            _toastMessage.value = "Saved $minsEarned screen-free min."
        }
        _sanctuaryTimer.value = state.copy(
            running = false,
            eyesRestOverlayActive = false,
            remainingSeconds = state.selectedMinutes * 60
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private fun defaultProfile() = UserProfile(
            id = "guest",
            userId = "guest",
            displayName = "Maa (Guest)",
            role = ParentRole.MOTHER.name,
            journeyId = "guest_local",
            calmSoundEnabled = true,
            warmHapticsEnabled = true,
            dailyScreenFreeGoalMins = 45L
        )

        private fun defaultJourney() = PregnancyJourney(
            id = "guest_local",
            creatorUid = "guest",
            memberUids = listOf("guest"),
            motherName = "Maa (Guest)",
            fatherName = "",
            babyNickname = "Little Lotus",
            dueDateEpochDay = defaultDueDateEpochDay(),
            inviteCode = "GUEST",
            latestBlessing = "Take a slow breath, sip warm water, and rest your eyes for a few quiet minutes.",
            latestBlessingFrom = "Garbha Veda",
            triviaScore = 0L,
            completedStoriesCount = 0L,
            screenFreeMinutesTotal = 0L
        )

        private fun defaultReminders() = listOf(
            CareReminder(
                id = "g_rem_1",
                journeyId = "guest_local",
                title = "Morning warm water & soaked almonds",
                timeLabel = "07:30 AM",
                hourOfDay = 7L,
                minuteOfHour = 30L,
                category = ReminderCategory.NUTRITION.name,
                soundCue = CalmSoundCue.BREEZE.name,
                enabled = true
            ),
            CareReminder(
                id = "g_rem_2",
                journeyId = "guest_local",
                title = "Prenatal vitamins & folic acid",
                timeLabel = "09:00 AM",
                hourOfDay = 9L,
                minuteOfHour = 0L,
                category = ReminderCategory.VITAMIN.name,
                soundCue = CalmSoundCue.CHIMES.name,
                enabled = true
            ),
            CareReminder(
                id = "g_rem_3",
                journeyId = "guest_local",
                title = "15-min evening walk & slow breathing",
                timeLabel = "05:30 PM",
                hourOfDay = 17L,
                minuteOfHour = 30L,
                category = ReminderCategory.MOVEMENT.name,
                soundCue = CalmSoundCue.RIVER.name,
                enabled = true
            ),
            CareReminder(
                id = "g_rem_4",
                journeyId = "guest_local",
                title = "Sanatana Dharma story & eyes-rest break",
                timeLabel = "08:30 PM",
                hourOfDay = 20L,
                minuteOfHour = 30L,
                category = ReminderCategory.REST.name,
                soundCue = CalmSoundCue.RAIN.name,
                enabled = true
            )
        )

        private fun defaultTablets() = listOf(
            PrenatalTablet(
                id = "g_tab_1",
                journeyId = "guest_local",
                name = "Folic Acid 5mg",
                dosage = "1 tablet",
                mealTiming = TabletMealTiming.AFTER_MEAL.name,
                timeLabel = "08:30 AM",
                hourOfDay = 8L,
                minuteOfHour = 30L,
                soundCue = CalmSoundCue.CHIMES.name,
                reminderEnabled = true
            ),
            PrenatalTablet(
                id = "g_tab_2",
                journeyId = "guest_local",
                name = "Calcium + Vitamin D3",
                dosage = "1 tablet",
                mealTiming = TabletMealTiming.AFTER_MEAL.name,
                timeLabel = "02:00 PM",
                hourOfDay = 14L,
                minuteOfHour = 0L,
                soundCue = CalmSoundCue.BREEZE.name,
                reminderEnabled = true
            ),
            PrenatalTablet(
                id = "g_tab_3",
                journeyId = "guest_local",
                name = "Iron + Vitamin C",
                dosage = "1 tablet",
                mealTiming = TabletMealTiming.AFTER_MEAL.name,
                timeLabel = "09:00 PM",
                hourOfDay = 21L,
                minuteOfHour = 0L,
                soundCue = CalmSoundCue.RAIN.name,
                reminderEnabled = true
            )
        )

        private fun defaultPartnerTasks() = listOf(
            PartnerCareTask(
                id = "g_pt_1",
                journeyId = "guest_local",
                title = "Soak 5 almonds & raisins overnight",
                category = PartnerTaskCategory.DAILY_CARE.name,
                note = "A gentle daily nourishment gesture",
                completed = false
            ),
            PartnerCareTask(
                id = "g_pt_2",
                journeyId = "guest_local",
                title = "10-min gentle foot & lower-back massage",
                category = PartnerTaskCategory.DAILY_CARE.name,
                note = "Helps relieve swelling and invite deep sleep",
                completed = false
            ),
            PartnerCareTask(
                id = "g_pt_3",
                journeyId = "guest_local",
                title = "Keep scan file, reports & ID ready for OB visit",
                category = PartnerTaskCategory.DOCTOR_PREP.name,
                note = "One calm folder for every checkup",
                completed = false
            ),
            PartnerCareTask(
                id = "g_pt_4",
                journeyId = "guest_local",
                title = "Pack soft cotton gowns & slip-on slippers",
                category = PartnerTaskCategory.HOSPITAL_BAG.name,
                note = "Ready in advance for stress-free arrival",
                completed = false
            ),
            PartnerCareTask(
                id = "g_pt_5",
                journeyId = "guest_local",
                title = "Pack baby swaddles, caps & soft mittens",
                category = PartnerTaskCategory.HOSPITAL_BAG.name,
                note = "Pre-washed in gentle baby detergent",
                completed = false
            ),
            PartnerCareTask(
                id = "g_pt_6",
                journeyId = "guest_local",
                title = "Whisper a loving blessing to baby tonight",
                category = PartnerTaskCategory.SURPRISE.name,
                note = "Baby recognizes your soothing voice",
                completed = false,
                assignee = TaskAssignee.FATHER.name
            )
        )

        private fun defaultMilestones() = listOf(
            MilestoneNote(
                id = "g_ms_1",
                journeyId = "guest_local",
                title = "First Heartbeat & Early Ultrasound",
                content = "Listening to baby's steady heartbeat together for the very first time.",
                pregnancyWeek = 8L,
                category = MilestoneCategory.SCAN.name,
                authorUid = "guest",
                authorName = "Maa & Paa",
                authorRole = ParentRole.MOTHER.name,
                completed = false
            ),
            MilestoneNote(
                id = "g_ms_2",
                journeyId = "guest_local",
                title = "First Baby Kick Felt Together",
                content = "Celebrating the first gentle flutter felt by both parents.",
                pregnancyWeek = 20L,
                category = MilestoneCategory.FIRST_KICK.name,
                authorUid = "guest",
                authorName = "Maa & Paa",
                authorRole = ParentRole.MOTHER.name,
                completed = false
            ),
            MilestoneNote(
                id = "g_ms_3",
                journeyId = "guest_local",
                title = "20-Week Anomaly Scan & Growth Check",
                content = "Reviewing baby's growth milestone and blessings together.",
                pregnancyWeek = 20L,
                category = MilestoneCategory.SCAN.name,
                authorUid = "guest",
                authorName = "Maa & Paa",
                authorRole = ParentRole.MOTHER.name,
                completed = false
            ),
            MilestoneNote(
                id = "g_ms_4",
                journeyId = "guest_local",
                title = "Hospital Bag & Birth Plan Ready",
                content = "Aligned on birth wishes, clinic route, and baby's homecoming essentials.",
                pregnancyWeek = 34L,
                category = MilestoneCategory.PARTNER.name,
                authorUid = "guest",
                authorName = "Maa & Paa",
                authorRole = ParentRole.FATHER.name,
                completed = false
            )
        )
    }
}
