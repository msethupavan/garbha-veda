package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.R
import com.example.data.local.BabyCardPrefs
import com.example.data.model.BabyMessages
import com.example.data.model.BabyReadings
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.LAST_WEEK_MEASURED_TO_BOTTOM
import com.example.data.model.MaternalMood
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.UserProfile
import com.example.data.model.WeekGrowthInfo
import com.example.data.model.currentUtcEpochDay
import com.example.data.model.formatEpochDay
import com.example.data.model.nextVisit
import com.example.data.model.whenText
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.withParentNames
import com.example.ui.CareData
import com.example.ui.LoadProblemCard
import com.example.ui.LoadStatus
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

private val HOME_DATA = setOf(CareData.HEALTH, CareData.TABLETS, CareData.APPOINTMENTS, CareData.PARTNER_TASKS)

@Composable
fun JourneyHomeScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    todayLog: DailyHealthLog?,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    appointments: List<DoctorAppointment>,
    loadStatus: LoadStatus,
    babyCard: BabyCardPrefs,
    onUpdateBabyCard: (BabyCardPrefs) -> Unit,
    onReadToBaby: (ParentRole, Long) -> Unit,
    onRetryLoading: () -> Unit,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onAdjustWater: (Int) -> Unit,
    onToggleTabletTaken: (PrenatalTablet) -> Unit,
    onSelectMood: (MaternalMood) -> Unit,
    onUpdateVitals: (Double?, Double?, String?) -> Unit,
    onSendBlessing: (String) -> Unit,
    onOpenSanctuary: () -> Unit,
    onOpenPranayama: () -> Unit,
    onOpenSharedSync: () -> Unit,
    onOpenKickCounter: () -> Unit,
    onOpenTablets: () -> Unit,
    onOpenDoctorCall: () -> Unit,
    onOpenDoctorVisits: () -> Unit,
    onOpenMantras: () -> Unit,
    onShowMessage: (String) -> Unit,
    isGuestMode: Boolean = false,
    onSignInToSync: () -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val actualWeek = remember(journey.dueDateEpochDay) { journey.currentPregnancyWeek() }
    val actualDaysIntoWeek = remember(journey.dueDateEpochDay) { journey.currentPregnancyDaysIntoWeek() }
    var inspectedWeek by remember(actualWeek) { mutableIntStateOf(actualWeek) }
    val growth = remember(inspectedWeek) { GarbhaContentCatalog.growthForWeek(inspectedWeek) }

    // Checked again on return, so an app left open overnight shows the new day's lines
    var today by remember { mutableLongStateOf(currentUtcEpochDay()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { today = currentUtcEpochDay() }
    val names = LocalParentNames.current
    var parent by remember(profile.role) { mutableStateOf(profile.parsedRole()) }
    var motherReads by remember(today) { mutableStateOf(false) }
    val message = remember(journey.dueDateEpochDay, today) {
        BabyMessages.forMother(journey.dueDateEpochDay, today)
    }
    val skips = babyCard.skipsOn(today)
    val reading = remember(parent, journey.dueDateEpochDay, today, skips) {
        BabyReadings.forDay(parent, journey.dueDateEpochDay, today, skips)
    }

    var showPartnerDialog by remember { mutableStateOf(false) }
    var showBlessingDialog by remember { mutableStateOf(false) }
    var showVitalsDialog by remember { mutableStateOf(false) }
    var showMoodDialog by remember { mutableStateOf(false) }

    fun tap(action: () -> Unit) {
        haptics.softBlossomTap(profile.warmHapticsEnabled)
        action()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. How far along you are, and how baby is growing
            item {
                HeroJourneyCard(
                    journey = journey,
                    actualWeek = actualWeek,
                    actualDaysIntoWeek = actualDaysIntoWeek,
                    inspectedWeek = inspectedWeek,
                    growth = growth,
                    isGuestMode = isGuestMode,
                    onWeekChange = { next -> tap { inspectedWeek = next.coerceIn(4, 40) } },
                    onPartnerClick = { tap { showPartnerDialog = true } }
                )
            }

            if (loadStatus.anyFailed(HOME_DATA)) {
                item { LoadProblemCard(onRetry = onRetryLoading) }
            }

            // 2. Baby's message for the mother, and lines baby asks the father to read
            if (babyCard.shown && message != null && reading != null) {
                item {
                    val other = if (parent == ParentRole.MOTHER) ParentRole.FATHER else ParentRole.MOTHER
                    val showMessage = parent == ParentRole.MOTHER && !motherReads
                    fun hasRead(role: ParentRole) = babyCard.readDay(role) == today || journey.readEpochDay(role) == today
                    fun celebrate() {
                        haptics.lotusShimmer(profile.warmHapticsEnabled)
                        soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                    }
                    BabyMomentCard(
                        epochDay = today,
                        parent = parent,
                        message = if (!showMessage) null else MessageForMother(
                            message = message,
                            tomorrow = BabyMessages.forMother(journey.dueDateEpochDay, today + 1)?.topic,
                            opened = babyCard.openedEpochDay == today,
                            onOpen = {
                                celebrate()
                                onUpdateBabyCard(babyCard.copy(openedEpochDay = today))
                            },
                            onShare = {
                                tap {
                                    val text = "${message.hello} ${message.words}\n\n${care.tryToday}: ${message.activity}"
                                    val send = Intent(Intent.ACTION_SEND)
                                        .setType("text/plain")
                                        .putExtra(Intent.EXTRA_TEXT, text.withParentNames(names))
                                    runCatching { context.startActivity(Intent.createChooser(send, care.share)) }
                                }
                            },
                            onReadToo = { tap { motherReads = true } }
                        ),
                        lines = if (showMessage) null else LinesToRead(
                            reading = reading,
                            request = if (parent == ParentRole.FATHER) {
                                BabyMessages.forFather(journey.dueDateEpochDay, today)
                            } else {
                                null
                            },
                            done = hasRead(parent),
                            onSkip = { tap { onUpdateBabyCard(babyCard.withSkip(today)) } },
                            onDone = {
                                celebrate()
                                onUpdateBabyCard(babyCard.withRead(parent, today))
                                onReadToBaby(parent, today)
                            },
                            onBackToMessage = if (parent == ParentRole.MOTHER) {
                                { tap { motherReads = false } }
                            } else {
                                null
                            }
                        ),
                        otherParentHasRead = hasRead(other),
                        onChooseParent = { role -> tap { parent = role } },
                        onSeeAgain = { haptics.lotusShimmer(profile.warmHapticsEnabled) }
                    )
                }
            }

            // 3. Today
            item {
                HomeTodayCard(
                    todayLog = todayLog,
                    tablets = tablets,
                    loadStatus = loadStatus,
                    onToggleTablet = { tablet -> tap { onToggleTabletTaken(tablet) } },
                    onOpenTablets = { tap(onOpenTablets) },
                    onAdjustWater = { delta ->
                        tap {
                            if (delta > 0) {
                                val glasses = (todayLog?.waterGlasses ?: 0L).toInt()
                                soundEngine.playRagaNote(glasses, profile.calmSoundEnabled)
                            }
                            onAdjustWater(delta)
                        }
                    },
                    onCountKicks = { tap(onOpenKickCounter) },
                    onAddSleep = { tap { showVitalsDialog = true } },
                    onAddMood = { tap { showMoodDialog = true } }
                )
            }

            // 4. When to call the doctor
            item {
                DoctorCallLink(
                    title = care.doctorTitle,
                    subtitle = care.doctorSubtitle,
                    onClick = { tap(onOpenDoctorCall) }
                )
            }

            // 5. Next doctor visit
            item {
                val visit = appointments.nextVisit()
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HubRow(
                        icon = Icons.Filled.CalendarMonth,
                        title = care.nextVisit,
                        subtitle = when {
                            !loadStatus.isReady(CareData.APPOINTMENTS) -> null
                            visit == null -> care.noVisits
                            else -> listOf(visit.title, visit.whenText()).filter { it.isNotBlank() }.joinToString(", ")
                        },
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        content = MaterialTheme.colorScheme.onSecondaryContainer,
                        testTag = "home_next_visit",
                        onClick = { tap(onOpenDoctorVisits) }
                    )
                }
            }

            // 6. A calm moment
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = care.calmMoment,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalmTile(Icons.Filled.Air, care.breathing, "home_pranayama_shortcut") { tap(onOpenPranayama) }
                        CalmTile(Icons.Filled.GraphicEq, care.mantras, "home_mantras_shortcut") { tap(onOpenMantras) }
                        CalmTile(Icons.Filled.SelfImprovement, care.eyeRest, "screen_free_shortcut_card") { tap(onOpenSanctuary) }
                    }
                }
            }

            // 7. Together
            item {
                TogetherCard(
                    journey = journey,
                    tasksText = if (loadStatus.isReady(CareData.PARTNER_TASKS) && partnerTasks.isNotEmpty()) {
                        care.doneCount.format(partnerTasks.count { it.completed }, partnerTasks.size)
                    } else {
                        care.sharedSubtitle
                    },
                    onOpen = { tap(onOpenSharedSync) },
                    onSendBlessing = { tap { showBlessingDialog = true } }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showPartnerDialog) {
        PartnerConnectionDialog(
            journey = journey,
            isGuestMode = isGuestMode,
            onCopyCode = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Garbha Veda Partner Code", journey.inviteCode))
                onShowMessage("Partner code ${journey.inviteCode} copied!")
            },
            onSignInToSync = {
                showPartnerDialog = false
                onSignInToSync()
            },
            onDismiss = { showPartnerDialog = false }
        )
    }

    if (showBlessingDialog) {
        SendBlessingDialog(
            onSend = { msg ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                onSendBlessing(msg)
                showBlessingDialog = false
            },
            onDismiss = { showBlessingDialog = false }
        )
    }

    if (showMoodDialog) {
        MoodDialog(
            selected = todayLog?.parsedMood(),
            onSelect = { mood ->
                tap { onSelectMood(mood) }
                showMoodDialog = false
            },
            onDismiss = { showMoodDialog = false }
        )
    }

    if (showVitalsDialog) {
        EditVitalsDialog(
            initialSleep = todayLog?.enteredSleepHours(),
            initialWeight = todayLog?.weightKg,
            initialBp = todayLog?.bloodPressure ?: "",
            onSave = { sleep, weight, bp ->
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                onUpdateVitals(sleep, weight, bp)
                showVitalsDialog = false
            },
            onDismiss = { showVitalsDialog = false }
        )
    }
}

