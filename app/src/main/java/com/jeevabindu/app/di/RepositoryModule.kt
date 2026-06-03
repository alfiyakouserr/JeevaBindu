package com.jeevabindu.app.di

import com.jeevabindu.app.data.local.DonationHistoryDao
import com.jeevabindu.app.data.local.EligibilityHistoryDao
import com.jeevabindu.app.data.local.EmergencyRequestDao
import com.jeevabindu.app.data.local.UserDao
import com.jeevabindu.app.data.local.ChatDao
import com.jeevabindu.app.data.local.JeevaBinduDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides fun provideUserDao(db: JeevaBinduDatabase): UserDao = db.userDao()
    @Provides fun provideEmergencyDao(db: JeevaBinduDatabase): EmergencyRequestDao = db.emergencyRequestDao()
    @Provides fun provideEligibilityDao(db: JeevaBinduDatabase): EligibilityHistoryDao = db.eligibilityHistoryDao()
    @Provides fun provideDonationDao(db: JeevaBinduDatabase): DonationHistoryDao = db.donationHistoryDao()
    @Provides fun provideChatDao(db: JeevaBinduDatabase): ChatDao = db.chatDao()
}
