package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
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
import com.pradeep.jeevabindu.components.SectionCard
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel, navController: NavController) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Profile") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                SectionCard {
                    Text(user?.name.orEmpty(), fontWeight = FontWeight.Bold)
                    Text("Phone: ${user?.phoneNumber.orEmpty()}")
                    Text("Role: ${user?.role.orEmpty()}")
                    Text("Blood Group: ${user?.bloodGroup.orEmpty()}")
                    Text("Age/Gender: ${user?.age ?: 0} / ${user?.gender.orEmpty()}")
                    Text("Location: ${user?.town.orEmpty()}, ${user?.taluka.orEmpty()}, ${user?.district.orEmpty()}")
                    Text("Availability: ${if (user?.available == true) "Available" else "Unavailable"}")
                    Button(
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
            }
        }
    }
}
