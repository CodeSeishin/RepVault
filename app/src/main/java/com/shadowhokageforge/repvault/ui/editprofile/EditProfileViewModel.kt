package com.shadowhokageforge.repvault.ui.editprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shadowhokageforge.repvault.core.units.WeightUnit
import com.shadowhokageforge.repvault.di.AppContainer
import com.shadowhokageforge.repvault.domain.model.UserProfile
import com.shadowhokageforge.repvault.domain.repository.PreferencesRepository
import com.shadowhokageforge.repvault.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val name: String = "",
    val age: String = "",
    val height: String = "",
    val unit: WeightUnit = WeightUnit.KG,
    val createdAtEpochMillis: Long = 0L,
    val loaded: Boolean = false,
) {
    val canSave: Boolean get() = name.isNotBlank()
}

class EditProfileViewModel(
    private val profileRepository: ProfileRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileUiState())
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = profileRepository.get()
            _state.update {
                it.copy(
                    name = profile?.name.orEmpty(),
                    age = profile?.ageYears?.toString().orEmpty(),
                    height = profile?.heightCm?.toString().orEmpty(),
                    createdAtEpochMillis = profile?.createdAtEpochMillis ?: System.currentTimeMillis(),
                    loaded = true,
                )
            }
        }
        viewModelScope.launch {
            preferencesRepository.prefs.collect { prefs ->
                _state.update { it.copy(unit = prefs.unit) }
            }
        }
    }

    fun setName(value: String) { _state.update { it.copy(name = value) } }
    fun setAge(value: String) { _state.update { it.copy(age = value) } }
    fun setHeight(value: String) { _state.update { it.copy(height = value) } }

    suspend fun save() {
        val current = _state.value
        if (!current.canSave) return
        profileRepository.save(
            UserProfile(
                name = current.name.trim(),
                ageYears = current.age.toIntOrNull(),
                heightCm = current.height.toDoubleOrNull(),
                createdAtEpochMillis = current.createdAtEpochMillis,
            ),
        )
    }
}

fun AppContainer.editProfileViewModel(): EditProfileViewModel =
    EditProfileViewModel(profileRepository, preferencesRepository)
