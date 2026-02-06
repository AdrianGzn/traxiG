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
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModelFactory

@Composable
fun TripDetailScreen(
    factory: TripDetailViewModelFactory,
    tripId: String,
    onBack: () -> Unit,
    onTripUpdated: (Trip) -> Unit = {},
    onTripDeleted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: TripDetailViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()
    val isEditing by viewModel.isEditing.collectAsState()
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()

    // Cargar el viaje al inicio
    LaunchedEffect(tripId) {
        viewModel.loadTrip(tripId)
    }

    TripDetailScreenContent(
        uiState = uiState,
        isEditing = isEditing,
        showDeleteDialog = showDeleteDialog,
        snackbarMessage = snackbarMessage,
        onBack = onBack,
        onStartEditing = {
            viewModel.startEditing()
        },
        onCancelEditing = {
            viewModel.cancelEditing()
        },
        onUpdateTrip = { updatedTrip ->
            viewModel.updateTrip(updatedTrip)
        },
        onShowDeleteConfirmation = {
            viewModel.showDeleteConfirmation()
        },
        onConfirmDelete = {
            val deleted = viewModel.confirmDelete()
            if (deleted) {
                onTripDeleted()
            }
        },
        onCancelDelete = {
            viewModel.cancelDelete()
        },
        onDismissSnackbar = {
            viewModel.dismissSnackbar()
        },
        onTripUpdated = onTripUpdated,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreenContent(
    uiState: TripDetailViewModel.TripDetailUiState,
    isEditing: Boolean,
    showDeleteDialog: Boolean,
    snackbarMessage: String?,
    onBack: () -> Unit,
    onStartEditing: () -> Unit,
    onCancelEditing: () -> Unit,
    onUpdateTrip: (Trip) -> Unit,
    onShowDeleteConfirmation: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onDismissSnackbar: () -> Unit,
    onTripUpdated: (Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var editedTrip by remember { mutableStateOf<Trip?>(null) }

    // Actualizar editedTrip cuando cambia el estado
    LaunchedEffect(uiState) {
        if (uiState is TripDetailViewModel.TripDetailUiState.Success) {
            val trip = (uiState as TripDetailViewModel.TripDetailUiState.Success).trip
            editedTrip = trip
        }
    }

    // Notificar cuando se actualiza exitosamente
    LaunchedEffect(uiState) {
        if (uiState is TripDetailViewModel.TripDetailUiState.Success && isEditing) {
            val trip = (uiState as TripDetailViewModel.TripDetailUiState.Success).trip
            onTripUpdated(trip)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Editar Viaje" else "Detalles del Viaje",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    when {
                        uiState is TripDetailViewModel.TripDetailUiState.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(end = 16.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        !isEditing && uiState is TripDetailViewModel.TripDetailUiState.Success -> {
                            IconButton(onClick = onStartEditing) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = onShowDeleteConfirmation) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        isEditing -> {
                            IconButton(onClick = onCancelEditing) {
                                Icon(Icons.Default.Close, contentDescription = "Cancelar")
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (isEditing && editedTrip != null) {
                FloatingActionButton(
                    onClick = {
                        editedTrip?.let { trip ->
                            onUpdateTrip(trip)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.Done, contentDescription = "Guardar")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is TripDetailViewModel.TripDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Cargando detalles del viaje...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is TripDetailViewModel.TripDetailUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Error",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = (uiState as TripDetailViewModel.TripDetailUiState.Error).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBack) {
                            Text("Volver")
                        }
                    }
                }

                is TripDetailViewModel.TripDetailUiState.Success -> {
                    val trip = (uiState as TripDetailViewModel.TripDetailUiState.Success).trip

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Información del viaje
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
                                // Estado del viaje
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TripStatusChip(status = trip.status)
                                    Text(
                                        text = "ID: ${trip.id}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Divider()

                                // Puntos del viaje
                                TripLocationSection(
                                    pickupLocation = trip.pickup_location,
                                    dropoffLocation = trip.dropoff_location,
                                    pickupLatitude = trip.pickup_latitude,
                                    pickupLongitude = trip.pickup_longitude,
                                    dropoffLatitude = trip.dropoff_latitude,
                                    dropoffLongitude = trip.dropoff_longitude,
                                    isEditing = isEditing,
                                    onPickupLocationChange = { location ->
                                        editedTrip = editedTrip?.copy(pickup_location = location)
                                    },
                                    onDropoffLocationChange = { location ->
                                        editedTrip = editedTrip?.copy(dropoff_location = location)
                                    }
                                )

                                Divider()

                                // Detalles del viaje
                                TripDetailsSection(
                                    distance = trip.distance_km,
                                    duration = trip.duration_minutes,
                                    fare = trip.fare,
                                    isEditing = isEditing,
                                    onDistanceChange = { distance ->
                                        editedTrip = editedTrip?.copy(distance_km = distance)
                                    },
                                    onDurationChange = { duration ->
                                        editedTrip = editedTrip?.copy(duration_minutes = duration)
                                    },
                                    onFareChange = { fare ->
                                        editedTrip = editedTrip?.copy(fare = fare)
                                    }
                                )

                                Divider()

                                // Notas
                                TripNotesSection(
                                    notes = trip.notes,
                                    isEditing = isEditing,
                                    onNotesChange = { notes ->
                                        editedTrip = editedTrip?.copy(notes = notes)
                                    }
                                )

                                Divider()

                                // Información adicional
                                TripInfoSection(trip = trip)
                            }
                        }

                        // Mostrar snackbar
                        snackbarMessage?.let { message ->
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
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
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
        }
    }

    // Diálogo de confirmación para eliminar
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = {
                Text(
                    text = "Eliminar Viaje",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Estás seguro de que quieres eliminar este viaje? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("ELIMINAR")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDelete) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

@Composable
fun TripLocationSection(
    pickupLocation: String,
    dropoffLocation: String,
    pickupLatitude: Int,
    pickupLongitude: Int,
    dropoffLatitude: Int,
    dropoffLongitude: Int,
    isEditing: Boolean,
    onPickupLocationChange: (String) -> Unit = {},
    onDropoffLocationChange: (String) -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ubicaciones",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        // Punto de recogida
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Recogida",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (isEditing) {
                OutlinedTextField(
                    value = pickupLocation,
                    onValueChange = onPickupLocationChange,
                    label = { Text("Dirección de recogida") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else {
                Text(
                    text = pickupLocation,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Lat: ${pickupLatitude}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Lon: ${pickupLongitude}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Separador
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }

        // Punto de destino
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Destino",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (isEditing) {
                OutlinedTextField(
                    value = dropoffLocation,
                    onValueChange = onDropoffLocationChange,
                    label = { Text("Dirección de destino") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else {
                Text(
                    text = dropoffLocation,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Lat: ${dropoffLatitude}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Lon: ${dropoffLongitude}°",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TripDetailsSection(
    distance: Int,
    duration: Int,
    fare: Int,
    isEditing: Boolean,
    onDistanceChange: (Int) -> Unit = {},
    onDurationChange: (Int) -> Unit = {},
    onFareChange: (Int) -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Detalles del Viaje",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = distance.toString(),
                    onValueChange = { onDistanceChange(it.toIntOrNull() ?: distance) },
                    label = { Text("Distancia") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    prefix = { Text("km") }
                )

                OutlinedTextField(
                    value = duration.toString(),
                    onValueChange = { onDurationChange(it.toIntOrNull() ?: duration) },
                    label = { Text("Duración") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    prefix = { Text("min") }
                )

                OutlinedTextField(
                    value = fare.toString(),
                    onValueChange = { onFareChange(it.toIntOrNull() ?: fare) },
                    label = { Text("Tarifa") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    prefix = { Text("$") }
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TripDetailItem(
                    icon = Icons.Default.KeyboardArrowLeft,
                    text = "${distance} km",
                    label = "Distancia"
                )
                TripDetailItem(
                    icon = Icons.Default.KeyboardArrowRight,
                    text = "${duration} min",
                    label = "Duración"
                )
                TripDetailItem(
                    icon = Icons.Default.Info,
                    text = "$${fare}",
                    label = "Tarifa"
                )
            }
        }
    }
}

@Composable
fun TripDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TripNotesSection(
    notes: String,
    isEditing: Boolean,
    onNotesChange: (String) -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Notas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }

        if (isEditing) {
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                label = { Text("Notas adicionales") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
        } else if (notes.isNotBlank()) {
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Text(
                text = "Sin notas adicionales",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TripInfoSection(trip: Trip) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Información Adicional",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        InfoRow(label = "Pasajero ID", value = trip.passenger_id.toString())
        InfoRow(label = "Conductor ID", value = trip.driver_id.toString())
        InfoRow(label = "Vehículo ID", value = trip.vehicle_id.toString())
        InfoRow(label = "Solicitado", value = trip.requested_at)

        if (trip.accepted_at.isNotBlank()) {
            InfoRow(label = "Aceptado", value = trip.accepted_at)
        }

        if (trip.started_at.isNotBlank()) {
            InfoRow(label = "Iniciado", value = trip.started_at)
        }

        if (trip.completed_at.isNotBlank()) {
            InfoRow(label = "Completado", value = trip.completed_at)
        }

        if (trip.cancelled_at.isNotBlank()) {
            InfoRow(label = "Cancelado", value = trip.cancelled_at)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TripDetailScreenPreview() {
    val fakeTrip = Trip(
        pickup_location = "Centro Comercial Galerías",
        pickup_latitude = 19,
        pickup_longitude = -99,
        dropoff_location = "Condesa, Ciudad de México",
        dropoff_latitude = 19,
        dropoff_longitude = -99,
        notes = "Llevar paquete pequeño, no hay prisa. Contacto: 555-1234",
        id = 1,
        passenger_id = 101,
        driver_id = 201,
        vehicle_id = 301,
        status = "Pendiente",
        fare = 150,
        distance_km = 8,
        duration_minutes = 25,
        requested_at = "2024-01-15T10:30:00",
        accepted_at = "2024-01-15T10:35:00",
        started_at = "2024-01-15T10:40:00",
        completed_at = "2024-01-15T11:05:00",
        cancelled_at = ""
    )

    MaterialTheme {
        Surface {
            TripDetailScreenContent(
                uiState = TripDetailViewModel.TripDetailUiState.Success(fakeTrip),
                isEditing = false,
                showDeleteDialog = false,
                snackbarMessage = null,
                onBack = {},
                onStartEditing = {},
                onCancelEditing = {},
                onUpdateTrip = {},
                onShowDeleteConfirmation = {},
                onConfirmDelete = {},
                onCancelDelete = {},
                onDismissSnackbar = {},
                onTripUpdated = {}
            )
        }
    }
}