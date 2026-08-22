package com.shadowhokageforge.repvault.data.local

import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Equipment
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import java.time.LocalDateTime
import java.time.ZoneId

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

    private val byId = exercises.associateBy { it.id }
    private fun name(id: Long) = byId.getValue(id).name

    private fun routine(id: String, name: String, exerciseIds: List<Long>) =
        WorkoutRoutine(id, name, exerciseIds.map { RoutineExerciseConfig(exerciseId = it) })

    val routines: List<WorkoutRoutine> = listOf(
        routine("r1", "Push A", listOf(1, 18, 2, 19, 22)),
        routine("r2", "Pull A", listOf(5, 7, 8, 21, 9)),
        routine("r3", "Leg Day", listOf(12, 11, 13, 17)),
        routine("r4", "Zone 2 + Core", listOf(26, 24, 25)),
    )

    private fun epochMillis(y: Int, mo: Int, d: Int, h: Int, min: Int): Long =
        LocalDateTime.of(y, mo, d, h, min).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun set(
        a: String = "", b: String = "", rpe: String = "",
        status: SetStatus = SetStatus.NORMAL, pr: Boolean = false,
    ) = WorkoutSet(status = status, valueA = a, valueB = b, rpe = rpe, completed = true, personalRecord = pr)

    private fun exerciseEntry(exerciseId: Long, sets: List<WorkoutSet>) = WorkoutExercise(
        key = "seed-$exerciseId-${sets.hashCode()}",
        exerciseId = exerciseId,
        name = name(exerciseId),
        muscles = byId.getValue(exerciseId).primaryMuscles,
        type = byId.getValue(exerciseId).type,
        sets = sets,
    )

    val historyWorkouts: List<CompletedWorkout> = listOf(
        CompletedWorkout(
            id = "w1",
            title = "Evening Push",
            startedAtEpochMillis = epochMillis(2026, 8, 19, 18, 42),
            durationSeconds = 74 * 60L,
            description = "Chest felt strong today. Hit 92.5 kg on bench for the first time, " +
                "then kept accessories light.",
            photoCaptions = listOf("gym photo — bench setup", "gym photo — front pose", "gym photo — plate math"),
            exercises = listOf(
                exerciseEntry(1, listOf(
                    set("80", "8", "7"),
                    set("85", "6", "8"),
                    set("92.5", "4", "9.5", pr = true),
                    set("85", "6", "9"),
                )),
                exerciseEntry(2, listOf(
                    set("30", "10", "7.5"),
                    set("32.5", "9", "8.5", pr = true),
                    set("32.5", "7", "10"),
                )),
                exerciseEntry(3, listOf(
                    set("20", "14"),
                    set("22.5", "12"),
                    set("22.5", "11"),
                )),
                exerciseEntry(22, listOf(
                    set("30", "15"),
                    set("32.5", "12"),
                    set("32.5", "10", status = SetStatus.FAILURE),
                )),
            ),
        ),
        CompletedWorkout(
            id = "w2",
            title = "Leg Day",
            startedAtEpochMillis = epochMillis(2026, 8, 17, 7, 5),
            durationSeconds = 92 * 60L,
            description = "Squats felt heavy from the warmups but the top set moved fine. " +
                "Legs cooked by the calf work.",
            photoCaptions = listOf("gym photo — squat rack"),
            exercises = listOf(
                exerciseEntry(12, listOf(
                    set("100", "6", "7"),
                    set("110", "5", "8.5"),
                    set("120", "3", "10", pr = true),
                    set("110", "5", "9"),
                )),
                exerciseEntry(11, listOf(
                    set("90", "8"),
                    set("95", "8"),
                    set("95", "7"),
                )),
                exerciseEntry(13, listOf(
                    set("180", "12"),
                    set("200", "10"),
                    set("200", "9", status = SetStatus.DROP),
                )),
                exerciseEntry(17, listOf(
                    set("60", "16"),
                    set("60", "14"),
                    set("60", "12"),
                )),
            ),
        ),
        CompletedWorkout(
            id = "w3",
            title = "Zone 2 + Core",
            startedAtEpochMillis = epochMillis(2026, 8, 15, 8, 12),
            durationSeconds = 52 * 60L,
            description = "Easy aerobic run along the river, then core work at home. " +
                "Kept heart rate under 145.",
            photoCaptions = listOf("gym photo — route map", "gym photo — post-run"),
            exercises = listOf(
                exerciseEntry(26, listOf(
                    set(a = "6.40", b = "38:20"),
                )),
                exerciseEntry(24, listOf(
                    set(b = "2:00"),
                    set(b = "2:00"),
                    set(b = "1:30", status = SetStatus.FAILURE),
                )),
                exerciseEntry(25, listOf(
                    set(b = "14"),
                    set(b = "12"),
                    set(b = "10"),
                )),
            ),
        ),
    )
}
