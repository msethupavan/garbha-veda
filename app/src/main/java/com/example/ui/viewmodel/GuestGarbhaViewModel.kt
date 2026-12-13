package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CalmSoundCue
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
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
import com.example.data.model.UserProfile
import com.example.data.model.dateKeyDaysAgo
import com.example.data.model.defaultDueDateEpochDay
import com.example.data.model.todayDateKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Purely on-device ViewModel for Guest Mode. Never touches Firestore or anonymous auth,
 * letting users try every screen immediately while keeping cloud sync gated behind Google Sign-In.
 */
class GuestGarbhaViewModel : ViewModel() {

    private val _profile = MutableStateFlow(
        UserProfile(
            id = "guest",
            userId = "guest",
            displayName = "Maa (Guest)",
            role = ParentRole.MOTHER.name,
            journeyId = "guest_local",
            calmSoundEnabled = true,
            warmHapticsEnabled = true,
            dailyScreenFreeGoalMins = 45L
        )
    )
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _journey = MutableStateFlow(
        PregnancyJourney(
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
            screenFreeMinutesTotal = 15L
        )
    )
    val journey: StateFlow<PregnancyJourney> = _journey.asStateFlow()

    private val _healthLogs = MutableStateFlow(
        listOf(
            DailyHealthLog(
                id = todayDateKey(),
                journeyId = "guest_local",
                memberUids = listOf("guest"),
                dateKey = todayDateKey(),
                waterGlasses = 3L,
                kickCount = 2L,
                sleepHours = 7.5,
                mood = MaternalMood.SERENE.name,
                vitaminsTaken = true,
                screenFreeMinutes = 15L,
                takenTabletNames = listOf("Folic Acid 5mg"),
                completedRoutineTitles = listOf("Morning warm water & soaked almonds"),
                updatedByUid = "guest"
            ),
            DailyHealthLog(
                id = dateKeyDaysAgo(1),
                journeyId = "guest_local",
                memberUids = listOf("guest"),
                dateKey = dateKeyDaysAgo(1),
                waterGlasses = 8L,
                kickCount = 9L,
                sleepHours = 8.0,
                mood = MaternalMood.GRATEFUL.name,
                vitaminsTaken = true,
                screenFreeMinutes = 35L,
                weightKg = 62.4,
                bloodPressure = "116/74",
                takenTabletNames = listOf("Folic Acid 5mg", "Calcium + Vitamin D3", "Iron + Vitamin C"),
                completedRoutineTitles = listOf("Morning warm water & soaked almonds", "15-min evening walk & slow breathing"),
                updatedByUid = "guest"
            ),
            DailyHealthLog(
                id = dateKeyDaysAgo(2),
                journeyId = "guest_local",
                memberUids = listOf("guest"),
                dateKey = dateKeyDaysAgo(2),
                waterGlasses = 7L,
                kickCount = 6L,
                sleepHours = 7.0,
                mood = MaternalMood.JOYFUL.name,
                vitaminsTaken = true,
                screenFreeMinutes = 25L,
                takenTabletNames = listOf("Folic Acid 5mg", "Calcium + Vitamin D3"),
                completedRoutineTitles = listOf("Sanatana Dharma story & eyes-rest break"),
                updatedByUid = "guest"
            )
        )
    )
    val healthLogs: StateFlow<List<DailyHealthLog>> = _healthLogs.asStateFlow()

    private fun updateTodayLog(transform: (DailyHealthLog) -> DailyHealthLog) {
        val today = todayDateKey()
        val current = _healthLogs.value
        val existing = current.firstOrNull { it.dateKey == today } ?: DailyHealthLog(
            id = today,
            journeyId = "guest_local",
            memberUids = listOf("guest"),
            dateKey = today,
            updatedByUid = "guest"
        )
        val updated = transform(existing)
        _healthLogs.value = (listOf(updated) + current.filterNot { it.dateKey == today })
            .sortedByDescending { it.dateKey }
    }

