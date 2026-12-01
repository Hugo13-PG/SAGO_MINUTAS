package com.example.sgominutas.auth.domain

import com.example.sgominutas.core.network.ApiResult
import com.example.sgominutas.core.session.SessionManager
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class RestaurarSesionUseCase @Inject constructor(
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Boolean {
        if (sessionManager.session.firstOrNull() == null) return false

        val result = authRepository.me()
        return when (result) {
            is ApiResult.Success -> true
            is ApiResult.HttpError -> {
                if (result.status == 401) {
                    sessionManager.clear()
                }
                false
            }
            ApiResult.NetworkError,
            is ApiResult.UnknownError,
            -> false
        }
    }
}
