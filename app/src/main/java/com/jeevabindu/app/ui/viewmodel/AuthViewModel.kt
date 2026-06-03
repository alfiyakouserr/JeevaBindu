package com.jeevabindu.app.ui.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.data.repository.AuthRepository
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.data.repository.OfflineRepository
import com.jeevabindu.app.utils.PreferencesManager
import com.jeevabindu.app.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val otpSent: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val needsRegistration: Boolean = false,
    val phone: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firestoreRepository: FirestoreRepository,
    private val offlineRepository: OfflineRepository,
    private val preferences: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var pendingPhone = ""

    fun createCallbacks(activity: Activity) =
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d("AuthViewModel", "onVerificationCompleted: Auto-verification successful")
                _uiState.value = _uiState.value.copy(isLoading = true)
                authRepository.signInWithCredentialSync(credential) { result ->
                    viewModelScope.launch {
                        when (result) {
                            is Resource.Success -> completeLogin(pendingPhone)
                            is Resource.Error -> {
                                Log.e("AuthViewModel", "Sign in failed: ${result.message}")
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false, error = result.message
                                )
                            }
                            else -> {}
                        }
                    }
                }
            }

            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                Log.e("AuthViewModel", "onVerificationFailed: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Verification failed"
                )
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d("AuthViewModel", "onCodeSent: OTP sent to $pendingPhone, ID: $verificationId")
                authRepository.setVerificationId(verificationId, token)
                _uiState.value = _uiState.value.copy(isLoading = false, otpSent = true, error = null)
            }

            override fun onCodeAutoRetrievalTimeOut(verificationId: String) {
                Log.w("AuthViewModel", "onCodeAutoRetrievalTimeOut: $verificationId")
                authRepository.setVerificationId(verificationId)
                _uiState.value = _uiState.value.copy(
                    error = "OTP timed out."
                )
            }
        }

    fun sendOtp(phone: String, activity: Activity, callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks) {
        pendingPhone = phone
        Log.i("AuthViewModel", "Initiating Dummy OTP for: $phone")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null, phone = phone)
        
        // FORCED SIMULATION: Dummy OTP 123456 enabled for ALL phone numbers
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000) // Small delay to simulate network
            authRepository.setVerificationId("simulated_id")
            _uiState.value = _uiState.value.copy(isLoading = false, otpSent = true)
            Log.d("AuthViewModel", "Simulation mode ACTIVE for $phone. Use code: 123456")
        }
        
        // Real OTP call is currently bypassed for development
        // authRepository.sendVerificationCode(phone, activity, callbacks)
    }

    fun resetOtpState() {
        _uiState.value = _uiState.value.copy(otpSent = false, error = null, isLoading = false)
    }

    fun verifyOtpAndRegister(code: String, user: UserEntity, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.signInWithCode(code)) {
                is Resource.Success -> {
                    registerWithEmail(user, password)
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
                else -> {}
            }
        }
    }

    fun verifyOtp(code: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.signInWithCode(code)) {
                is Resource.Success -> completeLogin(pendingPhone)
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = result.message
                )
                else -> {}
            }
        }
    }

    private suspend fun completeLogin(phone: String) {
        val normalized = phone.removePrefix("+").takeLast(10)
        when (val userResult = firestoreRepository.getUser(normalized)) {
            is Resource.Success -> {
                val user = userResult.data!!
                offlineRepository.saveUserLocally(user)
                preferences.setLoggedIn(true, user.phoneNumber)
                _uiState.value = _uiState.value.copy(
                    isLoading = false, isLoggedIn = true, needsRegistration = false
                )
            }
            is Resource.Error -> {
                if (userResult.message?.contains("not found", ignoreCase = true) == true) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, isLoggedIn = false, needsRegistration = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = userResult.message
                    )
                }
            }
            else -> {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.signInWithEmail(email, password)) {
                is Resource.Success -> {
                    when (val userResult = firestoreRepository.getUserByEmail(email)) {
                        is Resource.Success -> {
                            val user = userResult.data!!
                            offlineRepository.saveUserLocally(user)
                            preferences.setLoggedIn(true, user.phoneNumber)
                            _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                        }
                        is Resource.Error -> {
                            _uiState.value = _uiState.value.copy(isLoading = false, error = userResult.message)
                        }
                        else -> { _uiState.value = _uiState.value.copy(isLoading = false) }
                    }
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = result.message
                )
                else -> {}
            }
        }
    }

    fun registerWithEmail(user: UserEntity, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val authResult = authRepository.registerWithEmail(user.email, password)) {
                is Resource.Success -> {
                    val userWithUid = user.copy(uid = authResult.data ?: "")
                    when (val saveResult = firestoreRepository.saveUser(userWithUid)) {
                        is Resource.Success -> {
                            offlineRepository.saveUserLocally(userWithUid)
                            preferences.setLoggedIn(true, user.phoneNumber)
                            _uiState.value = _uiState.value.copy(
                                isLoading = false, isLoggedIn = true, needsRegistration = false
                            )
                        }
                        is Resource.Error -> _uiState.value = _uiState.value.copy(
                            isLoading = false, error = saveResult.message
                        )
                        else -> {}
                    }
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, error = authResult.message
                )
                else -> {}
            }
        }
    }

    fun updateDonorProfile(user: UserEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = firestoreRepository.saveUser(user)) {
                is Resource.Success -> {
                    offlineRepository.saveUserLocally(user)
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onDone()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
                else -> {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            authRepository.resetPassword(email)
            _uiState.value = _uiState.value.copy(isLoading = false, error = "Reset link sent to your email.")
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
