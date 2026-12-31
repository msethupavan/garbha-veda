package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.BabyMessage
import com.example.data.model.BabyReading
import com.example.data.model.BabyTopic
import com.example.data.model.ParentRole
import com.example.i18n.CareStrings
import com.example.i18n.LocalCareStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.withParentNames

private fun CareStrings.teaser(topic: BabyTopic): String = when (topic) {
    BabyTopic.GROWING -> topicGrowing
    BabyTopic.MOVING -> topicMoving
    BabyTopic.EATING -> topicEating
    BabyTopic.BONDING, BabyTopic.FATHER -> topicBonding
    BabyTopic.CHECKUP -> topicCheckup
    BabyTopic.CALM -> topicCalm
}

/** Baby's message to the mother, closed until she opens it. */
internal class MessageForMother(
    val message: BabyMessage,
    val tomorrow: BabyTopic?,
    val opened: Boolean,
    val onOpen: () -> Unit,
    val onShare: () -> Unit,
    val onReadToo: () -> Unit
)

/** Lines baby asks a parent to read aloud. */
internal class LinesToRead(
    val reading: BabyReading,
    /** Baby's small request to the father, once a week. */
    val request: BabyMessage?,
    val done: Boolean,
    val onSkip: () -> Unit,
    val onDone: () -> Unit,
    /** Only for the mother, who sees her message first. */
    val onBackToMessage: (() -> Unit)?
)

/**
 * A moment with baby: a [message] for the mother, or [lines] for a parent to read aloud. The lotus
 * opens once she opens the message or the lines are done. Exactly one of the two is given.
 * Either parent can be chosen, as a family may share one phone.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BabyMomentCard(
    epochDay: Long,
    parent: ParentRole,
    message: MessageForMother?,
    lines: LinesToRead?,
    otherParentHasRead: Boolean,
    onChooseParent: (ParentRole) -> Unit,
    onSeeAgain: () -> Unit
) {
    val care = LocalCareStrings.current
    val names = LocalParentNames.current
    val colors = MaterialTheme.colorScheme
    val other = if (parent == ParentRole.MOTHER) ParentRole.FATHER else ParentRole.MOTHER
    val open = message?.opened ?: (lines?.done == true)
    // Baby always waves with a message, and changes from day to day after the reading
    val reaction = if (message != null) {
        BabyReaction.WAVE
    } else {
        BabyReaction.entries[(epochDay + parent.ordinal).mod(BabyReaction.entries.size)]
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("baby_moment_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                listOf(ParentRole.MOTHER, ParentRole.FATHER).forEach { role ->
                    FilterChip(
                        selected = role == parent,
                        onClick = { onChooseParent(role) },
                        label = { Text(names.called(role)) },
                        modifier = Modifier.testTag("baby_for_${role.name.lowercase()}")
                    )
                }
            }
            // A new day, the other parent or the other view starts afresh
            key(epochDay, parent, message != null) {
                var replay by remember { mutableIntStateOf(0) }
                BabyLotus(
                    open = open,
                    reaction = reaction,
                    replay = replay,
                    description = when {
                        !open -> care.closedLotus
                        reaction == BabyReaction.WAVE -> care.babyWaving
                        reaction == BabyReaction.SMILE -> care.babySmiling
                        else -> care.babySleeping
                    }
                )
                val seeAgain = {
                    replay++
                    onSeeAgain()
                }
                message?.let { MessageContent(it, seeAgain) }
                lines?.let { LinesContent(it, parent, seeAgain) }
            }
            if (otherParentHasRead) {
                Text(
                    text = care.readBy.format(names.called(other)),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("read_by_other_parent")
                )
            }
        }
    }
}

@Composable
private fun MessageContent(forMother: MessageForMother, onSeeAgain: () -> Unit) {
    val care = LocalCareStrings.current
    val names = LocalParentNames.current
    val message = forMother.message
    val opened = forMother.opened

    CardTitle(if (opened) message.hello.withParentNames(names) else care.babyMessageTitle)
    Text(
        text = if (opened) message.words.withParentNames(names) else care.babyMessageBody,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center
    )
    if (!opened) {
        Button(onClick = forMother.onOpen, modifier = Modifier.wideButton("baby_message_open")) {
            Text(care.openMessage, textAlign = TextAlign.Center)
        }
        return
    }
    Panel {
        Text(care.tryToday, style = MaterialTheme.typography.titleSmall)
        Text(message.activity.withParentNames(names), style = MaterialTheme.typography.bodyLarge)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = forMother.onShare,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("baby_message_share")
        ) {
            Text(care.share, textAlign = TextAlign.Center)
        }
        FilledTonalButton(
            onClick = onSeeAgain,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("baby_message_again")
        ) {
            Text(care.sayHiAgain, textAlign = TextAlign.Center)
        }
    }
    PlainButton(care.readToo, "read_too", forMother.onReadToo)
    forMother.tomorrow?.let {
        Text(
            text = care.tomorrow.format(care.teaser(it)),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
    Text(
        text = care.babyMessageNote,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun LinesContent(lines: LinesToRead, reader: ParentRole, onSeeAgain: () -> Unit) {
    val care = LocalCareStrings.current
    val names = LocalParentNames.current

    CardTitle(if (lines.done) care.readDoneTitle else care.readAsk.format(names.called(reader)))
    if (!lines.done) {
        Text(care.readHint, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
    Panel {
        lines.reading.lines.forEach {
            Text(it.withParentNames(names), style = MaterialTheme.typography.titleMedium)
        }
        lines.reading.thenSay?.let {
            Text(
                text = it.withParentNames(names),
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    if (lines.done) {
        FilledTonalButton(onClick = onSeeAgain, modifier = Modifier.wideButton("read_see_again")) {
            Text(care.sayHiAgain, textAlign = TextAlign.Center)
        }
    } else {
        Button(onClick = lines.onDone, modifier = Modifier.wideButton("read_done")) {
            Text(care.readDone, textAlign = TextAlign.Center)
        }
        PlainButton(care.readSkip, "read_skip", lines.onSkip)
    }
    lines.request?.let {
        Panel {
            Text(care.tryToday, style = MaterialTheme.typography.titleSmall)
            Text(
                "${it.hello} ${it.words} ${it.activity}".withParentNames(names),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
    lines.onBackToMessage?.let { PlainButton(care.backToMessage, "back_to_message", it) }
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics {
            heading()
            liveRegion = LiveRegionMode.Polite
        }
    )
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun PlainButton(text: String, testTag: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.testTag(testTag)) {
        Text(text, color = MaterialTheme.colorScheme.onPrimaryContainer, textAlign = TextAlign.Center)
    }
}

private fun Modifier.wideButton(testTag: String): Modifier = this
    .fillMaxWidth()
    .heightIn(min = 48.dp)
    .testTag(testTag)
