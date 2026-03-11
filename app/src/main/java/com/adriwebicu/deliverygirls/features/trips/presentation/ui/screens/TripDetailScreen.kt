package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripDetailViewModelFactory
import com.google.android.gms.location.LocationServices
import androidx.core.app.ActivityCompat
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    factory: TripDetailViewModelFactory,
    tripId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: TripDetailViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()
    val isDriver by viewModel.isDriver.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(tripId) {
        viewModel.loadTrip(tripId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Viaje", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

                    if (ActivityCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                            location?.let {
                                viewModel.sendPanicAlert(it.latitude, it.longitude)

                                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    vibrator.vibrate(
                                        VibrationEffect.createOneShot(
                                            500,
                                            VibrationEffect.DEFAULT_AMPLITUDE
                                        )
                                    )
                                } else {
                                    @Suppress("DEPRECATION")
                                    vibrator.vibrate(500)
                                }
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.error
            ) {
                Icon(Icons.Default.Warning, contentDescription = "Botón de Pánico")
            }
        }
    ) { padding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (uiState) {
                TripDetailViewModel.TripDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is TripDetailViewModel.TripDetailUiState.Error -> {
                    val message = (uiState as TripDetailViewModel.TripDetailUiState.Error).message
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(message, color = MaterialTheme.colorScheme.error)
                    }
                }

                is TripDetailViewModel.TripDetailUiState.Success -> {
                    val trip = (uiState as TripDetailViewModel.TripDetailUiState.Success).trip

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TripStatusSection(
                            status = trip.status,
                            enabled = isDriver,
                            onStatusChange = { newStatus ->
                                viewModel.updateStatus(newStatus)
                            }
                        )

                        Divider()

                        InfoRow("Origen", trip.pickup_location)
                        InfoRow("Destino", trip.dropoff_location)
                        InfoRow("Notas", trip.notes ?: "—")

                        Divider()

                        InfoRow("Pasajero ID", trip.passenger_id.toString())
                        InfoRow("Conductor ID", trip.driver_id?.toString() ?: "No asignado")
                        InfoRow("Tarifa", "$${trip.fare ?: 0}")
                        InfoRow("Distancia", "${trip.distance_km ?: 0} km")
                        InfoRow("Duración", "${trip.duration_minutes ?: 0} min")
                    }
                }

                TripDetailViewModel.TripDetailUiState.Deleted -> {
                    LaunchedEffect(Unit) {
                        onBack()
                    }
                }
            }
        }
    }
}

@Composable
fun TripStatusSection(
    status: String,
    enabled: Boolean,
    onStatusChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estado actual:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusChip(status)
            }

            if (enabled) {
                when (status.lowercase()) {
                    "requested", "pendiente" -> {
                        Button(
                            onClick = { onStatusChange("accepted") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("ACEPTAR VIAJE")
                        }
                    }
                    "accepted", "aceptado" -> {
                        Button(
                            onClick = { onStatusChange("in_progress") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("INICIAR VIAJE")
                        }
                    }
                    "in_progress", "en progreso" -> {
                        Button(
                            onClick = { onStatusChange("completed") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("COMPLETAR VIAJE")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StatusChip(status: String) {
    val (backgroundColor, textColor) = when (status.lowercase()) {
        "requested", "pendiente" -> Pair(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        "accepted", "aceptado" -> Pair(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        "in_progress", "en progreso" -> Pair(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        "completed", "completado" -> Pair(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        "cancelled", "cancelado" -> Pair(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> Pair(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
    }
}