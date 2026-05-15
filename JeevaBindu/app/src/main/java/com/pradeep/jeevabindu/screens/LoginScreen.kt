package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.LoadingState
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.viewmodel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel, navController: NavController) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var phone by remember { mutableStateOf("") }

    LaunchedEffect(state.currentUser) {
        state.currentUser?.let {
            navController.navigate(if (it.role == "ADMIN") Routes.ADMIN else Routes.DONOR) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        }
    }
    LaunchedEffect(state.error, state.message) {
        state.error?.let { snackbarHostState.showSnackbar(it) }
        state.message?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Jeeva-Bindu", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Healthcare emergency donor login", color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(phone, { phone = it }, label = { Text("Mobile number") }, modifier = Modifier.fillMaxWidth().padding(top = 24.dp))
            Button(
                onClick = { viewModel.loginWithPhone(phone) },
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
            ) {
                Icon(Icons.Default.Login, contentDescription = null)
                Text("Login", Modifier.padding(start = 8.dp))
            }
            OutlinedButton(onClick = { navController.navigate(Routes.REGISTER) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Create donor or hospital account")
            }
            if (state.loading) LoadingState("Connecting securely")
        }
    }
}
