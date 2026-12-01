package com.example.sgominutas.auth.domain

import com.example.sgominutas.auth.data.FirebaseAuthDataSource
import com.example.sgominutas.auth.data.GoogleSignInCancelledException
import com.example.sgominutas.auth.data.GoogleSignInConfigException
import com.example.sgominutas.auth.data.GoogleSignInDataSource
import com.example.sgominutas.core.network.ApiResult
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val googleSignInDataSource: GoogleSignInDataSource,
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): LoginResult {
        val googleCredential = try {
            googleSignInDataSource.signIn()
        } catch (_: GoogleSignInCancelledException) {
            return LoginResult.Cancelled
        } catch (error: GoogleSignInConfigException) {
            return LoginResult.Error(
                code = "CONFIG_GOOGLE",
                message = error.message.orEmpty(),
            )
        } catch (error: Exception) {
            return LoginResult.Error(
                code = "GOOGLE_ERROR",
                message = error.message.orEmpty(),
            )
        }

        val firebaseIdToken = try {
            firebaseAuthDataSource.signInWithGoogle(googleCredential.idToken)
        } catch (error: Exception) {
            return LoginResult.Error(
                code = "FIREBASE_ERROR",
                message = error.message.orEmpty(),
            )
        }

        return when (val result = authRepository.login(firebaseIdToken)) {
            is ApiResult.Success -> LoginResult.Success(result.data)
            ApiResult.NetworkError -> LoginResult.NetworkError
            is ApiResult.HttpError -> LoginResult.Error(result.code, result.message)
            is ApiResult.UnknownError -> LoginResult.Error(
                code = "UNKNOWN",
                message = result.throwable.message.orEmpty(),
            )
        }
    }
}
