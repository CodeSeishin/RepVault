package com.shadowhokageforge.hevyclone.ui.detail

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
import com.shadowhokageforge.hevyclone.di.appViewModel
import com.shadowhokageforge.hevyclone.ui.components.DarkCard
import com.shadowhokageforge.hevyclone.ui.components.MetricCellData
import com.shadowhokageforge.hevyclone.ui.components.MetricGrid2x2
import com.shadowhokageforge.hevyclone.ui.components.PercentBar
import com.shadowhokageforge.hevyclone.ui.components.SecondaryTopBar
import com.shadowhokageforge.hevyclone.ui.components.SectionLabel
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme

@Composable
fun WorkoutDetailRoute(workoutId: String, onBack: () -> Unit) {
    val viewModel = appViewModel { it.workoutDetailViewModel(workoutId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    WorkoutDetailScreen(state = state, onBack = onBack)
}

@Composable
fun WorkoutDetailScreen(state: WorkoutDetailUiState, onBack: () -> Unit) {
    val colors = HevyTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = "Workout",
            onLeftClick = onBack,
            leftText = "‹ Back",
            leftEmphasized = true,
            // [PROTOTYPE LIMITATION] Edit has no handler in the bundle - visually present only.
            onRightClick = {},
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
                    Text(text = state.timestampLabel, style = HevyTheme.typography.monoMeta, color = colors.textMuted)
                    Text(
                        text = state.title,
                        style = HevyTheme.typography.detailTitle,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    if (state.description.isNotBlank()) {
                        Text(
                            text = state.description,
                            style = HevyTheme.typography.bodyLoose,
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
                DarkCard(shape = HevyTheme.shapes.largeCard, modifier = Modifier.fillMaxWidth()) {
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
            item {
                com.shadowhokageforge.hevyclone.ui.components.SecondaryButton(
                    // [PROTOTYPE LIMITATION] no handler in the bundle - visually present only.
                    text = "Edit Workout Session",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = HevyTheme.shapes.card,
                )
            }
        }
    }
}

@Composable
private fun ExerciseDetailCard(exercise: DetailExerciseData) {
    val colors = HevyTheme.colors
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)) {
            Text(text = exercise.name, style = HevyTheme.typography.exerciseTitle, color = colors.accentLight)
            Text(
                text = exercise.muscle.uppercase(),
                style = HevyTheme.typography.monoLabel,
                color = colors.textDim,
                modifier = Modifier.padding(top = 2.dp),
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 11.dp)) {
                Text(text = "SET", style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.padding(end = 10.dp))
                Text(text = exercise.columnHeader, style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            exercise.rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.tag,
                        style = HevyTheme.typography.monoValue.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                        color = tagColor(row.status),
                        modifier = Modifier.padding(end = 10.dp),
                    )
                    Text(
                        text = row.value,
                        style = HevyTheme.typography.monoValue,
                        color = colors.textValue,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = row.meta,
                        style = HevyTheme.typography.monoMeta,
                        color = if (row.isPr) colors.statusWarmup else colors.textVeryDim,
                    )
                }
            }
        }
    }
}

@Composable
private fun tagColor(status: com.shadowhokageforge.hevyclone.domain.model.SetStatus): androidx.compose.ui.graphics.Color {
    val colors = HevyTheme.colors
    return when (status) {
        com.shadowhokageforge.hevyclone.domain.model.SetStatus.NORMAL -> colors.textNeutral
        com.shadowhokageforge.hevyclone.domain.model.SetStatus.WARMUP -> colors.statusWarmup
        com.shadowhokageforge.hevyclone.domain.model.SetStatus.FAILURE -> colors.statusFailure
        com.shadowhokageforge.hevyclone.domain.model.SetStatus.DROP -> colors.statusDrop
    }
}
