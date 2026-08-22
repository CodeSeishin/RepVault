package com.shadowhokageforge.hevyclone.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.hevyclone.core.format.Formatters
import com.shadowhokageforge.hevyclone.core.units.UnitConverter
import com.shadowhokageforge.hevyclone.di.AppContainer
import com.shadowhokageforge.hevyclone.domain.calc.VolumeCalculator
import com.shadowhokageforge.hevyclone.domain.model.CompletedWorkout
import com.shadowhokageforge.hevyclone.domain.repository.PreferencesRepository
import com.shadowhokageforge.hevyclone.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PreviewExercise(val name: String, val setCount: Int)

data class HistoryCardData(
    val id: String,
    val title: String,
    val timestampLabel: String,
    val description: String,
    val timeLabel: String,
    val volumeLabel: String,
    val prCount: Int,
    val photoCaptions: List<String>,
    val previewExercises: List<PreviewExercise>,
    val moreLabel: String,
)

data class HistoryUiState(
    val workoutCount: Int = 0,
    val totalHours: Int = 0,
    val cards: List<HistoryCardData> = emptyList(),
)

class HistoryViewModel(
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    fun deleteWorkout(id: String) {
        viewModelScope.launch { workoutRepository.delete(id) }
    }

    val state: StateFlow<HistoryUiState> = combine(
        workoutRepository.observeHistory(),
        preferencesRepository.prefs,
    ) { history, prefs ->
        val cards = history.map { workout -> workout.toCardData(prefs.unit) }
        HistoryUiState(
            workoutCount = history.size,
            totalHours = (history.sumOf { it.durationSeconds } / 3600.0).let { Math.round(it).toInt() },
            cards = cards,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistoryUiState())
}

private fun CompletedWorkout.toCardData(unit: com.shadowhokageforge.hevyclone.core.units.WeightUnit): HistoryCardData {
    val prCount = exercises.sumOf { ex -> ex.sets.count { it.personalRecord } }
    val preview = exercises.take(3).map { PreviewExercise(it.name, it.sets.size) }
    val moreLabel = if (exercises.size > 3) {
        "See ${exercises.size - 3} more exercises →"
    } else {
        "See workout details →"
    }
    return HistoryCardData(
        id = id,
        title = title,
        timestampLabel = Formatters.workoutTimestampLabel(startedAtEpochMillis),
        description = description,
        timeLabel = Formatters.durationLabel(durationSeconds),
        volumeLabel = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(exercises), unit),
        prCount = prCount,
        photoCaptions = photoCaptions,
        previewExercises = preview,
        moreLabel = moreLabel,
    )
}

fun AppContainer.historyViewModel(): HistoryViewModel =
    HistoryViewModel(workoutRepository, preferencesRepository)
