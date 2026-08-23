package com.shadowhokageforge.repvault.domain.model

import com.shadowhokageforge.repvault.core.units.WeightUnit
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
    fun `rep range only applies to weights and bodyweight, header switches to REP RANGE`() {
        val weights = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = true, repRangeMin = "8", repRangeMax = "12")
        assertEquals("REP RANGE", weights.labelB)
        assertEquals("8-12", weights.placeholderB)

        val bodyweight = ExerciseType.BODYWEIGHT.fieldSchema(WeightUnit.KG, repRangeEnabled = true, repRangeMin = "5", repRangeMax = "10")
        assertEquals("REP RANGE", bodyweight.labelB)
        assertEquals("5-10", bodyweight.placeholderB)

        // DURATION doesn't support rep range - label/placeholder are unaffected by the flag.
        val duration = ExerciseType.DURATION.fieldSchema(WeightUnit.KG, repRangeEnabled = true, repRangeMin = "8", repRangeMax = "12")
        assertEquals("TIME", duration.labelB)
        assertEquals("0:00", duration.placeholderB)
    }

    @Test
    fun `rep range label reverts to REPS as soon as it's disabled, even with min-max still set`() {
        val schema = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = false, repRangeMin = "8", repRangeMax = "12")
        assertEquals("REPS", schema.labelB)
        assertEquals("0", schema.placeholderB)
    }

    @Test
    fun `rep range label switches to REP RANGE as soon as enabled, even before min-max are filled`() {
        val schema = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = true)
        assertEquals("REP RANGE", schema.labelB)
        assertEquals("0", schema.placeholderB)
    }

    @Test
    fun `rep range placeholder falls back to default when min or max is blank`() {
        val schema = ExerciseType.WEIGHTS.fieldSchema(WeightUnit.KG, repRangeEnabled = true, repRangeMin = "8", repRangeMax = "")
        assertEquals("0", schema.placeholderB)
    }

    @Test
    fun `supportsRepRange is type-scoped`() {
        assertEquals(true, ExerciseType.WEIGHTS.supportsRepRange())
        assertEquals(true, ExerciseType.BODYWEIGHT.supportsRepRange())
        assertEquals(false, ExerciseType.DURATION.supportsRepRange())
        assertEquals(false, ExerciseType.DISTANCE.supportsRepRange())
        assertEquals(false, ExerciseType.WEIGHT_DISTANCE.supportsRepRange())
    }

    @Test
    fun `previousPrimaryLabel formats weights as weight times reps`() {
        val set = WorkoutSet(valueA = "80", valueB = "8", rpe = "8.5", completed = true)
        assertEquals("80×8", set.previousPrimaryLabel(ExerciseType.WEIGHTS, WeightUnit.KG))
    }

    @Test
    fun `previousPrimaryLabel converts weight to the display unit`() {
        val set = WorkoutSet(valueA = "100", valueB = "5", completed = true)
        // 100 kg -> 221 lb rounded (100 * 2.205 = 220.5, rounds up)
        assertEquals("221×5", set.previousPrimaryLabel(ExerciseType.WEIGHTS, WeightUnit.LB))
    }

    @Test
    fun `previousPrimaryLabel formats weight distance as weight times distance`() {
        val set = WorkoutSet(valueA = "20", valueB = "0.4", completed = true)
        assertEquals("20×0.4", set.previousPrimaryLabel(ExerciseType.WEIGHT_DISTANCE, WeightUnit.KG))
    }

    @Test
    fun `previousPrimaryLabel for bodyweight and duration shows only valueB`() {
        val bodyweight = WorkoutSet(valueB = "12", completed = true)
        assertEquals("12", bodyweight.previousPrimaryLabel(ExerciseType.BODYWEIGHT, WeightUnit.KG))

        val duration = WorkoutSet(valueB = "2:00", completed = true)
        assertEquals("2:00", duration.previousPrimaryLabel(ExerciseType.DURATION, WeightUnit.KG))
    }

    @Test
    fun `previousPrimaryLabel for distance joins distance and time`() {
        val set = WorkoutSet(valueA = "5", valueB = "25:00", completed = true)
        assertEquals("5 km · 25:00", set.previousPrimaryLabel(ExerciseType.DISTANCE, WeightUnit.KG))
        assertEquals("5 mi · 25:00", set.previousPrimaryLabel(ExerciseType.DISTANCE, WeightUnit.LB))
    }

    @Test
    fun `previousPrimaryLabel is null when the set recorded no data`() {
        val set = WorkoutSet()
        assertEquals(null, set.previousPrimaryLabel(ExerciseType.WEIGHTS, WeightUnit.KG))
    }
}
