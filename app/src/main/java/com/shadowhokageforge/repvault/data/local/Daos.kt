package com.shadowhokageforge.repvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY id")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: Long): ExerciseEntity?

    @Insert
    suspend fun insert(entity: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ExerciseEntity>)

    /** The `isCustom = 1` predicate is the actual guard - seeded exercises can never match it. */
    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: Long)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY sortOrder")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_exercises ORDER BY routineId, position")
    fun observeRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutine(id: String): RoutineEntity?

    @Query("SELECT * FROM routine_exercises WHERE routineId = :id ORDER BY position")
    suspend fun getRoutineExercises(id: String): List<RoutineExerciseEntity>

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM routines")
    suspend fun maxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(entity: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRoutines(entities: List<RoutineEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercises(routineId: String)

    @Insert
    suspend fun insertRoutineExercises(entities: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutine(id: String)
}

data class ExerciseMaxWeightRow(val exerciseId: Long, val maxWeight: Double)

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY startedAtEpochMillis DESC")
    fun observeWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workout_exercises ORDER BY workoutId, position")
    fun observeWorkoutExercises(): Flow<List<WorkoutExerciseEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY workoutExerciseKey, position")
    fun observeWorkoutSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkout(id: String): WorkoutEntity?

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :id ORDER BY position")
    suspend fun getWorkoutExercises(id: String): List<WorkoutExerciseEntity>

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseKey = :key ORDER BY position")
    suspend fun getWorkoutSets(key: String): List<WorkoutSetEntity>

    @Insert
    suspend fun insertWorkout(entity: WorkoutEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkouts(entities: List<WorkoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(entity: WorkoutEntity)

    @Insert
    suspend fun insertWorkoutExercises(entities: List<WorkoutExerciseEntity>)

    @Insert
    suspend fun insertWorkoutSets(entities: List<WorkoutSetEntity>)

    @Query("DELETE FROM workout_sets WHERE workoutExerciseKey IN (SELECT key FROM workout_exercises WHERE workoutId = :workoutId)")
    suspend fun deleteWorkoutSetsForWorkout(workoutId: String)

    @Query("DELETE FROM workout_exercises WHERE workoutId = :workoutId")
    suspend fun deleteWorkoutExercises(workoutId: String)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkout(id: String)

    @Query(
        """
        SELECT we.exerciseId as exerciseId, MAX(CAST(ws.valueA AS REAL)) as maxWeight
        FROM workout_sets ws
        INNER JOIN workout_exercises we ON we.key = ws.workoutExerciseKey
        WHERE we.type = 'WEIGHTS' AND ws.completed = 1 AND ws.valueA != ''
        GROUP BY we.exerciseId
        """
    )
    suspend fun maxWeightPerExercise(): List<ExerciseMaxWeightRow>
}

@Dao
interface ActiveSessionDao {
    @Query("SELECT * FROM active_session WHERE id = 0")
    suspend fun get(): ActiveSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ActiveSessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clear()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 0")
    fun observe(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 0")
    suspend fun get(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserProfileEntity)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries ORDER BY recordedAtEpochMillis DESC")
    fun observeAll(): Flow<List<WeightEntryEntity>>

    @Insert
    suspend fun insert(entity: WeightEntryEntity): Long

    @Query("DELETE FROM weight_entries WHERE id = :id")
    suspend fun delete(id: Long)
}
