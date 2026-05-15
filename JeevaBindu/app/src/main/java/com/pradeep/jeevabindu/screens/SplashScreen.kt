package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.model.UserRole
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(viewModel: SplashViewModel, navController: NavController) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    LaunchedEffect(user) {
        delay(900)
        val route = when (user?.role) {
            UserRole.ADMIN.name -> Routes.ADMIN
            UserRole.DONOR.name -> Routes.DONOR
            else -> Routes.LOGIN
        }
        navController.navigate(route) { popUpTo(Routes.SPLASH) { inclusive = true } }
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Jeeva-Bindu", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text("Rapid blood donor response")
    }
}
