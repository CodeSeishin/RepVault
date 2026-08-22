package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Color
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
