package com.sago.minutas.minutas.domain

import com.sago.minutas.core.network.ApiResult
import okhttp3.MultipartBody
import javax.inject.Inject

class SubirFotoMinutaUseCase @Inject constructor(
    private val minutaRepository: MinutaRepository,
) {

    suspend operator fun invoke(id: String, foto: MultipartBody.Part): ApiResult<Minuta> =
        minutaRepository.subirFoto(id, foto)
}
