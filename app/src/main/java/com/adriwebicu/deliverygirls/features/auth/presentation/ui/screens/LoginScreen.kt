package com.adriwebicu.deliverygirls.features.auth.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.adriwebicu.deliverygirls.features.auth.presentation.viewmodels.LoginViewModel
import com.adriwebicu.deliverygirls.ui.lazy.Screen
import timber.log.Timber

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    navController: NavHostController
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearState()
        }
    }

    LaunchedEffect(state) {
        when (state) {
            is LoginUIState.Success -> {
                val successState = state as LoginUIState.Success
                Timber.d("LoginScreen - Login successful, role: ${successState.role}")

                val destination = when (successState.role?.uppercase()) {
                    "ADMIN" -> Screen.AdminPanic.route
                    "DRIVER", "PASSENGER" -> Screen.TripsList.route
                    else -> Screen.TripsList.route
                }

                navController.navigate(destination) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
            is LoginUIState.Error -> {
                Timber.e("LoginScreen - Login error: ${(state as LoginUIState.Error).message}")
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TaxiGirls",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                enabled = state !is LoginUIState.Loading,
                isError = state is LoginUIState.Error
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                enabled = state !is LoginUIState.Loading,
                isError = state is LoginUIState.Error
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    Timber.d("LoginScreen - Login clicked for: $email")
                    viewModel.login(email, password)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = email.isNotBlank() && password.isNotBlank() && state !is LoginUIState.Loading
            ) {
                Text("Iniciar Sesión")
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (state) {
                is LoginUIState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
                is LoginUIState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = (state as LoginUIState.Error).message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                else -> {}
            }
        }
    }
}