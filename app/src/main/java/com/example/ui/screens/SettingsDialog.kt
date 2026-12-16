package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.data.model.dueDateEpochDayFromPregnancyAge
import com.example.data.model.formatEpochDay
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import kotlin.math.roundToInt

@Composable
fun CalmSettingsDialog(
    profile: UserProfile,
    journey: PregnancyJourney,
    isGuestMode: Boolean = false,
    onUpdateCalmPreferences: (Boolean, Boolean, Long) -> Unit,
    onUpdateJourneyInfo: (String, Long) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onResetGuestData: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current
    val privacyUrl = stringResource(R.string.privacy_policy_url)
    val supportEmail = stringResource(R.string.support_email)

    var calmSound by remember(profile) { mutableStateOf(profile.calmSoundEnabled) }
    var gentlePulses by remember(profile) { mutableStateOf(profile.warmHapticsEnabled) }
    var goalMins by remember(profile) { mutableFloatStateOf(profile.dailyScreenFreeGoalMins.toFloat().coerceIn(15f, 180f)) }
    var babyNickname by remember(journey) { mutableStateOf(journey.babyNickname) }
    var pregnancyWeeks by remember(journey) { mutableIntStateOf(journey.currentPregnancyWeek()) }
    var pregnancyDays by remember(journey) { mutableIntStateOf(journey.currentPregnancyDaysIntoWeek()) }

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
                        "Local Guest Mode (saved on this device) • Sign in with Google to link husband & wife"
                    } else {
                        "${profile.displayName} (${profile.parsedRole().sanskritTitle}) • Partner Code: ${journey.inviteCode}"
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
                                    text = "Wk $pregnancyWeeks + ${pregnancyDays}d",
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
                                    label = { Text("+${day}d") }
                                )
                            }
                        }
                        Text(
                            text = "Est. Due Date: ${formatEpochDay(updatedDueEpochDay)}",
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
                        Text("Offline rain, river, breeze & tanpura tones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        Text("Soft heartbeat & breathing rhythm instead of sharp buzzes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = gentlePulses, onCheckedChange = { gentlePulses = it })
                }

                Column {
                    Text(
                        text = "${strings.dailyScreenFreeGoal}: ${goalMins.roundToInt()} min",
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
                    text = "Garbha Veda v${BuildConfig.VERSION_NAME} • Private Couple Sanctuary",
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
                    val trimmedNick = babyNickname.trim().ifBlank { journey.babyNickname }
                    if (trimmedNick != journey.babyNickname || updatedDueEpochDay != journey.dueDateEpochDay) {
                        onUpdateJourneyInfo(trimmedNick, updatedDueEpochDay)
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
            title = { Text("Medical & Wellness Disclaimer", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Garbha Veda is designed for Garbha Sanskar enrichment, mindful relaxation, traditional Ayurvedic nutrition inspiration, and personal pregnancy journaling.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "It is not a medical device and does not provide medical diagnosis, clinical advice, or emergency care. Always consult a qualified OB-GYN, midwife, or healthcare provider regarding fetal kick counts, prenatal tablets, blood pressure, diet changes, or any symptoms.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Support & Privacy Contact: $supportEmail",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showDisclaimerDialog = false }) {
                    Text("Understood")
                }
            }
        )
    }

    if (showResetConfirmDialog && onResetGuestData != null) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Clear Local Guest Data?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "This will erase your locally saved Guest logs, tablets, doctor visits, milestones, and checklist progress on this device.",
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
                    Text("Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
