package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EasterEggEvent
import com.example.data.model.EasterEggType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralError
import kotlinx.coroutines.delay

@Composable
fun EasterEggOverlay(
    event: EasterEggEvent?,
    onDismiss: () -> Unit
) {
    val progress = remember(event?.timestamp) { Animatable(0f) }

    LaunchedEffect(event?.timestamp) {
        if (event != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing))
            delay(2100)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut()
    ) {
        if (event != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            ) {
                when (event.type) {
                    EasterEggType.CRACK -> CrackOverlayCanvas(progress.value)
                    EasterEggType.EXPLOSION -> ExplosionOverlayCanvas(progress.value)
                    EasterEggType.MUSHROOM -> MushroomOverlayCanvas(progress.value)
                    EasterEggType.FUNNY_MISTAKE -> Unit
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp)
                ) {
                    Surface(
                        color = Color(0xEE0B101B),
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 8.dp,
                        shadowElevation = 12.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            when (event.type) {
                                EasterEggType.CRACK -> Color(0xFF38BDF8)
                                EasterEggType.EXPLOSION -> AmberGold
                                EasterEggType.MUSHROOM -> Color(0xFF34D399)
                                EasterEggType.FUNNY_MISTAKE -> CoralError
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (event.type) {
                                    EasterEggType.CRACK -> "💥 CRACK!"
                                    EasterEggType.EXPLOSION -> "☢️ BOOM!"
                                    EasterEggType.MUSHROOM -> "🍄 MUSHROOM POP!"
                                    EasterEggType.FUNNY_MISTAKE -> "😜 OOPS!"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = AmberGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = event.comment,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Klepnutím zavřeš",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrackOverlayCanvas(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * 0.55f
        val cy = size.height * 0.42f
        val branches = listOf(
            listOf(Offset(cx, cy), Offset(cx - 120f, cy - 160f), Offset(cx - 220f, cy - 420f), Offset(cx - 340f, 0f)),
            listOf(Offset(cx, cy), Offset(cx + 150f, cy - 140f), Offset(cx + 290f, cy - 310f), Offset(size.width, cy - 450f)),
            listOf(Offset(cx, cy), Offset(cx + 110f, cy + 190f), Offset(cx + 240f, cy + 460f), Offset(cx + 310f, size.height)),
            listOf(Offset(cx, cy), Offset(cx - 140f, cy + 150f), Offset(cx - 280f, cy + 380f), Offset(0f, cy + 520f)),
            listOf(Offset(cx, cy), Offset(cx - 40f, cy - 220f), Offset(cx + 25f, cy - 490f)),
            listOf(Offset(cx, cy), Offset(cx + 210f, cy + 20f), Offset(size.width, cy + 90f))
        )
        branches.forEach { pts ->
            val path = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                val maxIdx = ((pts.size - 1) * progress).toInt().coerceAtLeast(1)
                for (i in 1..maxIdx.coerceAtMost(pts.lastIndex)) {
                    lineTo(pts[i].x, pts[i].y)
                }
            }
            drawPath(path, color = Color(0xCCFFFFFF), style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawPath(path, color = Color(0xAA38BDF8), style = Stroke(width = 2.5f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun ExplosionOverlayCanvas(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val baseY = size.height * 0.85f
        val stemTopY = baseY - (size.height * 0.55f * progress)
        drawCircle(
            color = Color(0x55F97316),
            radius = size.width * 0.65f * progress,
            center = Offset(cx, size.height * 0.5f)
        )
        // Mushroom stem
        drawLine(
            color = Color(0xDD9CA3AF),
            start = Offset(cx, baseY),
            end = Offset(cx, stemTopY),
            strokeWidth = 70f * (0.5f + 0.5f * progress),
            cap = StrokeCap.Round
        )
        // Mushroom cloud cap
        drawCircle(
            color = Color(0xEEFB923C),
            radius = 190f * progress,
            center = Offset(cx, stemTopY)
        )
        drawCircle(
            color = Color(0xCCFACC15),
            radius = 120f * progress,
            center = Offset(cx - 70f * progress, stemTopY + 20f)
        )
        drawCircle(
            color = Color(0xCCEF4444),
            radius = 110f * progress,
            center = Offset(cx + 75f * progress, stemTopY + 15f)
        )
    }
}

@Composable
private fun MushroomOverlayCanvas(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x2210B981))
    ) {
        val offsets = listOf(0.12f, 0.28f, 0.45f, 0.64f, 0.82f)
        offsets.forEachIndexed { idx, xFraction ->
            val bounce = ((progress * 1.4f - idx * 0.1f).coerceIn(0f, 1f))
            Canvas(modifier = Modifier.fillMaxSize()) {
                val x = size.width * xFraction
                val y = size.height - (size.height * 0.34f * bounce) - ((idx % 2) * 90f)
                // Stem
                drawLine(
                    color = Color(0xFFFDE68A),
                    start = Offset(x, y + 60f),
                    end = Offset(x, y + 10f),
                    strokeWidth = 28f,
                    cap = StrokeCap.Round
                )
                // Cap
                drawCircle(
                    color = if (idx % 2 == 0) Color(0xFFEF4444) else Color(0xFFF59E0B),
                    radius = 48f,
                    center = Offset(x, y)
                )
                // White spots
                drawCircle(color = Color.White, radius = 9f, center = Offset(x - 16f, y - 10f))
                drawCircle(color = Color.White, radius = 7f, center = Offset(x + 18f, y - 6f))
            }
        }
    }
}
