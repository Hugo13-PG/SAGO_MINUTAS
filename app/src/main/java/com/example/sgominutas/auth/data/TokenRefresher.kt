package com.example.sgominutas.auth.data

interface TokenRefresher {
    /**
     * Fuerza la renovación del Firebase ID token y devuelve null si ya no hay sesión válida.
     */
    suspend fun refresh(): String?
}
