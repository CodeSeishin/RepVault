package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.REST_TIMER_OPTIONS
import com.shadowhokageforge.repvault.domain.model.RoutineExerciseConfig
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutRoutine
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RoutineDraft(
    val id: String?,
    val name: String,
    val exercises: List<WorkoutExercise>,
)

/**
 * Cross-screen routine draft - must survive the Exercise Picker round-trip (navigation.md §5),
 * which is why it cannot live in the Routine Editor's own ViewModel.
 */
class RoutineDraftStore {
    private val _draft = MutableStateFlow<RoutineDraft?>(null)
    val draft: StateFlow<RoutineDraft?> = _draft.asStateFlow()

    fun startNew() {
        _draft.value = RoutineDraft(id = null, name = "", exercises = emptyList())
    }

    fun startEdit(routine: WorkoutRoutine, resolved: List<Pair<Exercise, RoutineExerciseConfig>>) {
        _draft.value = RoutineDraft(
            id = routine.id,
            name = routine.name,
            exercises = resolved.map { (exercise, config) -> mkWorkoutExercise(exercise, config) },
        )
    }

    fun setName(name: String) {
        _draft.value = _draft.value?.copy(name = name)
    }

    fun addExercises(exercises: List<Exercise>, defaultRestSeconds: Int) =
        mutate { it + exercises.map { ex -> mkWorkoutExercise(ex, defaultRestSeconds) } }

    fun replaceAt(index: Int, exercise: Exercise, defaultRestSeconds: Int) = mutate { list ->
        list.mapIndexed { i, e -> if (i == index) mkWorkoutExercise(exercise, defaultRestSeconds) else e }
    }

    fun removeAt(index: Int) = mutate { list -> list.filterIndexed { i, _ -> i != index } }

    fun moveUp(index: Int) = mutate { swap(it, index, index - 1) }
    fun moveDown(index: Int) = mutate { swap(it, index, index + 1) }

    /** New sets inherit the exercise's rep range from set 1 so the row isn't blank (issue #1). */
    fun addSet(index: Int) = mutateExercise(index) { ex ->
        val template = if (ex.repRangeEnabled) ex.sets.firstOrNull() else null
        val newSet = WorkoutSet(repRangeMin = template?.repRangeMin ?: "", repRangeMax = template?.repRangeMax ?: "")
        ex.copy(sets = ex.sets + newSet)
    }
    fun removeSet(index: Int, setIndex: Int) = mutateExercise(index) { ex ->
        ex.copy(sets = ex.sets.filterIndexed { i, _ -> i != setIndex })
    }

    fun updateField(index: Int, setIndex: Int, valueA: String? = null, valueB: String? = null, rpe: String? = null) =
        mutateSet(index, setIndex) { it.copy(valueA = valueA ?: it.valueA, valueB = valueB ?: it.valueB, rpe = rpe ?: it.rpe) }

    fun cycleStatus(index: Int, setIndex: Int) = mutateSet(index, setIndex) { it.copy(status = it.status.next()) }

    fun cycleRest(index: Int) = mutateExercise(index) { ex ->
        val i = REST_TIMER_OPTIONS.indexOf(ex.restSeconds)
        ex.copy(restSeconds = REST_TIMER_OPTIONS[(i + 1).mod(REST_TIMER_OPTIONS.size)])
    }

    /** Rep-range toggle exists only in the Routine Editor in the prototype (plan §13.3). Turning
     * it on pre-populates every set with set 1's current range so the list isn't blank (issue #1). */
    fun toggleRepRange(index: Int) = mutateExercise(index) { ex ->
        val turningOn = !ex.repRangeEnabled
        val first = ex.sets.firstOrNull()
        val sets = if (turningOn && first != null) {
            ex.sets.map { it.copy(repRangeMin = first.repRangeMin, repRangeMax = first.repRangeMax) }
        } else {
            ex.sets
        }
        ex.copy(repRangeEnabled = turningOn, sets = sets)
    }

    fun setSetRepRangeMin(index: Int, setIndex: Int, value: String) = mutateSet(index, setIndex) { it.copy(repRangeMin = value) }
    fun setSetRepRangeMax(index: Int, setIndex: Int, value: String) = mutateSet(index, setIndex) { it.copy(repRangeMax = value) }

    fun setNote(index: Int, note: String) = mutateExercise(index) { it.copy(note = note) }

    fun clear() {
        _draft.value = null
    }

    private fun mutate(transform: (List<WorkoutExercise>) -> List<WorkoutExercise>) {
        val current = _draft.value ?: return
        _draft.value = current.copy(exercises = transform(current.exercises))
    }

    private fun mutateExercise(index: Int, transform: (WorkoutExercise) -> WorkoutExercise) =
        mutate { list -> list.mapIndexed { i, e -> if (i == index) transform(e) else e } }

    private fun mutateSet(index: Int, setIndex: Int, transform: (WorkoutSet) -> WorkoutSet) =
        mutateExercise(index) { ex -> ex.copy(sets = ex.sets.mapIndexed { i, s -> if (i == setIndex) transform(s) else s }) }

    private fun swap(list: List<WorkoutExercise>, a: Int, b: Int): List<WorkoutExercise> {
        if (a !in list.indices || b !in list.indices) return list
        return list.toMutableList().apply {
            val tmp = this[a]
            this[a] = this[b]
            this[b] = tmp
        }
    }
}
