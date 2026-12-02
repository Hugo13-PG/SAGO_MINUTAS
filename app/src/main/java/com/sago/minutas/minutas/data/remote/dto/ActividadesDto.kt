package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ActividadesDto(
    val talachear: Boolean = false,
    val semaforear: Boolean = false,
    val recolectarDesecho: Boolean = false,
    val recolectarRenovado: Boolean = false,
)
