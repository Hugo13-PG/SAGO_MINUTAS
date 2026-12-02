package com.sago.minutas.minutas.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.minutas.domain.ListarMinutasUseCase
import com.sago.minutas.minutas.domain.Meta
import com.sago.minutas.minutas.domain.Minuta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MinutaListViewModel @Inject constructor(
    private val listarMinutasUseCase: ListarMinutasUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MinutaListUiState())
    val uiState: StateFlow<MinutaListUiState> = _uiState.asStateFlow()

    fun cargarMinutas(
        page: Int = 1,
        limit: Int = 20,
        estatus: String? = null,
        cliente: String? = null,
        vendedor: String? = null,
    ) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            val result = listarMinutasUseCase(
                page = page,
                limit = limit,
                estatus = estatus,
                cliente = cliente,
                vendedor = vendedor,
            )
            _uiState.value = when (result) {
                is ApiResult.Success -> _uiState.value.copy(
                    isLoading = false,
                    items = result.data.items,
                    meta = result.data.meta,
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

data class MinutaListUiState(
    val isLoading: Boolean = false,
    val items: List<Minuta> = emptyList(),
    val meta: Meta? = null,
    val error: String? = null,
)
