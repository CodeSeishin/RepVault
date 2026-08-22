package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RoutineDraftStoreTest {

    private lateinit var store: RoutineDraftStore

    private val bench = Exercise(1, "Bench Press (Barbell)", listOf(MuscleGroup.CHEST), type = ExerciseType.WEIGHTS)
    private val squat = Exercise(2, "Back Squat (Barbell)", listOf(MuscleGroup.QUADRICEPS), type = ExerciseType.WEIGHTS)
    private val row = Exercise(3, "Barbell Row", listOf(MuscleGroup.UPPER_BACK), type = ExerciseType.WEIGHTS)

    @Before
    fun setUp() {
        store = RoutineDraftStore()
        store.startNew()
    }

    @Test
    fun `new draft starts empty with no id`() {
        val draft = store.draft.value
        assertNull(draft!!.id)
        assertTrue(draft.exercises.isEmpty())
    }

    @Test
    fun `added exercises get 3 empty sets by default`() {
        store.addExercises(listOf(bench), defaultRestSeconds = 90)
        val item = store.draft.value!!.exercises.single()
        assertEquals(3, item.sets.size)
        assertEquals(90, item.restSeconds)
    }

    @Test
    fun `removeAt deletes only the targeted exercise`() {
        store.addExercises(listOf(bench, squat, row), defaultRestSeconds = 90)
        store.removeAt(1)
        val names = store.draft.value!!.exercises.map { it.name }
        assertEquals(listOf("Bench Press (Barbell)", "Barbell Row"), names)
    }

    @Test
    fun `moveUp and moveDown reorder exercises`() {
        store.addExercises(listOf(bench, squat, row), defaultRestSeconds = 90)
        store.moveDown(0)
        assertEquals(listOf("Back Squat (Barbell)", "Bench Press (Barbell)", "Barbell Row"), store.draft.value!!.exercises.map { it.name })
        store.moveUp(1)
        assertEquals(listOf("Bench Press (Barbell)", "Back Squat (Barbell)", "Barbell Row"), store.draft.value!!.exercises.map { it.name })
    }

    @Test
    fun `moveUp at index 0 is a no-op`() {
        store.addExercises(listOf(bench, squat), defaultRestSeconds = 90)
        store.moveUp(0)
        assertEquals(listOf("Bench Press (Barbell)", "Back Squat (Barbell)"), store.draft.value!!.exercises.map { it.name })
    }

    @Test
    fun `replaceAt swaps only the targeted exercise, keeping the index`() {
        store.addExercises(listOf(bench, squat), defaultRestSeconds = 90)
        store.replaceAt(0, row, defaultRestSeconds = 90)
        assertEquals(listOf("Barbell Row", "Back Squat (Barbell)"), store.draft.value!!.exercises.map { it.name })
    }

    @Test
    fun `addSet and removeSet mutate only the targeted exercise`() {
        store.addExercises(listOf(bench), defaultRestSeconds = 90)
        store.addSet(0)
        assertEquals(4, store.draft.value!!.exercises[0].sets.size)
        store.removeSet(0, 0)
        assertEquals(3, store.draft.value!!.exercises[0].sets.size)
    }

    @Test
    fun `cycleRest wraps through the fixed option list`() {
        store.addExercises(listOf(bench), defaultRestSeconds = 90)
        store.cycleRest(0) // 90 -> 120
        assertEquals(120, store.draft.value!!.exercises[0].restSeconds)
    }

    @Test
    fun `toggleRepRange flips the flag`() {
        store.addExercises(listOf(bench), defaultRestSeconds = 90)
        assertEquals(false, store.draft.value!!.exercises[0].repRangeEnabled)
        store.toggleRepRange(0)
        assertEquals(true, store.draft.value!!.exercises[0].repRangeEnabled)
    }
}
