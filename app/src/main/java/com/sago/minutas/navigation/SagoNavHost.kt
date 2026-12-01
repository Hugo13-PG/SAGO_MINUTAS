package com.sago.minutas.navigation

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
import com.sago.minutas.uisago.screens.PantallaDiseñoSAGO

@Composable
fun SagoNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()

    if (sessionState is SessionUiState.Loading) {
        SplashScreen()
        return
    }

    val startDestination = if (sessionState is SessionUiState.Authenticated) {
        Route.MINUTA
    } else {
        Route.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Route.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Route.MINUTA) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(Route.MINUTA) {
            Box(modifier = Modifier.fillMaxSize()) {
                PantallaDiseñoSAGO()

                Button(
                    onClick = {
                        sessionViewModel.onLogout()
                        navController.navigate(Route.LOGIN) {
                            popUpTo(Route.MINUTA) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                ) {
                    Text(text = stringResource(R.string.logout))
                }
            }
        }
    }
}
