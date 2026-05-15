package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.DropdownField
import com.pradeep.jeevabindu.components.EmergencyCard
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.model.BloodGroup
import com.pradeep.jeevabindu.model.EmergencyAlert
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.viewmodel.AdminDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: AdminDashboardViewModel, navController: NavController) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var blood by remember { mutableStateOf(BloodGroup.O_POSITIVE.label) }
    var units by remember { mutableStateOf("1") }
    var hospital by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var taluka by remember { mutableStateOf("") }
    var town by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hospital Dashboard") },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.logout()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0)
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text("Logout")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SectionCard(Modifier.weight(1f)) { Text("Active donors"); Text("${state.donors.size}", fontWeight = FontWeight.Bold) }
                    SectionCard(Modifier.weight(1f)) { Text("Emergencies"); Text("${state.alerts.size}", fontWeight = FontWeight.Bold) }
                }
            }
            item {
                SectionCard {
                    Text("Send emergency alert", fontWeight = FontWeight.Bold)
                    DropdownField("Blood Group Required", blood, BloodGroup.entries.map { it.label }) { blood = it }
                    OutlinedTextField(units, { units = it }, label = { Text("Units Required") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hospital, { hospital = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(contact, { contact = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(taluka, { taluka = it }, label = { Text("Taluka") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(town, { town = it }, label = { Text("Town/Panchayat") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Emergency Description") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            viewModel.createAlert(
                                EmergencyAlert(
                                    bloodGroupRequired = blood,
                                    unitsRequired = units.toIntOrNull() ?: 1,
                                    hospitalName = hospital,
                                    contactNumber = contact,
                                    taluka = taluka,
                                    town = town,
                                    description = desc
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Send Alert") }
                    state.message?.let { Text(it) }
                }
            }
            items(state.alerts) { alert ->
                EmergencyCard(alert) { navController.navigate(Routes.emergency(alert.id)) }
            }
        }
    }
}
