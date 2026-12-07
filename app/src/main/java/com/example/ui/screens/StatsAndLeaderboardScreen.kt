package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.TargetLanguage
import com.example.data.seed.CurriculumPart1
import com.example.ui.DashboardUiModel
import com.example.ui.components.GrammarBreakdownCard
import com.example.ui.components.PebbleCardShape
import com.example.ui.components.ReadinessRing
import com.example.ui.components.SkillTrendChartCard
import com.example.ui.components.SoftOrganicShape
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsAndLeaderboardScreen(
    model: DashboardUiModel,
    onSelectLanguage: (TargetLanguage) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectedLang by remember(model.activeLanguage) { mutableStateOf(model.activeLanguage) }

    val inspectedProg = model.allProgress.firstOrNull { it.languageCode == inspectedLang.code }
    val inspectedCefr = CefrLevel.fromCode(inspectedProg?.currentLevel)
    val grammarAvg = if (inspectedProg != null) {
        ((inspectedProg.grammarTenseScore + inspectedProg.grammarArticlesScore +
            inspectedProg.grammarPrepositionsScore + inspectedProg.grammarConditionalsScore +
            inspectedProg.grammarPhrasalScore) / 5.0)
    } else 0.0
    val avgScore = if (inspectedProg != null) {
        (inspectedProg.vocabScore * 0.30 + grammarAvg * 0.30 +
            inspectedProg.listeningScore * 0.20 + inspectedProg.speakingScore * 0.20).toInt()
    } else 0
    val weakUnits = remember(inspectedLang.code, model.unitMastery) {
        val unitsById = CurriculumPart1.lessonUnitsForLanguage(inspectedLang.code).associateBy { it.id }
        model.unitMastery.filter { it.languageCode == inspectedLang.code && it.mistakeCount > 0 }
            .mapNotNull { m -> unitsById[m.unitId]?.let { it to m.mistakeCount } }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Statistiky jazyka") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Žebříček a výzvy") }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Hodnocení podle jazyka (CEFR A1–C2)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TargetLanguage.entries) { lang ->
                            FilterChip(
                                selected = lang == inspectedLang,
                                onClick = {
                                    inspectedLang = lang
                                    onSelectLanguage(lang)
                                },
                                shape = CircleShape,
                                label = { Text("${lang.flag} ${lang.code}") }
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = SoftOrganicShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ReadinessRing(
                                    percent = avgScore,
                                    levelLabel = inspectedCefr.code
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${inspectedLang.flag} ${inspectedLang.czechName}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${inspectedCefr.czechTitle} • ${inspectedProg?.wordsMastered ?: 0}/${inspectedCefr.targetVocabEstimate} slov",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = inspectedCefr.realWorldExamCs,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Text(
                                text = inspectedCefr.canDoCs,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CefrLevel.entries.forEach { lvl ->
                                    val reached = lvl.ordinal < inspectedCefr.ordinal
                                    val current = lvl == inspectedCefr
                                    Surface(
                                        color = when {
                                            current -> MaterialTheme.colorScheme.primary
                                            reached -> EmeraldSuccess.copy(alpha = 0.16f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = lvl.code,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                current -> MaterialTheme.colorScheme.onPrimary
                                                reached -> EmeraldSuccess
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (weakUnits.isNotEmpty()) {
                    item {
                        Surface(
                            color = AmberGold.copy(alpha = 0.12f),
                            shape = SoftOrganicShape,
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, tint = AmberGold)
                                    Text(
                                        text = "Oblasti vyžadující opakování",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                weakUnits.forEach { (unit, mistakes) ->
                                    Text(
                                        text = "• ${unit.titleCs} (${unit.level.code}) — $mistakes× zaváhání",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SkillTrendChartCard(
                        progress = inspectedProg,
                        dailyPoints = if (inspectedLang == model.activeLanguage) model.dailyTrend else emptyList()
                    )
                }

                item {
                    GrammarBreakdownCard(progress = inspectedProg)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = SoftOrganicShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(32.dp))
                            Column {
                                Text("Denní výzva", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Dokončeno výzev: ${model.profile.dailyChallengesCompleted} • Série: ${model.profile.streakDays} dní",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                itemsIndexed(model.leaderboard) { index, entry ->
                    val lang = TargetLanguage.fromCode(entry.activeLanguage)
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = PebbleCardShape,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index < 3) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text(entry.displayName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${lang.flag} ${lang.code} • Úroveň ${entry.currentLevel} • Série ${entry.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${entry.xp} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
