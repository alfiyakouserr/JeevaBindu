package com.jeevabindu.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_requests")
data class EmergencyRequestEntity(
    @PrimaryKey
    val requestId: String = "",
    val hospitalName: String = "",
    val requiredBloodGroup: String = "",
    val unitsRequired: Int = 0,
    val urgencyLevel: String = "", // Normal, Urgent, Critical
    val patientCondition: String = "",
    val contactNumber: String = "",
    val village: String = "",
    val taluka: String = "",
    val district: String = "",
    val timestamp: Long = 0L,
    val status: String = "", // Active, Completed
    val respondingDonorsCount: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val requesterPhone: String = ""
)
