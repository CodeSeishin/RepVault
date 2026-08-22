package com.shadowhokageforge.repvault.ui.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.session.ActiveWorkoutStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ActiveSessionBannerUiState(
    val visible: Boolean = false,
    val title: String = "",
    val timerLabel: String = "0:00",
)

/**
 * Backs the floating "resume active workout" banner shown on the root tabs (issue #4). Leaving
 * Active Workout via system/back navigation no longer discards the session - it just becomes
 * unreachable without this banner, which is what previously made it look discarded.
 */
class ActiveSessionBannerViewModel(
    private val activeWorkoutStore: ActiveWorkoutStore,
) : ViewModel() {

    val state: StateFlow<ActiveSessionBannerUiState> = combine(
        activeWorkoutStore.session,
        activeWorkoutStore.elapsedSeconds,
    ) { session, elapsed ->
        if (session == null) {
            ActiveSessionBannerUiState(visible = false)
        } else {
            ActiveSessionBannerUiState(visible = true, title = session.title, timerLabel = Formatters.timerLabel(elapsed))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ActiveSessionBannerUiState())

    fun discard() = activeWorkoutStore.discard()
}

fun AppContainer.activeSessionBannerViewModel(): ActiveSessionBannerViewModel =
    ActiveSessionBannerViewModel(activeWorkoutStore)
