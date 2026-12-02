package com.sago.minutas.minutas.domain

import com.sago.minutas.core.network.ApiResult
import javax.inject.Inject

class CrearMinutaUseCase @Inject constructor(
    private val minutaRepository: MinutaRepository,
) {

    suspend operator fun invoke(nuevaMinuta: NuevaMinuta): ApiResult<Minuta> =
        minutaRepository.crear(nuevaMinuta)
}
