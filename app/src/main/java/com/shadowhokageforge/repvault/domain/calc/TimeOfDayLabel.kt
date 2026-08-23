package com.shadowhokageforge.repvault.domain.calc

/** Default workout title bucketed from the local hour of day (0-23) it was started at. */
object TimeOfDayLabel {
    fun of(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "Morning Workout"
        in 12..16 -> "Afternoon Workout"
        in 17..20 -> "Evening Workout"
        else -> "Night Workout" // 21-23, 0-4
    }
}
