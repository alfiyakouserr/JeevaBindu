package com.jeevabindu.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    fun getUserFlow(phone: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE bloodGroup = :bloodGroup AND availabilityStatus = 1")
    fun getAvailableDonorsByBloodGroup(bloodGroup: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>
}
