package com.example.sgominutas.auth.ui

import com.example.sgominutas.auth.data.GoogleSignInCancelledException
import com.example.sgominutas.auth.domain.LoginUseCase
import com.example.sgominutas.core.network.ApiResult
import com.example.sgominutas.testing.FakeAuthRepository
import com.example.sgominutas.testing.FakeFirebaseAuthDataSource
import com.example.sgominutas.testing.FakeGoogleSignInDataSource
import com.example.sgominutas.testing.MainDispatcherRule
import com.example.sgominutas.testing.testUsuario
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `login exitoso expone el usuario`() = runTest {
        val viewModel = LoginViewModel(
            LoginUseCase(
                FakeGoogleSignInDataSource(),
                FakeFirebaseAuthDataSource(),
                FakeAuthRepository(loginResult = ApiResult.Success(testUsuario())),
            )
        )

        viewModel.onGoogleClick()

        assertNotNull(viewModel.uiState.value.usuario)
        assertNull(viewModel.uiState.value.error)
        assertEquals(false, viewModel.uiState.value.isLoading)
    }

    @Test
    fun `error HTTP expone mensaje`() = runTest {
        val viewModel = LoginViewModel(
            LoginUseCase(
                FakeGoogleSignInDataSource(),
                FakeFirebaseAuthDataSource(),
                FakeAuthRepository(
                    loginResult = ApiResult.HttpError(403, "FORBIDDEN", "Usuario inactivo"),
                ),
            )
        )

        viewModel.onGoogleClick()

        assertTrue(viewModel.uiState.value.error != null)
        assertNull(viewModel.uiState.value.usuario)
    }

    @Test
    fun `cancelacion muestra error de cancelado`() = runTest {
        val viewModel = LoginViewModel(
            LoginUseCase(
                FakeGoogleSignInDataSource(error = GoogleSignInCancelledException()),
                FakeFirebaseAuthDataSource(),
                FakeAuthRepository(),
            )
        )

        viewModel.onGoogleClick()

        assertTrue(viewModel.uiState.value.error != null)
    }
}
