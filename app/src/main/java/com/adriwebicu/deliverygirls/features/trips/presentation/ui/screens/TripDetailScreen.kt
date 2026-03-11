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

                    // ✅ Validación de permisos antes de usar lastLocation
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
                        InfoRow("Vehículo ID", trip.vehicle_id?.toString() ?: "No asignado")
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
    Column {
        Text("Estado actual: $status")
        if (enabled) {
            Button(onClick = { onStatusChange("completed") }) {
                Text("Marcar como completado")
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

@Preview(showBackground = true)
@Composable
fun TripDetailPreview() {
    val fakeTrip = Trip(
        id = 1,
        pickup_location = "Centro",
        pickup_latitude = 0.0,
        pickup_longitude = 0.0,
        dropoff_location = "Condesa",
        dropoff_latitude = 0.0,
        dropoff_longitude = 0.0,
        notes = "Sin notas",
        passenger_id = 1,
        driver_id = 2,
        vehicle_id = null,
        status = "requested",
        fare = null,
        distance_km = null,
        duration_minutes = null,
        requested_at = "2026-02-14T08:00:00",
        accepted_at = null,
        started_at = null,
        completed_at = null,
        cancelled_at = null
    )

    MaterialTheme {
        TripStatusSection(
            status = fakeTrip.status,
            enabled = true,
            onStatusChange = {}
        )
    }
}
