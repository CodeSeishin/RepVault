package com.shadowhokageforge.hevyclone.ui.newexercise

import androidx.lifecycle.ViewModel
import com.shadowhokageforge.hevyclone.di.AppContainer
import com.shadowhokageforge.hevyclone.di.PendingPickerSelection
import com.shadowhokageforge.hevyclone.domain.model.Equipment
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.ExerciseDisplayType
import com.shadowhokageforge.hevyclone.domain.model.MuscleGroup
import com.shadowhokageforge.hevyclone.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NewExerciseUiState(
    val name: String = "",
    val equipment: Equipment = Equipment.NONE,
    val primary: MuscleGroup = MuscleGroup.CHEST,
    val secondary: MuscleGroup? = null,
    val type: ExerciseDisplayType = ExerciseDisplayType.WEIGHTS_REPS,
) {
    val createEnabled: Boolean get() = name.trim().isNotEmpty()
}

class NewExerciseViewModel(
    private val exerciseRepository: ExerciseRepository,
    private val pendingPickerSelection: PendingPickerSelection,
) : ViewModel() {

    private val _state = MutableStateFlow(NewExerciseUiState())
    val state: StateFlow<NewExerciseUiState> = _state.asStateFlow()

    fun setName(name: String) { _state.value = _state.value.copy(name = name) }
    fun setEquipment(equipment: Equipment) { _state.value = _state.value.copy(equipment = equipment) }
    fun setPrimary(muscle: MuscleGroup) { _state.value = _state.value.copy(primary = muscle) }
    fun setSecondary(muscle: MuscleGroup?) { _state.value = _state.value.copy(secondary = muscle) }
    fun setType(type: ExerciseDisplayType) { _state.value = _state.value.copy(type = type) }

    /** Returns true if the exercise was created and the caller should navigate back to the picker. */
    suspend fun create(): Boolean {
        val current = _state.value
        val trimmed = current.name.trim()
        if (trimmed.isEmpty()) return false
        val id = exerciseRepository.addCustom(
            Exercise(
                id = 0,
                name = trimmed,
                muscle = current.primary,
                secondaryMuscle = current.secondary,
                equipment = current.equipment,
                type = current.type.internalType,
                isCustom = true,
            ),
        )
        pendingPickerSelection.set(id)
        _state.value = current.copy(name = "")
        return true
    }
}

fun AppContainer.newExerciseViewModel(): NewExerciseViewModel =
    NewExerciseViewModel(exerciseRepository, pendingPickerSelection)
