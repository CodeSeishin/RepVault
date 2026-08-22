package com.shadowhokageforge.repvault.domain.calc

import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.MuscleSplitSlice
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import kotlin.math.roundToInt

/**
 * [PRODUCT OVERRIDE] The prototype's split is `round(100 / min(4, exerciseCount))` over the
 * first 4 exercises, with no muscle dedupe (three chest lifts -> three "Chest" rows). Per
 * explicit product requirement (plan §1, override #3) this is volume-weighted and deduped.
 *
 * "Volume" here is a simple effort proxy, not a physiological load model (contract §10
 * explicitly warns against inventing sophisticated weighting): weight*reps for weight sets,
 * weight*distance for weight+distance sets, reps for bodyweight sets, and raw duration/distance
 * for the remaining types. These aren't dimensionally comparable, but they let every exercise
 * type - including a workout with no weight training at all - contribute proportionally
 * instead of collapsing to a divide-by-zero.
 */
object MuscleSplitCalculator {

    fun compute(exercises: List<WorkoutExercise>): List<MuscleSplitSlice> {
        if (exercises.isEmpty()) return emptyList()

        val effortByMuscle = LinkedHashMap<MuscleGroup, Double>()
        for (exercise in exercises) {
            val effort = exercise.sets.sumOf { set -> setEffort(exercise.type, set.valueA, set.valueB) }
            val muscles = exercise.muscles.ifEmpty { listOf(MuscleGroup.OTHER) }
            val share = effort / muscles.size
            muscles.forEach { m -> effortByMuscle[m] = (effortByMuscle[m] ?: 0.0) + share }
        }

        val totalEffort = effortByMuscle.values.sum()
        val muscles = effortByMuscle.keys.toList()

        val rawPercents = if (totalEffort > 0.0) {
            muscles.map { m -> (effortByMuscle.getValue(m) / totalEffort) * 100.0 }
        } else {
            // No quantifiable effort on any set (e.g. all fields blank) - fall back to equal split.
            muscles.map { 100.0 / muscles.size }
        }

        return muscles.zip(rawPercents) { muscle, pct -> MuscleSplitSlice(muscle, pct.roundToInt()) }
            .sortedByDescending { it.percent }
    }

    private fun setEffort(type: ExerciseType, valueA: String, valueB: String): Double = when (type) {
        ExerciseType.WEIGHTS -> (valueA.toDoubleOrNull() ?: 0.0) * (valueB.toDoubleOrNull() ?: 0.0)
        ExerciseType.WEIGHT_DISTANCE -> (valueA.toDoubleOrNull() ?: 0.0) * (valueB.toDoubleOrNull() ?: 0.0)
        ExerciseType.BODYWEIGHT -> valueB.toDoubleOrNull() ?: 0.0
        ExerciseType.DURATION -> Formatters.parseDurationToSeconds(valueB)
        ExerciseType.DISTANCE -> valueA.toDoubleOrNull() ?: 0.0
    }
}
