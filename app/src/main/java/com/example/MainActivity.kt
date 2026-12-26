package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.OnboardingJourneyScreen
import com.example.auth.signOutUser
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
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.ReminderCategory
import com.example.data.model.TabletMealTiming
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.data.model.defaultDueDateEpochDay
import com.example.data.model.todayDateKey
import com.example.data.remote.GarbhaRepository
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.AppStringsCatalog
import com.example.i18n.CareStringsCatalog
import com.example.i18n.ExtendedStringsCatalog
import com.example.i18n.LanguageStore
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.ui.screens.CalmSettingsDialog
import com.example.ui.screens.CareScheduleScreen
import com.example.ui.screens.CareSection
import com.example.ui.screens.DimEyesRestOverlay
import com.example.ui.screens.JourneyHomeScreen
import com.example.ui.screens.MilestonesScreen
import com.example.ui.screens.PlaySanctuaryMode
import com.example.ui.screens.SanctuaryPlayScreen
import com.example.ui.screens.WisdomScreen
import com.example.ui.screens.WisdomTab
import com.example.ui.theme.GarbhaVedaTheme
import com.example.ui.viewmodel.GarbhaViewModel
import com.example.ui.viewmodel.GuestGarbhaViewModel
import com.example.ui.viewmodel.SanctuaryTimerState
import com.example.ui.viewmodel.UiState
import com.example.wellness.AlarmGroup
import com.example.wellness.CalmAlarm
import com.example.wellness.CalmReminderScheduler
import com.example.wellness.CalmSoundEngine
import com.example.wellness.MantraAudioPlayer
import com.example.wellness.MantraPlayerStatus
import com.example.wellness.WarmHapticEngine
import com.example.wellness.syncTabletAlarms
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CalmReminderScheduler.ensureChannel(this)
        setContent {
            GarbhaVedaTheme {
                GarbhaAppRoot()
            }
        }
    }
}

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    SANCTUARY(Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement),
    WISDOM(Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    CARE(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NOTES(Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder);

    fun label(strings: AppStrings): String = when (this) {
        HOME -> strings.navHome
        SANCTUARY -> strings.navSanctuary
        WISDOM -> strings.navWisdom
        CARE -> strings.navCare
        NOTES -> strings.navNotes
    }
}

@Composable
fun GarbhaAppRoot() {
    val context = LocalContext.current
    val guestStore = remember(context) { GuestLocalStore(context) }

    var appLanguage by remember { mutableStateOf(LanguageStore.load(context)) }
    val appStrings = remember(appLanguage) { AppStringsCatalog.forLanguage(appLanguage) }
    val extendedStrings = remember(appLanguage) { ExtendedStringsCatalog.forLanguage(appLanguage) }
    val careStrings = remember(appLanguage) { CareStringsCatalog.forLanguage(appLanguage) }

    fun updateLanguage(language: AppLanguage) {
        appLanguage = language
        LanguageStore.save(context, language)
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember {
        mutableStateOf(Firebase.auth.currentUser == null && guestStore.isGuestSessionActive())
    }
    var pendingGuestSetup by remember { mutableStateOf<Pair<String, Long>?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                guestStore.setGuestSessionActive(false)
                isGuestMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides appStrings,
        LocalExtendedStrings provides extendedStrings,
        LocalCareStrings provides careStrings
    ) {
        val user = currentUser
        when {
            user != null -> {
                key(user.uid) {
                    AuthenticatedSanctuaryShell(
                        currentUserId = user.uid,
                        googleDisplayName = user.displayName ?: "",
                        onSelectLanguage = ::updateLanguage
                    )
                }
            }
            isGuestMode -> {
                GuestSanctuaryShell(
                    pendingSetup = pendingGuestSetup,
                    onConsumePendingSetup = { pendingGuestSetup = null },
                    onSelectLanguage = ::updateLanguage,
                    onExitGuestForSignIn = {
                        guestStore.setGuestSessionActive(false)
                        isGuestMode = false
                    }
                )
            }
            else -> {
                AuthScreen(
                    onSelectLanguage = ::updateLanguage,
                    onAuthSuccess = {
                        guestStore.setGuestSessionActive(false)
                        isGuestMode = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onContinueAsGuest = { nickname, dueEpochDay ->
                        pendingGuestSetup = nickname to dueEpochDay
                        guestStore.setGuestSessionActive(true)
                        isGuestMode = true
                    }
                )
            }
        }
    }
}

@Composable
private fun GuestSanctuaryShell(
    pendingSetup: Pair<String, Long>?,
    onConsumePendingSetup: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onExitGuestForSignIn: () -> Unit
) {
    val guestVm: GuestGarbhaViewModel = viewModel(
        key = "guest_local_vm",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                GuestGarbhaViewModel(GuestLocalStore(app))
            }
        }
    )

    LaunchedEffect(pendingSetup) {
        pendingSetup?.let { (nickname, dueEpochDay) ->
            guestVm.applyInitialSetupIfRequested(nickname, dueEpochDay)
            onConsumePendingSetup()
        }
    }

    val profile by guestVm.profile.collectAsStateWithLifecycle()
    val journey by guestVm.journey.collectAsStateWithLifecycle()
    val healthLogs by guestVm.healthLogs.collectAsStateWithLifecycle()
    val reminders by guestVm.reminders.collectAsStateWithLifecycle()
    val appointments by guestVm.appointments.collectAsStateWithLifecycle()
    val milestones by guestVm.milestones.collectAsStateWithLifecycle()
    val tablets by guestVm.tablets.collectAsStateWithLifecycle()
    val partnerTasks by guestVm.partnerTasks.collectAsStateWithLifecycle()
    val kickSessions by guestVm.kickSessions.collectAsStateWithLifecycle()
    val timerState by guestVm.sanctuaryTimer.collectAsStateWithLifecycle()
    val toastMessage by guestVm.toastMessage.collectAsStateWithLifecycle()

    SanctuaryScaffoldShell(
        profile = profile,
        journey = journey,
        healthLogs = healthLogs,
        kickSessions = kickSessions,
        tablets = tablets,
        partnerTasks = partnerTasks,
        reminders = reminders,
        appointments = appointments,
        milestones = milestones,
        timerState = timerState,
        toastMessage = toastMessage,
        isGuestMode = true,
        onClearToast = guestVm::clearToast,
        onPostToast = guestVm::postToast,
        onAdjustWater = guestVm::adjustWater,
        onRecordKick = guestVm::recordBabyKick,
        onSelectMood = guestVm::selectMood,
        onToggleVitamins = guestVm::toggleVitamins,
        onUpdateVitals = guestVm::updateVitals,
        onAddToDay = guestVm::addToDay,
        onSendBlessing = guestVm::sendPartnerBlessing,
        onSelectMinutes = guestVm::selectSanctuaryMinutes,
        onSetActiveSound = guestVm::setActiveSoundState,
        onStartSanctuary = guestVm::startSanctuarySession,
        onStopSanctuary = guestVm::stopSanctuarySession,
        onToggleBreathHaptics = guestVm::setBreathHapticsActive,
        onLogCalmMinutes = guestVm::logScreenFreeMinutes,
        onTriviaCorrect = guestVm::recordTriviaPoint,
        onStoryCompleted = guestVm::recordStoryCompleted,
        onAddTablet = guestVm::addTablet,
        onUpdateTablet = guestVm::updateTablet,
        onToggleTabletTaken = guestVm::toggleTabletTaken,
        onToggleTabletReminder = guestVm::toggleTabletReminder,
        onDeleteTablet = guestVm::deleteTablet,
        onAddPartnerTask = guestVm::addPartnerTask,
        onTogglePartnerTask = guestVm::togglePartnerTask,
        onDeletePartnerTask = guestVm::deletePartnerTask,
        onSaveKickSession = guestVm::saveKickSession,
        onDeleteKickSession = guestVm::deleteKickSession,
        onAddReminder = guestVm::addReminder,
        onToggleReminderDone = guestVm::toggleReminderDone,
        onToggleReminderEnabled = guestVm::toggleReminderEnabled,
        onDeleteReminder = guestVm::deleteReminder,
        onAddAppointment = guestVm::addAppointment,
        onToggleAppointmentDone = guestVm::toggleAppointmentDone,
        onDeleteAppointment = guestVm::deleteAppointment,
        onAddMilestone = guestVm::addMilestone,
        onToggleMilestoneDone = guestVm::toggleMilestoneDone,
        onDeleteMilestone = guestVm::deleteMilestone,
        onUpdateCalmPreferences = guestVm::updateCalmPreferences,
        onUpdateJourneyInfo = guestVm::updateJourneyInfo,
        onSelectLanguage = onSelectLanguage,
        onResetGuestData = guestVm::resetLocalGuestData,
        onSignOutOrExitGuest = onExitGuestForSignIn
    )
}

@Composable
private fun AuthenticatedSanctuaryShell(
    currentUserId: String,
    googleDisplayName: String,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GarbhaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GarbhaViewModel(GarbhaRepository(db), currentUserId)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val journeyState by viewModel.journeyState.collectAsStateWithLifecycle()
    val healthLogsState by viewModel.healthLogsState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val appointmentsState by viewModel.appointmentsState.collectAsStateWithLifecycle()
    val milestonesState by viewModel.milestonesState.collectAsStateWithLifecycle()
    val tabletsState by viewModel.tabletsState.collectAsStateWithLifecycle()
    val partnerTasksState by viewModel.partnerTasksState.collectAsStateWithLifecycle()
    val kickSessionsState by viewModel.kickSessionsState.collectAsStateWithLifecycle()
    val timerState by viewModel.sanctuaryTimer.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    fun handleSignOut() {
        viewModel.stopSanctuarySession()
        signOutUser(credentialManager, scope)
    }

    when (val pState = profileState) {
        is UiState.Loading -> FullScreenLoading("Opening your calm sanctuary...")
        is UiState.Error -> FullScreenError(message = pState.message, onSignOut = ::handleSignOut)
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || profile.journeyId.isNullOrBlank()) {
                OnboardingJourneyScreen(
                    defaultDisplayName = googleDisplayName,
                    isBusy = isBusy,
                    onCreateJourney = viewModel::createJourney,
                    onJoinJourney = viewModel::joinPartnerJourney,
                    onSignOut = ::handleSignOut
                )
                return
            }

            when (val jState = journeyState) {
                is UiState.Loading -> FullScreenLoading("Syncing shared couple journey...")
                is UiState.Error -> FullScreenError(message = jState.message, onSignOut = ::handleSignOut)
                is UiState.Success -> {
                    val journey = jState.data
                    if (journey == null) {
                        OnboardingJourneyScreen(
                            defaultDisplayName = profile.displayName.ifBlank { googleDisplayName },
                            isBusy = isBusy,
                            onCreateJourney = viewModel::createJourney,
                            onJoinJourney = viewModel::joinPartnerJourney,
                            onSignOut = ::handleSignOut
                        )
                        return
                    }

                    val healthLogs = (healthLogsState as? UiState.Success)?.data ?: emptyList()
                    val tablets = (tabletsState as? UiState.Success)?.data ?: emptyList()
                    val partnerTasks = (partnerTasksState as? UiState.Success)?.data ?: emptyList()
                    val kickSessions = (kickSessionsState as? UiState.Success)?.data ?: emptyList()
                    val reminders = (remindersState as? UiState.Success)?.data ?: emptyList()
                    val appointments = (appointmentsState as? UiState.Success)?.data ?: emptyList()
                    val milestones = (milestonesState as? UiState.Success)?.data ?: emptyList()

                    SanctuaryScaffoldShell(
                        profile = profile,
                        journey = journey,
                        healthLogs = healthLogs,
                        kickSessions = kickSessions,
                        tablets = tablets,
                        partnerTasks = partnerTasks,
                        reminders = reminders,
                        appointments = appointments,
                        milestones = milestones,
                        timerState = timerState,
                        toastMessage = toastMessage,
                        isGuestMode = false,
                        onClearToast = viewModel::clearToast,
                        onPostToast = viewModel::postToast,
                        onAdjustWater = viewModel::adjustWater,
                        onRecordKick = viewModel::recordBabyKick,
                        onSelectMood = viewModel::selectMood,
                        onToggleVitamins = viewModel::toggleVitamins,
                        onUpdateVitals = viewModel::updateVitals,
                        onAddToDay = viewModel::addToDay,
                        onSendBlessing = viewModel::sendPartnerBlessing,
                        onSelectMinutes = viewModel::selectSanctuaryMinutes,
                        onSetActiveSound = viewModel::setActiveSoundState,
                        onStartSanctuary = viewModel::startSanctuarySession,
                        onStopSanctuary = viewModel::stopSanctuarySession,
                        onToggleBreathHaptics = viewModel::setBreathHapticsActive,
                        onLogCalmMinutes = viewModel::logScreenFreeMinutes,
                        onTriviaCorrect = viewModel::recordTriviaPoint,
                        onStoryCompleted = viewModel::recordStoryCompleted,
                        onAddTablet = viewModel::addTablet,
                        onUpdateTablet = viewModel::updateTablet,
                        onToggleTabletTaken = viewModel::toggleTabletTaken,
                        onToggleTabletReminder = viewModel::toggleTabletReminder,
                        onDeleteTablet = viewModel::deleteTablet,
                        onAddPartnerTask = viewModel::addPartnerTask,
                        onTogglePartnerTask = viewModel::togglePartnerTask,
                        onDeletePartnerTask = viewModel::deletePartnerTask,
                        onSaveKickSession = viewModel::saveKickSession,
                        onDeleteKickSession = viewModel::deleteKickSession,
                        onAddReminder = viewModel::addReminder,
                        onToggleReminderDone = viewModel::toggleReminderDone,
                        onToggleReminderEnabled = viewModel::toggleReminderEnabled,
                        onDeleteReminder = viewModel::deleteReminder,
                        onAddAppointment = viewModel::addAppointment,
                        onToggleAppointmentDone = viewModel::toggleAppointmentDone,
                        onDeleteAppointment = viewModel::deleteAppointment,
                        onAddMilestone = viewModel::addMilestone,
                        onToggleMilestoneDone = viewModel::toggleMilestoneDone,
                        onDeleteMilestone = viewModel::deleteMilestone,
                        onUpdateCalmPreferences = viewModel::updateCalmPreferences,
                        onUpdateJourneyInfo = viewModel::updateJourneyInfo,
                        onSelectLanguage = onSelectLanguage,
                        onSignOutOrExitGuest = ::handleSignOut
                    )
                }
            }
        }
    }
}

