package com.sago.minutas.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sago.minutas.R

/**
 * Traduce la clave que exponen los ViewModels (`error_network`, el código HTTP, ...) a un texto
 * localizado. Las claves que no conocemos (por ejemplo `VALIDATION_ERROR`) se muestran tal cual para
 * no ocultar el motivo real que devuelve la API.
 */
@Composable
fun mensajeError(errorKey: String): String = when (errorKey) {
    "error_network" -> stringResource(R.string.error_network)
    "error_unknown" -> stringResource(R.string.error_unknown)
    "error_foto" -> stringResource(R.string.error_al_leer_foto)
    "401" -> stringResource(R.string.error_unauthorized)
    "403" -> stringResource(R.string.error_forbidden)
    else -> errorKey
}
