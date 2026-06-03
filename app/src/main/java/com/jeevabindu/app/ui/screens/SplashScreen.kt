package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.components.JeevaLogo
import com.jeevabindu.app.ui.theme.RedEmergency
import com.jeevabindu.app.ui.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: (loggedIn: Boolean, needsRegistration: Boolean) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val loggedIn by viewModel.isLoggedIn.collectAsState()

    LaunchedEffect(loggedIn) {
        delay(2200)
        onFinished(loggedIn, false)
    }

    Box(
        Modifier.fillMaxSize().background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            JeevaLogo(size = 140.dp)
            Text(
                "Jeeva-Bindu",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = RedEmergency,
                modifier = Modifier.padding(top = 24.dp)
            )
            BilingualText(
                english = "Rapid Blood Donor Assistance System",
                kannada = "ತ್ವರಿತ ರಕ್ತ ದಾನಿ ಸಹಾಯ ವ್ಯವಸ್ಥೆ",
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 14.sp,
                color = Color.DarkGray
            )
            Text(
                "♥ ♥ ♥ ♥ ♥ ♥ ♥ ♥ ♥",
                color = RedEmergency.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 48.dp)
            )
            BilingualText(
                english = "Saving Lives, Together",
                kannada = "ಒಟ್ಟಾಗಿ ಜೀವ ಉಳಿಸೋಣ",
                fontWeight = FontWeight.SemiBold,
                color = RedEmergency,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
