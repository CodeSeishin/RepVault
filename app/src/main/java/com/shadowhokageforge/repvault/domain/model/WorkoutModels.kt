package com.shadowhokageforge.repvault.domain.model

import kotlinx.serialization.Serializable

/** Set status cycle: NORMAL -> WARMUP -> FAILURE -> DROP -> NORMAL (contract §9). */
@Serializable
enum class SetStatus {
    NORMAL, WARMUP, FAILURE, DROP;

    fun next(): SetStatus = when (this) {
        NORMAL -> WARMUP
        WARMUP -> FAILURE
        FAILURE -> DROP
        DROP -> NORMAL
    }
}

/**
 * A single set. [valueA]/[valueB]/[rpe] are raw string input values (matching the prototype's
 * string-typed fields) so editing never fights formatting mid-keystroke; parsing happens only
 * where a calculation needs a number.
 */
@Serializable
data class WorkoutSet(
    val status: SetStatus = SetStatus.NORMAL,
    val valueA: String = "",
    val valueB: String = "",
    val rpe: String = "",
    val completed: Boolean = false,
    /** Manually flagged for seed fixtures; live sessions use PersonalRecordDetector. */
    val personalRecord: Boolean = false,
    /** Target rep range for this specific set (e.g. "8"/"12") - each set has its own range,
     * shown as a placeholder ("8-12") when performing, not stored as a real value (issue #1). */
    val repRangeMin: String = "",
    val repRangeMax: String = "",
)

/** rest timer cycle values, seconds (ui-spec.md §14) */
val REST_TIMER_OPTIONS = listOf(0, 30, 45, 60, 90, 120, 180)
const val DEFAULT_REST_SECONDS = 90

/** An exercise placed inside a routine draft or an active/completed workout. */
@Serializable
data class WorkoutExercise(
    val key: String,
    val exerciseId: Long,
    val name: String,
    val muscles: List<MuscleGroup>,
    val type: ExerciseType,
    val note: String = "",
    val restSeconds: Int = DEFAULT_REST_SECONDS,
    /** Whether target rep ranges are shown/edited for this exercise's sets (each set below
     * carries its own [WorkoutSet.repRangeMin]/[WorkoutSet.repRangeMax]). */
    val repRangeEnabled: Boolean = false,
    val sets: List<WorkoutSet> = emptyList(),
)

/** Whether [this] set has the values a given type needs before it can be marked complete. */
fun WorkoutSet.isFilled(type: ExerciseType): Boolean = when (type) {
    ExerciseType.WEIGHTS -> valueA.isNotBlank() && valueB.isNotBlank()
    ExerciseType.BODYWEIGHT -> valueB.isNotBlank()
    ExerciseType.DURATION -> valueB.isNotBlank()
    ExerciseType.DISTANCE -> valueA.isNotBlank() && valueB.isNotBlank()
    ExerciseType.WEIGHT_DISTANCE -> valueA.isNotBlank() && valueB.isNotBlank()
}

/** Per-exercise configuration stored on a routine - which exercise, and its template settings.
 * Sets themselves are NOT persisted here; a routine always materializes 3 empty sets when
 * started or edited (plan §12 - "routines store exercise ids only"). */
data class RoutineExerciseConfig(
    val exerciseId: Long,
    val restSeconds: Int = DEFAULT_REST_SECONDS,
    val note: String = "",
    val repRangeEnabled: Boolean = false,
    /** One entry per templated set, aligned by position - materializing the routine creates
     * exactly this many sets when rep range is enabled (issue #1), else the usual 3 empty sets. */
    val repRangeMins: List<String> = emptyList(),
    val repRangeMaxs: List<String> = emptyList(),
)

data class WorkoutRoutine(
    val id: String,
    val name: String,
    val items: List<RoutineExerciseConfig>,
)

data class CompletedWorkout(
    val id: String,
    val title: String,
    val startedAtEpochMillis: Long,
    val durationSeconds: Long,
    val exercises: List<WorkoutExercise>,
    val description: String = "",
    val photoCaptions: List<String> = emptyList(),
)

data class MuscleSplitSlice(
    val muscle: MuscleGroup,
    val percent: Int,
)

@Serializable
enum class PickerTarget {
    ROUTINE_DRAFT,
    ACTIVE_WORKOUT,
    WORKOUT_EDIT,
}

enum class ChartMetric { VOLUME, HOURS }
enum class ChartRange { THREE_MONTHS, ONE_YEAR, ALL_TIME }

data class ChartBar(val label: String, val percent: Int, val isLatest: Boolean)
data class ChartData(val caption: String, val total: String, val bars: List<ChartBar>)

sealed interface SyncState {
    /** "2 SESSIONS PENDING UPLOAD" - a hardcoded prototype literal, unrelated to real history size (plan §13.10). */
    data class Pending(val sessionsPending: Int = 2) : SyncState
    data class Syncing(val sessionsCount: Int) : SyncState
    data object SyncedJustNow : SyncState
}

data class ProfileStats(
    val workoutCount: Int,
    val totalHours: Int,
    val personalRecords: Int,
)

data class UserPrefs(
    val unit: com.shadowhokageforge.repvault.core.units.WeightUnit =
        com.shadowhokageforge.repvault.core.units.WeightUnit.KG,
    val startTab: RootTab = RootTab.HISTORY,
    val defaultRestSeconds: Int = DEFAULT_REST_SECONDS,
    val showPrBadges: Boolean = true,
)

enum class RootTab { HISTORY, WORKOUT, PROFILE }

data class UserProfile(
    val name: String,
    val ageYears: Int? = null,
    val heightCm: Double? = null,
    val createdAtEpochMillis: Long,
)

data class WeightEntry(
    val id: Long = 0,
    val weightKg: Double,
    val recordedAtEpochMillis: Long,
)
