package com.shadowhokageforge.repvault.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSetEntity::class,
        ActiveSessionEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class RepVaultDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun activeSessionDao(): ActiveSessionDao

    companion object {
        @Volatile
        private var instance: RepVaultDatabase? = null

        fun get(context: Context): RepVaultDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context).also { instance = it }
            }

        private fun build(context: Context): RepVaultDatabase =
            Room.databaseBuilder(context.applicationContext, RepVaultDatabase::class.java, "repvault.db")
                // Dev-stage schema changes only, no production users yet - wipe and reseed
                // rather than writing migrations for a database with no real user data.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            instance?.let { seed(it) }
                        }
                    }
                })
                .build()

        private suspend fun seed(database: RepVaultDatabase) {
            database.exerciseDao().insertAll(SeedData.exercises.map { it.toEntity() })

            val routineDao = database.routineDao()
            routineDao.insertAllRoutines(SeedData.routines.mapIndexed { index, r -> r.toEntity(index) })
            SeedData.routines.forEach { routine ->
                routineDao.insertRoutineExercises(routine.toExerciseEntities())
            }

            val workoutDao = database.workoutDao()
            SeedData.historyWorkouts.forEach { workout ->
                workoutDao.insertWorkout(workout.toEntity())
                workoutDao.insertWorkoutExercises(
                    workout.exercises.mapIndexed { index, we -> we.toEntity(workout.id, index) }
                )
                workout.exercises.forEach { we ->
                    workoutDao.insertWorkoutSets(
                        we.sets.mapIndexed { index, s -> s.toEntity(we.key, index) }
                    )
                }
            }
        }
    }
}
