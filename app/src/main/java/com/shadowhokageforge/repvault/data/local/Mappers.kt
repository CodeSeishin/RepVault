package com.shadowhokageforge.repvault.data.local

import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Equipment
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.UserProfile
import com.shadowhokageforge.repvault.domain.model.WeightEntry
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

private fun joinMuscles(muscles: List<MuscleGroup>): String = muscles.joinToString(",") { it.name }
private fun splitMuscles(value: String): List<MuscleGroup> =
    if (value.isBlank()) emptyList() else value.split(",").map { MuscleGroup.valueOf(it) }

private fun joinCsv(values: List<String>): String = values.joinToString(",")
private fun splitCsv(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(",")

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    primaryMuscles = splitMuscles(primaryMuscles),
    secondaryMuscles = splitMuscles(secondaryMuscles),
    equipment = Equipment.valueOf(equipment),
    type = ExerciseType.valueOf(type),
    isCustom = isCustom,
)

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    id = id,
    name = name,
    primaryMuscles = joinMuscles(primaryMuscles),
    secondaryMuscles = joinMuscles(secondaryMuscles),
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
            repRangeMinsCsv = joinCsv(item.repRangeMins),
            repRangeMaxsCsv = joinCsv(item.repRangeMaxs),
        )
    }

fun RoutineExerciseEntity.toDomain(): RoutineExerciseConfig = RoutineExerciseConfig(
    exerciseId = exerciseId,
    restSeconds = restSeconds,
    note = note,
    repRangeEnabled = repRangeEnabled,
    repRangeMins = splitCsv(repRangeMinsCsv),
    repRangeMaxs = splitCsv(repRangeMaxsCsv),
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
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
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
    repRangeMin = repRangeMin,
    repRangeMax = repRangeMax,
)

fun WorkoutExerciseEntity.toDomain(sets: List<WorkoutSet>): WorkoutExercise = WorkoutExercise(
    key = key,
    exerciseId = exerciseId,
    name = name,
    muscles = splitMuscles(muscles),
    type = ExerciseType.valueOf(type),
    note = note,
    restSeconds = restSeconds,
    repRangeEnabled = repRangeEnabled,
    sets = sets,
)

fun WorkoutExercise.toEntity(workoutId: String, position: Int): WorkoutExerciseEntity = WorkoutExerciseEntity(
    key = key,
    workoutId = workoutId,
    exerciseId = exerciseId,
    name = name,
    muscles = joinMuscles(muscles),
    type = type.name,
    note = note,
    restSeconds = restSeconds,
    repRangeEnabled = repRangeEnabled,
    position = position,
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

fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
    name = name,
    ageYears = ageYears,
    heightCm = heightCm,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun UserProfile.toEntity(): UserProfileEntity = UserProfileEntity(
    name = name,
    ageYears = ageYears,
    heightCm = heightCm,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun WeightEntryEntity.toDomain(): WeightEntry = WeightEntry(
    id = id,
    weightKg = weightKg,
    recordedAtEpochMillis = recordedAtEpochMillis,
)

fun WeightEntry.toEntity(): WeightEntryEntity = WeightEntryEntity(
    id = id,
    weightKg = weightKg,
    recordedAtEpochMillis = recordedAtEpochMillis,
)
