package com.shadowhokageforge.repvault.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.PickerInitials
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseLibraryRowData(val exercise: Exercise, val initials: String)
data class ExerciseLibraryUiState(val search: String = "", val rows: List<ExerciseLibraryRowData> = emptyList())

/**
 * Browsable/searchable exercise list (issue #1) - distinct from [com.shadowhokageforge.repvault.ui.picker.ExercisePickerViewModel]
 * in that it's sorted ascending by name (not id order) and offers deleting custom exercises.
 */
class ExerciseLibraryViewModel(
    private val exerciseRepository: ExerciseRepository,
) : ViewModel() {

    private val search = MutableStateFlow("")

    val state: StateFlow<ExerciseLibraryUiState> = combine(
        exerciseRepository.observeAll(),
        search,
    ) { exercises, query ->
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
        val sorted = filtered.sortedBy { it.name.lowercase() }
        ExerciseLibraryUiState(search = query, rows = sorted.map { ExerciseLibraryRowData(it, PickerInitials.of(it.name)) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseLibraryUiState())

    fun setSearch(value: String) {
        search.value = value
    }

    /** No-ops for a seeded exercise - the DAO's SQL predicate guards it, this call site doesn't need to. */
    fun deleteCustom(id: Long) {
        viewModelScope.launch { exerciseRepository.deleteCustom(id) }
    }
}

fun AppContainer.exerciseLibraryViewModel(): ExerciseLibraryViewModel = ExerciseLibraryViewModel(exerciseRepository)
