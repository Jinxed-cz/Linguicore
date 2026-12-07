package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarQuestion
import com.example.data.model.TargetLanguage
import com.example.data.seed.CurriculumPart2
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.EmeraldSuccess

private enum class PlacementStage {
    INTRO,
    QUIZ,
    SUMMARY
}

private fun evaluatePlacementLevel(
    questions: List<GrammarQuestion>,
    answersCorrect: List<Boolean>
): CefrLevel {
    var highestPassed = CefrLevel.A1
    for (lvl in CefrLevel.entries) {
        val indices = questions.mapIndexedNotNull { idx, q -> if (q.level == lvl) idx else null }
        if (indices.isEmpty()) continue
        val hits = indices.count { answersCorrect.getOrNull(it) == true }
        if (hits == indices.size) {
            highestPassed = lvl
        } else if (lvl == CefrLevel.A1 && hits == 0) {
            return CefrLevel.A1
        } else if (hits >= 1 && lvl.ordinal <= highestPassed.ordinal + 1) {
            // Partially mastered next level stays at current solid floor unless earlier bands passed cleanly
            break
        } else {
            break
        }
    }
    return highestPassed
}

@Composable
fun PlacementTestScreen(
    language: TargetLanguage,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onCompletePlacement: (CefrLevel) -> Unit
) {
    var stage by remember { mutableStateOf(PlacementStage.INTRO) }
    val diagnosticQuestions = remember(language.code) {
        CefrLevel.entries.flatMap { lvl ->
            CurriculumPart2.questionsForLanguageAndLevel(language.code, lvl).take(2)
        }
    }
    var qIndex by remember(language.code) { mutableIntStateOf(0) }
    var selectedOpt by remember(qIndex, language.code) { mutableIntStateOf(-1) }
    val results = remember(language.code) { mutableStateListOf<Boolean>() }
    var evaluatedLevel by remember(language.code) { mutableStateOf(CefrLevel.A1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Top Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "LinguiCore • Vstupní rozřazení",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${language.flag} ${language.code}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedContent(
                targetState = stage,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                label = "placement_stage"
            ) { currentStage ->
                when (currentStage) {
                    PlacementStage.INTRO -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = SoftOrganicShape,
                                tonalElevation = 3.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Kde začneme s jazykem ${language.czechName}?",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Krátký vstupní test určí tvou reálnou úroveň (A1–C2). Již zvládnuté lekce ti automaticky přesuneme do Opakování, abys nemusel začínat zbytečně od nuly.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TargetLanguage.entries.forEach { lang ->
                                            val active = lang == language
                                            Surface(
                                                color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = CircleShape,
                                                border = if (active) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                                onClick = { onSelectLanguage(lang) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(42.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${lang.flag} ${lang.code}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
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
                                    onClick = {
                                        qIndex = 0
                                        selectedOpt = -1
                                        results.clear()
                                        stage = PlacementStage.QUIZ
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("start_placement_test_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Spustit vstupní test (${diagnosticQuestions.size} otázek)")
                                }

                                OutlinedButton(
                                    onClick = { onCompletePlacement(CefrLevel.A1) },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("skip_placement_beginner_button")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Začínám úplně od nuly (A1)")
                                }
                            }
                        }
                    }

                    PlacementStage.QUIZ -> {
                        val q = diagnosticQuestions[qIndex.coerceIn(0, diagnosticQuestions.lastIndex)]
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = PebbleCardShape,
                            tonalElevation = 3.dp,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Otázka ${qIndex + 1} z ${diagnosticQuestions.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = "Úroveň ${q.level.code}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { (qIndex + 1f) / diagnosticQuestions.size.coerceAtLeast(1) },
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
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
                                    q.options.forEachIndexed { idx, opt ->
                                        val isPicked = selectedOpt == idx
                                        Surface(
                                            color = if (isPicked) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = CircleShape,
                                            border = BorderStroke(
                                                width = if (isPicked) 2.dp else 1.dp,
                                                color = if (isPicked) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                            ),
                                            onClick = { selectedOpt = idx },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("placement_opt_$idx")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.CenterStart,
                                                modifier = Modifier.padding(horizontal = 18.dp)
                                            ) {
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium
                                                )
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
                                            evaluatedLevel = evaluatePlacementLevel(diagnosticQuestions, results)
                                            stage = PlacementStage.SUMMARY
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Ukončit dřív")
                                    }
                                    Button(
                                        enabled = selectedOpt >= 0,
                                        onClick = {
                                            results.add(selectedOpt == q.correctIndex)
                                            if (qIndex + 1 < diagnosticQuestions.size) {
                                                qIndex++
                                                selectedOpt = -1
                                            } else {
                                                evaluatedLevel = evaluatePlacementLevel(diagnosticQuestions, results)
                                                stage = PlacementStage.SUMMARY
                                            }
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("placement_next_button")
                                    ) {
                                        Text(
                                            if (qIndex + 1 < diagnosticQuestions.size) "Další" else "Vyhodnotit test"
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    PlacementStage.SUMMARY -> {
                        val correctTotal = results.count { it }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = SoftOrganicShape,
                            tonalElevation = 4.dp,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        text = "Tvá doporučená úroveň: ${evaluatedLevel.code}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${evaluatedLevel.czechTitle} • správně $correctTotal/${results.size.coerceAtLeast(1)} odpovědí",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = evaluatedLevel.canDoCs,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    if (evaluatedLevel != CefrLevel.A1) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Lekce nižších úrovní než ${evaluatedLevel.code} jsme ti označili jako zvládnuté a najdeš je kdykoli v záložce Opakování.",
                                                style = MaterialTheme.typography.bodySmall,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    onClick = { onCompletePlacement(evaluatedLevel) },
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("placement_finish_button")
                                ) {
                                    Text("Zahájit výuku na úrovni ${evaluatedLevel.code}")
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
