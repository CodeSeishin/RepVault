package com.shadowhokageforge.repvault.session

import com.shadowhokageforge.repvault.core.IdGenerator
import com.shadowhokageforge.repvault.core.time.TimeSource
import com.shadowhokageforge.repvault.domain.calc.PersonalRecordDetector
import com.shadowhokageforge.repvault.domain.calc.TimeOfDayLabel
import com.shadowhokageforge.repvault.domain.model.CompletedWorkout
import com.shadowhokageforge.repvault.domain.model.Exercise
import com.shadowhokageforge.repvault.domain.model.REST_TIMER_OPTIONS
import com.shadowhokageforge.repvault.domain.model.WorkoutExercise
import com.shadowhokageforge.repvault.domain.model.WorkoutSet
import com.shadowhokageforge.repvault.domain.model.isFilled
import com.shadowhokageforge.repvault.domain.repository.ActiveSessionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneId

@Serializable
data class ActiveWorkoutSnapshot(
    val sessionId: String,
    val title: String,
    val startedAtEpochMillis: Long,
    val exercises: List<WorkoutExercise> = emptyList(),
    /** Non-null while the elapsed clock is paused - epoch millis of the pause (issue #3). */
    val pausedAtEpochMillis: Long? = null,
    /** Total time spent paused across all past pause/resume cycles, folded out of elapsed time. */
    val accumulatedPausedMillis: Long = 0,
)

/**
 * Cross-screen live session (navigation.md §8). Elapsed time is derived from
 * [ActiveWorkoutSnapshot.startedAtEpochMillis] each tick, never accumulated (contract §6), so it
 * neither drifts nor resets on process recreation. Every mutation is persisted as a debounced
 * JSON snapshot so an interrupted session survives process death (navigation.md §13).
 */
