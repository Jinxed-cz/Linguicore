package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.LessonCheckpoint
import com.example.core.SoundAndSpeechManager
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarQuestion
import com.example.data.model.GrammarTopic
import com.example.data.model.LearningMode
import com.example.data.model.LessonUnit
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorAgeGroup
import com.example.data.model.VocabItem
import com.example.data.seed.CurriculumPart2
import com.example.ui.DashboardUiModel
import com.example.ui.UiState
import com.example.ui.components.AdaptiveExplanationDialog
import com.example.ui.components.CustomImportDialog
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.components.VocabCardArtwork
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import java.text.Normalizer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private data class PronunciationEvalResult(
    val scorePercent: Int,
    val isMatch: Boolean,
    val spokenDisplay: String
)

private fun normalizePhrase(input: String, stripAccents: Boolean): String {
    var s = input.lowercase().trim()
    if (stripAccents) {
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    }
    return s.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun levenshteinDistance(a: String, b: String): Int {
    if (a == b) return 0
    if (a.isEmpty()) return b.length
    if (b.isEmpty()) return a.length
    var prev = IntArray(b.length + 1) { it }
    var curr = IntArray(b.length + 1)
    for (i in 1..a.length) {
        curr[0] = i
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
        }
        val tmp = prev
        prev = curr
        curr = tmp
    }
    return prev[b.length]
}

private fun evaluatePronunciationScore(expectedRaw: String, spokenRaw: String): PronunciationEvalResult {
    val spokenNorm = normalizePhrase(spokenRaw, stripAccents = true)
    if (spokenNorm.isBlank()) {
        return PronunciationEvalResult(0, false, spokenRaw)
    }

    val expectedFull = normalizePhrase(expectedRaw, stripAccents = true)
    val candidates = mutableListOf(expectedFull)
    val strippedMarker = expectedFull.replace(Regex("^(to|der|die|das|el|la|le|l)\\s+"), "")
    if (strippedMarker.isNotBlank() && strippedMarker != expectedFull) {
        candidates.add(strippedMarker)
    }

    val bestPercent = candidates.maxOf { candidate ->
        if (spokenNorm == candidate) {
            100
        } else {
            val dist = levenshteinDistance(candidate, spokenNorm)
            val maxLen = max(candidate.length, spokenNorm.length).coerceAtLeast(1)
            val charSim = ((1.0 - dist.toDouble() / maxLen) * 100.0).roundToInt().coerceIn(0, 100)

            val expTokens = candidate.split(" ").filter { it.isNotBlank() }.toSet()
            val spkTokens = spokenNorm.split(" ").filter { it.isNotBlank() }.toSet()
            val tokenOverlap = if (expTokens.isEmpty()) 0.0 else {
                expTokens.intersect(spkTokens).size.toDouble() / max(expTokens.size, spkTokens.size)
            }
            val tokenPct = (tokenOverlap * 100.0).roundToInt()
            ((charSim * 0.7) + (tokenPct * 0.3)).roundToInt().coerceIn(0, 100)
        }
    }

    return PronunciationEvalResult(
        scorePercent = bestPercent,
        isMatch = bestPercent >= 85,
        spokenDisplay = spokenRaw.trim()
    )
}

