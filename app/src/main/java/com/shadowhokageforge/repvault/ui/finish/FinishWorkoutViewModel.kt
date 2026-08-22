package com.shadowhokageforge.repvault.ui.finish

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class FinishWorkoutUiState(
    val hasSession: Boolean = false,
    val title: String = "",
    val description: String = "",
    val durationLabel: String = "",
    val volumeLabel: String = "",
    val setCount: Int = 0,
    val exerciseCount: Int = 0,
)

/**
 * Backs the Finish Workout summary screen (issue #6) - shown when the athlete taps Finish,
 * before the session is actually saved. The active session is untouched until [save] is called,
 * so navigating back just returns to Active Workout with nothing lost.
 */
class FinishWorkoutViewModel(
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val titleOverride = MutableStateFlow<String?>(null)
    private val description = MutableStateFlow("")

    val state: StateFlow<FinishWorkoutUiState> = combine(
        activeWorkoutStore.session,
        activeWorkoutStore.elapsedSeconds,
        preferencesRepository.prefs,
        titleOverride,
        description,
    ) { session, elapsed, prefs, title, desc ->
        if (session == null) {
            FinishWorkoutUiState(hasSession = false)
        } else {
            FinishWorkoutUiState(
                hasSession = true,
                title = title ?: session.title,
                description = desc,
                durationLabel = Formatters.durationLabel(elapsed),
                volumeLabel = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(session.exercises), prefs.unit),
                setCount = VolumeCalculator.completedSetCount(session.exercises),
                exerciseCount = session.exercises.size,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinishWorkoutUiState())

    fun setTitle(value: String) { titleOverride.value = value }
    fun setDescription(value: String) { description.value = value }

    /** Returns true if the workout was saved. */
    suspend fun save(): Boolean {
        val current = state.value
        if (!current.hasSession) return false
        val priorMax = workoutRepository.maxWeightKgByExerciseId()
        val completed = activeWorkoutStore.finish(priorMax, current.title, current.description) ?: return false
        workoutRepository.insert(completed)
        return true
    }

    fun discard() = activeWorkoutStore.discard()
}

fun AppContainer.finishWorkoutViewModel(): FinishWorkoutViewModel =
    FinishWorkoutViewModel(activeWorkoutStore, workoutRepository, preferencesRepository)
