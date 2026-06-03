package com.jeevabindu.app.data.repository

import android.app.Activity
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.jeevabindu.app.utils.Resource
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth
) {
    val currentUser get() = auth.currentUser
    val isLoggedIn get() = auth.currentUser != null

    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun sendVerificationCode(
        phone: String,
        activity: Activity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        Log.d("AuthRepository", "Requesting OTP for $phone")
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun resendVerificationCode(
        phone: String,
        activity: Activity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val token = resendToken ?: run {
            sendVerificationCode(phone, activity, callbacks)
            return
        }
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .setForceResendingToken(token)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun signInWithCredential(credential: PhoneAuthCredential): Resource<String> = try {
        val result = auth.signInWithCredential(credential).await()
        Resource.Success(result.user?.uid ?: "")
    } catch (e: Exception) {
        Log.e("AuthRepository", "signInWithCredential failed", e)
        Resource.Error(e.localizedMessage ?: "Sign in failed")
    }

    suspend fun signInWithCode(code: String): Resource<String> {
        val vid = verificationId ?: return Resource.Error("Verification ID missing. Resend OTP.")
        
        // Support simulation ONLY if verificationId was explicitly set to "simulated_id" in ViewModel
        if (vid == "simulated_id" && code == "123456") {
            Log.d("AuthRepository", "Using simulation sign-in")
            return Resource.Success("demo_uid")
        }

        return try {
            val credential = PhoneAuthProvider.getCredential(vid, code)
            signInWithCredential(credential)
        } catch (e: Exception) {
            Log.e("AuthRepository", "signInWithCode failed", e)
            Resource.Error("Invalid OTP. Please try again.")
        }
    }

    fun setVerificationId(id: String, token: PhoneAuthProvider.ForceResendingToken? = null) {
        verificationId = id
        resendToken = token
    }

    fun signInWithCredentialSync(credential: PhoneAuthCredential, onComplete: (Resource<String>) -> Unit) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { onComplete(Resource.Success(it.user?.uid ?: "")) }
            .addOnFailureListener { 
                Log.e("AuthRepository", "signInWithCredentialSync failed", it)
                onComplete(Resource.Error(it.localizedMessage ?: "Failed")) 
            }
    }

    suspend fun signInWithEmail(email: String, password: String): Resource<String> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        Resource.Success(result.user?.uid ?: "")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Login failed")
    }

    suspend fun registerWithEmail(email: String, password: String): Resource<String> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        Resource.Success(result.user?.uid ?: "")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Registration failed")
    }

    suspend fun resetPassword(email: String): Resource<Boolean> = try {
        auth.sendPasswordResetEmail(email).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to send reset email")
    }

    fun logout() = auth.signOut()
}
