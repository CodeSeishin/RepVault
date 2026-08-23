package com.shadowhokageforge.repvault.domain.repository

import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.domain.model.SyncState
import com.shadowhokageforge.repvault.domain.model.UserPrefs
import com.shadowhokageforge.repvault.domain.model.UserProfile
import com.shadowhokageforge.repvault.domain.model.WeightEntry
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ExerciseRepository {
    fun observeAll(): Flow<List<Exercise>>
    suspend fun getById(id: Long): Exercise?
    /** Returns the new exercise's id. */
    suspend fun addCustom(exercise: Exercise): Long
    /** No-ops for a seeded exercise - the DAO's own SQL predicate is the guard, not this call site. */
    suspend fun deleteCustom(id: Long)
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

/** Single local profile row; onboarding gates on [observe] returning non-null (plan §2). */
interface ProfileRepository {
    fun observe(): Flow<UserProfile?>
    suspend fun get(): UserProfile?
    suspend fun save(profile: UserProfile)

    fun observeWeightEntries(): Flow<List<WeightEntry>>
    suspend fun addWeightEntry(entry: WeightEntry): Long
    suspend fun deleteWeightEntry(id: Long)
}
