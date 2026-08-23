package com.shadowhokageforge.repvault.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Enum columns are stored as their `.name` string and parsed back manually - no TypeConverters. */

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Comma-joined [MuscleGroup] names - multi-select (issue #3). */
    val primaryMuscles: String,
    val secondaryMuscles: String,
    val equipment: String,
    val type: String,
    val isCustom: Boolean,
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sortOrder: Int,
)

@Entity(tableName = "routine_exercises")
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: String,
    val exerciseId: Long,
    val position: Int,
    val restSeconds: Int = 90,
    val note: String = "",
    val repRangeEnabled: Boolean = false,
    /** Comma-joined, one entry per templated set (issue #1). */
    val repRangeMinsCsv: String = "",
    val repRangeMaxsCsv: String = "",
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startedAtEpochMillis: Long,
    val durationSeconds: Long,
    val description: String,
    /** JSON-encoded List<String>. */
    val photoCaptionsJson: String,
)

@Entity(tableName = "workout_exercises")
data class WorkoutExerciseEntity(
    @PrimaryKey val key: String,
    val workoutId: String,
    val exerciseId: Long,
    val name: String,
    /** Comma-joined [MuscleGroup] names - multi-select (issue #3). */
    val muscles: String,
    val type: String,
    val note: String,
    val restSeconds: Int,
    val repRangeEnabled: Boolean,
    val position: Int,
)

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutExerciseKey: String,
    val status: String,
    val valueA: String,
    val valueB: String,
    val rpe: String,
    val completed: Boolean,
    val personalRecord: Boolean,
    val position: Int,
    val repRangeMin: String = "",
    val repRangeMax: String = "",
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 0,
    val snapshotJson: String,
)

/** Single row, mirroring [ActiveSessionEntity] - the app has exactly one local profile (issue #2). */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val ageYears: Int?,
    val heightCm: Double?,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "weight_entries")
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Double,
    val recordedAtEpochMillis: Long,
)
