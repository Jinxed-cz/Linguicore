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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflinePackEntity
import com.example.data.model.CefrLevel
import com.example.data.model.LearningMode
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.ui.DashboardUiModel
import com.example.ui.components.ReadinessRing
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    model: DashboardUiModel,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onSelectEnvironment: (StudyEnvironment) -> Unit,
    onOpenLearningMode: (LearningMode) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenExam: () -> Unit,
    onDownloadPack: (TargetLanguage, CefrLevel) -> Unit,
    onRemovePack: (OfflinePackEntity) -> Unit
) {
    var langMenuExpanded by remember { mutableStateOf(false) }
    val currentEnv = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val currentLevel = model.readiness.currentLevel

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with Language Switcher Menu & Streak/XP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clickable { langMenuExpanded = true }
                            .testTag("language_selector_menu")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = model.activeLanguage.flag, style = MaterialTheme.typography.titleLarge)
                            Column {
                                Text(
                                    text = model.activeLanguage.czechName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Úroveň ${currentLevel.code} • Změnit jazyk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Vybrat jazyk")
                        }
                    }

                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false }
                    ) {
                        TargetLanguage.entries.forEach { lang ->
                            val langProg = model.allProgress.firstOrNull { it.languageCode == lang.code }
                            val lvl = langProg?.currentLevel ?: "A1"
                            val xp = langProg?.xp ?: 0L
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${lang.flag} ${lang.czechName}")
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = "$lvl • $xp XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                },
                                onClick = {
                                    langMenuExpanded = false
                                    onSelectLanguage(lang)
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBadge(
                        icon = Icons.Filled.LocalFireDepartment,
                        value = "${model.profile.streakDays}d",
                        tint = AmberGold
                    )
                    StatBadge(
                        icon = Icons.Filled.Bolt,
                        value = "${model.profile.xp}",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // CEFR Readiness & What's Missing for Next Level
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ReadinessRing(
                            percent = model.readiness.overallPercent,
                            levelLabel = currentLevel.code
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${model.activeLanguage.czechName}: ${currentLevel.czechTitle}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            val diff = model.activeProgress?.adaptiveDifficulty ?: 1.0
                            Text(
                                text = "Adaptivní obtížnost: ${String.format(Locale.US, "%.2fx", diff)} • ${model.activeProgress?.wordsMastered ?: 0} slov",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (model.readiness.nextLevel != null) {
                                Text(
                                    text = "Cíl: ${currentLevel.code} → ${model.readiness.nextLevel.code}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (model.readiness.missingRequirementsCs.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Co ještě chybí na další úroveň:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberGold
                                )
                                model.readiness.missingRequirementsCs.forEach { req ->
                                    Text(
                                        text = "• $req",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenLearningMode(LearningMode.FLASHCARDS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_start_srs_button")
                        ) {
                            Text("Opakovat slovíčka")
                        }
                        FilledTonalButton(
                            onClick = onOpenExam,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("level_exam_button")
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Zkouška ${currentLevel.code}")
                        }
                    }
                }
            }
        }

        // Switchable Learning Modes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Vyber si formu výuky",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = 3
                ) {
                    ModeTile(Icons.Filled.Style, "Kartičky SRS", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.FLASHCARDS)
                    }
                    ModeTile(Icons.Filled.Quiz, "Kvíz", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.QUIZ)
                    }
                    ModeTile(Icons.Filled.Headphones, "Poslech", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.LISTENING)
                    }
                    ModeTile(Icons.AutoMirrored.Filled.MenuBook, "Gramatika", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.GRAMMAR)
                    }
                    ModeTile(Icons.Filled.GraphicEq, "Výslovnost", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.PRONUNCIATION)
                    }
                    ModeTile(Icons.Filled.TheaterComedy, "Dialogy", Modifier.weight(1f)) {
                        onOpenLearningMode(LearningMode.DIALOGUE)
                    }
                }
            }
        }

        // AI Tutor & Environment Quick Picker
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Konverzace • ${currentEnv.tutorName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentEnv.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onOpenAiTutor,
                            modifier = Modifier.testTag("open_ai_tutor_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mluvit")
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudyEnvironment.entries) { env ->
                            val selected = env == currentEnv
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable { onSelectEnvironment(env) }
                            ) {
                                Text(
                                    text = env.czechTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offline Travel Packs
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = EmeraldSuccess)
                            Text(
                                text = "Offline lekce na cesty",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val packId = "${model.activeLanguage.code}_${currentLevel.code}"
                        val isDownloaded = model.offlinePacks.any { it.packId == packId }
                        if (!isDownloaded) {
                            OutlinedButton(
                                onClick = { onDownloadPack(model.activeLanguage, currentLevel) },
                                modifier = Modifier.testTag("download_offline_pack_button")
                            ) {
                                Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Stáhnout ${model.activeLanguage.code} ${currentLevel.code}")
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Staženo", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                            }
                        }
                    }

                    if (model.offlinePacks.isEmpty()) {
                        Text(
                            text = "Stáhni si balíček pro aktuální jazyk a úroveň, aby ses mohl učit i v letadle nebo bez signálu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        model.offlinePacks.forEach { pack ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${pack.titleCs} (${pack.wordCount} slovíček)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(onClick = { onRemovePack(pack) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Odebrat offline balíček")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(icon: ImageVector, value: String, tint: androidx.compose.ui.graphics.Color) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ModeTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        modifier = modifier
            .height(84.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    }
}
