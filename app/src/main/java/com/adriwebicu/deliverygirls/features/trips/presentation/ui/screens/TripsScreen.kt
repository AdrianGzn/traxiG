package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel

@Composable
fun TripsScreen(
    viewModel: TripsViewModel = hiltViewModel(),
    onAddTrip: () -> Unit,
    onEditTrip: (Trip) -> Unit,
    onViewTrip: (Trip) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isDriver by viewModel.isDriver.collectAsState()

    TripsContent(
        trips = uiState.trips,
        availableTrips = uiState.availableTrips,
        isDriver = isDriver,
        onAddTrip = onAddTrip,
        onEditTrip = onEditTrip,
        onViewTrip = onViewTrip,
        onAcceptTrip = { tripId -> viewModel.acceptTrip(tripId) },
        onDeleteTrip = { trip -> viewModel.selectTripForDelete(trip) },
        isLoading = uiState.isLoading,
        isRefreshing = uiState.isRefreshing,
        onRefresh = { viewModel.refreshTrips() },
        selectedTripForDelete = viewModel.selectedTripForDelete.collectAsState().value,
        onConfirmDelete = { tripId -> viewModel.deleteTrip(tripId) },
        onDismissDelete = { viewModel.clearSelectedTrip() },
        error = uiState.error,
        onClearError = { viewModel.clearError() }
    )
}

@Composable
fun AvailableTripsScreen(
    viewModel: TripsViewModel = hiltViewModel(),
    onViewTrip: (Trip) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    AvailableTripsContent(
        availableTrips = uiState.availableTrips,
        onAcceptTrip = { tripId -> viewModel.acceptTrip(tripId) },
        isLoading = uiState.isLoading,
        onViewTrip = onViewTrip,
        error = uiState.error,
        onClearError = { viewModel.clearError() }
    )
}

@Composable
private fun TripsContent(
    trips: List<Trip>,
    availableTrips: List<Trip>,
    isDriver: Boolean,
    onAddTrip: () -> Unit,
    onEditTrip: (Trip) -> Unit,
    onViewTrip: (Trip) -> Unit,
    onAcceptTrip: (Int) -> Unit,
    onDeleteTrip: (Trip) -> Unit,
    isLoading: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    selectedTripForDelete: Trip?,
    onConfirmDelete: (Int) -> Unit,
    onDismissDelete: () -> Unit,
    error: String?,
    onClearError: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            if (!isDriver) {
                FloatingActionButton(
                    onClick = onAddTrip,
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Crear viaje")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading && trips.isEmpty() && availableTrips.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isDriver && availableTrips.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Viajes Disponibles",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            items(availableTrips) { trip ->
                                AvailableTripCard(
                                    trip = trip,
                                    onAccept = { onAcceptTrip(trip.id) },
                                    onView = { onViewTrip(trip) }
                                )
                            }

                            item {
                                Divider(modifier = Modifier.padding(vertical = 16.dp))
                                Text(
                                    text = "Mis Viajes",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }

                        items(trips) { trip ->
                            TripCard(
                                trip = trip,
                                isDriver = isDriver,
                                onEdit = { onEditTrip(trip) },
                                onView = { onViewTrip(trip) },
                                onDelete = { onDeleteTrip(trip) }
                            )
                        }

                        if (trips.isEmpty() && (!isDriver || availableTrips.isEmpty())) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isDriver) "No hay viajes disponibles" else "No tienes viajes",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isRefreshing) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
    }

    if (error != null) {
        LaunchedEffect(error) {
            onClearError()
        }
    }

    if (selectedTripForDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text("Eliminar viaje") },
            text = { Text("¿Estás segura de que quieres eliminar este viaje?") },
            confirmButton = {
                TextButton(onClick = { onConfirmDelete(selectedTripForDelete.id) }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AvailableTripsContent(
    availableTrips: List<Trip>,
    onAcceptTrip: (Int) -> Unit,
    isLoading: Boolean,
    onViewTrip: (Trip) -> Unit,
    error: String?,
    onClearError: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading && availableTrips.isEmpty() -> {
                CircularProgressIndicator()
            }
            availableTrips.isEmpty() -> {
                Text(
                    text = "No hay viajes disponibles",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableTrips) { trip ->
                        AvailableTripCard(
                            trip = trip,
                            onAccept = { onAcceptTrip(trip.id) },
                            onView = { onViewTrip(trip) }
                        )
                    }
                }
            }
        }
    }

    if (error != null) {
        LaunchedEffect(error) {
            onClearError()
        }
    }
}

@Composable
private fun TripCard(
    trip: Trip,
    isDriver: Boolean,
    onEdit: () -> Unit,
    onView: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onView,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${trip.pickup_location} → ${trip.dropoff_location}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Estado: ${formatStatus(trip.status)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = getStatusColor(trip.status)
                    )
                    Text(
                        text = "Fecha: ${trip.requested_at.take(10)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isDriver && trip.status == "REQUESTED" && trip.driver_id == null) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Tomar viaje")
                    }
                } else if (!isDriver && trip.status == "REQUESTED") {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableTripCard(
    trip: Trip,
    onAccept: () -> Unit,
    onView: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onView,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${trip.pickup_location} → ${trip.dropoff_location}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Distancia: ${trip.distance_km?.let { "%.1f km".format(it) } ?: "N/A"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = "Tarifa: $${trip.fare?.let { "%.2f".format(it) } ?: "N/A"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }

            Button(
                onClick = onAccept,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Aceptar")
            }
        }
    }
}

@Composable
private fun formatStatus(status: String): String {
    return when (status) {
        "REQUESTED" -> "Solicitado"
        "ACCEPTED" -> "Aceptado"
        "IN_PROGRESS" -> "En Progreso"
        "COMPLETED" -> "Completado"
        "CANCELLED" -> "Cancelado"
        else -> status
    }
}

@Composable
private fun getStatusColor(status: String): androidx.compose.ui.graphics.Color {
    return when (status) {
        "REQUESTED" -> MaterialTheme.colorScheme.primary
        "ACCEPTED", "IN_PROGRESS" -> MaterialTheme.colorScheme.secondary
        "COMPLETED" -> MaterialTheme.colorScheme.tertiary
        "CANCELLED" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}