package com.jeevabindu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: EmergencyRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<EmergencyRequestEntity>)

    @Query("SELECT * FROM emergency_requests ORDER BY timestamp DESC")
    fun getAllRequestsFlow(): Flow<List<EmergencyRequestEntity>>

    @Query("SELECT * FROM emergency_requests WHERE status = 'Active' ORDER BY timestamp DESC")
    fun getActiveRequestsFlow(): Flow<List<EmergencyRequestEntity>>
    
    @Query("UPDATE emergency_requests SET respondingDonorsCount = respondingDonorsCount + 1 WHERE requestId = :id")
    suspend fun incrementRespondingDonors(id: String)

    @Query("SELECT COUNT(*) FROM emergency_requests")
    suspend fun getRequestsCount(): Int
}
