package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ListaMinutasDto(
    val items: List<MinutaDto> = emptyList(),
    val meta: MetaDto,
)
