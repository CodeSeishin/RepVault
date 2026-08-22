package com.shadowhokageforge.repvault.ui.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.PickerTarget
import com.shadowhokageforge.repvault.domain.model.supportsRepRange
import com.shadowhokageforge.repvault.ui.components.DestructiveOutlineButton
import com.shadowhokageforge.repvault.ui.components.ExerciseSetTable
import com.shadowhokageforge.repvault.ui.components.MenuAction
import com.shadowhokageforge.repvault.ui.components.NameInputField
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.RepRangeInputs
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SetTableMode
import com.shadowhokageforge.repvault.ui.components.WorkoutExerciseCard
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun RoutineEditorRoute(
    onDone: () -> Unit,
    onAddExercise: () -> Unit,
    onReplaceExercise: (Int) -> Unit,
) {
    val viewModel = appViewModel { it.routineEditorViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val s = state ?: return
    RoutineEditorScreen(
        state = s,
        onNameChange = viewModel::setName,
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
        onCycleRest = viewModel::cycleRest,
        onToggleRepRange = viewModel::toggleRepRange,
        onSetRepRangeMin = viewModel::setRepRangeMin,
        onSetRepRangeMax = viewModel::setRepRangeMax,
        onSetNote = viewModel::setNote,
    )
}

@Composable
fun RoutineEditorScreen(
    state: RoutineEditorUiState,
    onNameChange: (String) -> Unit,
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
    onCycleRest: (Int) -> Unit,
    onToggleRepRange: (Int) -> Unit,
    onSetRepRangeMin: (Int, String) -> Unit,
    onSetRepRangeMax: (Int, String) -> Unit,
    onSetNote: (Int, String) -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = if (state.isNew) "Create Routine" else "Edit Routine",
            onLeftClick = onCancel,
            leftText = "Cancel",
            onRightClick = onSave,
            rightText = "Save",
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                NameInputField(value = state.name, onValueChange = onNameChange, placeholder = "Routine name")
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
                    note = exercise.note,
                    onNoteChange = { onSetNote(index, it) },
                    onAddSet = { onAddSet(index) },
                    extraContent = if (exercise.repRangeEnabled && exercise.type.supportsRepRange()) {
                        {
                            RepRangeInputs(
                                min = exercise.repRangeMin,
                                max = exercise.repRangeMax,
                                onMinChange = { onSetRepRangeMin(index, it) },
                                onMaxChange = { onSetRepRangeMax(index, it) },
                            )
                        }
                    } else null,
                    setTable = {
                        ExerciseSetTable(
                            type = exercise.type,
                            unit = state.unit,
                            repRangeEnabled = exercise.repRangeEnabled,
                            repRangeMin = exercise.repRangeMin,
                            repRangeMax = exercise.repRangeMax,
                            sets = exercise.sets,
                            mode = SetTableMode.EDITOR,
                            showRpe = false,
                            onToggleRepRange = { onToggleRepRange(index) },
                            onCycleStatus = { setIndex -> onCycleStatus(index, setIndex) },
                            onFieldChange = { setIndex, a, b, rpe -> onFieldChange(index, setIndex, a, b, rpe) },
                            onRemoveSet = { setIndex -> onRemoveSet(index, setIndex) },
                        )
                    },
                )
            }
            item {
                PrimaryButton(text = "+ Add Exercise", onClick = onAddExercise)
            }
            if (state.hasItems) {
                item {
                    DestructiveOutlineButton(text = "Discard Routine", onClick = onCancel)
                }
            }
        }
    }
}
