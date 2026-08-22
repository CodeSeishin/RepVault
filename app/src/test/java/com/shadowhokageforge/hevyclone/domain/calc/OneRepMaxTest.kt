package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OneRepMaxTest {

    @Test
    fun `estimates using weight times 1 plus reps over 30, in kg`() {
        val set = WorkoutSet(valueA = "92.5", valueB = "4")
        // round(92.5 * (1 + 4/30)) = round(92.5 * 1.1333) = round(104.83) = 105
        assertEquals("105 kg", OneRepMax.estimateLabel(ExerciseType.WEIGHTS, set, WeightUnit.KG))
    }

    @Test
    fun `converts to display unit before multiplying, not after`() {
        val set = WorkoutSet(valueA = "100", valueB = "5")
        // display weight first: 100*2.205=220.5 -> round? No: kgToDisplay is not rounded here,
        // then (1+5/30) applied, THEN rounded once.
        val expectedDisplay = 100.0 * 2.205
        val expected = Math.round(expectedDisplay * (1 + 5.0 / 30.0)).toInt()
        assertEquals("$expected lb", OneRepMax.estimateLabel(ExerciseType.WEIGHTS, set, WeightUnit.LB))
    }

    @Test
    fun `returns null for non weight types`() {
        val set = WorkoutSet(valueB = "12")
        assertNull(OneRepMax.estimateLabel(ExerciseType.BODYWEIGHT, set, WeightUnit.KG))
    }

    @Test
    fun `returns null when weight field is blank`() {
        val set = WorkoutSet(valueA = "", valueB = "8")
        assertNull(OneRepMax.estimateLabel(ExerciseType.WEIGHTS, set, WeightUnit.KG))
    }
}