    private val _reminders = MutableStateFlow(
        listOf(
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
    )
    val reminders: StateFlow<List<CareReminder>> = _reminders.asStateFlow()

    private val _appointments = MutableStateFlow(
        listOf(
            DoctorAppointment(
                id = "g_appt_1",
                journeyId = "guest_local",
                title = "Mid-Pregnancy Anomaly Scan",
                doctorName = "OB-GYN Checkup",
                clinicLocation = "Tap + to add your clinic",
                dateText = "Next Week",
                timeText = "10:30 AM",
                epochMillis = System.currentTimeMillis() + 604_800_000L,
                notes = "Ask about iron dosage & gentle stretches",
                completed = false
            )
        )
    )
    val appointments: StateFlow<List<DoctorAppointment>> = _appointments.asStateFlow()

    private val _milestones = MutableStateFlow(
        listOf(
            MilestoneNote(
                id = "g_note_1",
                journeyId = "guest_local",
                title = "First Butterfly Flutter",
                content = "Felt a tiny gentle flutter right after evening tea. Smiling with so much gratitude today.",
                pregnancyWeek = 20L,
                category = MilestoneCategory.FIRST_KICK.name,
                authorUid = "guest",
                authorName = "Maa (Guest)",
                authorRole = ParentRole.MOTHER.name
            )
        )
    )
    val milestones: StateFlow<List<MilestoneNote>> = _milestones.asStateFlow()

    private val _tablets = MutableStateFlow(
        listOf(
            PrenatalTablet(
                id = "g_tab_1",
                journeyId = "guest_local",
                name = "Folic Acid 5mg",
                dosage = "1 tablet",
                mealTiming = TabletMealTiming.AFTER_MEAL.name,
                timeLabel = "08:30 AM",
                hourOfDay = 8L,
                minuteOfHour = 30L,
                notes = "After breakfast for healthy baby growth",
                soundCue = CalmSoundCue.CHIMES.name,
                reminderEnabled = true,
                lastTakenDate = todayDateKey()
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
                notes = "After lunch • keep 2 hrs away from Iron",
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
                notes = "After dinner with water or amla/citrus",
                soundCue = CalmSoundCue.RAIN.name,
                reminderEnabled = true
            )
        )
    )
    val tablets: StateFlow<List<PrenatalTablet>> = _tablets.asStateFlow()

    private val _partnerTasks = MutableStateFlow(
        listOf(
            PartnerCareTask(
                id = "g_pt_1",
                journeyId = "guest_local",
                title = "Bring warm saffron milk or soaked almonds",
                category = PartnerTaskCategory.DAILY_CARE.name,
                note = "A gentle daily nourishment gesture",
                completed = true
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
                title = "Pack Maa's soft cotton gowns & slip-on slippers",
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
                note = "Baby recognizes Pita's soothing voice",
                completed = false
            )
        )
    )
    val partnerTasks: StateFlow<List<PartnerCareTask>> = _partnerTasks.asStateFlow()

    private val _sanctuaryTimer = MutableStateFlow(SanctuaryTimerState())
    val sanctuaryTimer: StateFlow<SanctuaryTimerState> = _sanctuaryTimer.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var timerJob: Job? = null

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

    fun recordBabyKick() {
        updateTodayLog { log ->
            log.copy(kickCount = (log.kickCount + 1L).coerceIn(0L, 300L))
        }
    }

    fun selectMood(mood: MaternalMood) {
        updateTodayLog { log -> log.copy(mood = mood.name) }
    }

    fun toggleVitamins() {
        updateTodayLog { log -> log.copy(vitaminsTaken = !log.vitaminsTaken) }
    }

    fun updateVitals(sleepHours: Double, weightKg: Double?, bloodPressure: String?) {
        updateTodayLog { log ->
            log.copy(
                sleepHours = sleepHours.coerceIn(0.0, 24.0),
                weightKg = weightKg,
                bloodPressure = bloodPressure
            )
        }
        _toastMessage.value = "Vitals saved to local history (sign in with Google to sync with partner)."
    }

    fun sendPartnerBlessing(message: String) {
        _journey.value = _journey.value.copy(
            latestBlessing = message.trim().take(200),
            latestBlessingFrom = _profile.value.displayName
        )
        _toastMessage.value = "Note saved locally. Sign in with Google to send live to your spouse."
    }

    fun updateJourneyInfo(babyNickname: String, dueDateEpochDay: Long) {
        _journey.value = _journey.value.copy(
            babyNickname = babyNickname.trim().take(40).ifBlank { "Little Lotus" },
            dueDateEpochDay = dueDateEpochDay.coerceIn(18000L, 32000L)
        )
        _toastMessage.value = "Baby age & details updated."
    }

    fun updateCalmPreferences(soundEnabled: Boolean, hapticsEnabled: Boolean, screenFreeGoal: Long) {
        _profile.value = _profile.value.copy(
            calmSoundEnabled = soundEnabled,
            warmHapticsEnabled = hapticsEnabled,
            dailyScreenFreeGoalMins = screenFreeGoal.coerceIn(5L, 480L)
        )
    }

    fun recordTriviaPoint() {
        _journey.value = _journey.value.copy(triviaScore = _journey.value.triviaScore + 10L)
    }

    fun recordStoryCompleted() {
        _journey.value = _journey.value.copy(completedStoriesCount = _journey.value.completedStoriesCount + 1L)
        _toastMessage.value = "Story marked complete!"
    }

    fun logScreenFreeMinutes(minutes: Int) {
        if (minutes <= 0) return
        updateTodayLog { log -> log.copy(screenFreeMinutes = log.screenFreeMinutes + minutes) }
        _journey.value = _journey.value.copy(screenFreeMinutesTotal = _journey.value.screenFreeMinutesTotal + minutes)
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
        _reminders.value = (_reminders.value + next).sortedWith(compareBy<CareReminder> { it.hourOfDay }.thenBy { it.minuteOfHour })
        _toastMessage.value = "Daily routine added locally."
    }

    fun toggleReminderDone(reminder: CareReminder) {
        val wasDone = reminder.completedToday()
        val nextDate = if (wasDone) "" else todayDateKey()
        _reminders.value = _reminders.value.map {
            if (it.id == reminder.id) it.copy(lastCompletedDate = nextDate) else it
        }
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
        _reminders.value = _reminders.value.map {
            if (it.id == reminder.id) it.copy(enabled = enabled) else it
        }
    }

    fun deleteReminder(reminderId: String) {
        _reminders.value = _reminders.value.filterNot { it.id == reminderId }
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
        _appointments.value = listOf(next) + _appointments.value
        _toastMessage.value = "Doctor visit saved locally."
    }

    fun toggleAppointmentDone(appointment: DoctorAppointment) {
        _appointments.value = _appointments.value.map {
            if (it.id == appointment.id) it.copy(completed = !it.completed) else it
        }
    }

    fun deleteAppointment(appointmentId: String) {
        _appointments.value = _appointments.value.filterNot { it.id == appointmentId }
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
        _milestones.value = listOf(next) + _milestones.value
        _toastMessage.value = "Milestone memory saved locally."
    }

    fun deleteMilestone(milestoneId: String) {
        _milestones.value = _milestones.value.filterNot { it.id == milestoneId }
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
        _tablets.value = (_tablets.value + next)
            .sortedWith(compareBy<PrenatalTablet> { it.hourOfDay }.thenBy { it.minuteOfHour }.thenBy { it.name })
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
        _tablets.value = _tablets.value.map { tab ->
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
        _toastMessage.value = "${name.trim()} updated ($timeLabel)."
    }

    fun toggleTabletTaken(tablet: PrenatalTablet) {
        val wasTaken = tablet.takenToday()
        val nextDate = if (wasTaken) "" else todayDateKey()
        _tablets.value = _tablets.value.map {
            if (it.id == tablet.id) it.copy(lastTakenDate = nextDate) else it
        }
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
        _tablets.value = _tablets.value.map {
            if (it.id == tablet.id) it.copy(reminderEnabled = enabled) else it
        }
    }

    fun deleteTablet(tabletId: String) {
        _tablets.value = _tablets.value.filterNot { it.id == tabletId }
    }

    fun addPartnerTask(title: String, category: PartnerTaskCategory, note: String) {
        val next = PartnerCareTask(
            id = "g_pt_${UUID.randomUUID()}",
            journeyId = "guest_local",
            title = title.trim().take(100),
            category = category.name,
            note = note.trim().take(200),
            completed = false
        )
        _partnerTasks.value = listOf(next) + _partnerTasks.value
        _toastMessage.value = "Added to Pita's Care Checklist."
    }

    fun togglePartnerTask(task: PartnerCareTask) {
        _partnerTasks.value = _partnerTasks.value.map {
            if (it.id == task.id) it.copy(completed = !it.completed) else it
        }.sortedWith(compareBy<PartnerCareTask> { it.completed }.thenBy { it.category })
    }

    fun deletePartnerTask(taskId: String) {
        _partnerTasks.value = _partnerTasks.value.filterNot { it.id == taskId }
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
}
