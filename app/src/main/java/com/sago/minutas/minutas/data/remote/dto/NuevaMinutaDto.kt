package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class NuevaMinutaDto(
    val cliente: String,
    val vendedor: String,
    val clienteId: String? = null,
    val vendedorId: String? = null,
    val fecha: String,
    val hora: String,
    val detalles: String = "",
    val actividades: ActividadesDto = ActividadesDto(),
    val latitud: Double? = null,
    val longitud: Double? = null,
    val ubicacionTexto: String? = null,
)
