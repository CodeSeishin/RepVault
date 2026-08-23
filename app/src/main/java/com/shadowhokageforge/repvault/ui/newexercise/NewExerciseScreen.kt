package com.shadowhokageforge.repvault.ui.newexercise

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shadowhokageforge.repvault.di.appViewModel
import com.shadowhokageforge.repvault.domain.model.Equipment
import com.shadowhokageforge.repvault.domain.model.ExerciseDisplayType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.ui.components.CompactChip
import com.shadowhokageforge.repvault.ui.components.NameInputField
import com.shadowhokageforge.repvault.ui.components.SecondaryTopBar
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

@Composable
fun NewExerciseRoute(forPicker: Boolean, onBack: () -> Unit, onCreated: () -> Unit) {
    val viewModel = appViewModel { it.newExerciseViewModel(forPicker) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    NewExerciseScreen(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::setName,
        onEquipmentChange = viewModel::setEquipment,
        onPrimaryToggle = viewModel::togglePrimary,
        onSecondaryToggle = viewModel::toggleSecondary,
        onTypeChange = viewModel::setType,
        onCreate = { scope.launch { if (viewModel.create()) onCreated() } },
    )
}

@Composable
fun NewExerciseScreen(
    state: NewExerciseUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onEquipmentChange: (Equipment) -> Unit,
    onPrimaryToggle: (MuscleGroup) -> Unit,
    onSecondaryToggle: (MuscleGroup?) -> Unit,
    onTypeChange: (ExerciseDisplayType) -> Unit,
    onCreate: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    Column(modifier = Modifier.fillMaxSize().background(colors.appSurface)) {
        SecondaryTopBar(
            title = "New Exercise",
            onLeftClick = onBack,
            leftText = "Back",
            onRightClick = onCreate,
            rightText = "Create",
            rightEnabled = state.createEnabled,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                NameInputField(value = state.name, onValueChange = onNameChange, placeholder = "Exercise name")
            }
            item {
                Column {
                    SectionLabel(text = "Equipment", modifier = Modifier.padding(bottom = 9.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Equipment.entries.forEach { eq ->
                            CompactChip(text = eq.label, selected = state.equipment == eq, onClick = { onEquipmentChange(eq) })
                        }
                    }
                }
            }
            item {
                Column {
                    SectionLabel(text = "Primary Muscle Group", modifier = Modifier.padding(bottom = 9.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        MuscleGroup.entries.forEach { m ->
                            CompactChip(text = m.label, selected = m in state.primaryMuscles, onClick = { onPrimaryToggle(m) })
                        }
                    }
                }
            }
            item {
                Column {
                    SectionLabel(text = "Secondary Muscle Group", modifier = Modifier.padding(bottom = 9.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        CompactChip(text = "None", selected = state.secondaryMuscles.isEmpty(), onClick = { onSecondaryToggle(null) })
                        MuscleGroup.entries.forEach { m ->
                            CompactChip(text = m.label, selected = m in state.secondaryMuscles, onClick = { onSecondaryToggle(m) })
                        }
                    }
                }
            }
            item {
                Column {
                    SectionLabel(text = "Exercise Type", modifier = Modifier.padding(bottom = 9.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        ExerciseDisplayType.entries.forEach { type ->
                            TypeOptionRow(type = type, selected = state.type == type, onClick = { onTypeChange(type) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeOptionRow(type: ExerciseDisplayType, selected: Boolean, onClick: () -> Unit) {
    val colors = RepVaultTheme.colors
    val bg = if (selected) colors.accentTintStrong else colors.cardSurface
    val border = if (selected) colors.accent else colors.borderDefault
    val fg = if (selected) colors.accentLight else colors.textPrimary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RepVaultTheme.shapes.previewPanel)
            .background(bg)
            .border(BorderStroke(1.dp, border), RepVaultTheme.shapes.previewPanel)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = type.label, style = RepVaultTheme.typography.bodyStrong.copy(fontSize = 13.5.sp), color = fg)
            Text(text = type.unitsLabel, style = RepVaultTheme.typography.monoLabel.copy(fontSize = 10.sp), color = colors.accentLight)
        }
        Text(
            text = type.example,
            style = RepVaultTheme.typography.body.copy(fontSize = 11.5.sp),
            color = colors.textMuted,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}
