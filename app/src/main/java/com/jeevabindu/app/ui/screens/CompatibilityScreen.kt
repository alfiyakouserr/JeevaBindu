package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.utils.BloodCompatibility

@Composable
fun CompatibilityScreen(onBack: () -> Unit) {
    var recipient by remember { mutableStateOf("A+") }
    var donor by remember { mutableStateOf("O+") }
    var recExp by remember { mutableStateOf(false) }
    var donExp by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Boolean?>(null) }
    val groups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar("Blood Compatibility", onBack)
        Column(Modifier.padding(16.dp)) {
            DropdownField("Recipient", recipient, groups, recExp, { recExp = it }, onSelect = { recipient = it })
            DropdownField("Donor", donor, groups, donExp, { donExp = it }, onSelect = { donor = it })
            Button({ result = BloodCompatibility.isCompatible(recipient, donor) }, Modifier.padding(top = 16.dp)) {
                Text("Check")
            }
            result?.let {
                Text(
                    if (it) "Compatible ✓" else "Not Compatible ✗",
                    style = MaterialTheme.typography.headlineSmall,
                    color = if (it) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text("Can receive from: ${BloodCompatibility.compatibleDonors(recipient).joinToString()}", modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
