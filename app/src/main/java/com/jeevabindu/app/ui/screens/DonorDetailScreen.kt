package com.jeevabindu.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.GreenAvailable
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDetailScreen(phone: String, onBack: () -> Unit, viewModel: SearchViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val donor = state.donors.find { it.donor.phoneNumber == phone }?.donor
    val context = LocalContext.current
    val initials = donor?.fullName?.split(" ")?.mapNotNull { it.firstOrNull()?.uppercaseChar() }?.take(2)?.joinToString("") ?: "RB"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(80.dp).clip(CircleShape).background(RedEmergency.copy(0.15f)), contentAlignment = Alignment.Center) {
                Text(initials, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = RedEmergency)
            }
            Text(donor?.fullName ?: "Ramesh B.", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
            Text("Blood Group: ${donor?.bloodGroup ?: "O+"}", color = RedEmergency, fontWeight = FontWeight.SemiBold)
            Text("Status: Available", color = GreenAvailable, modifier = Modifier.padding(top = 4.dp))
            Text("Phone: ${donor?.phoneNumber ?: phone}", modifier = Modifier.padding(top = 16.dp))
            Text("Location: ${donor?.village ?: "Mysuru"}", color = Color.Gray)
            Button(
                onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) },
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenAvailable)
            ) { BilingualText("Call", "ಕರೆ ಮಾಡಿ", color = Color.White, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone"))) },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
            ) { BilingualText("SMS", "ಸಂದೇಶ ಕಳುಹಿಸಿ", color = Color.White, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/91$phone"))) },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
            ) { BilingualText("WhatsApp", "ವಾಟ್ಸಾಪ್", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}
