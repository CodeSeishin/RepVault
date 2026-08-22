package com.shadowhokageforge.repvault.core.time

/** Injectable clock so timer/duration logic is deterministic in tests (contract §6). */
interface TimeSource {
    fun nowEpochMillis(): Long
}

object SystemTimeSource : TimeSource {
    override fun nowEpochMillis(): Long = System.currentTimeMillis()
}
