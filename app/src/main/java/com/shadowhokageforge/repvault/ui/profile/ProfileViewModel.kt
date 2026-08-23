package com.shadowhokageforge.repvault.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.calc.ChartDataGenerator
import com.shadowhokageforge.repvault.domain.calc.PickerInitials
import com.shadowhokageforge.repvault.domain.model.ChartData
import com.shadowhokageforge.repvault.domain.model.ChartMetric
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.domain.model.SyncState
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import com.shadowhokageforge.repvault.domain.repository.SyncRepository
import com.shadowhokageforge.repvault.domain.repository.WorkoutRepository
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val name: String = "",
    val initials: String = "",
    val sinceLabel: String = "",
    val currentWeightLabel: String = "—",
    val weightDeltaLabel: String? = null,
    val workoutCount: Int = 0,
    val totalHours: Int = 0,
    val personalRecords: Int = 0,
    val metric: ChartMetric = ChartMetric.VOLUME,
    val range: ChartRange = ChartRange.THREE_MONTHS,
    val chartData: ChartData = ChartData("", "", emptyList()),
    val syncState: SyncState = SyncState.Pending(),
)

private val sinceFormatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)

class ProfileViewModel(
    private val syncRepository: SyncRepository,
    workoutRepository: WorkoutRepository,
    preferencesRepository: PreferencesRepository,
    profileRepository: ProfileRepository,
) : ViewModel() {

    private val metric = MutableStateFlow(ChartMetric.VOLUME)
    private val range = MutableStateFlow(ChartRange.THREE_MONTHS)

    val state: StateFlow<ProfileUiState> = combine(
        workoutRepository.observeHistory(),
        preferencesRepository.prefs,
        metric,
        range,
        syncRepository.state,
        profileRepository.observe(),
        profileRepository.observeWeightEntries(),
    ) { flows ->
        @Suppress("UNCHECKED_CAST")
        val history = flows[0] as List<com.shadowhokageforge.repvault.domain.model.CompletedWorkout>
        val prefs = flows[1] as com.shadowhokageforge.repvault.domain.model.UserPrefs
        val m = flows[2] as ChartMetric
        val r = flows[3] as ChartRange
        val sync = flows[4] as SyncState
        val profile = flows[5] as com.shadowhokageforge.repvault.domain.model.UserProfile?
        val weightEntries = flows[6] as List<com.shadowhokageforge.repvault.domain.model.WeightEntry>

        val sortedWeights = weightEntries.sortedBy { it.recordedAtEpochMillis }
        val latestWeightKg = sortedWeights.lastOrNull()?.weightKg
        val firstWeightKg = sortedWeights.firstOrNull()?.weightKg
        val deltaLabel = if (latestWeightKg != null && firstWeightKg != null && sortedWeights.size > 1) {
            val deltaKg = latestWeightKg - firstWeightKg
            val deltaDisplay = UnitConverter.kgToDisplay(deltaKg, prefs.unit)
            val sign = if (deltaDisplay >= 0) "+" else ""
            "$sign${"%.1f".format(deltaDisplay)} ${prefs.unit.label}"
        } else null

        ProfileUiState(
            name = profile?.name.orEmpty(),
            initials = profile?.name?.let { PickerInitials.of(it) }.orEmpty(),
            sinceLabel = profile?.createdAtEpochMillis?.let {
                "SINCE ${sinceFormatter.format(Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())).uppercase()}"
            }.orEmpty(),
            currentWeightLabel = latestWeightKg?.let { "${UnitConverter.weightValueLabel(it.toString(), prefs.unit)} ${prefs.unit.label}" } ?: "—",
            weightDeltaLabel = deltaLabel,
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
    ProfileViewModel(syncRepository, workoutRepository, preferencesRepository, profileRepository)
