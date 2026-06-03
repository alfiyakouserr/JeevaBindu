package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.data.repository.EmergencyRepository
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.data.repository.EmailRepository
import com.jeevabindu.app.utils.PreferencesManager
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val requests: List<EmergencyRequestEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val actionMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val emergencyRepository: EmergencyRepository,
    private val firestoreRepository: FirestoreRepository,
    private val emailRepository: EmailRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { fetchRequests() }

    fun fetchRequests() {
        viewModelScope.launch {
            emergencyRepository.getActiveRequests().collect { resource ->
                when (resource) {
                    is Resource.Loading -> _uiState.value = _uiState.value.copy(isLoading = true)
                    is Resource.Success -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        requests = resource.data ?: emptyList(),
                        error = null
                    )
                    is Resource.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resource.message
                    )
                }
            }
        }
    }

    fun createEmergencyRequest(
        hospital: String,
        bloodGroup: String,
        units: Int,
        urgency: String,
        condition: String,
        lat: Double,
        lng: Double
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val phone = preferences.phoneNumber.first()
            val request = EmergencyRequestEntity(
                requestId = System.currentTimeMillis().toString(),
                hospitalName = hospital,
                requiredBloodGroup = bloodGroup,
                unitsRequired = units,
                urgencyLevel = urgency,
                patientCondition = condition,
                contactNumber = phone,
                village = "",
                taluka = "",
                district = "",
                timestamp = System.currentTimeMillis(),
                status = "Active",
                respondingDonorsCount = 0,
                latitude = lat,
                longitude = lng,
                requesterPhone = phone
            )
            when (val result = emergencyRepository.createRequest(request)) {
                is Resource.Success -> {
                    // Trigger Automatic Email Alerts
                    emailRepository.sendEmergencyEmails(request)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, 
                        actionMessage = "Request submitted! Emails sent to matching donors."
                    )
                    fetchRequests()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                else -> {}
            }
        }
    }

    fun createSosRequest(
        hospital: String,
        bloodGroup: String,
        lat: Double,
        lng: Double
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val phone = preferences.phoneNumber.first()
            val request = EmergencyRequestEntity(
                requestId = System.currentTimeMillis().toString(),
                hospitalName = hospital.ifEmpty { "Emergency Location" },
                requiredBloodGroup = bloodGroup,
                unitsRequired = 2,
                urgencyLevel = "Critical",
                patientCondition = "SOS Emergency",
                contactNumber = phone,
                village = "",
                taluka = "",
                district = "",
                timestamp = System.currentTimeMillis(),
                status = "Active",
                respondingDonorsCount = 0,
                latitude = lat,
                longitude = lng,
                requesterPhone = phone
            )
            when (val result = emergencyRepository.createRequest(request)) {
                is Resource.Success -> {
                    // Trigger Automatic Email Alerts
                    emailRepository.sendEmergencyEmails(request)
                    
                    val donors = firestoreRepository.getDonorsByBloodGroup(bloodGroup)
                    val phones = (donors as? Resource.Success)?.data?.map { it.phoneNumber } ?: emptyList()
                    firestoreRepository.sendEmergencyNotification(
                        request.requestId, bloodGroup, request.hospitalName, phones
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionMessage = "SOS sent to nearby donors via App and Email!"
                    )
                    fetchRequests()
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = result.message
                )
                else -> {}
            }
        }
    }

    fun respondToRequest(requestId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val phone = preferences.phoneNumber.first()
            when (val result = emergencyRepository.respondToRequest(requestId, phone)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        actionMessage = "Response recorded! Thank you for your help."
                    )
                    fetchRequests()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(actionMessage = null, error = null)
    }
}
