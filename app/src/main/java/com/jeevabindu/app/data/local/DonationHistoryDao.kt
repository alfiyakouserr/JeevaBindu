package com.jeevabindu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DonationHistoryDao {
    @Insert suspend fun insert(entry: DonationHistoryEntity)
    @Query("SELECT * FROM donation_history ORDER BY date DESC")
    suspend fun getAll(): List<DonationHistoryEntity>
    @Query("SELECT COUNT(*) FROM donation_history") suspend fun count(): Int
}
