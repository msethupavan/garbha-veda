package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.data.model.dueDateEpochDayFromPregnancyAge
import com.example.data.model.formatEpochDay
import kotlin.math.roundToInt

@Composable
fun CalmSettingsDialog(
    profile: UserProfile,
    journey: PregnancyJourney,
    isGuestMode: Boolean = false,
    onUpdateCalmPreferences: (Boolean, Boolean, Long) -> Unit,
    onUpdateJourneyInfo: (String, Long) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    var calmSound by remember(profile) { mutableStateOf(profile.calmSoundEnabled) }
    var gentlePulses by remember(profile) { mutableStateOf(profile.warmHapticsEnabled) }
    var goalMins by remember(profile) { mutableFloatStateOf(profile.dailyScreenFreeGoalMins.toFloat().coerceIn(15f, 180f)) }
    var babyNickname by remember(journey) { mutableStateOf(journey.babyNickname) }
    var pregnancyWeeks by remember(journey) { mutableIntStateOf(journey.currentPregnancyWeek()) }
    var pregnancyDays by remember(journey) { mutableIntStateOf(journey.currentPregnancyDaysIntoWeek()) }

    val updatedDueEpochDay = remember(pregnancyWeeks, pregnancyDays) {
        dueDateEpochDayFromPregnancyAge(pregnancyWeeks, pregnancyDays)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sanctuary Settings", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isGuestMode) {
                        "Local Guest Mode • Sign in with Google to link husband & wife"
                    } else {
                        "${profile.displayName} (${profile.parsedRole().sanskritTitle}) • Partner Code: ${journey.inviteCode}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = babyNickname,
                    onValueChange = { babyNickname = it.take(40) },
                    label = { Text("Baby's Nickname") },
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
                            Text("Baby's Age", style = MaterialTheme.typography.titleSmall)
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
                        Text("Nature Soundscapes & Chimes", style = MaterialTheme.typography.titleSmall)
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
                        Text("Gentle Vibration Pulses", style = MaterialTheme.typography.titleSmall)
                        Text("Soft heartbeat & breathing rhythm instead of sharp buzzes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = gentlePulses, onCheckedChange = { gentlePulses = it })
                }

                Column {
                    Text(
                        text = "Daily Screen-Free Goal: ${goalMins.roundToInt()} min",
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

                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("settings_sign_out_button")
                ) {
                    Text(
                        text = if (isGuestMode) "Sign in with Google / Exit Guest" else "Sign Out",
                        color = if (isGuestMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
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
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
