package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.UnitConverter
import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import kotlin.math.roundToInt

/**
 * Estimated 1RM, matching the prototype's `weight * (1 + reps/30)` verbatim (contract §10).
 * The prototype converts to the display unit BEFORE multiplying - reproduced exactly since
 * rounding differs depending on operation order.
 */
object OneRepMax {

    /** Returns null when the type isn't weight-based or the weight field is blank ("-" in UI). */
    fun estimateLabel(type: ExerciseType, set: WorkoutSet, unit: WeightUnit): String? {
        if (type != ExerciseType.WEIGHTS) return null
        val weightKg = set.valueA.toDoubleOrNull() ?: return null
        val reps = set.valueB.toDoubleOrNull() ?: return null
        val displayWeight = UnitConverter.kgToDisplay(weightKg, unit)
        val oneRm = (displayWeight * (1.0 + reps / 30.0)).roundToInt()
        return "$oneRm ${unit.label}"
    }
}
