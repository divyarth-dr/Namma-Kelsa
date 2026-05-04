package com.mindmatrix.nammakelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.nammakelsa.data.AuthRepository
import com.mindmatrix.nammakelsa.data.AuthRepositoryImpl
import com.mindmatrix.nammakelsa.utils.AppResult
import com.mindmatrix.nammakelsa.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoginMode: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (authRepository.currentUid() != null) {
            _uiState.update { it.copy(isAuthenticated = true) }
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null) }
    }

    fun toggleMode() {
        _uiState.update { 
            it.copy(
                isLoginMode = !it.isLoginMode,
                emailError = null,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onSignOut() {
        authRepository.signOut()
        _uiState.update { AuthUiState() } // Reset entirely
    }

    fun onSubmit() {
        val currentState = _uiState.value
        val emailValidation = Validators.validateEmail(currentState.email)
        val passwordValidation = Validators.validatePassword(currentState.password)

        if (emailValidation != null || passwordValidation != null) {
            _uiState.update {
                it.copy(
                    emailError = emailValidation,
                    passwordError = passwordValidation
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = if (currentState.isLoginMode) {
                authRepository.signIn(currentState.email, currentState.password)
            } else {
                authRepository.signUp(currentState.email, currentState.password)
            }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, isAuthenticated = true) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }
}
