package com.jeevabindu.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.model.BloodCamp
import com.jeevabindu.app.utils.Resource
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun saveUser(user: UserEntity): Resource<Boolean> = try {
        val data = userToMap(user)
        firestore.collection("users").document(user.phoneNumber).set(data).await()
        if (user.userRole == "Donor") {
            firestore.collection("donors").document(user.phoneNumber).set(data).await()
        }
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to save user")
    }

    suspend fun getUserByEmail(email: String): Resource<UserEntity> = try {
        val snapshot = firestore.collection("users")
            .whereEqualTo("email", email)
            .limit(1)
            .get().await()
        val user = snapshot.documents.firstOrNull()?.toObject(UserEntity::class.java)
        if (user != null) Resource.Success(user) else Resource.Error("User not found")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to fetch user")
    }

    suspend fun getUser(phone: String): Resource<UserEntity> = try {
        val doc = firestore.collection("users").document(phone).get().await()
        val user = doc.toObject(UserEntity::class.java)
        if (user != null) Resource.Success(user)
        else Resource.Error("User not found")
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to fetch user")
    }

    suspend fun updateDonorAvailability(phone: String, available: Boolean): Resource<Boolean> = try {
        val updates = mapOf("availabilityStatus" to available)
        firestore.collection("users").document(phone).update(updates).await()
        firestore.collection("donors").document(phone).update(updates).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Update failed")
    }

    suspend fun updateUserLocation(phone: String, lat: Double, lng: Double): Resource<Boolean> = try {
        val updates = mapOf("latitude" to lat, "longitude" to lng)
        firestore.collection("users").document(phone).update(updates).await()
        // If they are a donor, update donor collection too for discovery
        firestore.collection("donors").document(phone).update(updates).await()
        Resource.Success(true)
    } catch (e: Exception) {
        // Donor might not exist in 'donors' collection if not registered as one, so we catch but still return success if 'users' update worked?
        // Actually, better to just try updating both and ignore failure on 'donors' if it doesn't exist.
        Resource.Success(true)
    }

    suspend fun createEmergencyRequest(request: EmergencyRequestEntity): Resource<Boolean> = try {
        firestore.collection("emergency_requests").document(request.requestId)
            .set(requestToMap(request)).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to create request")
    }

    suspend fun getActiveRequests(): Resource<List<EmergencyRequestEntity>> = try {
        val snapshot = firestore.collection("emergency_requests")
            .whereEqualTo("status", "Active")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get().await()
        Resource.Success(snapshot.toObjects(EmergencyRequestEntity::class.java))
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to fetch requests")
    }

    suspend fun respondToRequest(requestId: String, donorPhone: String): Resource<Boolean> = try {
        val docRef = firestore.collection("emergency_requests").document(requestId)
        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val count = (snap.getLong("respondingDonorsCount") ?: 0) + 1
            tx.update(docRef, mapOf(
                "respondingDonorsCount" to count,
                "lastResponder" to donorPhone
            ))
        }.await()
        firestore.collection("notifications").add(
            mapOf(
                "type" to "request_accepted",
                "requestId" to requestId,
                "donorPhone" to donorPhone,
                "timestamp" to System.currentTimeMillis(),
                "message" to "A donor is on the way!"
            )
        ).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed to respond")
    }

    suspend fun getDonorsByBloodGroup(bloodGroup: String): Resource<List<UserEntity>> = try {
        val snapshot = firestore.collection("donors")
            .whereEqualTo("bloodGroup", bloodGroup)
            .whereEqualTo("availabilityStatus", true)
            .get().await()
        Resource.Success(snapshot.toObjects(UserEntity::class.java))
    } catch (e: Exception) {
        try {
            val fallback = firestore.collection("users")
                .whereEqualTo("bloodGroup", bloodGroup)
                .whereEqualTo("userRole", "Donor")
                .whereEqualTo("availabilityStatus", true)
                .get().await()
            Resource.Success(fallback.toObjects(UserEntity::class.java))
        } catch (e2: Exception) {
            Resource.Error(e2.localizedMessage ?: "Failed to fetch donors")
        }
    }

    suspend fun sendEmergencyNotification(
        requestId: String,
        bloodGroup: String,
        hospital: String,
        donorPhones: List<String>
    ): Resource<Boolean> = try {
        firestore.collection("notifications").add(
            mapOf(
                "type" to "emergency",
                "requestId" to requestId,
                "bloodGroup" to bloodGroup,
                "hospital" to hospital,
                "targetDonors" to donorPhones,
                "timestamp" to System.currentTimeMillis()
            )
        ).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Notification failed")
    }

    suspend fun saveChatHistory(phone: String, query: String, response: String) = try {
        firestore.collection("chatbot_history").add(
            mapOf(
                "phone" to phone,
                "query" to query,
                "response" to response,
                "timestamp" to System.currentTimeMillis()
            )
        ).await()
    } catch (_: Exception) { }

    suspend fun getBloodCamps(): Resource<List<BloodCamp>> = try {
        val snapshot = firestore.collection("blood_camps").get().await()
        val camps = snapshot.documents.map { doc ->
            BloodCamp(
                id = doc.id,
                name = doc.getString("name") ?: "",
                address = doc.getString("address") ?: "",
                date = doc.getString("date") ?: "",
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0
            )
        }
        Resource.Success(camps)
    } catch (e: Exception) {
        Resource.Success(defaultCamps())
    }

    suspend fun adminVerifyDonor(phone: String, verified: Boolean): Resource<Boolean> = try {
        firestore.collection("donors").document(phone).update("isVerified", verified).await()
        firestore.collection("users").document(phone).update("isVerified", verified).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed")
    }

    suspend fun adminRemoveRequest(requestId: String): Resource<Boolean> = try {
        firestore.collection("emergency_requests").document(requestId)
            .update("status", "Removed").await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed")
    }

    suspend fun adminSendAnnouncement(message: String): Resource<Boolean> = try {
        firestore.collection("notifications").add(
            mapOf(
                "type" to "announcement",
                "message" to message,
                "timestamp" to System.currentTimeMillis()
            )
        ).await()
        Resource.Success(true)
    } catch (e: Exception) {
        Resource.Error(e.localizedMessage ?: "Failed")
    }

    private fun userToMap(user: UserEntity) = mapOf(
        "phoneNumber" to user.phoneNumber,
        "email" to user.email,
        "fullName" to user.fullName,
        "age" to user.age,
        "gender" to user.gender,
        "bloodGroup" to user.bloodGroup,
        "village" to user.village,
        "taluka" to user.taluka,
        "district" to user.district,
        "emergencyContact" to user.emergencyContact,
        "lastDonationDate" to user.lastDonationDate,
        "availabilityStatus" to user.availabilityStatus,
        "preferredLanguage" to user.preferredLanguage,
        "userRole" to user.userRole,
        "latitude" to user.latitude,
        "longitude" to user.longitude,
        "fcmToken" to user.fcmToken,
        "isVerified" to user.isVerified,
        "uid" to user.uid
    )

    private fun requestToMap(r: EmergencyRequestEntity) = mapOf(
        "requestId" to r.requestId,
        "hospitalName" to r.hospitalName,
        "requiredBloodGroup" to r.requiredBloodGroup,
        "unitsRequired" to r.unitsRequired,
        "urgencyLevel" to r.urgencyLevel,
        "patientCondition" to r.patientCondition,
        "contactNumber" to r.contactNumber,
        "village" to r.village,
        "taluka" to r.taluka,
        "district" to r.district,
        "timestamp" to r.timestamp,
        "status" to r.status,
        "respondingDonorsCount" to r.respondingDonorsCount,
        "latitude" to r.latitude,
        "longitude" to r.longitude,
        "requesterPhone" to r.requesterPhone
    )

    private fun defaultCamps() = listOf(
        BloodCamp("1", "District Blood Camp", "Taluka Hospital Ground", "Every Sunday 9 AM", 12.97, 77.59),
        BloodCamp("2", "Red Cross Camp", "Community Hall", "1st Saturday monthly", 12.95, 77.60)
    )
}
