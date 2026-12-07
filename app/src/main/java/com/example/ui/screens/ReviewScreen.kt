package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarTopic
import com.example.data.model.TeachingStyle
import com.example.data.seed.CurriculumPart1
import com.example.data.seed.CurriculumPart2
import com.example.data.seed.GrammarGuideCatalog
import com.example.ui.DashboardUiModel
import com.example.ui.UiState
import com.example.ui.components.AdaptiveExplanationDialog
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReviewScreen(
    model: DashboardUiModel,
    teachingStyle: TeachingStyle,
    onSelectTeachingStyle: (TeachingStyle) -> Unit,
    hasApiKey: Boolean = true,
    adaptiveExplainState: UiState<String>?,
    onRequestAiExplain: (CefrLevel, String, String, TeachingStyle) -> Unit,
    onClearAiExplain: () -> Unit,
    onOpenUnitForReview: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onSubmitGrammarAnswer: (GrammarTopic, Boolean) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column {
            Text(
                text = "${model.activeLanguage.flag} Opakování učiva",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Prošlé i rozřazením přeskočené lekce a výběr gramatiky",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(selectedTabIndex = selectedSection) {
            Tab(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                text = { Text("Lekce", maxLines = 1) }
            )
            Tab(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                text = { Text("Gramatika", maxLines = 1) }
            )
            Tab(
                selected = selectedSection == 2,
                onClick = { selectedSection = 2 },
                text = { Text("Slovíčka", maxLines = 1) }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSection) {
                0 -> ReviewPassedUnitsPane(
                    model = model,
                    onOpenUnitForReview = onOpenUnitForReview
                )
                1 -> ReviewGrammarTopicPane(
                    languageCode = model.activeLanguage.code,
                    currentLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel),
                    teachingStyle = teachingStyle,
                    onSelectTeachingStyle = onSelectTeachingStyle,
                    hasApiKey = hasApiKey,
                    adaptiveExplainState = adaptiveExplainState,
                    onRequestAiExplain = onRequestAiExplain,
                    onClearAiExplain = onClearAiExplain,
                    onSpeak = onSpeak,
                    onAnswer = onSubmitGrammarAnswer
                )
                else -> ReviewVocabTopicsPane(
                    model = model,
                    onSpeak = onSpeak
                )
            }
        }
    }
}

