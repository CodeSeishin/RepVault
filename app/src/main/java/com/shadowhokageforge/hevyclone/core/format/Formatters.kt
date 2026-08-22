package com.shadowhokageforge.hevyclone.core.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

object Formatters {

    /** Live timer label while a session is active - derived from elapsed seconds, never accumulated. */
    fun timerLabel(elapsedSeconds: Long): String {
        val e = elapsedSeconds.coerceAtLeast(0)
        val hh = e / 3600
        val mm = (e / 60) % 60
        val ss = e % 60
        val minutePart = if (hh > 0) mm.toString().padStart(2, '0') else mm.toString()
        val prefix = if (hh > 0) "$hh:" else ""
        return "$prefix$minutePart:${ss.toString().padStart(2, '0')}"
    }

    /** "1h 14min" / "52min" - matches the prototype's finish-duration formula verbatim. */
    fun durationLabel(seconds: Long): String {
        val totalMinutes = max(1L, (seconds / 60.0).roundToLong())
        return if (totalMinutes >= 60) {
            "${totalMinutes / 60}h ${totalMinutes % 60}min"
        } else {
            "${totalMinutes}min"
        }
    }

    /** "Off" / "30s" / "1min" / "1min 30s" - matches the prototype's restLabel verbatim. */
    fun restLabel(seconds: Int): String {
        if (seconds <= 0) return "Off"
        val m = seconds / 60
        val s = seconds % 60
        return when {
            m > 0 && s > 0 -> "${m}min ${s}s"
            m > 0 -> "${m}min"
            else -> "${s}s"
        }
    }

    /** Parses "m:ss" (or a bare number of seconds) time-field input into seconds. */
    fun parseDurationToSeconds(raw: String): Double {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return 0.0
        if (!trimmed.contains(':')) return trimmed.toDoubleOrNull() ?: 0.0
        val parts = trimmed.split(':')
        if (parts.size != 2) return 0.0
        val minutes = parts[0].toDoubleOrNull() ?: return 0.0
        val seconds = parts[1].toDoubleOrNull() ?: return 0.0
        return minutes * 60 + seconds
    }

    private val timestampFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy - h:mm a", Locale.US)

    /** "Wed, Aug 19, 2026 - 6:42 pm" */
    fun workoutTimestampLabel(epochMillis: Long): String {
        val dt = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        val formatted = timestampFormatter.format(dt)
        return formatted.dropLast(2) + formatted.takeLast(2).lowercase(Locale.US)
    }
}
