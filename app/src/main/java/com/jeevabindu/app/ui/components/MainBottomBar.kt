package com.jeevabindu.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.jeevabindu.app.navigation.MainTab

data class BottomNavItem(
    val tab: MainTab,
    val labelEn: String,
    val labelKn: String,
    val icon: ImageVector
)

private val items = listOf(
    BottomNavItem(MainTab.Home, "Home", "ಮುಖಪುಟ", Icons.Default.Home),
    BottomNavItem(MainTab.Donors, "Donors", "ದಾನಿಗಳು", Icons.Default.People),
    BottomNavItem(MainTab.Alerts, "Alerts", "ಎಚ್ಚರಿಕೆಗಳು", Icons.Default.Notifications),
    BottomNavItem(MainTab.Ai, "AI Assistant", "AI ಸಹಾಯಕ", Icons.Default.SmartToy),
    BottomNavItem(MainTab.Profile, "Profile", "ಪ್ರೊಫೈಲ್", Icons.Default.Person)
)

@Composable
fun MainBottomBar(selected: MainTab, onSelect: (MainTab) -> Unit) {
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = selected == item.tab,
                onClick = { onSelect(item.tab) },
                icon = { Icon(item.icon, contentDescription = item.labelEn) },
                label = { Text("${item.labelEn}") }
            )
        }
    }
}
