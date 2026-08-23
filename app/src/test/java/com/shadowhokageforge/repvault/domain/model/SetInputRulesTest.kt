package com.shadowhokageforge.repvault.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetInputRulesTest {

    @Test
    fun `acceptWeight allows up to 3 digits and one decimal place`() {
        assertTrue(SetInputRules.acceptWeight("999.9"))
        assertTrue(SetInputRules.acceptWeight("92.5"))
        assertTrue(SetInputRules.acceptWeight("100"))
        assertFalse(SetInputRules.acceptWeight("1000"))
        assertFalse(SetInputRules.acceptWeight("92.55"))
    }

    @Test
    fun `acceptWeight allows empty string and a trailing decimal point mid-typing`() {
        assertTrue(SetInputRules.acceptWeight(""))
        assertTrue(SetInputRules.acceptWeight("92."))
    }

    @Test
    fun `acceptReps allows up to 2 digits`() {
        assertTrue(SetInputRules.acceptReps("99"))
        assertTrue(SetInputRules.acceptReps("0"))
        assertTrue(SetInputRules.acceptReps(""))
        assertFalse(SetInputRules.acceptReps("100"))
        assertFalse(SetInputRules.acceptReps("9.5"))
    }

    @Test
    fun `acceptRpe allows values up to 10 with one decimal place`() {
        assertTrue(SetInputRules.acceptRpe("10"))
        assertTrue(SetInputRules.acceptRpe("8.5"))
        assertTrue(SetInputRules.acceptRpe(""))
        assertTrue(SetInputRules.acceptRpe("9."))
        assertFalse(SetInputRules.acceptRpe("10.1"))
        assertFalse(SetInputRules.acceptRpe("8.55"))
        assertFalse(SetInputRules.acceptRpe("11"))
    }
}
