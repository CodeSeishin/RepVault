package com.shadowhokageforge.repvault.domain.calc

import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Test

class VolumeCalculatorTest {

    private fun weightExercise(vararg sets: WorkoutSet) = WorkoutExercise(
        key = "k", exerciseId = 1, name = "Bench Press (Barbell)", muscles = listOf(MuscleGroup.CHEST),
        type = ExerciseType.WEIGHTS, sets = sets.toList(),
    )

    @Test
    fun `sums weight times reps for completed weight sets only`() {
        val exercise = weightExercise(
            WorkoutSet(valueA = "80", valueB = "8", completed = true),
            WorkoutSet(valueA = "85", valueB = "6", completed = true),
        )
        // 80*8 + 85*6 = 640 + 510 = 1150
        assertEquals(1150.0, VolumeCalculator.totalVolumeKg(listOf(exercise)), 0.001)
    }

    @Test
    fun `PRODUCT OVERRIDE ignores uncompleted sets unlike the prototype`() {
        val exercise = weightExercise(
            WorkoutSet(valueA = "80", valueB = "8", completed = true),
            WorkoutSet(valueA = "999", valueB = "999", completed = false),
        )
        assertEquals(640.0, VolumeCalculator.totalVolumeKg(listOf(exercise)), 0.001)
    }

    @Test
    fun `PRODUCT OVERRIDE ignores non weight exercise types`() {
        val bodyweight = WorkoutExercise(
            key = "k2", exerciseId = 5, name = "Pull Up", muscles = listOf(MuscleGroup.LATS),
            type = ExerciseType.BODYWEIGHT,
            sets = listOf(WorkoutSet(valueB = "12", completed = true)),
        )
        assertEquals(0.0, VolumeCalculator.totalVolumeKg(listOf(bodyweight)), 0.001)
    }

    @Test
    fun `completedSetCount counts only done sets across exercises`() {
        val exercise = weightExercise(
            WorkoutSet(completed = true),
            WorkoutSet(completed = false),
            WorkoutSet(completed = true, status = SetStatus.WARMUP),
        )
        assertEquals(2, VolumeCalculator.completedSetCount(listOf(exercise)))
        assertEquals(3, VolumeCalculator.totalSetCount(listOf(exercise)))
    }
}
