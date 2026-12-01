package com.example.sgominutas.core.di

import com.example.sgominutas.auth.data.AuthRepositoryImpl
import com.example.sgominutas.auth.data.CredentialManagerGoogleSignInDataSource
import com.example.sgominutas.auth.data.FirebaseAuthDataSourceImpl
import com.example.sgominutas.auth.data.FirebaseTokenRefresher
import com.example.sgominutas.auth.data.GoogleSignInDataSource
import com.example.sgominutas.auth.data.FirebaseAuthDataSource
import com.example.sgominutas.auth.data.TokenRefresher
import com.example.sgominutas.auth.domain.AuthRepository
import com.example.sgominutas.core.session.DataStoreSessionManager
import com.example.sgominutas.core.session.SessionManager
import com.google.firebase.auth.FirebaseAuth
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindSessionManager(impl: DataStoreSessionManager): SessionManager

    @Binds
    @Singleton
    abstract fun bindGoogleSignInDataSource(
        impl: CredentialManagerGoogleSignInDataSource,
    ): GoogleSignInDataSource

    @Binds
    @Singleton
    abstract fun bindFirebaseAuthDataSource(
        impl: FirebaseAuthDataSourceImpl,
    ): FirebaseAuthDataSource

    @Binds
    @Singleton
    abstract fun bindTokenRefresher(impl: FirebaseTokenRefresher): TokenRefresher

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    }
}
