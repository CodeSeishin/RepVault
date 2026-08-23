package com.shadowhokageforge.repvault.ui.exercisedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.ExerciseStatMetric
import com.shadowhokageforge.repvault.domain.calc.ExerciseStatsCalculator
import com.shadowhokageforge.repvault.domain.calc.OneRepMax
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.ui.components.LinePoint
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SetRecordRow(val weightLabel: String, val repsLabel: String)

data class ExerciseDetailUiState(
    val loading: Boolean = true,
    val name: String = "",
    val primaryMuscles: String = "",
    val secondaryMuscles: String = "",
    val metric: ExerciseStatMetric = ExerciseStatMetric.HEAVIEST_WEIGHT,
    val range: ChartRange = ChartRange.THREE_MONTHS,
    val chartPoints: List<LinePoint> = emptyList(),
    val heaviestWeightLabel: String = "—",
    val bestOneRepMaxLabel: String = "—",
    val bestSetVolumeLabel: String = "—",
    val bestSessionVolumeLabel: String = "—",
    val setRecords: List<SetRecordRow> = emptyList(),
)

private val chartDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)

/** Per-exercise strength history and PR screen (issue #5). */
class ExerciseDetailViewModel(
    private val exerciseId: Long,
    private val workoutRepository: WorkoutRepository,
    exerciseRepository: ExerciseRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val exerciseName = MutableStateFlow<String?>(null)
    private val primaryMuscles = MutableStateFlow("")
    private val secondaryMuscles = MutableStateFlow("")
    private val metric = MutableStateFlow(ExerciseStatMetric.HEAVIEST_WEIGHT)
    private val range = MutableStateFlow(ChartRange.THREE_MONTHS)

    val state: StateFlow<ExerciseDetailUiState> = combine(
        exerciseName, workoutRepository.observeHistory(), preferencesRepository.prefs, metric, range,
    ) { name, history, prefs, m, r ->
        if (name == null) {
            ExerciseDetailUiState(loading = true)
        } else {
            val stats = ExerciseStatsCalculator.compute(history, exerciseId)
            val cutoff = rangeCutoffMillis(r)
            val points = stats.sessions
                .filter { it.epochMillis >= cutoff }
                .map { session ->
                    val kg = when (m) {
                        ExerciseStatMetric.HEAVIEST_WEIGHT -> session.heaviestWeightKg
                        ExerciseStatMetric.ONE_REP_MAX -> session.oneRepMaxKg
                        ExerciseStatMetric.BEST_SET_VOLUME -> session.bestSetVolumeKg
                    }
                    LinePoint(chartDateLabel(session.epochMillis), UnitConverter.kgToDisplay(kg, prefs.unit))
                }
            ExerciseDetailUiState(
                loading = false,
                name = name,
                primaryMuscles = primaryMuscles.value,
                secondaryMuscles = secondaryMuscles.value,
                metric = m,
                range = r,
                chartPoints = points,
                heaviestWeightLabel = stats.records.heaviestSet?.let { weightLabel(it.weightKg, prefs.unit) } ?: "—",
                bestOneRepMaxLabel = stats.records.bestOneRepMaxSet?.let {
                    OneRepMax.estimateLabel(ExerciseType.WEIGHTS, WorkoutSet(valueA = it.weightKg.toString(), valueB = it.reps.toString()), prefs.unit)
                } ?: "—",
                bestSetVolumeLabel = stats.records.bestSetVolumeSet?.let { UnitConverter.volumeLabel(it.weightKg * it.reps, prefs.unit) } ?: "—",
                bestSessionVolumeLabel = stats.records.bestSessionVolumeKg?.let { UnitConverter.volumeLabel(it, prefs.unit) } ?: "—",
                setRecords = stats.setRecords.map { SetRecordRow(weightLabel(it.weightKg, prefs.unit), "${it.bestReps} reps") },
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseDetailUiState())

    init {
        viewModelScope.launch {
            val exercise = exerciseRepository.getById(exerciseId)
            primaryMuscles.value = exercise?.primaryMuscles?.joinToString(", ") { it.label }.orEmpty()
            secondaryMuscles.value = exercise?.secondaryMuscles?.joinToString(", ") { it.label }.orEmpty()
            exerciseName.value = exercise?.name ?: ""
        }
    }

    fun setMetric(value: ExerciseStatMetric) { metric.value = value }
    fun setRange(value: ChartRange) { range.value = value }

    private fun weightLabel(weightKg: Double, unit: WeightUnit): String =
        "${UnitConverter.weightValueLabel(weightKg.toString(), unit)} ${unit.label}"

    private fun chartDateLabel(epochMillis: Long): String =
        chartDateFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()))

    private fun rangeCutoffMillis(range: ChartRange, nowEpochMillis: Long = System.currentTimeMillis()): Long {
        val days = when (range) {
            ChartRange.THREE_MONTHS -> 91L
            ChartRange.ONE_YEAR -> 365L
            ChartRange.ALL_TIME -> return 0L
        }
        return nowEpochMillis - days * 24L * 3600L * 1000L
    }
}

fun AppContainer.exerciseDetailViewModel(exerciseId: Long): ExerciseDetailViewModel =
    ExerciseDetailViewModel(exerciseId, workoutRepository, exerciseRepository, preferencesRepository)
