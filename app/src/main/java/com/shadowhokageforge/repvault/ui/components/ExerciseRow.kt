package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

/**
 * Shared exercise row - the Add-Exercise picker's original row markup, extracted so the Exercise
 * Library (issue #1) stays visually identical rather than reinventing it. [trailing] is the only
 * thing that differs between callers: a selection check-circle in the picker, an info button in
 * the library.
 */
@Composable
fun ExerciseRow(
    exercise: Exercise,
    initials: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = RepVaultTheme.colors
    val bg = if (selected) colors.accentTint else colors.cardSurface
    val border = if (selected) colors.accentRing else colors.borderCard
    Row(
        modifier = modifier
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
            Text(text = initials, style = RepVaultTheme.typography.monoValue.copy(fontWeight = FontWeight.SemiBold), color = colors.textNeutral)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercise.name,
                style = RepVaultTheme.typography.pickerName,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val muscleLabel = exercise.primaryMuscles.joinToString(", ") { it.label }.uppercase()
            val muscleLine = if (exercise.isCustom) "CUSTOM · $muscleLabel" else muscleLabel
            Text(
                text = muscleLine,
                style = RepVaultTheme.typography.monoLabel.copy(fontSize = TextUnit(10.5f, TextUnitType.Sp)),
                color = colors.textMuted,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        trailing?.invoke()
    }
}
