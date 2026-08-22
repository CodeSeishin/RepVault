package com.shadowhokageforge.hevyclone.domain.calc

import com.shadowhokageforge.hevyclone.core.units.UnitConverter
import com.shadowhokageforge.hevyclone.core.units.WeightUnit
import com.shadowhokageforge.hevyclone.domain.model.ChartBar
import com.shadowhokageforge.hevyclone.domain.model.ChartData
import com.shadowhokageforge.hevyclone.domain.model.ChartMetric
import com.shadowhokageforge.hevyclone.domain.model.ChartRange
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * [ASSUMPTION] The prototype generates deterministic illustrative chart data rather than
 * deriving it from real history (ui-spec.md §15, §22). Reproduced verbatim - this is
 * decoration, not analytics.
 */
object ChartDataGenerator {

    fun generate(metric: ChartMetric, range: ChartRange, unit: WeightUnit): ChartData {
        val n = when (range) {
            ChartRange.THREE_MONTHS -> 13
            ChartRange.ONE_YEAR -> 12
            ChartRange.ALL_TIME -> 10
        }
        val base = if (metric == ChartMetric.HOURS) 6.0 else 9000.0
        val phaseShift = if (range == ChartRange.ONE_YEAR) 0.6 else 0.2

        val values = DoubleArray(n) { i ->
            val growth = if (range == ChartRange.ALL_TIME) 1.0 + i * 0.06 else 1.0
            base * (0.55 + 0.45 * abs(sin(i * 1.7 + phaseShift))) * growth
        }
        val max = values.max()
        val total = values.sum()

        val bars = values.mapIndexed { i, v ->
            ChartBar(
                label = barLabel(range, i),
                percent = (v / max * 100.0).roundToInt(),
                isLatest = i == n - 1,
            )
        }

        val totalLabel = if (metric == ChartMetric.HOURS) {
            "${total.roundToInt()} h"
        } else {
            UnitConverter.volumeLabel(total, unit)
        }
        val metricCaption = if (metric == ChartMetric.HOURS) "TRAINING TIME" else "TOTAL VOLUME"
        val rangeCaption = when (range) {
            ChartRange.THREE_MONTHS -> "LAST 3 MONTHS"
            ChartRange.ONE_YEAR -> "LAST 12 MONTHS"
            ChartRange.ALL_TIME -> "ALL TIME"
        }

        return ChartData(caption = "$metricCaption · $rangeCaption", total = totalLabel, bars = bars)
    }

    private fun barLabel(range: ChartRange, i: Int): String = when (range) {
        ChartRange.THREE_MONTHS -> if (i % 3 == 0) "W${i + 1}" else ""
        ChartRange.ONE_YEAR -> "JFMAMJJASOND"[i].toString()
        ChartRange.ALL_TIME -> if (i % 2 == 0) "Q${i / 2 + 1}" else ""
    }
}
