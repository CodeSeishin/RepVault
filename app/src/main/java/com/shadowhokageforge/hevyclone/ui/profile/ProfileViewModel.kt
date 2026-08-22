package com.shadowhokageforge.hevyclone.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.hevyclone.di.AppContainer
import com.shadowhokageforge.hevyclone.domain.calc.ChartDataGenerator
import com.shadowhokageforge.hevyclone.domain.model.ChartData
import com.shadowhokageforge.hevyclone.domain.model.ChartMetric
import com.shadowhokageforge.hevyclone.domain.model.ChartRange
import com.shadowhokageforge.hevyclone.domain.model.SyncState
import com.shadowhokageforge.hevyclone.domain.repository.PreferencesRepository
import com.shadowhokageforge.hevyclone.domain.repository.SyncRepository
import com.shadowhokageforge.hevyclone.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val workoutCount: Int = 0,
    val totalHours: Int = 0,
    val personalRecords: Int = 0,
    val metric: ChartMetric = ChartMetric.VOLUME,
    val range: ChartRange = ChartRange.THREE_MONTHS,
    val chartData: ChartData = ChartData("", "", emptyList()),
    val syncState: SyncState = SyncState.Pending(),
)

class ProfileViewModel(
    private val syncRepository: SyncRepository,
    workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val metric = MutableStateFlow(ChartMetric.VOLUME)
    private val range = MutableStateFlow(ChartRange.THREE_MONTHS)

    val state: StateFlow<ProfileUiState> = combine(
        workoutRepository.observeHistory(),
        preferencesRepository.prefs,
        metric,
        range,
        syncRepository.state,
    ) { history, prefs, m, r, sync ->
        ProfileUiState(
            workoutCount = history.size,
            totalHours = Math.round(history.sumOf { it.durationSeconds } / 3600.0).toInt(),
            personalRecords = history.sumOf { w -> w.exercises.sumOf { ex -> ex.sets.count { it.personalRecord } } },
            metric = m,
            range = r,
            chartData = ChartDataGenerator.generateFromHistory(history, m, r, prefs.unit),
            syncState = sync,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun setMetric(value: ChartMetric) { metric.value = value }
    fun setRange(value: ChartRange) { range.value = value }
    fun sync() { viewModelScope.launch { syncRepository.sync() } }
}

fun AppContainer.profileViewModel(): ProfileViewModel =
    ProfileViewModel(syncRepository, workoutRepository, preferencesRepository)
