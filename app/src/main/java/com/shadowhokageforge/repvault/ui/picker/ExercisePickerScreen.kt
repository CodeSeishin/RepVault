package com.shadowhokageforge.repvault.ui.picker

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.PickerTarget
import com.shadowhokageforge.repvault.ui.components.ExerciseRow
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.SearchField
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun ExercisePickerRoute(
    target: PickerTarget,
    replaceIndex: Int,
    onCancel: () -> Unit,
    onConfirmed: () -> Unit,
    onCreateExercise: () -> Unit,
    onExerciseInfo: (Long) -> Unit,
) {
    val viewModel = appViewModel { it.exercisePickerViewModel(target, replaceIndex) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    ExercisePickerScreen(
        state = state,
        onSearchChange = viewModel::setSearch,
        onToggle = viewModel::toggle,
        onCancel = onCancel,
        onCreate = onCreateExercise,
        onConfirm = { scope.launch { viewModel.confirm(); onConfirmed() } },
        onExerciseInfo = onExerciseInfo,
    )
}

@Composable
fun ExercisePickerScreen(
    state: ExercisePickerUiState,
    onSearchChange: (String) -> Unit,
    onToggle: (Long) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit,
    onConfirm: () -> Unit,
    onExerciseInfo: (Long) -> Unit,
) {
    val colors = RepVaultTheme.colors
    val hasSelection = state.rows.any { it.selected }
    Box(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTopBar(
                title = "Add Exercise",
                onLeftClick = onCancel,
                leftText = "Cancel",
                onRightClick = onCreate,
                rightText = "Create",
                bottomContent = {
                    SearchField(value = state.search, onValueChange = onSearchChange, modifier = Modifier.padding(top = 8.dp))
                },
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(state.rows, key = { it.exercise.id }) { row ->
                    PickerRow(row = row, onClick = { onToggle(row.exercise.id) }, onInfoClick = { onExerciseInfo(row.exercise.id) })
                }
            }
        }
        if (hasSelection) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(0f to androidx.compose.ui.graphics.Color.Transparent, 0.45f to colors.appSurface, 1f to colors.appSurface),
                            startY = 0f,
                        ),
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
            ) {
                PrimaryButton(text = state.confirmLabel, onClick = onConfirm, withGlow = true)
            }
        }
    }
}

@Composable
private fun PickerRow(row: PickerRowData, onClick: () -> Unit, onInfoClick: () -> Unit) {
    val colors = RepVaultTheme.colors
    val selected = row.selected
    ExerciseRow(
        exercise = row.exercise,
        initials = row.initials,
        onClick = onClick,
        selected = selected,
        trailing = {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(1.5.dp, colors.accent), CircleShape)
                        .semantics { contentDescription = "View ${row.exercise.name} stats" }
                        .clickable(onClick = onInfoClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "i", style = RepVaultTheme.typography.buttonSmall, color = colors.accent)
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent)
                        .border(BorderStroke(1.5.dp, if (selected) colors.accent else colors.ringUnselected), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Text(text = "✓", style = RepVaultTheme.typography.buttonSmall, color = colors.appSurface)
                    }
                }
            }
        },
    )
}
