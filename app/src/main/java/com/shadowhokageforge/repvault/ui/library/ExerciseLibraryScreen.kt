package com.shadowhokageforge.repvault.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.ExerciseRow
import com.shadowhokageforge.repvault.ui.components.SearchField
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

@Composable
fun ExerciseLibraryRoute(
    onBack: () -> Unit,
    onCreateExercise: () -> Unit,
    onExerciseInfo: (Long) -> Unit,
) {
    val viewModel = appViewModel { it.exerciseLibraryViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExerciseLibraryScreen(
        state = state,
        onSearchChange = viewModel::setSearch,
        onBack = onBack,
        onCreate = onCreateExercise,
        onExerciseInfo = onExerciseInfo,
        onDeleteCustom = viewModel::deleteCustom,
    )
}

@Composable
fun ExerciseLibraryScreen(
    state: ExerciseLibraryUiState,
    onSearchChange: (String) -> Unit,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onExerciseInfo: (Long) -> Unit,
    onDeleteCustom: (Long) -> Unit,
) {
    val colors = RepVaultTheme.colors
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = "Exercises",
            onLeftClick = onBack,
            leftText = "Back",
            onRightClick = onCreate,
            rightText = "Create",
            bottomContent = {
                SearchField(value = state.search, onValueChange = onSearchChange, modifier = Modifier.padding(top = 8.dp))
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            items(state.rows, key = { it.exercise.id }) { row ->
                LibraryRow(
                    row = row,
                    onInfoClick = { onExerciseInfo(row.exercise.id) },
                    onRequestDelete = { pendingDeleteId = row.exercise.id },
                )
            }
        }
    }
    val deleteId = pendingDeleteId
    if (deleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            containerColor = colors.cardSurface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textBody,
            title = { Text("Delete exercise", style = RepVaultTheme.typography.cardTitle) },
            text = {
                Text(
                    "This removes it from the exercise library. Routines that include it will simply " +
                        "skip it, and past workout history is unaffected.",
                    style = RepVaultTheme.typography.body,
                )
            },
            confirmButton = {
                TextButton(onClick = { onDeleteCustom(deleteId); pendingDeleteId = null }) {
                    Text("Delete", style = RepVaultTheme.typography.buttonMed, color = colors.statusFailure)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel", style = RepVaultTheme.typography.buttonMed, color = colors.textTertiary)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryRow(row: ExerciseLibraryRowData, onInfoClick: () -> Unit, onRequestDelete: () -> Unit) {
    val colors = RepVaultTheme.colors
    val rowContent: @Composable () -> Unit = {
        ExerciseRow(
            exercise = row.exercise,
            initials = row.initials,
            onClick = onInfoClick,
            trailing = {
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
            },
        )
    }
    if (!row.exercise.isCustom) {
        rowContent()
        return
    }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onRequestDelete()
            false
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RepVaultTheme.shapes.previewPanel)
                    .background(colors.statusFailure)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = "Delete",
                    style = RepVaultTheme.typography.buttonSmall,
                    color = colors.appSurface,
                    modifier = Modifier.semantics { contentDescription = "Delete custom exercise" },
                )
            }
        },
    ) {
        rowContent()
    }
}
