package com.shadowhokageforge.repvault.domain.model

/**
 * Keystroke-level acceptance rules for the set-table KG/REPS/RPE boxes (enhancement #4). Each
 * function gates [androidx.compose.foundation.text.BasicTextField]'s onValueChange - a rejected
 * keystroke simply doesn't apply, so these must accept every intermediate state a valid value
 * passes through while typing (the empty string, and a lone trailing ".").
 */
object SetInputRules {

    private val weightRegex = Regex("""^\d{0,3}(\.\d{0,1})?$""")
    private val repsRegex = Regex("""^\d{0,2}$""")
    private val rpeRegex = Regex("""^\d{0,2}(\.\d{0,1})?$""")

    /** Up to 3 integer digits + optional single decimal place, max 999.9. */
    fun acceptWeight(value: String): Boolean {
        if (!weightRegex.matches(value)) return false
        val n = value.toDoubleOrNull() ?: return true
        return n <= 999.9
    }

    /** Up to 2 integer digits, max 99. */
    fun acceptReps(value: String): Boolean {
        if (!repsRegex.matches(value)) return false
        val n = value.toIntOrNull() ?: return true
        return n <= 99
    }

    /** Up to 2 integer digits + optional single decimal place, max 10.0. */
    fun acceptRpe(value: String): Boolean {
        if (!rpeRegex.matches(value)) return false
        val n = value.toDoubleOrNull() ?: return true
        return n <= 10.0
    }
}
