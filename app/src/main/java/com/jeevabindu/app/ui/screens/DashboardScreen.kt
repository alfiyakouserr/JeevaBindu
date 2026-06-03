package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.GreenAvailable
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.ProfileViewModel
import com.jeevabindu.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit,
    onEmergency: () -> Unit,
    onDonorReg: () -> Unit,
    onViewDonors: () -> Unit,
    onViewMap: () -> Unit,
    onHealth: () -> Unit,
    onChat: () -> Unit,
    onOpenDrawer: () -> Unit,
    profileViewModel: ProfileViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val user by profileViewModel.user.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()
    
    val name = user?.fullName?.split(" ")?.firstOrNull() ?: "User"
    val blood = user?.bloodGroup ?: "--"
    val activeRequests = homeState.requests.size

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { 
                    BilingualText(
                        english = "JeevaBindu",
                        kannada = "ಜೀವಬಿಂದೂ",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = { IconButton(onClick = onOpenDrawer) { Icon(Icons.Default.Menu, null, tint = Color.White) } },
                actions = { IconButton(onClick = { onNavigate("alerts") }) { Icon(Icons.Default.Notifications, null, tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RedEmergency)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            Box(Modifier.fillMaxWidth().background(RedEmergency).padding(horizontal = 16.dp, vertical = 12.dp)) {
                BilingualText(
                    english = "Hello, $name",
                    kannada = "ನಮಸ್ಕಾರ, $name",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Stats Row
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(
                    titleEn = "Blood Group",
                    titleKn = "ರಕ್ತ ಗುಂಪು",
                    value = blood,
                    valueColor = RedEmergency,
                    modifier = Modifier.width(140.dp)
                )
                StatusCard(
                    titleEn = "Live Alerts",
                    titleKn = "ಸಕ್ರಿಯ ಎಚ್ಚರಿಕೆ",
                    value = activeRequests.toString(),
                    valueColor = if (activeRequests > 0) RedEmergency else Color.Gray,
                    modifier = Modifier.width(140.dp)
                )
                StatusCard(
                    titleEn = "Donor Status",
                    titleKn = "ದಾನಿ ಸ್ಥಿತಿ",
                    value = if (user?.userRole == "Donor") "Regd" else "No",
                    valueKn = if (user?.userRole == "Donor") "ನೋಂದಾಯಿತ" else "ಇಲ್ಲ",
                    valueColor = if (user?.userRole == "Donor") GreenAvailable else Color.Gray,
                    showCheck = user?.userRole == "Donor",
                    modifier = Modifier.width(140.dp)
                )
            }

            Card(
                onClick = onEmergency,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = RedEmergency)
            ) {
                Row(
                    Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(36.dp))
                    BilingualText(
                        english = "Request Blood Emergency",
                        kannada = "ರಕ್ತ ವಿನಂತಿ (ತುರ್ತು)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                }
            }

            Text(
                "Quick Actions",
                modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAction(Icons.Default.PersonAdd, "Register Donor", "ದಾನಿ ನೋಂದಣಿ", Color(0xFF388E3C), onDonorReg, Modifier.weight(1f))
                QuickAction(Icons.Default.People, "View Donors", "ದಾನಿಗಳನ್ನು ನೋಡಿ", Color(0xFF7B1FA2), onViewDonors, Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAction(Icons.Default.Map, "Live Map", "ದಾನಿಗಳ ನಕ್ಷೆ", Color(0xFF1976D2), onViewMap, Modifier.weight(1f))
                QuickAction(Icons.Default.SmartToy, "AI Assistant", "AI ಸಹಾಯಕ", Color(0xFFE91E63), onChat, Modifier.weight(1f))
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 0.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAction(Icons.Default.CheckCircle, "Eligibility", "ಅರ್ಹತೆ ಪರೀಕ್ಷೆ", Color(0xFF00897B), onHealth, Modifier.weight(1f))
                Spacer(Modifier.weight(1f)) // Placeholder for balance
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusCard(
    titleEn: String,
    titleKn: String,
    value: String,
    valueKn: String = value,
    valueColor: Color,
    showCheck: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(modifier, shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(12.dp)) {
            BilingualText(titleEn, titleKn, fontSize = 11.sp, color = Color.Gray)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                if (!showCheck) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(valueColor.copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(value, fontWeight = FontWeight.Bold, color = valueColor, fontSize = 16.sp)
                    }
                } else {
                    Icon(Icons.Default.CheckCircle, null, tint = valueColor, modifier = Modifier.size(24.dp))
                    BilingualText(value, valueKn, fontWeight = FontWeight.Bold, color = valueColor, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: ImageVector,
    en: String,
    kn: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(32.dp))
            BilingualText(en, kn, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
