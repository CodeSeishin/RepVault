package com.shadowhokageforge.repvault.ui.active

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
import com.shadowhokageforge.repvault.session.RestTimerPhase
import com.shadowhokageforge.repvault.session.RestTimerStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ActiveWorkoutUiState(
    val hasSession: Boolean = false,
    val title: String = "",
    val timerLabel: String = "0:00",
    val volumeLabel: String = "",
    val completedSetCount: Int = 0,
    val exerciseCount: Int = 0,
    val unit: WeightUnit = WeightUnit.KG,
    val exercises: List<WorkoutExercise> = emptyList(),
    /** Most recent prior sets performed for each exercise id, for the "previous" placeholder (issue #2). */
    val previousSetsByExerciseId: Map<Long, List<WorkoutSet>> = emptyMap(),
    /** null when no rest is counting down - drives the header countdown pill (plan §3). */
    val restTimerSecondsRemaining: Int? = null,
    /** True while the main elapsed clock is paused (issue #3) - independent of the rest timer. */
    val isPaused: Boolean = false,
) {
    /** At least one completed set is required before a workout can be saved (issue #4). */
    val canFinish: Boolean get() = hasSession && completedSetCount > 0

    /** Any unchecked set blocks Finish until the user clears them (issue #7). */
    val hasIncompleteSets: Boolean get() = exercises.any { ex -> ex.sets.any { !it.completed } }
}

class ActiveWorkoutViewModel(
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
    private val restTimerStore: RestTimerStore,
) : ViewModel() {

    val state: StateFlow<ActiveWorkoutUiState> = combine(
        activeWorkoutStore.session,
        activeWorkoutStore.elapsedSeconds,
        preferencesRepository.prefs,
        workoutRepository.observeHistory(),
        restTimerStore.phase,
    ) { session, elapsed, prefs, history, restPhase ->
        if (session == null) {
            ActiveWorkoutUiState(hasSession = false)
        } else {
            // Most recent occurrence of each exercise wins (issue #2 - "previous" placeholder).
            val previousByExerciseId = history
                .sortedByDescending { it.startedAtEpochMillis }
                .flatMap { w -> w.exercises.map { it.exerciseId to it.sets } }
                .distinctBy { it.first }
                .toMap()
            ActiveWorkoutUiState(
                hasSession = true,
                title = session.title,
                timerLabel = Formatters.timerLabel(elapsed),
                volumeLabel = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(session.exercises), prefs.unit),
                completedSetCount = VolumeCalculator.completedSetCount(session.exercises),
                exerciseCount = session.exercises.size,
                unit = prefs.unit,
                exercises = session.exercises,
                previousSetsByExerciseId = previousByExerciseId,
                restTimerSecondsRemaining = (restPhase as? RestTimerPhase.Running)?.remainingSeconds,
                isPaused = session.pausedAtEpochMillis != null,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ActiveWorkoutUiState())

    fun moveUp(index: Int) = activeWorkoutStore.moveUp(index)
    fun moveDown(index: Int) = activeWorkoutStore.moveDown(index)
    fun removeExercise(index: Int) = activeWorkoutStore.removeAt(index)
    fun addSet(index: Int) = activeWorkoutStore.addSet(index)
    fun removeSet(index: Int, setIndex: Int) = activeWorkoutStore.removeSet(index, setIndex)
    fun updateField(index: Int, setIndex: Int, a: String? = null, b: String? = null, rpe: String? = null) =
        activeWorkoutStore.updateField(index, setIndex, a, b, rpe)
    fun cycleStatus(index: Int, setIndex: Int) = activeWorkoutStore.cycleStatus(index, setIndex)
    fun toggleDone(index: Int, setIndex: Int) = activeWorkoutStore.toggleDone(index, setIndex)
    fun cycleRest(index: Int) = activeWorkoutStore.cycleRest(index)

    fun clearIncompleteSets() = activeWorkoutStore.clearIncompleteSets()

    fun discard() = activeWorkoutStore.discard()

    fun skipRestTimer() = restTimerStore.skip()

    fun pauseTimer() = activeWorkoutStore.pause()
    fun resumeTimer() = activeWorkoutStore.resume()
    fun setElapsedSeconds(seconds: Long) = activeWorkoutStore.setElapsedSeconds(seconds)
}

fun AppContainer.activeWorkoutViewModel(): ActiveWorkoutViewModel =
    ActiveWorkoutViewModel(activeWorkoutStore, workoutRepository, preferencesRepository, restTimerStore)
