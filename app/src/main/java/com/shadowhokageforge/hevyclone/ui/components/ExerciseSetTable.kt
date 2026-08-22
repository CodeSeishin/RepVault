package com.shadowhokageforge.hevyclone.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.calc.RpeLevel
import com.shadowhokageforge.hevyclone.domain.calc.RpeLevelCalculator
import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.RPE_PLACEHOLDER
import com.shadowhokageforge.hevyclone.domain.model.SetStatus
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import com.shadowhokageforge.hevyclone.domain.model.fieldSchema
import com.shadowhokageforge.hevyclone.domain.model.isFilled
import com.shadowhokageforge.hevyclone.domain.model.supportsRepRange
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme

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
    modifier: Modifier = Modifier,
    repRangeMin: String = "",
    repRangeMax: String = "",
    showRpe: Boolean = true,
) {
    val colors = HevyTheme.colors
    val schema = type.fieldSchema(unit, repRangeEnabled, repRangeMin, repRangeMax)
    val lastColumnWidth = if (mode == SetTableMode.EDITOR) 30.dp else 32.dp
    val columnGap = if (mode == SetTableMode.EDITOR) 7.dp else 6.dp
    val canToggleRepRange = mode == SetTableMode.EDITOR && onToggleRepRange != null && type.supportsRepRange()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(columnGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "SET", style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.width(38.dp))
            Text(text = schema.labelA, style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            if (canToggleRepRange) {
                Text(
                    text = "${schema.labelB} ▾",
                    style = HevyTheme.typography.monoTableHeader,
                    color = colors.accent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onToggleRepRange!!),
                )
            } else {
                Text(text = schema.labelB, style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            if (showRpe) {
                Text(text = "RPE", style = HevyTheme.typography.monoTableHeader, color = colors.textVeryDim, modifier = Modifier.weight(1f))
            }
            Box(modifier = Modifier.width(lastColumnWidth))
        }

        var normalCounter = 0
        sets.forEachIndexed { index, set ->
            val normalNumber = if (set.status == SetStatus.NORMAL) ++normalCounter else normalCounter + 1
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
                    placeholder = schema.placeholderA,
                    highlighted = highlighted,
                    keyboardType = keyboardTypeA(type),
                    modifier = Modifier.weight(1f),
                )
                SetValueField(
                    value = set.valueB,
                    onValueChange = { onFieldChange(index, null, it, null) },
                    placeholder = schema.placeholderB,
                    highlighted = highlighted,
                    keyboardType = keyboardTypeB(type),
                    modifier = Modifier.weight(1f),
                )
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
    }
}
