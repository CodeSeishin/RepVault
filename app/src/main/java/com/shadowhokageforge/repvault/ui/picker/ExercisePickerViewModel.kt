package com.shadowhokageforge.repvault.ui.picker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.di.PendingPickerSelection
import com.shadowhokageforge.repvault.domain.calc.PickerInitials
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.PickerTarget
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
import com.shadowhokageforge.repvault.session.RoutineDraftStore
import com.shadowhokageforge.repvault.session.WorkoutEditStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PickerRowData(val exercise: Exercise, val initials: String, val selected: Boolean)

data class ExercisePickerUiState(
    val search: String = "",
    val rows: List<PickerRowData> = emptyList(),
    val isReplaceMode: Boolean = false,
    val confirmLabel: String = "",
)

class ExercisePickerViewModel(
    private val target: PickerTarget,
    private val replaceIndex: Int,
    private val exerciseRepository: ExerciseRepository,
    private val preferencesRepository: PreferencesRepository,
    private val activeWorkoutStore: ActiveWorkoutStore,
    private val routineDraftStore: RoutineDraftStore,
    private val workoutEditStore: WorkoutEditStore,
    private val pendingPickerSelection: PendingPickerSelection,
) : ViewModel() {

    private val search = MutableStateFlow("")
    private val picked = MutableStateFlow<Set<Long>>(emptySet())

    val state: StateFlow<ExercisePickerUiState> = combine(
        exerciseRepository.observeAll(),
        search,
        picked,
    ) { exercises, query, pickedIds ->
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            exercises
        } else {
            exercises.filter {
                it.name.lowercase().contains(q) ||
                    it.primaryMuscles.any { m -> m.label.lowercase().contains(q) } ||
                    it.secondaryMuscles.any { m -> m.label.lowercase().contains(q) }
            }
        }
        val rows = filtered.map { ex -> PickerRowData(ex, PickerInitials.of(ex.name), ex.id in pickedIds) }
        val isReplace = replaceIndex >= 0
        val confirmLabel = when {
            isReplace -> "Replace Exercise"
            pickedIds.size > 1 -> "Add ${pickedIds.size} Exercises"
            else -> "Add ${pickedIds.size} Exercise"
        }
        ExercisePickerUiState(search = query, rows = rows, isReplaceMode = isReplace, confirmLabel = confirmLabel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExercisePickerUiState())

    init {
        // Reactive, not one-shot: this VM instance survives the NewExercise round-trip
        // (same NavBackStackEntry), so a pending selection can arrive after init() already ran.
        viewModelScope.launch {
            pendingPickerSelection.value.collect { pendingId ->
                if (pendingId != null) {
                    picked.value = picked.value + pendingId
                    pendingPickerSelection.consume()
                }
            }
        }
    }

    fun setSearch(value: String) {
        search.value = value
    }

    fun toggle(exerciseId: Long) {
        picked.value = if (exerciseId in picked.value) picked.value - exerciseId else picked.value + exerciseId
    }

    suspend fun confirm() {
        val ids = picked.value
        if (ids.isEmpty()) return
        val exercises = ids.mapNotNull { exerciseRepository.getById(it) }
        val defaultRest = preferencesRepository.prefs.first().defaultRestSeconds
        if (replaceIndex >= 0) {
            val first = exercises.firstOrNull() ?: return
            when (target) {
                PickerTarget.ROUTINE_DRAFT -> routineDraftStore.replaceAt(replaceIndex, first, defaultRest)
                PickerTarget.ACTIVE_WORKOUT -> activeWorkoutStore.replaceAt(replaceIndex, first, defaultRest)
                PickerTarget.WORKOUT_EDIT -> workoutEditStore.replaceAt(replaceIndex, first, defaultRest)
            }
        } else {
            when (target) {
                PickerTarget.ROUTINE_DRAFT -> routineDraftStore.addExercises(exercises, defaultRest)
                PickerTarget.ACTIVE_WORKOUT -> activeWorkoutStore.addExercises(exercises, defaultRest)
                PickerTarget.WORKOUT_EDIT -> workoutEditStore.addExercises(exercises, defaultRest)
            }
        }
    }
}

fun AppContainer.exercisePickerViewModel(target: PickerTarget, replaceIndex: Int): ExercisePickerViewModel =
    ExercisePickerViewModel(
        target = target,
        replaceIndex = replaceIndex,
        exerciseRepository = exerciseRepository,
        preferencesRepository = preferencesRepository,
        activeWorkoutStore = activeWorkoutStore,
        routineDraftStore = routineDraftStore,
        workoutEditStore = workoutEditStore,
        pendingPickerSelection = pendingPickerSelection,
    )
