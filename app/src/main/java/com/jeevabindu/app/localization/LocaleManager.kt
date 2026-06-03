package com.jeevabindu.app.localization

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.jeevabindu.app.utils.PreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class LocaleManager(private val preferences: PreferencesManager) {

    suspend fun applyLanguage(context: Context, languageCode: String) {
        preferences.setLanguage(languageCode)
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(languageCode)
        )
    }

    fun getSavedLanguageBlocking(): String = runBlocking {
        preferences.language.first()
    }
}
