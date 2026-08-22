package com.shadowhokageforge.hevyclone.core.units

import kotlin.math.roundToInt

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb"),
}

/**
 * The only place kg<->lb conversion happens (contract §7). Storage is always kg; conversion
 * happens only at the UI boundary. Formula matches the prototype verbatim: `kg * 2.205`, rounded.
 */
object UnitConverter {
    private const val KG_TO_LB = 2.205

    fun kgToDisplay(kg: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.KG -> kg
        WeightUnit.LB -> kg * KG_TO_LB
    }

    /** Rounded display value, matching the prototype's `Math.round`. */
    fun kgToDisplayRounded(kg: Double, unit: WeightUnit): Int =
        kgToDisplay(kg, unit).roundToInt()

    fun displayToKg(value: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.KG -> value
        WeightUnit.LB -> value / KG_TO_LB
    }

    /**
     * Raw stored-value display for a single set field (contract's `w(a)` in the prototype):
     * kg is shown exactly as stored (no rounding - preserves half-kg plates like "32.5"),
     * lb is converted and rounded to a whole number. This is distinct from [volumeLabel]/
     * [kgToDisplayRounded], which always round because they aggregate multiple sets.
     */
    fun weightValueLabel(rawKgValue: String, unit: WeightUnit): String = when (unit) {
        WeightUnit.KG -> rawKgValue
        WeightUnit.LB -> {
            val kg = rawKgValue.toDoubleOrNull() ?: return rawKgValue
            kgToDisplayRounded(kg, unit).toString()
        }
    }

    fun distanceLabel(unit: WeightUnit): String = if (unit == WeightUnit.LB) "MI" else "KM"

    fun weightLabel(unit: WeightUnit): String = unit.label.uppercase()

    /** en-US grouped integer, e.g. "12,960" - matches the prototype's `toLocaleString('en-US')`. */
    fun grouped(value: Int): String {
        val s = kotlin.math.abs(value).toString()
        val sb = StringBuilder()
        for ((i, c) in s.reversed().withIndex()) {
            if (i != 0 && i % 3 == 0) sb.append(',')
            sb.append(c)
        }
        val grouped = sb.reverse().toString()
        return if (value < 0) "-$grouped" else grouped
    }

    /** "{grouped(displayWeight)} {unit}" - matches the prototype's volLabel(). */
    fun volumeLabel(volumeKg: Double, unit: WeightUnit): String =
        "${grouped(kgToDisplayRounded(volumeKg, unit))} ${unit.label}"
}
