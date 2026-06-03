package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.repository.OfflineRepository
import com.jeevabindu.app.utils.EligibilityChecker
import com.jeevabindu.app.utils.EligibilityInput
import com.jeevabindu.app.utils.EligibilityResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val offlineRepository: OfflineRepository
) : ViewModel() {

    private val _result = MutableStateFlow<EligibilityResult?>(null)
    val result: StateFlow<EligibilityResult?> = _result.asStateFlow()

    fun check(input: EligibilityInput) {
        val evaluated = EligibilityChecker.evaluate(input)
        _result.value = evaluated
        viewModelScope.launch {
            val summary = if (evaluated.eligible) "Eligible" else evaluated.reasons.joinToString("; ")
            offlineRepository.saveEligibility(evaluated.eligible, summary)
        }
    }
}
