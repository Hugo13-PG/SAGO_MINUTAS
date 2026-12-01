package com.example.sgominutas.auth.domain

import com.example.sgominutas.core.network.ApiResult

interface AuthRepository {
    suspend fun login(firebaseIdToken: String): ApiResult<Usuario>

    suspend fun me(): ApiResult<Usuario>

    suspend fun logout()
}
