package com.shadowhokageforge.repvault.domain.calc

import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalRecordDetectorTest {

    private fun benchExercise(vararg sets: WorkoutSet) = WorkoutExercise(
        key = "k", exerciseId = 1, name = "Bench Press (Barbell)", muscles = listOf(MuscleGroup.CHEST),
        type = ExerciseType.WEIGHTS, sets = sets.toList(),
    )

    @Test
    fun `flags a set exceeding prior history as a PR`() {
        val exercise = benchExercise(WorkoutSet(valueA = "100", valueB = "5", completed = true))
        val result = PersonalRecordDetector.flagPersonalRecords(listOf(exercise), mapOf(1L to 90.0))
        assertTrue(result[0].sets[0].personalRecord)
    }

    @Test
    fun `does not flag a set at or below prior history`() {
        val exercise = benchExercise(WorkoutSet(valueA = "90", valueB = "5", completed = true))
        val result = PersonalRecordDetector.flagPersonalRecords(listOf(exercise), mapOf(1L to 90.0))
        assertFalse(result[0].sets[0].personalRecord)
    }

    @Test
    fun `a later heavier set in the same workout also PRs against the earlier one`() {
        val exercise = benchExercise(
            WorkoutSet(valueA = "80", valueB = "8", completed = true),
            WorkoutSet(valueA = "85", valueB = "6", completed = true),
        )
        val result = PersonalRecordDetector.flagPersonalRecords(listOf(exercise), emptyMap())
        assertTrue(result[0].sets[0].personalRecord)
        assertTrue(result[0].sets[1].personalRecord)
    }

    @Test
    fun `does not flag uncompleted sets`() {
        val exercise = benchExercise(WorkoutSet(valueA = "200", valueB = "1", completed = false))
        val result = PersonalRecordDetector.flagPersonalRecords(listOf(exercise), emptyMap())
        assertFalse(result[0].sets[0].personalRecord)
    }

    @Test
    fun `ignores non weight exercise types`() {
        val exercise = WorkoutExercise(
            key = "k2", exerciseId = 5, name = "Pull Up", muscles = listOf(MuscleGroup.LATS),
            type = ExerciseType.BODYWEIGHT, sets = listOf(WorkoutSet(valueB = "12", completed = true)),
        )
        val result = PersonalRecordDetector.flagPersonalRecords(listOf(exercise), emptyMap())
        assertFalse(result[0].sets[0].personalRecord)
    }
}
