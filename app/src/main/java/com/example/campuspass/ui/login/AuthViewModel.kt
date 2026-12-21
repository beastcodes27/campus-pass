package com.example.campuspass.ui.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.LoginResult
import com.example.campuspass.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginError(@StringRes val messageRes: Int) {
    EmptyFields(R.string.login_error_empty),
    WrongCredentials(R.string.login_error_wrong_credentials),
    NoInternet(R.string.login_error_no_internet),
    Server(R.string.login_error_server),
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: LoginError? = null,
    /** Set once login succeeds and the session is saved; cleared after navigating. */
    val loggedInRole: Role? = null,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return

        val email = current.email.trim()
        if (email.isEmpty() || current.password.isEmpty()) {
            _uiState.update { it.copy(error = LoginError.EmptyFields) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = repository.login(email, current.password)
            _uiState.update {
                when (result) {
                    is LoginResult.Success -> it.copy(isLoading = false, password = "", loggedInRole = result.role)
                    LoginResult.WrongCredentials -> it.copy(isLoading = false, error = LoginError.WrongCredentials)
                    LoginResult.NoInternet -> it.copy(isLoading = false, error = LoginError.NoInternet)
                    LoginResult.ServerError -> it.copy(isLoading = false, error = LoginError.Server)
                }
            }
        }
    }

    fun onNavigated() = _uiState.update { it.copy(loggedInRole = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusPassApp
                AuthViewModel(app.container.authRepository)
            }
        }
    }
}
