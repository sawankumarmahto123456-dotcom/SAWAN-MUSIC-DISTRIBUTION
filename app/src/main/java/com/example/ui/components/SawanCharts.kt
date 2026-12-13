package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSawanColors

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun AnimatedSparklineChart(
    points: List<ChartPoint>,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    val ext = LocalSawanColors.current
    var played by remember(points) { mutableStateOf(false) }
    LaunchedEffect(points) { played = true }
    val progress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (animationsEnabled) tween(750, easing = FastOutSlowInEasing) else tween(0),
        label = "sparkline"
    )

    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                "No chart telemetry recorded yet",
                style = MaterialTheme.typography.bodySmall,
                color = ext.textMuted
            )
        }
        return
    }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
            val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width
            val coords = points.mapIndexed { idx, p ->
                val x = idx * stepX
                val y = size.height - ((p.value / maxVal) * (size.height * 0.84f)) - size.height * 0.08f
                Offset(x, y)
            }

            // Subtle grid lines
            for (g in 1..3) {
                val gy = size.height * (g / 4f)
                drawLine(
                    color = ext.cardBorder.copy(alpha = 0.35f),
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (coords.size >= 2) {
                val visibleCount = (coords.size * progress).toInt().coerceAtLeast(2).coerceAtMost(coords.size)
                val sub = coords.take(visibleCount)
                val linePath = Path().apply {
                    moveTo(sub.first().x, sub.first().y)
                    for (i in 1 until sub.size) {
                        val prev = sub[i - 1]
                        val curr = sub[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(sub.last().x, size.height)
                    lineTo(sub.first().x, size.height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(lineColor.copy(alpha = 0.34f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(lineColor, ext.gradientEnd)),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                sub.forEach { pt ->
                    drawCircle(color = lineColor, radius = 4.dp.toPx(), center = pt)
                    drawCircle(color = Color.White, radius = 1.8.dp.toPx(), center = pt)
                }
            } else {
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = coords.first())
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.take(6).forEach { p ->
                Text(
                    text = p.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnimatedBarChart(
    bars: List<ChartPoint>,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalSawanColors.current
    var played by remember(bars) { mutableStateOf(false) }
    LaunchedEffect(bars) { played = true }
    val progress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = if (animationsEnabled) tween(700, easing = FastOutSlowInEasing) else tween(0),
        label = "barchart"
    )
    if (bars.isEmpty()) {
        Box(modifier = modifier.height(120.dp), contentAlignment = Alignment.Center) {
            Text("No breakdown data available yet", style = MaterialTheme.typography.bodySmall, color = ext.textMuted)
        }
        return
    }
    val maxVal = (bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val slotWidth = size.width / bars.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.54f).coerceAtMost(36.dp.toPx())
            bars.forEachIndexed { idx, item ->
                val h = ((item.value / maxVal) * size.height * 0.88f) * progress
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                val y = size.height - h
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(ext.gradientStart, ext.gradientEnd)),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h.coerceAtLeast(4f)),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { b ->
                Text(
                    text = b.label.take(7),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted,
                    maxLines = 1
                )
            }
        }
    }
}
