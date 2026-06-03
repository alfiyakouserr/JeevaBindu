package com.jeevabindu.app.data.repository

import com.jeevabindu.app.data.local.DonationHistoryDao
import com.jeevabindu.app.data.local.EligibilityHistoryDao
import com.jeevabindu.app.data.local.EligibilityHistoryEntity
import com.jeevabindu.app.data.local.EmergencyRequestDao
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.data.local.UserDao
import com.jeevabindu.app.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineRepository @Inject constructor(
    private val userDao: UserDao,
    private val emergencyDao: EmergencyRequestDao,
    private val eligibilityDao: EligibilityHistoryDao,
    private val donationDao: DonationHistoryDao
) {
    suspend fun saveUserLocally(user: UserEntity) = userDao.insertUser(user)
    fun getActiveRequestsLocally(): Flow<List<EmergencyRequestEntity>> =
        emergencyDao.getActiveRequestsFlow()

    suspend fun saveRequestsLocally(requests: List<EmergencyRequestEntity>) =
        emergencyDao.insertAll(requests)

    suspend fun incrementDonorCountLocally(requestId: String) =
        emergencyDao.incrementRespondingDonors(requestId)

    suspend fun saveEligibility(eligible: Boolean, summary: String) =
        eligibilityDao.insert(
            EligibilityHistoryEntity(
                timestamp = System.currentTimeMillis(),
                eligible = eligible,
                summary = summary
            )
        )

    suspend fun getEligibilityHistory() = eligibilityDao.getRecent()
    suspend fun getDonationCount() = donationDao.count()
    suspend fun cacheDonors(donors: List<UserEntity>) = donors.forEach { userDao.insertUser(it) }
}
