package com.shadowhokageforge.repvault.ui.weighthistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.model.ChartRange
import com.shadowhokageforge.repvault.domain.model.WeightEntry
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import com.shadowhokageforge.repvault.ui.components.LinePoint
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

data class WeightEntryRow(val id: Long, val weightLabel: String, val dateLabel: String)

data class WeightHistoryUiState(
    val unit: WeightUnit = WeightUnit.KG,
    val range: ChartRange = ChartRange.THREE_MONTHS,
    val chartPoints: List<LinePoint> = emptyList(),
    val entries: List<WeightEntryRow> = emptyList(),
    val logInput: String = "",
)

private val listDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)
private val chartDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)

class WeightHistoryViewModel(
    private val profileRepository: ProfileRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val range = MutableStateFlow(ChartRange.THREE_MONTHS)
    private val logInput = MutableStateFlow("")

    val state: StateFlow<WeightHistoryUiState> = combine(
        profileRepository.observeWeightEntries(), preferencesRepository.prefs, range, logInput,
    ) { entries, prefs, r, input ->
        val cutoff = rangeCutoffMillis(r)
        val chronological = entries.sortedBy { it.recordedAtEpochMillis }
        WeightHistoryUiState(
            unit = prefs.unit,
            range = r,
            chartPoints = chronological
                .filter { it.recordedAtEpochMillis >= cutoff }
                .map { LinePoint(chartDateFormatter.format(atZone(it.recordedAtEpochMillis)), UnitConverter.kgToDisplay(it.weightKg, prefs.unit)) },
            entries = entries.sortedByDescending { it.recordedAtEpochMillis }.map { it.toRow(prefs.unit) },
            logInput = input,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeightHistoryUiState())

    fun setRange(value: ChartRange) { range.value = value }
    fun setLogInput(value: String) { logInput.value = value }

    fun logWeight() {
        val display = logInput.value.toDoubleOrNull() ?: return
        if (display <= 0) return
        val unit = state.value.unit
        viewModelScope.launch {
            profileRepository.addWeightEntry(
                WeightEntry(weightKg = UnitConverter.displayToKg(display, unit), recordedAtEpochMillis = System.currentTimeMillis()),
            )
            logInput.value = ""
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch { profileRepository.deleteWeightEntry(id) }
    }

    private fun WeightEntry.toRow(unit: WeightUnit) = WeightEntryRow(
        id = id,
        weightLabel = "${UnitConverter.weightValueLabel(weightKg.toString(), unit)} ${unit.label}",
        dateLabel = listDateFormatter.format(atZone(recordedAtEpochMillis)),
    )

    private fun atZone(epochMillis: Long) = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())

    private fun rangeCutoffMillis(range: ChartRange, nowEpochMillis: Long = System.currentTimeMillis()): Long {
        val days = when (range) {
            ChartRange.THREE_MONTHS -> 91L
            ChartRange.ONE_YEAR -> 365L
            ChartRange.ALL_TIME -> return 0L
        }
        return nowEpochMillis - days * 24L * 3600L * 1000L
    }
}

fun AppContainer.weightHistoryViewModel(): WeightHistoryViewModel =
    WeightHistoryViewModel(profileRepository, preferencesRepository)
