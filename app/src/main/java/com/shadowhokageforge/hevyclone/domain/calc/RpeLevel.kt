package com.shadowhokageforge.hevyclone.domain.calc

/** RPE color thresholds from the prototype: >=9.5 failure, >=8 warmup, else normal. */
enum class RpeLevel { NORMAL, ELEVATED, CRITICAL }

object RpeLevelCalculator {
    fun levelFor(rpe: String): RpeLevel {
        val value = rpe.toDoubleOrNull() ?: return RpeLevel.NORMAL
        return when {
            value >= 9.5 -> RpeLevel.CRITICAL
            value >= 8.0 -> RpeLevel.ELEVATED
            else -> RpeLevel.NORMAL
        }
    }
}
