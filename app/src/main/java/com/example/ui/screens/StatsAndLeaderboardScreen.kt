package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LevelCertificateDoc
import com.example.data.model.TargetLanguage
import com.example.ui.DashboardUiModel
import com.example.ui.components.GrammarBreakdownCard
import com.example.ui.components.ReadinessRing
import com.example.ui.components.SkillTrendChartCard
import com.example.ui.theme.AmberGold

@Composable
fun StatsAndLeaderboardScreen(
    model: DashboardUiModel,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onOpenCertificate: (LevelCertificateDoc) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var inspectedLang by remember(model.activeLanguage) { mutableStateOf(model.activeLanguage) }

    val inspectedProg = model.allProgress.firstOrNull { it.languageCode == inspectedLang.code }
    val avgScore = if (inspectedProg != null) {
        ((inspectedProg.vocabScore + inspectedProg.listeningScore + inspectedProg.speakingScore) / 3).toInt()
    } else 25

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Statistiky a certifikáty") }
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hodnocení podle jazyka",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (model.profile.socialShareEnabled) {
                            OutlinedButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "V aplikaci Linguicore studuji ${inspectedLang.czechName} na úrovni ${inspectedProg?.currentLevel ?: "A1"} a mám celkem ${model.profile.xp} XP!"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Sdílet pokrok"))
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Sdílet")
                            }
                        }
                    }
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
                                label = { Text("${lang.flag} ${lang.code}") }
                            )
                        }
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ReadinessRing(
                                percent = avgScore,
                                levelLabel = inspectedProg?.currentLevel ?: "A1"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${inspectedLang.flag} ${inspectedLang.czechName}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "XP v jazyce: ${inspectedProg?.xp ?: 0} • Zvládnutá slova: ${inspectedProg?.wordsMastered ?: 0}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Adaptivní tempo: ${"%.2fx".format(inspectedProg?.adaptiveDifficulty ?: 1.0)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item {
                    SkillTrendChartCard(progress = inspectedProg)
                }

                item {
                    GrammarBreakdownCard(progress = inspectedProg)
                }

                item {
                    Text(
                        text = "Získané digitální certifikáty",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                val langCerts = model.certificates.filter { it.languageCode == inspectedLang.code }
                if (langCerts.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Zatím žádný certifikát pro jazyk ${inspectedLang.czechName}. Splň souhrnnou zkoušku na hlavní obrazovce!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(langCerts, key = { it.id }) { cert ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenCertificate(cert) }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AmberGold)
                                    Column {
                                        Text("Certifikát ${cert.languageCode} • ${cert.level}", fontWeight = FontWeight.Bold)
                                        Text("${cert.certificateCode} • ${cert.issuedDateLabel}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text("${cert.scorePercent} %", color = AmberGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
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
                        shape = RoundedCornerShape(18.dp),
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
                        shape = RoundedCornerShape(16.dp),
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
