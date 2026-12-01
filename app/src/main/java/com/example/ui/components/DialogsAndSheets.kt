package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.LevelCertificateDoc
import com.example.data.model.TargetLanguage
import com.example.data.seed.CurriculumPart1
import com.example.data.seed.CurriculumPart2
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HobbiesOnboardingDialog(
    initialHobbies: List<String>,
    onConfirm: (List<String>) -> Unit,
    onSkipAllCategories: () -> Unit
) {
    val selected = remember { mutableStateListOf<String>().apply { addAll(initialHobbies) } }

    AlertDialog(
        onDismissRequest = onSkipAllCategories,
        title = {
            Text("Přizpůsob si výuku koníčkům", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Vyber oblasti, které tě baví. Promítneme je do slovíček i konverzací. Když nic nevybereš, procvičíš všechna témata.",
                    style = MaterialTheme.typography.bodyMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurriculumPart1.availableHobbies.forEach { hobby ->
                        val isSelected = selected.contains(hobby)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selected.remove(hobby) else selected.add(hobby)
                            },
                            label = { Text(hobby) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected.toList()) },
                modifier = Modifier.testTag("save_hobbies_button")
            ) {
                Text("Uložit výběr")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onSkipAllCategories,
                modifier = Modifier.testTag("skip_hobbies_button")
            ) {
                Text("Všechny kategorie")
            }
        }
    )
}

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
                "Už několik dní jsme se neviděli. Chceš si rychle zopakovat získaná slovíčka z jazyka ${language.czechName}, aby se ti osvěžila paměť?",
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
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Souhrnná zkouška ${language.flag} ${level.code}",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (!finished && currentIndex < questions.size) {
                val q = questions[currentIndex]
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Otázka ${currentIndex + 1} z ${questions.size} (${q.topic.czechTitle})",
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
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedOpt == idx,
                                onClick = { selectedOpt = idx }
                            )
                            Text(text = opt, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            } else {
                val score = if (questions.isEmpty()) 100 else ((correctCount * 100) / questions.size)
                val passed = score >= 70
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (passed) "Gratulujeme! Zkouška splněna na $score %!" else "Získal jsi $score % (minimum je 70 %).",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (passed) EmeraldSuccess else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (passed) {
                            "Byl ti vystaven oficiální digitální certifikát pro úroveň ${level.code}."
                        } else {
                            "Procvič si ještě gramatiku a slovíčka a zkus zkoušku znovu."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            if (!finished && currentIndex < questions.size) {
                Button(
                    enabled = selectedOpt >= 0,
                    onClick = {
                        if (selectedOpt == questions[currentIndex].correctIndex) {
                            correctCount++
                        }
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                            selectedOpt = -1
                        } else {
                            finished = true
                            val finalScore = ((correctCount * 100) / questions.size.coerceAtLeast(1))
                            if (finalScore >= 70) {
                                onPassedExam(finalScore)
                            }
                        }
                    }
                ) {
                    Text(if (currentIndex + 1 < questions.size) "Další" else "Vyhodnotit")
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

@Composable
fun CertificateDetailDialog(
    cert: LevelCertificateDoc,
    socialShareEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lang = TargetLanguage.fromCode(cert.languageCode)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AmberGold)
                Text("Digitální certifikát", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${lang.flag} ${lang.czechName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberGold
                    )
                    Text(
                        text = "Úroveň CEFR ${cert.level}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Uděleno studentovi: ${cert.recipientName}",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Úspěšnost zkoušky: ${cert.scorePercent} %",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Kód: ${cert.certificateCode}\nVydáno: ${cert.issuedDateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            if (socialShareEnabled) {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Získal jsem digitální certifikát úrovně ${cert.level} (${lang.czechName}) v aplikaci Linguicore s úspěšností ${cert.scorePercent} %! (${cert.certificateCode})"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Sdílet certifikát"))
                    }
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Sdílet")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Zavřít")
                }
            }
        },
        dismissButton = {
            if (socialShareEnabled) {
                TextButton(onClick = onDismiss) {
                    Text("Zavřít")
                }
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
