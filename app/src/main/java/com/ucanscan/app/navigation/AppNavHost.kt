package com.ucanscan.app.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucanscan.app.viewmodel.LoginViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ucanscan.app.model.RolUsuario
import com.ucanscan.app.ui.screens.HomeScreen
import com.ucanscan.app.ui.screens.LoginScreen
import com.ucanscan.app.ui.screens.SectionScreen
import com.ucanscan.app.ui.screens.ReportsScreen
import com.ucanscan.app.ui.screens.ControlScreen
import com.ucanscan.app.ui.screens.InventoryScreen
import com.ucanscan.app.ui.screens.ScannerScreen
import com.ucanscan.app.ui.screens.MovementsScreen
import com.ucanscan.app.ui.screens.RegistroScreen
import com.ucanscan.app.ui.screens.RecuperacionScreen
import com.ucanscan.app.ui.screens.PerfilScreen
import com.ucanscan.app.ui.screens.BitcoinScreen

object Routes {
    const val LOGIN = "login"
    const val USERS_ADMIN = "users_admin"
    const val BITCOIN = "bitcoin"
    const val RECOVERY = "recovery"
    const val PROFILE = "profile"
    const val HOME = "home"
    const val INVENTORY = "inventory"
    const val SCANNER = "scanner"
    const val MOVEMENTS = "movements"
    const val CONTROL = "control"
    const val REPORTS = "reports"
}

@Composable
fun AppNavHost() {

    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()

    // El rol se comparte entre el menu y la navegacion.
    var rolActual by remember {
        mutableStateOf(RolUsuario.OPERADOR)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {

        composable(Routes.LOGIN) {
            LoginScreen(
                loginViewModel = loginViewModel,
                onRecovery = { navController.navigate(Routes.RECOVERY) },
                onEnter = { rolDeServidor ->
                    rolActual = rolDeServidor

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.USERS_ADMIN) {
            val token = loginViewModel.tokenActual()
            if (rolActual == RolUsuario.ADMINISTRADOR && token != null) {
                RegistroScreen(token = token, onBack = { navController.popBackStack() })
            } else {
                SectionScreen(
                    title = "Administrar usuarios",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.BITCOIN) {
            // Esta pantalla solo forma parte del menu del administrador.
            if (rolActual == RolUsuario.ADMINISTRADOR && loginViewModel.tokenActual() != null) {
                BitcoinScreen(onBack = { navController.popBackStack() })
            } else {
                SectionScreen(
                    title = "Precio del Bitcoin",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.RECOVERY) {
            RecuperacionScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            val token = loginViewModel.tokenActual()
            if (token != null) {
                PerfilScreen(
                    token = token,
                    onBack = { navController.popBackStack() },
                    alCambiarNombre = loginViewModel::actualizarNombre
                )
            } else {
                // No mostramos informacion privada sin una sesion valida.
                SectionScreen(
                    title = "Mi perfil",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.HOME) {
            HomeScreen(
                rolSeleccionado = rolActual,
                onOpenSection = { ruta ->
                    // Comprobar permiso antes de navegar.
                    if (puedeAcceder(rolActual, ruta)) {
                        navController.navigate(ruta)
                    }
                },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onLogout = {
                    loginViewModel.cerrarSesion()
                    rolActual = RolUsuario.OPERADOR

                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.INVENTORY) {
            if (puedeAcceder(rolActual, Routes.INVENTORY)) {
                InventoryScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                SectionScreen(
                    title = "Inventario",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.SCANNER) {
            if (puedeAcceder(rolActual, Routes.SCANNER)) {
                ScannerScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                SectionScreen(
                    title = "Escaner",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.MOVEMENTS) {
            if (puedeAcceder(rolActual, Routes.MOVEMENTS)) {
                MovementsScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                SectionScreen(
                    title = "Movimientos",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.CONTROL) {
            if (puedeAcceder(rolActual, Routes.CONTROL)) {
                ControlScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                SectionScreen(
                    title = "Control y alertas",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.REPORTS) {
            if (puedeAcceder(rolActual, Routes.REPORTS)) {
                ReportsScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                SectionScreen(
                    title = "Reportes",
                    permitido = false,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
