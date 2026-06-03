package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualLabel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.JeevaLogo
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoggedIn) { 
        if (state.isLoggedIn) onLoggedIn() 
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        JeevaLogo(size = 80.dp)
        BilingualText(
            english = "Welcome Back",
            kannada = "ಮತ್ತೆ ಸ್ವಾಗತ",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Spacer(Modifier.height(24.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; viewModel.clearError() },
            label = { BilingualLabel("Email", "ಇಮೇಲ್") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; viewModel.clearError() },
            label = { BilingualLabel("Password", "ಪಾಸ್‌ವರ್ಡ್") },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            },
            singleLine = true
        )
        
        TextButton(
            onClick = { if (email.isNotBlank()) viewModel.forgotPassword(email) },
            modifier = Modifier.align(Alignment.End)
        ) {
            BilingualText("Forgot Password?", "ಪಾಸ್‌ವರ್ಡ್ ಮರೆತಿರಾ?", color = Color(0xFF1976D2), fontSize = 13.sp)
        }
        
        Button(
            onClick = { viewModel.loginWithEmail(email.trim(), password) },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedEmergency),
            enabled = email.isNotBlank() && password.length >= 6 && !state.isLoading
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.height(24.dp))
            } else {
                BilingualText("Login", "ಲಾಗಿನ್", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        BilingualText("Don't have an account?", "ಖಾತೆ ಇಲ್ಲವೇ?", fontSize = 13.sp)
        OutlinedButton(
            onClick = { viewModel.clearError(); onRegister() },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RedEmergency)
        ) {
            BilingualText("Create Account", "ಖಾತೆ ರಚಿಸಿ", fontWeight = FontWeight.Bold)
        }

        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
