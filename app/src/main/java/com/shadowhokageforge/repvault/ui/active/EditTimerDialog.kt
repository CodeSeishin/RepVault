package com.shadowhokageforge.repvault.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.ui.components.NameInputField
import com.shadowhokageforge.repvault.ui.components.SectionLabel
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/** Pause/resume the elapsed clock and manually edit it - editing is only meaningful while paused
 * (a typed value would otherwise be stale by the time it's applied), so the field is disabled
 * until the user pauses first (issue #3). */
@Composable
fun EditTimerDialog(
    timerLabel: String,
    isPaused: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSetElapsedSeconds: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = RepVaultTheme.colors
    var editedLabel by remember(timerLabel) { mutableStateOf(timerLabel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textBody,
        title = { Text("Workout timer", style = RepVaultTheme.typography.cardTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = if (isPaused) "Paused at $timerLabel" else "Running - pause to edit the elapsed time.",
                    style = RepVaultTheme.typography.body,
                    color = colors.textBody,
                )
                if (isPaused) {
                    Column {
                        SectionLabel(text = "Elapsed time (m:ss)", modifier = Modifier)
                        NameInputField(
                            value = editedLabel,
                            onValueChange = { editedLabel = it },
                            placeholder = "0:00",
                            modifier = Modifier,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isPaused) {
                TextButton(onClick = {
                    val seconds = Formatters.parseDurationToSeconds(editedLabel).toLong().coerceAtLeast(0)
                    onSetElapsedSeconds(seconds)
                    onResume()
                    onDismiss()
                }) {
                    Text("Save & Resume", style = RepVaultTheme.typography.buttonMed, color = colors.accent)
                }
            } else {
                TextButton(onClick = onPause) {
                    Text("Pause", style = RepVaultTheme.typography.buttonMed, color = colors.accent)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", style = RepVaultTheme.typography.buttonMed, color = colors.textTertiary)
            }
        },
    )
}
