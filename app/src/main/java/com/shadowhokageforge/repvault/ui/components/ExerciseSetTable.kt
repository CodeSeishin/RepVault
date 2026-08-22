package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.domain.calc.RpeLevel
import com.shadowhokageforge.repvault.domain.calc.RpeLevelCalculator
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.RPE_PLACEHOLDER
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.model.fieldSchema
import com.shadowhokageforge.repvault.domain.model.isFilled
import com.shadowhokageforge.repvault.domain.model.supportsRepRange
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme

enum class SetTableMode { EDITOR, ACTIVE }

private fun keyboardTypeA(type: ExerciseType): KeyboardType = when (type) {
    ExerciseType.WEIGHTS, ExerciseType.WEIGHT_DISTANCE, ExerciseType.DISTANCE -> KeyboardType.Decimal
    ExerciseType.BODYWEIGHT, ExerciseType.DURATION -> KeyboardType.Text
}

private fun keyboardTypeB(type: ExerciseType): KeyboardType = when (type) {
    ExerciseType.WEIGHTS, ExerciseType.BODYWEIGHT -> KeyboardType.Number
    ExerciseType.WEIGHT_DISTANCE -> KeyboardType.Decimal
    ExerciseType.DURATION, ExerciseType.DISTANCE -> KeyboardType.Text
}

