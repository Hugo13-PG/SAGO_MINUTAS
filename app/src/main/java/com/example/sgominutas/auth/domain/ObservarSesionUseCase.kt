package com.example.sgominutas.auth.domain

import com.example.sgominutas.core.session.Session
import com.example.sgominutas.core.session.SessionManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarSesionUseCase @Inject constructor(
    private val sessionManager: SessionManager,
) {
    operator fun invoke(): Flow<Session?> = sessionManager.session
}
