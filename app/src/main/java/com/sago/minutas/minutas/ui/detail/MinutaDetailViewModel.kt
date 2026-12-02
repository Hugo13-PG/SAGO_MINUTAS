package com.sago.minutas.minutas.ui.detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.minutas.domain.ObtenerMinutaUseCase
import com.sago.minutas.minutas.domain.SubirFotoMinutaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@HiltViewModel
class MinutaDetailViewModel @Inject constructor(
    private val obtenerMinutaUseCase: ObtenerMinutaUseCase,
    private val subirFotoMinutaUseCase: SubirFotoMinutaUseCase,
    @ApplicationContext private val context: Context,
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

    fun subirFoto(id: String, fotoUri: Uri) {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true, fotoError = null)

        viewModelScope.launch {
            val inputStream = context.contentResolver.openInputStream(fotoUri)
            if (inputStream == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    fotoError = "error_foto",
                )
                return@launch
            }
            val bytes = inputStream.use { it.readBytes() }
            val requestBody = bytes.toRequestBody("image/*".toMediaType())
            val parte = MultipartBody.Part.createFormData("foto", "foto.jpg", requestBody)

            val result = subirFotoMinutaUseCase(id, parte)
            _uiState.value = when (result) {
                is ApiResult.Success -> _uiState.value.copy(
                    isLoading = false,
                    minuta = result.data,
                    fotoError = null,
                )
                ApiResult.NetworkError -> _uiState.value.copy(
                    isLoading = false,
                    fotoError = "error_network",
                )
                is ApiResult.HttpError -> _uiState.value.copy(
                    isLoading = false,
                    fotoError = result.code,
                )
                is ApiResult.UnknownError -> _uiState.value.copy(
                    isLoading = false,
                    fotoError = "error_unknown",
                )
            }
        }
    }
}

data class MinutaDetailUiState(
    val isLoading: Boolean = false,
    val minuta: com.sago.minutas.minutas.domain.Minuta? = null,
    val error: String? = null,
    val fotoError: String? = null,
)
