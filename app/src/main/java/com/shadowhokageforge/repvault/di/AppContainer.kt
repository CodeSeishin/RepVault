package com.shadowhokageforge.repvault.di

import android.content.Context
import com.shadowhokageforge.repvault.core.time.SystemTimeSource
import com.shadowhokageforge.repvault.data.local.RepVaultDatabase
import com.shadowhokageforge.repvault.data.prefs.DataStorePreferencesRepository
import com.shadowhokageforge.repvault.data.repo.MockSyncRepository
import com.shadowhokageforge.repvault.data.repo.RoomActiveSessionRepository
import com.shadowhokageforge.repvault.data.repo.RoomExerciseRepository
import com.shadowhokageforge.repvault.data.repo.RoomProfileRepository
import com.shadowhokageforge.repvault.data.repo.RoomRoutineRepository
import com.shadowhokageforge.repvault.data.repo.RoomWorkoutRepository
import com.shadowhokageforge.repvault.domain.repository.ExerciseRepository
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import com.shadowhokageforge.repvault.domain.repository.RoutineRepository
import com.shadowhokageforge.repvault.domain.repository.SyncRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import com.shadowhokageforge.repvault.service.RestTimerService
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
import com.shadowhokageforge.repvault.session.RestTimerPhase
import com.shadowhokageforge.repvault.session.RestTimerStore
import com.shadowhokageforge.repvault.session.RoutineDraftStore
import com.shadowhokageforge.repvault.session.WorkoutEditStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One-shot handoff for "New Exercise created -> pre-select it back in the Picker". */
class PendingPickerSelection {
    private val _value = MutableStateFlow<Long?>(null)
    val value: StateFlow<Long?> = _value.asStateFlow()
    fun set(exerciseId: Long) { _value.value = exerciseId }
    fun consume(): Long? {
        val v = _value.value
        _value.value = null
        return v
    }
}

/**
 * Manual dependency container - no Hilt/KSP-for-DI (plan §1). Owned by the Application and
 * reached from composables via LocalAppContainer.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob())

    private val database = RepVaultDatabase.get(context)

    val exerciseRepository: ExerciseRepository = RoomExerciseRepository(database.exerciseDao())
    val routineRepository: RoutineRepository = RoomRoutineRepository(database.routineDao())
    val workoutRepository: WorkoutRepository = RoomWorkoutRepository(database.workoutDao())
    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(context)
    val syncRepository: SyncRepository = MockSyncRepository(workoutRepository)
    val profileRepository: ProfileRepository = RoomProfileRepository(database.profileDao(), database.weightDao())

    private val activeSessionRepository = RoomActiveSessionRepository(database.activeSessionDao())

    val restTimerStore = RestTimerStore(scope = appScope)

    val activeWorkoutStore = ActiveWorkoutStore(
        activeSessionRepository = activeSessionRepository,
        timeSource = SystemTimeSource,
        scope = appScope,
        restTimerStore = restTimerStore,
    )
    val routineDraftStore = RoutineDraftStore()
    val workoutEditStore = WorkoutEditStore()

    init {
        // Starts the foreground service exactly once per Idle/Expired -> Running transition
        // (issue #3 - the rest timer must keep counting/notifying with the app backgrounded).
        appScope.launch {
            var wasRunning = false
            restTimerStore.phase.collect { phase ->
                val isRunning = phase is RestTimerPhase.Running
                if (isRunning && !wasRunning) {
                    androidx.core.content.ContextCompat.startForegroundService(
                        appContext,
                        android.content.Intent(appContext, RestTimerService::class.java),
                    )
                }
                wasRunning = isRunning
            }
        }
    }

    val pendingPickerSelection = PendingPickerSelection()
}
