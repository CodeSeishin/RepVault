package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise

/**
 * [PRODUCT OVERRIDE] The prototype sums weight*reps over EVERY set regardless of completion
 * or exercise type. Per explicit product requirement (plan §1, override #1) we instead sum
 * only completed sets of weight-based (WEIGHTS) exercises, since that is the only type where
 * a "weight x reps" volume is physically meaningful.
 */
object VolumeCalculator {

    /** Total volume in kg (canonical storage unit). */
    fun totalVolumeKg(exercises: List<WorkoutExercise>): Double =
        exercises
            .filter { it.type == ExerciseType.WEIGHTS }
            .sumOf { exercise ->
                exercise.sets
                    .filter { it.completed }
                    .sumOf { set ->
                        val weightKg = set.valueA.toDoubleOrNull() ?: 0.0
                        val reps = set.valueB.toDoubleOrNull() ?: 0.0
                        weightKg * reps
                    }
            }

    fun completedSetCount(exercises: List<WorkoutExercise>): Int =
        exercises.sumOf { exercise -> exercise.sets.count { it.completed } }

    fun totalSetCount(exercises: List<WorkoutExercise>): Int =
        exercises.sumOf { it.sets.size }
}
