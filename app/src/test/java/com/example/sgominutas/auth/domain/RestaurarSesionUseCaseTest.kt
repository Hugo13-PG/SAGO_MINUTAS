package com.example.sgominutas.auth.domain

import com.example.sgominutas.core.network.ApiResult
import com.example.sgominutas.core.session.Rol
import com.example.sgominutas.core.session.Session
import com.example.sgominutas.testing.FakeAuthRepository
import com.example.sgominutas.testing.FakeSessionManager
import com.example.sgominutas.testing.testUsuario
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RestaurarSesionUseCaseTest {
    private val session = Session(
        token = "firebase-token",
        uid = "uid-1",
        rol = Rol.OPERADOR,
        nombre = "Hugo Ponce",
        email = "qa@sagominutas.test",
    )

    @Test
    fun `sesion valida se restaura`() = runTest {
        val sessionManager = FakeSessionManager(session)
        val repository = FakeAuthRepository(meResult = ApiResult.Success(testUsuario()))

        val result = RestaurarSesionUseCase(sessionManager, repository)()

        assertTrue(result)
        assertNotNull(sessionManager.session.firstOrNull())
    }

    @Test
    fun `error de red conserva la sesion`() = runTest {
        val sessionManager = FakeSessionManager(session)
        val repository = FakeAuthRepository(meResult = ApiResult.NetworkError)

        val result = RestaurarSesionUseCase(sessionManager, repository)()

        assertFalse(result)
        assertNotNull(sessionManager.session.firstOrNull())
    }

    @Test
    fun `unauthorized elimina la sesion`() = runTest {
        val sessionManager = FakeSessionManager(session)
        val repository = FakeAuthRepository(
            meResult = ApiResult.HttpError(401, "UNAUTHORIZED", "Token invalido"),
        )

        val result = RestaurarSesionUseCase(sessionManager, repository)()

        assertFalse(result)
        assertNull(sessionManager.session.firstOrNull())
    }
}
