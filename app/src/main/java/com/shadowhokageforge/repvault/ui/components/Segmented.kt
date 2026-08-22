package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/** Container-in-container segmented control - Profile's Volume/Hours switch. */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(colors.inputSurface)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val bg = if (isSelected) colors.segmentSelected else Color.Transparent
            val fg = if (isSelected) colors.textPrimary else colors.textMuted
            Text(
                text = label(option),
                style = RepVaultTheme.typography.buttonSmall.copy(fontSize = 11.sp),
                color = fg,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(bg)
                    .semantics { this.selected = isSelected }
                    .clickable { onSelect(option) }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
            )
        }
    }
}

/** Bottom row of range tabs - Profile's 3 months / 1 year / All time. Distinct style from SegmentedControl. */
@Composable
fun <T> RangeTabs(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val colors = RepVaultTheme.colors
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            val isSelected = option == selected
            val shape = RoundedCornerShape(9.dp)
            val bg = if (isSelected) colors.accentTintStrong else Color.Transparent
            val border = if (isSelected) colors.accent else colors.borderDefault
            val fg = if (isSelected) colors.accentLight else colors.textTertiary
            Text(
                text = label(option),
                style = RepVaultTheme.typography.buttonMed,
                color = fg,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(bg)
                    .border(BorderStroke(1.dp, border), shape)
                    .semantics { this.selected = isSelected }
                    .clickable { onSelect(option) }
                    .padding(8.dp),
            )
        }
    }
}