@Composable
private fun ReviewPassedUnitsPane(
    model: DashboardUiModel,
    onOpenUnitForReview: (String) -> Unit
) {
    val allUnits = remember(model.activeLanguage.code) {
        CurriculumPart1.lessonUnitsForLanguage(model.activeLanguage.code)
    }
    val masteryByUnit = remember(model.unitMastery) {
        model.unitMastery.associateBy { it.unitId }
    }
    val currentLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel)
    val reviewableUnits = remember(allUnits, masteryByUnit, currentLevel.code) {
        allUnits.filter { unit ->
            val m = masteryByUnit[unit.id]
            (m?.completedCount ?: 0) > 0 || (m?.mistakeCount ?: 0) > 0 || unit.level.ordinal < currentLevel.ordinal
        }
    }

    var page by remember(reviewableUnits.size) { mutableIntStateOf(0) }
    val pageSize = 4
    val totalPages = ((reviewableUnits.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val pageItems = reviewableUnits.drop(safePage * pageSize).take(pageSize)

    if (reviewableUnits.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = SoftOrganicShape,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Zatím tu nejsou žádné prošlé lekce",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Jakmile projdeš první lekce ve Výuce (nebo je přeskočíš vstupním testem), automaticky se zde objeví k opakování.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                allUnits.firstOrNull()?.let { firstUnit ->
                    Button(
                        onClick = { onOpenUnitForReview(firstUnit.id) },
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Otevřít Lekci 1")
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pageItems.forEach { unit ->
                    val mastery = masteryByUnit[unit.id]
                    val mistakes = mastery?.mistakeCount ?: 0
                    val skippedByPlacement = (mastery?.completedCount ?: 0) >= 1 && unit.level.ordinal < currentLevel.ordinal
                    val statusText = when {
                        mistakes > 0 -> "Procvičit znovu ($mistakes chyb)"
                        skippedByPlacement -> "Přeskočeno vstupním testem"
                        else -> "Zvládnuto (${mastery?.completedCount ?: 1}×)"
                    }
                    val accent = if (mistakes > 0) AmberGold else EmeraldSuccess

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = PebbleCardShape,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .clickable { onOpenUnitForReview(unit.id) }
                            .testTag("review_unit_${unit.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (mistakes > 0) Icons.Filled.Replay else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${unit.level.code} • ${unit.titleCs}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Spustit opakování",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (totalPages > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        enabled = safePage > 0,
                        onClick = { page = safePage - 1 },
                        shape = CircleShape
                    ) {
                        Text("Předchozí")
                    }
                    Text(
                        text = "Strana ${safePage + 1} z $totalPages",
                        style = MaterialTheme.typography.labelMedium
                    )
                    OutlinedButton(
                        enabled = safePage + 1 < totalPages,
                        onClick = { page = safePage + 1 },
                        shape = CircleShape
                    ) {
                        Text("Další")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewGrammarTopicPane(
    languageCode: String,
    currentLevel: CefrLevel,
    teachingStyle: TeachingStyle,
    onSelectTeachingStyle: (TeachingStyle) -> Unit,
    hasApiKey: Boolean,
    adaptiveExplainState: UiState<String>?,
    onRequestAiExplain: (CefrLevel, String, String, TeachingStyle) -> Unit,
    onClearAiExplain: () -> Unit,
    onSpeak: (String) -> Unit,
    onAnswer: (GrammarTopic, Boolean) -> Unit
) {
    var selectedTopic by remember { mutableStateOf<GrammarTopic?>(GrammarTopic.TENSES) }
    var selectedLevel by remember(languageCode) { mutableStateOf<CefrLevel?>(currentLevel) }
    var isPracticing by remember(languageCode, selectedTopic, selectedLevel) { mutableStateOf(false) }
    var round by remember(languageCode) { mutableIntStateOf(0) }
    var showExplainDialog by remember { mutableStateOf(false) }

    val matchingQuestions = remember(languageCode, selectedTopic, selectedLevel, round) {
        val all = CurriculumPart2.grammarQuestions.filter { it.languageCode == languageCode }
        val filtered = all.filter { q ->
            (selectedTopic == null || q.topic == selectedTopic) &&
                (selectedLevel == null || q.level == selectedLevel)
        }
        (filtered.ifEmpty { all }).shuffled()
    }
    val studyGuide = remember(languageCode, selectedTopic, selectedLevel, matchingQuestions) {
        GrammarGuideCatalog.buildGuide(
            languageCode = languageCode,
            topic = selectedTopic,
            level = selectedLevel,
            matchingQuestions = matchingQuestions
        )
    }
    var qIdx by remember(matchingQuestions) { mutableIntStateOf(0) }
    val q = matchingQuestions[qIdx % matchingQuestions.size]
    var chosenOpt by remember(q.id, round) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Grammar topic selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GrammarTopic.entries) { topic ->
                FilterChip(
                    selected = selectedTopic == topic,
                    onClick = { selectedTopic = topic },
                    shape = CircleShape,
                    label = { Text(topic.czechTitle) },
                    modifier = Modifier.testTag("review_topic_${topic.name.lowercase()}")
                )
            }
            item {
                FilterChip(
                    selected = selectedTopic == null,
                    onClick = { selectedTopic = null },
                    shape = CircleShape,
                    label = { Text("Všechna témata") }
                )
            }
        }

        // CEFR filter selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(CefrLevel.entries) { lvl ->
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { selectedLevel = lvl },
                    shape = CircleShape,
                    label = { Text(lvl.code) }
                )
            }
            item {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    shape = CircleShape,
                    label = { Text("Vše") }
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
            if (!isPracticing) {
                // Study-first Grammar Lesson View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = studyGuide.titleCs,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = studyGuide.overviewCs,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Klíčová pravidla",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                studyGuide.keyRulesCs.forEach { rule ->
                                    Text(
                                        text = "• $rule",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        if (studyGuide.usageExamples.isNotEmpty()) {
                            Text(
                                text = "Příklady použití (klepnutím vyslovíš)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            studyGuide.usageExamples.forEach { (foreign, czHint) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSpeak(foreign) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Vyslovit $foreign",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = foreign,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = czHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            enabled = hasApiKey,
                            onClick = {
                                showExplainDialog = true
                                onRequestAiExplain(
                                    selectedLevel ?: currentLevel,
                                    studyGuide.titleCs,
                                    studyGuide.overviewCs,
                                    teachingStyle
                                )
                            },
                            shape = CircleShape,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (hasApiKey) Icons.Filled.Psychology else Icons.Filled.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (hasApiKey) "AI výklad" else "AI výklad (klíč)", maxLines = 1)
                        }
                        Button(
                            onClick = {
                                qIdx = 0
                                isPracticing = true
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("grammar_review_try_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vyzkoušet (${matchingQuestions.size})", maxLines = 1)
                        }
                    }
                }
            } else {
                // Practice Mode for the Studied Grammar Topic
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { isPracticing = false },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Zpět na výklad")
                            }
                            Text(
                                text = "${q.topic.czechTitle} • ${q.level.code} (${(qIdx % matchingQuestions.size) + 1}/${matchingQuestions.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = q.promptCs,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = q.sentenceWithBlank,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        q.options.forEachIndexed { idx, opt ->
                            OutlinedButton(
                                onClick = {
                                    chosenOpt = idx
                                    onAnswer(q.topic, idx == q.correctIndex)
                                },
                                enabled = chosenOpt == null,
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text(opt)
                            }
                        }
                    }

                    if (chosenOpt != null) {
                        val ok = chosenOpt == q.correctIndex
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (ok) "Správně! ${q.explanationCs}" else "Vysvětlení: ${q.explanationCs}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ok) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    enabled = hasApiKey,
                                    onClick = {
                                        showExplainDialog = true
                                        onRequestAiExplain(
                                            q.level,
                                            q.topic.czechTitle,
                                            "Věta: ${q.sentenceWithBlank}. Správná odpověď: ${q.options[q.correctIndex]}. Vysvětlení: ${q.explanationCs}",
                                            teachingStyle
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (hasApiKey) Icons.Filled.Psychology else Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (hasApiKey) "Jiný styl (AI)" else "AI zamčeno (klíč)")
                                }
                                Button(
                                    onClick = {
                                        if (qIdx + 1 >= matchingQuestions.size) round++ else qIdx++
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text("Další úloha")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExplainDialog) {
        val concept = if (isPracticing) "${q.topic.czechTitle} (${q.level.code})" else studyGuide.titleCs
        val detail = if (isPracticing) {
            "Věta: ${q.sentenceWithBlank}. Správná odpověď: ${q.options[q.correctIndex]}."
        } else {
            studyGuide.overviewCs
        }
        AdaptiveExplanationDialog(
            conceptTitle = concept,
            teachingStyle = teachingStyle,
            explainState = adaptiveExplainState,
            onSelectStyleAndRetry = { newStyle ->
                onSelectTeachingStyle(newStyle)
                onRequestAiExplain(
                    selectedLevel ?: q.level,
                    selectedTopic?.czechTitle ?: q.topic.czechTitle,
                    detail,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReviewVocabTopicsPane(
    model: DashboardUiModel,
    onSpeak: (String) -> Unit
) {
    val categories = remember(model.vocabDeck) {
        model.vocabDeck.map { it.category }.distinct()
    }
    var selectedCategory by remember(categories) { mutableStateOf<String?>(null) }
    val filtered = remember(model.vocabDeck, selectedCategory) {
        if (selectedCategory == null) model.vocabDeck
        else model.vocabDeck.filter { it.category == selectedCategory }
    }
    var idx by remember(filtered) { mutableIntStateOf(0) }
    val card = filtered.getOrNull(idx % filtered.size.coerceAtLeast(1))
    var revealed by remember(card?.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    shape = CircleShape,
                    label = { Text("Vše (${model.vocabDeck.size})") }
                )
            }
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    shape = CircleShape,
                    label = { Text(cat) }
                )
            }
        }

        if (card == null) {
            Text("Žádná slovíčka k opakování.")
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = SoftOrganicShape,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable { revealed = !revealed }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${card.level.code} • ${card.category} (${idx + 1}/${filtered.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = card.foreignText,
                            style = MaterialTheme.typography.displaySmall,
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
                        if (revealed) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.14f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = card.czech,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            if (card.exampleForeign.isNotBlank()) {
                                Text(
                                    text = "${card.exampleForeign}\n(${card.exampleCs})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = "Klepni kamkoli pro český význam",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSpeak(card.foreignText) },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vyslovit")
                        }
                        Button(
                            onClick = {
                                revealed = false
                                idx = (idx + 1) % filtered.size
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Další slovo")
                        }
                    }
                }
            }
        }
    }
}
