package com.shadowhokageforge.hevyclone.ui.workout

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.hevyclone.di.appViewModel
import com.shadowhokageforge.hevyclone.ui.components.AccentOutlineButton
import com.shadowhokageforge.hevyclone.ui.components.DarkCard
import com.shadowhokageforge.hevyclone.ui.components.PrimaryButton
import com.shadowhokageforge.hevyclone.ui.components.SecondaryButton
import com.shadowhokageforge.hevyclone.ui.components.SectionLabel
import com.shadowhokageforge.hevyclone.ui.components.StickyHeader
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme
import kotlinx.coroutines.launch

@Composable
fun WorkoutRoute(
    onStartWorkout: () -> Unit,
    onOpenRoutineEditor: (String?) -> Unit,
) {
    val viewModel = appViewModel { it.workoutViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    WorkoutScreen(
        state = state,
        onStartEmpty = { viewModel.startEmpty(); onStartWorkout() },
        onStartRoutine = { id -> scope.launch { viewModel.startRoutine(id); onStartWorkout() } },
        onNewRoutine = { viewModel.newRoutine(); onOpenRoutineEditor(null) },
        onEditRoutine = { id -> viewModel.editRoutine(id); onOpenRoutineEditor(id) },
    )
}

@Composable
fun WorkoutScreen(
    state: WorkoutUiState,
    onStartEmpty: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onNewRoutine: () -> Unit,
    onEditRoutine: (String) -> Unit,
) {
    val colors = HevyTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        StickyHeader(title = "Workout")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                PrimaryButton(text = "Start Empty Workout", onClick = onStartEmpty, withGlow = true)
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
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineCard(data: RoutineCardData, onEdit: () -> Unit, onStart: () -> Unit) {
    val colors = HevyTheme.colors
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = data.name, style = HevyTheme.typography.routineTitle, color = colors.textPrimary, modifier = Modifier.weight(1f))
                com.shadowhokageforge.hevyclone.ui.components.TextAction(text = "Edit", onClick = onEdit)
            }
            if (data.exerciseSummary.isNotBlank()) {
                Text(
                    text = data.exerciseSummary,
                    style = HevyTheme.typography.body.copy(fontSize = androidx.compose.ui.unit.TextUnit(12.5f, androidx.compose.ui.unit.TextUnitType.Sp)),
                    color = colors.textTertiary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            AccentOutlineButton(text = "Start Routine", onClick = onStart, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
