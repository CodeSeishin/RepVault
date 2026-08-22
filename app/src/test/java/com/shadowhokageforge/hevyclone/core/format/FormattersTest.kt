package com.shadowhokageforge.hevyclone.core.format

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun `timerLabel is m colon ss under an hour`() {
        assertEquals("0:07", Formatters.timerLabel(7))
        assertEquals("7:05", Formatters.timerLabel(425))
        assertEquals("59:59", Formatters.timerLabel(3599))
    }

    @Test
    fun `timerLabel switches to h colon mm colon ss at one hour`() {
        assertEquals("1:00:00", Formatters.timerLabel(3600))
        assertEquals("1:02:09", Formatters.timerLabel(3729))
    }

    @Test
    fun `durationLabel is minutes under an hour and rounds up from zero`() {
        assertEquals("1min", Formatters.durationLabel(1))
        assertEquals("52min", Formatters.durationLabel(52 * 60L))
        assertEquals("59min", Formatters.durationLabel(59 * 60L))
    }

    @Test
    fun `durationLabel switches to hours and minutes at 60 minutes`() {
        assertEquals("1h 0min", Formatters.durationLabel(60 * 60L))
        assertEquals("1h 14min", Formatters.durationLabel(74 * 60L))
        assertEquals("1h 32min", Formatters.durationLabel(92 * 60L))
    }

    @Test
    fun `restLabel cycle values match the prototype verbatim`() {
        assertEquals("Off", Formatters.restLabel(0))
        assertEquals("30s", Formatters.restLabel(30))
        assertEquals("45s", Formatters.restLabel(45))
        assertEquals("1min", Formatters.restLabel(60))
        assertEquals("1min 30s", Formatters.restLabel(90))
        assertEquals("2min", Formatters.restLabel(120))
        assertEquals("3min", Formatters.restLabel(180))
    }

    @Test
    fun `parseDurationToSeconds handles mm colon ss`() {
        assertEquals(140.0, Formatters.parseDurationToSeconds("2:20"), 0.001)
        assertEquals(2300.0, Formatters.parseDurationToSeconds("38:20"), 0.001)
    }

    @Test
    fun `parseDurationToSeconds falls back to zero for blank input`() {
        assertEquals(0.0, Formatters.parseDurationToSeconds(""), 0.001)
    }
}
