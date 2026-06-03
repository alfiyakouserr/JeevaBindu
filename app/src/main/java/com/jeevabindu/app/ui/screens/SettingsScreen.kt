package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onQr: () -> Unit,
    onCompatibility: () -> Unit,
    onAdmin: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val camps by viewModel.camps.collectAsState()
    val context = LocalContext.current
    var langExpanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar(stringResource(R.string.settings), onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            DropdownField(
                stringResource(R.string.change_language),
                state.language,
                listOf("en", "kn", "hi"),
                langExpanded,
                { langExpanded = it },
                onSelect = { viewModel.setLanguage(context, it) }
            )
            SettingSwitch("Dark Mode", state.darkMode) { viewModel.setDarkMode(it) }
            SettingSwitch("Large Font", state.largeFont) { viewModel.setLargeFont(it) }
            SettingSwitch("Village-Friendly UI", state.villageUi) { viewModel.setVillageUi(it) }
            SettingSwitch("Accessibility Mode", state.accessibility) { viewModel.setAccessibility(it) }
            Button(onQr, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("QR Donor ID Card") }
            Button(onCompatibility, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Blood Compatibility Checker") }
            Button(onAdmin, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Admin Panel") }
            Text("Nearby Blood Camps", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            camps.forEach { camp ->
                Text("${camp.name} — ${camp.address} (${camp.date})", modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChecked)
    }
}
