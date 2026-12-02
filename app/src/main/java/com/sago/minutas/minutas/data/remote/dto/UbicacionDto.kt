package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UbicacionDto(
    val latitud: Double? = null,
    val longitud: Double? = null,
    val texto: String? = null,
)
