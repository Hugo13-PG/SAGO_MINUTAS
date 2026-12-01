package com.sago.minutas.auth.domain

import com.sago.minutas.core.network.ApiResult
import com.sago.minutas.core.session.Rol
import com.sago.minutas.core.session.Session
import com.sago.minutas.testing.FakeAuthRepository
import com.sago.minutas.testing.FakeSessionManager
import com.sago.minutas.testing.testUsuario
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
