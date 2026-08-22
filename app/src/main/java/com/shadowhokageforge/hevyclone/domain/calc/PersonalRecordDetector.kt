package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise

/**
 * [ASSUMPTION] Flags a completed weight-based set as a PR when its weight exceeds the heaviest
 * weight previously recorded for that exercise. Not specified by the prototype (its PR flags are
 * fixture data - see plan §12); this is the simplest common definition of "personal record" for
 * a weight-lifting tracker.
 */
object PersonalRecordDetector {

    /** [priorMaxWeightKgByExerciseId] should reflect completed history strictly before this workout. */
    fun flagPersonalRecords(
        exercises: List<WorkoutExercise>,
        priorMaxWeightKgByExerciseId: Map<Long, Double>,
    ): List<WorkoutExercise> {
        val runningMax = priorMaxWeightKgByExerciseId.toMutableMap()

        return exercises.map { exercise ->
            if (exercise.type != ExerciseType.WEIGHTS) return@map exercise

            val updatedSets = exercise.sets.map { set ->
                if (!set.completed) return@map set
                val weightKg = set.valueA.toDoubleOrNull() ?: return@map set
                val priorMax = runningMax[exercise.exerciseId] ?: 0.0
                if (weightKg > priorMax) {
                    runningMax[exercise.exerciseId] = weightKg
                    set.copy(personalRecord = true)
                } else {
                    set.copy(personalRecord = false)
                }
            }
            exercise.copy(sets = updatedSets)
        }
    }
}
