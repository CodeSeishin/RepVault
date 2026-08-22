package com.shadowhokageforge.hevyclone.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.hevyclone.di.AppContainer
import com.shadowhokageforge.hevyclone.domain.model.Exercise
import com.shadowhokageforge.hevyclone.domain.model.WorkoutRoutine
import com.shadowhokageforge.hevyclone.domain.repository.ExerciseRepository
import com.shadowhokageforge.hevyclone.domain.repository.PreferencesRepository
import com.shadowhokageforge.hevyclone.domain.repository.RoutineRepository
import com.shadowhokageforge.hevyclone.session.ActiveWorkoutStore
import com.shadowhokageforge.hevyclone.session.RoutineDraftStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RoutineCardData(val id: String, val name: String, val exerciseSummary: String)
data class WorkoutUiState(val routines: List<RoutineCardData> = emptyList())

private data class ResolvedRoutine(val routine: WorkoutRoutine, val exercises: List<Exercise>)

class WorkoutViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val routineDraftStore: RoutineDraftStore,
    routineRepository: RoutineRepository,
    exerciseRepository: ExerciseRepository,
) : ViewModel() {

    private val resolvedRoutines: StateFlow<List<ResolvedRoutine>> = combine(
        routineRepository.observeAll(),
        exerciseRepository.observeAll(),
    ) { routines, allExercises ->
        val byId = allExercises.associateBy { it.id }
        routines.map { r -> ResolvedRoutine(r, r.exerciseIds.mapNotNull { byId[it] }) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val state: StateFlow<WorkoutUiState> = resolvedRoutines.map { list ->
        WorkoutUiState(
            routines = list.map {
                RoutineCardData(it.routine.id, it.routine.name, it.exercises.joinToString(" · ") { e -> e.name })
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutUiState())

    fun startEmpty() {
        activeWorkoutStore.startEmpty()
    }

    suspend fun startRoutine(routineId: String) {
        val resolved = resolvedRoutines.value.firstOrNull { it.routine.id == routineId } ?: return
        val restSeconds = preferencesRepository.prefs.first().defaultRestSeconds
        activeWorkoutStore.startRoutine(resolved.routine, resolved.exercises, restSeconds)
    }

    fun newRoutine() {
        routineDraftStore.startNew()
    }

    fun editRoutine(routineId: String) {
        val resolved = resolvedRoutines.value.firstOrNull { it.routine.id == routineId } ?: return
        routineDraftStore.startEdit(resolved.routine, resolved.exercises)
    }
}

fun AppContainer.workoutViewModel(): WorkoutViewModel = WorkoutViewModel(
    preferencesRepository = preferencesRepository,
    activeWorkoutStore = activeWorkoutStore,
    routineDraftStore = routineDraftStore,
    routineRepository = routineRepository,
    exerciseRepository = exerciseRepository,
)
