package com.sago.minutas.minutas.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MetaDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
)
