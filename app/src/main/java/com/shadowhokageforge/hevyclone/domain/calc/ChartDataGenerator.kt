package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.UnitConverter
import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ChartBar
import com.shadowhokageforge.hevyclone.domain.model.ChartData
import com.shadowhokageforge.hevyclone.domain.model.ChartMetric
import com.shadowhokageforge.hevyclone.domain.model.ChartRange
import com.shadowhokageforge.hevyclone.domain.model.CompletedWorkout
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

/** Profile chart data, bucketed from real workout history (issue #11) - not illustrative. */
object ChartDataGenerator {

    private data class Bucket(val label: String, val start: LocalDate, val endExclusive: LocalDate)

    fun generateFromHistory(
        history: List<CompletedWorkout>,
        metric: ChartMetric,
        range: ChartRange,
        unit: WeightUnit,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): ChartData {
        val zone = ZoneId.systemDefault()
        val today = Instant.ofEpochMilli(nowEpochMillis).atZone(zone).toLocalDate()
        val buckets = buildBuckets(range, today)

        val workoutDates = history.map { it.startedAtEpochMillis to Instant.ofEpochMilli(it.startedAtEpochMillis).atZone(zone).toLocalDate() }

        val values = buckets.map { bucket ->
            val matching = history.filterIndexed { i, _ ->
                val date = workoutDates[i].second
                !date.isBefore(bucket.start) && date.isBefore(bucket.endExclusive)
            }
            when (metric) {
                ChartMetric.HOURS -> matching.sumOf { it.durationSeconds } / 3600.0
                ChartMetric.VOLUME -> matching.sumOf { VolumeCalculator.totalVolumeKg(it.exercises) }
            }
        }

        val max = values.maxOrNull() ?: 0.0
        val bars = buckets.mapIndexed { i, bucket ->
            ChartBar(
                label = bucket.label,
                percent = if (max > 0) (values[i] / max * 100.0).roundToInt() else 0,
                isLatest = i == buckets.lastIndex,
            )
        }

        val totalValue = values.sum()
        val totalLabel = if (metric == ChartMetric.HOURS) {
            "${totalValue.roundToInt()} h"
        } else {
            UnitConverter.volumeLabel(totalValue, unit)
        }
        val metricCaption = if (metric == ChartMetric.HOURS) "TRAINING TIME" else "TOTAL VOLUME"
        val rangeCaption = when (range) {
            ChartRange.THREE_MONTHS -> "LAST 3 MONTHS"
            ChartRange.ONE_YEAR -> "LAST 12 MONTHS"
            ChartRange.ALL_TIME -> "ALL TIME"
        }

        return ChartData(caption = "$metricCaption · $rangeCaption", total = totalLabel, bars = bars)
    }

    private fun buildBuckets(range: ChartRange, today: LocalDate): List<Bucket> = when (range) {
        ChartRange.THREE_MONTHS -> (0 until 13).map { i ->
            val end = today.plusDays(1).minusDays((12 - i) * 7L)
            val start = end.minusDays(7)
            Bucket(if (i % 3 == 0) "W${i + 1}" else "", start, end)
        }
        ChartRange.ONE_YEAR -> (0 until 12).map { i ->
            val month = YearMonth.from(today).minusMonths((11 - i).toLong())
            val start = month.atDay(1)
            val end = month.plusMonths(1).atDay(1)
            Bucket("JFMAMJJASOND"[month.monthValue - 1].toString(), start, end)
        }
        ChartRange.ALL_TIME -> (0 until 10).map { i ->
            val end = today.plusDays(1).minusDays((9 - i) * 91L)
            val start = end.minusDays(91)
            Bucket(if (i % 2 == 0) "Q${i / 2 + 1}" else "", start, end)
        }
    }
}
