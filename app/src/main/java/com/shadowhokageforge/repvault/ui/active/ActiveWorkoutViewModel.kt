package com.shadowhokageforge.repvault.ui.active

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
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
) {
    /** At least one completed set is required before a workout can be saved (issue #4). */
    val canFinish: Boolean get() = hasSession && completedSetCount > 0
}

class ActiveWorkoutViewModel(
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<ActiveWorkoutUiState> = combine(
        activeWorkoutStore.session,
        activeWorkoutStore.elapsedSeconds,
        preferencesRepository.prefs,
    ) { session, elapsed, prefs ->
        if (session == null) {
            ActiveWorkoutUiState(hasSession = false)
        } else {
            ActiveWorkoutUiState(
                hasSession = true,
                title = session.title,
                timerLabel = Formatters.timerLabel(elapsed),
                volumeLabel = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(session.exercises), prefs.unit),
                completedSetCount = VolumeCalculator.completedSetCount(session.exercises),
                exerciseCount = session.exercises.size,
                unit = prefs.unit,
                exercises = session.exercises,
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

    /** [PRODUCT OVERRIDE] Discard returns to Workout, not History - plan §1 override #2. */
    suspend fun finish() {
        val priorMax = workoutRepository.maxWeightKgByExerciseId()
        val completed = activeWorkoutStore.finish(priorMax) ?: return
        workoutRepository.insert(completed)
    }

    fun discard() = activeWorkoutStore.discard()
}

fun AppContainer.activeWorkoutViewModel(): ActiveWorkoutViewModel =
    ActiveWorkoutViewModel(activeWorkoutStore, workoutRepository, preferencesRepository)
