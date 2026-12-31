package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.BabyCardPrefs
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.data.model.dueDateEpochDayFromPregnancyAge
import com.example.data.model.formatEpochDay
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.MAX_PARENT_NAME
import com.example.i18n.namesForFather
import com.example.i18n.namesForMother
import com.example.wellness.CalmReminderScheduler
import kotlin.math.roundToInt

@Composable
fun CalmSettingsDialog(
    profile: UserProfile,
    journey: PregnancyJourney,
    babyCard: BabyCardPrefs,
    onUpdateBabyCard: (shown: Boolean, morningReminder: Boolean) -> Unit,
    isGuestMode: Boolean = false,
    onUpdateCalmPreferences: (Boolean, Boolean, Long) -> Unit,
    onUpdateJourneyInfo: (String, Long) -> Unit,
    onUpdateParentNames: (motherCalled: String, fatherCalled: String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onResetGuestData: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val currentLanguage = LocalAppLanguage.current
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    val supportEmail = stringResource(R.string.support_email)

    var calmSound by remember(profile) { mutableStateOf(profile.calmSoundEnabled) }
    var gentlePulses by remember(profile) { mutableStateOf(profile.warmHapticsEnabled) }
    var goalMins by remember(profile) { mutableFloatStateOf(profile.dailyScreenFreeGoalMins.toFloat().coerceIn(15f, 180f)) }
    var babyNickname by remember(journey) { mutableStateOf(journey.babyNickname) }
    var motherCalled by remember(journey) { mutableStateOf(journey.motherCalled) }
    var fatherCalled by remember(journey) { mutableStateOf(journey.fatherCalled) }
    var pregnancyWeeks by remember(journey) { mutableIntStateOf(journey.currentPregnancyWeek()) }
    var pregnancyDays by remember(journey) { mutableIntStateOf(journey.currentPregnancyDaysIntoWeek()) }

    var babyShown by remember { mutableStateOf(babyCard.shown) }
    var babyReminder by remember { mutableStateOf(babyCard.morningReminder) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        babyReminder = granted
        if (!granted) onShowMessage(care.allowNotifications)
    }

    var showDisclaimerDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val updatedDueEpochDay = remember(pregnancyWeeks, pregnancyDays) {
        dueDateEpochDayFromPregnancyAge(pregnancyWeeks, pregnancyDays)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isGuestMode) {
                        ext.settingsGuestBanner
                    } else {
                        "${LocalParentNames.current.identity(profile.parsedRole(), profile.displayName)} • ${ext.partnerCodePrefix}: ${journey.inviteCode}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                // App Language & Indian Voice Picker
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Translate,
                                contentDescription = strings.appLanguage,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(strings.appLanguage, style = MaterialTheme.typography.titleSmall)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = currentLanguage == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang.nativeName) },
                                    modifier = Modifier.testTag("settings_lang_${lang.code}")
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = babyNickname,
                    onValueChange = { babyNickname = it.take(40) },
                    label = { Text(strings.babyNicknameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(care.familyNames, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = care.familyNamesDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ParentNameField(
                        label = care.forMother,
                        value = motherCalled,
                        suggestions = currentLanguage.namesForMother(),
                        testTag = "settings_mother_called",
                        onValueChange = { motherCalled = it }
                    )
                    ParentNameField(
                        label = care.forFather,
                        value = fatherCalled,
                        suggestions = currentLanguage.namesForFather(),
                        testTag = "settings_father_called",
                        onValueChange = { fatherCalled = it }
                    )
                }

                // Pregnancy Age Editor (Weeks & Days)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.babyAgeLabel, style = MaterialTheme.typography.titleSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilledTonalIconButton(
                                    onClick = { if (pregnancyWeeks > 4) pregnancyWeeks-- },
                                    enabled = pregnancyWeeks > 4,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease week")
                                }
                                Text(
                                    text = "${ext.wkShort} $pregnancyWeeks + ${pregnancyDays}${ext.dayShort}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                FilledTonalIconButton(
                                    onClick = { if (pregnancyWeeks < 40) pregnancyWeeks++ },
                                    enabled = pregnancyWeeks < 40,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase week")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (0..6).forEach { day ->
                                FilterChip(
                                    selected = pregnancyDays == day,
                                    onClick = { pregnancyDays = day },
                                    label = { Text("+${day}${ext.dayShort}") }
                                )
                            }
                        }
                        Text(
                            text = "${ext.estDueDatePrefix}: ${formatEpochDay(updatedDueEpochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.natureSoundsLabel, style = MaterialTheme.typography.titleSmall)
                        Text(ext.natureSoundsDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = calmSound, onCheckedChange = { calmSound = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.gentlePulsesLabel, style = MaterialTheme.typography.titleSmall)
                        Text(ext.gentlePulsesDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = gentlePulses, onCheckedChange = { gentlePulses = it })
                }

                SettingSwitch(
                    title = care.babyDaily,
                    description = care.babyDailyDesc,
                    checked = babyShown,
                    testTag = "settings_baby_message",
                    onCheckedChange = { babyShown = it }
                )
                if (babyShown) {
                    SettingSwitch(
                        title = care.babyMorning,
                        description = care.babyMorningDesc,
                        checked = babyReminder,
                        testTag = "settings_baby_reminder",
                        onCheckedChange = { on ->
                            when {
                                !on || CalmReminderScheduler.hasNotificationPermission(context) -> babyReminder = on
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )
                }

                Column {
                    Text(
                        text = "${strings.dailyScreenFreeGoal}: ${goalMins.roundToInt()} ${ext.minShort}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = goalMins,
                        onValueChange = { goalMins = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )
                }

                HorizontalDivider()

                // Wellness Transparency, Privacy & Data Controls
                Text(
                    text = strings.privacyWellnessSection,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val opened = runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(privacyUrl))
                                context.startActivity(intent)
                            }.isSuccess
                            if (!opened) {
                                onShowMessage("Privacy Policy: $privacyUrl")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_privacy_policy_button")
                    ) {
                        Icon(Icons.Filled.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.privacyButton, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = { showDisclaimerDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_medical_disclaimer_button")
                    ) {
                        Icon(Icons.Filled.HealthAndSafety, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.medicalInfoButton, maxLines = 1)
                    }
                }

                if (isGuestMode && onResetGuestData != null) {
                    TextButton(
                        onClick = { showResetConfirmDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_reset_guest_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.clearGuestData, color = MaterialTheme.colorScheme.error)
                    }
                } else if (!isGuestMode) {
                    TextButton(
                        onClick = {
                            val mailto = Uri.parse(
                                "mailto:$supportEmail?subject=" +
                                    Uri.encode("Garbha Veda Account & Data Deletion Request") +
                                    "&body=" +
                                    Uri.encode("Please delete my Garbha Veda account and synced journey data.\n\nAccount Name: ${profile.displayName}\nPartner Code: ${journey.inviteCode}")
                            )
                            val opened = runCatching {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, mailto))
                            }.isSuccess
                            if (!opened) {
                                onShowMessage("Email $supportEmail to request full account & data deletion.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_delete_account_request_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.requestAccountDeletion, color = MaterialTheme.colorScheme.error)
                    }
                }

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_sign_out_button")
                ) {
                    Text(
                        text = if (isGuestMode) strings.signInOrExitGuest else strings.signOut,
                        color = if (isGuestMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    text = "Garbha Veda v${BuildConfig.VERSION_NAME} • ${ext.appVersionFooter}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onUpdateCalmPreferences(calmSound, gentlePulses, goalMins.roundToInt().toLong())
                    onUpdateBabyCard(babyShown, babyShown && babyReminder)
                    val trimmedNick = babyNickname.trim().ifBlank { journey.babyNickname }
                    if (trimmedNick != journey.babyNickname || updatedDueEpochDay != journey.dueDateEpochDay) {
                        onUpdateJourneyInfo(trimmedNick, updatedDueEpochDay)
                    }
                    if (motherCalled.trim() != journey.motherCalled || fatherCalled.trim() != journey.fatherCalled) {
                        onUpdateParentNames(motherCalled.trim(), fatherCalled.trim())
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("save_settings_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )

    if (showDisclaimerDialog) {
        AlertDialog(
            onDismissRequest = { showDisclaimerDialog = false },
            title = { Text(ext.disclaimerTitle, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = ext.disclaimerBody1,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = ext.disclaimerBody2,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${ext.supportContactPrefix}: $supportEmail",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showDisclaimerDialog = false }) {
                    Text(ext.understood)
                }
            }
        )
    }

    if (showResetConfirmDialog && onResetGuestData != null) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text(ext.clearGuestConfirmTitle, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = ext.clearGuestConfirmBody,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetGuestData()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(ext.clearDataButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(ext.cancel)
                }
            }
        )
    }
}

/** Type any name, or tap a suggestion. The first suggestion is the usual name, saved as no choice. */
@Composable
private fun ParentNameField(
    label: String,
    value: String,
    suggestions: List<String>,
    testTag: String,
    onValueChange: (String) -> Unit
) {
    val usual = suggestions.first()
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it.take(MAX_PARENT_NAME)) },
            label = { Text(label) },
            placeholder = { Text(usual) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestions.forEach { name ->
                FilterChip(
                    selected = value.trim().ifEmpty { usual } == name,
                    onClick = { onValueChange(if (name == usual) "" else name) },
                    label = { Text(name) }
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
