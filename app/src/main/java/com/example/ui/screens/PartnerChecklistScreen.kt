package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.ParentRole
import com.example.data.model.PartnerCareTask
import com.example.data.model.PartnerTaskCategory
import com.example.data.model.TaskAssignee
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.localizedLabel
import com.example.i18n.localizedTitle
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

@Composable
fun PartnerChecklistScreen(
    profile: UserProfile,
    partnerTasks: List<PartnerCareTask>,
    isGuestMode: Boolean,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onAddTask: (title: String, category: PartnerTaskCategory, note: String, assignee: TaskAssignee) -> Unit,
    onToggleTask: (PartnerCareTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var selectedCategory by remember { mutableStateOf<PartnerTaskCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val completedCount = remember(partnerTasks) { partnerTasks.count { it.completed } }
    val totalCount = partnerTasks.size
    val progress = if (totalCount == 0) 0f else (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)

    val filteredTasks = remember(partnerTasks, selectedCategory) {
        val base = if (selectedCategory == null) {
            partnerTasks
        } else {
            partnerTasks.filter { it.parsedCategory() == selectedCategory }
        }
        base.sortedBy { it.completed }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Checklist,
                                    contentDescription = "Husband care checklist",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.pitasChecklist,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (isGuestMode) ext.guestSyncNote else ext.liveSyncActiveNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "$completedCount/$totalCount",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                        )

                        Text(
                            text = when {
                                totalCount == 0 -> "Add practical care items, scan reports, or hospital bag essentials."
                                completedCount == totalCount -> "Every care task is checked off — wonderful teamwork!"
                                else -> "${totalCount - completedCount} item(s) remaining for Pita to take care of."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            selectedCategory = null
                        },
                        label = { Text("${ext.all} ($totalCount)") },
                        modifier = Modifier.testTag("partner_cat_all")
                    )
                    PartnerTaskCategory.entries.forEach { cat ->
                        val catCount = partnerTasks.count { it.parsedCategory() == cat }
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                selectedCategory = cat
                            },
                            label = { Text("${cat.localizedLabel(ext)} ($catCount)") },
                            modifier = Modifier.testTag("partner_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(ext.emptyCategoryTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = ext.emptyCategorySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    PartnerTaskCard(
                        task = task,
                        onToggle = {
                            if (!task.completed) {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(4, profile.calmSoundEnabled)
                            } else {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                            }
                            onToggleTask(task)
                        },
                        onDelete = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            onDeleteTask(task.id)
                        }
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                showAddDialog = true
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(ext.addTask) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_partner_task_fab")
        )
    }

    if (showAddDialog) {
        AddPartnerTaskDialog(
            initialCategory = selectedCategory ?: PartnerTaskCategory.DAILY_CARE,
            onSave = { title, cat, note, assignee ->
                onAddTask(title, cat, note, assignee)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun PartnerTaskCard(
    task: PartnerCareTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.completed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("partner_task_card_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_partner_task_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (task.completed) "Mark task incomplete" else "Mark task completed",
                    tint = if (task.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = task.parsedAssignee().localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = task.parsedCategory().localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (task.note.isNotBlank()) {
                    Text(
                        text = task.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (task.completed && task.completedByName.isNotBlank()) {
                    val roleTitle = if (task.completedByRole.isNotBlank()) {
                        ParentRole.fromRaw(task.completedByRole).localizedTitle(ext)
                    } else ""
                    Text(
                        text = if (roleTitle.isNotBlank()) "${ext.completedByPrefix} $roleTitle • ${task.completedByName}" else "${ext.completedByPrefix} ${task.completedByName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_partner_task_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddPartnerTaskDialog(
    initialCategory: PartnerTaskCategory,
    onSave: (String, PartnerTaskCategory, String, TaskAssignee) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initialCategory) }
    var assignee by remember { mutableStateOf(TaskAssignee.FATHER) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ext.addJointTaskTitle, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text(ext.taskTitleLabel) },
                    placeholder = { Text(ext.addJointTaskTitle) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("partner_task_title_input")
                )
                Text(ext.assignedToLabel, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskAssignee.entries.forEach { who ->
                        FilterChip(
                            selected = assignee == who,
                            onClick = { assignee = who },
                            label = { Text(who.localizedLabel(ext)) }
                        )
                    }
                }
                Text(ext.categoryLabel, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PartnerTaskCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.localizedLabel(ext)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(280) },
                    label = { Text(ext.helpfulNoteLabel) },
                    placeholder = { Text(ext.optional) },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("partner_task_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSave(title.trim(), category, note.trim(), assignee) },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_partner_task_button")
            ) {
                Text(ext.saveTask)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(ext.cancel) }
        }
    )
}
