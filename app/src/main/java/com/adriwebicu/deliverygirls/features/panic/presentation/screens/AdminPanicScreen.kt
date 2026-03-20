package com.adriwebicu.deliverygirls.features.panic.presentation.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.features.panic.domain.entities.PanicAlert
import kotlinx.coroutines.delay
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanicScreen(viewModel: PanicViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val newAlert by viewModel.newPanicAlert.collectAsState(initial = null)

    var showNewAlertDialog by remember { mutableStateOf(false) }
    var currentNewAlert by remember { mutableStateOf<PanicAlert?>(null) }

    LaunchedEffect(Unit) {
        Timber.d("AdminPanicScreen - Initializing, loading all panics and starting SSE")
        viewModel.loadAllPanics()
        viewModel.startObservingAlerts()
    }

    LaunchedEffect(newAlert) {
        if (newAlert != null) {
            Timber.d("AdminPanicScreen - New alert detected: ID=${newAlert!!.id}")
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
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("¡EMERGENCIA DETECTADA!", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column {
                    Text("Conductora: ${currentNewAlert!!.driverName ?: "N/A"}", fontWeight = FontWeight.Bold)
                    Text("Pasajera: ${currentNewAlert!!.passengerName ?: "N/A"}")
                    Text("Ubicación: ${currentNewAlert!!.driverLatitude}, ${currentNewAlert!!.driverLongitude}", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewAlertDialog = false
                        currentNewAlert = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("VER DETALLES")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Panel de Emergencias",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.secondary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    Timber.d("AdminPanicScreen - Refresh button clicked")
                    viewModel.loadAllPanics()
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.Black,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Recargar")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            when {
                uiState.isLoading && uiState.allPanics.isEmpty() -> {
                    Timber.d("AdminPanicScreen - Loading state, no panics yet")
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                    }
                }
                uiState.allPanics.isEmpty() -> {
                    Timber.d("AdminPanicScreen - No panics to display")
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(64.dp))
                        Spacer(Modifier.height(16.dp))
                        Text("Todo bajo control", style = MaterialTheme.typography.titleMedium)
                        Text("No hay alertas activas en este momento", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                else -> {
                    Timber.d("AdminPanicScreen - Displaying ${uiState.allPanics.size} panics")
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = uiState.allPanics.sortedByDescending { it.id },
                            key = { it.id }
                        ) { panic ->
                            PanicCard(
                                panic = panic,
                                isNew = panic.id == newAlert?.id,
                                onResolve = {
                                    Timber.d("AdminPanicScreen - Resolving panic ID: ${panic.id}")
                                    viewModel.updatePanicStatus(panic.id, "resuelta")
                                }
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
    val isPending = panic.status.lowercase() == "pendiente"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = if (isPending) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPending) 8.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                if (isPending) MaterialTheme.colorScheme.secondary else Color.Gray,
                                CircleShape
                            )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ALERTA #${panic.id}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = if (isPending) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isPending) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = CircleShape
                    ) {
                        Text(
                            "ACTIVA",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = Color.Black,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UserDetailItem(
                    icon = Icons.Default.Person,
                    label = "Conductora",
                    name = panic.driverName ?: "Desconocida",
                    email = panic.driverEmail,
                    phone = panic.driverPhone
                )
                UserDetailItem(
                    icon = Icons.Default.PersonOutline,
                    label = "Pasajera",
                    name = panic.passengerName ?: "Desconocida",
                    email = panic.passengerEmail,
                    phone = panic.passengerPhone
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = if (isPending) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "ESTADO: ${panic.status.uppercase()}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isPending) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${panic.driverLatitude}, ${panic.driverLongitude}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = panic.date,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 8.dp)
            )

            if (isPending) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onResolve,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text("Marcar como Resuelta", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
fun UserDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    name: String,
    email: String?,
    phone: String?
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (!email.isNullOrEmpty()) {
                Text(email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
            if (!phone.isNullOrEmpty()) {
                Text(phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
    }
}