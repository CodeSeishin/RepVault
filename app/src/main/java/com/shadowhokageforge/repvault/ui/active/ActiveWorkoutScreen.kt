package com.shadowhokageforge.repvault.ui.active

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.DestructiveOutlineButton
import com.shadowhokageforge.repvault.ui.components.ExerciseSetTable
import com.shadowhokageforge.repvault.ui.components.MenuAction
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricRow
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.SetTableMode
import com.shadowhokageforge.repvault.ui.components.TextAction
import com.shadowhokageforge.repvault.ui.components.WorkoutExerciseCard
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun ActiveWorkoutRoute(
    onFinished: () -> Unit,
    onDiscarded: () -> Unit,
    onAddExercise: () -> Unit,
    onReplaceExercise: (Int) -> Unit,
) {
    val viewModel = appViewModel { it.activeWorkoutViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    if (!state.hasSession) return
    ActiveWorkoutScreen(
        state = state,
        onFinish = { scope.launch { viewModel.finish(); onFinished() } },
        onDiscard = { viewModel.discard(); onDiscarded() },
        onAddExercise = onAddExercise,
        onReplaceExercise = onReplaceExercise,
        onMoveUp = viewModel::moveUp,
        onMoveDown = viewModel::moveDown,
        onRemoveExercise = viewModel::removeExercise,
        onAddSet = viewModel::addSet,
        onRemoveSet = viewModel::removeSet,
        onFieldChange = viewModel::updateField,
        onCycleStatus = viewModel::cycleStatus,
        onToggleDone = viewModel::toggleDone,
        onCycleRest = viewModel::cycleRest,
    )
}

@Composable
fun ActiveWorkoutScreen(
    state: ActiveWorkoutUiState,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    onAddExercise: () -> Unit,
    onReplaceExercise: (Int) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onAddSet: (Int) -> Unit,
    onRemoveSet: (Int, Int) -> Unit,
    onFieldChange: (Int, Int, String?, String?, String?) -> Unit,
    onCycleStatus: (Int, Int) -> Unit,
    onToggleDone: (Int, Int) -> Unit,
    onCycleRest: (Int) -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        Column(modifier = Modifier.fillMaxWidth().background(colors.headerScrim)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = state.title.uppercase(), style = RepVaultTheme.typography.monoLabel, color = colors.textMuted)
                    Text(
                        text = state.timerLabel,
                        style = RepVaultTheme.typography.monoTimer,
                        color = colors.accent,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }
                PrimaryButton(
                    text = "Finish",
                    onClick = onFinish,
                    enabled = state.canFinish,
                    fillWidth = false,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp),
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            item {
                MetricRow(
                    cells = listOf(
                        MetricCellData("Volume", state.volumeLabel),
                        MetricCellData("Sets", state.completedSetCount.toString()),
                        MetricCellData("Exercises", state.exerciseCount.toString()),
                    ),
                    valueStyle = RepVaultTheme.typography.monoMetricMd,
                )
            }
            itemsIndexed(state.exercises) { index, exercise ->
                WorkoutExerciseCard(
                    name = exercise.name,
                    muscle = exercise.muscles.joinToString(", ") { it.label },
                    menuActions = listOf(
                        MenuAction("Move up") { onMoveUp(index) },
                        MenuAction("Move down") { onMoveDown(index) },
                        MenuAction("Replace exercise") { onReplaceExercise(index) },
                        MenuAction("Remove exercise", destructive = true) { onRemoveExercise(index) },
                    ),
                    restSeconds = exercise.restSeconds,
                    onCycleRest = { onCycleRest(index) },
                    onAddSet = { onAddSet(index) },
                    setTable = {
                        ExerciseSetTable(
                            type = exercise.type,
                            unit = state.unit,
                            repRangeEnabled = exercise.repRangeEnabled,
                            repRangeMin = exercise.repRangeMin,
                            repRangeMax = exercise.repRangeMax,
                            sets = exercise.sets,
                            mode = SetTableMode.ACTIVE,
                            onCycleStatus = { setIndex -> onCycleStatus(index, setIndex) },
                            onFieldChange = { setIndex, a, b, rpe -> onFieldChange(index, setIndex, a, b, rpe) },
                            onRemoveSet = { setIndex -> onRemoveSet(index, setIndex) },
                            onToggleDone = { setIndex -> onToggleDone(index, setIndex) },
                        )
                    },
                )
            }
            item {
                PrimaryButton(text = "+ Add Exercise", onClick = onAddExercise)
            }
            item {
                DestructiveOutlineButton(text = "Discard Workout", onClick = onDiscard)
            }
        }
    }
}
