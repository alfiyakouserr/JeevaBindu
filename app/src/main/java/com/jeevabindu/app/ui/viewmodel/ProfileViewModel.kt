package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.data.repository.AuthRepository
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.data.repository.OfflineRepository
import com.jeevabindu.app.data.local.UserDao
import com.jeevabindu.app.utils.PreferencesManager
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val preferences: PreferencesManager,
    private val firestore: FirestoreRepository,
    private val offline: OfflineRepository,
    private val auth: AuthRepository,
    private val userDao: UserDao
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val user: StateFlow<UserEntity?> = preferences.phoneNumber
        .flatMapLatest { phone ->
            if (phone.isNotEmpty()) userDao.getUserFlow(phone)
            else flowOf(null)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        syncUserFromFirestore()
    }

    private fun syncUserFromFirestore() {
        viewModelScope.launch {
            val phone = preferences.phoneNumber.first()
            if (phone.isNotEmpty()) {
                when (val r = firestore.getUser(phone)) {
                    is Resource.Success -> r.data?.let { offline.saveUserLocally(it) }
                    else -> {}
                }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            auth.logout()
            preferences.setLoggedIn(false, "")
            onDone()
        }
    }
}
