package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DharmaStory
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.PregnancyJourney
import com.example.data.model.UserProfile
import com.example.wellness.CalmSoundEngine
import com.example.wellness.WarmHapticEngine
import java.util.Locale

enum class WisdomTab { MANTRAS_AUDIO, DHARMA_STORIES, WEEK_TRIVIA }

@Composable
fun WisdomScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    selectedTab: WisdomTab,
    onSelectTab: (WisdomTab) -> Unit,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onTriviaCorrect: () -> Unit,
    onStoryCompleted: () -> Unit
) {
    var readingStory by remember { mutableStateOf<DharmaStory?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == WisdomTab.MANTRAS_AUDIO,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectTab(WisdomTab.MANTRAS_AUDIO)
                },
                label = { Text("Mantras & Audio") },
                leadingIcon = { Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_mantras_audio")
            )
            FilterChip(
                selected = selectedTab == WisdomTab.DHARMA_STORIES,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectTab(WisdomTab.DHARMA_STORIES)
                },
                label = { Text("Stories") },
                leadingIcon = { Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_dharma_stories")
            )
            FilterChip(
                selected = selectedTab == WisdomTab.WEEK_TRIVIA,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectTab(WisdomTab.WEEK_TRIVIA)
                },
                label = { Text("Growth Trivia") },
                leadingIcon = { Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_growth_trivia")
            )
        }

        when (selectedTab) {
            WisdomTab.MANTRAS_AUDIO -> {
                MantrasAudioScreen(
                    profile = profile,
                    journey = journey,
                    haptics = haptics,
                    soundEngine = soundEngine,
                    modifier = Modifier.weight(1f)
                )
            }
            WisdomTab.DHARMA_STORIES -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .clip(RoundedCornerShape(26.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_dharma_stories_1797156282874),
                                    contentDescription = "Glowing brass diya and palm-leaf manuscripts",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC211610)))
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(18.dp)
                                ) {
                                    Text(
                                        text = "Sanatana Dharma Garbha Katha",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color(0xFFFFFBF5)
                                    )
                                    Text(
                                        text = "${journey.completedStoriesCount} stories shared with ${journey.babyNickname} • Listen eyes-closed anytime",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFF6DFC2)
                                    )
                                }
                            }
                        }

                        items(GarbhaContentCatalog.dharmaStories, key = { it.id }) { story ->
                            DharmaStoryCard(
                                story = story,
                                onClick = {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                    readingStory = story
                                }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(14.dp)) }
                    }
                }
            }
            WisdomTab.WEEK_TRIVIA -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            WeekByWeekTriviaSection(
                                profile = profile,
                                journey = journey,
                                haptics = haptics,
                                soundEngine = soundEngine,
                                onTriviaCorrect = onTriviaCorrect
                            )
                        }
                        item { Spacer(modifier = Modifier.height(14.dp)) }
                    }
                }
            }
        }
    }

    readingStory?.let { story ->
        DharmaStoryReaderDialog(
            story = story,
            profile = profile,
            haptics = haptics,
            onMarkCompleted = {
                haptics.lotusShimmer(profile.warmHapticsEnabled)
                soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                onStoryCompleted()
                readingStory = null
            },
            onDismiss = { readingStory = null }
        )
    }
}

@Composable
private fun DharmaStoryCard(
    story: DharmaStory,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("story_card_${story.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = story.virtueTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${story.readingMinutes} min • ${story.recommendedTrimester}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = story.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = story.scriptureSource,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = story.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DharmaStoryReaderDialog(
    story: DharmaStory,
    profile: UserProfile,
    haptics: WarmHapticEngine,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                engine?.setSpeechRate(0.82f)
                engine?.setPitch(0.95f)
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    Dialog(
        onDismissRequest = {
            tts.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = story.scriptureSource,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = {
                            tts.stop()
                            onDismiss()
                        }
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close story")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = story.title,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Sanskrit Blessing Card
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = story.sanskritBlessing,
                                style = MaterialTheme.typography.titleMedium,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = story.blessingMeaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Listen Eyes-Closed Audio Control (reduces screen time!)
                    FilledTonalButton(
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            if (isSpeaking) {
                                tts.stop()
                                isSpeaking = false
                            } else if (ttsReady) {
                                val fullScript = buildString {
                                    append(story.title).append(". ")
                                    story.paragraphs.forEach { append(it).append(" ") }
                                    append(story.reflectionForBaby)
                                }
                                tts.speak(fullScript, TextToSpeech.QUEUE_FLUSH, null, story.id)
                                isSpeaking = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("listen_story_tts_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.StopCircle else Icons.Filled.Hearing,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSpeaking) "Stop Calm Voice" else "Listen Eyes-Closed (Calm Narration)")
                    }

                    story.paragraphs.forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Garbha Sanskar Reflection",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = story.reflectionForBaby,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        tts.stop()
                        onMarkCompleted()
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_story_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Bless & Share Story Complete")
                }
            }
        }
    }
}

@Composable
private fun WeekByWeekTriviaSection(
    profile: UserProfile,
    journey: PregnancyJourney,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    onTriviaCorrect: () -> Unit
) {
    val currentTrimester = journey.trimester()
    var selectedTrimesterFilter by remember { mutableIntStateOf(0) } // 0 = All
    val filteredQuestions = remember(selectedTrimesterFilter) {
        if (selectedTrimesterFilter == 0) GarbhaContentCatalog.triviaQuestions
        else GarbhaContentCatalog.triviaQuestions.filter { it.trimester == selectedTrimesterFilter }
    }
    var questionIndex by remember(selectedTrimesterFilter) { mutableIntStateOf(0) }
    var chosenOption by remember(selectedTrimesterFilter, questionIndex) { mutableIntStateOf(-1) }

    val question = filteredQuestions[questionIndex.mod(filteredQuestions.size)]

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Shared Trivia Score Banner
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Week-by-Week Growth Trivia", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "You are in Trimester $currentTrimester • Play together!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Trivia score",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${journey.triviaScore} pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Trimester filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0 to "All", 1 to "Tri 1", 2 to "Tri 2", 3 to "Tri 3").forEach { (tri, label) ->
                FilterChip(
                    selected = selectedTrimesterFilter == tri,
                    onClick = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        selectedTrimesterFilter = tri
                    },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Active Trivia Card
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Trimester ${question.trimester} • ${question.weekRange}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(questionIndex % filteredQuestions.size) + 1} / ${filteredQuestions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = question.question,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                question.options.forEachIndexed { idx, optionText ->
                    val answered = chosenOption != -1
                    val isCorrectOption = idx == question.correctIndex
                    val isSelected = idx == chosenOption
                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                        isSelected -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    }
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !answered) {
                                chosenOption = idx
                                if (idx == question.correctIndex) {
                                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                                    soundEngine.playRagaNote(5, profile.calmSoundEnabled)
                                    onTriviaCorrect()
                                } else {
                                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                                }
                            }
                            .testTag("trivia_option_$idx")
                    ) {
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected || (answered && isCorrectOption)) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                if (chosenOption != -1) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (chosenOption == question.correctIndex) "Wonderful! +10 Shared Points" else "Sweet Growth Insight",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Button(
                        onClick = {
                            haptics.softBlossomTap(profile.warmHapticsEnabled)
                            questionIndex = (questionIndex + 1) % filteredQuestions.size
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next_trivia_button")
                    ) {
                        Text("Next Growth Question")
                    }
                } else {
                    OutlinedButton(
                        onClick = { questionIndex = (questionIndex + 1) % filteredQuestions.size },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Skip Question")
                    }
                }
            }
        }
    }
}
