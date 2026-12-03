package com.sago.minutas.minutas.ui.detail

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.core.network.claveError
import com.sago.minutas.minutas.domain.Minuta
import com.sago.minutas.minutas.domain.ObservarMinutaUseCase
import com.sago.minutas.minutas.domain.RefrescarMinutaUseCase
import com.sago.minutas.minutas.domain.SubirFotoMinutaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

/**
 * Detalle offline-first: pinta la fila de Room y refresca desde la API en segundo plano.
 * La foto solo se puede subir cuando la minuta ya existe en el servidor.
 */
@HiltViewModel
class MinutaDetailViewModel @Inject constructor(
    private val observarMinutaUseCase: ObservarMinutaUseCase,
    private val refrescarMinutaUseCase: RefrescarMinutaUseCase,
    private val subirFotoMinutaUseCase: SubirFotoMinutaUseCase,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MinutaDetailUiState())
    val uiState: StateFlow<MinutaDetailUiState> = _uiState.asStateFlow()

    private var idActual: String? = null
    private var observacion: Job? = null

    fun cargarMinuta(id: String) {
        if (idActual == id) return
        idActual = id
        observacion?.cancel()
        _uiState.value = MinutaDetailUiState(isLoading = true)

        observacion = viewModelScope.launch {
            observarMinutaUseCase(id).collect { minuta ->
                _uiState.update { estado ->
                    estado.copy(minuta = minuta, isLoading = false)
                }
            }
        }
        refrescar(id)
    }

    /** Refresco desde la API; si falla, la minuta local se conserva. */
    fun refrescar(id: String? = idActual) {
        if (id == null) return
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true, error = null) }

        viewModelScope.launch {
            val resultado = refrescarMinutaUseCase(id)
            _uiState.update {
                it.copy(isRefreshing = false, error = resultado.claveError())
            }
        }
    }

    fun subirFoto(id: String, fotoUri: Uri) {
        if (_uiState.value.subiendoFoto) return
        if (_uiState.value.minuta?.pendienteSync == true) {
            _uiState.update { it.copy(fotoError = ERROR_MINUTA_LOCAL) }
            return
        }
        _uiState.update { it.copy(subiendoFoto = true, fotoError = null) }

        viewModelScope.launch {
            val leida = try {
                val bytes = context.contentResolver.openInputStream(fotoUri)?.use { it.readBytes() }
                if (bytes == null) {
                    null
                } else {
                    val (mime, extension) = resolverMime(fotoUri, bytes)
                    Triple(bytes, mime, extension)
                }
            } catch (_: Exception) {
                // URI inaccesible, permiso revocado o lectura fallida: no debe tumbar la app.
                null
            }
            if (leida == null) {
                _uiState.update {
                    it.copy(subiendoFoto = false, fotoError = "error_foto")
                }
                return@launch
            }
            val (bytes, mime, extension) = leida
            val requestBody = bytes.toRequestBody(mime.toMediaType())
            val parte = MultipartBody.Part.createFormData("foto", "foto.$extension", requestBody)

            val resultado = try {
                subirFotoMinutaUseCase(id, parte)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ApiResult.UnknownError(e)
            }
            _uiState.update {
                it.copy(subiendoFoto = false, fotoError = resultado.claveError())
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

    companion object {
        /** Clave de error propia: la minuta aun no existe en el servidor. */
        const val ERROR_MINUTA_LOCAL = "error_minuta_local"
    }
}

data class MinutaDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val subiendoFoto: Boolean = false,
    val minuta: Minuta? = null,
    val error: String? = null,
    val fotoError: String? = null,
)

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
