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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.OnboardingJourneyScreen
import com.example.auth.signOutUser
import com.example.data.local.BabyCardPrefs
import com.example.data.local.BabyCardStore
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
import com.example.i18n.LocalParentNames
import com.example.i18n.ParentNames
import com.example.i18n.withParentNames
import com.example.ui.CareData
import com.example.ui.LoadProblemScreen
import com.example.ui.LoadStatus
import com.example.ui.LoadingScreen
import com.example.ui.UndoableDeletes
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
import com.example.ui.FitText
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
import com.example.wellness.syncBabyReminder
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

    WithParentNames(journey) {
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
            onSelectMood = guestVm::selectMood,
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
            onUpdateMilestone = guestVm::updateMilestone,
            onToggleMilestoneDone = guestVm::toggleMilestoneDone,
            onDeleteMilestone = guestVm::deleteMilestone,
            onUpdateCalmPreferences = guestVm::updateCalmPreferences,
            onUpdateJourneyInfo = guestVm::updateJourneyInfo,
            onUpdateParentNames = guestVm::updateParentNames,
            onReadToBaby = { _, _ -> },
            onSelectLanguage = onSelectLanguage,
            onResetGuestData = guestVm::resetLocalGuestData,
            onSignOutOrExitGuest = onExitGuestForSignIn
        )
    }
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
        is UiState.Error -> FullScreenError(message = pState.message, onRetry = viewModel::retryLoading, onSignOut = ::handleSignOut)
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
                is UiState.Error -> FullScreenError(message = jState.message, onRetry = viewModel::retryLoading, onSignOut = ::handleSignOut)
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

                    val healthLogs = healthLogsState.listOrEmpty()
                    val tablets = tabletsState.listOrEmpty()
                    val partnerTasks = partnerTasksState.listOrEmpty()
                    val kickSessions = kickSessionsState.listOrEmpty()
                    val reminders = remindersState.listOrEmpty()
                    val appointments = appointmentsState.listOrEmpty()
                    val milestones = milestonesState.listOrEmpty()
                    val listStates = mapOf(
                        CareData.HEALTH to healthLogsState,
                        CareData.KICKS to kickSessionsState,
                        CareData.TABLETS to tabletsState,
                        CareData.PARTNER_TASKS to partnerTasksState,
                        CareData.REMINDERS to remindersState,
                        CareData.APPOINTMENTS to appointmentsState,
                        CareData.MILESTONES to milestonesState
                    )
                    val loadStatus = LoadStatus(
                        loading = listStates.filterValues { it is UiState.Loading }.keys,
                        failed = listStates.filterValues { it is UiState.Error }.keys
                    )

                    WithParentNames(journey) {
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
                            loadStatus = loadStatus,
                            onRetryLoading = viewModel::retryLoading,
                            onClearToast = viewModel::clearToast,
                            onPostToast = viewModel::postToast,
                            onAdjustWater = viewModel::adjustWater,
                            onSelectMood = viewModel::selectMood,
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
                            onUpdateMilestone = viewModel::updateMilestone,
                            onToggleMilestoneDone = viewModel::toggleMilestoneDone,
                            onDeleteMilestone = viewModel::deleteMilestone,
                            onUpdateCalmPreferences = viewModel::updateCalmPreferences,
                            onUpdateJourneyInfo = viewModel::updateJourneyInfo,
                            onUpdateParentNames = viewModel::updateParentNames,
                            onReadToBaby = viewModel::markReadToBaby,
                            onSelectLanguage = onSelectLanguage,
                            onSignOutOrExitGuest = ::handleSignOut
                        )
                    }
                }
            }
        }
    }
}

private fun <T> UiState<List<T>>.listOrEmpty(): List<T> = (this as? UiState.Success)?.data ?: emptyList()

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

