package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.CreateTripViewModelFactory

@Composable
fun CreateTripScreen(
    factory: CreateTripViewModelFactory,
    onBack: () -> Unit,
    onTripCreated: (com.adriwebicu.deliverygirls.features.trips.domain.models.Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: CreateTripViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    CreateTripScreenContent(
        uiState = uiState,
        snackbarMessage = snackbarMessage,
        onBack = onBack,
        onCreateTrip = { tripData ->
            viewModel.createTrip(tripData)
        },
        onResetState = {
            viewModel.resetState()
        },
        onDismissSnackbar = {
            viewModel.dismissSnackbar()
        },
        onTripCreated = onTripCreated,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreenContent(
    uiState: CreateTripViewModel.CreateTripUiState,
    snackbarMessage: String?,
    onBack: () -> Unit,
    onCreateTrip: (CreateTripViewModel.TripData) -> Unit,
    onResetState: () -> Unit,
    onDismissSnackbar: () -> Unit,
    onTripCreated: (com.adriwebicu.deliverygirls.features.trips.domain.models.Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var pickupLocation by remember { mutableStateOf("") }
    var dropoffLocation by remember { mutableStateOf("") }
    var pickupLatitude by remember { mutableStateOf("") }
    var pickupLongitude by remember { mutableStateOf("") }
    var dropoffLatitude by remember { mutableStateOf("") }
    var dropoffLongitude by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }

    val isFormValid = pickupLocation.isNotBlank() && dropoffLocation.isNotBlank()

    // Observar cuando el viaje se crea exitosamente
    LaunchedEffect(uiState) {
        if (uiState is CreateTripViewModel.CreateTripUiState.Success) {
            val trip = (uiState as CreateTripViewModel.CreateTripUiState.Success).trip
            onTripCreated(trip)
            // Limpiar formulario
            pickupLocation = ""
            dropoffLocation = ""
            pickupLatitude = ""
            pickupLongitude = ""
            dropoffLatitude = ""
            dropoffLongitude = ""
            notes = ""
            distance = ""
            duration = ""
            onResetState()
        }
    }

    // Mostrar snackbar
    snackbarMessage?.let { message ->
        LaunchedEffect(message) {
            // Aquí podrías usar un SnackbarHost si lo prefieres
            // Por ahora solo se muestra en el estado
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nuevo Viaje",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        floatingActionButton = {
            if (isFormValid && uiState !is CreateTripViewModel.CreateTripUiState.Loading) {
                FloatingActionButton(
                    onClick = {
                        val tripData = CreateTripViewModel.TripData(
                            pickupLocation = pickupLocation,
                            pickupLatitude = pickupLatitude.toDoubleOrNull()?.toInt() ?: 0,
                            pickupLongitude = pickupLongitude.toDoubleOrNull()?.toInt() ?: 0,
                            dropoffLocation = dropoffLocation,
                            dropoffLatitude = dropoffLatitude.toDoubleOrNull()?.toInt() ?: 0,
                            dropoffLongitude = dropoffLongitude.toDoubleOrNull()?.toInt() ?: 0,
                            notes = notes,
                            distance = distance.toIntOrNull() ?: 0,
                            duration = duration.toIntOrNull() ?: 0
                        )
                        onCreateTrip(tripData)
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    if (uiState is CreateTripViewModel.CreateTripUiState.Loading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(Icons.Filled.Check, contentDescription = "Crear")
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            if (uiState is CreateTripViewModel.CreateTripUiState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }


            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Información del Viaje",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )


                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Punto de Recogida",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            OutlinedTextField(
                                value = pickupLocation,
                                onValueChange = { pickupLocation = it },
                                label = { Text("Dirección *") },
                                placeholder = { Text("Ej: Centro Comercial Galerías") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                isError = pickupLocation.isBlank(),
                                trailingIcon = {
                                    if (pickupLocation.isBlank()) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = "Requerido",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = pickupLatitude,
                                    onValueChange = { pickupLatitude = it },
                                    label = { Text("Latitud") },
                                    placeholder = { Text("19.4326") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number  // CORRECCIÓN: Para decimales usa KeyboardType.Decimal
                                    ),
                                    prefix = { Text("°") }
                                )

                                OutlinedTextField(
                                    value = pickupLongitude,
                                    onValueChange = { pickupLongitude = it },
                                    label = { Text("Longitud") },
                                    placeholder = { Text("-99.1332") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number  // CORRECCIÓN: Para decimales usa KeyboardType.Decimal
                                    ),
                                    prefix = { Text("°") }
                                )
                            }
                        }
                    }


                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Punto de Destino",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            OutlinedTextField(
                                value = dropoffLocation,
                                onValueChange = { dropoffLocation = it },
                                label = { Text("Dirección *") },
                                placeholder = { Text("Ej: Condesa, Ciudad de México") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                isError = dropoffLocation.isBlank(),
                                trailingIcon = {
                                    if (dropoffLocation.isBlank()) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = "Requerido",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = dropoffLatitude,
                                    onValueChange = { dropoffLatitude = it },
                                    label = { Text("Latitud") },
                                    placeholder = { Text("19.4158") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number  // CORRECCIÓN: Para decimales usa KeyboardType.Decimal
                                    ),
                                    prefix = { Text("°") }
                                )

                                OutlinedTextField(
                                    value = dropoffLongitude,
                                    onValueChange = { dropoffLongitude = it },
                                    label = { Text("Longitud") },
                                    placeholder = { Text("-99.1626") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number  // CORRECCIÓN: Para decimales usa KeyboardType.Decimal
                                    ),
                                    prefix = { Text("°") }
                                )
                            }
                        }
                    }

                    // Sección: Detalles del viaje
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Detalles del Viaje",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = distance,
                                    onValueChange = { distance = it },
                                    label = { Text("Distancia (km)") },
                                    placeholder = { Text("10") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.PlayArrow,
                                            contentDescription = "Distancia"
                                        )
                                    }
                                )

                                OutlinedTextField(
                                    value = duration,
                                    onValueChange = { duration = it },
                                    label = { Text("Duración (min)") },
                                    placeholder = { Text("30") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.DateRange,
                                            contentDescription = "Duración"
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Sección: Notas
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Notas Adicionales",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Instrucciones especiales") },
                                placeholder = { Text("Ej: Llevar paquete pequeño, contacto: 555-1234") },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = "Notas"
                                    )
                                }
                            )
                        }
                    }

                    // Información requerida
                    Text(
                        text = "* Campos requeridos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mostrar error si existe
            if (uiState is CreateTripViewModel.CreateTripUiState.Error) {
                val error = (uiState as CreateTripViewModel.CreateTripUiState.Error).message
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissSnackbar,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Mostrar éxito
            if (uiState is CreateTripViewModel.CreateTripUiState.Success) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Éxito",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "¡Viaje creado exitosamente!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        IconButton(
                            onClick = onDismissSnackbar,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateTripScreenPreview() {
    MaterialTheme {
        Surface {
            CreateTripScreenContent(
                uiState = CreateTripViewModel.CreateTripUiState.Idle,
                snackbarMessage = null,
                onBack = {},
                onCreateTrip = {},
                onResetState = {},
                onDismissSnackbar = {},
                onTripCreated = {}
            )
        }
    }
}