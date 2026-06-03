package com.jeevabindu.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "donation_history")
data class DonationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val location: String,
    val bloodGroup: String,
    val units: Int = 1
)
