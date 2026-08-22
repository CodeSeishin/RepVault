package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = RepVaultTheme.typography.monoSectionLabel,
        color = RepVaultTheme.colors.textDim,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

data class MetricCellData(val label: String, val value: String, val color: Color = Color.Unspecified)

@Composable
fun MetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = RepVaultTheme.colors.textPrimary,
    valueStyle: TextStyle = RepVaultTheme.typography.monoMetricSm,
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = RepVaultTheme.typography.monoLabel,
            color = RepVaultTheme.colors.textDim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = valueStyle,
            color = if (valueColor == Color.Unspecified) RepVaultTheme.colors.textPrimary else valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Row of equal-weight metric cells - History's 3-column TIME/VOLUME/PRs row. */
@Composable
fun MetricRow(
    cells: List<MetricCellData>,
    modifier: Modifier = Modifier,
    valueStyle: TextStyle = RepVaultTheme.typography.monoMetricSm,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        cells.forEach { cell ->
            MetricCell(
                label = cell.label, value = cell.value, valueColor = cell.color, valueStyle = valueStyle,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 2x2 metric grid, each cell in its own card - Workout Detail's DURATION/VOLUME/SETS/RECORDS. */
@Composable
fun MetricGrid2x2(cells: List<MetricCellData>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        cells.chunked(2).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) Spacer(Modifier.height(9.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { cell ->
                    DarkCard(modifier = Modifier.weight(1f), shape = RepVaultTheme.shapes.metricCard) {
                        MetricCell(
                            label = cell.label, value = cell.value, valueColor = cell.color,
                            valueStyle = RepVaultTheme.typography.monoMetricLg,
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}
