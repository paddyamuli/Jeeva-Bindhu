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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.EligibilityBadge
import com.pradeep.jeevabindu.components.EmergencyCard
import com.pradeep.jeevabindu.components.EmptyState
import com.pradeep.jeevabindu.components.LoadingState
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.utils.EligibilityUtils
import com.pradeep.jeevabindu.viewmodel.DonorDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorDashboardScreen(viewModel: DonorDashboardViewModel, navController: NavController) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val user = state.user
    Scaffold(topBar = { TopAppBar(title = { Text("Donor Dashboard") }) }) { padding ->
        if (state.loading) LoadingState() else LazyColumn(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard {
                    Text("Welcome ${user?.name.orEmpty()}", fontWeight = FontWeight.Bold)
                    Text("Blood group: ${user?.bloodGroup.orEmpty()}")
                    EligibilityBadge(
                        isEligible = EligibilityUtils.isEligible(user?.lastDonationDate ?: 0L),
                        daysRemaining = EligibilityUtils.daysRemaining(user?.lastDonationDate ?: 0L)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Available for emergencies")
                        Switch(checked = user?.available == true, onCheckedChange = viewModel::updateAvailability)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { navController.navigate(Routes.TRACKER) }) { Text("Tracker") }
                        Button(onClick = { navController.navigate(Routes.PROFILE) }) { Text("Profile") }
                        Button(onClick = { navController.navigate(Routes.NOTIFICATIONS) }) { Text("Alerts") }
                    }
                }
            }
            if (state.alerts.isEmpty()) {
                item { EmptyState("No nearby emergencies", "Cached alerts will appear here when matching your blood group or town.") }
            } else {
                items(state.alerts) { alert ->
                    EmergencyCard(alert) { navController.navigate(Routes.emergency(alert.id)) }
                }
            }
        }
    }
}
