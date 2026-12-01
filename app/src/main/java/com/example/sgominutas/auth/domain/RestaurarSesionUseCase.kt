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
        if (result is ApiResult.Success) return true

        sessionManager.clear()
        return false
    }
}
