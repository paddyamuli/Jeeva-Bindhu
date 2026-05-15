package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.EligibilityBadge
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.utils.EligibilityUtils
import com.pradeep.jeevabindu.viewmodel.DonationTrackerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationTrackerScreen(viewModel: DonationTrackerViewModel, navController: NavController) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val lastDonation = user?.lastDonationDate ?: 0L
    Scaffold(topBar = { TopAppBar(title = { Text("Donation Tracker") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SectionCard {
                    Text("90-day eligibility tracker", fontWeight = FontWeight.Bold)
                    EligibilityBadge(EligibilityUtils.isEligible(lastDonation), EligibilityUtils.daysRemaining(lastDonation))
                    Text("Next eligible date: ${EligibilityUtils.nextEligibleDate(lastDonation)}")
                    Text("The app calculates donor readiness by adding 90 days to the last donation date.")
                }
            }
        }
    }
}
