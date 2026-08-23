package com.shadowhokageforge.repvault.domain.calc

import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseStatsCalculatorTest {

    private fun workout(id: String, startedAt: Long, exerciseId: Long, sets: List<WorkoutSet>) = CompletedWorkout(
        id = id,
        title = "Workout",
        startedAtEpochMillis = startedAt,
        durationSeconds = 3600,
        exercises = listOf(
            WorkoutExercise(
                key = "k-$id", exerciseId = exerciseId, name = "Bench Press", muscles = listOf(MuscleGroup.CHEST),
                type = ExerciseType.WEIGHTS, sets = sets,
            ),
        ),
    )

    private fun set(weight: String, reps: String, completed: Boolean = true) =
        WorkoutSet(valueA = weight, valueB = reps, completed = completed)

    @Test
    fun `empty history produces null records and no series`() {
        val stats = ExerciseStatsCalculator.compute(emptyList(), exerciseId = 1)
        assertNull(stats.records.heaviestSet)
        assertNull(stats.records.bestOneRepMaxSet)
        assertNull(stats.records.bestSetVolumeSet)
        assertNull(stats.records.bestSessionVolumeKg)
        assertTrue(stats.setRecords.isEmpty())
        assertTrue(stats.sessions.isEmpty())
    }

    @Test
    fun `heaviest weight is the max weight across all completed sets`() {
        val history = listOf(
            workout("w1", 1000, 1, listOf(set("80", "8"), set("92.5", "4"), set("85", "6"))),
        )
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(92.5, stats.records.heaviestSet!!.weightKg, 0.001)
    }

    @Test
    fun `best 1RM set is the one maximizing weight times one plus reps over 30`() {
        // 100x5 -> 100*(1+5/30)=116.67 ; 80x10 -> 80*(1+10/30)=106.67
        val history = listOf(workout("w1", 1000, 1, listOf(set("100", "5"), set("80", "10"))))
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(100.0, stats.records.bestOneRepMaxSet!!.weightKg, 0.001)
        assertEquals(5, stats.records.bestOneRepMaxSet!!.reps)
    }

    @Test
    fun `best set volume is the single set maximizing weight times reps`() {
        // 50x20=1000 ; 100x8=800
        val history = listOf(workout("w1", 1000, 1, listOf(set("50", "20"), set("100", "8"))))
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(50.0, stats.records.bestSetVolumeSet!!.weightKg, 0.001)
        assertEquals(20, stats.records.bestSetVolumeSet!!.reps)
    }

    @Test
    fun `best session volume sums all sets within the heaviest workout`() {
        val history = listOf(
            workout("w1", 1000, 1, listOf(set("80", "8"), set("80", "8"))), // 1280
            workout("w2", 2000, 1, listOf(set("100", "10"))), // 1000
        )
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(1280.0, stats.records.bestSessionVolumeKg!!, 0.001)
    }

    @Test
    fun `set records track best reps per distinct weight, sorted descending`() {
        val history = listOf(
            workout("w1", 1000, 1, listOf(set("80", "8"), set("80", "10"), set("100", "3"))),
        )
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(listOf(SetRecord(100.0, 3), SetRecord(80.0, 10)), stats.setRecords)
    }

    @Test
    fun `sessions are ascending by date and ignore uncompleted sets`() {
        val history = listOf(
            workout("w2", 2000, 1, listOf(set("90", "5"))),
            workout("w1", 1000, 1, listOf(set("80", "8"), set("999", "1", completed = false))),
        )
        val stats = ExerciseStatsCalculator.compute(history, exerciseId = 1)
        assertEquals(2, stats.sessions.size)
        assertEquals(1000L, stats.sessions[0].epochMillis)
        assertEquals(80.0, stats.sessions[0].heaviestWeightKg, 0.001)
        assertEquals(2000L, stats.sessions[1].epochMillis)
    }

    @Test
    fun `ignores exercises with a different id or non-weights type`() {
        val other = workout("w1", 1000, exerciseId = 2, sets = listOf(set("999", "1")))
        val stats = ExerciseStatsCalculator.compute(listOf(other), exerciseId = 1)
        assertTrue(stats.sessions.isEmpty())
    }
}
