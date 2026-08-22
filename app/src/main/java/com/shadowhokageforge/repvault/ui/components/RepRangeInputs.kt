package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/**
 * Two-box rep-range target editor (plan/issue #8) - configured once per exercise in the
 * Routine Editor, then shown as a per-set placeholder ("8-12") in the actual workout rather
 * than a value the athlete has to fill in.
 */
@Composable
fun RepRangeInputs(
    min: String,
    max: String,
    onMinChange: (String) -> Unit,
    onMaxChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = "Rep range", style = RepVaultTheme.typography.buttonSmall, color = colors.textSoft)
        SetValueField(
            value = min,
            onValueChange = onMinChange,
            placeholder = "8",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.width(52.dp),
        )
        Text(text = "–", style = RepVaultTheme.typography.buttonSmall, color = colors.textVeryDim)
        SetValueField(
            value = max,
            onValueChange = onMaxChange,
            placeholder = "12",
            keyboardType = KeyboardType.Number,
            modifier = Modifier.width(52.dp),
        )
    }
}
