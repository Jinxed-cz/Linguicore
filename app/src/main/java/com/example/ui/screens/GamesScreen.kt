package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.SoundAndSpeechManager
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarTopic
import com.example.data.model.LessonSentence
import com.example.data.model.StudyEnvironment
import com.example.data.model.TutorAgeGroup
import com.example.data.model.VocabItem
import com.example.data.seed.CurriculumPart1
import com.example.data.seed.CurriculumPart2
import com.example.ui.DashboardUiModel
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.components.VocabCardArtwork
import com.example.ui.components.exactPhotoForVocab
import com.example.ui.components.iconForVocab
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import kotlinx.coroutines.delay

private enum class MiniGameKind(val titleCs: String, val icon: ImageVector) {
    VISUAL_BLITZ("Obrázkový blesk", Icons.Filled.Bolt),
    PEXESO("Pexeso", Icons.Filled.GridView),
    SCRAMBLE("Skládačka vět", Icons.Filled.Extension),
    DETECTIVE("Lovec chyb", Icons.Filled.BugReport)
}

@Composable
fun GamesScreen(
    model: DashboardUiModel,
    speechManager: SoundAndSpeechManager,
    onSubmitPractice: (GrammarTopic?, Long, Long, Boolean, Boolean) -> Unit
) {
    var activeGame by remember { mutableStateOf(MiniGameKind.VISUAL_BLITZ) }
    val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val gender = env.defaultGender
    val age = TutorAgeGroup.YOUNG

    val speakWord: (String) -> Unit = { txt ->
        speechManager.speak(txt, model.activeLanguage, gender, age, false, env)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${model.activeLanguage.flag} Jazykové hry",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Vizuální pexeso, obrázkový kvíz a větné výzvy",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MiniGameKind.entries) { game ->
                val selected = activeGame == game
                Surface(
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    shape = CircleShape,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .height(40.dp)
                        .clickable { activeGame = game }
                        .testTag("game_chip_${game.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(game.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = game.titleCs,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeGame) {
                MiniGameKind.VISUAL_BLITZ -> VisualBlitzGame(
                    model = model,
                    onSpeak = speakWord,
                    onAnswer = { ok -> onSubmitPractice(null, 0L, 0L, ok, true) }
                )
                MiniGameKind.PEXESO -> VisualPexesoGame(
                    model = model,
                    onSpeak = speakWord,
                    onPairMatched = { onSubmitPractice(null, 0L, 0L, true, true) }
                )
                MiniGameKind.SCRAMBLE -> SentenceScrambleGame(
                    model = model,
                    onSpeak = speakWord,
                    onAnswer = { ok -> onSubmitPractice(GrammarTopic.TENSES, 2L, 0L, ok, false) }
                )
                MiniGameKind.DETECTIVE -> GrammarDetectiveGame(
                    model = model,
                    onAnswer = { topic, ok -> onSubmitPractice(topic, 0L, 0L, ok, false) }
                )
            }
        }
    }
}