/** Everything inside uses the names this family has chosen for the two parents. */
@Composable
private fun WithParentNames(journey: PregnancyJourney, content: @Composable () -> Unit) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val names = remember(journey.motherCalled, journey.fatherCalled, ext) { ParentNames.of(journey, ext) }
    CompositionLocalProvider(
        LocalParentNames provides names,
        LocalAppStrings provides remember(names, strings) { strings.withParentNames(language, journey, names) },
        LocalExtendedStrings provides remember(names, ext) { ext.withParentNames(language, journey, names) },
        content = content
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
    loadStatus: LoadStatus = LoadStatus(),
    onRetryLoading: () -> Unit = {},
    onClearToast: () -> Unit,
    onPostToast: (String) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onSelectMood: (MaternalMood) -> Unit,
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
    onUpdateMilestone: (String, String, String, Int, MilestoneCategory) -> Unit,
    onToggleMilestoneDone: (MilestoneNote) -> Unit,
    onDeleteMilestone: (String) -> Unit,
    onUpdateCalmPreferences: (Boolean, Boolean, Long) -> Unit,
    onUpdateJourneyInfo: (String, Long) -> Unit,
    onUpdateParentNames: (String, String) -> Unit,
    onReadToBaby: (ParentRole, Long) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onResetGuestData: (() -> Unit)? = null,
    onSignOutOrExitGuest: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val care = LocalCareStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletes = remember { UndoableDeletes(scope, snackbarHostState) }

    // Deleted items disappear at once, while Undo can still bring them back
    val shownTablets = tablets.filterNot { deletes.isHidden("tablet:${it.id}") }
    val shownReminders = reminders.filterNot { deletes.isHidden("reminder:${it.id}") }
    val shownTasks = partnerTasks.filterNot { deletes.isHidden("task:${it.id}") }
    val shownAppointments = appointments.filterNot { deletes.isHidden("visit:${it.id}") }
    val shownMilestones = milestones.filterNot { deletes.isHidden("milestone:${it.id}") }
    val shownKickSessions = kickSessions.filterNot { deletes.isHidden("kicks:${it.id}") }
    val latestTablets by rememberUpdatedState(tablets)

    fun deleteWithUndo(key: String, name: String, commit: () -> Unit) =
        deletes.delete(key, care.deleted.format(name), care.undo, commit)

    fun deleteTabletWithUndo(id: String) {
        val tablet = tablets.firstOrNull { it.id == id } ?: return
        deleteWithUndo("tablet:$id", tablet.name) {
            // Done here because deleting the last tablet leaves nothing to sync later
            val remaining = latestTablets.filterNot { deletes.isHidden("tablet:${it.id}") }
            syncTabletAlarms(context, remaining, startNew = false)
            onDeleteTablet(id)
        }
    }

    fun deleteReminderWithUndo(id: String) {
        val reminder = reminders.firstOrNull { it.id == id } ?: return
        deleteWithUndo("reminder:$id", reminder.title) {
            careAlarms(reminder).forEach { CalmReminderScheduler.cancelReminder(context, it.requestCode) }
            onDeleteReminder(id)
        }
    }

    fun deleteTaskWithUndo(id: String) {
        val task = partnerTasks.firstOrNull { it.id == id } ?: return
        deleteWithUndo("task:$id", task.title) { onDeletePartnerTask(id) }
    }

    fun deleteAppointmentWithUndo(id: String) {
        val visit = appointments.firstOrNull { it.id == id } ?: return
        deleteWithUndo("visit:$id", visit.title) { onDeleteAppointment(id) }
    }

    fun deleteMilestoneWithUndo(id: String) {
        val milestone = milestones.firstOrNull { it.id == id } ?: return
        deleteWithUndo("milestone:$id", milestone.title) { onDeleteMilestone(id) }
    }

    fun deleteKicksWithUndo(id: String) {
        val session = kickSessions.firstOrNull { it.id == id } ?: return
        deleteWithUndo("kicks:$id", "${strings.babyKicks} (${session.kickCount})") { onDeleteKickSession(id) }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { deletes.commitAll() }
    DisposableEffect(deletes) {
        onDispose { deletes.commitAll() }
    }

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
    LaunchedEffect(shownTablets) {
        if (shownTablets.isNotEmpty()) {
            syncTabletAlarms(context, shownTablets, startNew = false)
        }
    }

    val babyCardStore = remember(context) { BabyCardStore(context) }
    var babyCard by remember(profile.userId) { mutableStateOf(babyCardStore.load(profile.userId)) }
    fun updateBabyCard(card: BabyCardPrefs) {
        babyCard = card
        babyCardStore.save(profile.userId, card)
    }
    LaunchedEffect(profile.userId, babyCard, journey.dueDateEpochDay, care) {
        syncBabyReminder(context, babyCard, journey.dueDateEpochDay, care.babyReminderTitle, care.babyReminderBody)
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

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            onClearToast()
        }
    }

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedSanctuaryMode by remember { mutableStateOf(PlaySanctuaryMode.PRANAYAMA) }
    var selectedCareSection by remember { mutableStateOf<CareSection?>(null) }
    var selectedWisdomTab by remember { mutableStateOf(WisdomTab.MANTRAS_AUDIO) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Where Back leads from a care screen: the page that opened it
    val cameFrom = remember { mutableStateListOf<Pair<MainTab, CareSection?>>() }

    fun openTab(tab: MainTab) {
        cameFrom.clear()
        selectedCareSection = null
        selectedTab = tab
    }

    fun openCare(section: CareSection) {
        if (selectedTab == MainTab.CARE && selectedCareSection == section) return
        cameFrom.add(selectedTab to selectedCareSection)
        selectedCareSection = section
        selectedTab = MainTab.CARE
    }

    fun goBack() {
        val (tab, section) = cameFrom.removeLastOrNull() ?: (MainTab.HOME to null)
        selectedTab = tab
        selectedCareSection = section
    }

    BackHandler(enabled = selectedTab != MainTab.HOME && !timerState.eyesRestOverlayActive) { goBack() }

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
        deletes.commitAll()
        stopAllAppAudio()
        onStopSanctuary()
        onSignOutOrExitGuest()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp
            // The bar shares its width equally, with 8.dp between tabs
            val barLabelWidth = (maxWidth - 8.dp * (MainTab.entries.size - 1)) / MainTab.entries.size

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
                                    openTab(tab)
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
                                        openCare(CareSection.TABLETS)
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
                                            openTab(tab)
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = {
                                            FitText(
                                                text = tabLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxWidth = barLabelWidth
                                            )
                                        },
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
                                tablets = shownTablets,
                                partnerTasks = shownTasks,
                                appointments = shownAppointments,
                                loadStatus = loadStatus,
                                babyCard = babyCard,
                                onUpdateBabyCard = ::updateBabyCard,
                                onReadToBaby = onReadToBaby,
                                onRetryLoading = onRetryLoading,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onAdjustWater = onAdjustWater,
                                onToggleTabletTaken = onToggleTabletTaken,
                                onSelectMood = onSelectMood,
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
                                    openCare(CareSection.TOGETHER_SYNC)
                                },
                                onOpenKickCounter = {
                                    openCare(CareSection.KICK_COUNTER)
                                },
                                onOpenTablets = {
                                    openCare(CareSection.TABLETS)
                                },
                                onOpenDoctorCall = { openCare(CareSection.DOCTOR_CALL) },
                                onOpenDoctorVisits = { openCare(CareSection.DOCTOR_VISITS) },
                                onOpenMantras = {
                                    selectedWisdomTab = WisdomTab.MANTRAS_AUDIO
                                    selectedTab = MainTab.WISDOM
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
                                onSelectSection = ::openCare,
                                onBack = ::goBack,
                                healthLogs = healthLogs,
                                kickSessions = shownKickSessions,
                                isGuestMode = isGuestMode,
                                tablets = shownTablets,
                                partnerTasks = shownTasks,
                                reminders = shownReminders,
                                appointments = shownAppointments,
                                milestones = shownMilestones,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                loadStatus = loadStatus,
                                onRetryLoading = onRetryLoading,
                                onAddToDay = onAddToDay,
                                onSaveKickSession = onSaveKickSession,
                                onDeleteKickSession = ::deleteKicksWithUndo,
                                onAddTablet = onAddTablet,
                                onUpdateTablet = onUpdateTablet,
                                onToggleTabletTaken = onToggleTabletTaken,
                                onToggleTabletReminder = onToggleTabletReminder,
                                onDeleteTablet = ::deleteTabletWithUndo,
                                onAddPartnerTask = onAddPartnerTask,
                                onTogglePartnerTask = onTogglePartnerTask,
                                onDeletePartnerTask = ::deleteTaskWithUndo,
                                onAddReminder = onAddReminder,
                                onToggleReminderDone = onToggleReminderDone,
                                onToggleReminderEnabled = onToggleReminderEnabled,
                                onDeleteReminder = ::deleteReminderWithUndo,
                                onAddAppointment = onAddAppointment,
                                onToggleAppointmentDone = onToggleAppointmentDone,
                                onDeleteAppointment = ::deleteAppointmentWithUndo,
                                onAddMilestone = onAddMilestone,
                                onUpdateMilestone = onUpdateMilestone,
                                onToggleMilestoneDone = onToggleMilestoneDone,
                                onDeleteMilestone = ::deleteMilestoneWithUndo,
                                onSignInToSync = ::cleanupAndLeave,
                                onShowMessage = onPostToast
                            )
                            MainTab.NOTES -> if (CareData.MILESTONES in loadStatus.failed) {
                                LoadProblemScreen(onRetry = onRetryLoading)
                            } else if (CareData.MILESTONES in loadStatus.loading) {
                                LoadingScreen()
                            } else MilestonesScreen(
                                profile = profile,
                                journey = journey,
                                milestones = shownMilestones,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onAddMilestone = onAddMilestone,
                                onUpdateMilestone = onUpdateMilestone,
                                onToggleMilestoneDone = onToggleMilestoneDone,
                                onDeleteMilestone = ::deleteMilestoneWithUndo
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
                babyCard = babyCard,
                onUpdateBabyCard = { shown, reminder ->
                    updateBabyCard(babyCard.copy(shown = shown, morningReminder = reminder))
                },
                isGuestMode = isGuestMode,
                onUpdateCalmPreferences = { sound, pulses, goal ->
                    if (!sound) {
                        stopAllAppAudio()
                    }
                    onUpdateCalmPreferences(sound, pulses, goal)
                },
                onUpdateJourneyInfo = onUpdateJourneyInfo,
                onUpdateParentNames = onUpdateParentNames,
                onSelectLanguage = onSelectLanguage,
                onResetGuestData = onResetGuestData?.let { reset ->
                    {
                        reset()
                        babyCard = babyCardStore.load(profile.userId)
                    }
                },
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
    onRetry: () -> Unit,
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
            Button(onClick = onRetry) {
                Text(LocalCareStrings.current.tryAgain)
            }
            TextButton(onClick = onSignOut) {
                Text("Switch Account / Sign Out")
            }
        }
    }
}
