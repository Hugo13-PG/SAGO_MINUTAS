package com.sago.minutas.minutas.ui.gerente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.sago.minutas.core.session.Rol
import com.sago.minutas.core.ui.theme.SagoInk

@Composable
fun MinutaBandejaGerenteScreen(
    onVolver: () -> Unit,
    viewModel: MinutaBandejaGerenteViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    viewModel.cargarMinutasPendientes()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.minuta_bandeja_gerente_titulo),
            style = MaterialTheme.typography.headlineMedium,
            color = SagoInk,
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
                text = stringResource(R.string.minuta_bandeja_vacia),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        state.items.forEach { minuta ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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

                    if (minuta.estatus == "Pendiente") {
                        RowBotonesEstatus(
                            minutaId = minuta.id,
                            onEstatusCambiado = { viewModel.cambiarEstatusMinuta(it.id, it.estatus) },
                        )
                    }
                }
            }
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(text = stringResource(R.string.minuta_boton_volver))
        }
    }
}

@Composable
private fun RowBotonesEstatus(
    minutaId: String,
    onEstatusCambiado: (com.sago.minutas.minutas.domain.Minuta) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Button(
            onClick = {
                onEstatusCambiado(
                    com.sago.minutas.minutas.domain.Minuta(
                        id = minutaId,
                        cliente = "",
                        vendedor = "",
                        clienteId = null,
                        clienteNombre = null,
                        vendedorId = null,
                        vendedorNombre = null,
                        fecha = "",
                        fechaISO = null,
                        hora = "",
                        detalles = "",
                        actividades = com.sago.minutas.minutas.domain.Actividades(),
                        estatus = "Autorizado",
                        fotoUrl = null,
                        ubicacion = null,
                        createdAt = null,
                        updatedAt = null,
                    )
                )
            },
        ) {
            Text(text = stringResource(R.string.minuta_autorizar))
        }

        Button(
            onClick = {
                onEstatusCambiado(
                    com.sago.minutas.minutas.domain.Minuta(
                        id = minutaId,
                        cliente = "",
                        vendedor = "",
                        clienteId = null,
                        clienteNombre = null,
                        vendedorId = null,
                        vendedorNombre = null,
                        fecha = "",
                        fechaISO = null,
                        hora = "",
                        detalles = "",
                        actividades = com.sago.minutas.minutas.domain.Actividades(),
                        estatus = "Rechazado",
                        fotoUrl = null,
                        ubicacion = null,
                        createdAt = null,
                        updatedAt = null,
                    )
                )
            },
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFE21C24),
            ),
        ) {
            Text(text = stringResource(R.string.minuta_rechazar))
        }
    }
}
