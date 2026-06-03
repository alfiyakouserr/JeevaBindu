package com.jeevabindu.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eligibility_history")
data class EligibilityHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val eligible: Boolean,
    val summary: String
)
