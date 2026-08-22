package com.shadowhokageforge.repvault.ui.editworkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.ExerciseSetTable
import com.shadowhokageforge.repvault.ui.components.MenuAction
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricRow
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SetTableMode
import com.shadowhokageforge.repvault.ui.components.WorkoutExerciseCard
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun EditWorkoutRoute(
    workoutId: String,
    onDone: () -> Unit,
    onAddExercise: () -> Unit,
    onReplaceExercise: (Int) -> Unit,
) {
    val viewModel = appViewModel { it.editWorkoutViewModel(workoutId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    if (!state.loaded) return
    EditWorkoutScreen(
        state = state,
        onCancel = { viewModel.cancel(); onDone() },
        onSave = { scope.launch { viewModel.save(); onDone() } },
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
fun EditWorkoutScreen(
    state: EditWorkoutUiState,
    onCancel: () -> Unit,
    onSave: () -> Unit,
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
        SecondaryTopBar(
            title = "Edit Workout",
            onLeftClick = onCancel,
            leftText = "Cancel",
            onRightClick = onSave,
            rightText = "Save",
        )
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
        }
    }
}