@Composable
fun PracticeScreen(
    model: DashboardUiModel,
    selectedMode: LearningMode,
    onModeChange: (LearningMode) -> Unit,
    initialUnitId: String? = null,
    savedCheckpoint: LessonCheckpoint? = null,
    onConsumeInitialUnitId: () -> Unit = {},
    onSaveCheckpoint: (unitId: String, stageName: String, wordIndex: Int, sentenceIndex: Int) -> Unit = { _, _, _, _ -> },
    teachingStyle: TeachingStyle = TeachingStyle.STRUCTURAL,
    onSelectTeachingStyle: (TeachingStyle) -> Unit = {},
    hasApiKey: Boolean = true,
    adaptiveExplainState: UiState<String>? = null,
    onRequestAiExplain: (CefrLevel, String, String, TeachingStyle) -> Unit = { _, _, _, _ -> },
    onClearAiExplain: () -> Unit = {},
    onRecordLessonOutcome: (LessonUnit, Int, Boolean) -> Unit = { _, _, _ -> },
    speechManager: SoundAndSpeechManager,
    onReviewCard: (VocabItem, Int) -> Unit,
    onSubmitPractice: (GrammarTopic?, Long, Long, Boolean, Boolean) -> Unit,
    onImportCustomList: (String) -> Unit
) {
    val context = LocalContext.current
    var showImportDialog by remember { mutableStateOf(false) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                onImportCustomList(content)
            }
        }
    }

    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val gender = env.defaultGender
    val age = TutorAgeGroup.YOUNG
    val currentLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${model.activeLanguage.flag} Výuka (${currentLevel.code})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = selectedMode.shortHelpCs,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = { showImportDialog = true },
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("import_list_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import", style = MaterialTheme.typography.labelMedium)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LearningMode.entries) { mode ->
                FilterChip(
                    selected = mode == selectedMode,
                    onClick = { onModeChange(mode) },
                    shape = CircleShape,
                    label = { Text(mode.czechTitle) }
                )
            }
        }

        // Fit-to-screen active learning module container (no page scrolling)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            val tinyHeight = maxHeight < 420.dp
            val containerMod = if (tinyHeight) {
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxSize()
            }
            Box(modifier = containerMod) {
                when (selectedMode) {
                    LearningMode.GUIDED -> GuidedLessonPane(
                        deck = model.vocabDeck,
                        currentLevel = currentLevel,
                        initialUnitId = initialUnitId,
                        savedCheckpoint = savedCheckpoint,
                        onConsumeInitialUnitId = onConsumeInitialUnitId,
                        onSaveCheckpoint = onSaveCheckpoint,
                        unitMastery = model.unitMastery,
                        teachingStyle = teachingStyle,
                        onSelectTeachingStyle = onSelectTeachingStyle,
                        hasApiKey = hasApiKey,
                        adaptiveExplainState = adaptiveExplainState,
                        onRequestAiExplain = onRequestAiExplain,
                        onClearAiExplain = onClearAiExplain,
                        onRecordLessonOutcome = onRecordLessonOutcome,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow, env)
                        },
                        onWordMastered = onReviewCard,
                        onSentenceBuilt = { ok ->
                            onSubmitPractice(GrammarTopic.TENSES, 2L, 0L, ok, true)
                        }
                    )
                    LearningMode.FLASHCARDS -> FlashcardsPane(
                        deck = model.vocabDeck,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow, env)
                        },
                        onRate = onReviewCard
                    )
                    LearningMode.QUIZ -> QuizPane(
                        deck = model.vocabDeck,
                        onAnswer = { _, correct ->
                            onSubmitPractice(null, 0L, 0L, correct, true)
                        }
                    )
                    LearningMode.LISTENING -> ListeningPane(
                        deck = model.vocabDeck,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow, env)
                        },
                        onAnswer = { _, correct ->
                            onSubmitPractice(null, if (correct) 6L else -1L, 0L, correct, false)
                        }
                    )
                    LearningMode.GRAMMAR -> GrammarPane(
                        languageCode = model.activeLanguage.code,
                        initialLevel = currentLevel,
                        teachingStyle = teachingStyle,
                        onSelectTeachingStyle = onSelectTeachingStyle,
                        hasApiKey = hasApiKey,
                        adaptiveExplainState = adaptiveExplainState,
                        onRequestAiExplain = onRequestAiExplain,
                        onClearAiExplain = onClearAiExplain,
                        onAnswer = { topic, correct ->
                            onSubmitPractice(topic, 0L, 0L, correct, false)
                        }
                    )
                    LearningMode.PRONUNCIATION -> PronunciationPane(
                        deck = model.vocabDeck,
                        language = model.activeLanguage,
                        speechManager = speechManager,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow, env)
                        },
                        onScore = { correct ->
                            onSubmitPractice(null, 0L, if (correct) 7L else 1L, correct, false)
                        }
                    )
                    LearningMode.DIALOGUE -> DialoguePane(
                        languageCode = model.activeLanguage.code,
                        onSpeak = { txt ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, false, env)
                        },
                        onComplete = { correct ->
                            onSubmitPractice(GrammarTopic.PHRASALS, 5L, 0L, correct, false)
                        }
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        CustomImportDialog(
            language = model.activeLanguage,
            onImportText = onImportCustomList,
            onPickFile = {
                showImportDialog = false
                openDocLauncher.launch(arrayOf("text/plain", "text/csv", "text/*"))
            },
            onDismiss = { showImportDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun FlashcardsPane(
    deck: List<VocabItem>,
    onSpeak: (String, Boolean) -> Unit,
    onRate: (VocabItem, Int) -> Unit
) {
    if (deck.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Žádná slovíčka k zobrazení.")
        }
        return
    }
    var shuffleRound by remember(deck.first().languageCode) { mutableIntStateOf(0) }
    val shuffledDeck = remember(deck.first().languageCode, deck.size, shuffleRound) { deck.shuffled() }
    var index by remember(deck.first().languageCode, shuffleRound) { mutableIntStateOf(0) }
    var flipped by remember(index, deck.first().languageCode, shuffleRound) { mutableStateOf(false) }
    var showFormsSheet by remember(index, deck.first().languageCode, shuffleRound) { mutableStateOf(false) }

    val card = shuffledDeck[index % shuffledDeck.size]
    val cardScale by animateFloatAsState(
        targetValue = if (flipped) 1.01f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "flashcard_pop"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = SoftOrganicShape,
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                }
                .clickable { flipped = !flipped }
                .testTag("flashcard_surface")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (card.colloquial) AmberGold.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = if (card.colloquial) "Hovorová fráze" else "${card.level.code} • ${card.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (card.colloquial) AmberGold else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(onClick = { shuffleRound++ }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Zamíchat")
                    }
                }

                VocabCardArtwork(item = card, height = 98.dp)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = card.foreignText,
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                    if (card.phonetic.isNotBlank()) {
                        Text(
                            text = card.phonetic,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = flipped) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                )
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "ČESKÝ VÝZNAM",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = card.czech,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            if (card.exampleForeign.isNotBlank()) {
                                Text(
                                    text = "${card.exampleForeign} — ${card.exampleCs}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (card.grammarForms.isNotEmpty()) {
                                TextButton(onClick = { showFormsSheet = true }) {
                                    Text("Zobrazit časování / tvary")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Filled.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    if (!flipped) {
                        Text(
                            text = "Klepnutím otočíš kartičku",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { onSpeak(card.foreignText, false) }, shape = CircleShape) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Přehrát výslovnost", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Poslech")
                    }
                    OutlinedButton(onClick = { onSpeak(card.foreignText, true) }, shape = CircleShape) {
                        Icon(Icons.Filled.SlowMotionVideo, contentDescription = "Pomalu", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pomalu")
                    }
                }
            }
        }

        if (flipped) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Znovu" to 1,
                    "Těžké" to 2,
                    "Dobré" to 4,
                    "Snadné" to 5
                ).forEach { (label, quality) ->
                    Button(
                        onClick = {
                            onRate(card, quality)
                            flipped = false
                            if (index + 1 >= shuffledDeck.size) shuffleRound++ else index++
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showFormsSheet) {
        ModalBottomSheet(onDismissRequest = { showFormsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${card.foreignText} (${card.czech})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (card.literalMeaningNote.isNotBlank()) {
                    Text(card.literalMeaningNote, style = MaterialTheme.typography.bodyMedium, color = AmberGold)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    card.grammarForms.forEach { form ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier.clickable { onSpeak(form, false) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(form, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun QuizPane(
    deck: List<VocabItem>,
    onAnswer: (VocabItem, Boolean) -> Unit
) {
    if (deck.size < 3) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pro kvíz potřebuješ alespoň 3 slovíčka.")
        }
        return
    }
    var shuffleRound by remember(deck.first().languageCode) { mutableIntStateOf(0) }
    val shuffledDeck = remember(deck.first().languageCode, deck.size, shuffleRound) { deck.shuffled() }
    var qIdx by remember(deck.first().languageCode, shuffleRound) { mutableIntStateOf(0) }
    val card = shuffledDeck[qIdx % shuffledDeck.size]
    val options = remember(card.id, shuffleRound) {
        val distractors = deck.filter { it.id != card.id }.shuffled().take(2).map { it.czech }
        (distractors + card.czech).shuffled()
    }
    var feedback by remember(card.id, shuffleRound) { mutableStateOf<String?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = PebbleCardShape,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            VocabCardArtwork(item = card, height = 96.dp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Přelož výraz (${card.level.code}):", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(card.foreignText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { opt ->
                    OutlinedButton(
                        onClick = {
                            val ok = opt == card.czech
                            feedback = if (ok) "Správně! (+20 XP)" else "Správný překlad je: ${card.czech}"
                            onAnswer(card, ok)
                        },
                        enabled = feedback == null,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(opt, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (feedback != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = feedback.orEmpty(),
                        color = if (feedback!!.startsWith("Správně")) EmeraldSuccess else CoralError,
                        fontWeight = FontWeight.SemiBold
                    )
                    Button(
                        onClick = {
                            if (qIdx + 1 >= shuffledDeck.size) shuffleRound++ else qIdx++
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Další otázka")
                    }
                }
            } else {
                Text(
                    text = "Vyber správný český význam.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun ListeningPane(
    deck: List<VocabItem>,
    onSpeak: (String, Boolean) -> Unit,
    onAnswer: (VocabItem, Boolean) -> Unit
) {
    if (deck.size < 3) return
    var shuffleRound by remember(deck.first().languageCode) { mutableIntStateOf(0) }
    val shuffledDeck = remember(deck.first().languageCode, deck.size, shuffleRound) { deck.shuffled() }
    var idx by remember(deck.first().languageCode, shuffleRound) { mutableIntStateOf(0) }
    val card = shuffledDeck[idx % shuffledDeck.size]
    val options = remember(card.id, shuffleRound) {
        (deck.filter { it.id != card.id }.shuffled().take(2).map { it.czech } + card.czech).shuffled()
    }
    var answered by remember(card.id, shuffleRound) { mutableStateOf<Boolean?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VocabCardArtwork(item = card, height = 92.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Poslech s porozuměním", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onSpeak(card.foreignText, false) }, shape = CircleShape) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Přehrát")
                    }
                    OutlinedButton(onClick = { onSpeak(card.foreignText, true) }, shape = CircleShape) {
                        Text("Pomalu")
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { opt ->
                    OutlinedButton(
                        onClick = {
                            val ok = opt == card.czech
                            answered = ok
                            onAnswer(card, ok)
                        },
                        enabled = answered == null,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(opt)
                    }
                }
            }
            if (answered != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Originál: ${card.foreignText} = ${card.czech}",
                        color = if (answered == true) EmeraldSuccess else CoralError,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            if (idx + 1 >= shuffledDeck.size) shuffleRound++ else idx++
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Další poslech")
                    }
                }
            } else {
                Text(
                    text = "Poslechni si slovo a zvol správný význam.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GrammarPane(
    languageCode: String,
    initialLevel: CefrLevel,
    teachingStyle: TeachingStyle,
    onSelectTeachingStyle: (TeachingStyle) -> Unit,
    hasApiKey: Boolean,
    adaptiveExplainState: UiState<String>?,
    onRequestAiExplain: (CefrLevel, String, String, TeachingStyle) -> Unit,
    onClearAiExplain: () -> Unit,
    onAnswer: (GrammarTopic, Boolean) -> Unit
) {
    var selectedLevel by remember(languageCode) { mutableStateOf(initialLevel) }
    var shuffleRound by remember(languageCode, selectedLevel.code) { mutableIntStateOf(0) }
    var reviewMissedOnly by remember(languageCode, selectedLevel.code) { mutableStateOf(false) }
    val missedQuestions = remember(languageCode, selectedLevel.code) { mutableStateListOf<GrammarQuestion>() }

    val baseQuestions = remember(languageCode, selectedLevel.code, shuffleRound) {
        CurriculumPart2.questionsForLanguageAndLevel(languageCode, selectedLevel).shuffled()
    }
    val activeList = if (reviewMissedOnly && missedQuestions.isNotEmpty()) {
        missedQuestions.toList()
    } else {
        baseQuestions
    }
    var idx by remember(languageCode, selectedLevel.code, shuffleRound, reviewMissedOnly) { mutableIntStateOf(0) }
    val q = activeList[idx % activeList.size]
    var chosen by remember(q.id, shuffleRound, reviewMissedOnly) { mutableStateOf<Int?>(null) }
    var showExplainDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(CefrLevel.entries) { lvl ->
                FilterChip(
                    selected = lvl == selectedLevel,
                    onClick = {
                        selectedLevel = lvl
                        reviewMissedOnly = false
                        idx = 0
                    },
                    shape = CircleShape,
                    label = { Text(lvl.code) }
                )
            }
        }

        if (missedQuestions.isNotEmpty()) {
            OutlinedButton(
                onClick = {
                    reviewMissedOnly = !reviewMissedOnly
                    idx = 0
                },
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (reviewMissedOnly) "Zpět na všechny otázky"
                    else "Procvičit chyby znovu (${missedQuestions.size})",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = PebbleCardShape,
            tonalElevation = 3.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${q.topic.czechTitle} • CEFR ${q.level.code}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(q.promptCs, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(q.sentenceWithBlank, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    q.options.forEachIndexed { i, opt ->
                        OutlinedButton(
                            onClick = {
                                chosen = i
                                val ok = i == q.correctIndex
                                if (ok) {
                                    missedQuestions.removeAll { it.id == q.id }
                                    if (missedQuestions.isEmpty() && reviewMissedOnly) {
                                        reviewMissedOnly = false
                                    }
                                } else if (missedQuestions.none { it.id == q.id }) {
                                    missedQuestions.add(q)
                                }
                                onAnswer(q.topic, ok)
                            },
                            enabled = chosen == null,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(opt)
                        }
                    }
                }

                if (chosen != null) {
                    val ok = chosen == q.correctIndex
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = if (ok) EmeraldSuccess.copy(alpha = 0.14f) else AmberGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (ok) "Skvěle! ${q.explanationCs}" else "Vysvětlení: ${q.explanationCs}",
                                    color = if (ok) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                TextButton(
                                    enabled = hasApiKey,
                                    onClick = {
                                        showExplainDialog = true
                                        onRequestAiExplain(
                                            q.level,
                                            q.topic.czechTitle,
                                            "Věta: ${q.sentenceWithBlank}. Správná odpověď: ${q.options[q.correctIndex]}. Standardní vysvětlení: ${q.explanationCs}",
                                            teachingStyle
                                        )
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasApiKey) Icons.Filled.Psychology else Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (hasApiKey) "Vysvětlit jinak (AI)" else "AI výklad (vyžaduje API klíč v menu)",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                if (idx + 1 >= activeList.size) shuffleRound++ else idx++
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Další cvičení")
                        }
                    }
                } else {
                    Text(
                        text = "Po zodpovězení se zobrazí detailní vysvětlení pravidla.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }

    if (showExplainDialog) {
        AdaptiveExplanationDialog(
            conceptTitle = "${q.topic.czechTitle} (${q.level.code})",
            teachingStyle = teachingStyle,
            explainState = adaptiveExplainState,
            onSelectStyleAndRetry = { newStyle ->
                onSelectTeachingStyle(newStyle)
                onRequestAiExplain(
                    q.level,
                    q.topic.czechTitle,
                    "Věta: ${q.sentenceWithBlank}. Správná odpověď: ${q.options[q.correctIndex]}. Standardní vysvětlení: ${q.explanationCs}",
                    newStyle
                )
            },
            onDismiss = {
                showExplainDialog = false
                onClearAiExplain()
            }
        )
    }
}

@Composable
private fun PronunciationPane(
    deck: List<VocabItem>,
    language: TargetLanguage,
    speechManager: SoundAndSpeechManager,
    onSpeak: (String, Boolean) -> Unit,
    onScore: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val isListening by speechManager.isListening.collectAsStateWithLifecycle()
    val speechErr by speechManager.speechError.collectAsStateWithLifecycle()
    val needsSystemDialog by speechManager.needsSystemSpeechDialog.collectAsStateWithLifecycle()

    if (deck.isEmpty()) return
    var shuffleRound by remember(language.code) { mutableIntStateOf(0) }
    val shuffledDeck = remember(language.code, deck.size, shuffleRound) { deck.shuffled() }
    var idx by remember(language.code, shuffleRound) { mutableIntStateOf(0) }
    val card = shuffledDeck[idx % shuffledDeck.size]
    var manualSpeechInput by remember(card.id, idx) { mutableStateOf("") }
    var evalResult by remember(card.id, idx, shuffleRound) { mutableStateOf<PronunciationEvalResult?>(null) }

    fun evaluateSpokenText(spoken: String) {
        val result = evaluatePronunciationScore(card.foreignText, spoken)
        evalResult = result
        onScore(result.isMatch)
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val best = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (best.isNotBlank()) {
                speechManager.submitExternalSpeechResult(best)
                evaluateSpokenText(best)
            } else {
                speechManager.reportExternalSpeechError("Nebyl zachycen žádný hlas. Zkus to prosím znovu.")
            }
        }
    }

    LaunchedEffect(needsSystemDialog) {
        if (needsSystemDialog) {
            speechManager.consumeSystemSpeechDialogFlag()
            try {
                systemSpeechLauncher.launch(speechManager.buildRecognizerIntent(language))
            } catch (_: ActivityNotFoundException) {
                speechManager.reportExternalSpeechError(
                    "Zařízení nemá stažený jazykový balíček (${language.czechName}). Můžeš použít přepis níže."
                )
            }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechManager.startListening(language) { spoken ->
                evaluateSpokenText(spoken)
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            VocabCardArtwork(item = card, height = 88.dp)

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hlasový modul výslovnosti", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(card.foreignText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(card.czech, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSpeak(card.foreignText, false) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Vzor")
                }
                Button(
                    onClick = {
                        if (isListening) {
                            speechManager.stopListening()
                        } else {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                speechManager.startListening(language) { spoken ->
                                    evaluateSpokenText(spoken)
                                }
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("pronunciation_mic_button")
                ) {
                    Icon(if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isListening) "Poslouchám..." else "Vyslovit")
                }
            }

            evalResult?.let { res ->
                val resultColor = when {
                    res.scorePercent >= 85 -> EmeraldSuccess
                    res.scorePercent >= 60 -> AmberGold
                    else -> CoralError
                }
                val resultHeadline = when {
                    res.scorePercent >= 85 -> "Výborná výslovnost! (${res.scorePercent} %)"
                    res.scorePercent >= 60 -> "Blízko (${res.scorePercent} %) — zkus přesněji"
                    else -> "Neshoduje se (${res.scorePercent} %)"
                }
                Surface(
                    color = resultColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, resultColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$resultHeadline • \"${res.spokenDisplay}\"",
                        color = resultColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (!speechErr.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = speechErr.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = manualSpeechInput,
                            onValueChange = { manualSpeechInput = it },
                            placeholder = { Text("Záložní přepis...") },
                            singleLine = true,
                            shape = CircleShape,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = manualSpeechInput.isNotBlank(),
                            onClick = {
                                speechManager.submitExternalSpeechResult(manualSpeechInput)
                                evaluateSpokenText(manualSpeechInput)
                            },
                            shape = CircleShape,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Ověřit")
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(speechManager.buildVoiceInputSettingsIntent())
                                }.onFailure {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.SettingsVoice, contentDescription = "Nastavení hlasu")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        speechManager.clearSpeechError()
                        shuffleRound++
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Zamíchat")
                }
                Button(
                    onClick = {
                        speechManager.clearSpeechError()
                        if (idx + 1 >= shuffledDeck.size) shuffleRound++ else idx++
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                ) {
                    Text("Další slovo")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DialoguePane(
    languageCode: String,
    onSpeak: (String) -> Unit,
    onComplete: (Boolean) -> Unit
) {
    var shuffleRound by remember(languageCode) { mutableIntStateOf(0) }
    val scenes = remember(languageCode, shuffleRound) {
        (CurriculumPart2.dialogueScenes.filter { it.languageCode == languageCode }
            .ifEmpty { CurriculumPart2.dialogueScenes }).shuffled()
    }
    val scene = scenes.first()
    var showCz by remember(scene.id) { mutableStateOf(true) }
    var activeLine by remember(scene.id) { mutableIntStateOf(0) }
    var answered by remember(scene.id) { mutableStateOf<Int?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${scene.titleCs} (${scene.level.code})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = scene.settingCs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { showCz = !showCz },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCz) "Skrýt CZ" else "Zobrazit CZ", style = MaterialTheme.typography.labelSmall)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                scene.lines.forEachIndexed { idx, line ->
                    val isCurrent = idx == activeLine
                    Surface(
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activeLine = idx
                                onSpeak(line.foreignText)
                            }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(line.speaker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Přehrát repliku", modifier = Modifier.size(16.dp))
                            }
                            Text(line.foreignText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (showCz) {
                                Text(line.czechText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(scene.questionCs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                scene.answerOptions.forEachIndexed { i, opt ->
                    OutlinedButton(
                        onClick = {
                            answered = i
                            onComplete(i == scene.correctAnswerIndex)
                        },
                        enabled = answered == null,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(opt, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (answered != null) {
                    val ok = answered == scene.correctAnswerIndex
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (ok) "Přesně tak!" else "Správně: ${scene.answerOptions[scene.correctAnswerIndex]}",
                            color = if (ok) EmeraldSuccess else AmberGold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { shuffleRound++ }) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Jiný dialog")
                        }
                    }
                }
            }
        }
    }
}
