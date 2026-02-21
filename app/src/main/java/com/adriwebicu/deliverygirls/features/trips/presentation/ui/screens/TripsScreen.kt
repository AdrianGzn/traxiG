package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.domain.usescases.TakeTripUseCase
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel

@Composable
fun TripsScreen(
    viewModel: TripsViewModel = viewModel(),
    onAddTrip: () -> Unit = {},
    onEditTrip: (Trip) -> Unit = {},
    onViewTrip: (Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTripForDelete by viewModel.selectedTripForDelete.collectAsState()

    TripsScreenContent(
        uiState = uiState,
        selectedTripForDelete = selectedTripForDelete,
        onAddTrip = onAddTrip,
        onEditTrip = onEditTrip,
        onViewTrip = onViewTrip,
        onDeleteTrip = viewModel::selectTripForDelete,
        onConfirmDelete = { trip ->
            viewModel.deleteTrip(trip.id.toString())
        },
        onCancelDelete = viewModel::clearSelectedTrip,
        onRefresh = {
            viewModel.loadTrips(isRefreshing = true)
        },
        onClearError = viewModel::clearError,
        onTakeTrip = { trip -> viewModel.takeTrip(trip.id.toString()) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreenContent(
    uiState: TripsUIState,
    selectedTripForDelete: Trip?,
    onAddTrip: () -> Unit,
    onEditTrip: (Trip) -> Unit,
    onViewTrip: (Trip) -> Unit,
    onDeleteTrip: (Trip) -> Unit,
    onConfirmDelete: (Trip) -> Unit,
    onCancelDelete: () -> Unit,
    onRefresh: () -> Unit,
    onClearError: () -> Unit,
    onTakeTrip: (Trip) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mis Viajes",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTrip,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo viaje")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Mostrar error si existe
            uiState.error?.let { error ->
                if (!uiState.isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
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
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    onClick = onClearError,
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
                }
            }

            // Contenido principal
            when {
                uiState.isLoading && !uiState.isRefreshing -> {
                    // Pantalla de carga inicial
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
                                text = "Cargando viajes...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                uiState.trips.isEmpty() && !uiState.isLoading -> {
                    // Estado vacío
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Sin viajes",
                            modifier = Modifier.size(80.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay viajes registrados",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Presiona el botón + para crear tu primer viaje",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    // Lista de viajes
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isRefreshing) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                        // Mis viajes
                        items(uiState.trips) { trip ->
                            TripCard(
                                trip = trip,
                                onClick = { onViewTrip(trip) },
                                onEdit = { onEditTrip(trip) },
                                onDelete = { onDeleteTrip(trip) },
                                onTakeTrip = { onTakeTrip(trip) }
                            )
                        }
                        // Viajes disponibles
                        item {
                            Text(
                                text = "Viajes disponibles",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        items(uiState.availableTrips) { trip ->
                            TripCard(
                                trip = trip,
                                onClick = { onViewTrip(trip) },
                                onEdit = { onEditTrip(trip) },
                                onDelete = { onDeleteTrip(trip) },
                                onTakeTrip = { onTakeTrip(trip) }
                            )
                        }
                    }
                }
            }

            // Diálogo de confirmación para eliminar
            selectedTripForDelete?.let { trip ->
                AlertDialog(
                    onDismissRequest = onCancelDelete,
                    title = {
                        Text(
                            text = "Eliminar viaje",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text("¿Estás seguro de eliminar el viaje desde\n\"${trip.pickup_location}\" hasta \"${trip.dropoff_location}\"?\n\nEsta acción no se puede deshacer.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { onConfirmDelete(trip) },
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
    }
}
@Composable
fun TripCard(
    trip: Trip,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onTakeTrip: (Trip) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header con título y menú
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Título con pickup_location
                Text(
                    text = trip.pickup_location,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Menú de opciones
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Opciones"
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text("Editar")
                                }
                            },
                            onClick = {
                                showMenu = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text("Eliminar")
                                }
                            },
                            onClick = {
                                showMenu = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Información del viaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícono de destino
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Destino
                Text(
                    text = trip.dropoff_location,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Detalles del viaje
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Duración
                TripDetailItem(
                    icon = Icons.Default.DateRange,
                    text = "${trip.duration_minutes ?: 0} min",
                    iconColor = MaterialTheme.colorScheme.primary
                )

                // Distancia
                TripDetailItem(
                    icon = Icons.Default.KeyboardArrowRight,
                    text = "${trip.distance_km ?: 0.0} km",
                    iconColor = MaterialTheme.colorScheme.primary
                )

                // Tarifa
                TripDetailItem(
                    icon = Icons.Default.Info,
                    text = "$${trip.fare ?: 0}",
                    iconColor = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Estado y notas
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Estado
                TripStatusChip(status = trip.status)

                Spacer(modifier = Modifier.width(8.dp))

                // Notas (si existen)
                val notes = trip.notes ?: ""
                if (notes.isNotBlank()) {
                    Text(
                        text = notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onTakeTrip(trip) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tomar viaje")
            }
        }
    }
}

@Composable
fun TripDetailItem(
    icon: ImageVector,
    text: String,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun TripStatusChip(status: String) {
    val (backgroundColor, textColor, icon) = when (status.lowercase()) {
        "pendiente" -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            Icons.Filled.AccountCircle
        )
        "en curso", "aceptado" -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Filled.Person
        )
        "completado" -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Filled.CheckCircle
        )
        "cancelado" -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Filled.Warning
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Filled.Face
        )
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TripCardPreview() {
    MaterialTheme {
        Surface {
            TripCard(
                trip = Trip(
                    id = 1,
                    pickup_location = "Centro Comercial Galerías",
                    pickup_latitude = 19.0,
                    pickup_longitude = -99.0,
                    dropoff_location = "Condesa, Ciudad de México",
                    dropoff_latitude = 19.0,
                    dropoff_longitude = -99.0,
                    notes = "Llevar paquete pequeño, no hay prisa",
                    passenger_id = 101,
                    driver_id = 201,
                    vehicle_id = 301,
                    status = "Pendiente",
                    fare = 150.0,
                    distance_km = 8.5,
                    duration_minutes = 25,
                    requested_at = "2024-01-15T10:30:00",
                    accepted_at = null,
                    started_at = null,
                    completed_at = null,
                    cancelled_at = null
                ),
                onClick = {},
                onEdit = {},
                onDelete = {},
                onTakeTrip = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TripsScreenPreview() {
    val fakeTrips = listOf(
        Trip(
            id = 1,
            pickup_location = "Aeropuerto Internacional",
            pickup_latitude = 0.0,
            pickup_longitude = 0.0,
            dropoff_location = "Hotel Downtown",
            dropoff_latitude = 0.0,
            dropoff_longitude = 0.0,
            notes = "Pasajero con equipaje especial",
            passenger_id = 1,
            driver_id = 1,
            vehicle_id = 1,
            status = "Completado",
            fare = 350.0,
            distance_km = 25.0,
            duration_minutes = 45,
            requested_at = "",
            accepted_at = null,
            started_at = null,
            completed_at = null,
            cancelled_at = null
        ),
        Trip(
            id = 2,
            pickup_location = "Estación Central",
            pickup_latitude = 0.0,
            pickup_longitude = 0.0,
            dropoff_location = "Parque Industrial",
            dropoff_latitude = 0.0,
            dropoff_longitude = 0.0,
            notes = "Recoger antes de las 3 PM",
            passenger_id = 2,
            driver_id = 2,
            vehicle_id = 2,
            status = "En curso",
            fare = 180.0,
            distance_km = 15.0,
            duration_minutes = 30,
            requested_at = "",
            accepted_at = null,
            started_at = null,
            completed_at = null,
            cancelled_at = null
        )
    )

    val fakeState = TripsUIState(
        isLoading = false,
        trips = fakeTrips,
        availableTrips = fakeTrips,
        error = null,
        isRefreshing = false,
        isFilterExpanded = false
    )

    MaterialTheme {
        Surface {
            TripsScreenContent(
                uiState = fakeState,
                selectedTripForDelete = null,
                onAddTrip = {},
                onEditTrip = {},
                onViewTrip = {},
                onDeleteTrip = {},
                onConfirmDelete = {},
                onCancelDelete = {},
                onRefresh = {},
                onClearError = {},
                onTakeTrip = {}
            )
        }
    }
}