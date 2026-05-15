package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.pradeep.jeevabindu.components.EmptyState
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.viewmodel.NotificationsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel, navController: NavController) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Notifications") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (notifications.isEmpty()) {
                item { EmptyState("No notifications", "Emergency notifications and cached alert records appear here.") }
            } else {
                items(notifications) {
                    SectionCard {
                        Text(it.title, fontWeight = FontWeight.Bold)
                        Text(it.body)
                    }
                }
            }
        }
    }
}
