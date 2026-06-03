package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.ProfileViewModel
import com.jeevabindu.app.utils.QRUtils

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
    onSettings: () -> Unit,
    onNavigate: (String) -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val user by viewModel.user.collectAsState()
    var showDonorCard by remember { mutableStateOf(false) }
    
    val name = user?.fullName ?: "User"
    val blood = user?.bloodGroup ?: "--"

    if (showDonorCard && user != null) {
        DonorCardDialog(user = user!!, onDismiss = { showDonorCard = false })
    }

    Scaffold(modifier = modifier) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(RedEmergency)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Text(
                        name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        "Blood Group: $blood",
                        color = Color.White.copy(0.9f),
                        fontSize = 16.sp
                    )
                }
            }
            
            // Donor ID Card Section
            Card(
                onClick = { showDonorCard = true },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContactPage, null, tint = RedEmergency, modifier = Modifier.size(32.dp))
                    Column(Modifier.padding(start = 16.dp).weight(1f)) {
                        BilingualText("Digital Donor ID", "ಡಿಜಿಟಲ್ ದಾನಿ ಗುರುತಿನ ಚೀಟಿ", fontWeight = FontWeight.Bold)
                        Text("Show this at blood camps", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            ProfileMenuItem(Icons.Default.Person, "Edit Profile", "ಪ್ರೊಫೈಲ್ ತಿದ್ದಿ") { }
            ProfileMenuItem(Icons.Default.History, "Donation History", "ದಾನದ ಇತಿಹಾಸ") { }
            ProfileMenuItem(Icons.Default.Warning, "Emergency Requests", "ತುರ್ತು ವಿನಂತಿಗಳು") {
                onNavigate("alerts")
            }
            ProfileMenuItem(Icons.Default.Settings, "Settings", "ಸೆಟ್ಟಿಂಗ್‌ಗಳು", onSettings)
            ProfileMenuItem(Icons.Default.Help, "Help & Support", "ಸಹಾಯ ಮತ್ತು ಬೆಂಬಲ") { }
            
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            
            Button(
                onClick = { viewModel.logout(onLogout) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedEmergency)
            ) {
                BilingualText("Logout", "ಲಾಗ್‌ಔಟ್", color = Color.White, fontWeight = FontWeight.Bold)
            }
            
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun DonorCardDialog(user: UserEntity, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BilingualText("JeevaBindu Donor ID", "ಜೀವಬಿಂದೂ ದಾನಿ ಗುರುತು", color = RedEmergency, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(16.dp))
                
                val qrBitmap = remember { QRUtils.generateDonorQR(user.phoneNumber, user.bloodGroup) }
                qrBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier.size(180.dp)
                    )
                }
                
                Spacer(Modifier.height(16.dp))
                Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("+91 ${user.phoneNumber}", color = Color.Gray)
                
                Row(Modifier.padding(top = 16.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("BLOOD GROUP", fontSize = 10.sp, color = Color.Gray)
                        Text(user.bloodGroup, fontWeight = FontWeight.Bold, color = RedEmergency, fontSize = 24.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text("ROLE", fontSize = 10.sp, color = Color.Gray)
                        Text(user.userRole, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = RedEmergency)) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(icon: ImageVector, en: String, kn: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = RedEmergency, modifier = Modifier.size(24.dp))
        BilingualText(en, kn, modifier = Modifier.padding(start = 20.dp).weight(1f), fontSize = 16.sp)
    }
}
