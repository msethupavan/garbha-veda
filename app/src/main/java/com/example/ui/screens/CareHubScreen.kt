package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.CareReminder
import com.example.data.model.DailyHealthLog
import com.example.data.model.DoctorAppointment
import com.example.data.model.PartnerCareTask
import com.example.data.model.PregnancyJourney
import com.example.data.model.PrenatalTablet
import com.example.data.model.nextVisit
import com.example.data.model.todayDateKey
import com.example.data.model.whenText
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.ui.CareData
import com.example.ui.LoadProblemCard
import com.example.ui.LoadStatus

/** The first page of the Care tab: every care screen, in four groups. */
@Composable
internal fun CareHubScreen(
    journey: PregnancyJourney,
    healthLogs: List<DailyHealthLog>,
    tablets: List<PrenatalTablet>,
    partnerTasks: List<PartnerCareTask>,
    reminders: List<CareReminder>,
    appointments: List<DoctorAppointment>,
    loadStatus: LoadStatus,
    onRetryLoading: () -> Unit,
    onOpen: (CareSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val colors = MaterialTheme.colorScheme

    // Says nothing about a list until it has loaded, so she never reads "no tablets" by mistake
    fun about(data: CareData, text: () -> String?): String? = if (loadStatus.isReady(data)) text() else null

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .testTag("care_hub"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (loadStatus.failed.isNotEmpty()) {
                item { LoadProblemCard(onRetry = onRetryLoading) }
            }
            item {
                HubGroup(care.hubMedicines) {
                    HubRow(
                        icon = Icons.Filled.Medication,
                        title = strings.careTablets,
                        subtitle = about(CareData.TABLETS) {
                            if (tablets.isEmpty()) ext.tabletsEmptyTitle
                            else care.takenCount.format(tablets.count { it.takenToday() }, tablets.size)
                        },
                        container = colors.primaryContainer,
                        content = colors.onPrimaryContainer,
                        testTag = "tab_tablets",
                        onClick = { onOpen(CareSection.TABLETS) }
                    )
                    HubRow(
                        icon = Icons.Filled.LocalHospital,
                        title = strings.careDoctorVisits,
                        subtitle = about(CareData.APPOINTMENTS) {
                            appointments.nextVisit()?.let { it.whenText().ifEmpty { it.title } } ?: care.noVisits
                        },
                        container = colors.primaryContainer,
                        content = colors.onPrimaryContainer,
                        testTag = "tab_doctor_visits",
                        onClick = { onOpen(CareSection.DOCTOR_VISITS) }
                    )
                }
            }
            item {
                HubGroup(care.hubBaby) {
                    HubRow(
                        icon = Icons.Filled.Favorite,
                        title = strings.careKickCounter,
                        subtitle = about(CareData.HEALTH) {
                            val today = healthLogs.firstOrNull { it.dateKey == todayDateKey() }
                            care.kicksToday.format((today?.kickCount ?: 0L).toInt())
                        },
                        container = colors.secondaryContainer,
                        content = colors.onSecondaryContainer,
                        testTag = "tab_kick_counter",
                        onClick = { onOpen(CareSection.KICK_COUNTER) }
                    )
                    HubRow(
                        icon = Icons.Filled.History,
                        title = strings.careHistory,
                        subtitle = care.seePastDays,
                        container = colors.secondaryContainer,
                        content = colors.onSecondaryContainer,
                        testTag = "tab_history",
                        onClick = { onOpen(CareSection.HISTORY) }
                    )
                }
            }
            item {
                HubGroup(care.hubFood) {
                    HubRow(
                        icon = Icons.Filled.RestaurantMenu,
                        title = strings.careAyurvedicDiet,
                        subtitle = care.dietSubtitle.format(journey.trimester()),
                        container = colors.tertiaryContainer,
                        content = colors.onTertiaryContainer,
                        testTag = "tab_ayurvedic_diet",
                        onClick = { onOpen(CareSection.AYURVEDIC_DIET) }
                    )
                    HubRow(
                        icon = Icons.Filled.Schedule,
                        title = strings.careRoutines,
                        subtitle = about(CareData.REMINDERS) {
                            if (reminders.isEmpty()) ext.routinesEmptyTitle
                            else care.doneCount.format(reminders.count { it.completedToday() }, reminders.size)
                        },
                        container = colors.tertiaryContainer,
                        content = colors.onTertiaryContainer,
                        testTag = "tab_daily_routines",
                        onClick = { onOpen(CareSection.DAILY_ROUTINES) }
                    )
                }
            }
            item {
                HubGroup(care.hubTogether) {
                    HubRow(
                        icon = Icons.Filled.Sync,
                        title = strings.careTogetherSync,
                        subtitle = care.sharedSubtitle,
                        testTag = "tab_together_sync",
                        onClick = { onOpen(CareSection.TOGETHER_SYNC) }
                    )
                    HubRow(
                        icon = Icons.Filled.Checklist,
                        title = strings.carePitasList,
                        subtitle = about(CareData.PARTNER_TASKS) {
                            if (partnerTasks.isEmpty()) null
                            else care.doneCount.format(partnerTasks.count { it.completed }, partnerTasks.size)
                        },
                        testTag = "tab_partner_list",
                        onClick = { onOpen(CareSection.PARTNER_LIST) }
                    )
                }
            }
            item {
                DoctorCallLink(
                    title = care.doctorTitle,
                    subtitle = care.doctorSubtitle,
                    onClick = { onOpen(CareSection.DOCTOR_CALL) }
                )
            }
        }
    }
}

@Composable
private fun HubGroup(title: String, rows: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 4.dp)
                    .semantics { heading() }
            )
            rows()
        }
    }
}

@Composable
internal fun HubRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    testTag: String,
    onClick: () -> Unit,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconTile(icon, container, content)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun IconTile(icon: ImageVector, container: Color, content: Color) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = content)
    }
}
