package com.shadowhokageforge.hevyclone.domain.calc

/** "Bench Press (Barbell)" -> "BP", "Push Up" -> "PU" - matches the prototype verbatim. */
object PickerInitials {
    fun of(name: String): String =
        name.replace(Regex("[^A-Za-z ]"), "")
            .split(' ')
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().toString() }
}
