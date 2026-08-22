package com.shadowhokageforge.hevyclone.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.hevyclone.di.AppContainer
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.hevyclone.domain.model.WorkoutRoutine
import com.shadowhokageforge.hevyclone.domain.repository.ExerciseRepository
import com.shadowhokageforge.hevyclone.domain.repository.PreferencesRepository
import com.shadowhokageforge.hevyclone.domain.repository.RoutineRepository
import com.shadowhokageforge.hevyclone.session.ActiveWorkoutStore
import com.shadowhokageforge.hevyclone.session.RoutineDraftStore
import com.shadowhokageforge.hevyclone.session.mkWorkoutExercise
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RoutineCardData(val id: String, val name: String, val exerciseSummary: String)
data class WorkoutUiState(val routines: List<RoutineCardData> = emptyList())

private data class ResolvedRoutine(val routine: WorkoutRoutine, val resolved: List<Pair<Exercise, RoutineExerciseConfig>>)

class WorkoutViewModel(
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val routineDraftStore: RoutineDraftStore,
    private val routineRepository: RoutineRepository,
    exerciseRepository: ExerciseRepository,
) : ViewModel() {

    private val resolvedRoutines: StateFlow<List<ResolvedRoutine>> = combine(
        routineRepository.observeAll(),
        exerciseRepository.observeAll(),
    ) { routines, allExercises ->
        val byId = allExercises.associateBy { it.id }
        routines.map { r ->
            val resolved = r.items.mapNotNull { item -> byId[item.exerciseId]?.let { it to item } }
            ResolvedRoutine(r, resolved)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val state: StateFlow<WorkoutUiState> = resolvedRoutines.map { list ->
        WorkoutUiState(
            routines = list.map {
                RoutineCardData(it.routine.id, it.routine.name, it.resolved.joinToString(" · ") { (e, _) -> e.name })
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutUiState())

    fun startEmpty() {
        activeWorkoutStore.startEmpty()
    }

    fun startRoutine(routineId: String) {
        val resolved = resolvedRoutines.value.firstOrNull { it.routine.id == routineId } ?: return
        val exercises = resolved.resolved.map { (exercise, config) -> mkWorkoutExercise(exercise, config) }
        activeWorkoutStore.startRoutine(resolved.routine.name, exercises)
    }

    fun newRoutine() {
        routineDraftStore.startNew()
    }

    fun editRoutine(routineId: String) {
        val resolved = resolvedRoutines.value.firstOrNull { it.routine.id == routineId } ?: return
        routineDraftStore.startEdit(resolved.routine, resolved.resolved)
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch { routineRepository.delete(routineId) }
    }
}

fun AppContainer.workoutViewModel(): WorkoutViewModel = WorkoutViewModel(
    activeWorkoutStore = activeWorkoutStore,
    routineDraftStore = routineDraftStore,
    routineRepository = routineRepository,
    exerciseRepository = exerciseRepository,
)
