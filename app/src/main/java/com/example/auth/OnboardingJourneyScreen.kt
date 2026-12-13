package com.example.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.ParentRole
import com.example.data.model.dueDateEpochDayFromPregnancyAge
import com.example.data.model.formatEpochDay
import kotlin.math.roundToInt

@Composable
fun OnboardingJourneyScreen(
    defaultDisplayName: String,
    isBusy: Boolean,
    onCreateJourney: (displayName: String, role: ParentRole, babyNickname: String, dueDateEpochDay: Long) -> Unit,
    onJoinJourney: (inviteCode: String, displayName: String, role: ParentRole) -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember { mutableStateOf(defaultDisplayName.ifBlank { "" }) }
    var selectedRole by remember { mutableStateOf(ParentRole.MOTHER) }
    var joinMode by remember { mutableStateOf(false) }

    // Create journey fields
    var babyNickname by remember { mutableStateOf("Little Lotus") }
    var pregnancyWeeks by remember { mutableIntStateOf(16) }
    var pregnancyDays by remember { mutableIntStateOf(0) }

    // Join partner fields
    var inviteCode by remember { mutableStateOf("") }

    val computedDueEpochDay = remember(pregnancyWeeks, pregnancyDays) {
        dueDateEpochDayFromPregnancyAge(pregnancyWeeks, pregnancyDays)
    }
    val previewGrowth = remember(pregnancyWeeks) {
        GarbhaContentCatalog.growthForWeek(pregnancyWeeks)
    }
    val previewTrimester = when {
        pregnancyWeeks <= 13 -> 1
        pregnancyWeeks <= 27 -> 2
        else -> 3
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Begin Your Journey",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Create a new sanctuary or link directly with your spouse.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("onboarding_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out"
                    )
                }
            }

            // Role & Name Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Who is joining today?",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ParentRole.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text("${role.label} (${role.sanskritTitle})") },
                                leadingIcon = if (selectedRole == role) {
                                    { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("role_chip_${role.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(50) },
                        label = { Text("Your Name") },
                        placeholder = { Text(if (selectedRole == ParentRole.MOTHER) "e.g., Ananya" else "e.g., Rohan") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("display_name_input")
                    )
                }
            }

            // Mode switcher: Create vs Connect to Partner
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = !joinMode,
                    onClick = { joinMode = false },
                    label = { Text("Start New Journey") },
                    leadingIcon = { Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_create_journey")
                )
                FilterChip(
                    selected = joinMode,
                    onClick = { joinMode = true },
                    label = { Text("Connect Partner") },
                    leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_join_partner")
                )
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!joinMode) {
                        Text(
                            text = "Baby's Age (Pregnancy Age)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = babyNickname,
                            onValueChange = { babyNickname = it.take(40) },
                            label = { Text("Baby's Loving Nickname") },
                            placeholder = { Text("Little Lotus, Ladoo, Sunshine...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("baby_nickname_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "How far along?",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = { if (pregnancyWeeks > 4) pregnancyWeeks-- },
                                        enabled = pregnancyWeeks > 4,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("onboarding_week_minus")
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease pregnancy week")
                                    }
                                    Text(
                                        text = "Week $pregnancyWeeks${if (pregnancyDays > 0) " + ${pregnancyDays}d" else ""}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FilledTonalIconButton(
                                        onClick = { if (pregnancyWeeks < 40) pregnancyWeeks++ },
                                        enabled = pregnancyWeeks < 40,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("onboarding_week_plus")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase pregnancy week")
                                    }
                                }
                            }
                            Slider(
                                value = pregnancyWeeks.toFloat(),
                                onValueChange = { pregnancyWeeks = it.roundToInt().coerceIn(4, 40) },
                                valueRange = 4f..40f,
                                steps = 35,
                                modifier = Modifier.testTag("week_slider")
                            )
                            Text(
                                text = "Extra Days",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                                        label = { Text("+${day}d") },
                                        modifier = Modifier.testTag("onboarding_day_$day")
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Week $pregnancyWeeks, Day $pregnancyDays • Trimester $previewTrimester",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Baby size: ${previewGrowth.sizeMetaphor} (${previewGrowth.lengthCm})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Estimated Due Date: ${formatEpochDay(computedDueEpochDay)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                onCreateJourney(
                                    displayName.ifBlank { selectedRole.sanskritTitle },
                                    selectedRole,
                                    babyNickname.ifBlank { "Little Lotus" },
                                    computedDueEpochDay
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("create_journey_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Create Shared Sanctuary", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        Text(
                            text = "Connect With Your Spouse",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Ask your partner to open Garbha Veda and share the 6-character Partner Code shown on their Journey screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = inviteCode,
                            onValueChange = { inviteCode = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(8) },
                            label = { Text("6-Character Partner Code") },
                            placeholder = { Text("e.g., VEDA84") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("partner_code_input")
                        )
                        Button(
                            onClick = {
                                onJoinJourney(
                                    inviteCode,
                                    displayName.ifBlank { selectedRole.sanskritTitle },
                                    selectedRole
                                )
                            },
                            enabled = !isBusy && inviteCode.length >= 6,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("join_journey_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Connect Together", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
