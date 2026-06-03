package com.jeevabindu.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.DonorCard
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBack: () -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var blood by remember { mutableStateOf("O+") }
    var expanded by remember { mutableStateOf(false) }
    var radius by remember { mutableStateOf(25f) }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar(stringResource(R.string.search_donors), onBack)
        Column(Modifier.padding(16.dp)) {
            Text("Search Nearby Donors", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            DropdownField("Blood Group", blood, listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"), expanded, { expanded = it }, onSelect = { blood = it })
            Text("Radius: ${radius.toInt()} km", modifier = Modifier.padding(top = 8.dp))
            Slider(radius, { radius = it }, valueRange = 5f..50f, modifier = Modifier.fillMaxWidth())
            Button({ viewModel.search(blood, radius.toDouble()) }, Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("SEARCH")
            }
            Text("Found: ${state.totalFound} donors", modifier = Modifier.padding(top = 8.dp))
            if (state.isLoading) CircularProgressIndicator()
        }
        LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(state.donors) { donor ->
                DonorCard(
                    donor,
                    onCall = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${donor.donor.phoneNumber}")))
                    },
                    onImComing = { viewModel.imComing(null, donor.donor.phoneNumber) }
                )
            }
        }
    }
}
