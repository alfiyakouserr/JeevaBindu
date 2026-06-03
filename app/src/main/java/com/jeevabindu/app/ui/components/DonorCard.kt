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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeevabindu.app.R
import com.jeevabindu.app.model.DonorWithDistance
import com.jeevabindu.app.ui.theme.GreenAvailable
import com.jeevabindu.app.utils.DistanceUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DonorCard(
    donor: DonorWithDistance,
    onCall: () -> Unit,
    onImComing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val d = donor.donor
    val lastDonation = d.lastDonationDate?.let {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
    } ?: "Never"

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text(d.fullName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    d.bloodGroup,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                if (d.availabilityStatus) stringResource(R.string.ready_to_donate) else stringResource(R.string.recovery_period),
                color = if (d.availabilityStatus) GreenAvailable else MaterialTheme.colorScheme.error
            )
            Text("📍 ${DistanceUtils.formatDistance(donor.distanceKm)} • ${d.village}")
            Text("${stringResource(R.string.last_donation_date)}: $lastDonation")
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                    Text("Call")
                }
                Button(onClick = onImComing, modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                    Text(stringResource(R.string.i_am_coming))
                }
            }
        }
    }
}
