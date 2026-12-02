package com.sago.minutas.navigation

import androidx.activity.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sago.minutas.R
import com.sago.minutas.auth.ui.LoginScreen
import com.sago.minutas.auth.ui.SessionUiState
import com.sago.minutas.auth.ui.SessionViewModel
import com.sago.minutas.clientes.ui.ClienteListViewModel
import com.sago.minutas.core.session.Rol
import com.sago.minutas.minutas.ui.detail.MinutaDetailScreen
import com.sago.minutas.minutas.ui.detail.MinutaDetailViewModel
import com.sago.minutas.minutas.ui.form.MinutaFormScreen
import com.sago.minutas.minutas.ui.form.MinutaFormViewModel
import com.sago.minutas.minutas.ui.list.MinutaListScreen
import com.sago.minutas.minutas.ui.list.MinutaListViewModel
import com.sago.minutas.minutas.ui.gerente.MinutaBandejaGerenteScreen
import com.sago.minutas.minutas.ui.gerente.MinutaBandejaGerenteViewModel
import com.sago.minutas.uisago.screens.PantallaDiseñoSAGO

@Composable
fun SagoNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState = sessionViewModel.state.collectAsStateWithLifecycle().value

    if (sessionState is SessionUiState.Loading) {
        PantallaDiseñoSAGO()
        return
    }

    val startDestination = when (sessionState) {
        is SessionUiState.Authenticated -> if (sessionState.rol == Rol.GERENTE) {
            Route.MINUTA_BANDEJA_GERENTE
        } else {
            Route.MINUTA_LISTA
        }
        else -> Route.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Route.LOGIN) {
            LoginScreen(
                onLoginSuccess = { usuario ->
                    navController.navigate(
                        if (usuario.rol == Rol.GERENTE) {
                            Route.MINUTA_BANDEJA_GERENTE
                        } else {
                            Route.MINUTA_LISTA
                        }
                    ) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Route.MINUTA_LISTA) {
            MinutaListScreen(
                onNuevaMinuta = {
                    navController.navigate(Route.MINUTA_FORMULARIO)
                },
                onLogout = {
                    sessionViewModel.onLogout()
                    navController.navigate(Route.LOGIN) {
                        popUpTo(Route.MINUTA_LISTA) { inclusive = true }
                    }
                },
                sessionUiState = sessionState,
                viewModel = hiltViewModel(),
            )
        }

        composable(Route.MINUTA_FORMULARIO) {
            MinutaFormScreen(
                onMinutaCreada = { minuta ->
                    navController.navigate(Route.MINUTA_LISTA) {
                        popUpTo(Route.MINUTA_FORMULARIO) { inclusive = true }
                    }
                },
                onVolver = {
                    navController.navigate(Route.MINUTA_LISTA) {
                        popUpTo(Route.MINUTA_FORMULARIO) { inclusive = true }
                    }
                },
                viewModel = hiltViewModel(),
                clienteViewModel = hiltViewModel(),
            )
        }

        composable(Route.MINUTA_DETALLE) { backStackEntry ->
            val activity = LocalActivity.current
            val minutaId = backStackEntry.arguments?.getString("minutaId") ?: ""
            if (minutaId.isBlank()) {
                MinutaListScreen(
                    onNuevaMinuta = {
                        navController.navigate(Route.MINUTA_FORMULARIO)
                    },
                    onLogout = {
                        sessionViewModel.onLogout()
                        navController.navigate(Route.LOGIN) {
                            popUpTo(Route.MINUTA_LISTA) { inclusive = true }
                        }
                    },
                    sessionUiState = sessionState,
                    viewModel = hiltViewModel(),
                )
            } else {
                MinutaDetailScreen(
                    minutaId = minutaId,
                    onVolver = {
                        navController.navigate(Route.MINUTA_LISTA) {
                            popUpTo(Route.MINUTA_DETALLE) { inclusive = true }
                        }
                    },
                    activity = activity,
                    viewModel = hiltViewModel(),
                )
            }
        }

        composable(Route.MINUTA_BANDEJA_GERENTE) {
            MinutaBandejaGerenteScreen(
                onVolver = {
                    sessionViewModel.onLogout()
                    navController.navigate(Route.LOGIN) {
                        popUpTo(Route.MINUTA_BANDEJA_GERENTE) { inclusive = true }
                    }
                },
                viewModel = hiltViewModel(),
            )
        }
    }
}
