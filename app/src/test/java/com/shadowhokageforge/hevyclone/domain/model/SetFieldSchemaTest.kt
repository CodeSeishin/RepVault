package com.shadowhokageforge.hevyclone.domain.model

import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class SetFieldSchemaTest {

    @Test
    fun `weights type shows unit label and reps`() {
        val schema = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = false)
        assertEquals("KG", schema.labelA)
        assertEquals("REPS", schema.labelB)
    }

    @Test
    fun `weights type flips to lb`() {
        val schema = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.LB, repRangeEnabled = false)
        assertEquals("LB", schema.labelA)
    }

    @Test
    fun `bodyweight type has no weight field`() {
        val schema = ExerciseType.BODYWEIGHT.fieldSchema(WeightUnit.KG, repRangeEnabled = false)
        assertEquals("—", schema.labelA)
        assertEquals("REPS", schema.labelB)
    }

    @Test
    fun `duration type shows time only`() {
        val schema = ExerciseType.DURATION.fieldSchema(WeightUnit.KG, repRangeEnabled = false)
        assertEquals("—", schema.labelA)
        assertEquals("TIME", schema.labelB)
        assertEquals("0:00", schema.placeholderB)
    }

    @Test
    fun `distance type shows distance and time`() {
        val schema = ExerciseType.DISTANCE.fieldSchema(WeightUnit.LB, repRangeEnabled = false)
        assertEquals("MI", schema.labelA)
        assertEquals("TIME", schema.labelB)
    }

    @Test
    fun `weight distance type shows weight and distance`() {
        val schema = ExerciseType.WEIGHT_DISTANCE.fieldSchema(WeightUnit.KG, repRangeEnabled = false)
        assertEquals("KG", schema.labelA)
        assertEquals("KM", schema.labelB)
    }

    @Test
    fun `rep range only applies to weights and bodyweight`() {
        val weights = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = true)
        assertEquals("REP RANGE", weights.labelB)
        assertEquals("8-12", weights.placeholderB)

        val bodyweight = ExerciseType.BODYWEIGHT.fieldSchema(WeightUnit.KG, repRangeEnabled = true)
        assertEquals("REP RANGE", bodyweight.labelB)

        val duration = ExerciseType.DURATION.fieldSchema(WeightUnit.KG, repRangeEnabled = true)
        assertEquals("TIME", duration.labelB)
    }
}
