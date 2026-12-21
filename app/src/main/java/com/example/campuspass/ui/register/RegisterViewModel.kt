package com.example.campuspass.ui.register

import android.util.Patterns
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.RegisterResult
import com.example.campuspass.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MIN_PASSWORD_LENGTH = 8

enum class RegisterError(@StringRes val messageRes: Int) {
    EmptyFields(R.string.register_error_empty),
    InvalidEmail(R.string.register_error_email),
    ShortPassword(R.string.register_error_short_password),
    PasswordMismatch(R.string.register_error_mismatch),
    EmailTaken(R.string.register_error_email_taken),
    Rejected(R.string.register_error_rejected),
    NoInternet(R.string.login_error_no_internet),
    Server(R.string.login_error_server),
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val role: Role = Role.Student,
    val isLoading: Boolean = false,
    val error: RegisterError? = null,
    /** Set once the account is created and the session saved; cleared after navigating. */
    val registeredRole: Role? = null,
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, error = null) }
    fun onRoleChange(value: Role) = _uiState.update { it.copy(role = value, error = null) }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return

        val name = s.name.trim()
        val email = s.email.trim()
        val validationError = when {
            name.isEmpty() || email.isEmpty() || s.password.isEmpty() || s.confirmPassword.isEmpty() ->
                RegisterError.EmptyFields
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> RegisterError.InvalidEmail
            s.password.length < MIN_PASSWORD_LENGTH -> RegisterError.ShortPassword
            s.password != s.confirmPassword -> RegisterError.PasswordMismatch
            else -> null
        }
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = repository.register(name, email, s.password, s.role)
            _uiState.update {
                when (result) {
                    is RegisterResult.Success -> it.copy(
                        isLoading = false, password = "", confirmPassword = "", registeredRole = result.role,
                    )
                    RegisterResult.EmailTaken -> it.copy(isLoading = false, error = RegisterError.EmailTaken)
                    RegisterResult.Invalid -> it.copy(isLoading = false, error = RegisterError.Rejected)
                    RegisterResult.NoInternet -> it.copy(isLoading = false, error = RegisterError.NoInternet)
                    RegisterResult.ServerError -> it.copy(isLoading = false, error = RegisterError.Server)
                }
            }
        }
    }

    fun onNavigated() = _uiState.update { it.copy(registeredRole = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as CampusPassApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}
