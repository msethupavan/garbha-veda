package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.BabyMessage
import com.example.data.model.BabyTopic
import com.example.i18n.CareStrings
import com.example.i18n.LocalCareStrings

private fun CareStrings.teaser(topic: BabyTopic): String = when (topic) {
    BabyTopic.GROWING -> topicGrowing
    BabyTopic.MOVING -> topicMoving
    BabyTopic.EATING -> topicEating
    BabyTopic.BONDING -> topicBonding
    BabyTopic.CHECKUP -> topicCheckup
    BabyTopic.PITA -> topicPita
    BabyTopic.CALM -> topicCalm
}

/** Baby's message for [epochDay]: a closed lotus until she opens it, then baby waves hello. */
@Composable
internal fun BabyMessageCard(
    epochDay: Long,
    message: BabyMessage,
    tomorrow: BabyTopic?,
    opened: Boolean,
    shareLabel: String,
    onOpen: () -> Unit,
    onSayHiAgain: () -> Unit,
    onShare: () -> Unit
) {
    val care = LocalCareStrings.current
    val colors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("baby_message_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // A new day starts with a fresh, closed lotus
            key(epochDay) {
                var replay by remember { mutableIntStateOf(0) }
                BabyLotus(
                    open = opened,
                    replay = replay,
                    description = if (opened) care.babyWaving else care.closedLotus
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        text = if (opened) message.hello else care.babyMessageTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = if (opened) message.words else care.babyMessageBody,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
                if (!opened) {
                    Button(
                        onClick = onOpen,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("baby_message_open")
                    ) {
                        Text(care.openMessage, textAlign = TextAlign.Center)
                    }
                } else {
                    Surface(
                        color = colors.surfaceContainerLowest,
                        contentColor = colors.onSurface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(care.tryToday) }
                                append("\n")
                                append(message.activity)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onShare,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("baby_message_share")
                        ) {
                            Text(shareLabel, textAlign = TextAlign.Center)
                        }
                        FilledTonalButton(
                            onClick = {
                                replay++
                                onSayHiAgain()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("baby_message_again")
                        ) {
                            Text(care.sayHiAgain, textAlign = TextAlign.Center)
                        }
                    }
                    if (tomorrow != null) {
                        Text(
                            text = care.tomorrow.format(care.teaser(tomorrow)),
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
            }
        }
    }
}
