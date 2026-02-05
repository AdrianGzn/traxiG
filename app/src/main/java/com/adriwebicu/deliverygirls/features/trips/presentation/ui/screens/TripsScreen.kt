package com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adriwebicu.deliverygirls.features.trips.domain.models.Trip
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModel
import com.adriwebicu.deliverygirls.features.trips.presentation.viewmodels.TripsViewModelFactory
import com.adriwebicu.deliverygirls.features.trips.presentation.ui.screens.TripsUIState

@Composable
fun TripsScreen(
    factory: TripsViewModelFactory
) {
    val viewModel: TripsViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    TripsScreenContent(state = state)
}



@Composable
fun TripsScreenContent(
    state: TripsUIState,
    onAddTrip: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mis viajes",
                style = MaterialTheme.typography.titleLarge
            )
            Button(onClick = onAddTrip) {
                Text(text = "Agregar nuevo")
            }
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null -> {
                Text(
                    text = state.error ?: "Error desconocido",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.error
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.trips) { trip ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = trip.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                trip.instructions.forEach {
                                    Text(
                                        text = "• $it",
                                        style = MaterialTheme.typography.bodyMedium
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



@Preview(showBackground = true)
@Composable
fun TripsScreenPreview() {
    val fakeTrips = listOf(
        Trip(
            exerciseId = "1",
            name = "Viaje al Centro (tuxtla)",
            gifUrl = "",
            targetMuscles = emptyList(),
            instructions = listOf("5 min")
        ),
        Trip(
            exerciseId = "2",
            name = "Viaje a Chedraui",
            gifUrl = "",
            targetMuscles = emptyList(),
            instructions = listOf("15 min")
        )
    )

    val fakeState = TripsUIState(
        isLoading = false,
        trips = fakeTrips,
        error = null
    )

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            TripsScreenContent(state = fakeState) // ✅ solo UI pura
        }
    }
}
