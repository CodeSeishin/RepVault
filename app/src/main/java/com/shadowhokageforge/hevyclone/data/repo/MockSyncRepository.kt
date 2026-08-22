package com.shadowhokageforge.hevyclone.data.repo

import com.shadowhokageforge.hevyclone.domain.model.SyncState
import com.shadowhokageforge.hevyclone.domain.repository.SyncRepository
import com.shadowhokageforge.hevyclone.domain.repository.WorkoutRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * [PROTOTYPE LIMITATION] The prototype's sync is entirely simulated (contract §12) - no
 * backend exists. This mock reproduces its ~1.8s Pending -> Syncing -> SyncedJustNow cycle.
 */
class MockSyncRepository(
    private val workoutRepository: WorkoutRepository,
) : SyncRepository {
    private val _state = MutableStateFlow<SyncState>(SyncState.Pending())
    override val state: StateFlow<SyncState> = _state.asStateFlow()

    private val guard = Mutex()

    override suspend fun sync() {
        if (_state.value is SyncState.Syncing) return
        guard.withLock {
            if (_state.value is SyncState.Syncing) return
            val sessionsCount = workoutRepository.observeHistory().first().size
            _state.value = SyncState.Syncing(sessionsCount)
            delay(1800)
            _state.value = SyncState.SyncedJustNow
        }
    }
}
