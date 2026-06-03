package com.jeevabindu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface EligibilityHistoryDao {
    @Insert suspend fun insert(entry: EligibilityHistoryEntity)
    @Query("SELECT * FROM eligibility_history ORDER BY timestamp DESC LIMIT 20")
    suspend fun getRecent(): List<EligibilityHistoryEntity>
}
