package com.shadowhokageforge.repvault.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.PickerInitials
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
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
    val initials: String = "",
)

class HistoryViewModel(
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    fun deleteWorkout(id: String) {
        viewModelScope.launch { workoutRepository.delete(id) }
    }

    val state: StateFlow<HistoryUiState> = combine(
        workoutRepository.observeHistory(),
        preferencesRepository.prefs,
        profileRepository.observe(),
    ) { history, prefs, profile ->
        val cards = history.map { workout -> workout.toCardData(prefs.unit) }
        HistoryUiState(
            workoutCount = history.size,
            totalHours = (history.sumOf { it.durationSeconds } / 3600.0).let { Math.round(it).toInt() },
            cards = cards,
            initials = profile?.name?.let { PickerInitials.of(it) }.orEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistoryUiState())
}

private fun CompletedWorkout.toCardData(unit: com.shadowhokageforge.repvault.core.units.WeightUnit): HistoryCardData {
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
    HistoryViewModel(workoutRepository, preferencesRepository, profileRepository)
