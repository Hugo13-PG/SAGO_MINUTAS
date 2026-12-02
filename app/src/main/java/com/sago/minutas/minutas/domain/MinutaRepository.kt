package com.sago.minutas.minutas.domain

import com.sago.minutas.core.network.ApiResult
import okhttp3.MultipartBody

interface MinutaRepository {

    suspend fun listar(
        page: Int = 1,
        limit: Int = 20,
        estatus: String? = null,
        cliente: String? = null,
        vendedor: String? = null,
    ): ApiResult<ListaMinutas>

    suspend fun obtener(id: String): ApiResult<Minuta>

    suspend fun crear(nuevaMinuta: NuevaMinuta): ApiResult<Minuta>

    suspend fun cambiarEstatus(id: String, estatus: String): ApiResult<Minuta>

    suspend fun subirFoto(id: String, foto: MultipartBody.Part): ApiResult<Minuta>
}
