package com.example.campuspass.ui.login

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.data.Role

/** Stateful entry point: wires the ViewModel to the stateless [LoginContent]. */
@Composable
fun LoginScreen(
    onLoggedIn: (Role) -> Unit,
    onCreateAccount: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // One-shot navigation once the session is saved.
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role ->
            onLoggedIn(role)
            viewModel.onNavigated()
        }
    }

    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onCreateAccount = onCreateAccount,
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onCreateAccount: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onLogin()
    }

    AuthLayout(heading = stringResource(R.string.login_heading)) {
        AuthTextField(
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = stringResource(R.string.login_email),
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )

        AuthTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = stringResource(R.string.login_password),
            enabled = !state.isLoading,
            isPassword = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )

        state.error?.let { AuthErrorText(stringResource(it.messageRes)) }

        AuthPrimaryButton(
            text = stringResource(R.string.login_button),
            isLoading = state.isLoading,
            onClick = submit,
        )

        TextButton(
            onClick = onCreateAccount,
            enabled = !state.isLoading,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                text = stringResource(R.string.login_create_account),
                color = AuthColors.Blue,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoginPreview() {
    LoginContent(
        state = LoginUiState(),
        onEmailChange = {}, onPasswordChange = {}, onLogin = {}, onCreateAccount = {},
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoginLoadingErrorPreview() {
    LoginContent(
        state = LoginUiState(
            email = "amina@campus.ac",
            password = "secret",
            isLoading = true,
            error = LoginError.WrongCredentials,
        ),
        onEmailChange = {}, onPasswordChange = {}, onLogin = {}, onCreateAccount = {},
    )
}
