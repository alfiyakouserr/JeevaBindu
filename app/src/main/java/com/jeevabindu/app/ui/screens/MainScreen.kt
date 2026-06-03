package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.jeevabindu.app.navigation.MainTab
import com.jeevabindu.app.navigation.Screen
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.MainBottomBar
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(navController: NavHostController, profileViewModel: ProfileViewModel = hiltViewModel()) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Home) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                BilingualText(
                    english = "JeevaBindu",
                    kannada = "ಜೀವಬಿಂದೂ",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RedEmergency,
                    modifier = Modifier.padding(24.dp)
                )
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Home / ಮುಖಪುಟ") },
                    selected = selectedTab == MainTab.Home,
                    onClick = {
                        selectedTab = MainTab.Home
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Bloodtype, null) },
                    label = { Text("Donors / ದಾನಿಗಳು") },
                    selected = selectedTab == MainTab.Donors,
                    onClick = {
                        selectedTab = MainTab.Donors
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Notifications, null) },
                    label = { Text("Alerts / ಎಚ್ಚರಿಕೆಗಳು") },
                    selected = selectedTab == MainTab.Alerts,
                    onClick = {
                        selectedTab = MainTab.Alerts
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.SmartToy, null) },
                    label = { Text("AI Assistant / AI ಸಹಾಯಕ") },
                    selected = selectedTab == MainTab.Ai,
                    onClick = {
                        selectedTab = MainTab.Ai
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile / ಪ್ರೊಫೈಲ್") },
                    selected = selectedTab == MainTab.Profile,
                    onClick = {
                        selectedTab = MainTab.Profile
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                
                Spacer(Modifier.weight(1f))
                HorizontalDivider()
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Logout, null, tint = Color.Gray) },
                    label = { Text("Logout / ಲಾಗ್‌ಔಟ್", color = Color.Gray) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        profileViewModel.logout {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                MainBottomBar(selectedTab) { tab ->
                    selectedTab = tab
                }
            }
        ) { padding ->
            when (selectedTab) {
                MainTab.Home -> DashboardScreen(
                    modifier = Modifier.padding(padding),
                    onNavigate = { navController.navigate(it) },
                    onEmergency = { navController.navigate(Screen.EmergencyRequest.route) },
                    onDonorReg = { navController.navigate(Screen.DonorRegistration.route) },
                    onViewDonors = { selectedTab = MainTab.Donors },
                    onViewMap = { navController.navigate(Screen.NearbyDonorsMap.route) },
                    onHealth = { navController.navigate(Screen.Health.route) },
                    onChat = { selectedTab = MainTab.Ai },
                    onOpenDrawer = { scope.launch { drawerState.open() } }
                )
                MainTab.Donors -> DonorsListScreen(
                    onBack = { scope.launch { drawerState.open() } },
                    onDonorClick = { phone -> navController.navigate(Screen.DonorDetail.createRoute(phone)) },
                    modifier = Modifier.padding(padding)
                )
                MainTab.Alerts -> AlertsScreen(
                    modifier = Modifier.padding(padding),
                    onEmergency = { navController.navigate(Screen.EmergencyRequest.route) }
                )
                MainTab.Ai -> ChatScreen(modifier = Modifier.padding(padding), showBack = false)
                MainTab.Profile -> ProfileScreen(
                    modifier = Modifier.padding(padding),
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    },
                    onSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigate = { route ->
                        if (route == "alerts") selectedTab = MainTab.Alerts
                    }
                )
            }
        }
    }
}
