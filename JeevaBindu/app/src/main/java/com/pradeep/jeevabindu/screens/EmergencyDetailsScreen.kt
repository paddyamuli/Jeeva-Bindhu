package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.ui.theme.EmergencyRed
import com.pradeep.jeevabindu.viewmodel.EmergencyDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyDetailsScreen(alertId: String, viewModel: EmergencyDetailsViewModel, navController: NavController) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(alertId) { viewModel.load(alertId) }
    Scaffold(topBar = { TopAppBar(title = { Text("Emergency Details") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SectionCard {
                    val alert = state.alert
                    Text("${alert?.bloodGroupRequired.orEmpty()} Blood Needed", color = EmergencyRed, fontWeight = FontWeight.Bold)
                    Text(alert?.hospitalName.orEmpty())
                    Text("${alert?.town.orEmpty()}, ${alert?.taluka.orEmpty()}")
                    Text("Contact: ${alert?.contactNumber.orEmpty()}")
                    Text(alert?.description.orEmpty())
                    Text("${state.responses.size} donors already responding")
                    Button(onClick = viewModel::imComing, enabled = !state.responding) {
                        Text(if (state.responding) "You are responding" else "I'm Coming")
                    }
                }
            }
            items(state.responses) {
                SectionCard {
                    Text(it.donorName, fontWeight = FontWeight.Bold)
                    Text("${it.bloodGroup} - ${it.town}")
                    Text(it.phoneNumber)
                }
            }
        }
    }
}
