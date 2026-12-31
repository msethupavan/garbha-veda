package com.example.ui.screens

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DharmaStory
import com.example.data.model.GarbhaContentCatalog
import com.example.data.model.PregnancyJourney
import com.example.data.model.PregnancyTriviaQuestion
import com.example.data.model.UserProfile
import com.example.data.model.currentUtcEpochDay
import com.example.data.model.todayDateKey
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.LocalExtendedStrings
import com.example.i18n.LocalParentNames
import com.example.i18n.configureTtsLanguage
import com.example.i18n.withParentNames
import com.example.wellness.CalmSoundEngine
import com.example.wellness.MantraAudioPlayer
import com.example.wellness.WarmHapticEngine

enum class WisdomTab { MANTRAS_AUDIO, DHARMA_STORIES, WEEK_TRIVIA }

@Composable
fun WisdomScreen(
    profile: UserProfile,
    journey: PregnancyJourney,
    selectedTab: WisdomTab,
    onSelectTab: (WisdomTab) -> Unit,
    haptics: WarmHapticEngine,
    soundEngine: CalmSoundEngine,
    mantraPlayer: MantraAudioPlayer,
    onTriviaCorrect: () -> Unit,
    onStoryCompleted: () -> Unit
) {
    val strings = LocalAppStrings.current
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
                label = { Text(strings.tabMantrasAudio) },
                leadingIcon = { Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_mantras_audio")
            )
            FilterChip(
                selected = selectedTab == WisdomTab.DHARMA_STORIES,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectTab(WisdomTab.DHARMA_STORIES)
                },
                label = { Text(strings.tabStories) },
                leadingIcon = { Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.testTag("tab_dharma_stories")
            )
            FilterChip(
                selected = selectedTab == WisdomTab.WEEK_TRIVIA,
                onClick = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    onSelectTab(WisdomTab.WEEK_TRIVIA)
                },
                label = { Text(strings.tabTrivia) },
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
                    mantraPlayer = mantraPlayer,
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
            onStopOtherAudio = {
                mantraPlayer.stop()
                soundEngine.stopAmbient()
            },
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
    onStopOtherAudio: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val names = LocalParentNames.current
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureTtsLanguage(engine, appLanguage)
                engine?.setSpeechRate(0.82f)
                engine?.setPitch(0.95f)
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        mainHandler.post { isSpeaking = true }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post { isSpeaking = false }
                    }

                    override fun onError(utteranceId: String?) {
                        mainHandler.post { isSpeaking = false }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        mainHandler.post { isSpeaking = false }
                    }
                })
                ttsReady = true
            }
        }
        engine
    }

    LaunchedEffect(appLanguage, ttsReady) {
        if (ttsReady) {
            configureTtsLanguage(tts, appLanguage)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isSpeaking = false
            mainHandler.removeCallbacksAndMessages(null)
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    Dialog(
        onDismissRequest = {
            isSpeaking = false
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
                                onStopOtherAudio()
                                val fullScript = buildString {
                                    append(story.title).append(". ")
                                    story.paragraphs.forEach { append(it).append(" ") }
                                    append(story.reflectionForBaby.withParentNames(names))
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
                        Text(if (isSpeaking) strings.stopCalmVoice else strings.listenEyesClosed)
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
                                text = story.reflectionForBaby.withParentNames(LocalParentNames.current),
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
                    Text(strings.markStoryComplete)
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
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val currentTrimester = journey.trimester()
    val todayKey = remember { todayDateKey() }
    val daySeed = remember { currentUtcEpochDay() }
    val triviaPrefs = remember(context) {
        context.getSharedPreferences("garbha_daily_trivia", Context.MODE_PRIVATE)
    }

    var selectedTrimesterFilter by remember { mutableIntStateOf(0) } // 0 = All
    var setOffset by remember(selectedTrimesterFilter) { mutableIntStateOf(0) }

    val dailyQuestions = remember(selectedTrimesterFilter, daySeed, setOffset) {
        GarbhaContentCatalog.dailyTriviaSet(
            trimesterFilter = selectedTrimesterFilter,
            daySeed = daySeed,
            setOffset = setOffset,
            setSize = 5
        )
    }
    val poolSize = remember(selectedTrimesterFilter) {
        GarbhaContentCatalog.triviaPoolSize(selectedTrimesterFilter)
    }

    val completionKey = "done_${todayKey}_f${selectedTrimesterFilter}_s${setOffset}"
    val scoreKey = "score_${todayKey}_f${selectedTrimesterFilter}_s${setOffset}"

    var questionIndex by remember(selectedTrimesterFilter, setOffset) { mutableIntStateOf(0) }
    var chosenOption by remember(selectedTrimesterFilter, setOffset, questionIndex) { mutableIntStateOf(-1) }
    var isCompleted by remember(selectedTrimesterFilter, setOffset) {
        mutableStateOf(triviaPrefs.getBoolean(completionKey, false))
    }
    var sessionCorrect by remember(selectedTrimesterFilter, setOffset) {
        mutableIntStateOf(triviaPrefs.getInt(scoreKey, 0))
    }
    var sessionResults by remember(selectedTrimesterFilter, setOffset) {
        mutableStateOf<List<Pair<PregnancyTriviaQuestion, Boolean>>>(emptyList())
    }

    fun finishCurrentSet() {
        triviaPrefs.edit()
            .putBoolean(completionKey, true)
            .putInt(scoreKey, sessionCorrect)
            .apply()
        isCompleted = true
        haptics.lotusShimmer(profile.warmHapticsEnabled)
        soundEngine.playRagaNote(6, profile.calmSoundEnabled)
    }

    fun retryCurrentSet() {
        triviaPrefs.edit()
            .remove(completionKey)
            .remove(scoreKey)
            .apply()
        questionIndex = 0
        chosenOption = -1
        sessionCorrect = 0
        sessionResults = emptyList()
        isCompleted = false
    }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.dailyPregnancyTrivia, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (setOffset == 0) {
                            "Today's 5-question set • $poolSize essential topics"
                        } else {
                            "Bonus Set #${setOffset + 1} • Trimester $currentTrimester"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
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
            listOf(0 to ext.all, 1 to "Tri 1", 2 to "Tri 2", 3 to "Tri 3").forEach { (tri, label) ->
                FilterChip(
                    selected = selectedTrimesterFilter == tri,
                    onClick = {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        selectedTrimesterFilter = tri
                    },
                    label = { Text(label) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trivia_filter_$tri")
                )
            }
        }

        if (isCompleted) {
            TriviaCompletionCard(
                isDailySet = setOffset == 0,
                bonusNumber = setOffset + 1,
                correctCount = sessionCorrect.coerceIn(0, dailyQuestions.size),
                totalCount = dailyQuestions.size,
                totalPoints = journey.triviaScore,
                results = sessionResults,
                onRetry = {
                    haptics.softBlossomTap(profile.warmHapticsEnabled)
                    retryCurrentSet()
                },
                onNextBonusSet = {
                    haptics.lotusShimmer(profile.warmHapticsEnabled)
                    setOffset += 1
                },
                onBackToDailySet = if (setOffset > 0) {
                    {
                        haptics.softBlossomTap(profile.warmHapticsEnabled)
                        setOffset = 0
                    }
                } else null
            )
        } else {
            val safeIndex = questionIndex.coerceIn(0, dailyQuestions.lastIndex)
            val question = dailyQuestions[safeIndex]
            val isLastQuestion = safeIndex == dailyQuestions.lastIndex
            val progress = (safeIndex + if (chosenOption != -1) 1 else 0).toFloat() / dailyQuestions.size.toFloat()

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
                    // Progress Bar & Header
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = question.topic,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Tri ${question.trimester} • ${question.weekRange}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${ext.questionPrefix} ${safeIndex + 1} / ${dailyQuestions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    Text(
                        text = question.question.withParentNames(LocalParentNames.current),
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
                                    val correct = idx == question.correctIndex
                                    sessionResults = sessionResults + (question to correct)
                                    if (correct) {
                                        sessionCorrect += 1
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
                                    text = if (chosenOption == question.correctIndex) {
                                        "Wonderful! +10 Shared Points"
                                    } else {
                                        "Good to Know for Maa & Paa".withParentNames(LocalParentNames.current)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = question.explanation.withParentNames(LocalParentNames.current),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }

                        Button(
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                if (isLastQuestion) {
                                    finishCurrentSet()
                                } else {
                                    questionIndex = safeIndex + 1
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("next_trivia_button")
                        ) {
                            Text(
                                text = if (isLastQuestion) {
                                    if (setOffset == 0) strings.finishTodaysTrivia else "Finish Bonus Set"
                                } else {
                                    "${strings.nextQuestion} (${safeIndex + 2}/${dailyQuestions.size})"
                                }
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                haptics.softBlossomTap(profile.warmHapticsEnabled)
                                sessionResults = sessionResults + (question to false)
                                if (isLastQuestion) {
                                    finishCurrentSet()
                                } else {
                                    questionIndex = safeIndex + 1
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("skip_trivia_button")
                        ) {
                            Text(if (isLastQuestion) "Skip & Finish Set" else strings.skipQuestion)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TriviaCompletionCard(
    isDailySet: Boolean,
    bonusNumber: Int,
    correctCount: Int,
    totalCount: Int,
    totalPoints: Long,
    results: List<Pair<PregnancyTriviaQuestion, Boolean>>,
    onRetry: () -> Unit,
    onNextBonusSet: () -> Unit,
    onBackToDailySet: (() -> Unit)?
) {
    val strings = LocalAppStrings.current
    val ext = LocalExtendedStrings.current
    val praiseMessage = when {
        correctCount == totalCount -> "Radiant wisdom! You answered every single question right — Maa and Paa are so well prepared.".withParentNames(LocalParentNames.current)
        correctCount >= (totalCount - 1) -> "Wonderful job today! You've mastered almost every essential takeaway in this set."
        correctCount >= (totalCount / 2) -> "Great progress! Every daily question builds calm confidence for your journey."
        else -> "Every question is a valuable lesson learned. Tap Retry anytime to lock in these key tips!"
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trivia_completion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Trivia completed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isDailySet) strings.completedForToday else "Bonus Set #$bonusNumber Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$correctCount / $totalCount ${ext.correctLabel} • ${ext.scorePrefix} +${correctCount * 10}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = praiseMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDailySet) "A fresh 5-question set unlocks tomorrow" else "Total couple score",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$totalPoints pts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Recap of this round's questions if answered in this session
            if (results.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Today's Key Takeaways",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    results.forEach { (q, wasCorrect) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (wasCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                contentDescription = if (wasCorrect) "Correct" else "Review",
                                tint = if (wasCorrect) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${q.topic}: ${q.options[q.correctIndex]}".withParentNames(LocalParentNames.current),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = q.explanation.withParentNames(LocalParentNames.current),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("trivia_retry_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDailySet) strings.retryTodaysSet else "Retry This Set")
                }

                FilledTonalButton(
                    onClick = onNextBonusSet,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("trivia_next_set_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.practiceMoreQuestions)
                }

                if (onBackToDailySet != null) {
                    TextButton(
                        onClick = onBackToDailySet,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Return to Today's Daily Set")
                    }
                }
            }
        }
    }
}
