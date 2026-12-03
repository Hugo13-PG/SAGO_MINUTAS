package com.sago.minutas.minutas.ui.detail

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sago.minutas.R
import com.sago.minutas.core.ui.mensajeError
import com.sago.minutas.core.ui.BadgeSinSincronizar
import com.sago.minutas.core.ui.theme.SagoInk

@Composable
fun MinutaDetailScreen(
    minutaId: String,
    onVolver: () -> Unit,
    viewModel: MinutaDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(minutaId) {
        if (minutaId.isNotBlank()) {
            viewModel.cargarMinuta(minutaId)
        }
    }

    val capturarFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.subirFoto(minutaId, uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.minuta_detalle_titulo, minutaId),
            style = MaterialTheme.typography.headlineMedium,
            color = SagoInk,
        )

        state.error?.let { errorKey ->
            Text(
                text = stringResource(R.string.error_al_cargar_minutas, mensajeError(errorKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.isLoading || (state.minuta == null && state.isRefreshing)) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        state.minuta?.let { minuta ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.minuta_campo_cliente),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = minuta.cliente ?: stringResource(R.string.minuta_sin_cliente),
                    style = MaterialTheme.typography.titleMedium,
                    color = SagoInk,
                )

                Text(
                    text = stringResource(R.string.minuta_campo_vendedor),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = minuta.vendedor ?: stringResource(R.string.minuta_sin_cliente),
                    style = MaterialTheme.typography.bodyMedium,
                )

                Text(
                    text = stringResource(R.string.minuta_estatus),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = minuta.estatus,
                    style = MaterialTheme.typography.titleMedium,
                    color = SagoInk,
                )

                if (minuta.pendienteSync) {
                    BadgeSinSincronizar()
                }

                Text(
                    text = "${stringResource(R.string.minuta_fecha)}: ${minuta.fecha} ${minuta.hora}",
                    style = MaterialTheme.typography.bodyMedium,
                )

                minuta.detalles.takeIf { it.isNotEmpty() }?.let { detalles ->
                    Text(
                        text = stringResource(R.string.minuta_campo_detalles),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = detalles,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                // Foto de la minuta
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.minuta_foto),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (minuta.fotoUrl != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Foto: ${minuta.fotoUrl}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = SagoInk,
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { capturarFotoLauncher.launch(arrayOf("image/*")) },
                        enabled = !state.subiendoFoto && state.minuta?.pendienteSync == false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.minuta_subir_foto))
                    }

                    if (minuta.pendienteSync) {
                        Text(
                            text = stringResource(R.string.minuta_foto_espera_sync),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    state.fotoError?.let { errorKey ->
                        Text(
                            text = stringResource(R.string.error_al_subir_foto, mensajeError(errorKey)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        if (!state.isLoading && !state.isRefreshing && state.minuta == null && state.error == null) {
            Text(
                text = stringResource(R.string.minuta_no_encontrada),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        TextButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(text = stringResource(R.string.minuta_boton_volver))
        }
    }
}
