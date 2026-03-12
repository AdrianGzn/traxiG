package com.adriwebicu.deliverygirls.features.panic.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanicScreen(viewModel: PanicViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        // Ahora usamos loadAllPanics()
        viewModel.loadAllPanics()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Alertas de Pánico") }) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text("Error: ${uiState.error}")
                else -> LazyColumn {
                    items(uiState.myPanics) { panic ->
                        PanicCard(
                            panic = panic,
                            onResolve = { viewModel.updatePanicStatus(panic.id, "resuelta") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PanicCard(panic: PanicAlert, onResolve: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("ID: ${panic.id}", style = MaterialTheme.typography.titleMedium)
            Text("Fecha: ${panic.date}")
            Text("Estado: ${panic.status}")
            Text("Conductora: ${panic.driverName} (${panic.driverPhone})")
            Text("Pasajera: ${panic.passengerName} (${panic.passengerPhone})")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onResolve) {
                Text("Marcar como resuelta")
            }
        }
    }
}
