package com.shadowhokageforge.repvault.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricGrid2x2
import com.shadowhokageforge.repvault.ui.components.PercentBar
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun WorkoutDetailRoute(workoutId: String, onBack: () -> Unit, onEdit: (String) -> Unit) {
    val viewModel = appViewModel { it.workoutDetailViewModel(workoutId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    WorkoutDetailScreen(state = state, onBack = onBack, onEdit = { onEdit(workoutId) })
}

@Composable
fun WorkoutDetailScreen(state: WorkoutDetailUiState, onBack: () -> Unit, onEdit: () -> Unit) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = "Workout",
            onLeftClick = onBack,
            leftText = "‹ Back",
            leftEmphasized = true,
            onRightClick = onEdit,
            rightText = "Edit",
        )
        if (state.loading) return@Column
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    Text(text = state.timestampLabel, style = RepVaultTheme.typography.monoMeta, color = colors.textMuted)
                    Text(
                        text = state.title,
                        style = RepVaultTheme.typography.detailTitle,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    if (state.description.isNotBlank()) {
                        Text(
                            text = state.description,
                            style = RepVaultTheme.typography.bodyLoose,
                            color = colors.textBody,
                            modifier = Modifier.padding(top = 7.dp),
                        )
                    }
                }
            }
            item {
                MetricGrid2x2(
                    cells = listOf(
                        MetricCellData("Duration", state.duration),
                        MetricCellData("Volume", state.volume),
                        MetricCellData("Sets", state.setCount.toString()),
                        MetricCellData("Records", state.records.toString(), colors.statusWarmup),
                    ),
                )
            }
            item {
                DarkCard(shape = RepVaultTheme.shapes.largeCard, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SectionLabel(text = "Muscle Split", modifier = Modifier.padding(bottom = 12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.muscleSplit.forEachIndexed { index, slice ->
                                PercentBar(slice = slice, index = index)
                            }
                        }
                    }
                }
            }
            items(state.exercises) { exercise ->
                ExerciseDetailCard(exercise)
            }
        }
    }
}

@Composable
private fun ExerciseDetailCard(exercise: DetailExerciseData) {
    val colors = RepVaultTheme.colors
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Text(text = exercise.name, style = RepVaultTheme.typography.exerciseTitle, color = colors.accentLight)
            Text(
                text = exercise.muscle.uppercase(),
                style = RepVaultTheme.typography.monoLabel,
                color = colors.textDim,
                modifier = Modifier.padding(top = 2.dp),
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 11.dp)) {
                Text(text = "SET", style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.padding(end = 10.dp))
                Text(text = exercise.columnHeader, style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            exercise.rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.tag,
                        style = RepVaultTheme.typography.monoValue.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                        color = tagColor(row.status),
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    Text(
                        text = row.value,
                        style = RepVaultTheme.typography.monoValue,
                        color = colors.textValue,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = row.meta,
                        style = RepVaultTheme.typography.monoMeta,
                        color = if (row.isPr) colors.statusWarmup else colors.textVeryDim,
                    )
                }
            }
        }
    }
}

@Composable
private fun tagColor(status: com.shadowhokageforge.repvault.domain.model.SetStatus): androidx.compose.ui.graphics.Color {
    val colors = RepVaultTheme.colors
    return when (status) {
        com.shadowhokageforge.repvault.domain.model.SetStatus.NORMAL -> colors.textNeutral
        com.shadowhokageforge.repvault.domain.model.SetStatus.WARMUP -> colors.statusWarmup
        com.shadowhokageforge.repvault.domain.model.SetStatus.FAILURE -> colors.statusFailure
        com.shadowhokageforge.repvault.domain.model.SetStatus.DROP -> colors.statusDrop
    }
}
