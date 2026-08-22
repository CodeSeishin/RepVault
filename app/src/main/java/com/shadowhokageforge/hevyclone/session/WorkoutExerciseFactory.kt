package com.shadowhokageforge.hevyclone.session

import com.shadowhokageforge.hevyclone.core.IdGenerator
import com.shadowhokageforge.hevyclone.domain.model.DEFAULT_REST_SECONDS
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet

/** Newly-added routine/active exercise items get 3 empty sets (CLAUDE.md "Workout behavior"). */
fun mkWorkoutExercise(exercise: Exercise, restSeconds: Int = DEFAULT_REST_SECONDS): WorkoutExercise =
    WorkoutExercise(
        key = IdGenerator.newItemKey(),
        exerciseId = exercise.id,
        name = exercise.name,
        muscle = exercise.muscle,
        type = exercise.type,
        restSeconds = restSeconds,
        sets = List(3) { WorkoutSet() },
    )
