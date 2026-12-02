package com.sago.minutas.minutas.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.minutas.domain.ObtenerMinutaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MinutaDetailViewModel @Inject constructor(
    private val obtenerMinutaUseCase: ObtenerMinutaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MinutaDetailUiState())
    val uiState: StateFlow<MinutaDetailUiState> = _uiState.asStateFlow()

    fun cargarMinuta(id: String) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = obtenerMinutaUseCase(id)
            _uiState.value = when (result) {
                is ApiResult.Success -> _uiState.value.copy(
                    isLoading = false,
                    minuta = result.data,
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

data class MinutaDetailUiState(
    val isLoading: Boolean = false,
    val minuta: com.sago.minutas.minutas.domain.Minuta? = null,
    val error: String? = null,
)
