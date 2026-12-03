package com.sago.minutas.minutas.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sago.minutas.R
import com.sago.minutas.core.ui.mensajeError
import com.sago.minutas.clientes.ui.ClienteDropdown
import com.sago.minutas.clientes.ui.ClienteListViewModel
import com.sago.minutas.core.ui.theme.SagoInk

@Composable
fun MinutaFormScreen(
    onMinutaCreada: (com.sago.minutas.minutas.domain.Minuta) -> Unit,
    onVolver: () -> Unit,
    vendedorSugerido: String? = null,
    viewModel: MinutaFormViewModel = hiltViewModel(),
    clienteViewModel: ClienteListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var clienteId by remember { mutableStateOf("") }
    var clienteNombre by remember { mutableStateOf("") }
    var vendedor by remember(vendedorSugerido) { mutableStateOf(vendedorSugerido.orEmpty()) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var detalles by remember { mutableStateOf("") }
    var talachear by remember { mutableStateOf(false) }
    var semaforear by remember { mutableStateOf(false) }
    var recolectarDesecho by remember { mutableStateOf(false) }
    var recolectarRenovado by remember { mutableStateOf(false) }

    LaunchedEffect(state.minutaCreada) {
        state.minutaCreada?.let(onMinutaCreada)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.minuta_formulario_titulo),
            style = MaterialTheme.typography.headlineMedium,
            color = SagoInk,
        )

        ClienteDropdown(
            onClienteSeleccionado = { id, nombre ->
                clienteId = id
                clienteNombre = nombre
            },
            clienteSeleccionado = if (clienteId.isNotEmpty()) clienteId else null,
            viewModel = clienteViewModel,
        )

        TextField(
            value = vendedor,
            onValueChange = { vendedor = it },
            label = { Text(text = stringResource(R.string.minuta_campo_vendedor)) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text(text = stringResource(R.string.minuta_campo_fecha)) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = hora,
            onValueChange = { hora = it },
            label = { Text(text = stringResource(R.string.minuta_campo_hora)) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = detalles,
            onValueChange = { detalles = it },
            label = { Text(text = stringResource(R.string.minuta_campo_detalles)) },
            modifier = Modifier.fillMaxWidth(),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.minuta_campo_actividades),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilaActividad(
                texto = stringResource(R.string.minuta_actividad_talachear),
                marcada = talachear,
                onMarcar = { talachear = it },
            )
            FilaActividad(
                texto = stringResource(R.string.minuta_actividad_semaforear),
                marcada = semaforear,
                onMarcar = { semaforear = it },
            )
            FilaActividad(
                texto = stringResource(R.string.minuta_actividad_recolectar_desecho),
                marcada = recolectarDesecho,
                onMarcar = { recolectarDesecho = it },
            )
            FilaActividad(
                texto = stringResource(R.string.minuta_actividad_recolectar_renovado),
                marcada = recolectarRenovado,
                onMarcar = { recolectarRenovado = it },
            )
        }

        state.error?.let { errorKey ->
            Text(
                text = stringResource(R.string.error_al_crear_minuta, mensajeError(errorKey)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        Button(
            onClick = {
                viewModel.crearMinuta(
                    cliente = clienteNombre,
                    clienteId = clienteId.takeIf { it.isNotBlank() },
                    vendedor = vendedor,
                    fecha = fecha,
                    hora = hora,
                    detalles = detalles,
                    talachear = talachear,
                    semaforear = semaforear,
                    recolectarDesecho = recolectarDesecho,
                    recolectarRenovado = recolectarRenovado,
                )
            },
            enabled = !state.isLoading && clienteId.isNotBlank() && vendedor.isNotBlank() && fecha.isNotBlank() && hora.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.minuta_boton_crear))
        }

        TextButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(text = stringResource(R.string.minuta_boton_volver))
        }
    }
}

@Composable
private fun FilaActividad(
    texto: String,
    marcada: Boolean,
    onMarcar: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = marcada,
                onValueChange = onMarcar,
                role = Role.Checkbox,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = marcada,
            onCheckedChange = null,
        )
        Text(text = texto)
    }
}
