package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.MuscleGroup
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleSplitCalculatorTest {

    private fun chest(name: String, weight: String, reps: String) = WorkoutExercise(
        key = name, exerciseId = 1, name = name, muscle = MuscleGroup.CHEST, type = ExerciseType.WEIGHTS,
        sets = listOf(WorkoutSet(valueA = weight, valueB = reps)),
    )

    @Test
    fun `PRODUCT OVERRIDE dedupes repeated muscles unlike the prototype`() {
        val exercises = listOf(
            chest("Bench Press", "80", "8"),
            chest("Incline Press", "60", "8"),
            chest("Cable Fly", "20", "12"),
        )
        val slices = MuscleSplitCalculator.compute(exercises)
        // three chest exercises must collapse into ONE Chest slice, not three (plan §13.14)
        assertEquals(1, slices.size)
        assertEquals(MuscleGroup.CHEST, slices.first().muscle)
        assertEquals(100, slices.first().percent)
    }

    @Test
    fun `weights the split by effort, not equal buckets`() {
        val heavy = WorkoutExercise(
            key = "heavy", exerciseId = 1, name = "Squat", muscle = MuscleGroup.QUADRICEPS, type = ExerciseType.WEIGHTS,
            sets = listOf(WorkoutSet(valueA = "100", valueB = "10")), // 1000
        )
        val light = WorkoutExercise(
            key = "light", exerciseId = 2, name = "Calf Raise", muscle = MuscleGroup.CALVES, type = ExerciseType.WEIGHTS,
            sets = listOf(WorkoutSet(valueA = "20", valueB = "10")), // 200
        )
        val slices = MuscleSplitCalculator.compute(listOf(heavy, light)).associateBy { it.muscle }
        assertTrue(slices.getValue(MuscleGroup.QUADRICEPS).percent > slices.getValue(MuscleGroup.CALVES).percent)
    }

    @Test
    fun `falls back to equal split when no exercise has quantifiable effort`() {
        val duration = WorkoutExercise(
            key = "d", exerciseId = 1, name = "Plank", muscle = MuscleGroup.ABDOMINALS, type = ExerciseType.DURATION,
            sets = listOf(WorkoutSet(valueB = "")),
        )
        val other = WorkoutExercise(
            key = "o", exerciseId = 2, name = "Stretch", muscle = MuscleGroup.OTHER, type = ExerciseType.DURATION,
            sets = listOf(WorkoutSet(valueB = "")),
        )
        val slices = MuscleSplitCalculator.compute(listOf(duration, other))
        assertEquals(2, slices.size)
        slices.forEach { assertEquals(50, it.percent) }
    }

    @Test
    fun `percentages sum to approximately 100`() {
        val exercises = listOf(
            chest("Bench", "80", "8"),
            WorkoutExercise(
                key = "b", exerciseId = 5, name = "Pull Up", muscle = MuscleGroup.LATS, type = ExerciseType.BODYWEIGHT,
                sets = listOf(WorkoutSet(valueB = "10")),
            ),
        )
        val total = MuscleSplitCalculator.compute(exercises).sumOf { it.percent }
        assertTrue(total in 98..102)
    }
}
