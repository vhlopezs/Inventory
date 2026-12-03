package com.example.inventory.login.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.login.domain.usecase.LoginUseCase
import com.example.inventory.login.domain.usecase.SingUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSingUpMode: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val singUpUseCase: SingUpUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onToggleMode() {
        _uiState.update {
            it.copy(
                isSingUpMode = !it.isSingUpMode,
                errorMessage = null,
                infoMessage = null
            )
        }
    }

    fun onSubmit() {
        val state = uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, infoMessage = null)
            }

            val isSingUp = state.isSingUpMode

            val result = if (isSingUp) {
                singUpUseCase(state.email, state.password)
            } else {
                loginUseCase(state.email, state.password)
            }

            result
                .onSuccess {
                    _uiState.update {
                        if (isSingUp) {
                            it.copy(
                                isLoading = false,
                                isSingUpMode = false,
                                password = "",
                                infoMessage = "Cuenta creada. Confirma tu correo y luego inicia sesión."
                            )
                        } else {
                            it.copy(isLoading = false)
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Error desconocido"
                        )
                    }
                }
        }
    }

}