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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.PickerTarget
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
                    PickerRow(row = row, onClick = { onToggle(row.exercise.id) })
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
private fun PickerRow(row: PickerRowData, onClick: () -> Unit) {
    val colors = RepVaultTheme.colors
    val selected = row.selected
    val bg = if (selected) colors.accentTint else colors.cardSurface
    val border = if (selected) colors.accentRing else colors.borderCard
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RepVaultTheme.shapes.previewPanel)
            .background(bg)
            .border(BorderStroke(1.dp, border), RepVaultTheme.shapes.previewPanel)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RepVaultTheme.shapes.smallControl)
                .background(colors.elevatedSurface),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = row.initials, style = RepVaultTheme.typography.monoValue.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = colors.textNeutral)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.exercise.name,
                style = RepVaultTheme.typography.pickerName,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val muscleLabel = row.exercise.primaryMuscles.joinToString(", ") { it.label }.uppercase()
            val muscleLine = if (row.exercise.isCustom) "CUSTOM · $muscleLabel" else muscleLabel
            Text(
                text = muscleLine,
                style = RepVaultTheme.typography.monoLabel.copy(fontSize = androidx.compose.ui.unit.TextUnit(10.5f, androidx.compose.ui.unit.TextUnitType.Sp)),
                color = colors.textMuted,
                modifier = Modifier.padding(top = 2.dp),
            )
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
}
