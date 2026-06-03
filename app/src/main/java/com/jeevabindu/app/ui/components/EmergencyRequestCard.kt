package com.jeevabindu.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeevabindu.app.R
import com.jeevabindu.app.data.local.EmergencyRequestEntity
import com.jeevabindu.app.utils.DistanceUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EmergencyRequestCard(
    request: EmergencyRequestEntity,
    userLat: Double,
    userLng: Double,
    onRespond: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distance = DistanceUtils.formatDistance(
        DistanceUtils.haversineKm(userLat, userLng, request.latitude, request.longitude)
    )
    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(request.timestamp))

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    request.requiredBloodGroup,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                UrgencyBadge(request.urgencyLevel)
            }
            Text(request.hospitalName, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            Text("$distance • $time", style = MaterialTheme.typography.bodyMedium)
            Text(
                "${request.respondingDonorsCount} responding",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
            Button(onClick = onRespond, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(stringResource(R.string.i_am_coming))
            }
        }
    }
}
