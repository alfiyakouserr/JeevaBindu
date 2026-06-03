package com.jeevabindu.app.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.ui.components.BilingualLabel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorRegistrationScreen(
    onBack: () -> Unit, 
    onDone: () -> Unit, 
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("O+") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var lastDonation by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf("Available") }
    
    var bloodExp by remember { mutableStateOf(false) }
    var availExp by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BilingualText("Donor Registration", "ದಾನಿ ನೋಂದಣಿ", fontWeight = FontWeight.Bold) },
                navigationIcon = { 
                    IconButton(onClick = onBack) { 
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") 
                    } 
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name, 
                onValueChange = { name = it }, 
                label = { BilingualLabel("Full Name", "ಪೂರ್ಣ ಹೆಸರು") }, 
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = age, 
                onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) }, 
                label = { BilingualLabel("Age", "ವಯಸ್ಸು") }, 
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            
            DropdownField(
                label = "Blood Group / ರಕ್ತ ಗುಂಪು", 
                value = blood, 
                options = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"), 
                expanded = bloodExp, 
                onExpanded = { bloodExp = it }, 
                onSelect = { blood = it }
            )
            
            OutlinedTextField(
                value = phone, 
                onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) }, 
                label = { BilingualLabel("Phone Number", "ಫೋನ್ ಸಂಖ್ಯೆ") }, 
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                prefix = { Text("+91 ", style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)) },
                singleLine = true
            )
            
            OutlinedTextField(
                value = location, 
                onValueChange = { location = it }, 
                label = { BilingualLabel("Location", "ಸ್ಥಳ") }, 
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
                singleLine = true
            )
            
            OutlinedTextField(
                value = lastDonation, 
                onValueChange = { lastDonation = it }, 
                label = { BilingualLabel("Last Donation Date (Optional)", "ಕೊನೆಯ ದಾನ ದಿನಾಂಕ") }, 
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
                placeholder = { Text("DD/MM/YYYY") },
                singleLine = true
            )
            
            DropdownField(
                label = "Availability / ಲಬ್ಯತೆ", 
                value = availability, 
                options = listOf("Available", "Not Available"), 
                expanded = availExp, 
                onExpanded = { availExp = it },
                onSelect = { availability = it }
            )
            
            Button(
                onClick = {
                    if (phone.length == 10) {
                        viewModel.updateDonorProfile(
                            UserEntity(
                                phoneNumber = phone,
                                fullName = name,
                                age = age.toIntOrNull() ?: 18,
                                bloodGroup = blood,
                                village = location,
                                availabilityStatus = availability == "Available",
                                userRole = "Donor",
                                lastDonationDate = null
                            ),
                            onDone = onDone
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedEmergency),
                enabled = !state.isLoading && name.isNotBlank() && phone.length == 10
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    BilingualText("Register as Donor", "ದಾನಿಯಾಗಿ ನೋಂದಾಯಿಸಿ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            
            state.error?.let {
                Text(
                    text = it, 
                    color = MaterialTheme.colorScheme.error, 
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
