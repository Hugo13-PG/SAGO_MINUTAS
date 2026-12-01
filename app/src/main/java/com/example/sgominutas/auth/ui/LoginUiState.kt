package com.example.sgominutas.auth.ui

import com.example.sgominutas.auth.domain.Usuario
import com.example.sgominutas.core.ui.UiText

data class LoginUiState(
    val isLoading: Boolean = false,
    val usuario: Usuario? = null,
    val error: UiText? = null,
)
