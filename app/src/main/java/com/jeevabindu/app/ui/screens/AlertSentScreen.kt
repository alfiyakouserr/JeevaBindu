package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeevabindu.app.ui.components.BilingualText
import com.jeevabindu.app.ui.theme.RedEmergency

@Composable
fun AlertSentScreen(
    donorCount: Int,
    onViewDonors: () -> Unit,
    onHome: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxWidth().background(RedEmergency).padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BilingualText(
                    english = "Emergency Alert Sent!",
                    kannada = "ತುರ್ತು ಎಚ್ಚರಿಕೆ ಕಳುಹಿಸಲಾಗಿದೆ!",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Box(
                    Modifier.padding(top = 24.dp).size(80.dp).clip(CircleShape).background(Color.White.copy(0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🩸", fontSize = 40.sp)
                }
            }
        }
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Alert has been sent to $donorCount matching donors in your area.",
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 24.dp),
                fontSize = 16.sp
            )
            Button(
                onClick = onViewDonors,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RedEmergency)
            ) {
                BilingualText("View Matching Donors", "ಹೊಂದುವ ದಾನಿಗಳನ್ನು ನೋಡಿ", color = Color.White, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onHome,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp)
            ) {
                BilingualText("Go to Home", "ಮುಖಪುಟಕ್ಕೆ ಹೋಗಿ", fontWeight = FontWeight.Bold, color = RedEmergency)
            }
        }
    }
}
