package com.pradeep.jeevabindu.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pradeep.jeevabindu.components.DropdownField
import com.pradeep.jeevabindu.model.AppUser
import com.pradeep.jeevabindu.model.BloodGroup
import com.pradeep.jeevabindu.model.UserRole
import com.pradeep.jeevabindu.navigation.Routes
import com.pradeep.jeevabindu.utils.ValidationUtils
import com.pradeep.jeevabindu.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(viewModel: AuthViewModel, navController: NavController) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf(BloodGroup.O_POSITIVE.label) }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var stateName by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var taluka by remember { mutableStateOf("") }
    var town by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.DONOR.name) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.currentUser) {
        state.currentUser?.let { user ->
            name = ""
            phone = ""
            blood = BloodGroup.O_POSITIVE.label
            age = ""
            gender = "Female"
            stateName = ""
            district = ""
            taluka = ""
            town = ""
            role = UserRole.DONOR.name
            snack.showSnackbar("Registration successful")
            delay(400)
            navController.navigate(if (user.role == UserRole.ADMIN.name) Routes.ADMIN else Routes.DONOR) {
                popUpTo(Routes.REGISTER) { inclusive = true }
                launchSingleTop = true
            }
        }
    }
    LaunchedEffect(state.error) { state.error?.let { snack.showSnackbar(it) } }
    LaunchedEffect(validationError) { validationError?.let { snack.showSnackbar(it) } }

    Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Registration", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            DropdownField("Role", role, listOf(UserRole.DONOR.name, UserRole.ADMIN.name), { role = it })
            DropdownField("Blood Group", blood, BloodGroup.entries.map { it.label }, { blood = it })
            OutlinedTextField(age, { age = it }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth())
            DropdownField("Gender", gender, listOf("Female", "Male", "Other"), { gender = it })
            OutlinedTextField(stateName, { stateName = it }, label = { Text("State") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(district, { district = it }, label = { Text("District") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(taluka, { taluka = it }, label = { Text("Taluka") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(town, { town = it }, label = { Text("Town/Panchayat") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    val fields = listOf(name, phone, blood, age, gender, stateName, district, taluka, town)
                    when {
                        fields.any { it.isBlank() } -> validationError = "Please fill all registration fields."
                        !ValidationUtils.isValidPhone(phone) -> validationError = "Enter a valid 10 digit phone number."
                        !ValidationUtils.isValidAge(age) -> validationError = "Age must be between 18 and 65."
                        else -> viewModel.register(
                            AppUser(
                                name = name,
                                phoneNumber = phone,
                                bloodGroup = blood,
                                age = age.toInt(),
                                gender = gender,
                                state = stateName,
                                district = district,
                                taluka = taluka,
                                town = town,
                                role = role
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Register") }
            Text("Validation: all fields required, phone must be 10 digits, age must be 18-65.")
        }
    }
}
