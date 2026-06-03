package com.jeevabindu.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.model.DonorWithDistance
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.GreenAvailable
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.SearchViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorsListScreen(
    onBack: () -> Unit,
    onDonorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("All Groups") }
    val groups = listOf("All Groups", "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")

    LaunchedEffect(Unit) { viewModel.search("O+", 50.0) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { BilingualText("Available Donors", "ಲಭ್ಯ ದಾನಿಗಳು", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search donors...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                groups.forEach { g ->
                    FilterChip(
                        selected = selectedGroup == g,
                        onClick = {
                            selectedGroup = g
                            if (g != "All Groups") viewModel.search(g, 50.0)
                            else viewModel.search("O+", 50.0)
                        },
                        label = { Text(g) }
                    )
                }
            }
            LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                items(state.donors.filter { query.isBlank() || it.donor.fullName.contains(query, true) }) { item ->
                    DonorListCard(item, context, onDonorClick)
                }
            }
        }
    }
}

@Composable
private fun DonorListCard(donor: DonorWithDistance, context: android.content.Context, onClick: (String) -> Unit) {
    val d = donor.donor
    val last = d.lastDonationDate?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "—"
    Card(
        onClick = { onClick(d.phoneNumber) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(d.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(d.village.ifBlank { "Mysuru" }, color = Color.Gray, fontSize = 13.sp)
                    Text("Last: $last", fontSize = 12.sp, color = Color.Gray)
                }
                Box(Modifier.size(48.dp).clip(CircleShape).background(RedEmergency.copy(0.1f)), contentAlignment = Alignment.Center) {
                    Text(d.bloodGroup, fontWeight = FontWeight.Bold, color = RedEmergency)
                }
            }
            Text("Available", color = GreenAvailable, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${d.phoneNumber}"))) }) {
                    Icon(Icons.Default.Call, null, tint = GreenAvailable)
                }
                IconButton(onClick = { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${d.phoneNumber}"))) }) {
                    Icon(Icons.Default.Message, null, tint = Color(0xFF1976D2))
                }
                IconButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91${d.phoneNumber}")))
                }) {
                    Text("W", fontWeight = FontWeight.Bold, color = Color(0xFF25D366))
                }
            }
        }
    }
}
