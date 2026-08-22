package com.shadowhokageforge.hevyclone.core.units

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {

    @Test
    fun `kg to lb uses the prototype formula`() {
        // 100 * 2.205 = 220.5 -> Math.round rounds half-up to 221
        assertEquals(221, UnitConverter.kgToDisplayRounded(100.0, WeightUnit.LB))
        assertEquals(82, UnitConverter.kgToDisplayRounded(37.0, WeightUnit.LB))
    }

    @Test
    fun `kg stays unchanged for kg display`() {
        assertEquals(100, UnitConverter.kgToDisplayRounded(100.0, WeightUnit.KG))
    }

    @Test
    fun `displayToKg round-trips through kg`() {
        val kg = 82.5
        val displayed = UnitConverter.kgToDisplay(kg, WeightUnit.LB)
        val backToKg = UnitConverter.displayToKg(displayed, WeightUnit.LB)
        assertEquals(kg, backToKg, 0.001)
    }

    @Test
    fun `grouped formats thousands with commas`() {
        assertEquals("12,960", UnitConverter.grouped(12960))
        assertEquals("820", UnitConverter.grouped(820))
        assertEquals("0", UnitConverter.grouped(0))
    }

    @Test
    fun `distanceLabel flips with unit`() {
        assertEquals("KM", UnitConverter.distanceLabel(WeightUnit.KG))
        assertEquals("MI", UnitConverter.distanceLabel(WeightUnit.LB))
    }

    @Test
    fun `volumeLabel combines grouped display weight with unit`() {
        assertEquals("8,420 kg", UnitConverter.volumeLabel(8420.0, WeightUnit.KG))
    }
}
