package com.jeevabindu.app.data.repository

import android.util.Log
import com.jeevabindu.app.data.remote.EmailApiService
import com.jeevabindu.app.model.EmailRequest
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.data.local.UserEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmailRepository @Inject constructor(
    private val apiService: EmailApiService,
    private val firestore: FirebaseFirestore
) {
    // These should be set up in your EmailJS dashboard
    private val SERVICE_ID = "YOUR_SERVICE_ID"
    private val TEMPLATE_ID = "YOUR_TEMPLATE_ID"
    private val USER_ID = "YOUR_PUBLIC_KEY"

    suspend fun sendEmergencyEmails(request: EmergencyRequestEntity) {
        try {
            // 1. Fetch matching donors from Firestore
            val matchingDonors = firestore.collection("donors")
                .whereEqualTo("bloodGroup", request.requiredBloodGroup)
                .whereEqualTo("availabilityStatus", true)
                .get()
                .await()
                .toObjects(UserEntity::class.java)

            Log.d("EmailRepository", "Found ${matchingDonors.size} matching donors")

            // 2. Send email to each donor
            matchingDonors.forEach { donor ->
                if (donor.email.isNotBlank()) {
                    sendEmail(donor, request)
                }
            }
        } catch (e: Exception) {
            Log.e("EmailRepository", "Error sending emergency emails", e)
        }
    }

    private suspend fun sendEmail(donor: UserEntity, request: EmergencyRequestEntity) {
        val params = mapOf(
            "to_name" to donor.fullName,
            "to_email" to donor.email,
            "blood_group" to request.requiredBloodGroup,
            "hospital" to request.hospitalName,
            "urgency" to request.urgencyLevel,
            "contact" to request.contactNumber,
            "patient_condition" to request.patientCondition
        )

        val emailRequest = EmailRequest(
            serviceId = SERVICE_ID,
            templateId = TEMPLATE_ID,
            userId = USER_ID,
            templateParams = params
        )

        try {
            val response = apiService.sendEmail(emailRequest)
            if (response.isSuccessful) {
                Log.d("EmailRepository", "Email sent successfully to ${donor.email}")
                logEmailHistory(donor.email, request.requestId, "Success")
            } else {
                Log.e("EmailRepository", "Failed to send email to ${donor.email}: ${response.errorBody()?.string()}")
                logEmailHistory(donor.email, request.requestId, "Failed")
            }
        } catch (e: Exception) {
            Log.e("EmailRepository", "Exception sending email to ${donor.email}", e)
        }
    }

    private suspend fun logEmailHistory(donorEmail: String, requestId: String, status: String) {
        val entry = mapOf(
            "donorEmail" to donorEmail,
            "requestId" to requestId,
            "status" to status,
            "timestamp" to System.currentTimeMillis()
        )
        firestore.collection("email_alerts_history").add(entry).await()
    }
}
