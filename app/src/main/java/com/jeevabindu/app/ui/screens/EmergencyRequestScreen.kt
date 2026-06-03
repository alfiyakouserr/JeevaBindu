package com.jeevabindu.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualLabel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyRequestScreen(
    onBack: () -> Unit,
    onAlertSent: (Int) -> Unit,
    onFindDonors: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    var patient by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("O+") }
    var hospital by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("High") }
    var bloodExp by remember { mutableStateOf(false) }
    var urgencyExp by remember { mutableStateOf(false) }

    LaunchedEffect(state.actionMessage) {
        if (state.actionMessage == "Request submitted!") {
            Toast.makeText(context, "Alert Sent Successfully", Toast.LENGTH_SHORT).show()
            onAlertSent(1)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BilingualText("Emergency Blood Request", "ತುರ್ತು ರಕ್ತ ವಿನಂತಿ", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            OutlinedTextField(value = patient, onValueChange = { patient = it }, label = { BilingualLabel("Patient Name", "ರೋಗಿಯ ಹೆಸರು") }, modifier = Modifier.fillMaxWidth())
            DropdownField("Blood Group Needed", blood, listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"), bloodExp, { bloodExp = it }, onSelect = { blood = it })
            OutlinedTextField(value = hospital, onValueChange = { hospital = it }, label = { BilingualLabel("Hospital Name", "ಆಸ್ಪತ್ರೆಯ ಹೆಸರು") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { BilingualLabel("Location", "ಸ್ಥಳ") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(value = contact, onValueChange = { contact = it.filter { c -> c.isDigit() } }, label = { BilingualLabel("Contact Number", "ಸಂಪರ್ಕ ಸಂಖ್ಯೆ") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            DropdownField("Urgency Level", urgency, listOf("Normal", "High", "Critical"), urgencyExp, { urgencyExp = it }, onSelect = { urgency = it })
            
            OutlinedButton(
                onClick = onFindDonors, 
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(52.dp),
                enabled = !state.isLoading
            ) {
                BilingualText("Find Matching Donors", "ಸರಿಯಾದ ದಾನಿಗಳನ್ನು ಹುಡುಕಿ", fontWeight = FontWeight.Bold)
            }
            
            Button(
                onClick = {
                    if (patient.isNotBlank() && hospital.isNotBlank() && contact.isNotBlank()) {
                        viewModel.createEmergencyRequest(hospital, blood, 2, urgency, patient, 12.97, 77.59)
                    } else {
                        Toast.makeText(context, "Please fill all details", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedEmergency),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.NotificationsActive, null, tint = Color.White)
                    BilingualText("Send Emergency Alert", "ತುರ್ತು ಎಚ್ಚರಿಕೆ ಕಳುಹಿಸಿ", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
