package com.jeevabindu.app.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.jeevabindu.app.data.local.JeevaBinduDatabase
import com.jeevabindu.app.data.remote.EmailApiService
import com.jeevabindu.app.localization.LocaleManager
import com.jeevabindu.app.utils.PreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides @Singleton
    fun provideMessaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): JeevaBinduDatabase =
        JeevaBinduDatabase.getInstance(context)

    @Provides @Singleton
    fun providePreferences(@ApplicationContext context: Context): PreferencesManager =
        PreferencesManager(context)

    @Provides @Singleton
    fun provideLocaleManager(preferences: PreferencesManager): LocaleManager =
        LocaleManager(preferences)

    @Provides @Singleton
    fun provideEmailApiService(): EmailApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.emailjs.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EmailApiService::class.java)
    }
}
