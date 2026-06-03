package com.jeevabindu.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.R
import com.jeevabindu.app.ui.components.DropdownField
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.ui.viewmodel.HomeViewModel

@Composable
fun CreateRequestScreen(onBack: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var hospital by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("O+") }
    var urgency by remember { mutableStateOf("Urgent") }
    var units by remember { mutableStateOf("2") }
    var condition by remember { mutableStateOf("") }
    var bloodExp by remember { mutableStateOf(false) }
    var urgencyExp by remember { mutableStateOf(false) }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar(stringResource(R.string.emergency_alert), onBack)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            OutlinedTextField(hospital, { hospital = it }, label = { Text(stringResource(R.string.hospital_name)) }, modifier = Modifier.fillMaxWidth())
            DropdownField(stringResource(R.string.blood_group), blood, listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"), bloodExp, { bloodExp = it }, onSelect = { blood = it })
            DropdownField(stringResource(R.string.urgency_level), urgency, listOf("Normal", "Urgent", "Critical"), urgencyExp, { urgencyExp = it }, onSelect = { urgency = it })
            OutlinedTextField(units, { units = it.filter { c -> c.isDigit() } }, label = { Text(stringResource(R.string.required_units)) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(condition, { condition = it }, label = { Text(stringResource(R.string.patient_condition)) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Button(
                onClick = {
                    viewModel.createEmergencyRequest(
                        hospital, blood, units.toIntOrNull() ?: 1, urgency, condition, 12.97, 77.59
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) { Text(stringResource(R.string.submit_request)) }
        }
    }
}
