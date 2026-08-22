package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ChartMetric
import com.shadowhokageforge.hevyclone.domain.model.ChartRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartDataGeneratorTest {

    @Test
    fun `bar counts match the prototype per range`() {
        assertEquals(13, ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG).bars.size)
        assertEquals(12, ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.ONE_YEAR, WeightUnit.KG).bars.size)
        assertEquals(10, ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.ALL_TIME, WeightUnit.KG).bars.size)
    }

    @Test
    fun `is deterministic for the same inputs`() {
        val a = ChartDataGenerator.generate(ChartMetric.HOURS, ChartRange.ONE_YEAR, WeightUnit.KG)
        val b = ChartDataGenerator.generate(ChartMetric.HOURS, ChartRange.ONE_YEAR, WeightUnit.KG)
        assertEquals(a.bars.map { it.percent }, b.bars.map { it.percent })
        assertEquals(a.total, b.total)
    }

    @Test
    fun `last bar is always marked latest`() {
        val data = ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG)
        assertTrue(data.bars.last().isLatest)
        assertTrue(data.bars.dropLast(1).none { it.isLatest })
    }

    @Test
    fun `one year labels spell JFMAMJJASOND`() {
        val data = ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.ONE_YEAR, WeightUnit.KG)
        assertEquals("JFMAMJJASOND", data.bars.joinToString("") { it.label })
    }

    @Test
    fun `caption reflects metric and range`() {
        val hoursAllTime = ChartDataGenerator.generate(ChartMetric.HOURS, ChartRange.ALL_TIME, WeightUnit.KG)
        assertEquals("TRAINING TIME · ALL TIME", hoursAllTime.caption)
        val volume3m = ChartDataGenerator.generate(ChartMetric.VOLUME, ChartRange.THREE_MONTHS, WeightUnit.KG)
        assertEquals("TOTAL VOLUME · LAST 3 MONTHS", volume3m.caption)
    }
}
