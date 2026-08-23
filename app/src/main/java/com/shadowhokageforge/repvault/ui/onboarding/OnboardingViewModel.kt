package com.shadowhokageforge.repvault.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.UnitConverter
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.model.UserProfile
import com.shadowhokageforge.repvault.domain.model.WeightEntry
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class OnboardingUiState(
    val name: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val unit: WeightUnit = WeightUnit.KG,
) {
    val canSubmit: Boolean get() = name.isNotBlank()
}

/** Gates app entry until a profile exists (plan §2) - [submit] writes the profile that flips the gate. */
class OnboardingViewModel(
    private val profileRepository: ProfileRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val name = MutableStateFlow("")
    private val age = MutableStateFlow("")
    private val height = MutableStateFlow("")
    private val weight = MutableStateFlow("")

    val state: StateFlow<OnboardingUiState> = combine(
        name, age, height, weight, preferencesRepository.prefs,
    ) { n, a, h, w, prefs ->
        OnboardingUiState(name = n, age = a, height = h, weight = w, unit = prefs.unit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OnboardingUiState())

    fun setName(value: String) { name.value = value }
    fun setAge(value: String) { age.value = value }
    fun setHeight(value: String) { height.value = value }
    fun setWeight(value: String) { weight.value = value }

    suspend fun submit() {
        val current = state.value
        if (!current.canSubmit) return
        val now = System.currentTimeMillis()
        profileRepository.save(
            UserProfile(
                name = current.name.trim(),
                ageYears = current.age.toIntOrNull(),
                heightCm = current.height.toDoubleOrNull(),
                createdAtEpochMillis = now,
            ),
        )
        val weightDisplay = current.weight.toDoubleOrNull()
        if (weightDisplay != null && weightDisplay > 0) {
            val weightKg = UnitConverter.displayToKg(weightDisplay, current.unit)
            profileRepository.addWeightEntry(WeightEntry(weightKg = weightKg, recordedAtEpochMillis = now))
        }
    }
}

fun AppContainer.onboardingViewModel(): OnboardingViewModel =
    OnboardingViewModel(profileRepository, preferencesRepository)
