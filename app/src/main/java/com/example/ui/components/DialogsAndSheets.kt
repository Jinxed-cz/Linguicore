package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.GrammarTopic
import com.example.data.model.TargetLanguage
import com.example.data.model.TeachingStyle
import com.example.data.seed.CurriculumPart2
import com.example.ui.UiState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess

@Composable
fun AbsenceRefresherDialog(
    language: TargetLanguage,
    onStartRefresher: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Vítej zpět po delší pauze!", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Už několik dní jsme se neviděli. Chceš si rychle zopakovat slovíčka z jazyka ${language.czechName}, aby se ti osvěžila paměť?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onStartRefresher) {
                Text("Rychlé opakování")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Později")
            }
        }
    )
}

@Composable
fun LevelExamDialog(
    language: TargetLanguage,
    level: CefrLevel,
    onDismiss: () -> Unit,
    onPassedExam: (Int) -> Unit
) {
    val questions = remember(language.code, level.code) {
        CurriculumPart2.questionsForLanguageAndLevel(language.code, level)
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var answerChecked by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    val missedTopics = remember { mutableStateListOf<GrammarTopic>() }
    var finished by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Zkouška úrovně ${language.flag} ${level.code} • ${level.czechTitle}",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Reálný standard: ${level.realWorldExamCs}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            if (!finished && currentIndex < questions.size) {
                val q = questions[currentIndex]
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Otázka ${currentIndex + 1} z ${questions.size} • ${q.topic.czechTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = q.promptCs, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = q.sentenceWithBlank,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    q.options.forEachIndexed { idx, opt ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !answerChecked) { selectedOpt = idx }
                        ) {
                            RadioButton(
                                selected = selectedOpt == idx,
                                enabled = !answerChecked,
                                onClick = { selectedOpt = idx }
                            )
                            Text(text = opt, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    if (answerChecked) {
                        val isOk = selectedOpt == q.correctIndex
                        Surface(
                            color = if (isOk) EmeraldSuccess.copy(alpha = 0.14f) else AmberGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isOk) "Správně!" else "Správná odpověď: ${q.options[q.correctIndex]}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOk) EmeraldSuccess else AmberGold
                                )
                                Text(
                                    text = q.explanationCs,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            } else {
                val score = if (questions.isEmpty()) 100 else ((correctCount * 100) / questions.size)
                val passed = score >= 75
                val distinctMissed = missedTopics.distinct()
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (passed) {
                            "Výborně! Zkouška ${level.code} splněna na $score %."
                        } else {
                            "Získal jsi $score % (pro spolehlivou připravenost k reálné zkoušce je potřeba min. 75 %)."
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (passed) EmeraldSuccess else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (passed) {
                            when {
                                level.nextLevel != null ->
                                    "Máš zvládnuté jádro úrovně ${level.code} (${level.realWorldExamCs}) a postupuješ na CEFR ${level.nextLevel}."
                                else ->
                                    "Zvládl jsi nejvyšší úroveň C2 — jsi připraven na úroveň rodilého mluvčího a zkoušku ${level.realWorldExamCs}!"
                            }
                        } else {
                            "Doporučujeme zopakovat problémová témata jiným stylem výuky a pak zkoušku zkusit znovu."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (distinctMissed.isNotEmpty()) {
                        Surface(
                            color = AmberGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Slabší oblasti z tohoto testu k zopakování:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold
                                )
                                distinctMissed.forEach { topic ->
                                    Text(
                                        text = "• ${topic.czechTitle}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!finished && currentIndex < questions.size) {
                Button(
                    enabled = selectedOpt >= 0,
                    onClick = {
                        if (!answerChecked) {
                            val currentQ = questions[currentIndex]
                            if (selectedOpt == currentQ.correctIndex) {
                                correctCount++
                            } else {
                                missedTopics.add(currentQ.topic)
                            }
                            answerChecked = true
                        } else {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOpt = -1
                                answerChecked = false
                            } else {
                                finished = true
                                val finalScore = ((correctCount * 100) / questions.size.coerceAtLeast(1))
                                if (finalScore >= 75) {
                                    onPassedExam(finalScore)
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        when {
                            !answerChecked -> "Zkontrolovat"
                            currentIndex + 1 < questions.size -> "Další otázka"
                            else -> "Vyhodnotit"
                        }
                    )
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Zavřít")
                }
            }
        },
        dismissButton = {
            if (!finished) {
                TextButton(onClick = onDismiss) {
                    Text("Zrušit")
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdaptiveExplanationDialog(
    conceptTitle: String,
    teachingStyle: TeachingStyle,
    explainState: UiState<String>?,
    onSelectStyleAndRetry: (TeachingStyle) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Jiný úhel výkladu", fontWeight = FontWeight.Bold)
                    Text(
                        text = conceptTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Vyber si styl, který ti nejlépe sedí:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TeachingStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == teachingStyle,
                            onClick = { onSelectStyleAndRetry(style) },
                            shape = CircleShape,
                            label = { Text(style.czechTitle) }
                        )
                    }
                }

                when (explainState) {
                    is UiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = "Připravuji srozumitelné vysvětlení na míru...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    is UiState.Success -> {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = explainState.data,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is UiState.Error -> {
                        Surface(
                            color = AmberGold.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = explainState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                OutlinedButton(
                                    onClick = { onSelectStyleAndRetry(teachingStyle) },
                                    shape = CircleShape
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Zkusit znovu")
                                }
                            }
                        }
                    }
                    null -> Unit
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Rozumím")
            }
        }
    )
}

@Composable
fun CustomImportDialog(
    language: TargetLanguage,
    onImportText: (String) -> Unit,
    onPickFile: () -> Unit,
    onDismiss: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import vlastního seznamu (${language.code})", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Vlož slovíčka po řádcích ve formátu:\nslovo ; český překlad ; příkladová věta",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("throttle ; plyn ; Twist the throttle gently.") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onPickFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Načíst ze souboru (.txt / .csv)")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = inputText.isNotBlank(),
                onClick = {
                    onImportText(inputText)
                    onDismiss()
                }
            ) {
                Text("Importovat")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Zrušit")
            }
        }
    )
}

@Composable
fun AboutAppDialog(
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val githubUrl = "https://github.com/Jinxed-cz/Linguicore/releases"
    val facebookUrl = "https://www.facebook.com/profile.php?id=61596804189573"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("O aplikaci", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "LinguiCore",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Verze 1.0",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Chytrá výuka jazyků od A1 po C2 s rozloženým opakováním, adaptivním vysvětlováním, offline balíčky a AI konverzací.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "Odkazy",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                AboutLinkRow(
                    icon = Icons.Filled.Code,
                    title = "GitHub (Releases)",
                    url = githubUrl,
                    tag = "about_github_link",
                    onClick = { runCatching { uriHandler.openUri(githubUrl) } }
                )

                AboutLinkRow(
                    icon = Icons.Filled.Public,
                    title = "Facebook",
                    url = facebookUrl,
                    tag = "about_facebook_link",
                    onClick = { runCatching { uriHandler.openUri(facebookUrl) } }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_about_dialog_button")
            ) {
                Text("Zavřít")
            }
        }
    )
}

@Composable
private fun AboutLinkRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    url: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Otevřít odkaz $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ApiKeyGuideDialog(
    onDismiss: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val aiStudioUrl = "https://aistudio.google.com/app/apikey"

    val steps = listOf(
        "1. Otevři Google AI Studio" to "Klepni na tlačítko níže nebo navštiv aistudio.google.com/app/apikey v prohlížeči.",
        "2. Přihlas se Google účtem" to "Použij svůj běžný Google účet. Při prvním otevření potvrď podmínky služby.",
        "3. Vytvoř nový API klíč" to "Klepni na modré tlačítko „Create API key“ a vyber výchozí nebo nový projekt.",
        "4. Zkopíruj a vlož klíč sem" to "Zkopíruj vygenerovaný klíč (obvykle začíná AIza...), vlož ho v Nastavení aplikace a klepni na „Ověřit a uložit klíč“."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Jak získat API klíč", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Každý uživatel si tak čerpá vlastní bezplatnou kvótu přímo ze svého Google účtu:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                steps.forEach { (stepTitle, stepBody) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stepBody,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tip: Základní tarif (Free tier) je zdarma bez nutnosti zadávat platební kartu. Klíč je uložený zašifrovaně pouze v paměti tvého telefonu.",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                OutlinedButton(
                    onClick = { runCatching { uriHandler.openUri(aiStudioUrl) } },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_aistudio_apikey_url_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Otevřít Google AI Studio")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_apikey_guide_button")
            ) {
                Text("Rozumím")
            }
        }
    )
}

@Composable
fun AiModeWelcomeDialog(
    onContinue: () -> Unit,
    onOpenApiKeyGuide: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinue,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Vítej v LinguiCore", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Aplikace funguje ve dvou režimech — můžeš se učit okamžitě i bez AI, nebo si AI funkce kdykoli odemknout vlastním klíčem:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Režim bez AI (zdarma a bez limitů)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                        Text(
                            text = "Všechny lekce, slovíčka, gramatika, opakování, hry, výslovnost i mluvení fungují přímo v telefonu bez účtu, bez klíče a bez jakýchkoli denních limitů.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Režim s vlastním Gemini API klíčem",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Zadáním vlastního bezplatného klíče v Nastavení odemkneš konverzačního AI tutora a chytré AI vysvětlení. Čerpáš jen svou osobní denní kvótu a aktuální spotřebu najdeš v Nastavení.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                modifier = Modifier.testTag("ai_mode_welcome_continue_button")
            ) {
                Text("Rozumím, začít")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onOpenApiKeyGuide,
                modifier = Modifier.testTag("ai_mode_welcome_guide_button")
            ) {
                Text("Jak získat API klíč")
            }
        }
    )
}