@Composable
private fun VisualBlitzGame(
    model: DashboardUiModel,
    onSpeak: (String) -> Unit,
    onAnswer: (Boolean) -> Unit
) {
    val deck = model.vocabDeck
    if (deck.size < 3) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pro hru je potřeba alespoň 3 slovíčka.")
        }
        return
    }

    var gameRunning by remember(model.activeLanguage.code) { mutableStateOf(false) }
    var timeLeftSec by remember(model.activeLanguage.code) { mutableIntStateOf(60) }
    var lives by remember(model.activeLanguage.code) { mutableIntStateOf(3) }
    var score by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var bestScore by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var combo by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var correctCount by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var totalAttempts by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var roundSeed by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    var selectedAnswer by remember(roundSeed, model.activeLanguage.code) { mutableStateOf<String?>(null) }

    val orderedCards = remember(model.activeLanguage.code, roundSeed, deck.size) {
        val photoCards = deck.filter { exactPhotoForVocab(it) != null }.shuffled()
        val rest = deck.filter { exactPhotoForVocab(it) == null }.shuffled()
        if (roundSeed % 2 == 0 && photoCards.isNotEmpty()) {
            photoCards + rest
        } else {
            deck.shuffled()
        }
    }
    val currentCard = orderedCards.first()
    val options = remember(currentCard.id, roundSeed) {
        (deck.filter { it.id != currentCard.id }.shuffled().take(2).map { it.czech } + currentCard.czech).shuffled()
    }

    LaunchedEffect(gameRunning) {
        if (gameRunning) {
            while (timeLeftSec > 0 && lives > 0 && gameRunning) {
                delay(1000L)
                timeLeftSec--
            }
            if (timeLeftSec <= 0 || lives <= 0) {
                gameRunning = false
                if (score > bestScore) bestScore = score
            }
        }
    }

    LaunchedEffect(selectedAnswer) {
        if (selectedAnswer != null && gameRunning) {
            delay(420L)
            if (lives <= 0) {
                gameRunning = false
                if (score > bestScore) bestScore = score
            } else {
                roundSeed++
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compact = maxHeight < 460.dp
            val artHeight = if (compact) 78.dp else 110.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // HUD: Time + Hearts + Score
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (timeLeftSec <= 10 && gameRunning) CoralError.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${timeLeftSec}s",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (timeLeftSec <= 10 && gameRunning) CoralError else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = if (i <= lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (i <= lives) CoralError else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = "$score b. • ${combo}×",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (timeLeftSec / 60f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        strokeCap = StrokeCap.Round
                    )
                }

                if (!gameRunning && totalAttempts == 0 && timeLeftSec == 60) {
                    val sampleCard = deck.firstOrNull { exactPhotoForVocab(it) != null } ?: deck.first()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        VocabCardArtwork(item = sampleCard, height = if (compact) 90.dp else 118.dp)
                        Text(
                            text = "Obrázkový blesk (60s)",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Podívej se na obrázek, poslechni si slovo a co nejrychleji vyber český význam. Máš 3 životy a násobič série!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = {
                            score = 0
                            combo = 0
                            lives = 3
                            correctCount = 0
                            totalAttempts = 0
                            timeLeftSec = 60
                            roundSeed++
                            gameRunning = true
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("blitz_start_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Spustit hru")
                    }
                } else if (!gameRunning) {
                    val accuracy = if (totalAttempts == 0) 0 else ((correctCount * 100f) / totalAttempts).toInt()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = if (lives <= 0) "Došly životy!" else "Čas vypršel!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Skóre: $score bodů (rekord: $bestScore)",
                            style = MaterialTheme.typography.titleLarge,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Přesnost: $accuracy % ($correctCount z $totalAttempts slovíček)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            score = 0
                            combo = 0
                            lives = 3
                            correctCount = 0
                            totalAttempts = 0
                            timeLeftSec = 60
                            roundSeed++
                            gameRunning = true
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Hrát znovu")
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        VocabCardArtwork(item = currentCard, height = artHeight)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentCard.foreignText,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onSpeak(currentCard.foreignText) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Přehrát slovo", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        options.forEach { opt ->
                            val isSelected = selectedAnswer == opt
                            val isRight = opt == currentCard.czech
                            val btnColor = when {
                                selectedAnswer == null -> MaterialTheme.colorScheme.surface
                                isRight -> EmeraldSuccess.copy(alpha = 0.16f)
                                isSelected -> CoralError.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val borderCol = when {
                                selectedAnswer == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                isRight -> EmeraldSuccess
                                isSelected -> CoralError
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            }
                            Surface(
                                color = btnColor,
                                shape = CircleShape,
                                border = BorderStroke(if (isSelected || (selectedAnswer != null && isRight)) 2.dp else 1.dp, borderCol),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable(enabled = selectedAnswer == null) {
                                        selectedAnswer = opt
                                        totalAttempts++
                                        val ok = opt == currentCard.czech
                                        onAnswer(ok)
                                        if (ok) {
                                            correctCount++
                                            combo++
                                            score += 10 + (combo * 2)
                                        } else {
                                            combo = 0
                                            lives = (lives - 1).coerceAtLeast(0)
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            selectedAnswer != null && isRight -> EmeraldSuccess
                                            selectedAnswer != null && isSelected -> CoralError
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PexesoTile(
    val uid: String,
    val pairId: String,
    val isForeignPictureTile: Boolean,
    val vocab: VocabItem
)

@Composable
private fun VisualPexesoGame(
    model: DashboardUiModel,
    onSpeak: (String) -> Unit,
    onPairMatched: () -> Unit
) {
    val deck = model.vocabDeck
    if (deck.size < 4) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pro pexeso je potřeba alespoň 4 slovíčka.")
        }
        return
    }

    var boardSeed by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    val selectedPairs = remember(model.activeLanguage.code, boardSeed, deck.size) {
        val withPhotos = deck.filter { exactPhotoForVocab(it) != null }.shuffled()
        val others = deck.filter { exactPhotoForVocab(it) == null }.shuffled()
        (withPhotos + others).distinctBy { it.id }.take(4)
    }
    val tiles = remember(selectedPairs, boardSeed) {
        selectedPairs.flatMap { item ->
            listOf(
                PexesoTile(uid = "${item.id}_pic", pairId = item.id, isForeignPictureTile = true, vocab = item),
                PexesoTile(uid = "${item.id}_cz", pairId = item.id, isForeignPictureTile = false, vocab = item)
            )
        }.shuffled()
    }

    var firstFlippedIdx by remember(boardSeed, model.activeLanguage.code) { mutableStateOf<Int?>(null) }
    var secondFlippedIdx by remember(boardSeed, model.activeLanguage.code) { mutableStateOf<Int?>(null) }
    val matchedPairIds = remember(boardSeed, model.activeLanguage.code) { mutableStateListOf<String>() }
    var moves by remember(boardSeed, model.activeLanguage.code) { mutableIntStateOf(0) }
    var isCheckingMismatch by remember(boardSeed, model.activeLanguage.code) { mutableStateOf(false) }

    LaunchedEffect(firstFlippedIdx, secondFlippedIdx) {
        val a = firstFlippedIdx
        val b = secondFlippedIdx
        if (a != null && b != null) {
            val tileA = tiles[a]
            val tileB = tiles[b]
            moves++
            if (tileA.pairId == tileB.pairId) {
                matchedPairIds.add(tileA.pairId)
                firstFlippedIdx = null
                secondFlippedIdx = null
                onPairMatched()
            } else {
                isCheckingMismatch = true
                delay(700L)
                firstFlippedIdx = null
                secondFlippedIdx = null
                isCheckingMismatch = false
            }
        }
    }

    val allSolved = matchedPairIds.size == selectedPairs.size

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Obrázkové Pexeso",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Spáruj obrázek se slovem a jeho českým významem",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${matchedPairIds.size}/${selectedPairs.size} • $moves tahů",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (allSolved) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Skvělá paměť!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Všechny ${selectedPairs.size} páry jsi spojil na $moves tahů.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { boardSeed++ },
                            shape = CircleShape,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Nová sada karet")
                        }
                    }
                }
            } else {
                // 4 rows x 2 columns fit cleanly inside viewport with zero scroll
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0 until 2) {
                                val index = row * 2 + col
                                val tile = tiles[index]
                                val isMatched = matchedPairIds.contains(tile.pairId)
                                val isFlipped = isMatched || firstFlippedIdx == index || secondFlippedIdx == index

                                PexesoCardTile(
                                    tile = tile,
                                    isFlipped = isFlipped,
                                    isMatched = isMatched,
                                    onClick = {
                                        if (!isFlipped && !isCheckingMismatch) {
                                            if (tile.isForeignPictureTile) {
                                                onSpeak(tile.vocab.foreignText)
                                            }
                                            if (firstFlippedIdx == null) {
                                                firstFlippedIdx = index
                                            } else if (secondFlippedIdx == null && firstFlippedIdx != index) {
                                                secondFlippedIdx = index
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PexesoCardTile(
    tile: PexesoTile,
    isFlipped: Boolean,
    isMatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isMatched -> EmeraldSuccess.copy(alpha = 0.14f)
            isFlipped -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        },
        label = "pexeso_bg"
    )
    val borderColor = when {
        isMatched -> EmeraldSuccess
        isFlipped -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isMatched || isFlipped) 2.dp else 1.dp, borderColor),
        tonalElevation = if (isFlipped) 3.dp else 1.dp,
        modifier = modifier.clickable(enabled = !isFlipped, onClick = onClick)
    ) {
        if (!isFlipped) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(
                        imageVector = if (tile.isForeignPictureTile) Icons.Filled.Image else Icons.Filled.QuestionMark,
                        contentDescription = "Otočit kartu",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        } else if (tile.isForeignPictureTile) {
            val photoRes = exactPhotoForVocab(tile.vocab)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (photoRes != null) {
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = tile.vocab.foreignText,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = iconForVocab(tile.vocab),
                            contentDescription = tile.vocab.foreignText,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = tile.vocab.foreignText,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isMatched) EmeraldSuccess else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "CZ",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMatched) EmeraldSuccess else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tile.vocab.czech,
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceScrambleGame(
    model: DashboardUiModel,
    onSpeak: (String) -> Unit,
    onAnswer: (Boolean) -> Unit
) {
    val sentences = remember(model.activeLanguage.code) {
        val fromUnits = CurriculumPart1.lessonUnitsForLanguage(model.activeLanguage.code)
            .flatMap { it.practiceSentences }
        fromUnits.ifEmpty {
            listOf(LessonSentence("I want coffee.", "Chci kávu.", "Podmět + sloveso + předmět."))
        }
    }
    var roundIdx by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    val sentence = sentences[roundIdx % sentences.size]
    val contextCard = remember(sentence.foreignText, model.vocabDeck) {
        val lower = sentence.foreignText.lowercase()
        model.vocabDeck.firstOrNull { lower.contains(it.foreignText.lowercase()) && exactPhotoForVocab(it) != null }
            ?: model.vocabDeck.firstOrNull { lower.contains(it.foreignText.lowercase()) }
            ?: model.vocabDeck.firstOrNull()
    }
    val targetWords = remember(sentence.foreignText) {
        sentence.foreignText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val pool = remember(sentence.foreignText) {
        targetWords.mapIndexed { idx, w -> idx to w }.shuffled()
    }
    val chosen = remember(sentence.foreignText) { mutableStateListOf<Pair<Int, String>>() }
    var resultCorrect by remember(sentence.foreignText) { mutableStateOf<Boolean?>(null) }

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
            if (contextCard != null) {
                VocabCardArtwork(item = contextCard, height = 74.dp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Skládačka vět (${(roundIdx % sentences.size) + 1}/${sentences.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = sentence.czechText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    when (resultCorrect) {
                        true -> EmeraldSuccess
                        false -> CoralError
                        null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                Box(
                    modifier = Modifier.padding(10.dp),
                    contentAlignment = if (chosen.isEmpty()) Alignment.Center else Alignment.TopStart
                ) {
                    if (chosen.isEmpty()) {
                        Text(
                            text = "Klepnutím na slova níže poskládej větu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chosen.forEach { pair ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = CircleShape,
                                    modifier = Modifier.clickable(enabled = resultCorrect != true) {
                                        chosen.remove(pair)
                                        resultCorrect = null
                                    }
                                ) {
                                    Text(
                                        text = pair.second,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                pool.forEach { pair ->
                    val used = chosen.any { it.first == pair.first }
                    Surface(
                        color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = CircleShape,
                        modifier = Modifier.clickable(enabled = !used && resultCorrect != true) {
                            chosen.add(pair)
                            resultCorrect = null
                        }
                    ) {
                        Text(
                            text = pair.second,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            resultCorrect?.let { ok ->
                Text(
                    text = if (ok) "Výborně! ${sentence.grammarTipCs}"
                    else "Správný slovosled: ${sentence.foreignText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ok) EmeraldSuccess else CoralError,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        chosen.clear()
                        resultCorrect = null
                    },
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Smazat")
                }
                if (resultCorrect == true) {
                    Button(
                        onClick = { roundIdx++ },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Další věta")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        enabled = chosen.size == targetWords.size,
                        onClick = {
                            val built = chosen.joinToString(" ") { it.second }
                            val ok = built.equals(sentence.foreignText.trim(), ignoreCase = true)
                            resultCorrect = ok
                            if (ok) onSpeak(sentence.foreignText)
                            onAnswer(ok)
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Ověřit větu")
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarDetectiveGame(
    model: DashboardUiModel,
    onAnswer: (GrammarTopic, Boolean) -> Unit
) {
    val currentLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel)
    var shuffleRound by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    val questions = remember(model.activeLanguage.code, currentLevel.code, shuffleRound) {
        CurriculumPart2.questionsForLanguageAndLevel(model.activeLanguage.code, currentLevel).shuffled()
    }
    var idx by remember(model.activeLanguage.code, shuffleRound) { mutableIntStateOf(0) }
    var streak by remember(model.activeLanguage.code) { mutableIntStateOf(0) }
    val q = questions[idx % questions.size]
    var chosenOpt by remember(q.id, shuffleRound) { mutableStateOf<Int?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lovec chyb • ${q.topic.czechTitle} (${q.level.code})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Série: $streak",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSuccess
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = q.promptCs,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = q.sentenceWithBlank,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                q.options.forEachIndexed { optIdx, opt ->
                    OutlinedButton(
                        enabled = chosenOpt == null,
                        onClick = {
                            chosenOpt = optIdx
                            val ok = optIdx == q.correctIndex
                            streak = if (ok) streak + 1 else 0
                            onAnswer(q.topic, ok)
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(opt)
                    }
                }
            }

            if (chosenOpt != null) {
                val ok = chosenOpt == q.correctIndex
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (ok) "Správně! ${q.explanationCs}" else "Pozor: ${q.explanationCs}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ok) EmeraldSuccess else AmberGold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = {
                            if (idx + 1 >= questions.size) shuffleRound++ else idx++
                        },
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Další případ")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            } else {
                Text(
                    text = "Vyber správný tvar pro doplnění věty.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
