package com.sago.minutas.minutas.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sago.minutas.R
import com.sago.minutas.auth.ui.SessionUiState
import com.sago.minutas.clientes.ui.ClienteListViewModel
import com.sago.minutas.core.session.Rol
import com.sago.minutas.core.ui.theme.SagoInk

@Composable
fun MinutaListScreen(
    onNuevaMinuta: () -> Unit,
    onLogout: () -> Unit,
    sessionUiState: SessionUiState,
    viewModel: MinutaListViewModel = hiltViewModel(),
    clienteViewModel: ClienteListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val rolTexto = when (sessionUiState) {
        is SessionUiState.Authenticated -> when (sessionUiState.rol) {
            Rol.GERENTE -> "Gerente"
            Rol.OPERADOR -> "Operador"
        }
        else -> "Desconocido"
    }

    val esGerente = sessionUiState is SessionUiState.Authenticated &&
        sessionUiState.rol == Rol.GERENTE

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.minuta_lista_titulo),
            style = MaterialTheme.typography.headlineMedium,
            color = SagoInk,
        )

        Text(
            text = "${stringResource(R.string.minuta_lista_rol)}: $rolTexto",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.error?.let { errorKey ->
            Text(
                text = stringResource(R.string.error_al_cargar_minutas, errorKey),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        if (state.items.isEmpty() && !state.isLoading) {
            Text(
                text = stringResource(R.string.minuta_lista_vacia),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp),
        ) {
            items(state.items) { minuta ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            /* navegar a detalle se maneja desde el NavHost con argumentos */
                        },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = minuta.cliente ?: stringResource(R.string.minuta_sin_cliente),
                            style = MaterialTheme.typography.titleMedium,
                            color = SagoInk,
                        )
                        Text(
                            text = "${stringResource(R.string.minuta_estatus)}: ${minuta.estatus}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = "${stringResource(R.string.minuta_fecha)}: ${minuta.fecha} ${minuta.hora}",
                            style = MaterialTheme.typography.labelMedium,
                        )

                        if (!esGerente && minuta.estatus == "Pendiente") {
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = {
                                        /* El operador intenta autorizar -> recibirá 403 del backend */
                                    },
                                ) {
                                    Text(text = stringResource(R.string.minuta_autorizar))
                                }
                                Button(
                                    onClick = {
                                        /* El operador intenta rechazar -> recibirá 403 del backend */
                                    },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = androidx.compose.ui.graphics.Color(0xFFE21C24),
                                    ),
                                ) {
                                    Text(text = stringResource(R.string.minuta_rechazar))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (esGerente) {
            Button(
                onClick = onNuevaMinuta,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(text = stringResource(R.string.minuta_nueva))
            }
        }

        TextButton(
            onClick = onLogout,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(text = stringResource(R.string.logout))
        }
    }
}
