package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.SearchViewModel
import com.jeevabindu.app.utils.PreferencesManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyDonorsMapScreen(
    onBack: () -> Unit,
    onDonorClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
    preferences: PreferencesManager
) {
    val state by viewModel.uiState.collectAsState()
    val userLat by preferences.userLat.collectAsState(initial = 0.0)
    val userLng by preferences.userLng.collectAsState(initial = 0.0)
    
    val userLocation = LatLng(userLat, userLng)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLocation, 12f)
    }

    // Update camera when user location is first detected
    LaunchedEffect(userLat, userLng) {
        if (userLat != 0.0) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(userLocation, 12f)
            viewModel.search("O+", 50.0) // Search nearby on start
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BilingualText("Live Donor Map", "ದಾನಿಗಳ ನಕ್ಷೆ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = true),
                uiSettings = MapUiSettings(myLocationButtonEnabled = true)
            ) {
                state.donors.forEach { donorWithDist ->
                    val donor = donorWithDist.donor
                    if (donor.latitude != 0.0) {
                        Marker(
                            state = MarkerState(position = LatLng(donor.latitude, donor.longitude)),
                            title = "${donor.fullName} (${donor.bloodGroup})",
                            snippet = "Distance: ${"%.2f".format(donorWithDist.distanceKm)} km",
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED),
                            onClick = {
                                onDonorClick(donor.phoneNumber)
                                true
                            }
                        )
                    }
                }
            }
            
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
    }
}
