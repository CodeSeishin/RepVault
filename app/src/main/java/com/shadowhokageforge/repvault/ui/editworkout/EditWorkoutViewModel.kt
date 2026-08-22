package com.shadowhokageforge.repvault.ui.editworkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.VolumeCalculator
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.session.WorkoutEditStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EditWorkoutUiState(
    val loaded: Boolean = false,
    val title: String = "",
    val volumeLabel: String = "",
    val completedSetCount: Int = 0,
    val exerciseCount: Int = 0,
    val unit: WeightUnit = WeightUnit.KG,
    val exercises: List<WorkoutExercise> = emptyList(),
)

class EditWorkoutViewModel(
    workoutId: String,
    private val workoutEditStore: WorkoutEditStore,
    private val workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<EditWorkoutUiState> = combine(
        workoutEditStore.draft,
        preferencesRepository.prefs,
    ) { workout, prefs ->
        if (workout == null) {
            EditWorkoutUiState(loaded = false)
        } else {
            EditWorkoutUiState(
                loaded = true,
                title = workout.title,
                volumeLabel = UnitConverter.volumeLabel(VolumeCalculator.totalVolumeKg(workout.exercises), prefs.unit),
                completedSetCount = VolumeCalculator.completedSetCount(workout.exercises),
                exerciseCount = workout.exercises.size,
                unit = prefs.unit,
                exercises = workout.exercises,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EditWorkoutUiState())

    init {
        viewModelScope.launch {
            if (workoutEditStore.draft.value?.id != workoutId) {
                workoutRepository.getById(workoutId)?.let { workoutEditStore.start(it) }
            }
        }
    }

    fun moveUp(index: Int) = workoutEditStore.moveUp(index)
    fun moveDown(index: Int) = workoutEditStore.moveDown(index)
    fun removeExercise(index: Int) = workoutEditStore.removeAt(index)
    fun addSet(index: Int) = workoutEditStore.addSet(index)
    fun removeSet(index: Int, setIndex: Int) = workoutEditStore.removeSet(index, setIndex)
    fun updateField(index: Int, setIndex: Int, a: String? = null, b: String? = null, rpe: String? = null) =
        workoutEditStore.updateField(index, setIndex, a, b, rpe)
    fun cycleStatus(index: Int, setIndex: Int) = workoutEditStore.cycleStatus(index, setIndex)
    fun toggleDone(index: Int, setIndex: Int) = workoutEditStore.toggleDone(index, setIndex)
    fun cycleRest(index: Int) = workoutEditStore.cycleRest(index)

    fun cancel() = workoutEditStore.clear()

    suspend fun save() {
        val workout = workoutEditStore.draft.value ?: return
        workoutRepository.update(workout)
        workoutEditStore.clear()
    }
}

fun AppContainer.editWorkoutViewModel(workoutId: String): EditWorkoutViewModel =
    EditWorkoutViewModel(workoutId, workoutEditStore, workoutRepository, preferencesRepository)
