package com.jeevabindu.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeevabindu.app.ui.components.JeevaTopBar
import com.jeevabindu.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val requests by viewModel.requests.collectAsState()
    val message by viewModel.message.collectAsState()
    var donorPhone by remember { mutableStateOf("") }
    var announcement by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        JeevaTopBar("Admin Panel", onBack)
        Column(Modifier.padding(16.dp)) {
            message?.let { Text(it, modifier = Modifier.padding(bottom = 8.dp)) }
            OutlinedTextField(donorPhone, { donorPhone = it }, label = { Text("Donor Phone") }, modifier = Modifier.fillMaxWidth())
            Button({ viewModel.verifyDonor(donorPhone) }, Modifier.padding(top = 8.dp)) { Text("Verify Donor") }
            OutlinedTextField(announcement, { announcement = it }, label = { Text("Announcement") }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
            Button({ viewModel.announce(announcement) }) { Text("Send Announcement") }
        }
        LazyColumn(Modifier.padding(16.dp)) {
            items(requests) { req ->
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text("${req.hospitalName} — ${req.requiredBloodGroup} (${req.urgencyLevel})")
                    Button({ viewModel.removeRequest(req.requestId) }) { Text("Remove Fake Request") }
                }
            }
        }
    }
}
