package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.core.IdGenerator
import com.shadowhokageforge.repvault.domain.model.DEFAULT_REST_SECONDS
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet

/** Newly-added routine/active exercise items get 3 empty sets (CLAUDE.md "Workout behavior"). */
fun mkWorkoutExercise(exercise: Exercise, restSeconds: Int = DEFAULT_REST_SECONDS): WorkoutExercise =
    WorkoutExercise(
        key = IdGenerator.newItemKey(),
        exerciseId = exercise.id,
        name = exercise.name,
        muscles = exercise.primaryMuscles,
        type = exercise.type,
        restSeconds = restSeconds,
        sets = List(3) { WorkoutSet() },
    )

/**
 * Materializes a routine's saved template (rest/note/rep-range) with fresh sets. When rep range
 * is enabled and the routine saved a per-set range template, one set is created per template
 * entry, each pre-loaded with its own range (issue #1); otherwise falls back to 3 empty sets.
 */
fun mkWorkoutExercise(exercise: Exercise, config: RoutineExerciseConfig): WorkoutExercise {
    val sets = if (config.repRangeEnabled && config.repRangeMins.isNotEmpty()) {
        config.repRangeMins.indices.map { i ->
            WorkoutSet(repRangeMin = config.repRangeMins[i], repRangeMax = config.repRangeMaxs.getOrElse(i) { "" })
        }
    } else {
        List(3) { WorkoutSet() }
    }
    return WorkoutExercise(
        key = IdGenerator.newItemKey(),
        exerciseId = exercise.id,
        name = exercise.name,
        muscles = exercise.primaryMuscles,
        type = exercise.type,
        note = config.note,
        restSeconds = config.restSeconds,
        repRangeEnabled = config.repRangeEnabled,
        sets = sets,
    )
}
