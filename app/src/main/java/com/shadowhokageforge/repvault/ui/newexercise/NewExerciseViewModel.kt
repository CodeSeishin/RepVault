package com.shadowhokageforge.repvault.ui.newexercise

import androidx.lifecycle.ViewModel
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.di.PendingPickerSelection
import com.shadowhokageforge.repvault.domain.model.Equipment
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.ExerciseDisplayType
import com.shadowhokageforge.repvault.domain.model.MuscleGroup
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NewExerciseUiState(
    val name: String = "",
    val equipment: Equipment = Equipment.NONE,
    val primaryMuscles: Set<MuscleGroup> = emptySet(),
    val secondaryMuscles: Set<MuscleGroup> = emptySet(),
    val type: ExerciseDisplayType = ExerciseDisplayType.WEIGHTS_REPS,
) {
    val createEnabled: Boolean get() = name.trim().isNotEmpty() && primaryMuscles.isNotEmpty()
}

class NewExerciseViewModel(
    private val forPicker: Boolean,
    private val exerciseRepository: ExerciseRepository,
    private val pendingPickerSelection: PendingPickerSelection,
) : ViewModel() {

    private val _state = MutableStateFlow(NewExerciseUiState())
    val state: StateFlow<NewExerciseUiState> = _state.asStateFlow()

    fun setName(name: String) { _state.value = _state.value.copy(name = name) }
    fun setEquipment(equipment: Equipment) { _state.value = _state.value.copy(equipment = equipment) }

    /** Toggles [muscle] in/out of the multi-select primary set (issue #3). */
    fun togglePrimary(muscle: MuscleGroup) {
        val current = _state.value.primaryMuscles
        _state.value = _state.value.copy(primaryMuscles = if (muscle in current) current - muscle else current + muscle)
    }

    /** Toggles [muscle] in/out of the multi-select secondary set; null clears the whole set. */
    fun toggleSecondary(muscle: MuscleGroup?) {
        if (muscle == null) {
            _state.value = _state.value.copy(secondaryMuscles = emptySet())
            return
        }
        val current = _state.value.secondaryMuscles
        _state.value = _state.value.copy(secondaryMuscles = if (muscle in current) current - muscle else current + muscle)
    }

    fun setType(type: ExerciseDisplayType) { _state.value = _state.value.copy(type = type) }

    /** Returns true if the exercise was created and the caller should navigate back to the picker. */
    suspend fun create(): Boolean {
        val current = _state.value
        val trimmed = current.name.trim()
        if (trimmed.isEmpty() || current.primaryMuscles.isEmpty()) return false
        val id = exerciseRepository.addCustom(
            Exercise(
                id = 0,
                name = trimmed,
                primaryMuscles = current.primaryMuscles.toList(),
                secondaryMuscles = current.secondaryMuscles.toList(),
                equipment = current.equipment,
                type = current.type.internalType,
                isCustom = true,
            ),
        )
        if (forPicker) pendingPickerSelection.set(id)
        _state.value = current.copy(name = "", primaryMuscles = emptySet(), secondaryMuscles = emptySet())
        return true
    }
}

fun AppContainer.newExerciseViewModel(forPicker: Boolean): NewExerciseViewModel =
    NewExerciseViewModel(forPicker, exerciseRepository, pendingPickerSelection)
