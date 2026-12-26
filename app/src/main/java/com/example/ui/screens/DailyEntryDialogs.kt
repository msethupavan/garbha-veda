package com.example.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.MaternalMood
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel

/** Reads "7.5" or "7,5"; null unless it is a possible number of hours slept. */
internal fun parseSleepHours(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 && it <= 24.0 }

@Composable
internal fun SleepHoursDialog(onSave: (Double) -> Unit, onDismiss: () -> Unit) {
    val ext = LocalExtendedStrings.current
    val care = LocalCareStrings.current
    var text by remember { mutableStateOf("") }
    val hours = parseSleepHours(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(care.sleepQuestion, style = MaterialTheme.typography.headlineSmall) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(5) },
                label = { Text("${ext.historySleep} (${ext.hrsShort})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("sleep_hours_input")
            )
        },
        confirmButton = {
            Button(onClick = { hours?.let(onSave) }, enabled = hours != null) { Text(ext.done) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(ext.cancel) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MoodDialog(
    selected: MaternalMood?,
    onSelect: (MaternalMood) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LocalAppStrings.current.howIsMaaFeeling, style = MaterialTheme.typography.headlineSmall) },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MaternalMood.entries.forEach { mood ->
                    FilterChip(
                        selected = mood == selected,
                        onClick = { onSelect(mood) },
                        label = { Text(mood.localizedLabel(ext), style = MaterialTheme.typography.bodyLarge) },
                        modifier = Modifier.testTag("mood_chip_${mood.name.lowercase()}")
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(ext.cancel) } }
    )
}
