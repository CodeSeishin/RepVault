package com.shadowhokageforge.hevyclone.data.local

import com.shadowhokageforge.hevyclone.domain.model.CompletedWorkout
import com.shadowhokageforge.hevyclone.domain.model.Equipment
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.MuscleGroup
import com.shadowhokageforge.hevyclone.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.hevyclone.domain.model.SetStatus
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutRoutine
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    muscle = MuscleGroup.valueOf(muscle),
    secondaryMuscle = secondaryMuscle?.let { MuscleGroup.valueOf(it) },
    equipment = Equipment.valueOf(equipment),
    type = ExerciseType.valueOf(type),
    isCustom = isCustom,
)

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    muscle = muscle.name,
    secondaryMuscle = secondaryMuscle?.name,
    equipment = equipment.name,
    type = type.name,
    isCustom = isCustom,
)

fun WorkoutRoutine.toEntity(sortOrder: Int): RoutineEntity =
    RoutineEntity(id = id, name = name, sortOrder = sortOrder)

fun WorkoutRoutine.toExerciseEntities(): List<RoutineExerciseEntity> =
    items.mapIndexed { index, item ->
        RoutineExerciseEntity(
            routineId = id,
            exerciseId = item.exerciseId,
            position = index,
            restSeconds = item.restSeconds,
            note = item.note,
            repRangeEnabled = item.repRangeEnabled,
            repRangeMin = item.repRangeMin,
            repRangeMax = item.repRangeMax,
        )
    }

fun RoutineExerciseEntity.toDomain(): RoutineExerciseConfig = RoutineExerciseConfig(
    exerciseId = exerciseId,
    restSeconds = restSeconds,
    note = note,
    repRangeEnabled = repRangeEnabled,
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
)

fun RoutineEntity.toDomain(items: List<RoutineExerciseConfig>): WorkoutRoutine =
    WorkoutRoutine(id = id, name = name, items = items)

fun WorkoutSetEntity.toDomain(): WorkoutSet = WorkoutSet(
    status = SetStatus.valueOf(status),
    valueA = valueA,
    valueB = valueB,
    rpe = rpe,
    completed = completed,
    personalRecord = personalRecord,
)

fun WorkoutSet.toEntity(workoutExerciseKey: String, position: Int): WorkoutSetEntity = WorkoutSetEntity(
    workoutExerciseKey = workoutExerciseKey,
    status = status.name,
    valueA = valueA,
    valueB = valueB,
    rpe = rpe,
    completed = completed,
    personalRecord = personalRecord,
    position = position,
)

fun WorkoutExerciseEntity.toDomain(sets: List<WorkoutSet>): WorkoutExercise = WorkoutExercise(
    key = key,
    exerciseId = exerciseId,
    name = name,
    muscle = MuscleGroup.valueOf(muscle),
    type = ExerciseType.valueOf(type),
    note = note,
    restSeconds = restSeconds,
    repRangeEnabled = repRangeEnabled,
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
    sets = sets,
)

fun WorkoutExercise.toEntity(workoutId: String, position: Int): WorkoutExerciseEntity = WorkoutExerciseEntity(
    key = key,
    workoutId = workoutId,
    exerciseId = exerciseId,
    name = name,
    muscle = muscle.name,
    type = type.name,
    note = note,
    restSeconds = restSeconds,
    repRangeEnabled = repRangeEnabled,
    position = position,
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
)

fun WorkoutEntity.toDomain(exercises: List<WorkoutExercise>): CompletedWorkout = CompletedWorkout(
    id = id,
    title = title,
    startedAtEpochMillis = startedAtEpochMillis,
    durationSeconds = durationSeconds,
    exercises = exercises,
    description = description,
    photoCaptions = if (photoCaptionsJson.isBlank()) emptyList() else json.decodeFromString(photoCaptionsJson),
)

fun CompletedWorkout.toEntity(): WorkoutEntity = WorkoutEntity(
    id = id,
    title = title,
    startedAtEpochMillis = startedAtEpochMillis,
    durationSeconds = durationSeconds,
    description = description,
    photoCaptionsJson = json.encodeToString(photoCaptions),
)
