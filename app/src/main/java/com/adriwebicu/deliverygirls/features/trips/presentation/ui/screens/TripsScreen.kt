package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel
import com.adriwebicu.deliverygirls.ui.theme.*

@Composable
fun TripsScreen(
    viewModel: TripsViewModel = hiltViewModel(),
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
            viewModel.refreshTrips(isRefreshing = true)
            viewModel.loadAvailableTrips()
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
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "TaxiGirls",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = onAddTrip,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo viaje", modifier = Modifier.size(32.dp))
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && !uiState.isRefreshing && uiState.trips.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(strokeWidth = 4.dp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                uiState.trips.isEmpty() && uiState.availableTrips.isEmpty() && !uiState.isLoading -> {
                    EmptyStateView(onAddTrip)
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp, top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (uiState.trips.isNotEmpty()) {
                            item {
                                SectionHeader("Mis Viajes Activos", Icons.Default.Person)
                            }
                            items(uiState.trips) { trip ->
                                TripCardModern(
                                    trip = trip,
                                    onClick = { onViewTrip(trip) },
                                    onEdit = { onEditTrip(trip) },
                                    onTakeTrip = { onTakeTrip(trip) },
                                    showTakeButton = false
                                )
                            }
                        }

                        if (uiState.availableTrips.isNotEmpty()) {
                            item {
                                SectionHeader("Viajes Disponibles", Icons.Default.LocationOn)
                            }
                            items(uiState.availableTrips) { trip ->
                                TripCardModern(
                                    trip = trip,
                                    onClick = { onViewTrip(trip) },
                                    onEdit = { onEditTrip(trip) },
                                    onTakeTrip = { onTakeTrip(trip) },
                                    showTakeButton = true
                                )
                            }
                        }

                        if (uiState.isRefreshing) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Error Snackbar-like card (Lo moví al final para que siempre esté encima)
            AnimatedVisibility(
                visible = uiState.error != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter).zIndex(1f)
            ) {
                uiState.error?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(12.dp))
                            Text(error, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = onClearError) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar")
                            }
                        }
                    }
                }
            }

            // Delete Dialog
            selectedTripForDelete?.let { trip ->
                AlertDialog(
                    onDismissRequest = onCancelDelete,
                    confirmButton = {
                        Button(onClick = { onConfirmDelete(trip) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = { TextButton(onClick = onCancelDelete) { Text("Cancelar") } },
                    title = { Text("¿Eliminar viaje?") },
                    text = { Text("Esta acción no se puede deshacer.") }
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun EmptyStateView(onAddTrip: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(120.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.DirectionsCar, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(24.dp))
        Text("¡Todo despejado!", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
        Text(
            "No hay viajes en este momento.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onAddTrip, shape = RoundedCornerShape(12.dp)) {
            Text("Crear mi primer viaje")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripCardModern(
    trip: Trip,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onTakeTrip: (Trip) -> Unit,
    showTakeButton: Boolean
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TripStatusChipModern(trip.status)
                
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = null)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Editar") },
                            onClick = { showMenu = false; onEdit() },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Route Visualization
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.TripOrigin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.width(2.dp).height(30.dp).background(
                        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
                    ))
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                }
                
                Spacer(Modifier.width(16.dp))
                
                Column {
                    Text(trip.pickup_location, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(20.dp))
                    Text(trip.dropoff_location, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TripStatItem(Icons.Default.Timer, "${trip.duration_minutes ?: 0} min")
                TripStatItem(Icons.Default.Route, "${trip.distance_km ?: 0.0} km")
                TripStatItem(Icons.Default.Payments, "$${trip.fare ?: 0}")
            }

            if (showTakeButton) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onTakeTrip(trip) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Text("Aceptar Viaje", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TripStatItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun TripStatusChipModern(status: String) {
    val color = when (status.lowercase()) {
        "requested", "pendiente" -> StatusPending
        "accepted", "aceptado" -> StatusAccepted
        "in_progress", "en progreso" -> StatusInProgress
        "completed", "completado" -> StatusCompleted
        else -> StatusCancelled
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            color = color,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        )
    }
}