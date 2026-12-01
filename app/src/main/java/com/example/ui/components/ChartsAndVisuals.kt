package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LanguageProgressDoc
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.VioletAccent

@Composable
fun ReadinessRing(
    percent: Int,
    levelLabel: String,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val arcColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier.size(104.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(104.dp)) {
            val stroke = 10.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * (percent.coerceIn(0, 100) / 100f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = levelLabel,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "$percent %",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GrammarBreakdownCard(
    progress: LanguageProgressDoc?,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        Triple("Časy a slovesa", (progress?.grammarTenseScore ?: 25L).toInt(), CyanElectric),
        Triple("Členy a rody", (progress?.grammarArticlesScore ?: 25L).toInt(), EmeraldSuccess),
        Triple("Předložky", (progress?.grammarPrepositionsScore ?: 25L).toInt(), AmberGold),
        Triple("Podmínkové věty", (progress?.grammarConditionalsScore ?: 15L).toInt(), VioletAccent),
        Triple("Fráze a idiomy", (progress?.grammarPhrasalScore ?: 20L).toInt(), MaterialTheme.colorScheme.primary)
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Úspěšnost v gramatických oblastech",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            rows.forEach { (label, score, color) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$score %",
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (score / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = color,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun SkillTrendChartCard(
    progress: LanguageProgressDoc?,
    modifier: Modifier = Modifier
) {
    val vocab = (progress?.vocabScore ?: 30L).toFloat()
    val listen = (progress?.listeningScore ?: 25L).toFloat()
    val speak = (progress?.speakingScore ?: 25L).toFloat()
    val grammar = ((
        (progress?.grammarTenseScore ?: 25L) +
            (progress?.grammarArticlesScore ?: 25L) +
            (progress?.grammarPrepositionsScore ?: 25L)
        ) / 3f)

    val points = listOf(
        "Po" to (vocab * 0.72f).coerceIn(10f, 100f),
        "Út" to (vocab * 0.80f).coerceIn(10f, 100f),
        "St" to (listen * 0.90f).coerceIn(10f, 100f),
        "Čt" to (grammar * 0.95f).coerceIn(10f, 100f),
        "Pá" to ((vocab + speak) / 2f).coerceIn(10f, 100f),
        "So" to ((vocab + listen + speak) / 3f).coerceIn(10f, 100f),
        "Ne" to ((vocab + grammar + listen + speak) / 4f).coerceIn(10f, 100f)
    )
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Vývoj dovedností a plynulosti",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Slovní zásoba ${vocab.toInt()}% • Poslech ${listen.toInt()}% • Mluvení ${speak.toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val w = size.width
                val h = size.height
                for (step in 1..3) {
                    val y = h * (step / 4f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }
                val stepX = w / (points.size - 1).coerceAtLeast(1)
                val path = Path()
                points.forEachIndexed { idx, (_, value) ->
                    val x = idx * stepX
                    val y = h - (value / 100f) * (h - 16f) - 8f
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                points.forEachIndexed { idx, (_, value) ->
                    val x = idx * stepX
                    val y = h - (value / 100f) * (h - 16f) - 8f
                    drawCircle(color = lineColor, radius = 7f, center = Offset(x, y))
                    drawCircle(color = Color(0xFF0A0F1C), radius = 3.5f, center = Offset(x, y))
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { (day, _) ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
