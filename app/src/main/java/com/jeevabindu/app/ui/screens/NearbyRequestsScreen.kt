package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.EmergencyRequestCard
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.ui.viewmodel.HomeViewModel

@Composable
fun NearbyRequestsScreen(onBack: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val lat = remember { 12.97 }
    val lng = remember { 77.59 }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar(stringResource(R.string.nearby_donors), onBack)
        LazyColumn(Modifier.padding(16.dp)) {
            items(state.requests) { req ->
                EmergencyRequestCard(req, lat, lng, { viewModel.respondToRequest(req.requestId) })
            }
        }
    }
}