@Composable
private fun HeroJourneyCard(
    journey: PregnancyJourney,
    actualWeek: Int,
    actualDaysIntoWeek: Int,
    inspectedWeek: Int,
    growth: WeekGrowthInfo,
    isGuestMode: Boolean,
    onWeekChange: (Int) -> Unit,
    onPartnerClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val trimester = journey.trimester(actualWeek)
    val care = LocalCareStrings.current
    val daysLeft = journey.daysUntilDue()
    val partnerSummary = when {
        isGuestMode -> ext.connectPartner
        journey.partnerConnected() -> LocalParentNames.current.let { names ->
            "${names.identity(ParentRole.MOTHER, journey.motherName)} & ${names.identity(ParentRole.FATHER, journey.fatherName)}"
        }
        else -> "${ext.connectPartner} • ${journey.inviteCode}"
    }
    val ageTitle = if (actualDaysIntoWeek > 0) {
        "${strings.weekPrefix} $actualWeek, ${ext.dayShort} $actualDaysIntoWeek"
    } else {
        "${strings.weekPrefix} $actualWeek • ${strings.trimesterPrefix} $trimester"
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_sanctuary_1797156283038),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(listOf(Color(0x332A190E), Color(0xC22D1B10))))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 14.dp, top = 14.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = onPartnerClick,
                    color = Color(0xD9FFF8EE),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("partner_sync_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.People,
                            contentDescription = "Partner connection status",
                            tint = Color(0xFFB5532E),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = partnerSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF3E2212),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(36.dp))
                Text(
                    text = ageTitle,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color(0xFFFFFBF5)
                )
                Text(
                    text = "${journey.babyNickname} • ${care.daysToGo.format(daysLeft)} • ${formatEpochDay(journey.dueDateEpochDay)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFDE6CC)
                )
            }
        }
        WeekGrowth(
            actualWeek = actualWeek,
            inspectedWeek = inspectedWeek,
            growth = growth,
            onWeekChange = onWeekChange
        )
    }
}

