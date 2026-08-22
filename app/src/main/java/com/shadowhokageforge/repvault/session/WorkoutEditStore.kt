package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.REST_TIMER_OPTIONS
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.model.isFilled
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Cross-screen draft for editing an already-completed workout's exercises/sets
 * ("Edit Workout Session"). Same mutation shape as [ActiveWorkoutStore] minus the timer -
 * must survive the Exercise Picker round-trip the same way.
 */
class WorkoutEditStore {
    private val _draft = MutableStateFlow<CompletedWorkout?>(null)
    val draft: StateFlow<CompletedWorkout?> = _draft.asStateFlow()

    fun start(workout: CompletedWorkout) {
        if (_draft.value?.id != workout.id) _draft.value = workout
    }

    fun clear() {
        _draft.value = null
    }

    fun addExercises(exercises: List<Exercise>, defaultRestSeconds: Int) =
        mutate { it + exercises.map { ex -> mkWorkoutExercise(ex, defaultRestSeconds) } }

    fun replaceAt(index: Int, exercise: Exercise, defaultRestSeconds: Int) = mutate { list ->
        list.mapIndexed { i, e -> if (i == index) mkWorkoutExercise(exercise, defaultRestSeconds) else e }
    }

    fun removeAt(index: Int) = mutate { list -> list.filterIndexed { i, _ -> i != index } }

    fun moveUp(index: Int) = mutate { swap(it, index, index - 1) }
    fun moveDown(index: Int) = mutate { swap(it, index, index + 1) }

    fun addSet(index: Int) = mutateExercise(index) { it.copy(sets = it.sets + WorkoutSet()) }
    fun removeSet(index: Int, setIndex: Int) = mutateExercise(index) { ex ->
        ex.copy(sets = ex.sets.filterIndexed { i, _ -> i != setIndex })
    }

    fun updateField(index: Int, setIndex: Int, valueA: String? = null, valueB: String? = null, rpe: String? = null) =
        mutateSet(index, setIndex) { it.copy(valueA = valueA ?: it.valueA, valueB = valueB ?: it.valueB, rpe = rpe ?: it.rpe) }

    fun cycleStatus(index: Int, setIndex: Int) = mutateSet(index, setIndex) { it.copy(status = it.status.next()) }

    /** Refuses to mark an empty set complete - unmarking is always allowed. */
    fun toggleDone(index: Int, setIndex: Int) {
        val exercise = _draft.value?.exercises?.getOrNull(index) ?: return
        val set = exercise.sets.getOrNull(setIndex) ?: return
        if (!set.completed && !set.isFilled(exercise.type)) return
        mutateSet(index, setIndex) { it.copy(completed = !it.completed) }
    }

    fun cycleRest(index: Int) = mutateExercise(index) { ex ->
        val i = REST_TIMER_OPTIONS.indexOf(ex.restSeconds)
        ex.copy(restSeconds = REST_TIMER_OPTIONS[(i + 1).mod(REST_TIMER_OPTIONS.size)])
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
