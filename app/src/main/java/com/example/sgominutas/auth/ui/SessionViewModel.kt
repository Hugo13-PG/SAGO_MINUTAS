package com.example.sgominutas.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sgominutas.auth.domain.LogoutUseCase
import com.example.sgominutas.auth.domain.ObservarSesionUseCase
import com.example.sgominutas.auth.domain.RestaurarSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val restaurarSesionUseCase: RestaurarSesionUseCase,
    private val observarSesionUseCase: ObservarSesionUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val haySesion = restaurarSesionUseCase()
            _state.value = if (haySesion) {
                SessionUiState.Authenticated
            } else {
                SessionUiState.Unauthenticated
            }

            observarSesionUseCase()
                .onEach { session ->
                    _state.value = if (session == null) {
                        SessionUiState.Unauthenticated
                    } else {
                        SessionUiState.Authenticated
                    }
                }
                .launchIn(this)
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            logoutUseCase()
            _state.value = SessionUiState.Unauthenticated
        }
    }
}
