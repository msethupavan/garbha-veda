package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MilestoneCategory
import com.example.data.model.MilestoneNote
import com.example.data.model.ParentRole
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.localizedLabel
import com.example.i18n.withParentNames
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine

@Composable
fun MilestonesScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    milestones: List<MilestoneNote>,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onAddMilestone: (String, String, Int, MilestoneCategory) -> Unit,
    onUpdateMilestone: (String, String, String, Int, MilestoneCategory) -> Unit,
    onToggleMilestoneDone: (MilestoneNote) -> Unit,
    onDeleteMilestone: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    var selectedFilter by remember { mutableStateOf<MilestoneCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<MilestoneNote?>(null) }

    val visibleNotes = remember(milestones, selectedFilter) {
        if (selectedFilter == null) milestones
        else milestones.filter { it.parsedCategory() == selectedFilter }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.milestoneNotesTitle,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = ext.milestonesSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("${ext.all} (${milestones.size})") }
                    )
                    MilestoneCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedFilter == cat,
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                selectedFilter = if (selectedFilter == cat) null else cat
                            },
                            label = { Text(cat.localizedLabel(ext)) }
                        )
                    }
                }
            }

            if (visibleNotes.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(strings.beginMemoryBook, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = ext.emptyMilestonesSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showAddDialog = true },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(strings.writeFirstMilestone)
                            }
                        }
                    }
                }
            } else {
                items(visibleNotes, key = { it.id }) { note ->
                    val canEdit = note.authorUid == profile.userId || note.authorUid.isBlank()
                    MilestoneTimelineCard(
                        note = note,
                        canEdit = canEdit,
                        onToggleDone = {
                            if (!note.completed) {
                                haptics.lotusShimmer(profile.warmHapticsEnabled)
                                soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                            } else {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                            }
                            onToggleMilestoneDone(note)
                        },
                        onEdit = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            editingNote = note
                        },
                        onDelete = { onDeleteMilestone(note.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                haptics.softBlossomTap(profile.warmHapticsEnabled)
                showAddDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_milestone_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add milestone note")
        }
    }

    if (showAddDialog) {
        MilestoneFormDialog(
            defaultWeek = journey.currentPregnancyWeek(),
            onSave = { title, content, week, category ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                onAddMilestone(title, content, week, category)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingNote?.let { note ->
        MilestoneFormDialog(
            defaultWeek = journey.currentPregnancyWeek(),
            initialNote = note,
            onSave = { title, content, week, category ->
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                onUpdateMilestone(note.id, title, content, week, category)
                editingNote = null
            },
            onDismiss = { editingNote = null }
        )
    }
}

@Composable
private fun MilestoneTimelineCard(
    note: MilestoneNote,
    canEdit: Boolean,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedStrings.current
    val isMother = note.parsedAuthorRole() == ParentRole.MOTHER
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (note.completed) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    IconButton(
                        onClick = onToggleDone,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_milestone_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = if (note.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = if (note.completed) "Mark milestone pending" else "Mark milestone celebrated",
                            tint = if (note.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${ext.wkShort} ${note.pregnancyWeek}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = note.parsedCategory().localizedLabel(ext),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canEdit) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_milestone_note_${note.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = ext.edit,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_milestone_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete milestone",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = note.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = if (isMother) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${ext.writtenByPrefix} ${LocalParentNames.current.identity(note.parsedAuthorRole(), note.authorName)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (note.completed) {
                    val celebLabel = if (note.completedByName.isNotBlank()) {
                        "${ext.done} • ${LocalParentNames.current.identity(note.completedByRole, note.completedByName)}"
                    } else ext.done
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = celebLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MilestoneFormDialog(
    defaultWeek: Int,
    initialNote: MilestoneNote? = null,
    onSave: (String, String, Int, MilestoneCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val isEditing = initialNote != null
    var title by remember(initialNote) { mutableStateOf(initialNote?.title.orEmpty()) }
    var content by remember(initialNote) { mutableStateOf(initialNote?.content.orEmpty()) }
    var week by remember(initialNote) {
        mutableIntStateOf((initialNote?.pregnancyWeek?.toInt() ?: defaultWeek).coerceIn(4, 40))
    }
    var category by remember(initialNote) {
        mutableStateOf(initialNote?.parsedCategory() ?: MilestoneCategory.LETTER)
    }

    val prompts = listOf(
        "First Little Flutter!" to "Today I felt your gentle flutter for the first time and smiled with tears of joy.",
        "Letter to Our Little Lotus" to "Dear baby, both Maa and Paa are counting down the calm days until we hold you."
            .withParentNames(LocalParentNames.current)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) ext.edit else ext.newMilestoneTitle,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        prompts.forEach { (pTitle, pBody) ->
                            OutlinedButton(
                                onClick = {
                                    title = pTitle
                                    content = pBody
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(pTitle.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(100) },
                    label = { Text(ext.milestoneTitleLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milestone_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it.take(1500) },
                    label = { Text(ext.milestoneContentLabel) },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milestone_content_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${ext.pregnancyWeekLabel}: $week", style = MaterialTheme.typography.titleSmall)
                    Row {
                        TextButton(onClick = { if (week > 4) week-- }) { Text("-1${ext.wkShort}") }
                        TextButton(onClick = { if (week < 40) week++ }) { Text("+1${ext.wkShort}") }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MilestoneCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.localizedLabel(ext)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && content.isNotBlank()) onSave(title, content, week, category) },
                enabled = title.isNotBlank() && content.isNotBlank(),
                modifier = Modifier.testTag("save_milestone_button")
            ) {
                Text(if (isEditing) strings.save else ext.treasureMemory)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(ext.cancel) } }
    )
}
