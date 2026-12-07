package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.LessonCheckpoint
import com.example.data.model.LearningMode
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.seed.CurriculumPart1
import com.example.ui.DashboardUiModel
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.ReadinessRing
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    model: DashboardUiModel,
    savedCheckpoint: LessonCheckpoint? = null,
    hasApiKey: Boolean = true,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onSelectEnvironment: (StudyEnvironment) -> Unit,
    onOpenLearningMode: (LearningMode) -> Unit,
    onOpenUnit: (String) -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenExam: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var langMenuExpanded by remember { mutableStateOf(false) }
    var showRequirementsSheet by remember { mutableStateOf(false) }
    var showPathSheet by remember { mutableStateOf(false) }

    val currentEnv = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
    val currentLevel = model.readiness.currentLevel
    val units = remember(model.activeLanguage.code) {
        CurriculumPart1.lessonUnitsForLanguage(model.activeLanguage.code)
    }
    val masteryByUnit = remember(model.unitMastery) {
        model.unitMastery.associateBy { it.unitId }
    }
    val hasStartedLearning = remember(model.unitMastery, model.activeProgress, savedCheckpoint) {
        model.unitMastery.any { it.completedCount > 0 || it.mistakeCount > 0 } ||
            (model.activeProgress?.xp ?: 0L) > 0L ||
            (savedCheckpoint != null && (savedCheckpoint.wordIndex > 0 || savedCheckpoint.sentenceIndex > 0 || savedCheckpoint.stageName != "INTRO_WORDS"))
    }
    val nextRecommendedUnit = remember(units, masteryByUnit, currentLevel.code, savedCheckpoint?.unitId) {
        val resumedUnit = savedCheckpoint?.unitId?.let { id -> units.firstOrNull { it.id == id } }
        resumedUnit
            ?: units.firstOrNull { (masteryByUnit[it.id]?.mistakeCount ?: 0) > 0 }
            ?: units.firstOrNull {
                it.level.ordinal >= currentLevel.ordinal && (masteryByUnit[it.id]?.completedCount ?: 0) == 0
            }
            ?: units.firstOrNull { (masteryByUnit[it.id]?.completedCount ?: 0) == 0 }
            ?: units.firstOrNull()
    }
    val prog = model.activeProgress
    val grammarAvg = if (prog != null) {
        ((prog.grammarTenseScore + prog.grammarArticlesScore + prog.grammarPrepositionsScore +
            prog.grammarConditionalsScore + prog.grammarPhrasalScore) / 5.0).roundToInt()
    } else 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val extremeTinyHeight = maxHeight < 500.dp
        val compactHeight = maxHeight < 650.dp
        val baseModifier = if (extremeTinyHeight) {
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp)
        } else {
            Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        }

        Column(
            modifier = baseModifier,
            verticalArrangement = if (extremeTinyHeight) Arrangement.spacedBy(10.dp) else Arrangement.SpaceBetween
        ) {
            // 1. Clean Top Header: Language switcher on left + Streak, XP, Stats & Settings on right (no redundant 3-dots menu)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable { langMenuExpanded = true }
                            .testTag("language_selector_menu")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = model.activeLanguage.flag, style = MaterialTheme.typography.titleMedium)
                            Column {
                                Text(
                                    text = model.activeLanguage.czechName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Úroveň ${currentLevel.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Vybrat jazyk", modifier = Modifier.size(18.dp))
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                    IconButton(
                        onClick = onOpenStats,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("home_open_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = "Pokrok a statistiky",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("home_open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Profil a nastavení",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 2. Clean Readiness Card: Level summary + 4 compact skill bars
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = SoftOrganicShape,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (compactHeight) 11.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ReadinessRing(
                            percent = model.readiness.overallPercent,
                            levelLabel = currentLevel.code
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${currentLevel.code} • ${currentLevel.czechTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentLevel.realWorldExamCs,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (model.readiness.missingRequirementsCs.isNotEmpty()) {
                                Surface(
                                    color = AmberGold.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .clickable { showRequirementsSheet = true }
                                ) {
                                    Text(
                                        text = "Požadavky ke zkoušce (${model.readiness.missingRequirementsCs.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AmberGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniSkillMeter("Slovní zásoba", (prog?.vocabScore ?: 0L).toInt(), Modifier.weight(1f))
                        MiniSkillMeter("Gramatika", grammarAvg, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniSkillMeter("Poslech", (prog?.listeningScore ?: 0L).toInt(), Modifier.weight(1f))
                        MiniSkillMeter("Mluvení", (prog?.speakingScore ?: 0L).toInt(), Modifier.weight(1f))
                    }
                }
            }

            // 3. Prominent Learning Hero Card: "Zahájit výuku" on start, "Pokračovat" later
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = PebbleCardShape,
                tonalElevation = 4.dp,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (compactHeight) 12.dp else 15.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = if (!hasStartedLearning) {
                                    "První krok • ${currentLevel.code}"
                                } else {
                                    "Navazující krok • Lekce ${nextRecommendedUnit?.lessonNumber ?: 1}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        TextButton(
                            onClick = { showPathSheet = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Celá stezka", maxLines = 1)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = nextRecommendedUnit?.titleCs ?: "Plynulá stezka A1–C2",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (!hasStartedLearning) {
                                "Začni od úplných základů — slovíčka, poslech i výklad přehledně krok za krokem."
                            } else {
                                nextRecommendedUnit?.subtitleCs ?: "Pokračuj přesně tam, kde jsi přestal."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // High-contrast Primary CTA Button
                    Button(
                        onClick = {
                            if (nextRecommendedUnit != null) {
                                onOpenUnit(nextRecommendedUnit.id)
                            } else {
                                onOpenLearningMode(LearningMode.GUIDED)
                            }
                        },
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("quick_start_srs_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (!hasStartedLearning) {
                                "Zahájit výuku"
                            } else {
                                nextRecommendedUnit?.let { "Pokračovat: L${it.lessonNumber}" } ?: "Pokračovat ve výuce"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onOpenExam,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("level_exam_button")
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Zkouška ${currentLevel.code}", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val quickModes = listOf(
                                LearningMode.FLASHCARDS,
                                LearningMode.QUIZ,
                                LearningMode.LISTENING,
                                LearningMode.GRAMMAR,
                                LearningMode.PRONUNCIATION,
                                LearningMode.DIALOGUE
                            )
                            items(quickModes) { mode ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                    shape = CircleShape,
                                    modifier = Modifier.clickable { onOpenLearningMode(mode) }
                                ) {
                                    Text(
                                        text = mode.czechTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Clean AI Tutor Footer Card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = SoftOrganicShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(if (compactHeight) 10.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (currentEnv.avatarRes != null) {
                            Image(
                                painter = painterResource(id = currentEnv.avatarRes),
                                contentDescription = currentEnv.tutorName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Tutor • ${currentEnv.tutorName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hasApiKey) {
                                    "Hlasová i Live konverzace (${model.activeLanguage.czechName})"
                                } else {
                                    "Zamčeno — vyžaduje vlastní API klíč v menu"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = if (hasApiKey) onOpenAiTutor else onOpenSettings,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("open_ai_tutor_button")
                        ) {
                            Icon(
                                imageVector = if (hasApiKey) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (hasApiKey) "Mluvit" else "Nastavit", maxLines = 1)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StudyEnvironment.entries) { env ->
                            val selected = env == currentEnv
                            Surface(
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape,
                                modifier = Modifier
                                    .clickable { onSelectEnvironment(env) }
                                    .testTag("home_select_tutor_${env.code.lowercase()}")
                            ) {
                                Text(
                                    text = env.shortName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRequirementsSheet) {
        ModalBottomSheet(onDismissRequest = { showRequirementsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = AmberGold)
                    Text(
                        text = "Požadavky ke zkoušce ${currentLevel.code}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                model.readiness.missingRequirementsCs.forEach { req ->
                    Text("• $req", style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showPathSheet) {
        ModalBottomSheet(onDismissRequest = { showPathSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Vzdělávací stezka A1 → C2 (${model.activeLanguage.czechName})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(units, key = { it.id }) { unit ->
                        val mastery = masteryByUnit[unit.id]
                        val completed = (mastery?.completedCount ?: 0) > 0
                        val mistakes = mastery?.mistakeCount ?: 0
                        Surface(
                            color = if (unit.id == nextRecommendedUnit?.id) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showPathSheet = false
                                    onOpenUnit(unit.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                when {
                                    mistakes > 0 -> Icon(Icons.Filled.Replay, contentDescription = null, tint = AmberGold)
                                    completed -> Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    else -> Text(
                                        text = unit.level.code,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(unit.titleCs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = unit.subtitleCs,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSkillMeter(label: String, score: Int, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${score.coerceIn(0, 100)} %",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { (score / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                strokeCap = StrokeCap.Round,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
private fun StatBadge(icon: ImageVector, value: String, tint: Color) {
    val pulse = rememberInfiniteTransition(label = "badge_pulse").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = CircleShape,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(15.dp)
                    .graphicsLayer {
                        scaleX = pulse.value
                        scaleY = pulse.value
                    }
            )
            Text(text = value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}