/** A care reminder's alarm is keyed by title when first added, and by id once toggled. */
private fun careAlarms(reminder: CareReminder): List<CalmAlarm> =
    listOf(reminder.id.hashCode(), reminder.title.hashCode()).map { requestCode ->
        CalmAlarm(
            requestCode = requestCode,
            group = AlarmGroup.CARE,
            title = "Garbha Veda • ${reminder.parsedCategory().label}",
            body = reminder.title,
            hourOfDay = reminder.hourOfDay.toInt(),
            minuteOfHour = reminder.minuteOfHour.toInt()
        )
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SanctuaryScaffoldShell(
    profile: UserProfile,
    journey: PregnancyJourney,
    healthLogs: List<DailyHealthLog>,
    kickSessions: List<KickSession>,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    reminders: List<CareReminder>,
    appointments: List<DoctorAppointment>,
    milestones: List<MilestoneNote>,
    timerState: SanctuaryTimerState,
    toastMessage: String?,
    isGuestMode: Boolean,
    onClearToast: () -> Unit,
    onPostToast: (String) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onRecordKick: () -> Unit,
    onSelectMood: (MaternalMood) -> Unit,
    onToggleVitamins: () -> Unit,
    onUpdateVitals: (Double?, Double?, String?) -> Unit,
    onAddToDay: (String, Double?, MaternalMood?) -> Unit,
    onSendBlessing: (String) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onSetActiveSound: (CalmSoundCue?) -> Unit,
    onStartSanctuary: (Boolean, () -> Unit) -> Unit,
    onStopSanctuary: () -> Unit,
    onToggleBreathHaptics: (Boolean) -> Unit,
    onLogCalmMinutes: (Int) -> Unit,
    onTriviaCorrect: () -> Unit,
    onStoryCompleted: () -> Unit,
    onAddTablet: (String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onUpdateTablet: (String, String, String, TabletMealTiming, String, Int, Int, String, CalmSoundCue) -> Unit,
    onToggleTabletTaken: (PrenatalTablet) -> Unit,
    onToggleTabletReminder: (PrenatalTablet, Boolean) -> Unit,
    onDeleteTablet: (String) -> Unit,
    onAddPartnerTask: (String, PartnerTaskCategory, String, TaskAssignee) -> Unit,
    onTogglePartnerTask: (PartnerCareTask) -> Unit,
    onDeletePartnerTask: (String) -> Unit,
    onSaveKickSession: (Long, Long, Long, Int, List<Long>, KickStrength, String) -> Unit,
    onDeleteKickSession: (String) -> Unit,
    onAddReminder: (String, String, Int, Int, ReminderCategory, CalmSoundCue) -> Unit,
    onToggleReminderDone: (CareReminder) -> Unit,
    onToggleReminderEnabled: (CareReminder, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onAddAppointment: (String, String, String, String, String, Long, String) -> Unit,
    onToggleAppointmentDone: (DoctorAppointment) -> Unit,
    onDeleteAppointment: (String) -> Unit,
    onAddMilestone: (String, String, Int, MilestoneCategory) -> Unit,
    onToggleMilestoneDone: (MilestoneNote) -> Unit,
    onDeleteMilestone: (String) -> Unit,
    onUpdateCalmPreferences: (Boolean, Boolean, Long) -> Unit,
    onUpdateJourneyInfo: (String, Long) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onResetGuestData: (() -> Unit)? = null,
    onSignOutOrExitGuest: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val haptics = remember(context) { WarmHapticEngine(context) }
    val soundEngine = remember { CalmSoundEngine() }
    val mantraPlayer = remember(context) {
        MantraAudioPlayer(
            context = context,
            onAllRepetitionsComplete = {
                haptics.lotusShimmer(true)
                soundEngine.stopAmbient()
            }
        )
    }
    val activeAmbientSound by soundEngine.activeAmbientSound.collectAsStateWithLifecycle()
    val mantraPlaybackState by mantraPlayer.state.collectAsStateWithLifecycle()
    val anyAudioPlaying = activeAmbientSound != null ||
        mantraPlaybackState.status == MantraPlayerStatus.PLAYING ||
        mantraPlaybackState.status == MantraPlayerStatus.LOADING

    val todayKey = todayDateKey()
    val todayLog = remember(healthLogs, todayKey) { healthLogs.firstOrNull { it.dateKey == todayKey } }

    // Keep the alarms saved for after a reboot in line with the couple's current reminders
    LaunchedEffect(reminders) {
        if (reminders.isNotEmpty()) {
            CalmReminderScheduler.syncSavedAlarms(
                context, AlarmGroup.CARE, reminders.filter { it.enabled }.flatMap(::careAlarms)
            )
        }
    }
    LaunchedEffect(tablets) {
        if (tablets.isNotEmpty()) {
            syncTabletAlarms(context, tablets, startNew = false)
        }
    }

    // Keep ViewModel timerState.activeSound 100% synced with actual CalmSoundEngine state
    LaunchedEffect(activeAmbientSound) {
        if (timerState.activeSound != activeAmbientSound) {
            onSetActiveSound(activeAmbientSound)
        }
    }

    // Automatically stop ambient sound when Eyes-Rest timer finishes naturally
    var wasTimerRunning by remember { mutableStateOf(false) }
    LaunchedEffect(timerState.running) {
        if (wasTimerRunning && !timerState.running) {
            soundEngine.stopAmbient()
        }
        wasTimerRunning = timerState.running
    }

    DisposableEffect(Unit) {
        onDispose {
            mantraPlayer.release()
            soundEngine.release()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearToast()
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedSanctuaryMode by remember { mutableStateOf(PlaySanctuaryMode.PRANAYAMA) }
    var selectedCareSection by remember { mutableStateOf(CareSection.TOGETHER_SYNC) }
    var selectedWisdomTab by remember { mutableStateOf(WisdomTab.MANTRAS_AUDIO) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != MainTab.HOME && !timerState.eyesRestOverlayActive) {
        selectedTab = MainTab.HOME
    }

    fun toggleAmbientSound(cue: CalmSoundCue) {
        if (soundEngine.activeSound() == cue) {
            soundEngine.stopAmbient()
            onSetActiveSound(null)
        } else {
            soundEngine.startAmbient(cue, profile.calmSoundEnabled)
            onSetActiveSound(if (profile.calmSoundEnabled) cue else null)
        }
    }

    fun stopAllAppAudio() {
        mantraPlayer.stop()
        soundEngine.stopAll()
        onSetActiveSound(null)
    }

    fun cleanupAndLeave() {
        stopAllAppAudio()
        onStopSanctuary()
        onSignOutOrExitGuest()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val tabLabel = tab.label(strings)
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel
                                    )
                                },
                                label = { Text(tabLabel, maxLines = 1) },
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        CenterAlignedTopAppBar(
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            ),
                            title = {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        if (anyAudioPlaying) {
                                            stopAllAppAudio()
                                        } else {
                                            toggleAmbientSound(CalmSoundCue.CHIMES)
                                        }
                                    },
                                    modifier = Modifier.testTag("quick_sound_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (anyAudioPlaying) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                        contentDescription = if (anyAudioPlaying) "Stop all playing audio" else "Start calming ambient sound",
                                        tint = if (anyAudioPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        selectedCareSection = CareSection.TABLETS
                                        selectedTab = MainTab.CARE
                                    },
                                    modifier = Modifier.testTag("open_tablets_shortcut")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Medication,
                                        contentDescription = "Open daily tablets schedule",
                                        tint = if (selectedTab == MainTab.CARE && selectedCareSection == CareSection.TABLETS) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                                        showSettingsDialog = true
                                    },
                                    modifier = Modifier.testTag("open_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Sanctuary settings"
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val isSelected = selectedTab == tab
                                    val tabLabel = tab.label(strings)
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                                            selectedTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = { Text(tabLabel, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_bar_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            MainTab.HOME -> JourneyHomeScreen(
                                profile = profile,
                                journey = journey,
                                todayLog = todayLog,
                                tablets = tablets,
                                partnerTasks = partnerTasks,
                                reminders = reminders,
                                milestones = milestones,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onAdjustWater = onAdjustWater,
                                onRecordKick = onRecordKick,
                                onSelectMood = onSelectMood,
                                onToggleVitamins = onToggleVitamins,
                                onUpdateVitals = onUpdateVitals,
                                onSendBlessing = onSendBlessing,
                                onOpenSanctuary = {
                                    selectedSanctuaryMode = PlaySanctuaryMode.EYES_REST
                                    selectedTab = MainTab.SANCTUARY
                                },
                                onOpenPranayama = {
                                    selectedSanctuaryMode = PlaySanctuaryMode.PRANAYAMA
                                    selectedTab = MainTab.SANCTUARY
                                },
                                onOpenSharedSync = {
                                    selectedCareSection = CareSection.TOGETHER_SYNC
                                    selectedTab = MainTab.CARE
                                },
                                onOpenKickCounter = {
                                    selectedCareSection = CareSection.KICK_COUNTER
                                    selectedTab = MainTab.CARE
                                },
                                onOpenTablets = {
                                    selectedCareSection = CareSection.TABLETS
                                    selectedTab = MainTab.CARE
                                },
                                onOpenHistory = {
                                    selectedCareSection = CareSection.HISTORY
                                    selectedTab = MainTab.CARE
                                },
                                onOpenPartnerChecklist = {
                                    selectedCareSection = CareSection.PARTNER_LIST
                                    selectedTab = MainTab.CARE
                                },
                                onOpenMantras = {
                                    selectedWisdomTab = WisdomTab.MANTRAS_AUDIO
                                    selectedTab = MainTab.WISDOM
                                },
                                onOpenAyurvedicDiet = {
                                    selectedCareSection = CareSection.AYURVEDIC_DIET
                                    selectedTab = MainTab.CARE
                                },
                                onShowMessage = onPostToast,
                                isGuestMode = isGuestMode,
                                onSignInToSync = ::cleanupAndLeave
                            )
                            MainTab.SANCTUARY -> SanctuaryPlayScreen(
                                profile = profile,
                                journey = journey,
                                todayLog = todayLog,
                                timerState = timerState,
                                selectedMode = selectedSanctuaryMode,
                                onSelectMode = { selectedSanctuaryMode = it },
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onStopOtherAudio = { mantraPlayer.stop() },
                                onSelectMinutes = onSelectMinutes,
                                onStartSanctuary = { openOverlay ->
                                    if (soundEngine.activeSound() == null && profile.calmSoundEnabled) {
                                        toggleAmbientSound(CalmSoundCue.RAIN)
                                    }
                                    onStartSanctuary(openOverlay) {
                                        haptics.breathWave(profile.warmHapticsEnabled)
                                    }
                                },
                                onStopSanctuary = {
                                    soundEngine.stopAmbient()
                                    onSetActiveSound(null)
                                    onStopSanctuary()
                                },
                                onToggleSound = ::toggleAmbientSound,
                                onToggleBreathHaptics = onToggleBreathHaptics,
                                onLogCalmMinutes = onLogCalmMinutes
                            )
                            MainTab.WISDOM -> WisdomScreen(
                                profile = profile,
                                journey = journey,
                                selectedTab = selectedWisdomTab,
                                onSelectTab = { selectedWisdomTab = it },
                                haptics = haptics,
                                soundEngine = soundEngine,
                                mantraPlayer = mantraPlayer,
                                onTriviaCorrect = onTriviaCorrect,
                                onStoryCompleted = onStoryCompleted
                            )
                            MainTab.CARE -> CareScheduleScreen(
                                profile = profile,
                                journey = journey,
                                selectedSection = selectedCareSection,
                                onSelectSection = { selectedCareSection = it },
                                healthLogs = healthLogs,
                                kickSessions = kickSessions,
                                isGuestMode = isGuestMode,
                                tablets = tablets,
                                partnerTasks = partnerTasks,
                                reminders = reminders,
                                appointments = appointments,
                                milestones = milestones,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onAddToDay = onAddToDay,
                                onSaveKickSession = onSaveKickSession,
                                onDeleteKickSession = onDeleteKickSession,
                                onAddTablet = onAddTablet,
                                onUpdateTablet = onUpdateTablet,
                                onToggleTabletTaken = onToggleTabletTaken,
                                onToggleTabletReminder = onToggleTabletReminder,
                                onDeleteTablet = onDeleteTablet,
                                onAddPartnerTask = onAddPartnerTask,
                                onTogglePartnerTask = onTogglePartnerTask,
                                onDeletePartnerTask = onDeletePartnerTask,
                                onAddReminder = onAddReminder,
                                onToggleReminderDone = onToggleReminderDone,
                                onToggleReminderEnabled = onToggleReminderEnabled,
                                onDeleteReminder = onDeleteReminder,
                                onAddAppointment = onAddAppointment,
                                onToggleAppointmentDone = onToggleAppointmentDone,
                                onDeleteAppointment = onDeleteAppointment,
                                onAddMilestone = onAddMilestone,
                                onToggleMilestoneDone = onToggleMilestoneDone,
                                onDeleteMilestone = onDeleteMilestone,
                                onSignInToSync = ::cleanupAndLeave,
                                onShowMessage = onPostToast
                            )
                            MainTab.NOTES -> MilestonesScreen(
                                profile = profile,
                                journey = journey,
                                milestones = milestones,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onAddMilestone = onAddMilestone,
                                onToggleMilestoneDone = onToggleMilestoneDone,
                                onDeleteMilestone = onDeleteMilestone
                            )
                        }
                    }
                }
            }
        }

        if (timerState.eyesRestOverlayActive) {
            BackHandler {
                soundEngine.stopAmbient()
                onSetActiveSound(null)
                onStopSanctuary()
            }
            DimEyesRestOverlay(
                timerState = timerState,
                onExit = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    soundEngine.stopAmbient()
                    onSetActiveSound(null)
                    onStopSanctuary()
                }
            )
        }

        if (showSettingsDialog) {
            CalmSettingsDialog(
                profile = profile,
                journey = journey,
                isGuestMode = isGuestMode,
                onUpdateCalmPreferences = { sound, pulses, goal ->
                    if (!sound) {
                        stopAllAppAudio()
                    }
                    onUpdateCalmPreferences(sound, pulses, goal)
                },
                onUpdateJourneyInfo = onUpdateJourneyInfo,
                onSelectLanguage = onSelectLanguage,
                onResetGuestData = onResetGuestData,
                onShowMessage = onPostToast,
                onSignOut = {
                    showSettingsDialog = false
                    cleanupAndLeave()
                },
                onDismiss = { showSettingsDialog = false }
            )
        }
    }
}

@Composable
private fun FullScreenLoading(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FullScreenError(
    message: String,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Unable to connect sanctuary",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onSignOut) {
                Text("Switch Account / Sign Out")
            }
        }
    }
}
