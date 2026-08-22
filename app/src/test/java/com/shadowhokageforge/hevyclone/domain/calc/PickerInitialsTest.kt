package com.shadowhokageforge.hevyclone.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class PickerInitialsTest {

    @Test
    fun `takes first letter of first two words, stripping punctuation`() {
        assertEquals("BP", PickerInitials.of("Bench Press (Barbell)"))
        assertEquals("PU", PickerInitials.of("Push Up"))
    }

    @Test
    fun `single word uses just that word's first letter`() {
        assertEquals("P", PickerInitials.of("Plank"))
    }
}
