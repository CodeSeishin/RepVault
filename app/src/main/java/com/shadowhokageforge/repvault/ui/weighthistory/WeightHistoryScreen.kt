package com.shadowhokageforge.repvault.ui.weighthistory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.LineChart
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.RangeTabs
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun WeightHistoryRoute(onBack: () -> Unit) {
    val viewModel = appViewModel { it.weightHistoryViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    WeightHistoryScreen(
        state = state,
        onBack = onBack,
        onRangeChange = viewModel::setRange,
        onLogInputChange = viewModel::setLogInput,
        onLog = viewModel::logWeight,
        onDelete = viewModel::deleteEntry,
    )
}

@Composable
fun WeightHistoryScreen(
    state: WeightHistoryUiState,
    onBack: () -> Unit,
    onRangeChange: (ChartRange) -> Unit,
    onLogInputChange: (String) -> Unit,
    onLog: () -> Unit,
    onDelete: (Long) -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(title = "Bodyweight", onLeftClick = onBack, leftText = "‹ Back", leftEmphasized = true)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                DarkCard(shape = RepVaultTheme.shapes.largeCard, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 12.dp)) {
                        LineChart(points = state.chartPoints, modifier = Modifier.padding(bottom = 12.dp))
                        RangeTabs(
                            options = listOf(ChartRange.THREE_MONTHS, ChartRange.ONE_YEAR, ChartRange.ALL_TIME),
                            selected = state.range,
                            onSelect = onRangeChange,
                            label = {
                                when (it) {
                                    ChartRange.THREE_MONTHS -> "3 months"
                                    ChartRange.ONE_YEAR -> "1 year"
                                    ChartRange.ALL_TIME -> "All time"
                                }
                            },
                        )
                    }
                }
            }
            item {
                Column {
                    SectionLabel(text = "Log weight", modifier = Modifier.padding(bottom = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RepVaultTheme.shapes.previewPanel)
                                .background(colors.cardSurface)
                                .border(BorderStroke(1.dp, colors.borderControl), RepVaultTheme.shapes.previewPanel)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            BasicTextField(
                                value = state.logInput,
                                onValueChange = onLogInputChange,
                                singleLine = true,
                                textStyle = RepVaultTheme.typography.nameInput.copy(color = colors.textPrimary),
                                cursorBrush = SolidColor(colors.accent),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (state.logInput.isEmpty()) {
                                        Text(text = state.unit.label, style = RepVaultTheme.typography.nameInput, color = colors.textVeryDim)
                                    }
                                    inner()
                                },
                            )
                        }
                        PrimaryButton(
                            text = "Log",
                            onClick = onLog,
                            enabled = state.logInput.toDoubleOrNull()?.let { it > 0 } == true,
                            fillWidth = false,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        )
                    }
                }
            }
            item { SectionLabel(text = "History") }
            items(state.entries, key = { it.id }) { entry ->
                WeightRow(entry = entry, onDelete = { onDelete(entry.id) })
            }
        }
    }
}

/** Right-to-left swipe reveals a "Delete" button that must be explicitly tapped - swiping alone
 * never deletes the entry (issue #10). Tapping the row while open closes it again without deleting. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeightRow(entry: WeightEntryRow, onDelete: () -> Unit) {
    val colors = RepVaultTheme.colors
    val scope = rememberCoroutineScope()
    val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { true })
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RepVaultTheme.shapes.previewPanel)
                    .background(colors.statusFailure)
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = "Delete",
                    style = RepVaultTheme.typography.buttonSmall,
                    color = colors.appSurface,
                    modifier = Modifier.semantics { contentDescription = "Delete weight entry" },
                )
            }
        },
    ) {
        DarkCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                        scope.launch { dismissState.reset() }
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = entry.dateLabel, style = RepVaultTheme.typography.body, color = colors.textMuted)
                Text(text = entry.weightLabel, style = RepVaultTheme.typography.monoValue, color = colors.textValue)
            }
        }
    }
}
