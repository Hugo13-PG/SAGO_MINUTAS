package com.example.sgominutas.core.network

import kotlinx.serialization.json.Json

object ApiErrorDecoder {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun decode(rawBody: String): ApiErrorEnvelope? = try {
        json.decodeFromString<ApiErrorEnvelope>(rawBody)
    } catch (_: Exception) {
        null
    }
}
