package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.data.repository.OfflineRepository
import com.jeevabindu.app.model.DonorWithDistance
import com.jeevabindu.app.utils.DistanceUtils
import com.jeevabindu.app.utils.PreferencesManager
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val donors: List<DonorWithDistance> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val bloodGroup: String = "O+",
    val radiusKm: Double = 25.0,
    val totalFound: Int = 0,
    val actionMessage: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val firestoreRepository: FirestoreRepository,
    private val offlineRepository: OfflineRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    val userLat = preferences.userLat
    val userLng = preferences.userLng

    fun search(bloodGroup: String, radiusKm: Double = 25.0) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true, bloodGroup = bloodGroup, radiusKm = radiusKm, error = null
            )
            val lat = preferences.userLat.first()
            val lng = preferences.userLng.first()
            when (val result = firestoreRepository.getDonorsByBloodGroup(bloodGroup)) {
                is Resource.Success -> {
                    val list = result.data ?: emptyList()
                    offlineRepository.cacheDonors(list)
                    val withDistance = list.map { donor ->
                        DonorWithDistance(
                            donor,
                            DistanceUtils.haversineKm(lat, lng, donor.latitude, donor.longitude)
                        )
                    }.filter { it.distanceKm <= radiusKm || it.distanceKm == Double.MAX_VALUE }
                        .sortedBy { it.distanceKm }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        donors = withDistance,
                        totalFound = withDistance.size
                    )
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = result.message
                )
                else -> {}
            }
        }
    }

    fun imComing(requestId: String?, donorPhone: String) {
        viewModelScope.launch {
            val myPhone = preferences.phoneNumber.first()
            firestoreRepository.updateDonorAvailability(myPhone, false)
            
            if (requestId != null) {
                firestoreRepository.respondToRequest(requestId, myPhone)
            } else {
                firestoreRepository.sendEmergencyNotification(
                    requestId = "direct_${System.currentTimeMillis()}",
                    bloodGroup = _uiState.value.bloodGroup,
                    hospital = "Direct Contact",
                    donorPhones = listOf(donorPhone)
                )
                firestoreRepository.saveChatHistory(myPhone, "Direct Request", "Notified donor: $donorPhone")
            }

            _uiState.value = _uiState.value.copy(
                actionMessage = "Status updated. Requester/Donor has been notified."
            )
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(actionMessage = null, error = null)
    }
}
