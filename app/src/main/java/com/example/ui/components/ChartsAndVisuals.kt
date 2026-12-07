package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyProgressPoint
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
    val animatedFraction by animateFloatAsState(
        targetValue = percent.coerceIn(0, 100) / 100f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "readiness_sweep"
    )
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
            if (animatedFraction > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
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
        Triple("Časy a slovesa", (progress?.grammarTenseScore ?: 0L).toInt(), CyanElectric),
        Triple("Členy a rody", (progress?.grammarArticlesScore ?: 0L).toInt(), EmeraldSuccess),
        Triple("Předložky", (progress?.grammarPrepositionsScore ?: 0L).toInt(), AmberGold),
        Triple("Podmínkové věty", (progress?.grammarConditionalsScore ?: 0L).toInt(), VioletAccent),
        Triple("Fráze a idiomy", (progress?.grammarPhrasalScore ?: 0L).toInt(), MaterialTheme.colorScheme.primary)
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = SoftOrganicShape,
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
                val animatedBar by animateFloatAsState(
                    targetValue = (score / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    label = "bar_$label"
                )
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
                        progress = { animatedBar },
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
    dailyPoints: List<DailyProgressPoint>,
    modifier: Modifier = Modifier
) {
    val vocab = (progress?.vocabScore ?: 0L).toInt()
    val listen = (progress?.listeningScore ?: 0L).toInt()
    val speak = (progress?.speakingScore ?: 0L).toInt()

    val points = dailyPoints.ifEmpty {
        listOf(
            DailyProgressPoint(
                epochDay = System.currentTimeMillis() / 86_400_000L,
                dateLabel = "Dnes",
                xpEarned = 0,
                overallPercent = ((vocab + listen + speak) / 3).coerceIn(0, 100)
            )
        )
    }

    val lineColor = MaterialTheme.colorScheme.primary
    val dotInnerColor = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = PebbleCardShape,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Vývoj pokroku podle data (max. 7 dní)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Slovní zásoba $vocab % • Poslech $listen % • Mluvení $speak %",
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
                val padX = 18f
                val usableW = (w - padX * 2).coerceAtLeast(1f)
                for (step in 1..3) {
                    val y = h * (step / 4f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }

                if (points.size == 1) {
                    val v = points.first().overallPercent.toFloat()
                    val x = padX + 12f
                    val y = h - (v / 100f) * (h - 24f) - 12f
                    drawCircle(color = lineColor.copy(alpha = 0.22f), radius = 16f, center = Offset(x, y))
                    drawCircle(color = lineColor, radius = 8f, center = Offset(x, y))
                    drawCircle(color = dotInnerColor, radius = 4f, center = Offset(x, y))
                } else {
                    val stepX = usableW / (points.size - 1).coerceAtLeast(1)
                    val path = Path()
                    points.forEachIndexed { idx, pt ->
                        val x = padX + idx * stepX
                        val y = h - (pt.overallPercent / 100f) * (h - 24f) - 12f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    points.forEachIndexed { idx, pt ->
                        val x = padX + idx * stepX
                        val y = h - (pt.overallPercent / 100f) * (h - 24f) - 12f
                        drawCircle(color = lineColor, radius = 7f, center = Offset(x, y))
                        drawCircle(color = dotInnerColor, radius = 3.5f, center = Offset(x, y))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (points.size == 1) Arrangement.Start else Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    Text(
                        text = "${pt.dateLabel} (${pt.overallPercent}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (points.size <= 1) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Začínáš od prvního dne (${points.first().dateLabel}). Další dny se přidají automaticky podle skutečného studia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
