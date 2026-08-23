package com.shadowhokageforge.repvault.data.repo

import com.shadowhokageforge.repvault.data.local.ActiveSessionDao
import com.shadowhokageforge.repvault.data.local.ActiveSessionEntity
import com.shadowhokageforge.repvault.data.local.ExerciseDao
import com.shadowhokageforge.repvault.data.local.ProfileDao
import com.shadowhokageforge.repvault.data.local.RoutineDao
import com.shadowhokageforge.repvault.data.local.WeightDao
import com.shadowhokageforge.repvault.data.local.WorkoutDao
import com.shadowhokageforge.repvault.data.local.toDomain
import com.shadowhokageforge.repvault.data.local.toEntity
import com.shadowhokageforge.repvault.data.local.toExerciseEntities
import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.UserProfile
import com.shadowhokageforge.repvault.domain.model.WeightEntry
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import com.shadowhokageforge.repvault.domain.repository.ActiveSessionRepository
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import com.shadowhokageforge.repvault.domain.repository.RoutineRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomExerciseRepository(private val dao: ExerciseDao) : ExerciseRepository {
    override fun observeAll(): Flow<List<Exercise>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: Long): Exercise? = dao.getById(id)?.toDomain()
    override suspend fun addCustom(exercise: Exercise): Long = dao.insert(exercise.toEntity())
    override suspend fun deleteCustom(id: Long) = dao.deleteCustom(id)
}

class RoomRoutineRepository(private val dao: RoutineDao) : RoutineRepository {
    override fun observeAll(): Flow<List<WorkoutRoutine>> =
        combine(dao.observeRoutines(), dao.observeRoutineExercises()) { routines, exercises ->
            val exercisesByRoutine = exercises.groupBy { it.routineId }
            routines.map { routine ->
                val items = exercisesByRoutine[routine.id].orEmpty().sortedBy { it.position }.map { it.toDomain() }
                routine.toDomain(items)
            }
        }

    override suspend fun getById(id: String): WorkoutRoutine? {
        val entity = dao.getRoutine(id) ?: return null
        val items = dao.getRoutineExercises(id).sortedBy { it.position }.map { it.toDomain() }
        return entity.toDomain(items)
    }

    override suspend fun upsert(routine: WorkoutRoutine) {
        val sortOrder = dao.getRoutine(routine.id)?.sortOrder ?: (dao.maxSortOrder() + 1)
        dao.upsertRoutine(routine.toEntity(sortOrder))
        dao.deleteRoutineExercises(routine.id)
        dao.insertRoutineExercises(routine.toExerciseEntities())
    }

    override suspend fun delete(id: String) {
        dao.deleteRoutineExercises(id)
        dao.deleteRoutine(id)
    }
}

class RoomWorkoutRepository(private val dao: WorkoutDao) : WorkoutRepository {
    override fun observeHistory(): Flow<List<CompletedWorkout>> =
        combine(dao.observeWorkouts(), dao.observeWorkoutExercises(), dao.observeWorkoutSets()) { workouts, exercises, sets ->
            val setsByExerciseKey = sets.groupBy { it.workoutExerciseKey }
            val exercisesByWorkout = exercises.groupBy { it.workoutId }
            workouts.map { workout ->
                val workoutExercises = exercisesByWorkout[workout.id].orEmpty()
                    .sortedBy { it.position }
                    .map { we ->
                        we.toDomain(setsByExerciseKey[we.key].orEmpty().sortedBy { it.position }.map { it.toDomain() })
                    }
                workout.toDomain(workoutExercises)
            }
        }

    override suspend fun getById(id: String): CompletedWorkout? {
        val workout = dao.getWorkout(id) ?: return null
        val exercises = dao.getWorkoutExercises(id).sortedBy { it.position }.map { we ->
            we.toDomain(dao.getWorkoutSets(we.key).sortedBy { it.position }.map { it.toDomain() })
        }
        return workout.toDomain(exercises)
    }

    override suspend fun insert(workout: CompletedWorkout) {
        dao.insertWorkout(workout.toEntity())
        dao.insertWorkoutExercises(workout.exercises.mapIndexed { index, we -> we.toEntity(workout.id, index) })
        workout.exercises.forEach { we ->
            dao.insertWorkoutSets(we.sets.mapIndexed { index, s -> s.toEntity(we.key, index) })
        }
    }

    override suspend fun update(workout: CompletedWorkout) {
        dao.deleteWorkoutSetsForWorkout(workout.id)
        dao.deleteWorkoutExercises(workout.id)
        dao.upsertWorkout(workout.toEntity())
        dao.insertWorkoutExercises(workout.exercises.mapIndexed { index, we -> we.toEntity(workout.id, index) })
        workout.exercises.forEach { we ->
            dao.insertWorkoutSets(we.sets.mapIndexed { index, s -> s.toEntity(we.key, index) })
        }
    }

    override suspend fun delete(id: String) {
        dao.deleteWorkoutSetsForWorkout(id)
        dao.deleteWorkoutExercises(id)
        dao.deleteWorkout(id)
    }

    override suspend fun maxWeightKgByExerciseId(): Map<Long, Double> =
        dao.maxWeightPerExercise().associate { it.exerciseId to it.maxWeight }
}

class RoomActiveSessionRepository(private val dao: ActiveSessionDao) : ActiveSessionRepository {
    override suspend fun save(snapshotJson: String) {
        dao.upsert(ActiveSessionEntity(snapshotJson = snapshotJson))
    }

    override suspend fun clear() {
        dao.clear()
    }

    override suspend fun load(): String? = dao.get()?.snapshotJson
}

class RoomProfileRepository(
    private val profileDao: ProfileDao,
    private val weightDao: WeightDao,
) : ProfileRepository {
    override fun observe(): Flow<UserProfile?> = profileDao.observe().map { it?.toDomain() }
    override suspend fun get(): UserProfile? = profileDao.get()?.toDomain()
    override suspend fun save(profile: UserProfile) = profileDao.upsert(profile.toEntity())

    override fun observeWeightEntries(): Flow<List<WeightEntry>> =
        weightDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addWeightEntry(entry: WeightEntry): Long = weightDao.insert(entry.toEntity())
    override suspend fun deleteWeightEntry(id: Long) = weightDao.delete(id)
}
