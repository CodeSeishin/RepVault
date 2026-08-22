package com.shadowhokageforge.repvault.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.MuscleSplitCalculator
import com.shadowhokageforge.repvault.domain.calc.OneRepMax
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.ExerciseType
import com.shadowhokageforge.repvault.domain.model.MuscleSplitSlice
import com.shadowhokageforge.repvault.domain.model.SetStatus
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailSetRow(val tag: String, val status: SetStatus, val normalNumber: Int, val value: String, val meta: String, val isPr: Boolean)
data class DetailExerciseData(val name: String, val muscle: String, val columnHeader: String, val rows: List<DetailSetRow>)

data class WorkoutDetailUiState(
    val loading: Boolean = true,
    val title: String = "",
    val timestampLabel: String = "",
    val description: String = "",
    val duration: String = "",
    val volume: String = "",
    val setCount: Int = 0,
    val records: Int = 0,
    val muscleSplit: List<MuscleSplitSlice> = emptyList(),
    val exercises: List<DetailExerciseData> = emptyList(),
)

class WorkoutDetailViewModel(
    workoutId: String,
    workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val workout = MutableStateFlow<CompletedWorkout?>(null)
    private var loaded = false

    val state: StateFlow<WorkoutDetailUiState> = combine(
        workout,
        preferencesRepository.prefs,
    ) { w, prefs ->
        if (w == null) WorkoutDetailUiState(loading = !loaded) else w.toUiState(prefs.unit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutDetailUiState())

    init {
        viewModelScope.launch {
            workout.value = workoutRepository.getById(workoutId)
            loaded = true
        }
    }
}

private fun CompletedWorkout.toUiState(unit: WeightUnit): WorkoutDetailUiState {
    val records = exercises.sumOf { ex -> ex.sets.count { it.personalRecord } }
    return WorkoutDetailUiState(
        loading = false,
        title = title,
        timestampLabel = Formatters.workoutTimestampLabel(startedAtEpochMillis),
        description = description,
        duration = Formatters.durationLabel(durationSeconds),
        volume = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(exercises), unit),
        setCount = VolumeCalculator.totalSetCount(exercises),
        records = records,
        muscleSplit = MuscleSplitCalculator.compute(exercises),
        exercises = exercises.map { it.toDetailData(unit) },
    )
}

private fun WorkoutExercise.toDetailData(unit: WeightUnit): DetailExerciseData {
    val columnHeader = when (type) {
        ExerciseType.DISTANCE -> "DISTANCE & TIME"
        ExerciseType.DURATION -> "TIME"
        ExerciseType.BODYWEIGHT -> "REPS"
        ExerciseType.WEIGHT_DISTANCE -> "${UnitConverter.weightLabel(unit)} × ${UnitConverter.distanceLabel(unit)}"
        ExerciseType.WEIGHTS -> "${UnitConverter.weightLabel(unit)} × REPS"
    } + "   ·   RPE"

    var normalCounter = 0
    val rows = sets.map { set ->
        val tag = when (set.status) {
            SetStatus.NORMAL -> { normalCounter++; normalCounter.toString() }
            SetStatus.WARMUP -> "W"
            SetStatus.FAILURE -> "F"
            SetStatus.DROP -> "D"
        }
        val value = setValueLabel(type, set, unit)
        val oneRm = OneRepMax.estimateLabel(type, set, unit) ?: "—"
        DetailSetRow(tag = tag, status = set.status, normalNumber = normalCounter, value = value, meta = oneRm, isPr = set.personalRecord)
    }
    return DetailExerciseData(name = name, muscle = muscles.joinToString(", ") { it.label }, columnHeader = columnHeader, rows = rows)
}

private fun setValueLabel(type: ExerciseType, set: WorkoutSet, unit: WeightUnit): String {
    val base = when (type) {
        ExerciseType.DISTANCE -> {
            val distance = set.valueA.toDoubleOrNull()
            val distanceLabel = if (distance != null) "${set.valueA} ${UnitConverter.distanceLabel(unit)}" else "—"
            "$distanceLabel · ${set.valueB}"
        }
        ExerciseType.DURATION -> set.valueB
        ExerciseType.BODYWEIGHT -> "${set.valueB} reps"
        ExerciseType.WEIGHT_DISTANCE ->
            "${UnitConverter.weightValueLabel(set.valueA, unit)} ${unit.label} × ${set.valueB} ${UnitConverter.distanceLabel(unit)}"
        ExerciseType.WEIGHTS ->
            "${UnitConverter.weightValueLabel(set.valueA, unit)} ${unit.label} × ${set.valueB}"
    }
    return if (set.rpe.isNotBlank()) "$base   ·   RPE ${set.rpe}" else base
}

fun AppContainer.workoutDetailViewModel(workoutId: String): WorkoutDetailViewModel =
    WorkoutDetailViewModel(workoutId, workoutRepository, preferencesRepository)
