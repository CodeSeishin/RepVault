package com.shadowhokageforge.hevyclone.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutSetIsFilledTest {

    @Test
    fun `weights requires both weight and reps`() {
        assertFalse(WorkoutSet().isFilled(ExerciseType.WEIGHTS))
        assertFalse(WorkoutSet(valueA = "80").isFilled(ExerciseType.WEIGHTS))
        assertFalse(WorkoutSet(valueB = "8").isFilled(ExerciseType.WEIGHTS))
        assertTrue(WorkoutSet(valueA = "80", valueB = "8").isFilled(ExerciseType.WEIGHTS))
    }

    @Test
    fun `bodyweight and duration only require the b field`() {
        assertFalse(WorkoutSet().isFilled(ExerciseType.BODYWEIGHT))
        assertTrue(WorkoutSet(valueB = "12").isFilled(ExerciseType.BODYWEIGHT))
        assertTrue(WorkoutSet(valueB = "2:00").isFilled(ExerciseType.DURATION))
    }

    @Test
    fun `distance and weight-distance require both fields`() {
        assertFalse(WorkoutSet(valueA = "5").isFilled(ExerciseType.DISTANCE))
        assertTrue(WorkoutSet(valueA = "5", valueB = "20:00").isFilled(ExerciseType.DISTANCE))
        assertFalse(WorkoutSet(valueA = "20").isFilled(ExerciseType.WEIGHT_DISTANCE))
        assertTrue(WorkoutSet(valueA = "20", valueB = "1.5").isFilled(ExerciseType.WEIGHT_DISTANCE))
    }
}
