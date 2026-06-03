package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.localization.LocaleManager
import com.jeevabindu.app.model.BloodCamp
import com.jeevabindu.app.utils.BloodCompatibility
import com.jeevabindu.app.utils.PreferencesManager
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val language: String = "en",
    val darkMode: Boolean = false,
    val largeFont: Boolean = false,
    val villageUi: Boolean = false,
    val accessibility: Boolean = false,
    val camps: List<BloodCamp> = emptyList(),
    val donationCount: Int = 0,
    val badges: List<String> = emptyList()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: PreferencesManager,
    private val localeManager: LocaleManager,
    private val firestore: FirestoreRepository,
    private val offlineRepository: com.jeevabindu.app.data.repository.OfflineRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferences.language,
        preferences.darkMode,
        preferences.largeFont,
        preferences.villageUi,
        preferences.accessibilityMode
    ) { lang, dark, large, village, access ->
        SettingsUiState(lang, dark, large, village, access)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    private val _camps = MutableStateFlow<List<BloodCamp>>(emptyList())
    val camps: StateFlow<List<BloodCamp>> = _camps

    init {
        viewModelScope.launch {
            when (val r = firestore.getBloodCamps()) {
                is Resource.Success -> _camps.value = r.data ?: emptyList()
                else -> {}
            }
        }
    }

    fun setLanguage(context: android.content.Context, code: String) {
        viewModelScope.launch { localeManager.applyLanguage(context, code) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkMode(enabled) }
    }

    fun setLargeFont(enabled: Boolean) {
        viewModelScope.launch { preferences.setLargeFont(enabled) }
    }

    fun setVillageUi(enabled: Boolean) {
        viewModelScope.launch { preferences.setVillageUi(enabled) }
    }

    fun setAccessibility(enabled: Boolean) {
        viewModelScope.launch { preferences.setAccessibility(enabled) }
    }

    fun checkCompatibility(recipient: String, donor: String) =
        BloodCompatibility.isCompatible(recipient, donor)

    suspend fun getDonationCount() = offlineRepository.getDonationCount()

    fun getBadges(count: Int): List<String> = buildList {
        if (count >= 1) add("First Drop Hero")
        if (count >= 3) add("Life Saver Bronze")
        if (count >= 5) add("Community Champion")
        if (count >= 10) add("Golden Donor")
    }
}
