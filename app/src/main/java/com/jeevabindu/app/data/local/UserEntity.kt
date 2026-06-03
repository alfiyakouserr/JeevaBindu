package com.jeevabindu.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.PropertyName

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phoneNumber: String = "",
    val email: String = "",
    val fullName: String = "",
    val age: Int = 0,
    val gender: String = "",
    val bloodGroup: String = "",
    val village: String = "",
    val taluka: String = "",
    val district: String = "",
    val emergencyContact: String = "",
    val lastDonationDate: Long? = null,
    val availabilityStatus: Boolean = true,
    val preferredLanguage: String = "en",
    val userRole: String = "Donor",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val fcmToken: String = "",
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var isVerified: Boolean = false,
    val uid: String = ""
)
