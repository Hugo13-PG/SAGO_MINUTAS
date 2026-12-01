package com.example.sgominutas.auth.data

import com.example.sgominutas.auth.data.remote.AuthApi
import com.example.sgominutas.auth.data.remote.LoginRequestDto
import com.example.sgominutas.auth.data.remote.toDomain
import com.example.sgominutas.auth.domain.AuthRepository
import com.example.sgominutas.auth.domain.Usuario
import com.example.sgominutas.core.network.ApiResult
import com.example.sgominutas.core.network.map
import com.example.sgominutas.core.network.safeApiCall
import com.example.sgominutas.core.session.Session
import com.example.sgominutas.core.session.SessionManager
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager,
    private val tokenRefresher: TokenRefresher,
) : AuthRepository {
    override suspend fun login(firebaseIdToken: String): ApiResult<Usuario> =
        safeApiCall { authApi.login(LoginRequestDto(firebaseIdToken)) }
            .map { response ->
                val usuario = response.usuario.toDomain()
                sessionManager.save(
                    Session(
                        token = firebaseIdToken,
                        uid = usuario.uid,
                        rol = usuario.rol,
                        nombre = usuario.nombre,
                        email = usuario.email,
                    )
                )
                usuario
            }

    override suspend fun me(): ApiResult<Usuario> {
        var result = safeApiCall { authApi.me() }

        if (result is ApiResult.HttpError && result.status == 401) {
            val refreshedToken = tokenRefresher.refresh()
            if (refreshedToken != null) {
                sessionManager.updateToken(refreshedToken)
                result = safeApiCall { authApi.me() }
            } else {
                sessionManager.clear()
            }
        }

        return result.map { response ->
            val usuario = response.usuario.toDomain()
            sessionManager.updateProfile(
                uid = usuario.uid,
                rol = usuario.rol,
                nombre = usuario.nombre,
                email = usuario.email,
            )
            usuario
        }
    }

    override suspend fun logout() {
        sessionManager.clear()
    }
}
