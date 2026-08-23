package com.shadowhokageforge.repvault.domain.calc

import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.ExerciseType

enum class ExerciseStatMetric { HEAVIEST_WEIGHT, ONE_REP_MAX, BEST_SET_VOLUME }

/** A single completed set's raw weight/reps - kept raw rather than pre-formatted, so a caller can
 * format the 1RM label through the exact existing [OneRepMax.estimateLabel] instead of
 * re-deriving its convert-before-multiply rounding order (issue #5). */
data class RawWeightSet(val weightKg: Double, val reps: Int)

data class SetRecord(val weightKg: Double, val bestReps: Int)

data class ExerciseSessionPoint(val epochMillis: Long, val heaviestWeightKg: Double, val oneRepMaxKg: Double, val bestSetVolumeKg: Double)

data class ExercisePersonalRecords(
    val heaviestSet: RawWeightSet?,
    val bestOneRepMaxSet: RawWeightSet?,
    val bestSetVolumeSet: RawWeightSet?,
    val bestSessionVolumeKg: Double?,
)

data class ExerciseStats(
    val records: ExercisePersonalRecords,
    /** Every distinct weight ever lifted for this exercise, with the most reps done at it - descending by weight. */
    val setRecords: List<SetRecord>,
    /** One point per workout that included this exercise, ascending by date. */
    val sessions: List<ExerciseSessionPoint>,
)

/**
 * Per-exercise strength history (issue #5), computed only over completed WEIGHTS sets - the only
 * type these PR concepts are meaningful for. PR *numbers* are kept as raw (weight, reps) pairs
 * rather than pre-formatted, so the UI formats the 1RM label through [OneRepMax.estimateLabel]
 * directly instead of re-deriving its rounding order.
 */
object ExerciseStatsCalculator {

    fun compute(history: List<CompletedWorkout>, exerciseId: Long): ExerciseStats {
        val byWorkout: List<Pair<Long, List<RawWeightSet>>> = history.mapNotNull { workout ->
            val sets = workout.exercises
                .filter { it.exerciseId == exerciseId && it.type == ExerciseType.WEIGHTS }
                .flatMap { it.sets }
                .filter { it.completed }
                .mapNotNull { set ->
                    val w = set.valueA.toDoubleOrNull() ?: return@mapNotNull null
                    val r = set.valueB.toIntOrNull() ?: return@mapNotNull null
                    RawWeightSet(w, r)
                }
            if (sets.isEmpty()) null else workout.startedAtEpochMillis to sets
        }

        val allSets = byWorkout.flatMap { it.second }
        if (allSets.isEmpty()) {
            return ExerciseStats(ExercisePersonalRecords(null, null, null, null), emptyList(), emptyList())
        }

        val heaviestSet = allSets.maxByOrNull { it.weightKg }
        val bestOneRepMaxSet = allSets.maxByOrNull { oneRepMaxKg(it) }
        val bestSetVolumeSet = allSets.maxByOrNull { it.weightKg * it.reps }
        val bestSessionVolumeKg = byWorkout.maxOf { (_, sets) -> sets.sumOf { it.weightKg * it.reps } }

        val setRecords = allSets
            .groupBy { it.weightKg }
            .map { (weight, sets) -> SetRecord(weight, sets.maxOf { it.reps }) }
            .sortedByDescending { it.weightKg }

        val sessions = byWorkout
            .map { (startedAt, sets) ->
                ExerciseSessionPoint(
                    epochMillis = startedAt,
                    heaviestWeightKg = sets.maxOf { it.weightKg },
                    oneRepMaxKg = sets.maxOf { oneRepMaxKg(it) },
                    bestSetVolumeKg = sets.maxOf { it.weightKg * it.reps },
                )
            }
            .sortedBy { it.epochMillis }

        return ExerciseStats(
            records = ExercisePersonalRecords(heaviestSet, bestOneRepMaxSet, bestSetVolumeSet, bestSessionVolumeKg),
            setRecords = setRecords,
            sessions = sessions,
        )
    }

    /** Same formula as [OneRepMax], kept in kg for ranking/plotting only - the displayed PR label
     * goes through [OneRepMax.estimateLabel] directly for exact rounding parity. */
    private fun oneRepMaxKg(set: RawWeightSet): Double = set.weightKg * (1.0 + set.reps / 30.0)
}
