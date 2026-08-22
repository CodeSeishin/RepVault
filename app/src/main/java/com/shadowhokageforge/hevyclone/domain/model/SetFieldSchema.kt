package com.shadowhokageforge.hevyclone.domain.model

import com.shadowhokageforge.hevyclone.core.units.UnitConverter
import com.shadowhokageforge.hevyclone.core.units.WeightUnit

/**
 * Column labels/placeholders for a set-input table, derived from exercise type (contract §8).
 * Values match the prototype verbatim - plan §8.
 */
data class SetFieldSchema(
    val labelA: String,
    val labelB: String,
    val placeholderA: String,
    val placeholderB: String,
)

/** RPE placeholder is the literal en dash, matching the prototype. */
const val RPE_PLACEHOLDER = "–"

fun ExerciseType.fieldSchema(unit: WeightUnit, repRangeEnabled: Boolean): SetFieldSchema {
    val base = when (this) {
        ExerciseType.WEIGHTS -> SetFieldSchema(
            labelA = UnitConverter.weightLabel(unit), labelB = "REPS",
            placeholderA = "0", placeholderB = "0",
        )
        ExerciseType.BODYWEIGHT -> SetFieldSchema(
            labelA = "—", labelB = "REPS",
            placeholderA = "—", placeholderB = "0",
        )
        ExerciseType.DURATION -> SetFieldSchema(
            labelA = "—", labelB = "TIME",
            placeholderA = "—", placeholderB = "0:00",
        )
        ExerciseType.DISTANCE -> SetFieldSchema(
            labelA = UnitConverter.distanceLabel(unit), labelB = "TIME",
            placeholderA = "0", placeholderB = "0:00",
        )
        ExerciseType.WEIGHT_DISTANCE -> SetFieldSchema(
            labelA = UnitConverter.weightLabel(unit), labelB = UnitConverter.distanceLabel(unit),
            placeholderA = "0", placeholderB = "0",
        )
    }

    val repRangeApplies = repRangeEnabled && (this == ExerciseType.WEIGHTS || this == ExerciseType.BODYWEIGHT)
    return if (repRangeApplies) {
        base.copy(labelB = "REP RANGE", placeholderB = "8-12")
    } else {
        base
    }
}