class ActiveWorkoutStore(
    private val activeSessionRepository: ActiveSessionRepository,
    private val timeSource: TimeSource,
    private val scope: CoroutineScope,
    private val restTimerStore: RestTimerStore? = null,
) {
    private val _session = MutableStateFlow<ActiveWorkoutSnapshot?>(null)
    val session: StateFlow<ActiveWorkoutSnapshot?> = _session.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    /** True once the persisted-session restore below has landed - callers must await this before
     * treating [session] as authoritative, or a fast tap right after cold start can race past a
     * "session already active" guard and clobber a not-yet-restored session (issue #8). */
    private val _isRestored = MutableStateFlow(false)
    val isRestored: StateFlow<Boolean> = _isRestored.asStateFlow()

    init {
        scope.launch {
            val json = activeSessionRepository.load()
            if (json != null) {
                runCatching { Json.decodeFromString<ActiveWorkoutSnapshot>(json) }
                    .getOrNull()
                    ?.let { _session.value = it }
            }
            _isRestored.value = true
            tick()
        }
        scope.launch {
            while (true) {
                delay(1000)
                tick()
            }
        }
    }

    private fun tick() {
        val session = _session.value ?: return
        val effectiveNow = session.pausedAtEpochMillis ?: timeSource.nowEpochMillis()
        val rawElapsedMillis = (effectiveNow - session.startedAtEpochMillis) - session.accumulatedPausedMillis
        _elapsedSeconds.value = (rawElapsedMillis / 1000).coerceAtLeast(0)
    }

    fun startEmpty() {
        val hour = Instant.ofEpochMilli(timeSource.nowEpochMillis()).atZone(ZoneId.systemDefault()).hour
        start(title = TimeOfDayLabel.of(hour), exercises = emptyList())
    }

    /** [exercises] are pre-built (via [mkWorkoutExercise]) so the routine's saved rest/note/rep-range
     * template travels into the session (plan §8 rep-range redesign). */
    fun startRoutine(title: String, exercises: List<WorkoutExercise>) = start(title, exercises)

    private fun start(title: String, exercises: List<WorkoutExercise>) {
        _session.value = ActiveWorkoutSnapshot(
            sessionId = IdGenerator.newWorkoutId(),
            title = title,
            startedAtEpochMillis = timeSource.nowEpochMillis(),
            exercises = exercises,
        )
        _elapsedSeconds.value = 0
        persist()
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

    /** Refuses to mark an empty set complete - unmarking is always allowed. Completing a set
     * auto-starts the rest timer for that exercise's configured duration (plan §3); un-completing
     * does not start one. */
    fun toggleDone(index: Int, setIndex: Int) {
        val exercise = _session.value?.exercises?.getOrNull(index) ?: return
        val set = exercise.sets.getOrNull(setIndex) ?: return
        if (!set.completed && !set.isFilled(exercise.type)) return
        val willComplete = !set.completed
        mutateSet(index, setIndex) { it.copy(completed = !it.completed) }
        if (willComplete && exercise.restSeconds > 0) {
            restTimerStore?.start(exercise.restSeconds)
        }
    }

    /** No-ops if already paused. */
    fun pause() {
        val current = _session.value ?: return
        if (current.pausedAtEpochMillis != null) return
        _session.value = current.copy(pausedAtEpochMillis = timeSource.nowEpochMillis())
        persist()
        tick()
    }

    /** No-ops if not paused. */
    fun resume() {
        val current = _session.value ?: return
        val pausedAt = current.pausedAtEpochMillis ?: return
        val pausedDuration = timeSource.nowEpochMillis() - pausedAt
        _session.value = current.copy(
            pausedAtEpochMillis = null,
            accumulatedPausedMillis = current.accumulatedPausedMillis + pausedDuration,
        )
        persist()
        tick()
    }

    /** Manually overrides elapsed time (edit-timer dialog, issue #3). Recomputes
     * [ActiveWorkoutSnapshot.startedAtEpochMillis] so elapsed keeps being derived, not
     * accumulated, afterward; only meaningful while paused - the session stays paused either way. */
    fun setElapsedSeconds(newElapsedSeconds: Long) {
        val current = _session.value ?: return
        val anchorNow = current.pausedAtEpochMillis ?: timeSource.nowEpochMillis()
        _session.value = current.copy(
            startedAtEpochMillis = anchorNow - newElapsedSeconds * 1000,
            accumulatedPausedMillis = 0,
            pausedAtEpochMillis = anchorNow,
        )
        persist()
        tick()
    }

    fun cycleRest(index: Int) = mutateExercise(index) { ex ->
        val i = REST_TIMER_OPTIONS.indexOf(ex.restSeconds)
        ex.copy(restSeconds = REST_TIMER_OPTIONS[(i + 1).mod(REST_TIMER_OPTIONS.size)])
    }

    fun setNote(index: Int, note: String) = mutateExercise(index) { it.copy(note = note) }

    /** [PRODUCT OVERRIDE] Discard returns to Workout, not History - plan §1 override #2. */
    fun finish(priorMaxWeightKgByExerciseId: Map<Long, Double>, title: String, description: String): CompletedWorkout? {
        val snapshot = _session.value ?: return null
        val flagged = PersonalRecordDetector.flagPersonalRecords(snapshot.exercises, priorMaxWeightKgByExerciseId)
        val completed = CompletedWorkout(
            id = snapshot.sessionId,
            title = title.trim().ifBlank { snapshot.title },
            startedAtEpochMillis = snapshot.startedAtEpochMillis,
            durationSeconds = _elapsedSeconds.value,
            exercises = flagged,
            description = description.trim(),
        )
        clear()
        return completed
    }

    /** Drops unchecked sets across every exercise, then any exercise left with none (issue #7). */
    fun clearIncompleteSets() = mutate { list ->
        list.map { ex -> ex.copy(sets = ex.sets.filter { it.completed }) }.filter { it.sets.isNotEmpty() }
    }

    fun discard() = clear()

    private fun clear() {
        _session.value = null
        _elapsedSeconds.value = 0
        scope.launch { activeSessionRepository.clear() }
    }

    private fun mutate(transform: (List<WorkoutExercise>) -> List<WorkoutExercise>) {
        val current = _session.value ?: return
        _session.value = current.copy(exercises = transform(current.exercises))
        persist()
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

    private fun persist() {
        val snapshot = _session.value ?: return
        scope.launch { activeSessionRepository.save(Json.encodeToString(snapshot)) }
    }
}
