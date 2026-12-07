package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LessonCheckpoint
import com.example.data.local.UnitMasteryEntity
import com.example.data.model.CefrLevel
import com.example.data.model.LessonUnit
import com.example.data.model.TeachingStyle
import com.example.data.model.VocabItem
import com.example.data.seed.CurriculumPart1
import com.example.ui.UiState
import com.example.ui.components.AdaptiveExplanationDialog
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.components.VocabCardArtwork
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess

private enum class GuidedStage {
    INTRO_WORDS,
    MATCHING_PAIRS,
    REFRESH_WORDS,
    BUILD_SENTENCES
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GuidedLessonPane(
    deck: List<VocabItem>,
    currentLevel: CefrLevel = CefrLevel.A1,
    initialUnitId: String? = null,
    savedCheckpoint: LessonCheckpoint? = null,
    onConsumeInitialUnitId: () -> Unit = {},
    onSaveCheckpoint: (unitId: String, stageName: String, wordIndex: Int, sentenceIndex: Int) -> Unit = { _, _, _, _ -> },
    unitMastery: List<UnitMasteryEntity> = emptyList(),
    teachingStyle: TeachingStyle = TeachingStyle.STRUCTURAL,
    onSelectTeachingStyle: (TeachingStyle) -> Unit = {},
    hasApiKey: Boolean = true,
    adaptiveExplainState: UiState<String>? = null,
    onRequestAiExplain: (CefrLevel, String, String, TeachingStyle) -> Unit = { _, _, _, _ -> },
    onClearAiExplain: () -> Unit = {},
    onRecordLessonOutcome: (LessonUnit, Int, Boolean) -> Unit = { _, _, _ -> },
    onSpeak: (String, Boolean) -> Unit,
    onWordMastered: (VocabItem, Int) -> Unit,
    onSentenceBuilt: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val languageCode = deck.firstOrNull()?.languageCode ?: "EN"
    val units = remember(languageCode) {
        CurriculumPart1.lessonUnitsForLanguage(languageCode)
    }
    val masteryByUnit = remember(unitMastery) { unitMastery.associateBy { it.unitId } }

    // Sequential unit selection — prefers explicit deep link or saved checkpoint
    val recommendedIdx = remember(units, masteryByUnit, currentLevel.code, initialUnitId, savedCheckpoint?.unitId) {
        val explicitIdx = initialUnitId?.let { id -> units.indexOfFirst { it.id == id } } ?: -1
        val checkpointIdx = savedCheckpoint?.unitId?.let { id -> units.indexOfFirst { it.id == id } } ?: -1
        if (explicitIdx >= 0) {
            explicitIdx
        } else if (checkpointIdx >= 0) {
            checkpointIdx
        } else {
            val weakIdx = units.indexOfFirst { (masteryByUnit[it.id]?.mistakeCount ?: 0) > 0 }
            val nextAtLevelIdx = units.indexOfFirst {
                it.level.ordinal >= currentLevel.ordinal && (masteryByUnit[it.id]?.completedCount ?: 0) == 0
            }
            val firstUncompletedIdx = units.indexOfFirst { (masteryByUnit[it.id]?.completedCount ?: 0) == 0 }
            when {
                weakIdx >= 0 -> weakIdx
                nextAtLevelIdx >= 0 -> nextAtLevelIdx
                firstUncompletedIdx >= 0 -> firstUncompletedIdx
                else -> 0
            }
        }
    }

    var selectedUnitIdx by remember(languageCode) {
        mutableIntStateOf(recommendedIdx.coerceIn(0, (units.size - 1).coerceAtLeast(0)))
    }
    var pendingFreshStartUnitId by remember(languageCode) { mutableStateOf<String?>(null) }

    LaunchedEffect(initialUnitId, units) {
        if (!initialUnitId.isNullOrBlank()) {
            val found = units.indexOfFirst { it.id == initialUnitId }
            if (found >= 0) {
                if (savedCheckpoint?.unitId != initialUnitId) {
                    pendingFreshStartUnitId = initialUnitId
                }
                selectedUnitIdx = found
            }
            onConsumeInitialUnitId()
        }
    }

    val unit = units[selectedUnitIdx.coerceIn(0, (units.size - 1).coerceAtLeast(0))]
    val unitWords = remember(unit.id, deck) {
        val byId = deck.associateBy { it.id }
        unit.vocabIds.mapNotNull { byId[it] }.ifEmpty { deck.take(5) }
    }
    val refreshWords = remember(unit.id, units, deck) {
        if (unit.lessonNumber < 2) emptyList()
        else {
            val priorIds = units
                .filter { it.lessonNumber < unit.lessonNumber }
                .flatMap { it.vocabIds }
                .toSet()
            val currentIds = unitWords.map { it.id }.toSet()
            deck.filter { item ->
                item.id !in currentIds && (item.id in priorIds || item.lessonOrder < unit.lessonNumber)
            }.sortedWith(
                compareByDescending<VocabItem> { it.wrongCount }
                    .thenBy { it.nextReviewMillis }
                    .thenBy { it.repetitions }
                    .thenBy { it.lessonOrder }
            ).take(3)
        }
    }

    val restoreFromCheckpoint = savedCheckpoint != null &&
        savedCheckpoint.unitId == unit.id &&
        pendingFreshStartUnitId != unit.id

    var wordIndex by remember(unit.id) {
        val initial = if (restoreFromCheckpoint) {
            savedCheckpoint!!.wordIndex.coerceIn(0, (unitWords.size - 1).coerceAtLeast(0))
        } else 0
        mutableIntStateOf(initial)
    }
    var stage by remember(unit.id) {
        val initial = if (restoreFromCheckpoint) {
            val parsed = GuidedStage.entries.firstOrNull { it.name == savedCheckpoint!!.stageName } ?: GuidedStage.INTRO_WORDS
            if (parsed == GuidedStage.REFRESH_WORDS && refreshWords.isEmpty()) GuidedStage.INTRO_WORDS else parsed
        } else GuidedStage.INTRO_WORDS
        mutableStateOf(initial)
    }
    var refreshIndex by remember(unit.id) {
        val initial = if (restoreFromCheckpoint && stage == GuidedStage.REFRESH_WORDS) {
            savedCheckpoint!!.sentenceIndex.coerceIn(0, (refreshWords.size - 1).coerceAtLeast(0))
        } else 0
        mutableIntStateOf(initial)
    }
    var sentenceIndex by remember(unit.id) {
        val initial = if (restoreFromCheckpoint && stage == GuidedStage.BUILD_SENTENCES) {
            savedCheckpoint!!.sentenceIndex.coerceIn(0, (unit.practiceSentences.size - 1).coerceAtLeast(0))
        } else 0
        mutableIntStateOf(initial)
    }
    var unitFinished by remember(unit.id) { mutableStateOf(false) }
    var showGrammarSheet by remember(unit.id) { mutableStateOf(false) }
    var showFormsSheetForWord by remember(unit.id) { mutableStateOf<VocabItem?>(null) }
    var sessionMistakes by remember(unit.id) { mutableIntStateOf(0) }
    var lastMistakeContext by remember(unit.id) { mutableStateOf("") }
    var showExplainDialog by remember(unit.id) { mutableStateOf(false) }
    var recordedFinish by remember(unit.id) { mutableStateOf(false) }

    // Persist active lesson position continuously so returning to Výuka resumes right here
    LaunchedEffect(unit.id, stage, wordIndex, refreshIndex, sentenceIndex, unitFinished) {
        if (!unitFinished) {
            if (pendingFreshStartUnitId == unit.id) {
                pendingFreshStartUnitId = null
            }
            val subIdx = if (stage == GuidedStage.REFRESH_WORDS) refreshIndex else sentenceIndex
            onSaveCheckpoint(unit.id, stage.name, wordIndex, subIdx)
        }
    }

    LaunchedEffect(unitFinished, unit.id) {
        if (unitFinished && !recordedFinish) {
            recordedFinish = true
            onRecordLessonOutcome(unit, sessionMistakes, true)
            val nextUnit = units.getOrNull(selectedUnitIdx + 1)
            if (nextUnit != null) {
                onSaveCheckpoint(nextUnit.id, GuidedStage.INTRO_WORDS.name, 0, 0)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sequential Lesson Banner + 1-tap Grammar Drawer (no L1/L2/L3 switcher)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = SoftOrganicShape,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.titleCs,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Gramatika: ${unit.grammarRuleTitleCs}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { showGrammarSheet = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("guided_open_grammar_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Výklad", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Compact Adaptive Remediation Pill whenever learner made >=2 mistakes
        AnimatedVisibility(visible = sessionMistakes >= 2 && !unitFinished) {
            Surface(
                color = AmberGold.copy(alpha = 0.14f),
                shape = CircleShape,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Nerozumíš látce? Zkus jiný styl výkladu",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(
                        onClick = {
                            if (hasApiKey) {
                                showExplainDialog = true
                                onRequestAiExplain(
                                    unit.level,
                                    unit.grammarRuleTitleCs,
                                    lastMistakeContext.ifBlank { "Opakované chyby v lekci ${unit.titleCs}" },
                                    TeachingStyle.ANALOGY_CZ
                                )
                            } else {
                                showGrammarSheet = true
                            }
                        }
                    ) {
                        Text(if (hasApiKey) "Vysvětlit jinak" else "Zobrazit výklad")
                    }
                }
            }
        }

        if (unitFinished || unitWords.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = SoftOrganicShape,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.16f),
                            shape = CircleShape,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Text(
                            text = "${unit.titleCs} dokončena!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (unit.wordsOnly) {
                                "Skvělý start! Umíš prvních 5 základních slov i jejich spojovačku. V další lekci z nich začneš tvořit první věty."
                            } else {
                                "Prošel jsi slovíčka, spojovačku i stavbu vět pouze z osvojené slovní zásoby."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    wordIndex = 0
                                    refreshIndex = 0
                                    sentenceIndex = 0
                                    stage = GuidedStage.INTRO_WORDS
                                    unitFinished = false
                                    sessionMistakes = 0
                                    lastMistakeContext = ""
                                    recordedFinish = false
                                },
                                shape = CircleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Zopakovat")
                            }
                            if (selectedUnitIdx + 1 < units.size) {
                                Button(
                                    onClick = {
                                        selectedUnitIdx++
                                        wordIndex = 0
                                        refreshIndex = 0
                                        sentenceIndex = 0
                                        stage = GuidedStage.INTRO_WORDS
                                        unitFinished = false
                                        sessionMistakes = 0
                                        lastMistakeContext = ""
                                        recordedFinish = false
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("guided_next_lesson_button")
                                ) {
                                    Text("Lekce ${selectedUnitIdx + 2}")
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val totalSteps = unitWords.size + 1 + refreshWords.size + if (unit.wordsOnly) 0 else unit.practiceSentences.size
            val completedSteps = when (stage) {
                GuidedStage.INTRO_WORDS -> wordIndex + 1
                GuidedStage.MATCHING_PAIRS -> unitWords.size + 1
                GuidedStage.REFRESH_WORDS -> unitWords.size + 2 + refreshIndex
                GuidedStage.BUILD_SENTENCES -> unitWords.size + 1 + refreshWords.size + 1 + sentenceIndex
            }
            val animatedProgress by animateFloatAsState(
                targetValue = (completedSteps.toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f),
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "guided_progress"
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        when (stage) {
                            GuidedStage.MATCHING_PAIRS -> Icons.Filled.Link
                            GuidedStage.REFRESH_WORDS -> Icons.Filled.Replay
                            else -> Icons.Filled.AutoAwesome
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = when (stage) {
                                GuidedStage.INTRO_WORDS -> "Slovíčko ${wordIndex + 1}/${unitWords.size} • Poslouchej a zapamatuj si"
                                GuidedStage.MATCHING_PAIRS -> "Spojovačka • Přiřaď ${unitWords.size} slovíček k překladu"
                                GuidedStage.REFRESH_WORDS -> "Osvěžení slovíček • ${refreshIndex + 1}/${refreshWords.size} z dřívějších lekcí"
                                GuidedStage.BUILD_SENTENCES -> "Věty ze známých slov • ${sentenceIndex + 1}/${unit.practiceSentences.size}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            strokeCap = StrokeCap.Round,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                    }
                }
            }

            // Fit-to-screen Stage Container (no outer vertical page scroll)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val compactHeight = maxHeight < 420.dp
                val artHeight = if (compactHeight) 80.dp else 108.dp

                AnimatedContent(
                    targetState = Triple(unit.id, stage, Triple(wordIndex, refreshIndex, sentenceIndex)),
                    modifier = Modifier.fillMaxSize(),
                    label = "guided_step"
                ) { (_, currentStage, indices) ->
                    when (currentStage) {
                        GuidedStage.INTRO_WORDS -> {
                            val card = unitWords[indices.first.coerceIn(0, unitWords.lastIndex)]
                            LaunchedEffect(card.id) {
                                onSpeak(card.foreignText, false)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = SoftOrganicShape,
                                tonalElevation = 4.dp,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    VocabCardArtwork(item = card, height = artHeight)

                                    Column(
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = card.foreignText,
                                            style = if (compactHeight) MaterialTheme.typography.headlineSmall
                                            else MaterialTheme.typography.headlineLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        if (card.phonetic.isNotBlank()) {
                                            Text(
                                                text = card.phonetic,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            color = EmeraldSuccess.copy(alpha = 0.14f),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = card.czech,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                                            )
                                        }
                                        if (card.grammarForms.isNotEmpty()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("guided_inline_conjugations")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "Tvary podle osob (klepnutím vyslovíš):",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        card.grammarForms.forEach { form ->
                                                            val spokenForm = form.substringBefore("(").trim().ifBlank { form }
                                                            Surface(
                                                                color = MaterialTheme.colorScheme.surface,
                                                                shape = CircleShape,
                                                                border = BorderStroke(
                                                                    1.dp,
                                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                                                ),
                                                                modifier = Modifier.clickable {
                                                                    onSpeak(spokenForm, false)
                                                                }
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Icon(
                                                                        Icons.AutoMirrored.Filled.VolumeUp,
                                                                        contentDescription = "Vyslovit $spokenForm",
                                                                        tint = MaterialTheme.colorScheme.primary,
                                                                        modifier = Modifier.size(13.dp)
                                                                    )
                                                                    Text(
                                                                        text = form,
                                                                        style = MaterialTheme.typography.labelMedium,
                                                                        fontWeight = FontWeight.Medium
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (card.grammarNoteCs.isNotBlank()) {
                                            Text(
                                                text = card.grammarNoteCs,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onSpeak(card.foreignText, false) },
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(42.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Vyslovit")
                                            }
                                            OutlinedButton(
                                                onClick = { onSpeak(card.foreignText, true) },
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier.height(42.dp)
                                            ) {
                                                Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Pomalu")
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                if (wordIndex + 1 < unitWords.size) {
                                                    wordIndex++
                                                } else {
                                                    stage = GuidedStage.MATCHING_PAIRS
                                                }
                                            },
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("guided_continue_button")
                                        ) {
                                            Text(
                                                if (wordIndex + 1 < unitWords.size) "Další slovíčko"
                                                else "Spustit spojovačku (${unitWords.size} slov)"
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        GuidedStage.MATCHING_PAIRS -> {
                            val leftWords = remember(unit.id) { unitWords.shuffled() }
                            val rightWords = remember(unit.id) { unitWords.shuffled() }
                            var selectedLeftId by remember(unit.id) { mutableStateOf<String?>(null) }
                            val matchedIds = remember(unit.id) { mutableStateListOf<String>() }
                            var mismatchMessage by remember(unit.id) { mutableStateOf<String?>(null) }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = PebbleCardShape,
                                tonalElevation = 4.dp,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Spojovačka slovíček",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = mismatchMessage ?: "Klepni na slovo vlevo a přiřaď český význam vpravo.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (mismatchMessage != null) CoralError else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            leftWords.forEach { item ->
                                                val isMatched = matchedIds.contains(item.id)
                                                val isSelected = selectedLeftId == item.id
                                                Surface(
                                                    color = when {
                                                        isMatched -> EmeraldSuccess.copy(alpha = 0.16f)
                                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                                    },
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = BorderStroke(
                                                        width = if (isSelected) 2.dp else 1.dp,
                                                        color = when {
                                                            isMatched -> EmeraldSuccess
                                                            isSelected -> MaterialTheme.colorScheme.primary
                                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                        }
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxWidth()
                                                        .clickable(enabled = !isMatched) {
                                                            selectedLeftId = item.id
                                                            mismatchMessage = null
                                                            onSpeak(item.foreignText, false)
                                                        }
                                                        .testTag("match_left_${item.id}")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                                        Text(
                                                            text = item.foreignText,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            textAlign = TextAlign.Center,
                                                            color = if (isMatched) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rightWords.forEach { item ->
                                                val isMatched = matchedIds.contains(item.id)
                                                Surface(
                                                    color = if (isMatched) EmeraldSuccess.copy(alpha = 0.16f)
                                                    else MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isMatched) EmeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxWidth()
                                                        .clickable(enabled = !isMatched && selectedLeftId != null) {
                                                            val leftId = selectedLeftId ?: return@clickable
                                                            if (leftId == item.id) {
                                                                matchedIds.add(item.id)
                                                                selectedLeftId = null
                                                                mismatchMessage = null
                                                                onWordMastered(item, 5)
                                                            } else {
                                                                sessionMistakes++
                                                                val wrongItem = unitWords.firstOrNull { it.id == leftId } ?: item
                                                                lastMistakeContext = "Záměna dvojice: '${wrongItem.foreignText}' (${wrongItem.czech}) vs. '${item.czech}'"
                                                                mismatchMessage = "To není správná dvojice, zkus to znovu."
                                                                onWordMastered(wrongItem, 2)
                                                            }
                                                        }
                                                        .testTag("match_right_${item.id}")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                                        Text(
                                                            text = item.czech,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            textAlign = TextAlign.Center,
                                                            color = if (isMatched) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (matchedIds.size == unitWords.size) {
                                        Button(
                                            onClick = {
                                                if (refreshWords.isNotEmpty()) {
                                                    refreshIndex = 0
                                                    stage = GuidedStage.REFRESH_WORDS
                                                } else if (unit.wordsOnly || unit.practiceSentences.isEmpty()) {
                                                    unitFinished = true
                                                } else {
                                                    sentenceIndex = 0
                                                    stage = GuidedStage.BUILD_SENTENCES
                                                }
                                            },
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("matching_continue_button")
                                        ) {
                                            Text(
                                                when {
                                                    refreshWords.isNotEmpty() -> "Osvěžit starší slovíčka (${refreshWords.size})"
                                                    unit.wordsOnly || unit.practiceSentences.isEmpty() -> "Dokončit lekci"
                                                    else -> "Skládat věty ze známých slov"
                                                }
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    } else {
                                        Text(
                                            text = "Spojeno ${matchedIds.size} z ${unitWords.size}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                    }
                                }
                            }
                        }

                        GuidedStage.REFRESH_WORDS -> {
                            val reviewCard = refreshWords[indices.second.coerceIn(0, (refreshWords.size - 1).coerceAtLeast(0))]
                            var answerRevealed by remember(reviewCard.id) { mutableStateOf(false) }

                            LaunchedEffect(reviewCard.id) {
                                onSpeak(reviewCard.foreignText, false)
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = SoftOrganicShape,
                                tonalElevation = 4.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = CircleShape
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Replay,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Osvěžení z dřívější lekce",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }

                                    VocabCardArtwork(item = reviewCard, height = artHeight)

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = reviewCard.foreignText,
                                            style = if (compactHeight) MaterialTheme.typography.headlineSmall
                                            else MaterialTheme.typography.headlineLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        OutlinedButton(
                                            onClick = { onSpeak(reviewCard.foreignText, false) },
                                            shape = CircleShape,
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Vyslovit")
                                        }
                                        if (answerRevealed) {
                                            Surface(
                                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                                shape = CircleShape
                                            ) {
                                                Text(
                                                    text = reviewCard.czech,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = EmeraldSuccess,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                                )
                                            }
                                            if (reviewCard.grammarForms.isNotEmpty()) {
                                                Text(
                                                    text = reviewCard.grammarForms.take(3).joinToString(" • "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "Zkus si vzpomenout na český překlad.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    if (!answerRevealed) {
                                        Button(
                                            onClick = { answerRevealed = true },
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("refresh_reveal_button")
                                        ) {
                                            Text("Zobrazit překlad")
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    onWordMastered(reviewCard, 2)
                                                    if (refreshIndex + 1 < refreshWords.size) {
                                                        refreshIndex++
                                                    } else if (unit.wordsOnly || unit.practiceSentences.isEmpty()) {
                                                        unitFinished = true
                                                    } else {
                                                        sentenceIndex = 0
                                                        stage = GuidedStage.BUILD_SENTENCES
                                                    }
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("refresh_again_button")
                                            ) {
                                                Text("Zopakovat", maxLines = 1)
                                            }
                                            Button(
                                                onClick = {
                                                    onWordMastered(reviewCard, 5)
                                                    if (refreshIndex + 1 < refreshWords.size) {
                                                        refreshIndex++
                                                    } else if (unit.wordsOnly || unit.practiceSentences.isEmpty()) {
                                                        unitFinished = true
                                                    } else {
                                                        sentenceIndex = 0
                                                        stage = GuidedStage.BUILD_SENTENCES
                                                    }
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("refresh_known_button")
                                            ) {
                                                Text("Pamatuju si", maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        GuidedStage.BUILD_SENTENCES -> {
                            val sentences = unit.practiceSentences
                            val sentence = sentences[indices.third.coerceIn(0, (sentences.size - 1).coerceAtLeast(0))]
                            val targetWords = remember(sentence.foreignText) {
                                sentence.foreignText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                            }
                            val shuffledPool = remember(sentence.foreignText) {
                                targetWords.mapIndexed { idx, w -> idx to w }.shuffled()
                            }
                            val selectedTokens = remember(sentence.foreignText) { mutableStateListOf<Pair<Int, String>>() }
                            var checkedResult by remember(sentence.foreignText) { mutableStateOf<Boolean?>(null) }

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = SoftOrganicShape,
                                tonalElevation = 4.dp,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            color = EmeraldSuccess.copy(alpha = 0.14f),
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = "Věty jen ze slov z Lekce 1–${unit.lessonNumber}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "Přelož do ${languageCode}:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = sentence.czechText,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                when (checkedResult) {
                                                    true -> EmeraldSuccess
                                                    false -> AmberGold
                                                    null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                                }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (selectedTokens.isEmpty()) {
                                                Text(
                                                    text = "Klepnutím na slova níže poskládej větu...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(14.dp)
                                                )
                                            } else {
                                                FlowRow(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    selectedTokens.forEach { token ->
                                                        Surface(
                                                            color = MaterialTheme.colorScheme.primaryContainer,
                                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            shape = CircleShape,
                                                            modifier = Modifier.clickable(enabled = checkedResult == null) {
                                                                selectedTokens.remove(token)
                                                            }
                                                        ) {
                                                            Text(
                                                                text = token.second,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.SemiBold,
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            shuffledPool.forEach { token ->
                                                val isUsed = selectedTokens.any { it.first == token.first }
                                                Surface(
                                                    color = if (isUsed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                                    else MaterialTheme.colorScheme.surfaceVariant,
                                                    shape = CircleShape,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isUsed) MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                                    ),
                                                    modifier = Modifier.clickable(enabled = !isUsed && checkedResult == null) {
                                                        selectedTokens.add(token)
                                                    }
                                                ) {
                                                    Text(
                                                        text = token.second,
                                                        color = if (isUsed) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                        else MaterialTheme.colorScheme.onSurface,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (checkedResult == null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            TextButton(
                                                onClick = { selectedTokens.clear() },
                                                enabled = selectedTokens.isNotEmpty()
                                            ) {
                                                Text("Smazat")
                                            }
                                            Button(
                                                enabled = selectedTokens.size == targetWords.size,
                                                onClick = {
                                                    val built = selectedTokens.joinToString(" ") { it.second }
                                                    val expected = targetWords.joinToString(" ")
                                                    val ok = built.equals(expected, ignoreCase = true)
                                                    checkedResult = ok
                                                    if (!ok) {
                                                        sessionMistakes++
                                                        lastMistakeContext = "Chyba ve slovosledu věty: napsal '$built' místo '${sentence.foreignText}' (${sentence.czechText})"
                                                    }
                                                    onSentenceBuilt(ok)
                                                    onSpeak(sentence.foreignText, false)
                                                },
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Text("Zkontrolovat větu")
                                            }
                                        }
                                    } else {
                                        val ok = checkedResult == true
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                color = (if (ok) EmeraldSuccess else AmberGold).copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = if (ok) "Výborně! ${sentence.foreignText}" else "Správně: ${sentence.foreignText}",
                                                        color = if (ok) EmeraldSuccess else AmberGold,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = sentence.grammarTipCs,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onSpeak(sentence.foreignText, false) },
                                                    shape = CircleShape,
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Poslech")
                                                }
                                                Button(
                                                    onClick = {
                                                        if (sentenceIndex + 1 < sentences.size) {
                                                            sentenceIndex++
                                                        } else {
                                                            unitFinished = true
                                                        }
                                                    },
                                                    shape = CircleShape,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                ) {
                                                    Text(if (sentenceIndex + 1 < sentences.size) "Další věta" else "Dokončit lekci")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGrammarSheet) {
        val explanationBody = when (teachingStyle) {
            TeachingStyle.STRUCTURAL -> unit.grammarRuleExplanationCs
            TeachingStyle.ANALOGY_CZ -> unit.altExplanationAnalogyCs.ifBlank {
                "Lidově a intuitivně: ${unit.grammarRuleExplanationCs}"
            }
            TeachingStyle.CONTEXT_DRILL -> unit.altExplanationContextCs.ifBlank {
                unit.practiceSentences.take(2)
                    .joinToString(" • ") { "${it.foreignText} (${it.czechText})" }
                    .ifBlank { unitWords.take(3).joinToString(" • ") { "${it.foreignText} = ${it.czech}" } }
            }
        }
        ModalBottomSheet(onDismissRequest = { showGrammarSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Gramatika (${unit.level.code}): ${unit.grammarRuleTitleCs}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = unit.subtitleCs,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TeachingStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == teachingStyle,
                            onClick = { onSelectTeachingStyle(style) },
                            shape = CircleShape,
                            label = { Text(style.czechTitle) },
                            modifier = Modifier.testTag("style_chip_${style.code.lowercase()}")
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = explanationBody,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Button(
                    enabled = hasApiKey,
                    onClick = {
                        showGrammarSheet = false
                        showExplainDialog = true
                        onRequestAiExplain(
                            unit.level,
                            unit.grammarRuleTitleCs,
                            lastMistakeContext.ifBlank { unit.grammarRuleExplanationCs },
                            teachingStyle
                        )
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("guided_ai_explain_button")
                ) {
                    Icon(
                        imageVector = if (hasApiKey) Icons.Filled.Psychology else Icons.Filled.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (hasApiKey) "Nechápu to — vysvětlit jinak (AI)"
                        else "AI výklad (vyžaduje API klíč v Nastavení)"
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    showFormsSheetForWord?.let { wordCard ->
        ModalBottomSheet(onDismissRequest = { showFormsSheetForWord = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${wordCard.foreignText} — časování a tvary",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    wordCard.grammarForms.forEach { form ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = CircleShape,
                            modifier = Modifier.clickable { onSpeak(form.substringBefore("(").trim().ifBlank { form }, false) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(text = form, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showExplainDialog) {
        AdaptiveExplanationDialog(
            conceptTitle = unit.grammarRuleTitleCs,
            teachingStyle = teachingStyle,
            explainState = adaptiveExplainState,
            onSelectStyleAndRetry = { newStyle ->
                onSelectTeachingStyle(newStyle)
                onRequestAiExplain(
                    unit.level,
                    unit.grammarRuleTitleCs,
                    lastMistakeContext.ifBlank { unit.grammarRuleExplanationCs },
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
