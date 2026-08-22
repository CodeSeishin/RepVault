package com.shadowhokageforge.repvault.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.shadowhokageforge.repvault.domain.model.Equipment
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepVaultDatabaseTest {

    private lateinit var db: RepVaultDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, RepVaultDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addCustom_exercise_is_returned_by_observeAll() = runBlocking {
        val id = db.exerciseDao().insert(
            Exercise(
                id = 0, name = "Cable Crunch", primaryMuscles = listOf(MuscleGroup.ABDOMINALS),
                equipment = Equipment.MACHINE, type = ExerciseType.WEIGHTS, isCustom = true,
            ).toEntity(),
        )
        val all = db.exerciseDao().observeAll().first()
        assertTrue(all.any { it.id == id && it.name == "Cable Crunch" })
    }

    @Test
    fun routine_upsert_persists_ordered_exercise_ids() = runBlocking {
        val dao = db.routineDao()
        dao.insertAllRoutines(listOf(RoutineEntity(id = "r1", name = "Push A", sortOrder = 0)))
        dao.insertRoutineExercises(
            listOf(
                RoutineExerciseEntity(routineId = "r1", exerciseId = 10, position = 0),
                RoutineExerciseEntity(routineId = "r1", exerciseId = 20, position = 1),
            ),
        )
        val ids = dao.getRoutineExercises("r1").sortedBy { it.position }.map { it.exerciseId }
        assertEquals(listOf(10L, 20L), ids)
    }

    @Test
    fun workout_insert_and_read_round_trips_sets() = runBlocking {
        val workoutDao = db.workoutDao()
        workoutDao.insertWorkout(
            WorkoutEntity(
                id = "w1", title = "Evening Push", startedAtEpochMillis = 0L,
                durationSeconds = 3600, description = "", photoCaptionsJson = "[]",
            ),
        )
        workoutDao.insertWorkoutExercises(
            listOf(
                WorkoutExerciseEntity(
                    key = "k1", workoutId = "w1", exerciseId = 1, name = "Bench Press (Barbell)",
                    muscles = "CHEST", type = "WEIGHTS", note = "", restSeconds = 90,
                    repRangeEnabled = false, position = 0,
                ),
            ),
        )
        workoutDao.insertWorkoutSets(
            listOf(
                WorkoutSetEntity(
                    workoutExerciseKey = "k1", status = "NORMAL", valueA = "92.5", valueB = "4",
                    rpe = "9.5", completed = true, personalRecord = true, position = 0,
                ),
            ),
        )
        val sets = workoutDao.getWorkoutSets("k1")
        assertEquals(1, sets.size)
        assertTrue(sets[0].personalRecord)

        val maxWeights = workoutDao.maxWeightPerExercise()
        assertEquals(92.5, maxWeights.first { it.exerciseId == 1L }.maxWeight, 0.001)
    }
}
