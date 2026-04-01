package com.adriwebicu.deliverygirls.core.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.adriwebicu.deliverygirls.core.auth.TokenManager
import com.adriwebicu.deliverygirls.features.panic.presentation.viewmodels.PanicViewModel
import com.adriwebicu.deliverygirls.ui.lazy.Screen
import kotlinx.coroutines.launch
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sidebar(
    navController: NavHostController,
    tokenManager: TokenManager,
    panicViewModel: PanicViewModel,
    userRole: String,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showPanicDialog by remember { mutableStateOf(false) }
    var isSendingPanic by remember { mutableStateOf(false) }

    val currentRoute = navController.currentDestination?.route
    val uiState by panicViewModel.uiState.collectAsState()

    val isPassenger = userRole.equals("PASSENGER", ignoreCase = true)
    val isDriver = userRole.equals("DRIVER", ignoreCase = true)
    val isAdmin = userRole.equals("ADMIN", ignoreCase = true)

    LaunchedEffect(uiState.error) {
        if (uiState.error != null) isSendingPanic = false
    }

    LaunchedEffect(uiState.lastPanicAlert) {
        if (uiState.lastPanicAlert != null) isSendingPanic = false
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp),
                drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                when {
                    isAdmin -> {
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            label = { Text("Panel de Pánicos") },
                            selected = currentRoute == Screen.AdminPanic.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(Screen.AdminPanic.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    isDriver -> {
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.List, contentDescription = null) },
                            label = { Text("Mis Viajes") },
                            selected = currentRoute == Screen.TripsList.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(Screen.TripsList.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.DirectionsCar, contentDescription = null) },
                            label = { Text("Viajes Disponibles") },
                            selected = currentRoute == Screen.AvailableTrips.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(Screen.AvailableTrips.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            label = { Text("Botón de Pánico") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                showPanicDialog = true
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    isPassenger -> {
                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.List, contentDescription = null) },
                            label = { Text("Mis Viajes") },
                            selected = currentRoute == Screen.TripsList.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(Screen.TripsList.route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        NavigationDrawerItem(
                            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            label = { Text("Botón de Pánico") },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                showPanicDialog = true
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    label = { Text("Cerrar Sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        tokenManager.clear()
                        onLogout()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        },
        content = {
            Scaffold(
                topBar = {
                    if (currentRoute != Screen.Login.route && currentRoute != Screen.Splash.route) {
                        TopAppBar(
                            title = {
                                Text(
                                    when {
                                        isAdmin -> "Panel de Administración"
                                        isDriver -> "Conductora"
                                        isPassenger -> "Pasajera"
                                        else -> "Delivery Girls"
                                    }
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } }
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menú")
                                }
                            }
                        )
                    }
                }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues)) {
                    content()
                }
            }
        }
    )

    if (showPanicDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isSendingPanic) showPanicDialog = false
            },
            title = { Text("Botón de Pánico", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("¿Estás segura de que quieres activar el botón de pánico?")
                    Text("Se notificará a la administradora con tu ubicación actual.")
                    if (isSendingPanic) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                    if (uiState.error != null && isSendingPanic) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Error: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPanicDialog = false
                        isSendingPanic = true
                        panicViewModel.sendPanicAlertWithGps()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    enabled = !isSendingPanic
                ) {
                    Text("ACTIVAR")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPanicDialog = false
                        isSendingPanic = false
                    },
                    enabled = !isSendingPanic
                ) {
                    Text("CANCELAR")
                }
            }
        )
    }
}