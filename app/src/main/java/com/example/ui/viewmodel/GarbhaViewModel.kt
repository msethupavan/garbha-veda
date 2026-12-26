package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.model.todayDateKey
import com.example.data.remote.GarbhaRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class SanctuaryTimerState(
    val running: Boolean = false,
    val eyesRestOverlayActive: Boolean = false,
    val selectedMinutes: Int = 15,
    val remainingSeconds: Int = 15 * 60,
    val activeSound: CalmSoundCue? = null,
    val breathHapticsActive: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class GarbhaViewModel(
    private val repository: GarbhaRepository,
    val currentUserId: String
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _sanctuaryTimer = MutableStateFlow(SanctuaryTimerState())
    val sanctuaryTimer: StateFlow<SanctuaryTimerState> = _sanctuaryTimer.asStateFlow()

    private var timerJob: Job? = null
    private var lastSyncedMemberSignature: String = ""

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> handleFlowError(error, "profile") { emit(it) } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val activeJourneyIdFlow = profileState.map { state ->
        (state as? UiState.Success)?.data?.journeyId?.takeIf { it.isNotBlank() }
    }

    val journeyState: StateFlow<UiState<PregnancyJourney?>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) {
                flowOf<UiState<PregnancyJourney?>>(UiState.Success(null))
            } else {
                repository.observeJourney(journeyId, currentUserId)
                    .map<PregnancyJourney?, UiState<PregnancyJourney?>> { journey ->
                        if (journey != null && journey.memberUids.size == 2) {
                            val signature = "${journey.id}:${journey.memberUids.joinToString(",")}"
                            if (signature != lastSyncedMemberSignature) {
                                lastSyncedMemberSignature = signature
                                viewModelScope.launch {
                                    repository.syncSubcollectionMembers(journey.id, journey.memberUids)
                                }
                            }
                        }
                        UiState.Success(journey)
                    }
                    .catch { error -> handleFlowError(error, "journey") { emit(it) } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val healthLogsState: StateFlow<UiState<List<DailyHealthLog>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<DailyHealthLog>>>(UiState.Success(emptyList()))
            else repository.observeHealthLogs(journeyId, currentUserId)
                .map<List<DailyHealthLog>, UiState<List<DailyHealthLog>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "health_logs") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val remindersState: StateFlow<UiState<List<CareReminder>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<CareReminder>>>(UiState.Success(emptyList()))
            else repository.observeReminders(journeyId, currentUserId)
                .map<List<CareReminder>, UiState<List<CareReminder>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "reminders") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val appointmentsState: StateFlow<UiState<List<DoctorAppointment>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<DoctorAppointment>>>(UiState.Success(emptyList()))
            else repository.observeAppointments(journeyId, currentUserId)
                .map<List<DoctorAppointment>, UiState<List<DoctorAppointment>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "appointments") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val milestonesState: StateFlow<UiState<List<MilestoneNote>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<MilestoneNote>>>(UiState.Success(emptyList()))
            else repository.observeMilestones(journeyId, currentUserId)
                .map<List<MilestoneNote>, UiState<List<MilestoneNote>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "milestones") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val tabletsState: StateFlow<UiState<List<PrenatalTablet>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<PrenatalTablet>>>(UiState.Success(emptyList()))
            else repository.observeTablets(journeyId, currentUserId)
                .map<List<PrenatalTablet>, UiState<List<PrenatalTablet>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "tablets") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val partnerTasksState: StateFlow<UiState<List<PartnerCareTask>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<PartnerCareTask>>>(UiState.Success(emptyList()))
            else repository.observePartnerTasks(journeyId, currentUserId)
                .map<List<PartnerCareTask>, UiState<List<PartnerCareTask>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "partner_tasks") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val kickSessionsState: StateFlow<UiState<List<KickSession>>> = activeJourneyIdFlow
        .flatMapLatest { journeyId ->
            if (journeyId == null) flowOf<UiState<List<KickSession>>>(UiState.Success(emptyList()))
            else repository.observeKickSessions(journeyId, currentUserId)
                .map<List<KickSession>, UiState<List<KickSession>>> { UiState.Success(it) }
                .catch { error -> handleFlowError(error, "kick_sessions") { emit(it) } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private suspend fun handleFlowError(
        error: Throwable,
        tag: String,
        emitError: suspend (UiState.Error) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("GarbhaVM", "Error observing $tag", rootError)
        emitError(UiState.Error(rootError.localizedMessage ?: "Unable to sync $tag right now."))
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun postToast(message: String) {
        _toastMessage.value = message
    }

    private fun currentJourney(): PregnancyJourney? = (journeyState.value as? UiState.Success)?.data
    private fun currentProfile(): UserProfile? = (profileState.value as? UiState.Success)?.data
    private fun todayHealthLog(): DailyHealthLog? = healthLogFor(todayDateKey())
    private fun healthLogFor(dateKey: String): DailyHealthLog? =
        (healthLogsState.value as? UiState.Success)?.data?.firstOrNull { it.dateKey == dateKey }

    // --- ONBOARDING ACTIONS ---

    fun createJourney(
        displayName: String,
        role: ParentRole,
        babyNickname: String,
        dueDateEpochDay: Long
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createJourneyAndProfile(displayName, role, babyNickname, dueDateEpochDay)
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.value = "Your Garbha Veda sanctuary is ready!"
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not create journey."
            }
        }
    }

    fun joinPartnerJourney(inviteCode: String, displayName: String, role: ParentRole) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.joinJourneyByInviteCode(inviteCode, displayName, role)
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.value = "Connected! Your journeys are now synced together."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not connect with that invite code."
            }
        }
    }

    // --- HEALTH & JOURNEY ACTIONS ---

    fun adjustWater(delta: Int) {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        val nextWater = ((existing?.waterGlasses ?: 0L) + delta).coerceIn(0L, 25L)
        saveHealth(
            journey = journey,
            existing = existing,
            water = nextWater,
            kicks = existing?.kickCount ?: 0L,
            sleep = existing?.sleepHours,
            mood = existing?.parsedMood(),
            vitamins = existing?.vitaminsTaken ?: false,
            screenFree = existing?.screenFreeMinutes ?: 0L
        )
    }

    fun recordBabyKick() {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        val nextKicks = ((existing?.kickCount ?: 0L) + 1L).coerceIn(0L, 300L)
        saveHealth(
            journey = journey,
            existing = existing,
            water = existing?.waterGlasses ?: 0L,
            kicks = nextKicks,
            sleep = existing?.sleepHours,
            mood = existing?.parsedMood(),
            vitamins = existing?.vitaminsTaken ?: false,
            screenFree = existing?.screenFreeMinutes ?: 0L
        )
    }

    fun selectMood(mood: MaternalMood) {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        saveHealth(
            journey = journey,
            existing = existing,
            water = existing?.waterGlasses ?: 0L,
            kicks = existing?.kickCount ?: 0L,
            sleep = existing?.sleepHours,
            mood = mood,
            vitamins = existing?.vitaminsTaken ?: false,
            screenFree = existing?.screenFreeMinutes ?: 0L
        )
    }

    fun toggleVitamins() {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        saveHealth(
            journey = journey,
            existing = existing,
            water = existing?.waterGlasses ?: 0L,
            kicks = existing?.kickCount ?: 0L,
            sleep = existing?.sleepHours,
            mood = existing?.parsedMood(),
            vitamins = !(existing?.vitaminsTaken ?: false),
            screenFree = existing?.screenFreeMinutes ?: 0L
        )
    }

    fun updateVitals(sleepHours: Double?, weightKg: Double?, bloodPressure: String?) {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        viewModelScope.launch {
            val res = repository.upsertHealthLog(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                existingLog = existing,
                waterGlasses = existing?.waterGlasses ?: 0L,
                kickCount = existing?.kickCount ?: 0L,
                sleepHours = sleepHours,
                mood = existing?.parsedMood(),
                vitaminsTaken = existing?.vitaminsTaken ?: false,
                screenFreeMinutes = existing?.screenFreeMinutes ?: 0L,
                weightKg = weightKg,
                bloodPressure = bloodPressure
            )
            res.onSuccess { _toastMessage.value = "Daily vitals synced with partner." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to save vitals." }
        }
    }

    /** Fills in sleep or mood for a past day, from History. */
    fun addToDay(dateKey: String, sleepHours: Double?, mood: MaternalMood?) {
        val journey = currentJourney() ?: return
        val existing = healthLogFor(dateKey) ?: return
        saveHealth(
            journey = journey,
            existing = existing,
            water = existing.waterGlasses,
            kicks = existing.kickCount,
            sleep = sleepHours ?: existing.sleepHours,
            mood = mood ?: existing.parsedMood(),
            vitamins = existing.vitaminsTaken,
            screenFree = existing.screenFreeMinutes
        )
    }

    private fun saveHealth(
        journey: PregnancyJourney,
        existing: DailyHealthLog?,
        water: Long,
        kicks: Long,
        sleep: Double?,
        mood: MaternalMood?,
        vitamins: Boolean,
        screenFree: Long
    ) {
        viewModelScope.launch {
            val res = repository.upsertHealthLog(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                existingLog = existing,
                waterGlasses = water,
                kickCount = kicks,
                sleepHours = sleep,
                mood = mood,
                vitaminsTaken = vitamins,
                screenFreeMinutes = screenFree
            )
            res.onFailure { _toastMessage.value = it.localizedMessage ?: "Could not sync health log." }
        }
    }

    fun sendPartnerBlessing(message: String) {
        val journey = currentJourney() ?: return
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = repository.sendPartnerBlessing(journey.id, message, profile.displayName)
            res.onSuccess { _toastMessage.value = "Warm blessing sent to your shared sanctuary." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not send blessing." }
        }
    }

    fun updateJourneyInfo(babyNickname: String, dueDateEpochDay: Long) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.updateJourneyDetails(journey.id, babyNickname, dueDateEpochDay)
            res.onSuccess { _toastMessage.value = "Journey details updated." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed." }
        }
    }

    fun updateCalmPreferences(soundEnabled: Boolean, hapticsEnabled: Boolean, screenFreeGoal: Long) {
        viewModelScope.launch {
            val res = repository.updateUserCalmPreferences(soundEnabled, hapticsEnabled, screenFreeGoal)
            res.onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update preferences." }
        }
    }

    fun recordTriviaPoint() {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.incrementJourneyStats(journey.id, triviaPointsDelta = 10L)
        }
    }

    fun recordStoryCompleted() {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.incrementJourneyStats(journey.id, storiesDelta = 1L)
            _toastMessage.value = "Dharma story blessed and shared to your journey!"
        }
    }

    fun logScreenFreeMinutes(minutes: Int) {
        if (minutes <= 0) return
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        val nextToday = ((existing?.screenFreeMinutes ?: 0L) + minutes).coerceIn(0L, 1440L)
        saveHealth(
            journey = journey,
            existing = existing,
            water = existing?.waterGlasses ?: 0L,
            kicks = existing?.kickCount ?: 0L,
            sleep = existing?.sleepHours,
            mood = existing?.parsedMood(),
            vitamins = existing?.vitaminsTaken ?: false,
            screenFree = nextToday
        )
        viewModelScope.launch {
            repository.incrementJourneyStats(journey.id, screenFreeMinsDelta = minutes.toLong())
        }
    }

    // --- REMINDERS & APPOINTMENTS ---

    fun addReminder(
        title: String,
        timeLabel: String,
        hour: Int,
        minute: Int,
        category: ReminderCategory,
        soundCue: CalmSoundCue
    ) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.addCareReminder(
                journey.id, journey.memberUids, title, timeLabel, hour, minute, category, soundCue
            )
            res.onSuccess { _toastMessage.value = "Daily calm reminder added for both of you." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add reminder." }
        }
    }

    fun toggleReminderDone(reminder: CareReminder) {
        val journey = currentJourney() ?: return
        val profile = currentProfile()
        val existing = todayHealthLog()
        val wasCompleted = reminder.completedToday()
        val updatedRoutines = if (wasCompleted) {
            (existing?.completedRoutineTitles ?: emptyList()).filterNot { it == reminder.title }
        } else {
            ((existing?.completedRoutineTitles ?: emptyList()) + reminder.title).distinct()
        }
        viewModelScope.launch {
            repository.toggleReminderCompletedToday(
                journeyId = journey.id,
                reminderId = reminder.id,
                currentlyCompleted = wasCompleted,
                completedByName = profile?.displayName.orEmpty(),
                completedByRole = profile?.role.orEmpty()
            )
            repository.upsertHealthLog(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                existingLog = existing,
                waterGlasses = existing?.waterGlasses ?: 0L,
                kickCount = existing?.kickCount ?: 0L,
                sleepHours = existing?.sleepHours,
                mood = existing?.parsedMood(),
                vitaminsTaken = existing?.vitaminsTaken ?: false,
                screenFreeMinutes = existing?.screenFreeMinutes ?: 0L,
                completedRoutineTitles = updatedRoutines
            )
        }
    }

    fun toggleReminderEnabled(reminder: CareReminder, enabled: Boolean) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.toggleReminderEnabled(journey.id, reminder.id, enabled)
        }
    }

    fun deleteReminder(reminderId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deleteCareReminder(journey.id, reminderId)
        }
    }

    fun addAppointment(
        title: String,
        doctorName: String,
        clinicLocation: String,
        dateText: String,
        timeText: String,
        epochMillis: Long,
        notes: String
    ) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.addDoctorAppointment(
                journey.id, journey.memberUids, title, doctorName, clinicLocation, dateText, timeText, epochMillis, notes
            )
            res.onSuccess { _toastMessage.value = "Doctor visit saved to shared schedule." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save appointment." }
        }
    }

    fun toggleAppointmentDone(appointment: DoctorAppointment) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.toggleAppointmentCompleted(journey.id, appointment.id, !appointment.completed)
        }
    }

    fun deleteAppointment(appointmentId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deleteDoctorAppointment(journey.id, appointmentId)
        }
    }

    // --- MILESTONE NOTES ---

    fun addMilestone(title: String, content: String, week: Int, category: MilestoneCategory) {
        val journey = currentJourney() ?: return
        val profile = currentProfile() ?: return
        viewModelScope.launch {
            val res = repository.addMilestoneNote(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                title = title,
                content = content,
                pregnancyWeek = week,
                category = category,
                authorName = profile.displayName,
                authorRole = profile.parsedRole()
            )
            res.onSuccess { _toastMessage.value = "Milestone memory treasured together." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save milestone." }
        }
    }

    fun toggleMilestoneDone(milestone: MilestoneNote) {
        val journey = currentJourney() ?: return
        val profile = currentProfile()
        val nextDone = !milestone.completed
        viewModelScope.launch {
            val res = repository.toggleMilestoneCompleted(
                journeyId = journey.id,
                milestoneId = milestone.id,
                completed = nextDone,
                completedByName = profile?.displayName.orEmpty(),
                completedByRole = profile?.role.orEmpty()
            )
            res.onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update milestone." }
        }
    }

    fun deleteMilestone(milestoneId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deleteMilestoneNote(journey.id, milestoneId)
        }
    }

    // --- PRENATAL TABLETS & SUPPLEMENTS ---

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
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.addTablet(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                name = name,
                dosage = dosage,
                mealTiming = mealTiming,
                timeLabel = timeLabel,
                hourOfDay = hour,
                minuteOfHour = minute,
                notes = notes,
                soundCue = soundCue
            )
            res.onSuccess { _toastMessage.value = "$name added with daily gentle reminder at $timeLabel." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save tablet." }
        }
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
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.updateTablet(
                journeyId = journey.id,
                tabletId = tabletId,
                name = name,
                dosage = dosage,
                mealTiming = mealTiming,
                timeLabel = timeLabel,
                hourOfDay = hour,
                minuteOfHour = minute,
                notes = notes,
                soundCue = soundCue
            )
            res.onSuccess { _toastMessage.value = "$name updated ($timeLabel)." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update tablet." }
        }
    }

    fun toggleTabletTaken(tablet: PrenatalTablet) {
        val journey = currentJourney() ?: return
        val existing = todayHealthLog()
        val wasTaken = tablet.takenToday()
        val updatedTablets = if (wasTaken) {
            (existing?.takenTabletNames ?: emptyList()).filterNot { it == tablet.name }
        } else {
            ((existing?.takenTabletNames ?: emptyList()) + tablet.name).distinct()
        }
        viewModelScope.launch {
            repository.toggleTabletTakenToday(journey.id, tablet.id, wasTaken)
            repository.upsertHealthLog(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                existingLog = existing,
                waterGlasses = existing?.waterGlasses ?: 0L,
                kickCount = existing?.kickCount ?: 0L,
                sleepHours = existing?.sleepHours,
                mood = existing?.parsedMood(),
                vitaminsTaken = updatedTablets.isNotEmpty(),
                screenFreeMinutes = existing?.screenFreeMinutes ?: 0L,
                takenTabletNames = updatedTablets
            )
        }
    }

    fun toggleTabletReminder(tablet: PrenatalTablet, enabled: Boolean) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.toggleTabletReminderEnabled(journey.id, tablet.id, enabled)
        }
    }

    fun deleteTablet(tabletId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deleteTablet(journey.id, tabletId)
        }
    }

    // --- HUSBAND CARE & PREPARATION CHECKLIST ---

    fun addPartnerTask(
        title: String,
        category: PartnerTaskCategory,
        note: String,
        assignee: TaskAssignee = TaskAssignee.BOTH
    ) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            val res = repository.addPartnerTask(journey.id, journey.memberUids, title, category, note, assignee)
            res.onSuccess { _toastMessage.value = "Shared task synced for Maa & Pita." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add checklist item." }
        }
    }

    fun togglePartnerTask(task: PartnerCareTask) {
        val journey = currentJourney() ?: return
        val profile = currentProfile()
        viewModelScope.launch {
            repository.togglePartnerTaskCompleted(
                journeyId = journey.id,
                taskId = task.id,
                completed = !task.completed,
                completedByName = profile?.displayName.orEmpty(),
                completedByRole = profile?.role.orEmpty()
            )
        }
    }

    fun deletePartnerTask(taskId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deletePartnerTask(journey.id, taskId)
        }
    }

    // --- FETAL KICK COUNTER SESSIONS ---

    fun saveKickSession(
        startedAtMillis: Long,
        endedAtMillis: Long,
        durationSeconds: Long,
        kickCount: Int,
        kickTimestampsMillis: List<Long>,
        strength: KickStrength,
        note: String
    ) {
        val journey = currentJourney() ?: return
        val profile = currentProfile()
        // A count finished after midnight, or saved the next day, belongs to the day it started
        val dateKey = dateKeyOf(startedAtMillis)
        val existing = healthLogFor(dateKey)
        val safeKicks = kickCount.coerceIn(1, 200)
        viewModelScope.launch {
            val res = repository.saveKickSession(
                journeyId = journey.id,
                memberUids = journey.memberUids,
                dateKey = dateKey,
                startedAtMillis = startedAtMillis,
                endedAtMillis = endedAtMillis,
                durationSeconds = durationSeconds,
                kickCount = safeKicks,
                kickTimestampsMillis = kickTimestampsMillis,
                strength = strength,
                note = note,
                recordedByName = profile?.displayName ?: "Maa"
            )
            res.onSuccess {
                val nextDailyKicks = ((existing?.kickCount ?: 0L) + safeKicks).coerceIn(0L, 300L)
                repository.upsertHealthLog(
                    journeyId = journey.id,
                    memberUids = journey.memberUids,
                    existingLog = existing,
                    dateKey = dateKey,
                    waterGlasses = existing?.waterGlasses ?: 0L,
                    kickCount = nextDailyKicks,
                    sleepHours = existing?.sleepHours,
                    mood = existing?.parsedMood(),
                    vitaminsTaken = existing?.vitaminsTaken ?: false,
                    screenFreeMinutes = existing?.screenFreeMinutes ?: 0L
                )
                _toastMessage.value = "Saved kick session ($safeKicks kicks) to your shared log."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not save kick session."
            }
        }
    }

    fun deleteKickSession(sessionId: String) {
        val journey = currentJourney() ?: return
        viewModelScope.launch {
            repository.deleteKickSession(journey.id, sessionId)
        }
    }

    // --- SCREEN-FREE SANCTUARY TIMER ---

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
                _toastMessage.value = "Logged $completedMins peaceful screen-free min."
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
            _toastMessage.value = "Saved $minsEarned screen-free min to your daily goal."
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
