package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualLabel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.GreenAvailable
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.HealthViewModel
import com.jeevabindu.app.utils.EligibilityInput
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(onBack: () -> Unit, viewModel: HealthViewModel = hiltViewModel()) {
    val result by viewModel.result.collectAsState()
    
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var daysSince by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BilingualText("Donation Eligibility", "ದಾನ ಅರ್ಹತೆ", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            BilingualText(
                english = "Enter your details to check if you can donate blood today.", 
                kannada = "ನೀವು ಇಂದು ರಕ್ತದಾನ ಮಾಡಬಹುದೇ ಎಂದು ಪರೀಕ್ಷಿಸಲು ನಿಮ್ಮ ವಿವರಗಳನ್ನು ನಮೂದಿಸಿ.", 
                fontSize = 14.sp, 
                color = Color.Gray, 
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) },
                label = { BilingualLabel("Age", "ವಯಸ್ಸು") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.filter { c -> c.isDigit() }.take(3) },
                label = { BilingualLabel("Weight (kg)", "ತೂಕ (ಕೆಜಿ)") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            OutlinedTextField(
                value = daysSince,
                onValueChange = { daysSince = it.filter { c -> c.isDigit() } },
                label = { BilingualLabel("Days since last donation", "ಕೊನೆಯ ದಾನದಿಂದ ದಿನಗಳು") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                placeholder = { Text("Enter 0 if first time") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Button(
                onClick = {
                    val ageVal = age.toIntOrNull() ?: 0
                    val weightVal = weight.toIntOrNull() ?: 0
                    val daysVal = daysSince.toIntOrNull() ?: 0
                    
                    viewModel.check(
                        EligibilityInput(
                            age = ageVal, 
                            weight = weightVal,
                            daysSinceLastDonation = daysVal,
                            hasFeverOrCold = false, 
                            hasBpIssues = false,
                            onMedication = false, 
                            recentSurgery = false,
                            pregnantOrBreastfeeding = false, 
                            adequateSleep = true
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(52.dp),
                enabled = age.isNotBlank() && weight.isNotBlank() && daysSince.isNotBlank()
            ) { 
                BilingualText("Check Eligibility", "ಅರ್ಹತೆ ಪರೀಕ್ಷಿಸಿ", fontWeight = FontWeight.Bold) 
            }

            result?.let { r ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (r.eligible) GreenAvailable.copy(0.12f) else RedEmergency.copy(0.1f)
                    )
                ) {
                    Column(Modifier.padding(20.dp)) {
                        BilingualText("Eligibility Status", "ಅರ್ಹತೆ ಸ್ಥಿತಿ", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (r.eligible) "You are Eligible to Donate" else "Not Eligible Yet",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (r.eligible) GreenAvailable else RedEmergency,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        
                        if (!r.eligible) {
                            Text(r.reasons.joinToString("\n"), color = RedEmergency, fontSize = 14.sp)
                        } else {
                            val daysVal = daysSince.toIntOrNull() ?: 0
                            if (daysVal > 0) {
                                val nextCal = Calendar.getInstance().apply {
                                    add(Calendar.DAY_OF_YEAR, 90 - daysVal)
                                }
                                Text("Next interval starts on: ${nextCal.get(Calendar.DAY_OF_MONTH)}/${nextCal.get(Calendar.MONTH) + 1}/${nextCal.get(Calendar.YEAR)}")
                            }
                            Text("General Tip: Ensure you've had a good meal and rest.", color = Color.DarkGray, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}
