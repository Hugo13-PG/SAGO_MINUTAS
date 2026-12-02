package com.sago.minutas.minutas.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.minutas.domain.CrearMinutaUseCase
import com.sago.minutas.minutas.domain.NuevaMinuta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MinutaFormViewModel @Inject constructor(
    private val crearMinutaUseCase: CrearMinutaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MinutaFormUiState())
    val uiState: StateFlow<MinutaFormUiState> = _uiState.asStateFlow()

    fun crearMinuta(
        cliente: String,
        clienteId: String? = null,
        vendedor: String,
        fecha: String,
        hora: String,
        detalles: String = "",
        talachear: Boolean = false,
        semaforear: Boolean = false,
        recolectarDesecho: Boolean = false,
        recolectarRenovado: Boolean = false,
    ) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = crearMinutaUseCase(
                NuevaMinuta(
                    cliente = cliente,
                    vendedor = vendedor,
                    clienteId = clienteId,
                    fecha = fecha,
                    hora = hora,
                    detalles = detalles,
                    actividades = com.sago.minutas.minutas.domain.Actividades(
                        talachear = talachear,
                        semaforear = semaforear,
                        recolectarDesecho = recolectarDesecho,
                        recolectarRenovado = recolectarRenovado,
                    ),
                )
            )
            _uiState.value = when (result) {
                is ApiResult.Success -> _uiState.value.copy(
                    isLoading = false,
                    minutaCreada = result.data,
                )
                ApiResult.NetworkError -> _uiState.value.copy(
                    isLoading = false,
                    error = "error_network",
                )
                is ApiResult.HttpError -> _uiState.value.copy(
                    isLoading = false,
                    error = result.code,
                )
                is ApiResult.UnknownError -> _uiState.value.copy(
                    isLoading = false,
                    error = "error_unknown",
                )
            }
        }
    }
}

data class MinutaFormUiState(
    val isLoading: Boolean = false,
    val minutaCreada: com.sago.minutas.minutas.domain.Minuta? = null,
    val error: String? = null,
)
