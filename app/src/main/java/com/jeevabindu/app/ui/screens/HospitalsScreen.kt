package com.jeevabindu.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.JeevaTopBar

private data class Hospital(val name: String, val address: String, val lat: Double, val lng: Double, val phone: String)

private val sampleHospitals = listOf(
    Hospital("Taluka General Hospital", "Main Road, Rampura", 12.9716, 77.5946, "0801234567"),
    Hospital("District Blood Bank", "Civil Hospital Campus", 12.9650, 77.6100, "0809876543"),
    Hospital("Community Health Center", "Village Square", 12.9800, 77.5800, "0805551234")
)

@Composable
fun HospitalsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.9716, 77.5946), 12f)
    }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar(stringResource(R.string.hospital_directory), onBack)
        GoogleMap(
            modifier = Modifier.fillMaxWidth().height(220.dp),
            cameraPositionState = camera
        ) {
            sampleHospitals.forEach { h ->
                Marker(state = MarkerState(position = LatLng(h.lat, h.lng)), title = h.name, snippet = h.address)
            }
        }
        LazyColumn(Modifier.padding(16.dp)) {
            items(sampleHospitals) { h ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(h.name)
                        Text(h.address)
                        Button(
                            onClick = {
                                val gmm = Uri.parse("geo:${h.lat},${h.lng}?q=${Uri.encode(h.name)}")
                                context.startActivity(Intent(Intent.ACTION_VIEW, gmm))
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) { Text("Directions") }
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${h.phone}")))
                            },
                            modifier = Modifier.padding(top = 4.dp)
                        ) { Text("Call") }
                    }
                }
            }
        }
    }
}
