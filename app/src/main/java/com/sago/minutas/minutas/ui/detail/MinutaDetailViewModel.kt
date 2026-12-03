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
            val (mime, extension) = resolverMime(fotoUri, bytes)
            val requestBody = bytes.toRequestBody(mime.toMediaType())
            val parte = MultipartBody.Part.createFormData("foto", "foto.$extension", requestBody)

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

    /**
     * El backend solo acepta MIME raster exactos (image/png, image/jpeg, ...); enviar
     * el comodin de tipo hace que multer responda 415. Se usa el tipo que declara el
     * proveedor y, si no es utilizable, se detecta por la firma del archivo.
     */
    private fun resolverMime(fotoUri: Uri, bytes: ByteArray): Pair<String, String> =
        mimeDeFoto(context.contentResolver.getType(fotoUri), bytes)
}

private val EXTENSION_POR_MIME = mapOf(
    "image/jpeg" to "jpg",
    "image/jpg" to "jpg",
    "image/png" to "png",
    "image/webp" to "webp",
    "image/gif" to "gif",
    "image/bmp" to "bmp",
    "image/heic" to "heic",
    "image/heif" to "heif",
)

/**
 * Devuelve un MIME concreto y su extension. Nunca devuelve comodines (`image/...`): si el
 * proveedor no da un tipo usable se usa la firma del archivo.
 */
internal fun mimeDeFoto(mimeProveedor: String?, bytes: ByteArray): Pair<String, String> {
    val delProveedor = mimeProveedor?.lowercase()?.takeIf { it in EXTENSION_POR_MIME }
    val mime = delProveedor ?: detectarMime(bytes)
    return mime to (EXTENSION_POR_MIME[mime] ?: "jpg")
}

private fun detectarMime(bytes: ByteArray): String = when {
    bytes.size >= 8 &&
        bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
        bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte() -> "image/png"
    bytes.size >= 3 &&
        bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() &&
        bytes[2] == 0xFF.toByte() -> "image/jpeg"
    bytes.size >= 6 &&
        bytes[0].toInt().toChar() == 'G' && bytes[1].toInt().toChar() == 'I' &&
        bytes[2].toInt().toChar() == 'F' -> "image/gif"
    bytes.size >= 12 &&
        bytes[0].toInt().toChar() == 'R' && bytes[1].toInt().toChar() == 'I' &&
        bytes[2].toInt().toChar() == 'F' && bytes[3].toInt().toChar() == 'F' &&
        bytes[8].toInt().toChar() == 'W' && bytes[9].toInt().toChar() == 'E' &&
        bytes[10].toInt().toChar() == 'B' && bytes[11].toInt().toChar() == 'P' -> "image/webp"
    bytes.size >= 2 &&
        bytes[0].toInt().toChar() == 'B' && bytes[1].toInt().toChar() == 'M' -> "image/bmp"
    else -> "image/jpeg"
}

data class MinutaDetailUiState(
    val isLoading: Boolean = false,
    val minuta: com.sago.minutas.minutas.domain.Minuta? = null,
    val error: String? = null,
    val fotoError: String? = null,
)
