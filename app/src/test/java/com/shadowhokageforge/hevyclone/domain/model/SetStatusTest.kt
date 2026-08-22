package com.shadowhokageforge.hevyclone.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SetStatusTest {

    @Test
    fun `cycles Normal to W to F to D and back to Normal`() {
        var status = SetStatus.NORMAL
        status = status.next()
        assertEquals(SetStatus.WARMUP, status)
        status = status.next()
        assertEquals(SetStatus.FAILURE, status)
        status = status.next()
        assertEquals(SetStatus.DROP, status)
        status = status.next()
        assertEquals(SetStatus.NORMAL, status)
    }
}
