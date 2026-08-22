package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ChartMetric
import com.shadowhokageforge.hevyclone.domain.model.ChartRange
import com.shadowhokageforge.hevyclone.domain.model.CompletedWorkout
import com.shadowhokageforge.hevyclone.domain.model.ExerciseType
import com.shadowhokageforge.hevyclone.domain.model.MuscleGroup
import com.shadowhokageforge.hevyclone.domain.model.WorkoutExercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ChartDataGeneratorTest {

    private val nowMillis = LocalDateTime.of(2026, 12, 31, 12, 0)
        .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun workout(daysAgo: Long, volumeKg: Double) = CompletedWorkout(
        id = "w-$daysAgo",
        title = "Workout",
        startedAtEpochMillis = nowMillis - daysAgo * 24 * 3600 * 1000,
        durationSeconds = 3600,
        exercises = listOf(
            WorkoutExercise(
                key = "k", exerciseId = 1, name = "Bench Press", muscle = MuscleGroup.CHEST, type = ExerciseType.WEIGHTS,
                sets = listOf(WorkoutSet(valueA = volumeKg.toString(), valueB = "1", completed = true)),
            ),
        ),
    )

    @Test
    fun `bar counts match the prototype per range`() {
        val data = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG, nowMillis)
        assertEquals(13, data.bars.size)
        assertEquals(12, ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.ONE_YEAR, WeightUnit.KG, nowMillis).bars.size)
        assertEquals(10, ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.ALL_TIME, WeightUnit.KG, nowMillis).bars.size)
    }

    @Test
    fun `is deterministic for the same inputs`() {
        val history = listOf(workout(daysAgo = 2, volumeKg = 500.0))
        val a = ChartDataGenerator.generateFromHistory(history, ChartMetric.HOURS, ChartRange.ONE_YEAR, WeightUnit.KG, nowMillis)
        val b = ChartDataGenerator.generateFromHistory(history, ChartMetric.HOURS, ChartRange.ONE_YEAR, WeightUnit.KG, nowMillis)
        assertEquals(a.bars.map { it.percent }, b.bars.map { it.percent })
        assertEquals(a.total, b.total)
    }

    @Test
    fun `last bar is always marked latest`() {
        val data = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG, nowMillis)
        assertTrue(data.bars.last().isLatest)
        assertTrue(data.bars.dropLast(1).none { it.isLatest })
    }

    @Test
    fun `one year labels spell JFMAMJJASOND ending on the current month`() {
        val data = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.ONE_YEAR, WeightUnit.KG, nowMillis)
        assertEquals("JFMAMJJASOND", data.bars.joinToString("") { it.label })
    }

    @Test
    fun `caption reflects metric and range`() {
        val hoursAllTime = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.HOURS, ChartRange.ALL_TIME, WeightUnit.KG, nowMillis)
        assertEquals("TRAINING TIME · ALL TIME", hoursAllTime.caption)
        val volume3m = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG, nowMillis)
        assertEquals("TOTAL VOLUME · LAST 3 MONTHS", volume3m.caption)
    }

    @Test
    fun `a recent workout lands in the latest bucket and drives the total`() {
        val history = listOf(workout(daysAgo = 1, volumeKg = 1000.0))
        val data = ChartDataGenerator.generateFromHistory(history, ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG, nowMillis)
        assertEquals(100, data.bars.last().percent)
        assertTrue(data.bars.dropLast(1).all { it.percent == 0 })
        assertEquals("1,000 kg", data.total)
    }

    @Test
    fun `an old workout outside the range contributes nothing`() {
        val history = listOf(workout(daysAgo = 400, volumeKg = 1000.0))
        val data = ChartDataGenerator.generateFromHistory(history, ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG, nowMillis)
        assertTrue(data.bars.all { it.percent == 0 })
    }

    @Test
    fun `empty history produces an all zero chart without dividing by zero`() {
        val data = ChartDataGenerator.generateFromHistory(emptyList(), ChartMetric.VOLUME, ChartRange.ALL_TIME, WeightUnit.KG, nowMillis)
        assertTrue(data.bars.all { it.percent == 0 })
    }
}
