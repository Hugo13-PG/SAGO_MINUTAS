package com.sago.minutas.minutas.data

import com.sago.minutas.minutas.data.remote.MinutaApi
import com.sago.minutas.minutas.data.remote.dto.*
import com.sago.minutas.minutas.domain.ListaMinutas
import com.sago.minutas.minutas.domain.Minuta
import com.sago.minutas.minutas.domain.MinutaRepository
import com.sago.minutas.minutas.domain.NuevaMinuta
import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.core.network.map
import com.sago.minutas.core.network.safeApiCall
import com.sago.minutas.core.session.SessionManager
import okhttp3.MultipartBody
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class MinutaRepositoryImpl @Inject constructor(
    private val minutaApi: MinutaApi,
    private val sessionManager: SessionManager,
) : MinutaRepository {

    override suspend fun listar(
        page: Int,
        limit: Int,
        estatus: String?,
        cliente: String?,
        vendedor: String?,
    ): ApiResult<ListaMinutas> = safeApiCall {
        minutaApi.listar(
            page = page,
            limit = limit,
            estatus = estatus,
            cliente = cliente,
            vendedor = vendedor,
        )
    }.map { response ->
        response.toDomain()
    }

    override suspend fun obtener(id: String): ApiResult<Minuta> = safeApiCall {
        minutaApi.obtener(id = id)
    }.map { response ->
        response.minuta.toDomain()
    }

    override suspend fun crear(nuevaMinuta: NuevaMinuta): ApiResult<Minuta> {
        val vendedorId = sessionManager.session.firstOrNull()?.uid
        return safeApiCall {
            minutaApi.crear(body = nuevaMinuta.toDto(vendedorId = vendedorId))
        }.map { response ->
            response.minuta.toDomain()
        }
    }

    override suspend fun cambiarEstatus(id: String, estatus: String): ApiResult<Minuta> = safeApiCall {
        minutaApi.cambiarEstatus(
            id = id,
            body = CambioEstatusDto(estatus = estatus),
        )
    }.map { response ->
        response.minuta.toDomain()
    }

    override suspend fun subirFoto(id: String, foto: MultipartBody.Part): ApiResult<Minuta> = safeApiCall {
        minutaApi.subirFoto(id = id, foto = foto)
    }.map { response ->
        response.minuta.toDomain()
    }
}
