package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SoundAndSpeechManager
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarTopic
import com.example.data.model.LearningMode
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.example.data.model.VocabItem
import com.example.data.seed.CurriculumPart2
import com.example.ui.DashboardUiModel
import com.example.ui.components.CustomImportDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess

@Composable
fun PracticeScreen(
    model: DashboardUiModel,
    selectedMode: LearningMode,
    onModeChange: (LearningMode) -> Unit,
    speechManager: SoundAndSpeechManager,
    onReviewCard: (VocabItem, Int) -> Unit,
    onSubmitPractice: (GrammarTopic?, Long, Long, Boolean, Boolean, com.example.data.model.EasterEggType?) -> Unit,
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

    val gender = TutorVoiceGender.fromCode(model.profile.tutorVoiceGender)
    val age = TutorAgeGroup.fromCode(model.profile.tutorAgeGroup)

    Column(modifier = Modifier.fillMaxSize()) {
        // Mode switcher strip + Custom Import button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${model.activeLanguage.flag} Procvičování",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { showImportDialog = true },
                modifier = Modifier.testTag("import_list_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import seznamu")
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
                    label = { Text(mode.czechTitle) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                when (selectedMode) {
                    LearningMode.FLASHCARDS -> FlashcardsPane(
                        deck = model.vocabDeck,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow)
                        },
                        onRate = onReviewCard
                    )
                    LearningMode.QUIZ -> QuizPane(
                        deck = model.vocabDeck,
                        onAnswer = { card, correct ->
                            onSubmitPractice(
                                null,
                                0L,
                                0L,
                                correct,
                                true,
                                if (correct) card.easterEggTrigger else null
                            )
                        }
                    )
                    LearningMode.LISTENING -> ListeningPane(
                        deck = model.vocabDeck,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow)
                        },
                        onAnswer = { card, correct ->
                            onSubmitPractice(
                                null,
                                if (correct) 6L else -1L,
                                0L,
                                correct,
                                false,
                                if (correct) card.easterEggTrigger else null
                            )
                        }
                    )
                    LearningMode.GRAMMAR -> GrammarPane(
                        languageCode = model.activeLanguage.code,
                        level = CefrLevel.fromCode(model.activeProgress?.currentLevel),
                        onAnswer = { topic, correct ->
                            onSubmitPractice(topic, 0L, 0L, correct, false, null)
                        }
                    )
                    LearningMode.PRONUNCIATION -> PronunciationPane(
                        deck = model.vocabDeck,
                        language = model.activeLanguage,
                        speechManager = speechManager,
                        onSpeak = { txt, slow ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, slow)
                        },
                        onScore = { correct ->
                            onSubmitPractice(null, 0L, if (correct) 7L else 1L, correct, false, null)
                        }
                    )
                    LearningMode.DIALOGUE -> DialoguePane(
                        languageCode = model.activeLanguage.code,
                        onSpeak = { txt ->
                            speechManager.speak(txt, model.activeLanguage, gender, age, false)
                        },
                        onComplete = { correct ->
                            onSubmitPractice(GrammarTopic.PHRASALS, 5L, 0L, correct, false, null)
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

@Composable
private fun FlashcardsPane(
    deck: List<VocabItem>,
    onSpeak: (String, Boolean) -> Unit,
    onRate: (VocabItem, Int) -> Unit
) {
    var index by remember(deck.firstOrNull()?.languageCode) { mutableIntStateOf(0) }
    var flipped by remember(index, deck.firstOrNull()?.languageCode) { mutableStateOf(false) }

    if (deck.isEmpty()) {
        Text("Žádná slovíčka k zobrazení.")
        return
    }
    val card = deck[index % deck.size]

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { flipped = !flipped }
            .testTag("flashcard_surface")
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${card.level.code} • ${card.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (card.colloquial) {
                    Text(
                        text = "Hovorová fráze",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberGold
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = card.foreignText,
                style = MaterialTheme.typography.displaySmall,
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

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onSpeak(card.foreignText, false) }) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Přehrát výslovnost", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Poslech")
                }
                OutlinedButton(onClick = { onSpeak(card.foreignText, true) }) {
                    Icon(Icons.Filled.SlowMotionVideo, contentDescription = "Pomalu", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pomalu")
                }
            }

            AnimatedVisibility(visible = flipped) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = card.czech,
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (card.literalMeaningNote.isNotBlank()) {
                        Surface(
                            color = AmberGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = card.literalMeaningNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AmberGold,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (card.exampleForeign.isNotBlank()) {
                        Text(
                            text = card.exampleForeign,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = card.exampleCs,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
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
    }

    if (flipped) {
        Spacer(Modifier.height(12.dp))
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
                        index = (index + 1) % deck.size
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp)
                ) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
                }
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
        Text("Pro kvíz potřebuješ alespoň 3 slovíčka.")
        return
    }
    var qIdx by remember(deck.first().languageCode) { mutableIntStateOf(0) }
    val card = deck[qIdx % deck.size]
    val options = remember(card.id) {
        val distractors = deck.filter { it.id != card.id }.shuffled().take(2).map { it.czech }
        (distractors + card.czech).shuffled()
    }
    var feedback by remember(card.id) { mutableStateOf<String?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Přelož výraz (${card.level.code}):", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(card.foreignText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            options.forEach { opt ->
                OutlinedButton(
                    onClick = {
                        val ok = opt == card.czech
                        feedback = if (ok) "Správně! (+20 XP)" else "Správný překlad je: ${card.czech}"
                        onAnswer(card, ok)
                    },
                    enabled = feedback == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(opt)
                }
            }
            if (feedback != null) {
                Text(
                    text = feedback.orEmpty(),
                    color = if (feedback!!.startsWith("Správně")) EmeraldSuccess else CoralError,
                    fontWeight = FontWeight.SemiBold
                )
                Button(onClick = { qIdx = (qIdx + 1) % deck.size }) {
                    Text("Další otázka")
                }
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
    var idx by remember(deck.first().languageCode) { mutableIntStateOf(0) }
    val card = deck[idx % deck.size]
    val options = remember(card.id) {
        (deck.filter { it.id != card.id }.shuffled().take(2).map { it.czech } + card.czech).shuffled()
    }
    var answered by remember(card.id) { mutableStateOf<Boolean?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Poslech s porozuměním", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onSpeak(card.foreignText, false) }) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Přehrát")
                }
                OutlinedButton(onClick = { onSpeak(card.foreignText, true) }) {
                    Text("Pomalu 0.7×")
                }
            }
            options.forEach { opt ->
                OutlinedButton(
                    onClick = {
                        val ok = opt == card.czech
                        answered = ok
                        onAnswer(card, ok)
                    },
                    enabled = answered == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(opt)
                }
            }
            if (answered != null) {
                Text(
                    text = "Originál: ${card.foreignText} = ${card.czech}",
                    color = if (answered == true) EmeraldSuccess else CoralError
                )
                Button(onClick = { idx = (idx + 1) % deck.size }) {
                    Text("Další poslech")
                }
            }
        }
    }
}