@Composable
fun ExerciseSetTable(
    type: ExerciseType,
    unit: WeightUnit,
    repRangeEnabled: Boolean,
    sets: List<WorkoutSet>,
    mode: SetTableMode,
    onToggleRepRange: (() -> Unit)? = null,
    onCycleStatus: (Int) -> Unit,
    onFieldChange: (Int, String?, String?, String?) -> Unit,
    onRemoveSet: ((Int) -> Unit)? = null,
    onToggleDone: ((Int) -> Unit)? = null,
    /** Per-set target range editor, EDITOR mode only (issue #1 - each set has its own range). */
    onSetRepRange: ((Int, String?, String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** Most recent prior performance of this exercise, aligned by set index - shown as a
     * greyed-out placeholder in ACTIVE mode until the athlete types their own value (issue #2). */
    previousSets: List<WorkoutSet>? = null,
    showRpe: Boolean = true,
) {
    val colors = RepVaultTheme.colors
    val schema = type.fieldSchema(unit, repRangeEnabled = false)
    val lastColumnWidth = if (mode == SetTableMode.EDITOR) 30.dp else 32.dp
    val columnGap = if (mode == SetTableMode.EDITOR) 7.dp else 6.dp
    val canToggleRepRange = mode == SetTableMode.EDITOR && onToggleRepRange != null && type.supportsRepRange()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(columnGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "SET", style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.width(38.dp))
            Text(text = schema.labelA, style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            if (canToggleRepRange) {
                Text(
                    text = "${schema.labelB} ▾",
                    style = RepVaultTheme.typography.monoTableHeader,
                    color = colors.accent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onToggleRepRange!!),
                )
            } else {
                Text(text = schema.labelB, style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            if (showRpe) {
                Text(text = "RPE", style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            Box(modifier = Modifier.width(lastColumnWidth))
        }

        val rangeEditable = mode == SetTableMode.EDITOR && repRangeEnabled && type.supportsRepRange() && onSetRepRange != null

        var normalCounter = 0
        sets.forEachIndexed { index, set ->
            val normalNumber = if (set.status == SetStatus.NORMAL) ++normalCounter else normalCounter + 1
            val prev = previousSets?.getOrNull(index)
            val rangeShown = repRangeEnabled && type.supportsRepRange() && set.repRangeMin.isNotBlank() && set.repRangeMax.isNotBlank()
            val placeholderA = prev?.valueA?.takeIf { mode == SetTableMode.ACTIVE && it.isNotBlank() } ?: schema.placeholderA
            val placeholderB = if (rangeShown) {
                "${set.repRangeMin}-${set.repRangeMax}"
            } else {
                prev?.valueB?.takeIf { mode == SetTableMode.ACTIVE && it.isNotBlank() } ?: schema.placeholderB
            }
            val placeholderRpe = prev?.rpe?.takeIf { mode == SetTableMode.ACTIVE && it.isNotBlank() } ?: RPE_PLACEHOLDER
            val rowContent: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = if (mode == SetTableMode.EDITOR) 7.dp else 6.dp),
                horizontalArrangement = Arrangement.spacedBy(columnGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SetStatusBadge(
                    status = set.status,
                    normalNumber = normalNumber,
                    onClick = { onCycleStatus(index) },
                    modifier = Modifier.width(38.dp),
                )
                val highlighted = mode == SetTableMode.ACTIVE && set.completed
                SetValueField(
                    value = set.valueA,
                    onValueChange = { onFieldChange(index, it, null, null) },
                    placeholder = placeholderA,
                    highlighted = highlighted,
                    keyboardType = keyboardTypeA(type),
                    modifier = Modifier.weight(1f),
                )
                if (rangeEditable) {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                        SetValueField(
                            value = set.repRangeMin,
                            onValueChange = { onSetRepRange!!(index, it, null) },
                            placeholder = "8",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                        Text(text = "–", style = RepVaultTheme.typography.buttonSmall, color = colors.textVeryDim)
                        SetValueField(
                            value = set.repRangeMax,
                            onValueChange = { onSetRepRange!!(index, null, it) },
                            placeholder = "12",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    SetValueField(
                        value = set.valueB,
                        onValueChange = { onFieldChange(index, null, it, null) },
                        placeholder = placeholderB,
                        highlighted = highlighted,
                        keyboardType = keyboardTypeB(type),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (showRpe) {
                    val rpeLevel = RpeLevelCalculator.levelFor(set.rpe)
                    val rpeColor = when (rpeLevel) {
                        RpeLevel.CRITICAL -> colors.statusFailure
                        RpeLevel.ELEVATED -> colors.statusWarmup
                        RpeLevel.NORMAL -> colors.textPrimary
                    }
                    SetValueField(
                        value = set.rpe,
                        onValueChange = { onFieldChange(index, null, null, it) },
                        placeholder = placeholderRpe,
                        highlighted = highlighted,
                        keyboardType = KeyboardType.Decimal,
                        textColor = rpeColor,
                        modifier = Modifier.weight(1f),
                    )
                }
                Box(modifier = Modifier.width(lastColumnWidth)) {
                    when (mode) {
                        SetTableMode.EDITOR -> if (onRemoveSet != null) {
                            RemoveSetButton(onClick = { onRemoveSet(index) })
                        }
                        SetTableMode.ACTIVE -> if (onToggleDone != null) {
                            SetCompleteToggle(
                                completed = set.completed,
                                onClick = { onToggleDone(index) },
                                enabled = set.isFilled(type),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            }
            if (onRemoveSet != null) {
                key(index, sets.size) {
                    SwipeToDeleteSetRow(onRemove = { onRemoveSet(index) }, content = rowContent)
                }
            } else {
                rowContent()
            }
        }
    }
}

/** Right-to-left swipe reveals a delete action and removes the set on full swipe (issue #1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteSetRow(onRemove: () -> Unit, content: @Composable () -> Unit) {
    val colors = RepVaultTheme.colors
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onRemove()
            true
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
                    .clip(RepVaultTheme.shapes.smallControl)
                    .background(colors.statusFailure)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = "Remove",
                    style = RepVaultTheme.typography.buttonSmall,
                    color = colors.appSurface,
                    modifier = Modifier.semantics { contentDescription = "Remove set" },
                )
            }
        },
    ) {
        // Opaque backing that slides with the content - without it, the red background shows
        // through the transparent gaps between fields (Row's Arrangement.spacedBy) even at rest.
        Box(modifier = Modifier.fillMaxWidth().background(colors.cardSurface)) {
            content()
        }
    }
}
