package com.adriwebicu.deliverygirls.features.panic.presentation.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanicScreen(viewModel: PanicViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val newAlert by viewModel.newPanicAlert.collectAsState(initial = null)

    var showNewAlertDialog by remember { mutableStateOf(false) }
    var currentNewAlert by remember { mutableStateOf<PanicAlert?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAllPanics()
        viewModel.startObservingAlerts()
    }

    LaunchedEffect(newAlert) {
        if (newAlert != null) {
            currentNewAlert = newAlert
            showNewAlertDialog = true
            delay(5000)
            showNewAlertDialog = false
            currentNewAlert = null
        }
    }

    if (showNewAlertDialog && currentNewAlert != null) {
        AlertDialog(
            onDismissRequest = {
                showNewAlertDialog = false
                currentNewAlert = null
            },
            icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
            title = { Text("¡NUEVA ALERTA DE PÁNICO!") },
            text = {
                Column {
                    Text("ID: ${currentNewAlert!!.id}")
                    Text("Fecha: ${currentNewAlert!!.date}")
                    Text("Conductora: ${currentNewAlert!!.driverName ?: "N/A"}")
                    Text("Pasajera: ${currentNewAlert!!.passengerName ?: "N/A"}")
                    Text("Estado: ${currentNewAlert!!.status}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewAlertDialog = false
                        currentNewAlert = null
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alertas de Pánico") },
                actions = {
                    if (newAlert != null) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.error,
                            content = { Text("NUEVA") }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.loadAllPanics() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text("Recargar")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.myPanics.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Error: ${uiState.error}", color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadAllPanics() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
                uiState.myPanics.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay alertas de pánico")
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = uiState.myPanics.sortedByDescending { it.id },
                            key = { it.id }
                        ) { panic ->
                            PanicCard(
                                panic = panic,
                                isNew = panic.id == newAlert?.id,
                                onResolve = { viewModel.updatePanicStatus(panic.id, "resuelta") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanicCard(
    panic: PanicAlert,
    isNew: Boolean,
    onResolve: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isNew)
                MaterialTheme.colorScheme.errorContainer
            else if (panic.status == "pendiente")
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isNew) 8.dp else 2.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Alerta #${panic.id}",
                    style = MaterialTheme.typography.titleMedium
                )
                if (isNew) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = "NUEVA",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onError
                        )
                    }
                }
            }

            Text(
                text = "Fecha: ${panic.date}",
                style = MaterialTheme.typography.bodyMedium
            )

            Surface(
                modifier = Modifier.padding(vertical = 8.dp),
                shape = MaterialTheme.shapes.small,
                color = if (panic.status == "pendiente")
                    MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = "Estado: ${panic.status.uppercase()}",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = "CONDUCTORA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Nombre: ${panic.driverName ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Teléfono: ${panic.driverPhone ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Email: ${panic.driverEmail ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Ubicación: ${panic.driverLatitude}, ${panic.driverLongitude}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "PASAJERA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Nombre: ${panic.passengerName ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Teléfono: ${panic.passengerPhone ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Email: ${panic.passengerEmail ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Ubicación: ${panic.passengerLatitude}, ${panic.passengerLongitude}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (panic.status == "pendiente") {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onResolve,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Marcar como resuelta")
                }
            }
        }
    }
}