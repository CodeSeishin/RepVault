package com.shadowhokageforge.repvault.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.IdGenerator
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.RoutineRepository
import com.shadowhokageforge.repvault.session.RoutineDraftStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

data class RoutineEditorUiState(
    val isNew: Boolean = true,
    val name: String = "",
    val unit: WeightUnit = WeightUnit.KG,
    val exercises: List<WorkoutExercise> = emptyList(),
    val hasItems: Boolean = false,
)

class RoutineEditorViewModel(
    private val routineDraftStore: RoutineDraftStore,
    private val routineRepository: RoutineRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val state: StateFlow<RoutineEditorUiState?> = combine(
        routineDraftStore.draft,
        preferencesRepository.prefs,
    ) { draft, prefs ->
        draft?.let {
            RoutineEditorUiState(
                isNew = it.id == null,
                name = it.name,
                unit = prefs.unit,
                exercises = it.exercises,
                hasItems = it.exercises.isNotEmpty(),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setName(name: String) = routineDraftStore.setName(name)
    fun removeExercise(index: Int) = routineDraftStore.removeAt(index)
    fun moveUp(index: Int) = routineDraftStore.moveUp(index)
    fun moveDown(index: Int) = routineDraftStore.moveDown(index)
    fun addSet(index: Int) = routineDraftStore.addSet(index)
    fun removeSet(index: Int, setIndex: Int) = routineDraftStore.removeSet(index, setIndex)
    fun updateField(index: Int, setIndex: Int, a: String? = null, b: String? = null, rpe: String? = null) =
        routineDraftStore.updateField(index, setIndex, a, b, rpe)
    fun cycleStatus(index: Int, setIndex: Int) = routineDraftStore.cycleStatus(index, setIndex)
    fun cycleRest(index: Int) = routineDraftStore.cycleRest(index)
    fun toggleRepRange(index: Int) = routineDraftStore.toggleRepRange(index)
    fun setSetRepRangeMin(index: Int, setIndex: Int, value: String) = routineDraftStore.setSetRepRangeMin(index, setIndex, value)
    fun setSetRepRangeMax(index: Int, setIndex: Int, value: String) = routineDraftStore.setSetRepRangeMax(index, setIndex, value)
    fun setNote(index: Int, note: String) = routineDraftStore.setNote(index, note)

    fun cancel() = routineDraftStore.clear()

    suspend fun save() {
        val draft = routineDraftStore.draft.first() ?: return
        val name = draft.name.trim().ifBlank { "New Routine" }
        val id = draft.id ?: IdGenerator.newRoutineId()
        val items = draft.exercises.map { ex ->
            RoutineExerciseConfig(
                exerciseId = ex.exerciseId,
                restSeconds = ex.restSeconds,
                note = ex.note,
                repRangeEnabled = ex.repRangeEnabled,
                repRangeMins = ex.sets.map { it.repRangeMin },
                repRangeMaxs = ex.sets.map { it.repRangeMax },
            )
        }
        routineRepository.upsert(WorkoutRoutine(id = id, name = name, items = items))
        routineDraftStore.clear()
    }
}

fun AppContainer.routineEditorViewModel(): RoutineEditorViewModel =
    RoutineEditorViewModel(routineDraftStore, routineRepository, preferencesRepository)
