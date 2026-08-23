package com.shadowhokageforge.repvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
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
import com.shadowhokageforge.repvault.domain.model.SetInputRules
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.model.fieldSchema
import com.shadowhokageforge.repvault.domain.model.isFilled
import com.shadowhokageforge.repvault.domain.model.previousPrimaryLabel
import com.shadowhokageforge.repvault.domain.model.supportsRepRange
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.launch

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
    val schema = type.fieldSchema(unit, repRangeEnabled = repRangeEnabled)
    val lastColumnWidth = if (mode == SetTableMode.EDITOR) 30.dp else 32.dp
    val columnGap = if (mode == SetTableMode.EDITOR) 7.dp else 6.dp
    val canToggleRepRange = mode == SetTableMode.EDITOR && onToggleRepRange != null && type.supportsRepRange()
    val showPrevious = mode == SetTableMode.ACTIVE
    val previousColumnWidth = 62.dp
    // ACTIVE mode's boxes are content-sized (issue #4b) so PREVIOUS has room; EDITOR mode keeps
    // the original equal-thirds layout since it has no PREVIOUS column competing for space.
    val valueAWidth = if (mode == SetTableMode.ACTIVE) 52.dp else null
    val valueBWidth = if (mode == SetTableMode.ACTIVE) 40.dp else null
    val rpeWidth = if (mode == SetTableMode.ACTIVE) 44.dp else null

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(columnGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "SET", style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.width(38.dp))
            if (showPrevious) {
                Text(text = "PREVIOUS", style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.width(previousColumnWidth))
            }
            Text(
                text = schema.labelA,
                style = RepVaultTheme.typography.monoTableHeader,
                color = colors.textVeryDim,
                modifier = if (valueAWidth != null) Modifier.width(valueAWidth) else Modifier.weight(1f),
            )
            val labelBModifier = if (valueBWidth != null) Modifier.width(valueBWidth) else Modifier.weight(1f)
            if (canToggleRepRange) {
                Text(
                    text = "${schema.labelB} ▾",
                    style = RepVaultTheme.typography.monoTableHeader,
                    color = colors.accent,
                    modifier = labelBModifier.clickable(onClick = onToggleRepRange!!),
                )
            } else {
                Text(text = schema.labelB, style = RepVaultTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = labelBModifier)
            }
            if (showRpe) {
                Text(
                    text = "RPE",
                    style = RepVaultTheme.typography.monoTableHeader,
                    color = colors.textVeryDim,
                    modifier = if (rpeWidth != null) Modifier.width(rpeWidth) else Modifier.weight(1f),
                )
            }
            Box(modifier = Modifier.width(lastColumnWidth))
        }

        val rangeEditable = mode == SetTableMode.EDITOR && repRangeEnabled && type.supportsRepRange() && onSetRepRange != null
        // Weight/reps validation only makes sense for types whose labelB is actually "REPS";
        // DURATION/DISTANCE fields hold time/distance strings, not counts (issue #4b).
        val weightAccept: ((String) -> Boolean)? =
            if (type == ExerciseType.WEIGHTS || type == ExerciseType.WEIGHT_DISTANCE) SetInputRules::acceptWeight else null
        val repsAccept: ((String) -> Boolean)? =
            if (type == ExerciseType.WEIGHTS || type == ExerciseType.BODYWEIGHT) SetInputRules::acceptReps else null

        var normalCounter = 0
        sets.forEachIndexed { index, set ->
            val normalNumber = if (set.status == SetStatus.NORMAL) ++normalCounter else normalCounter + 1
            val prev = previousSets?.getOrNull(index)
            val prevLine1 = prev?.previousPrimaryLabel(type, unit)
            val rangeShown = repRangeEnabled && type.supportsRepRange() && set.repRangeMin.isNotBlank() && set.repRangeMax.isNotBlank()
            val placeholderB = if (rangeShown) "${set.repRangeMin}-${set.repRangeMax}" else schema.placeholderB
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
                if (showPrevious) {
                    PreviousCell(
                        line1 = prevLine1,
                        rpe = prev?.rpe,
                        onClick = if (prevLine1 != null) {
                            { onFieldChange(index, prev?.valueA, prev?.valueB, prev?.rpe) }
                        } else null,
                        modifier = Modifier.width(previousColumnWidth),
                    )
                }
                val highlighted = mode == SetTableMode.ACTIVE && set.completed
                SetValueField(
                    value = set.valueA,
                    onValueChange = { onFieldChange(index, it, null, null) },
                    placeholder = schema.placeholderA,
                    highlighted = highlighted,
                    keyboardType = keyboardTypeA(type),
                    accept = weightAccept,
                    modifier = if (valueAWidth != null) Modifier.width(valueAWidth) else Modifier.weight(1f),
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
                        accept = repsAccept,
                        modifier = if (valueBWidth != null) Modifier.width(valueBWidth) else Modifier.weight(1f),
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
                        placeholder = RPE_PLACEHOLDER,
                        highlighted = highlighted,
                        keyboardType = KeyboardType.Decimal,
                        textColor = rpeColor,
                        accept = SetInputRules::acceptRpe,
                        modifier = if (rpeWidth != null) Modifier.width(rpeWidth) else Modifier.weight(1f),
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

/**
 * Two-line "PREVIOUS" cell (issue #4a): `weight×reps` over `@rpe`. Line 2 is omitted when the
 * prior set had no RPE, so line 1 centres alone. Tapping a populated cell fills the row from it.
 */
@Composable
private fun PreviousCell(line1: String?, rpe: String?, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val colors = RepVaultTheme.colors
    Column(
        modifier = modifier
            .height(34.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = if (line1 != null) "Previous: $line1" + (rpe?.let { " at RPE $it" } ?: "") else "No previous data" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (line1 == null) {
            Text(text = "—", style = RepVaultTheme.typography.monoChartLabel, color = colors.textVeryDim)
        } else {
            Text(text = line1, style = RepVaultTheme.typography.monoChartLabel, color = colors.textTertiary)
            if (!rpe.isNullOrBlank()) {
                Text(text = "@$rpe", style = RepVaultTheme.typography.monoChartLabel, color = colors.textVeryDim)
            }
        }
    }
}

/** Right-to-left swipe reveals a "Remove" button that must be explicitly tapped - swiping alone
 * never deletes the set (issue #10). Tapping the row while open closes it again without removing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDeleteSetRow(onRemove: () -> Unit, content: @Composable () -> Unit) {
    val colors = RepVaultTheme.colors
    val scope = rememberCoroutineScope()
    val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { true })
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
                    .clickable(onClick = onRemove)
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.cardSurface)
                .clickable(enabled = dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                    scope.launch { dismissState.reset() }
                },
        ) {
            content()
        }
    }
}
