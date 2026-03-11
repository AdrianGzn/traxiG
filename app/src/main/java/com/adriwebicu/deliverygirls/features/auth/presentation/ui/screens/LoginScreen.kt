package com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModel
import com.adriwebicu.deliverygirls.ui.lazy.Screen
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import timber.log.Timber


@Composable
fun LoginScreen(viewModel: LoginViewModel, navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            Timber.d("Login clicked: $email")
            viewModel.login(email, password)
        }) {
            Text("Login")
        }

        when (state) {
            is LoginUIState.Loading -> CircularProgressIndicator()
            is LoginUIState.Success -> {
                LaunchedEffect(state) {
                    navController.navigate(Screen.AdminPanic.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
            is LoginUIState.Error -> Text((state as LoginUIState.Error).message, color = MaterialTheme.colorScheme.error)
            else -> {}
        }
    }
}
