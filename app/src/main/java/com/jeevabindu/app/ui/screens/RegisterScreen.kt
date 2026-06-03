package com.jeevabindu.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.data.local.UserEntity
import com.jeevabindu.app.ui.components.BilingualLabel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.AuthViewModel
import com.jeevabindu.app.ui.viewmodel.AuthUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as Activity
    
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var blood by remember { mutableStateOf("O+") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var bloodExp by remember { mutableStateOf(false) }

    val callbacks = remember { viewModel.createCallbacks(activity) }

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) {
            onRegistered()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { BilingualText("Create Account", "ಖಾತೆ ರಚಿಸಿ", fontWeight = FontWeight.Bold) },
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
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!state.otpSent) {
                OutlinedTextField(
                    value = name, 
                    onValueChange = { name = it; viewModel.clearError() }, 
                    label = { BilingualLabel("Full Name", "ಪೂರ್ಣ ಹೆಸರು") }, 
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = age, 
                        onValueChange = { input: String -> age = input.filter { char: Char -> char.isDigit() }.take(2) }, 
                        label = { BilingualLabel("Age", "ವಯಸ್ಸು") }, 
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    
                    Column(Modifier.weight(2f).padding(start = 16.dp)) {
                        BilingualText("Gender", "ಲಿಂಗ", fontSize = 12.sp, color = Color.Gray)
                        Row(Modifier.selectableGroup()) {
                            listOf("Male", "Female").forEach { text ->
                                Row(
                                    Modifier.selectable(
                                        selected = (gender == text),
                                        onClick = { gender = text },
                                        role = Role.RadioButton
                                    ).padding(horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = (gender == text), onClick = null)
                                    Text(text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                
                DropdownField(
                    "Blood Group / ರಕ್ತ ಗುಂಪು", 
                    blood, 
                    listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"), 
                    bloodExp, 
                    { bloodExp = it }, 
                    onSelect = { blood = it }
                )
                
                OutlinedTextField(
                    value = phone, 
                    onValueChange = { input: String -> phone = input.filter { char: Char -> char.isDigit() }.take(10) }, 
                    label = { BilingualLabel("Phone Number", "ಫೋನ್ ಸಂಖ್ಯೆ") }, 
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    prefix = { Text("+91 ") },
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = email, 
                    onValueChange = { email = it; viewModel.clearError() }, 
                    label = { BilingualLabel("Email", "ಇಮೇಲ್") }, 
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp), 
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = location, 
                    onValueChange = { location = it; viewModel.clearError() }, 
                    label = { BilingualLabel("Location (Village/City)", "ಸ್ಥಳ") }, 
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { BilingualLabel("Password", "ಪಾಸ್‌ವರ್ಡ್") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { BilingualLabel("Confirm Password", "ಪಾಸ್‌ವರ್ಡ್ ಖಚಿತಪಡಿಸಿ") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true
                )
                
                Spacer(Modifier.height(24.dp))
                
                Button(
                    onClick = { viewModel.sendOtp("+91$phone", activity, callbacks) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedEmergency),
                    enabled = name.isNotBlank() && phone.length == 10 && location.isNotBlank() && 
                              password.length >= 6 && password == confirmPassword && !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
                    } else {
                        BilingualText("Verify Phone & Register", "ಫೋನ್ ಪರಿಶೀಲಿಸಿ ಮತ್ತು ನೋಂದಾಯಿಸಿ", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                BilingualText(
                    english = "Enter OTP sent to +91 $phone",
                    kannada = "OTP ನಮೂದಿಸಿ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = otp,
                    onValueChange = { input: String -> if (input.length <= 6) otp = input.filter { char: Char -> char.isDigit() } },
                    label = { BilingualLabel("OTP Code", "OTP ಕೋಡ್") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.verifyOtpAndRegister(
                            otp,
                            UserEntity(
                                phoneNumber = phone,
                                email = email.trim(),
                                fullName = name,
                                age = age.toIntOrNull() ?: 0,
                                gender = gender,
                                bloodGroup = blood,
                                village = location,
                                userRole = "Donor",
                                availabilityStatus = true
                            ),
                            password
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedEmergency),
                    enabled = otp.length == 6 && !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
                    } else {
                        BilingualText("Verify & Complete", "ಪರಿಶೀಲಿಸಿ ಮತ್ತು ಪೂರ್ಣಗೊಳಿಸಿ", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(onClick = { viewModel.resetOtpState() }) {
                    BilingualText("Change Details", "ವಿವರಗಳನ್ನು ಬದಲಾಯಿಸಿ", fontSize = 14.sp)
                }
            }
            
            state.error?.let { 
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp)) 
            }
        }
    }
}
