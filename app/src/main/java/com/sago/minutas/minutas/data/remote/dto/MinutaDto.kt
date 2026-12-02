package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MinutaDto(
    val id: String,
    val cliente: String?,
    val vendedor: String?,
    val clienteId: String?,
    val clienteNombre: String?,
    val vendedorId: String?,
    val vendedorNombre: String?,
    val fecha: String,
    val fechaISO: String?,
    val hora: String,
    val detalles: String = "",
    val actividades: ActividadesDto = ActividadesDto(),
    val estatus: String,
    val fotoUrl: String?,
    val ubicacion: UbicacionDto?,
    val createdAt: String?,
    val updatedAt: String?,
)
