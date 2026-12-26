package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyHealthLog
import com.example.data.model.PrenatalTablet
import com.example.data.model.tabletsForHome
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.ui.CareData
import com.example.ui.LoadStatus

private const val WATER_GOAL = 8
private const val MAX_WATER = 25

/** Everything she can tick off or add today, without leaving Home. */
@Composable
internal fun HomeTodayCard(
    todayLog: DailyHealthLog?,
    tablets: List<PrenatalTablet>,
    loadStatus: LoadStatus,
    onToggleTablet: (PrenatalTablet) -> Unit,
    onOpenTablets: () -> Unit,
    onAdjustWater: (Int) -> Unit,
    onCountKicks: () -> Unit,
    onAddSleep: () -> Unit,
    onAddMood: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    val colors = MaterialTheme.colorScheme
    val tabletsReady = loadStatus.isReady(CareData.TABLETS)
    // Changing a day that has not loaded yet would overwrite what is already saved for it
    val healthReady = loadStatus.isReady(CareData.HEALTH)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = ext.today,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )

            if (tabletsReady) {
                TabletTicks(tablets, onToggleTablet, onOpenTablets)
                HorizontalDivider(color = colors.outlineVariant)
            }

            TodayRow(
                icon = Icons.Filled.WaterDrop,
                title = strings.hydration,
                value = if (healthReady) {
                    care.glassesCount.format((todayLog?.waterGlasses ?: 0L).toInt(), WATER_GOAL)
                } else null
            ) {
                val water = (todayLog?.waterGlasses ?: 0L).toInt()
                FilledTonalIconButton(
                    onClick = { onAdjustWater(-1) },
                    enabled = healthReady && water > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("water_minus_button")
                ) { Icon(Icons.Filled.Remove, contentDescription = care.removeGlass) }
                FilledIconButton(
                    onClick = { onAdjustWater(1) },
                    enabled = healthReady && water < MAX_WATER,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("water_plus_button")
                ) { Icon(Icons.Filled.Add, contentDescription = care.addGlass) }
            }

            TodayRow(
                icon = Icons.Filled.Favorite,
                title = strings.babyKicks,
                value = if (healthReady) care.kicksToday.format((todayLog?.kickCount ?: 0L).toInt()) else null
            ) {
                FilledTonalButton(
                    onClick = onCountKicks,
                    modifier = Modifier.testTag("open_kick_counter_home_button")
                ) { Text(care.countKicks) }
            }

            HorizontalDivider(color = colors.outlineVariant)

            val mood = todayLog?.parsedMood()
            val sleepAndBp = listOfNotNull(
                todayLog?.enteredSleepHours()?.let { "$it ${ext.hrsShort}" },
                todayLog?.bloodPressure?.takeIf { it.isNotBlank() }?.let { "${ext.historyBloodPressure} $it" }
            ).joinToString(" • ")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AddTile(
                    icon = Icons.Filled.Bedtime,
                    title = care.sleepAndBp,
                    value = sleepAndBp.ifEmpty { care.notAdded },
                    enabled = healthReady,
                    testTag = "vitals_edit_card",
                    onClick = onAddSleep
                )
                AddTile(
                    icon = Icons.Filled.Mood,
                    title = care.mood,
                    value = mood?.localizedLabel(ext) ?: care.notAdded,
                    enabled = healthReady,
                    testTag = "home_mood_tile",
                    onClick = onAddMood
                )
            }
            if (mood != null) {
                Text(
                    text = mood.guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TabletTicks(
    tablets: List<PrenatalTablet>,
    onToggleTablet: (PrenatalTablet) -> Unit,
    onOpenTablets: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    if (tablets.isEmpty()) {
        OutlinedButton(
            onClick = onOpenTablets,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_add_tablets")
        ) { Text(care.addTablets) }
        return
    }

    // The rows stay put while she ticks them, so a wrong tap is easy to take back. When all the
    // rows are ticked, the next tablets come up.
    var shownIds by remember(tablets.map { it.id }) { mutableStateOf(tablets.tabletsForHome().map { it.id }) }
    LaunchedEffect(tablets) {
        val shown = tablets.filter { it.id in shownIds }
        if (shown.all { it.takenToday() } && tablets.any { !it.takenToday() }) {
            shownIds = tablets.tabletsForHome().map { it.id }
        }
    }

    Text(
        text = care.takenCount.format(tablets.count { it.takenToday() }, tablets.size),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    tablets.filter { it.id in shownIds }.forEach { tablet ->
        val taken = tablet.takenToday()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    onClickLabel = (if (taken) care.markNotTaken else care.markTaken).format(tablet.name)
                ) { onToggleTablet(tablet) }
                .heightIn(min = 56.dp)
                .testTag("home_tablet_${tablet.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = if (taken) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (taken) ext.tabletsTakenToday else null,
                tint = if (taken) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tablet.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${tablet.timeLabel} • ${tablet.parsedMealTiming().localizedLabel(ext)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    TextButton(onClick = onOpenTablets, modifier = Modifier.testTag("home_all_tablets")) {
        Text(care.allTablets.format(tablets.size))
    }
}

@Composable
private fun TodayRow(icon: ImageVector, title: String, value: String?, action: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconTile(icon, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        action()
    }
}

@Composable
private fun RowScope.AddTile(
    icon: ImageVector,
    title: String,
    value: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .weight(1f)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
