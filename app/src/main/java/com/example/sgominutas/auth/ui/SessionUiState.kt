package com.example.sgominutas.auth.ui

sealed interface SessionUiState {
    data object Loading : SessionUiState

    data object Authenticated : SessionUiState

    data object Unauthenticated : SessionUiState
}
