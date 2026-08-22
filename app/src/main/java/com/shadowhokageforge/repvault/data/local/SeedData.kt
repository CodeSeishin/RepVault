package com.shadowhokageforge.repvault.data.local

import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine

/**
 * Prototype fixtures, extracted verbatim from the bundle's `library`/`routines`/`history`
 * (plan §12). The 28-exercise library ids match the prototype's ids exactly, since routines
 * below reference them by id the same way the prototype does.
 */
object SeedData {

    private fun ex(
        id: Long, name: String, muscle: MuscleGroup, type: ExerciseType,
    ) = Exercise(id = id, name = name, primaryMuscles = listOf(muscle), type = type)

    val exercises: List<Exercise> = listOf(
        ex(1, "Bench Press (Barbell)", MuscleGroup.CHEST, ExerciseType.WEIGHTS),
        ex(2, "Incline Dumbbell Press", MuscleGroup.CHEST, ExerciseType.WEIGHTS),
        ex(3, "Cable Fly", MuscleGroup.CHEST, ExerciseType.WEIGHTS),
        ex(4, "Push Up", MuscleGroup.CHEST, ExerciseType.BODYWEIGHT),
        ex(5, "Pull Up", MuscleGroup.LATS, ExerciseType.BODYWEIGHT),
        ex(6, "Lat Pulldown (Cable)", MuscleGroup.LATS, ExerciseType.WEIGHTS),
        ex(7, "Barbell Row", MuscleGroup.UPPER_BACK, ExerciseType.WEIGHTS),
        ex(8, "Seated Cable Row", MuscleGroup.UPPER_BACK, ExerciseType.WEIGHTS),
        ex(9, "Face Pull", MuscleGroup.TRAPS, ExerciseType.WEIGHTS),
        ex(10, "Deadlift (Barbell)", MuscleGroup.LOWER_BACK, ExerciseType.WEIGHTS),
        ex(11, "Romanian Deadlift", MuscleGroup.HAMSTRINGS, ExerciseType.WEIGHTS),
        ex(12, "Back Squat (Barbell)", MuscleGroup.QUADRICEPS, ExerciseType.WEIGHTS),
        ex(13, "Leg Press", MuscleGroup.QUADRICEPS, ExerciseType.WEIGHTS),
        ex(14, "Leg Extension", MuscleGroup.QUADRICEPS, ExerciseType.WEIGHTS),
        ex(15, "Walking Lunge", MuscleGroup.GLUTES, ExerciseType.WEIGHTS),
        ex(16, "Hip Thrust", MuscleGroup.GLUTES, ExerciseType.WEIGHTS),
        ex(17, "Standing Calf Raise", MuscleGroup.CALVES, ExerciseType.WEIGHTS),
        ex(18, "Overhead Press (Barbell)", MuscleGroup.SHOULDERS, ExerciseType.WEIGHTS),
        ex(19, "Lateral Raise (Dumbbell)", MuscleGroup.SHOULDERS, ExerciseType.WEIGHTS),
        ex(20, "Barbell Curl", MuscleGroup.BICEPS, ExerciseType.WEIGHTS),
        ex(21, "Hammer Curl", MuscleGroup.BICEPS, ExerciseType.WEIGHTS),
        ex(22, "Triceps Rope Pushdown", MuscleGroup.TRICEPS, ExerciseType.WEIGHTS),
        ex(23, "Skull Crusher", MuscleGroup.TRICEPS, ExerciseType.WEIGHTS),
        ex(24, "Plank", MuscleGroup.ABDOMINALS, ExerciseType.DURATION),
        ex(25, "Hanging Leg Raise", MuscleGroup.ABDOMINALS, ExerciseType.BODYWEIGHT),
        ex(26, "Running (Outdoor)", MuscleGroup.CARDIO, ExerciseType.DISTANCE),
        ex(27, "Rowing Machine", MuscleGroup.CARDIO, ExerciseType.DISTANCE),
        ex(28, "Farmers Walk", MuscleGroup.FULL_BODY, ExerciseType.WEIGHT_DISTANCE),
    )

    private fun routine(id: String, name: String, exerciseIds: List<Long>) =
        WorkoutRoutine(id, name, exerciseIds.map { RoutineExerciseConfig(exerciseId = it) })

    val routines: List<WorkoutRoutine> = listOf(
        routine("r1", "Push A", listOf(1, 18, 2, 19, 22)),
        routine("r2", "Pull A", listOf(5, 7, 8, 21, 9)),
        routine("r3", "Leg Day", listOf(12, 11, 13, 17)),
        routine("r4", "Zone 2 + Core", listOf(26, 24, 25)),
    )
}
