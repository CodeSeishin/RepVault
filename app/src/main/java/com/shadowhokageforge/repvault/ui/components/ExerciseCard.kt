package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/** Shared card chrome for Routine Editor / Active Workout exercise items (plan §8). */
@Composable
fun WorkoutExerciseCard(
    name: String,
    muscle: String,
    menuActions: List<MenuAction>,
    restSeconds: Int,
    onCycleRest: () -> Unit,
    onAddSet: () -> Unit,
    setTable: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    onNoteChange: ((String) -> Unit)? = null,
    extraContent: (@Composable () -> Unit)? = null,
) {
    val colors = RepVaultTheme.colors
    val density = LocalDensity.current
    var menuExpanded by remember { mutableStateOf(false) }
    var cardWidth by remember { mutableStateOf(0.dp) }
    DarkCard(
        modifier = modifier.fillMaxWidth().onSizeChanged { cardWidth = with(density) { it.width.toDp() } },
    ) {
        Column(modifier = Modifier.padding(start = 13.dp, end = 13.dp, top = 13.dp, bottom = 11.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = name, style = RepVaultTheme.typography.exerciseTitle, color = colors.accentLight)
                    Text(
                        text = muscle.uppercase(),
                        style = RepVaultTheme.typography.monoLabel,
                        color = colors.textDim,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Box {
                    OverflowTriggerButton(onClick = { menuExpanded = true })
                    ExerciseOverflowMenu(
                        expanded = menuExpanded,
                        onDismiss = { menuExpanded = false },
                        actions = menuActions,
                        anchorWidth = cardWidth,
                    )
                }
            }
            if (note != null && onNoteChange != null) {
                NoteInputField(value = note, onValueChange = onNoteChange, modifier = Modifier.padding(top = 11.dp))
            }
            RestTimerControl(restSeconds = restSeconds, onClick = onCycleRest, modifier = Modifier.padding(top = 9.dp))
            extraContent?.invoke()
            setTable()
            AddSetButton(text = "+ Add Set", onClick = onAddSet, modifier = Modifier.padding(top = 9.dp))
        }
    }
}
