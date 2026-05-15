package com.pradeep.jeevabindu.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pradeep.jeevabindu.data.AppContainer
import com.pradeep.jeevabindu.screens.AdminDashboardScreen
import com.pradeep.jeevabindu.screens.DonationTrackerScreen
import com.pradeep.jeevabindu.screens.DonorDashboardScreen
import com.pradeep.jeevabindu.screens.EmergencyDetailsScreen
import com.pradeep.jeevabindu.screens.LoginScreen
import com.pradeep.jeevabindu.screens.NotificationsScreen
import com.pradeep.jeevabindu.screens.ProfileScreen
import com.pradeep.jeevabindu.screens.RegistrationScreen
import com.pradeep.jeevabindu.screens.SplashScreen
import com.pradeep.jeevabindu.viewmodel.ViewModelFactory

@ExperimentalMaterial3Api
@Composable
fun JeevaNavHost(appContainer: AppContainer, navController: NavHostController = rememberNavController()) {
    val factory = ViewModelFactory(appContainer)
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) { SplashScreen(viewModel(factory = factory), navController) }
        composable(Routes.LOGIN) { LoginScreen(viewModel(factory = factory), navController) }
        composable(Routes.REGISTER) { RegistrationScreen(viewModel(factory = factory), navController) }
        composable(Routes.DONOR) { DonorDashboardScreen(viewModel(factory = factory), navController) }
        composable(Routes.ADMIN) { AdminDashboardScreen(viewModel(factory = factory), navController) }
        composable(Routes.EMERGENCY_DETAILS) { backStack ->
            EmergencyDetailsScreen(
                alertId = backStack.arguments?.getString("alertId").orEmpty(),
                viewModel = viewModel(factory = factory),
                navController = navController
            )
        }
        composable(Routes.PROFILE) { ProfileScreen(viewModel(factory = factory), navController) }
        composable(Routes.TRACKER) { DonationTrackerScreen(viewModel(factory = factory), navController) }
        composable(Routes.NOTIFICATIONS) { NotificationsScreen(viewModel(factory = factory), navController) }
    }
}
