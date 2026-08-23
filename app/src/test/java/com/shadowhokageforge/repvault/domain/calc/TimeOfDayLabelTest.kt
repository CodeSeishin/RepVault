package com.shadowhokageforge.repvault.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeOfDayLabelTest {

    @Test
    fun `morning bucket spans 5 to 11`() {
        assertEquals("Morning Workout", TimeOfDayLabel.of(5))
        assertEquals("Morning Workout", TimeOfDayLabel.of(11))
    }

    @Test
    fun `afternoon bucket spans 12 to 16`() {
        assertEquals("Afternoon Workout", TimeOfDayLabel.of(12))
        assertEquals("Afternoon Workout", TimeOfDayLabel.of(16))
    }

    @Test
    fun `evening bucket spans 17 to 20`() {
        assertEquals("Evening Workout", TimeOfDayLabel.of(17))
        assertEquals("Evening Workout", TimeOfDayLabel.of(20))
    }

    @Test
    fun `night bucket wraps around midnight`() {
        assertEquals("Night Workout", TimeOfDayLabel.of(21))
        assertEquals("Night Workout", TimeOfDayLabel.of(23))
        assertEquals("Night Workout", TimeOfDayLabel.of(0))
        assertEquals("Night Workout", TimeOfDayLabel.of(4))
    }
}
