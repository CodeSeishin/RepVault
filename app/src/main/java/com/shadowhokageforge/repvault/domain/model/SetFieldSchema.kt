package com.shadowhokageforge.repvault.domain.model

import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit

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

/** Rep range (min/max target) only applies to rep-based types. */
fun ExerciseType.supportsRepRange(): Boolean = this == ExerciseType.WEIGHTS || this == ExerciseType.BODYWEIGHT

fun ExerciseType.fieldSchema(
    unit: WeightUnit,
    repRangeEnabled: Boolean,
    repRangeMin: String = "",
    repRangeMax: String = "",
): SetFieldSchema {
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

    val labelApplies = repRangeEnabled && supportsRepRange()
    val rangeApplies = labelApplies && repRangeMin.isNotBlank() && repRangeMax.isNotBlank()
    return base.copy(
        labelB = if (labelApplies) "REP RANGE" else base.labelB,
        placeholderB = if (rangeApplies) "$repRangeMin-$repRangeMax" else base.placeholderB,
    )
}

/**
 * Compact "value×value" label for the PREVIOUS column (issue #4a) - terser than Workout Detail's
 * labels since it must fit two lines inside a 34dp row. Null when this set recorded no data.
 */
fun WorkoutSet.previousPrimaryLabel(type: ExerciseType, unit: WeightUnit): String? {
    if (valueA.isBlank() && valueB.isBlank()) return null
    return when (type) {
        ExerciseType.WEIGHTS, ExerciseType.WEIGHT_DISTANCE -> "${UnitConverter.weightValueLabel(valueA, unit)}×$valueB"
        ExerciseType.BODYWEIGHT, ExerciseType.DURATION -> valueB
        ExerciseType.DISTANCE -> "$valueA ${UnitConverter.distanceLabel(unit).lowercase()} · $valueB"
    }
}
