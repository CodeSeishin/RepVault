package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.domain.model.ChartBar
import com.shadowhokageforge.repvault.domain.model.MuscleSplitSlice
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

private val splitPalette: List<@Composable () -> Color> = listOf(
    { RepVaultTheme.colors.accent }, { RepVaultTheme.colors.statusWarmup }, { RepVaultTheme.colors.statusDrop }, { RepVaultTheme.colors.statusPositive },
)

@Composable
fun PercentBar(slice: MuscleSplitSlice, index: Int, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    val fillColor = splitPalette[index % splitPalette.size]()
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = slice.muscle.label,
            style = RepVaultTheme.typography.pickerName.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, fontSize = 12.sp),
            color = colors.textSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(82.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 9.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(colors.inputSurface),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (slice.percent / 100f).coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(5.dp))
                    .background(fillColor),
            )
        }
        Text(
            text = "${slice.percent}%",
            style = RepVaultTheme.typography.monoValue.copy(fontSize = 11.sp),
            color = colors.textTertiary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(34.dp),
        )
    }
}

@Composable
fun TrainingBarChart(bars: List<ChartBar>, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp),
    ) {
        bars.forEach { bar ->
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .fillMaxHeight(fraction = (bar.percent / 100f).coerceIn(0.02f, 1f))
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(if (bar.isLatest) colors.accent else colors.chartBarIdle),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bar.label,
                    style = RepVaultTheme.typography.monoChartLabel,
                    color = colors.textVeryDim,
                )
            }
        }
    }
}

data class LinePoint(val label: String, val value: Double)

/**
 * Polyline chart for time-series data (issue #5 - exercise stats, and the weight-history screen).
 * `Charts.kt` previously only had bar/percent charts - this fills that gap. Handles 0 points
 * (empty-state text) and 1 point (a single dot, no line to draw between two things).
 */
@Composable
fun LineChart(points: List<LinePoint>, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            if (points.isEmpty()) {
                Text(
                    text = "No data yet",
                    style = RepVaultTheme.typography.monoChartLabel,
                    color = colors.textVeryDim,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                val lineColor = colors.accent
                val baselineColor = colors.chartBarIdle
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val topPad = 8.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val plotHeight = size.height - topPad - bottomPad
                    val maxV = points.maxOf { it.value }
                    val minV = points.minOf { it.value }
                    val range = (maxV - minV).takeIf { it > 0.0 } ?: 1.0

                    fun yFor(value: Double): Float {
                        val t = ((value - minV) / range).toFloat()
                        return topPad + plotHeight - (t * plotHeight)
                    }

                    drawLine(
                        color = baselineColor,
                        start = Offset(0f, size.height - bottomPad),
                        end = Offset(size.width, size.height - bottomPad),
                        strokeWidth = 1.dp.toPx(),
                    )

                    if (points.size == 1) {
                        drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(size.width / 2f, yFor(points[0].value)))
                    } else {
                        val stepX = size.width / (points.size - 1)
                        val path = Path()
                        points.forEachIndexed { i, p ->
                            val x = i * stepX
                            val y = yFor(p.value)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color = lineColor, style = Stroke(width = 2.dp.toPx()))
                        points.forEachIndexed { i, p ->
                            drawCircle(color = lineColor, radius = 3.dp.toPx(), center = Offset(i * stepX, yFor(p.value)))
                        }
                    }
                }
            }
        }
        if (points.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = points.first().label, style = RepVaultTheme.typography.monoChartLabel, color = colors.textVeryDim)
                if (points.size > 1) {
                    Text(text = points.last().label, style = RepVaultTheme.typography.monoChartLabel, color = colors.textVeryDim)
                }
            }
        }
    }
}
