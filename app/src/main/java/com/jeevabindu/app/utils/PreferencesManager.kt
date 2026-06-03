package com.jeevabindu.app.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("jeevabindu_prefs")

class PreferencesManager(private val context: Context) {

    private val dataStore = context.dataStore

    val language: Flow<String> = dataStore.data.map { it[LANGUAGE] ?: "en" }
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { it[LOGGED_IN] ?: false }
    val phoneNumber: Flow<String> = dataStore.data.map { it[PHONE] ?: "" }
    val darkMode: Flow<Boolean> = dataStore.data.map { it[DARK_MODE] ?: false }
    val largeFont: Flow<Boolean> = dataStore.data.map { it[LARGE_FONT] ?: false }
    val villageUi: Flow<Boolean> = dataStore.data.map { it[VILLAGE_UI] ?: false }
    val accessibilityMode: Flow<Boolean> = dataStore.data.map { it[ACCESSIBILITY] ?: false }
    val fcmToken: Flow<String> = dataStore.data.map { it[FCM_TOKEN] ?: "" }
    val userLat: Flow<Double> = dataStore.data.map { (it[LAT] ?: 0f).toDouble() }
    val userLng: Flow<Double> = dataStore.data.map { (it[LNG] ?: 0f).toDouble() }

    suspend fun setLanguage(lang: String) = dataStore.edit { it[LANGUAGE] = lang }
    suspend fun setLoggedIn(loggedIn: Boolean, phone: String = "") = dataStore.edit {
        it[LOGGED_IN] = loggedIn
        if (phone.isNotEmpty()) it[PHONE] = phone
    }
    suspend fun setDarkMode(enabled: Boolean) = dataStore.edit { it[DARK_MODE] = enabled }
    suspend fun setLargeFont(enabled: Boolean) = dataStore.edit { it[LARGE_FONT] = enabled }
    suspend fun setVillageUi(enabled: Boolean) = dataStore.edit { it[VILLAGE_UI] = enabled }
    suspend fun setAccessibility(enabled: Boolean) = dataStore.edit { it[ACCESSIBILITY] = enabled }
    suspend fun setFcmToken(token: String) = dataStore.edit { it[FCM_TOKEN] = token }
    suspend fun setLocation(lat: Double, lng: Double) = dataStore.edit {
        it[LAT] = lat.toFloat()
        it[LNG] = lng.toFloat()
    }

    companion object {
        private val LANGUAGE = stringPreferencesKey("language")
        private val LOGGED_IN = booleanPreferencesKey("logged_in")
        private val PHONE = stringPreferencesKey("phone")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val LARGE_FONT = booleanPreferencesKey("large_font")
        private val VILLAGE_UI = booleanPreferencesKey("village_ui")
        private val ACCESSIBILITY = booleanPreferencesKey("accessibility")
        private val FCM_TOKEN = stringPreferencesKey("fcm_token")
        private val LAT = floatPreferencesKey("lat")
        private val LNG = floatPreferencesKey("lng")
    }
}
