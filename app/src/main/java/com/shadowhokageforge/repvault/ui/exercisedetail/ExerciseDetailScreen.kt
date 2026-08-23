package com.shadowhokageforge.repvault.ui.exercisedetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.calc.ExerciseStatMetric
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.LineChart
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricGrid2x2
import com.shadowhokageforge.repvault.ui.components.RangeTabs
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.components.SegmentedControl
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun ExerciseDetailRoute(exerciseId: Long, onBack: () -> Unit) {
    val viewModel = appViewModel { it.exerciseDetailViewModel(exerciseId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExerciseDetailScreen(
        state = state,
        onBack = onBack,
        onMetricChange = viewModel::setMetric,
        onRangeChange = viewModel::setRange,
    )
}

@Composable
fun ExerciseDetailScreen(
    state: ExerciseDetailUiState,
    onBack: () -> Unit,
    onMetricChange: (ExerciseStatMetric) -> Unit,
    onRangeChange: (ChartRange) -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(title = state.name.ifBlank { "Exercise" }, onLeftClick = onBack, leftText = "‹ Back", leftEmphasized = true)
        if (state.loading) return@Column
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(text = state.name, style = RepVaultTheme.typography.detailTitle, color = colors.textPrimary)
                    Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        MuscleTag(text = state.primaryMuscles)
                        if (state.secondaryMuscles.isNotBlank()) {
                            MuscleTag(text = state.secondaryMuscles, muted = true)
                        }
                    }
                }
            }
            item {
                DarkCard(shape = RepVaultTheme.shapes.largeCard, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 12.dp)) {
                        SegmentedControl(
                            options = listOf(ExerciseStatMetric.HEAVIEST_WEIGHT, ExerciseStatMetric.ONE_REP_MAX, ExerciseStatMetric.BEST_SET_VOLUME),
                            selected = state.metric,
                            onSelect = onMetricChange,
                            label = {
                                when (it) {
                                    ExerciseStatMetric.HEAVIEST_WEIGHT -> "Weight"
                                    ExerciseStatMetric.ONE_REP_MAX -> "1RM"
                                    ExerciseStatMetric.BEST_SET_VOLUME -> "Set Volume"
                                }
                            },
                        )
                        LineChart(points = state.chartPoints, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                        androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp))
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
                    SectionLabel(text = "Personal Records", modifier = Modifier.padding(bottom = 10.dp))
                    MetricGrid2x2(
                        cells = listOf(
                            MetricCellData("Heaviest Weight", state.heaviestWeightLabel),
                            MetricCellData("Best 1RM", state.bestOneRepMaxLabel),
                            MetricCellData("Best Set Volume", state.bestSetVolumeLabel),
                            MetricCellData("Best Session Volume", state.bestSessionVolumeLabel),
                        ),
                    )
                }
            }
            item {
                Column {
                    SectionLabel(text = "Set Records", modifier = Modifier.padding(bottom = 10.dp))
                    if (state.setRecords.isEmpty()) {
                        Text(text = "No completed sets yet.", style = RepVaultTheme.typography.body, color = colors.textMuted)
                    } else {
                        DarkCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                state.setRecords.forEachIndexed { index, row ->
                                    if (index > 0) {
                                        androidx.compose.foundation.layout.Box(
                                            modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(text = row.weightLabel, style = RepVaultTheme.typography.monoValue, color = colors.textValue)
                                        Text(text = row.repsLabel, style = RepVaultTheme.typography.monoMeta, color = colors.textMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuscleTag(text: String, muted: Boolean = false) {
    val colors = RepVaultTheme.colors
    val fg = if (muted) colors.textMuted else colors.accentLight
    val bg = if (muted) colors.controlSurface else colors.accentTintStrong
    Text(
        text = text.uppercase(),
        style = RepVaultTheme.typography.monoLabel,
        color = fg,
        modifier = Modifier
            .clip(RepVaultTheme.shapes.chipPill)
            .background(bg)
            .border(BorderStroke(1.dp, if (muted) colors.borderDefault else colors.accent), RepVaultTheme.shapes.chipPill)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
