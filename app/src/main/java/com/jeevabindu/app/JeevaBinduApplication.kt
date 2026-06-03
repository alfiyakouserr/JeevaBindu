package com.jeevabindu.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JeevaBinduApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        
        // Temporarily disabling App Check to fix the "network error" during testing
        // FirebaseAppCheck.getInstance()
        //    .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
    }
}
