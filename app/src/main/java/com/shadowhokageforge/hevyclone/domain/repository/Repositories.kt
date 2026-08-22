package com.shadowhokageforge.hevyclone.domain.repository

import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.CompletedWorkout
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.RootTab
import com.shadowhokageforge.hevyclone.domain.model.SyncState
import com.shadowhokageforge.hevyclone.domain.model.UserPrefs
import com.shadowhokageforge.hevyclone.domain.model.WorkoutRoutine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ExerciseRepository {
    fun observeAll(): Flow<List<Exercise>>
    suspend fun getById(id: Long): Exercise?
    /** Returns the new exercise's id. */
    suspend fun addCustom(exercise: Exercise): Long
}

interface RoutineRepository {
    fun observeAll(): Flow<List<WorkoutRoutine>>
    suspend fun getById(id: String): WorkoutRoutine?
    suspend fun upsert(routine: WorkoutRoutine)
    suspend fun delete(id: String)
}

interface WorkoutRepository {
    fun observeHistory(): Flow<List<CompletedWorkout>>
    suspend fun getById(id: String): CompletedWorkout?
    suspend fun insert(workout: CompletedWorkout)
    /** Replaces an existing workout's exercises/sets in place (Edit Workout Session). */
    suspend fun update(workout: CompletedWorkout)
    suspend fun delete(id: String)

    /** Heaviest completed weight (kg) ever logged per exercise id, for PR detection. */
    suspend fun maxWeightKgByExerciseId(): Map<Long, Double>
}

/** Persists the in-progress active session so it survives process death (navigation.md §13). */
interface ActiveSessionRepository {
    suspend fun save(snapshotJson: String)
    suspend fun clear()
    suspend fun load(): String?
}

interface PreferencesRepository {
    val prefs: Flow<UserPrefs>
    suspend fun setUnit(unit: WeightUnit)
    suspend fun setStartTab(tab: RootTab)
    suspend fun setDefaultRestSeconds(seconds: Int)
    suspend fun setShowPrBadges(show: Boolean)
}

/** The prototype's sync button is simulated (contract §12) - this is a mock, not a real backend. */
interface SyncRepository {
    val state: StateFlow<SyncState>
    suspend fun sync()
}
