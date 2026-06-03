package com.jeevabindu.app.ui.screens

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.jeevabindu.app.ui.components.JeevaTopBar

@Composable
fun QrDonorCardScreen(onBack: () -> Unit) {
    val payload = "JEEVABINDU:DONOR:DEMO001:O+:VERIFIED"
    val bitmap = remember { generateQr(payload) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        JeevaTopBar("Donor ID Card", onBack)
        Text("JeevaBindu Donor ID", modifier = Modifier.padding(16.dp))
        bitmap?.let {
            Image(it.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(240.dp))
        }
        Text(payload, modifier = Modifier.padding(16.dp))
    }
}

private fun generateQr(content: String): Bitmap? = try {
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512)
    Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565).apply {
        for (x in 0 until 512) for (y in 0 until 512) {
            setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }
} catch (_: Exception) { null }
