package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.data.repository.EmergencyRepository
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val firestore: FirestoreRepository,
    private val emergencyRepository: EmergencyRepository
) : ViewModel() {

    private val _requests = MutableStateFlow<List<EmergencyRequestEntity>>(emptyList())
    val requests: StateFlow<List<EmergencyRequestEntity>> = _requests.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            emergencyRepository.getActiveRequests().collect { r ->
                if (r is Resource.Success) _requests.value = r.data ?: emptyList()
            }
        }
    }

    fun verifyDonor(phone: String) {
        viewModelScope.launch {
            when (firestore.adminVerifyDonor(phone, true)) {
                is Resource.Success -> _message.value = "Donor verified"
                is Resource.Error -> _message.value = "Failed to verify"
                else -> {}
            }
        }
    }

    fun removeRequest(id: String) {
        viewModelScope.launch {
            when (firestore.adminRemoveRequest(id)) {
                is Resource.Success -> {
                    _message.value = "Request removed"
                    load()
                }
                is Resource.Error -> _message.value = "Failed"
                else -> {}
            }
        }
    }

    fun announce(text: String) {
        viewModelScope.launch {
            when (firestore.adminSendAnnouncement(text)) {
                is Resource.Success -> _message.value = "Announcement sent"
                is Resource.Error -> _message.value = "Failed"
                else -> {}
            }
        }
    }
}
