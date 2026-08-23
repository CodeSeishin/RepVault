package com.shadowhokageforge.repvault.ui.active

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.core.format.Formatters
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

@Composable
fun ActiveWorkoutRoute(
    onNavigateToFinish: () -> Unit,
    onDiscarded: () -> Unit,
    onAddExercise: () -> Unit,
    onReplaceExercise: (Int) -> Unit,
) {
    val viewModel = appViewModel { it.activeWorkoutViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showIncompleteSetsDialog by remember { mutableStateOf(false) }
    var showEditTimerDialog by remember { mutableStateOf(false) }

    // Requested lazily on first rest-timer start, never at launch - if denied, the in-app
    // countdown and bell still work, only the background notification is lost (plan §3).
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(state.restTimerSecondsRemaining != null) {
        if (state.restTimerSecondsRemaining != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (!state.hasSession) return
    ActiveWorkoutScreen(
        state = state,
        onFinish = {
            if (state.hasIncompleteSets) showIncompleteSetsDialog = true else onNavigateToFinish()
        },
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
        onSkipRestTimer = viewModel::skipRestTimer,
        onTimerClick = { showEditTimerDialog = true },
    )
    if (showIncompleteSetsDialog) {
        IncompleteSetsDialog(
            onDismiss = { showIncompleteSetsDialog = false },
            onConfirm = {
                viewModel.clearIncompleteSets()
                showIncompleteSetsDialog = false
                onNavigateToFinish()
            },
        )
    }
    if (showEditTimerDialog) {
        EditTimerDialog(
            timerLabel = state.timerLabel,
            isPaused = state.isPaused,
            onPause = viewModel::pauseTimer,
            onResume = viewModel::resumeTimer,
            onSetElapsedSeconds = viewModel::setElapsedSeconds,
            onDismiss = { showEditTimerDialog = false },
        )
    }
}

/** Blocks Finish while unchecked sets remain, offering to drop them (issue #7). */
@Composable
private fun IncompleteSetsDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val colors = RepVaultTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textBody,
        title = { Text("Incomplete sets", style = RepVaultTheme.typography.cardTitle) },
        text = { Text("Some sets haven't been checked off. Remove them and continue to finish?", style = RepVaultTheme.typography.body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Remove & Continue", style = RepVaultTheme.typography.buttonMed, color = colors.statusFailure)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = RepVaultTheme.typography.buttonMed, color = colors.textTertiary)
            }
        },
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
    onSkipRestTimer: () -> Unit,
    onTimerClick: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        Column(modifier = Modifier.fillMaxWidth().background(colors.headerScrim)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .clickable(onClick = onTimerClick)
                        .semantics { contentDescription = "Workout timer, ${state.timerLabel}${if (state.isPaused) ", paused" else ""}, tap to edit" },
                ) {
                    Text(text = state.title.uppercase(), style = RepVaultTheme.typography.monoLabel, color = colors.textMuted)
                    Text(
                        text = state.timerLabel,
                        style = RepVaultTheme.typography.monoTimer,
                        color = if (state.isPaused) colors.textMuted else colors.accent,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                    if (state.isPaused) {
                        Text(text = "Paused", style = RepVaultTheme.typography.monoLabel, color = colors.textMuted)
                    }
                }
                if (state.restTimerSecondsRemaining != null) {
                    RestTimerPill(secondsRemaining = state.restTimerSecondsRemaining, onSkip = onSkipRestTimer)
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
            modifier = Modifier.fillMaxSize().imePadding(),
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
                            sets = exercise.sets,
                            mode = SetTableMode.ACTIVE,
                            previousSets = state.previousSetsByExerciseId[exercise.exerciseId],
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

@Composable
private fun RestTimerPill(secondsRemaining: Int, onSkip: () -> Unit) {
    val colors = RepVaultTheme.colors
    val label = Formatters.timerLabel(secondsRemaining.toLong())
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.accentTintStrong)
            .clickable(onClick = onSkip)
            .semantics { contentDescription = "Rest timer, $label remaining, tap to skip" }
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(text = "Resting", style = RepVaultTheme.typography.monoLabel, color = colors.accentLight)
        Text(text = label, style = RepVaultTheme.typography.monoValue, color = colors.accentLight)
    }
}