@Composable
private fun RowScope.CalmTile(icon: ImageVector, label: String, testTag: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        modifier = Modifier
            .weight(1f)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp)
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(26.dp))
            Text(text = label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun TogetherCard(
    journey: PregnancyJourney,
    tasksText: String,
    onOpen: () -> Unit,
    onSendBlessing: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        HubRow(
            icon = Icons.Filled.People,
            title = strings.togetherSyncTitle,
            subtitle = tasksText,
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
            testTag = "home_shared_sync_shortcut",
            onClick = onOpen
        )
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (journey.latestBlessing.isNotBlank()) {
                Text(
                    text = listOf(LocalParentNames.current.identityByName(journey.latestBlessingFrom, journey), journey.latestBlessing)
                        .filter { it.isNotBlank() }
                        .joinToString(": "),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            FilledTonalButton(
                onClick = onSendBlessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("send_blessing_button")
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(ext.sendBlessing)
            }
        }
    }
}

@Composable
private fun WeekGrowth(
    actualWeek: Int,
    inspectedWeek: Int,
    growth: WeekGrowthInfo,
    onWeekChange: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val onCard = MaterialTheme.colorScheme.onSecondaryContainer
    val size = growth.sizeMetaphor
    val sizeText = if (LocalAppLanguage.current == AppLanguage.EN) {
        "About the size of ${if (size.first() in "AEIOU") "an" else "a"} ${size.lowercase()}"
    } else {
        "${ext.babySizePrefix}: $size"
    }
    var showRitual by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onWeekChange(inspectedWeek - 1) },
                enabled = inspectedWeek > 4,
                modifier = Modifier.testTag("prev_week_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "${strings.weekPrefix} ${inspectedWeek - 1}"
                )
            }
            Text(
                text = if (inspectedWeek == actualWeek) care.babyThisWeek else "${strings.weekPrefix} $inspectedWeek",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            IconButton(
                onClick = { onWeekChange(inspectedWeek + 1) },
                enabled = inspectedWeek < 40,
                modifier = Modifier.testTag("next_week_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "${strings.weekPrefix} ${inspectedWeek + 1}"
                )
            }
        }
        GrowthPictures(week = inspectedWeek)
        Text(text = sizeText, style = MaterialTheme.typography.titleMedium)
        Text(
            text = listOf(growth.lengthCm, growth.weightGrams)
                .joinToString(" • ") { if (it.startsWith("<")) it else "≈ $it" },
            style = MaterialTheme.typography.titleMedium
        )
        Text(text = growth.babyHighlight, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = if (growth.week <= LAST_WEEK_MEASURED_TO_BOTTOM) care.sizeNoteToBottom else care.sizeNoteToHeel,
            style = MaterialTheme.typography.bodySmall
        )
        TextButton(onClick = { showRitual = !showRitual }, modifier = Modifier.testTag("week_ritual_toggle")) {
            Text("Garbha Sanskar Ritual", color = onCard)
            Icon(
                imageVector = if (showRitual) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = onCard
            )
        }
        if (showRitual) {
            Text(growth.garbhaSanskarPractice, style = MaterialTheme.typography.bodyMedium)
            Text("Together (Partner Tip)", style = MaterialTheme.typography.titleSmall)
            Text(growth.partnerAction.withParentNames(LocalParentNames.current), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PartnerConnectionDialog(
    journey: PregnancyJourney,
    isGuestMode: Boolean,
    onCopyCode: () -> Unit,
    onSignInToSync: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val names = LocalParentNames.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.connectPartner, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isGuestMode) {
                    Text(
                        text = "You are exploring Garbha Veda in local Guest Mode. Sign in with Google to generate a shared 6-character Partner Code so husband and wife see baby growth, kicks, doctor visits, and notes live on both phones.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    if (journey.partnerConnected()) {
                        Text(
                            text = "Your sanctuary is lovingly connected! Both ${names.identity(ParentRole.MOTHER, journey.motherName)} and ${names.identity(ParentRole.FATHER, journey.fatherName)} see baby growth, health logs, appointments, and milestone letters live.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "Share this 6-character Partner Code with your spouse. When they sign in to Garbha Veda and choose 'Connect Partner', both apps sync live.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = journey.inviteCode,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalButton(
                                onClick = onCopyCode,
                                modifier = Modifier.testTag("copy_partner_code_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ext.copyCode)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isGuestMode) {
                Button(onClick = onSignInToSync) { Text("Sign in with Google") }
            } else {
                TextButton(onClick = onDismiss) { Text(ext.done) }
            }
        },
        dismissButton = if (isGuestMode) {
            { TextButton(onClick = onDismiss) { Text("Stay in Guest Mode") } }
        } else null
    )
}

@Composable
private fun SendBlessingDialog(
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var message by remember { mutableStateOf("") }
    val presets = listOf(
        "Sending a warm hug — rest your eyes and sip some water, love!",
        "Thinking of you and our little lotus right now.",
        "Can't wait to read tonight's Dharma story together."
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.blessingDialogTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                presets.forEach { preset ->
                    OutlinedButton(
                        onClick = { message = preset },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(preset, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(200) },
                    label = { Text("Your loving note") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blessing_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (message.isNotBlank()) onSend(message) },
                enabled = message.isNotBlank(),
                modifier = Modifier.testTag("confirm_send_blessing_button")
            ) {
                Text(ext.sendBlessing)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}

@Composable
private fun EditVitalsDialog(
    initialSleep: Double?,
    initialWeight: Double?,
    initialBp: String,
    onSave: (Double?, Double?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var sleepText by remember { mutableStateOf(initialSleep?.toString() ?: "") }
    var weightText by remember { mutableStateOf(initialWeight?.toString() ?: "") }
    var bpText by remember { mutableStateOf(initialBp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.vitalsDialogTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = sleepText,
                    onValueChange = { sleepText = it.take(5) },
                    label = { Text("${ext.historySleep} (${ext.hrsShort})") },
                    leadingIcon = { Icon(Icons.Filled.Bedtime, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.take(6) },
                    label = { Text("${ext.historyWeight} (kg, ${ext.optional})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bpText,
                    onValueChange = { bpText = it.take(20) },
                    label = { Text("${ext.historyBloodPressure} (118/76)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sleep = parseSleepHours(sleepText) ?: initialSleep
                    val weight = weightText.toDoubleOrNull()?.coerceIn(25.0, 250.0)
                    onSave(sleep, weight, bpText.trim().takeIf { it.isNotEmpty() })
                }
            ) {
                Text(ext.done)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}
