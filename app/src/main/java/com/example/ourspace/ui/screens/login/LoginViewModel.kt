package com.example.ourspace.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ourspace.data.model.UserSession
import com.example.ourspace.data.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun signIn(onLoginSuccess: (UserSession) -> Unit) {
        val current = _uiState.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu correo y contraseña para entrar.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signIn(current.email, current.password)

            result.fold(
                onSuccess = { session ->
                    _uiState.update { it.copy(isLoading = false) }
                    onLoginSuccess(session)
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = mapAuthError(throwable)
                        )
                    }
                }
            )
        }
    }

    private fun mapAuthError(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseAuthInvalidUserException,
            is FirebaseAuthInvalidCredentialsException ->
                "El correo o la contraseña no coinciden."
            is FirebaseNetworkException ->
                "Revisa tu conexión a internet e inténtalo de nuevo."
            is SecurityException ->
                throwable.message ?: "Esta cuenta no está autorizada en Our Space."
            else ->
                "No se pudo iniciar sesión. Inténtalo nuevamente."
        }
    }
}