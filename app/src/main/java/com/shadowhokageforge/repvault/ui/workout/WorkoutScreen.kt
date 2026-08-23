package com.shadowhokageforge.repvault.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.AccentOutlineButton
import com.shadowhokageforge.repvault.ui.components.DarkCard
import com.shadowhokageforge.repvault.ui.components.ExerciseOverflowMenu
import com.shadowhokageforge.repvault.ui.components.MenuAction
import com.shadowhokageforge.repvault.ui.components.OverflowTriggerButton
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.SecondaryButton
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.components.StickyHeader
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun WorkoutRoute(
    onStartWorkout: () -> Unit,
    onOpenRoutineEditor: (String?) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
) {
    val viewModel = appViewModel { it.workoutViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    WorkoutScreen(
        state = state,
        onStartEmpty = { viewModel.startEmpty(); onStartWorkout() },
        onStartRoutine = { id -> viewModel.startRoutine(id); onStartWorkout() },
        onNewRoutine = { viewModel.newRoutine(); onOpenRoutineEditor(null) },
        onEditRoutine = { id -> viewModel.editRoutine(id); onOpenRoutineEditor(id) },
        onDeleteRoutine = viewModel::deleteRoutine,
        onOpenExerciseLibrary = onOpenExerciseLibrary,
    )
}

@Composable
fun WorkoutScreen(
    state: WorkoutUiState,
    onStartEmpty: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onNewRoutine: () -> Unit,
    onEditRoutine: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        StickyHeader(title = "Workout")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                PrimaryButton(text = "Start Empty Workout", onClick = onStartEmpty, withGlow = true, enabled = state.startButtonsEnabled)
            }
            item {
                AccentOutlineButton(text = "Exercises", onClick = onOpenExerciseLibrary)
            }
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SectionLabel(text = "Routines")
                        SecondaryButton(text = "+ New Routine", onClick = onNewRoutine)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.routines.forEach { routine ->
                            RoutineCard(
                                data = routine,
                                onEdit = { onEditRoutine(routine.id) },
                                onStart = { onStartRoutine(routine.id) },
                                onDelete = { onDeleteRoutine(routine.id) },
                                startEnabled = state.startButtonsEnabled,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineCard(data: RoutineCardData, onEdit: () -> Unit, onStart: () -> Unit, onDelete: () -> Unit, startEnabled: Boolean) {
    val colors = RepVaultTheme.colors
    val density = LocalDensity.current
    var menuExpanded by remember { mutableStateOf(false) }
    var cardWidth by remember { mutableStateOf(0.dp) }
    DarkCard(modifier = Modifier.fillMaxWidth().onSizeChanged { cardWidth = with(density) { it.width.toDp() } }) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = data.name, style = RepVaultTheme.typography.routineTitle, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Box {
                    OverflowTriggerButton(onClick = { menuExpanded = true })
                    ExerciseOverflowMenu(
                        expanded = menuExpanded,
                        onDismiss = { menuExpanded = false },
                        actions = listOf(
                            MenuAction("Edit routine", onClick = onEdit),
                            MenuAction("Delete routine", destructive = true, onClick = onDelete),
                        ),
                        anchorWidth = cardWidth,
                    )
                }
            }
            if (data.exerciseSummary.isNotBlank()) {
                Text(
                    text = data.exerciseSummary,
                    style = RepVaultTheme.typography.body.copy(fontSize = androidx.compose.ui.unit.TextUnit(12.5f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = colors.textTertiary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            AccentOutlineButton(text = "Start Routine", onClick = onStart, modifier = Modifier.padding(top = 12.dp), enabled = startEnabled)
        }
    }
}
