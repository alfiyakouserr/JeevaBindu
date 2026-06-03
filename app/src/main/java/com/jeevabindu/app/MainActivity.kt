package com.jeevabindu.app

import android.Manifest
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.location.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.firebase.messaging.FirebaseMessaging
import com.jeevabindu.app.data.repository.FirestoreRepository
import com.jeevabindu.app.navigation.JeevaBinduNavGraph
import com.jeevabindu.app.navigation.Screen
import com.jeevabindu.app.ui.theme.JeevaBinduTheme
import com.jeevabindu.app.utils.PreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferences: PreferencesManager
    @Inject lateinit var firestoreRepository: FirestoreRepository
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    @OptIn(ExperimentalPermissionsApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            CoroutineScope(Dispatchers.IO).launch { preferences.setFcmToken(token) }
        }

        setContent {
            val darkMode by preferences.darkMode.collectAsState(initial = false)
            val largeFont by preferences.largeFont.collectAsState(initial = false)
            val permissions = rememberMultiplePermissionsState(
                listOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            )
            
            androidx.compose.runtime.LaunchedEffect(permissions.allPermissionsGranted) {
                if (permissions.allPermissionsGranted) {
                    startLocationUpdates()
                } else {
                    permissions.launchMultiplePermissionRequest()
                }
            }

            JeevaBinduTheme(darkTheme = darkMode, largeFont = largeFont) {
                Surface(Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    JeevaBinduNavGraph(
                        navController = navController, 
                        startDestination = Screen.Splash.route,
                        preferences = preferences
                    )
                }
            }
        }
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 30000) // 30 seconds
            .setMinUpdateDistanceMeters(50f)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        result.lastLocation?.let { location ->
                            syncLocationToFirebase(location.latitude, location.longitude)
                        }
                    }
                },
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e("MainActivity", "Location permission missing", e)
        }
    }

    private fun syncLocationToFirebase(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            val phone = preferences.phoneNumber.first()
            if (phone.isNotEmpty()) {
                preferences.setLocation(lat, lng)
                firestoreRepository.updateUserLocation(phone, lat, lng)
                Log.d("MainActivity", "Live Location Synced: $lat, $lng")
            }
        }
    }
}
