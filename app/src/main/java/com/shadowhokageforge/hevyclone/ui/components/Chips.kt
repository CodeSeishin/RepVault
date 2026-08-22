package com.shadowhokageforge.hevyclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme

/** Pill chip used for equipment/muscle/exercise-type selection. Not Material AssistChip. */
@Composable
fun CompactChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = HevyTheme.colors
    val bg = if (selected) colors.accentTintStrong else colors.cardSurface
    val border = if (selected) colors.accent else colors.borderDefault
    val fg = if (selected) colors.accentLight else colors.textSoft
    Text(
        text = text,
        style = HevyTheme.typography.buttonSmall.copy(fontSize = HevyTheme.typography.buttonSmall.fontSize),
        color = fg,
        modifier = modifier
            .clip(HevyTheme.shapes.chipPill)
            .background(bg)
            .border(BorderStroke(1.dp, border), HevyTheme.shapes.chipPill)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    )
}
