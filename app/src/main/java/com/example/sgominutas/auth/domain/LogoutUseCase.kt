package com.example.sgominutas.auth.domain

import com.example.sgominutas.auth.data.FirebaseAuthDataSource
import com.example.sgominutas.auth.data.GoogleSignInDataSource
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val googleSignInDataSource: GoogleSignInDataSource,
    private val firebaseAuthDataSource: FirebaseAuthDataSource,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        runCatching { firebaseAuthDataSource.signOut() }
        runCatching { googleSignInDataSource.clear() }
        authRepository.logout()
    }
}