@Composable
private fun GrammarPane(
    languageCode: String,
    level: CefrLevel,
    onAnswer: (GrammarTopic, Boolean) -> Unit
) {
    val questions = remember(languageCode, level.code) {
        CurriculumPart2.questionsForLanguageAndLevel(languageCode, level)
    }
    var idx by remember(languageCode) { mutableIntStateOf(0) }
    val q = questions[idx % questions.size]
    var chosen by remember(q.id) { mutableStateOf<Int?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("${q.topic.czechTitle} • ${q.level.code}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(q.promptCs, style = MaterialTheme.typography.bodyMedium)
            Text(q.sentenceWithBlank, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            q.options.forEachIndexed { i, opt ->
                OutlinedButton(
                    onClick = {
                        chosen = i
                        onAnswer(q.topic, i == q.correctIndex)
                    },
                    enabled = chosen == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(opt)
                }
            }
            if (chosen != null) {
                val ok = chosen == q.correctIndex
                Text(
                    text = if (ok) "Skvěle! ${q.explanationCs}" else "Pozor: ${q.explanationCs}",
                    color = if (ok) EmeraldSuccess else AmberGold
                )
                Button(onClick = { idx = (idx + 1) % questions.size }) {
                    Text("Další cvičení")
                }
            }
        }
    }
}

@Composable
private fun PronunciationPane(
    deck: List<VocabItem>,
    language: com.example.data.model.TargetLanguage,
    speechManager: SoundAndSpeechManager,
    onSpeak: (String, Boolean) -> Unit,
    onScore: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val isListening by speechManager.isListening.collectAsStateWithLifecycle()
    val recognized by speechManager.recognizedText.collectAsStateWithLifecycle()
    val speechErr by speechManager.speechError.collectAsStateWithLifecycle()

    if (deck.isEmpty()) return
    var idx by remember(language.code) { mutableIntStateOf(0) }
    val card = deck[idx % deck.size]

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            speechManager.startListening(language) { spoken ->
                val match = spoken.lowercase().contains(card.foreignText.lowercase().take(4))
                onScore(match)
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Hlasový modul výslovnosti", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(card.foreignText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(card.czech, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onSpeak(card.foreignText, false) }) {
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
                                    val match = spoken.lowercase().contains(card.foreignText.lowercase().take(4))
                                    onScore(match)
                                }
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.testTag("pronunciation_mic_button")
                ) {
                    Icon(if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isListening) "Poslouchám..." else "Vyslovit")
                }
            }

            if (!recognized.isNullOrBlank()) {
                val ok = recognized!!.lowercase().contains(card.foreignText.lowercase().take(4))
                Text(
                    text = "Rozpoznáno: \"$recognized\" • ${if (ok) "Výborná výslovnost!" else "Zkus ještě zřetelněji"}",
                    color = if (ok) EmeraldSuccess else AmberGold,
                    textAlign = TextAlign.Center
                )
            }
            if (!speechErr.isNullOrBlank()) {
                Text(text = speechErr.orEmpty(), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }

            TextButton(onClick = { idx = (idx + 1) % deck.size }) {
                Text("Další slovíčko →")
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
    val scenes = remember(languageCode) {
        CurriculumPart2.dialogueScenes.filter { it.languageCode == languageCode }
            .ifEmpty { CurriculumPart2.dialogueScenes }
    }
    val scene = scenes.first()
    var showCz by remember(scene.id) { mutableStateOf(true) }
    var activeLine by remember(scene.id) { mutableIntStateOf(0) }
    var answered by remember(scene.id) { mutableStateOf<Int?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(scene.titleCs, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(scene.settingCs, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { showCz = !showCz }) {
                    Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCz) "Skrýt CZ" else "Zobrazit CZ")
                }
            }

            scene.lines.forEachIndexed { idx, line ->
                val isCurrent = idx == activeLine
                Surface(
                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeLine = idx
                            onSpeak(line.foreignText)
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(line.speaker, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Přehrát repliku", modifier = Modifier.size(18.dp))
                        }
                        Text(line.foreignText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        if (showCz) {
                            Text(line.czechText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(scene.questionCs, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            scene.answerOptions.forEachIndexed { i, opt ->
                OutlinedButton(
                    onClick = {
                        answered = i
                        onComplete(i == scene.correctAnswerIndex)
                    },
                    enabled = answered == null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(opt)
                }
            }
            if (answered != null) {
                val ok = answered == scene.correctAnswerIndex
                Text(
                    text = if (ok) "Přesně tak! Rozumíš kontextu reálného dialogu." else "Správná odpověď: ${scene.answerOptions[scene.correctAnswerIndex]}",
                    color = if (ok) EmeraldSuccess else AmberGold
                )
            }
        }
    }
}
