package com.adriwebicu.deliverygirls.core.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Settings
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sidebar(
    navController: NavHostController,
    tokenManager: TokenManager,
    panicViewModel: PanicViewModel,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showPanicDialog by remember { mutableStateOf(false) }

    // Obtener el rol del usuario
    val userRole = remember { tokenManager.getRoleFromToken() }
    val isAdmin = userRole == "admin"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp),
                drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                if (isAdmin) {
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Panel de Pánicos") },
                        selected = navController.currentBackStackEntry?.destination?.route == Screen.AdminPanic.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.AdminPanic.route) {
                                popUpTo(Screen.AdminPanic.route) { inclusive = true }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Opción adicional para admin (opcional)
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Configuración") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            // Navegar a configuración si existe
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                    // Opciones para pasajera/conductora
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Mis Viajes") },
                        selected = navController.currentBackStackEntry?.destination?.route == Screen.TripsList.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.TripsList.route) {
                                popUpTo(Screen.TripsList.route) { inclusive = true }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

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

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Opción común para ambos roles: Cerrar Sesión
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    label = { Text("Cerrar Sesión") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        tokenManager.clearToken()
                        onLogout()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        },
        content = {
            Scaffold(
                topBar = {
                    if (navController.currentBackStackEntry?.destination?.route != Screen.Login.route) {
                        TopAppBar(
                            title = {
                                Text(
                                    if (isAdmin) "Panel de Administración"
                                    else "Delivery Girls"
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menú")
                                }
                            }
                        )
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier.padding(paddingValues)
                ) {
                    content()
                }
            }
        }
    )

    if (showPanicDialog) {
        AlertDialog(
            onDismissRequest = { showPanicDialog = false },
            title = {
                Text(
                    text = "Botón de Pánico",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("¿Estás segura de que quieres activar el botón de pánico? Se notificará a la administradora con tu ubicación actual.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPanicDialog = false
                        panicViewModel.showPanicConfirmation()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("ACTIVAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPanicDialog = false }) {
                    Text("CANCELAR")
                }
            }
        )
    }
}