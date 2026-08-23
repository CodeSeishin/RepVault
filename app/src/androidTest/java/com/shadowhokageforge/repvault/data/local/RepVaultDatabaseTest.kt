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

    @Test
    fun deleteCustom_removes_a_custom_exercise_but_not_a_seeded_one() = runBlocking {
        val dao = db.exerciseDao()
        val customId = dao.insert(
            Exercise(
                id = 0, name = "Cable Crunch", primaryMuscles = listOf(MuscleGroup.ABDOMINALS),
                equipment = Equipment.MACHINE, type = ExerciseType.WEIGHTS, isCustom = true,
            ).toEntity(),
        )
        val seededId = dao.insert(
            Exercise(
                id = 0, name = "Back Squat (Barbell)", primaryMuscles = listOf(MuscleGroup.QUADRICEPS),
                equipment = Equipment.BARBELL, type = ExerciseType.WEIGHTS, isCustom = false,
            ).toEntity(),
        )

        dao.deleteCustom(seededId)
        assertTrue("a seeded exercise must survive deleteCustom", dao.observeAll().first().any { it.id == seededId })

        dao.deleteCustom(customId)
        assertTrue("a custom exercise must be removed by deleteCustom", dao.observeAll().first().none { it.id == customId })
    }

    @Test
    fun profileDao_upsert_round_trips_and_overwrites_the_single_row() = runBlocking {
        val dao = db.profileDao()
        assertEquals(null, dao.get())

        dao.upsert(UserProfileEntity(name = "Alex", ageYears = 30, heightCm = 180.0, createdAtEpochMillis = 1000L))
        val first = dao.get()
        assertEquals("Alex", first?.name)
        assertEquals(30, first?.ageYears)

        dao.upsert(UserProfileEntity(name = "Alexandra", ageYears = null, heightCm = null, createdAtEpochMillis = 1000L))
        val updated = dao.get()
        assertEquals("Alexandra", updated?.name)
        assertEquals(null, updated?.ageYears)
    }

    @Test
    fun weightDao_observeAll_orders_newest_first_and_supports_delete() = runBlocking {
        val dao = db.weightDao()
        dao.insert(WeightEntryEntity(weightKg = 80.0, recordedAtEpochMillis = 1000L))
        val newerId = dao.insert(WeightEntryEntity(weightKg = 81.0, recordedAtEpochMillis = 2000L))

        val all = dao.observeAll().first()
        assertEquals(listOf(2000L, 1000L), all.map { it.recordedAtEpochMillis })

        dao.delete(newerId)
        assertEquals(listOf(1000L), dao.observeAll().first().map { it.recordedAtEpochMillis })
    }
}
