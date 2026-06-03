package com.jeevabindu.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeevabindu.app.utils.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(preferences: PreferencesManager) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean> = preferences.isLoggedIn.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )
}
