package com.shadowhokageforge.repvault.ui.finish

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.ui.components.DescriptionInputField
import com.shadowhokageforge.repvault.ui.components.DestructiveOutlineButton
import com.shadowhokageforge.repvault.ui.components.MetricCellData
import com.shadowhokageforge.repvault.ui.components.MetricGrid2x2
import com.shadowhokageforge.repvault.ui.components.NameInputField
import com.shadowhokageforge.repvault.ui.components.PrimaryButton
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun FinishWorkoutRoute(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    onDiscarded: () -> Unit,
) {
    val viewModel = appViewModel { it.finishWorkoutViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    if (!state.hasSession) return
    FinishWorkoutScreen(
        state = state,
        onTitleChange = viewModel::setTitle,
        onDescriptionChange = viewModel::setDescription,
        onBack = onBack,
        onSave = { scope.launch { if (viewModel.save()) onSaved() } },
        onDiscard = { viewModel.discard(); onDiscarded() },
    )
}

@Composable
fun FinishWorkoutScreen(
    state: FinishWorkoutUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(title = "Finish Workout", onLeftClick = onBack, leftText = "Back")
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Column {
                    SectionLabel(text = "Workout Name", modifier = Modifier.padding(bottom = 9.dp))
                    NameInputField(value = state.title, onValueChange = onTitleChange, placeholder = "Workout name")
                }
            }
            item {
                Column {
                    SectionLabel(text = "Description", modifier = Modifier.padding(bottom = 9.dp))
                    DescriptionInputField(value = state.description, onValueChange = onDescriptionChange)
                }
            }
            item {
                MetricGrid2x2(
                    cells = listOf(
                        MetricCellData("Duration", state.durationLabel),
                        MetricCellData("Volume", state.volumeLabel),
                        MetricCellData("Sets", state.setCount.toString()),
                        MetricCellData("Exercises", state.exerciseCount.toString()),
                    ),
                )
            }
            item {
                PrimaryButton(text = "Save Workout", onClick = onSave, withGlow = true)
            }
            item {
                DestructiveOutlineButton(text = "Discard Workout", onClick = onDiscard)
            }
        }
    }
}
